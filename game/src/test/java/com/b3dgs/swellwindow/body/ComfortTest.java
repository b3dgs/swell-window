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
package com.b3dgs.swellwindow.body;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Current;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.paddle.PaddleInput;
import com.b3dgs.swellwindow.paddle.PaddleWaves;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.SurferWater;

/**
 * Test {@link Comfort}, and what it costs to the {@link Surfer}.
 */
final class ComfortTest
{
    /** Size of the endurance, enough for the longest test, in points. */
    private static final double SIZE = 10.0 * EnergyTuning.ENERGY_TANK;
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;
    /** A whole session, in seconds as played: over the longest slot. */
    private static final int SESSION = 1800;
    /** Water that asks for the 4/3, in degrees Celsius. */
    private static final double COLD = 14.0;
    /** Precision of the energies. */
    private static final double PRECISION = 1.0E-9;

    /**
     * Play a time in the water.
     * 
     * @param comfort The comfort.
     * @param effort The effort, from 0 at rest to 2 for the full sprint.
     * @param seconds The longest time, in seconds.
     * @return The time until the value leaves its band, in seconds, the longest one if it does not.
     */
    private static double soak(Comfort comfort, double effort, int seconds)
    {
        int step = 0;
        while (step < seconds * Game.RATE && !comfort.isCold() && !comfort.isHot())
        {
            comfort.soak(STEP, effort);
            step++;
        }
        return step * STEP;
    }

    /**
     * Create a surfer afloat, still, in a deep water without any wave.
     * 
     * @param comfort The comfort.
     * @return The surfer, with half of its energy.
     */
    private static Surfer createSurfer(Comfort comfort)
    {
        final Surfer surfer = new Surfer(1000.0, 500.0, 100.0, new Energy(SIZE, 1.0), Board.SHORTBOARD, comfort);
        surfer.getEnergy().spend(SIZE / 2.0);
        return surfer;
    }

    /**
     * Go on with a surfer in a deep water.
     * 
     * @param surfer The surfer.
     * @param seconds The time, in seconds.
     * @param out The move toward the ocean.
     * @param sprint <code>true</code> for the full sprint.
     */
    private static void play(Surfer surfer, double seconds, double out, boolean sprint)
    {
        final int every = (int) (Game.RATE / Tuning.SPRINT_RATE);
        final int steps = (int) Math.round(seconds * Game.RATE);
        for (int step = 0; step < steps; step++)
        {
            final PaddleInput input = new PaddleInput(0.0,
                                                      out,
                                                      false,
                                                      sprint && step % every == 0,
                                                      PaddleWaves.NONE,
                                                      step * STEP,
                                                      1.0);
            surfer.update(STEP, input, new Deep());
        }
    }

    /**
     * Test that the suit the water asks for keeps the value in the band for a whole session, at rest, paddling and in
     * the full sprint, from the warmest water to the coldest.
     * 
     * @param water The water temperature, in degrees Celsius.
     */
    @ParameterizedTest
    @ValueSource(doubles =
    {
        28.0, 20.0, 19.9, 16.0, 15.9, 13.0, 12.9, 4.0
    })
    void testRight(double water)
    {
        for (final double effort : new double[] {0.0, 1.0, 2.0})
        {
            final Comfort comfort = new Comfort(Wetsuit.forWater(water), water);
            assertEquals(SESSION, soak(comfort, effort, SESSION), 0.1, water + " " + effort);
            assertEquals(0.0, comfort.getDrain());
            assertEquals(Wetsuit.forWater(water).getEnergy(), comfort.getStroke());
        }
    }

    /**
     * Test that a suit one step too thin leaves the band by the cold side within minutes in cold water, sooner at rest,
     * and two steps too thin sooner again.
     */
    @Test
    void testThin()
    {
        final Comfort rest = new Comfort(Wetsuit.SUIT_3_2, COLD);
        final double resting = soak(rest, 0.0, SESSION);
        assertTrue(rest.isCold());
        assertFalse(rest.isHot());
        final Comfort paddle = new Comfort(Wetsuit.SUIT_3_2, COLD);
        final double paddling = soak(paddle, 1.0, SESSION);
        assertTrue(paddle.isCold());
        assertTrue(resting > 30.0 && resting < paddling && paddling < 300.0, resting + " " + paddling);
        assertTrue(soak(new Comfort(Wetsuit.SUIT_2_2, COLD), 1.0, SESSION) < paddling);

        // the further the worse
        final double first = rest.getDrain();
        rest.soak(10.0, 0.0);
        assertTrue(rest.getDrain() > first);
        assertTrue(rest.getDrain() < PaceTuning.COMFORT_DRAIN);
        assertEquals(Wetsuit.SUIT_3_2.getEnergy(), rest.getStroke());
    }

    /**
     * Test that a suit one step too thick leaves the band by the hot side under effort only, sooner in the sprint, and
     * comes back to it at rest.
     */
    @Test
    void testThick()
    {
        assertEquals(SESSION, soak(new Comfort(Wetsuit.SUIT_5_4, COLD), 0.0, SESSION), 0.1);
        final Comfort comfort = new Comfort(Wetsuit.SUIT_5_4, COLD);
        final double paddling = soak(comfort, 1.0, SESSION);
        assertTrue(comfort.isHot());
        assertFalse(comfort.isCold());
        assertTrue(paddling < 300.0, "paddling " + paddling);
        assertTrue(soak(new Comfort(Wetsuit.SUIT_5_4, COLD), 2.0, SESSION) < paddling);

        final double first = comfort.getStroke();
        comfort.soak(10.0, 1.0);
        assertTrue(comfort.getStroke() > first);
        assertEquals(0.0, comfort.getDrain());
        comfort.soak(PaceTuning.COMFORT_SECONDS, 0.0);
        assertFalse(comfort.isHot());
    }

    /**
     * Test that the value stays on its scale, and goes back to the best one out of the water.
     */
    @Test
    void testScale()
    {
        final Comfort comfort = new Comfort(Wetsuit.SUIT_2_2, 5.0);
        comfort.soak(1000.0, 0.0);
        assertEquals(-1.0, comfort.getValue());
        assertEquals(PaceTuning.COMFORT_DRAIN, comfort.getDrain(), PRECISION);
        comfort.dry(PaceTuning.COMFORT_SECONDS);
        assertEquals(0.0, comfort.getValue());
        assertEquals(0.0, new Comfort().getValue());
        final double unknown = Double.NaN;
        assertThrows(IllegalArgumentException.class, () -> new Comfort(Wetsuit.SUIT_2_2, unknown));
    }

    /**
     * Test that the cold takes energy at rest and in the effort, and that rest gives none back.
     */
    @Test
    void testColdEnergy()
    {
        final Surfer surfer = createSurfer(new Comfort(Wetsuit.SUIT_2_2, COLD));
        play(surfer, 10.0, 0.0, false);
        assertEquals(SurferState.FLOATING, surfer.getState());
        final double warm = surfer.getEnergy().getEndurance().getLevel();
        assertTrue(warm > surfer.getEnergy().getEndurance().getSize() / 2.0);

        play(surfer, PaceTuning.COMFORT_SECONDS, 0.0, false);
        assertTrue(surfer.getComfort().isCold());
        final double before = surfer.getEnergy().getEndurance().getLevel();
        play(surfer, STEP, 0.0, false);
        assertEquals(before - STEP * surfer.getComfort().getDrain(),
                     surfer.getEnergy().getEndurance().getLevel(),
                     PRECISION);
    }

    /**
     * Test that the heat makes the paddling cost more endurance, with the sprint or not and never more burst, and that
     * the endurance comes back at rest.
     */
    @Test
    void testHotEnergy()
    {
        final Surfer hot = createSurfer(new Comfort(Wetsuit.SUIT_5_4, Wetsuit.WATER_2_2));
        final Surfer right = createSurfer(new Comfort());
        // out then back, within the limits of the sea
        play(hot, 45.0, 1.0, false);
        play(right, 45.0, 1.0, false);
        play(hot, 45.0, -1.0, false);
        play(right, 45.0, -1.0, false);
        play(hot, 45.0, 1.0, false);
        play(right, 45.0, 1.0, false);
        play(hot, 45.0, -1.0, false);
        play(right, 45.0, -1.0, false);
        assertTrue(hot.getComfort().isHot());
        assertFalse(right.getComfort().isHot());
        final double before = hot.getEnergy().getEndurance().getLevel();
        final double same = right.getEnergy().getEndurance().getLevel();
        play(hot, 1.0, 1.0, true);
        play(right, 1.0, 1.0, true);
        final double normal = same - right.getEnergy().getEndurance().getLevel();
        assertEquals(EnergyTuning.ENERGY_PADDLE, normal, PRECISION);
        assertEquals(right.getEnergy().getBurst().getLevel(), hot.getEnergy().getBurst().getLevel());
        assertTrue(before - hot.getEnergy().getEndurance().getLevel() > normal * Wetsuit.SUIT_5_4.getEnergy() * 1.5);

        final double tired = hot.getEnergy().getEndurance().getLevel();
        play(hot, 1.0, 0.0, false);
        assertTrue(hot.getEnergy().getEndurance().getLevel() > tired);
    }

    /**
     * Test that the surfer warms up again on the sand, and that the quick session gives the suit of its water.
     */
    @Test
    void testSessions()
    {
        final CareerSession quick = CareerSession.quick(Difficulty.ARCADE);
        assertEquals(0, quick.gear().getSuit().orElseThrow().stepsTo(quick.water()));
        for (final double effort : new double[] {0.0, 1.0, 2.0})
        {
            assertEquals(SESSION, soak(new Comfort(quick.gear().getSuit().orElseThrow(), quick.water()), effort, SESSION), 0.1);
        }

        final Comfort comfort = new Comfort(Wetsuit.SUIT_2_2, COLD);
        soak(comfort, 0.0, SESSION);
        final double cold = comfort.getValue();
        final Surfer surfer = new Surfer(1000.0, 500.0, -20.0, new Energy(), Board.SHORTBOARD, comfort);
        surfer.update(STEP, 0.0, 0.0, new Deep(-1.0));
        assertEquals(cold, surfer.getComfort().getValue());
        final PaddleInput still = PaddleInput.move(0.0, 0.0);
        surfer.update(STEP, still, new Deep(-1.0));
        assertTrue(surfer.getComfort().getValue() > cold);
    }

    /**
     * A water of the same depth everywhere, without any current.
     * 
     * @param depth The depth, in meters.
     */
    private record Deep(double depth) implements SurferWater
    {
        /**
         * Create a deep water.
         */
        private Deep()
        {
            this(5.0);
        }

        @Override
        public double depth(double x, double y)
        {
            return depth;
        }

        @Override
        public Current current(double x, double y)
        {
            return Current.NONE;
        }
    }
}
