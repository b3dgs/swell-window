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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Current;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.paddle.PaddleInput;
import com.b3dgs.swellwindow.paddle.PaddleMeetingTest.Front;
import com.b3dgs.swellwindow.paddle.PaddleMeetingTest.Fronts;
import com.b3dgs.swellwindow.paddle.PaddleWaves;
import com.b3dgs.swellwindow.play.PlayRobot;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.PaddleRobot;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.SurferWater;

/**
 * Test what a {@link Difficulty} changes in a session: the speed of the paddling and the energies ({@link EnergyTest}),
 * and what it leaves the same: the waves and the timed actions.
 */
final class DifficultyTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-6;
    /** Length of the beach, in meters. */
    private static final double LENGTH = 1000.0;
    /** Place of the surfer at the start, in meters from the shoreline: far from the outer limit. */
    private static final double PLACE = 20.0;
    /** Steps from a press of the full sprint to the next one. */
    private static final int EVERY = (int) (Game.RATE / Tuning.SPRINT_RATE);

    /**
     * Still and deep water.
     */
    private static final class Lake implements SurferWater
    {
        @Override
        public double depth(double x, double y)
        {
            return 2.0;
        }

        @Override
        public Current current(double x, double y)
        {
            return Current.NONE;
        }
    }

    /**
     * Create a surfer afloat.
     * 
     * @param difficulty The difficulty.
     * @return The surfer.
     */
    private static Surfer createSurfer(Difficulty difficulty)
    {
        final Energy energy = new Energy(EnergyTuning.ENERGY_TANK, 1.0, difficulty);
        return new Surfer(LENGTH, LENGTH / 2.0, PLACE, energy);
    }

    /**
     * Paddle toward the ocean as fast as the presses allow.
     * 
     * @param surfer The surfer.
     * @param steps The number of steps.
     */
    private static void sprint(Surfer surfer, int steps)
    {
        for (int step = 0; step < steps; step++)
        {
            final boolean press = step % EVERY == 0;
            surfer.update(PlayRobot.STEP,
                          new PaddleInput(0.0, 1.0, false, press, PaddleWaves.NONE, 0.0, 1.0),
                          new Lake());
        }
    }

    /**
     * Test the speed of the paddling and of the sprint, with the strokes that follow it, then that with an empty burst
     * the presses do nothing more than the paddling, without any penalty.
     * 
     * @param difficulty The difficulty.
     */
    @ParameterizedTest
    @EnumSource(Difficulty.class)
    void testSpeed(Difficulty difficulty)
    {
        final Surfer surfer = createSurfer(difficulty);
        final double speed = Tuning.PLAYER_PADDLE_SPEED * difficulty.getSpeed();
        assertEquals(speed, surfer.getPaddleSpeed(), PRECISION);
        for (int step = 0; step < 5 * Game.RATE; step++)
        {
            surfer.update(PlayRobot.STEP, 0.0, 1.0, new Lake());
        }
        assertEquals(speed, surfer.getSpeed(), PRECISION);
        assertEquals(difficulty.getSpeed(), surfer.getPace(), PRECISION);

        sprint(surfer, 2 * Game.RATE);
        assertEquals(speed * Tuning.SPRINT_FACTOR, surfer.getSpeed(), PRECISION);
        assertEquals(Tuning.SPRINT_FACTOR * difficulty.getSpeed(), surfer.getPace(), PRECISION);

        int steps = 0;
        while (!surfer.getEnergy().getBurst().isEmpty())
        {
            sprint(surfer, EVERY);
            steps += EVERY;
            assertTrue(steps < 30 * Game.RATE, "never empty");
        }
        // the time of the presses that counted, shorter than the one some burst takes to come back
        sprint(surfer, (int) (Tuning.SPRINT_MEMORY_SECONDS * Game.RATE));
        assertEquals(0.0, surfer.getSprintRate());
        assertEquals(speed, surfer.getSpeed(), PRECISION);
        assertFalse(surfer.getEnergy().isExhausted());
    }

    /**
     * Test that the gauge of a wave is the same: its start, its best moment, its window and its end. The fatigue counts,
     * as always, and a few seconds in the water make next to none.
     */
    @Test
    void testSameGauges()
    {
        final List<double[]> gauges = new ArrayList<>();
        for (final Difficulty difficulty : Difficulty.values())
        {
            final Surfer surfer = createSurfer(difficulty);
            final PaddleWaves waves = Fronts.of(Front.at(5.0, PLACE, 1.0));
            double played = 0.0;
            while (surfer.getGauge().isEmpty())
            {
                played += PlayRobot.STEP;
                surfer.update(PlayRobot.STEP,
                              new PaddleInput(0.0, 0.0, false, false, waves, played, 1.0),
                              new Lake());
            }
            final TimedAction gauge = surfer.getGauge().orElseThrow();
            gauges.add(new double[]
            {
                played, gauge.getStart(), gauge.getBest(), gauge.getEnd(), gauge.getLeft()
            });
        }
        assertArrayEquals(gauges.get(0), gauges.get(1), 1.0E-5);
    }

    /**
     * Test that the sea is the same, step after step, while the player looks at it.
     */
    @Test
    void testSameWaves()
    {
        final List<List<Object>> seas = new ArrayList<>();
        for (final Difficulty difficulty : Difficulty.values())
        {
            final List<Object> sea = new ArrayList<>();
            final CareerSession session = CareerSession.quick(difficulty);
            try (PaddleRobot robot = new PaddleRobot(session, Strings.REFERENCE, () -> false))
            {
                for (int step = 0; step < 30 * Game.RATE; step++)
                {
                    robot.step(0.0, false, false);
                    final FirstScene scene = robot.getScene();
                    sea.add(List.of(Integer.valueOf(scene.getSwellLines()),
                                    Integer.valueOf(scene.getBreaking()),
                                    Double.valueOf(scene.getTide()),
                                    scene.getWaves().getConditions(),
                                    scene.getWaves().getAhead(robot.getSurfer(), 30.0)));
                }
            }
            seas.add(sea);
        }
        assertEquals(seas.get(0), seas.get(1));
    }
}
