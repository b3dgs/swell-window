/*
 * Copyright (C) 2013-2026 Byron 3D Games Studio (www.b3dgs.com) Pierre-Alexandre (contact@b3dgs.com)
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 */
package com.b3dgs.swellwindow.surfer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Current;
import com.b3dgs.swellwindow.body.Comfort;
import com.b3dgs.swellwindow.body.Energy;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearEvent;
import com.b3dgs.swellwindow.gear.GearItem;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearSet;
import com.b3dgs.swellwindow.gear.GearUse;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.paddle.PaddleInput;
import com.b3dgs.swellwindow.paddle.PaddleMeetingTest.Front;
import com.b3dgs.swellwindow.paddle.PaddleMeetingTest.Fronts;
import com.b3dgs.swellwindow.paddle.PaddleWaves;

/**
 * Test the equipment of a {@link Surfer} in the water (REQ-11, REQ-13): the waves that hit it, and a board lost.
 */
final class SurferGearTest
{
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;
    /** Water temperature, in degrees Celsius. */
    private static final double WATER = 15.0;
    /** Place of the surfer at the start, in meters from the shoreline. */
    private static final double PLACE = 60.0;
    /** A usual equipment. */
    private static final GearSet SET = GearSet.complete(Board.FUNBOARD, Wetsuit.SUIT_4_3, WATER);
    /** Water that gets deeper from the shoreline. */
    private static final SurferWater SLOPE = new Slope();

    /** The equipment. */
    private GearUse gear;
    /** The surfer. */
    private Surfer surfer;
    /** The waves. */
    private PaddleWaves waves = PaddleWaves.NONE;
    /** The time as played, in seconds. */
    private double played;

    /**
     * Water that gets deeper by one meter each 30 meters.
     */
    private record Slope() implements SurferWater
    {
        @Override
        public double depth(double x, double y)
        {
            return y / 30.0;
        }

        @Override
        public Current current(double x, double y)
        {
            return Current.NONE;
        }
    }

    /**
     * Meet a wave with an equipment, without any press.
     * 
     * @param set The equipment.
     * @param height The height of the wave, in meters.
     */
    private void meet(GearSet set, double height)
    {
        gear = new GearUse(set, WATER, 1.0, new RandomSource(4L));
        surfer = new Surfer(1000.0, 500.0, PLACE, new Energy(), gear, new Comfort(), Tuning.CAREER_LEVEL);
        waves = Fronts.of(Front.at(4.0, PLACE, height));
        played = 0.0;
        while (surfer.getLastPass().isEmpty() || surfer.getState().isPassing())
        {
            step(0.0, false);
        }
    }

    /**
     * Go on for a step.
     * 
     * @param out The move asked toward the ocean.
     * @param paddle If the paddling action went down.
     */
    private void step(double out, boolean paddle)
    {
        played += STEP;
        surfer.update(STEP,
                      new PaddleInput(0.0, out, false, paddle, waves, played, gear.getEffect().dive()),
                      SLOPE);
    }

    /**
     * Test that a tumble wears the leash and the time in the water the suit and the wax, while the board stays there.
     */
    @Test
    void testTumble()
    {
        meet(SET, 1.0);
        assertFalse(surfer.getLastPass().orElseThrow().isPassed());
        assertTrue(gear.hasBoard());
        for (final GearKind kind : new GearKind[] {GearKind.LEASH, GearKind.SUIT, GearKind.WAX})
        {
            assertTrue(gear.getSet().get(kind).map(GearItem::state).orElseThrow().doubleValue() < 1.0, kind.name());
        }
        assertSame(gear, surfer.getGear());
        assertEquals(List.of(), gear.getEvents());
    }

    /**
     * Test a tumble without leash: the board goes to the shore, the surfer swims slowly, cannot paddle for a wave, and
     * has its board again with its feet on the ground.
     */
    @Test
    void testBoardGone()
    {
        meet(SET, 1.0);
        final double speed = surfer.getPaddleSpeed();
        meet(SET.without(GearKind.LEASH), 1.0);
        assertEquals(List.of(GearEvent.BOARD_GONE), gear.getEvents());
        assertFalse(gear.hasBoard());
        assertTrue(surfer.getPaddleSpeed() < 0.5 * speed);
        waves = PaddleWaves.NONE;
        while (!surfer.getState().isOnFeet())
        {
            step(-1.0, true);
            assertFalse(surfer.getRides().isOn());
        }
        step(0.0, false);
        assertTrue(gear.hasBoard());
        assertEquals(speed, surfer.getPaddleSpeed(), 1.0E-9);
        assertEquals(List.of(GearEvent.BOARD_GONE, GearEvent.BOARD_BACK), gear.getEvents());
        while (surfer.getState() != SurferState.PADDLING)
        {
            step(1.0, false);
        }
        assertTrue(gear.hasBoard());
    }

    /**
     * Test that a surfer that lost its board dives under the strongest wave: there is no board to throw away.
     */
    @Test
    void testSwimmerDives()
    {
        meet(SET.without(GearKind.LEASH), 1.0);
        assertFalse(gear.hasBoard());
        waves = Fronts.of(Front.at(played + 4.0, surfer.getY(), 2.5));
        SurferState last = surfer.getState();
        while (last != SurferState.DIVING)
        {
            final boolean best = surfer.getGauge().filter(gauge -> gauge.getLeft() <= STEP).isPresent();
            played += STEP;
            surfer.update(STEP,
                          new PaddleInput(0.0, 0.0, best, false, waves, played, gear.getEffect().dive()),
                          SLOPE);
            last = surfer.getState();
            assertFalse(surfer.isWaveTooStrong());
            assertFalse(last.isPassing() && last != SurferState.DIVING, last.name());
        }
        assertFalse(gear.hasBoard());
    }

    /**
     * Test that strong waves damage the board, one after the other, until it breaks.
     */
    @Test
    void testStrong()
    {
        GearSet set = SET;
        int met = 0;
        double before = 1.0;
        while (gear == null || !gear.isBroken())
        {
            meet(set, 2.5);
            set = gear.getSet().with(SET.get(GearKind.LEASH).orElseThrow());
            final double left = set.get(GearKind.BOARD).map(GearItem::state).orElse(0.0).doubleValue();
            assertTrue(left < before);
            before = left;
            met++;
        }
        assertTrue(met > 5, "waves " + met);
        assertFalse(gear.getSet().has(GearKind.BOARD));
        while (!surfer.getState().isOnFeet())
        {
            step(-1.0, false);
        }
        step(0.0, false);
        assertFalse(gear.hasBoard());
    }
}
