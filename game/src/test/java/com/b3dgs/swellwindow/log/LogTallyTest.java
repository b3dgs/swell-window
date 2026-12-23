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
package com.b3dgs.swellwindow.log;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.input.ActionFrame;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.paddle.PaddleResult;
import com.b3dgs.swellwindow.play.PlayRobot;
import com.b3dgs.swellwindow.ride.RideRecord;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.SurfRobot;
import com.b3dgs.swellwindow.waves.PaddleWave;

/**
 * Test {@link LogTally}, alone and in a session played.
 */
final class LogTallyTest
{
    /** Precision of the times. */
    private static final double PRECISION = 1.0E-9;
    /** Longest time to the end of a first ride, in seconds. */
    private static final double RIDE_SECONDS = 200.0;
    /** Longest way out to a first broken wave, in steps. */
    private static final int WAY_OUT = 180 * Game.RATE;

    /**
     * Create the result of a wave.
     * 
     * @param state What the surfer did.
     * @param crossing The number of the wave.
     * @return The result, to give as the last pass.
     */
    private static Optional<PaddleResult> pass(SurferState state, double crossing)
    {
        return Optional.of(new PaddleResult(state, 0.5, new PaddleWave(crossing, crossing + 10.0, 1.0, 10.0, 3.0)));
    }

    /**
     * Test the count of the steps: the time in the water alone, each broken wave once, and the rides.
     */
    @Test
    void testCount()
    {
        final LogTally tally = new LogTally();
        assertEquals(LogCount.NONE, tally.count(0.0, LogEnd.ASKED));
        tally.update(1.0, false, Optional.empty());
        tally.update(1.0, true, Optional.empty());
        tally.update(1.0, true, pass(SurferState.DIVING, 1.0));
        tally.update(1.0, true, pass(SurferState.DIVING, 1.0));
        tally.update(1.0, true, pass(SurferState.TUMBLING, 2.0));
        tally.update(1.0, true, pass(SurferState.BAILING, 3.0));
        tally.update(1.0, false, pass(SurferState.BAILING, 3.0));
        tally.add(LogScript.ride(1.0, 40.0, 1));
        tally.add(LogScript.ride(2.0, 20.0, 2));
        final LogCount count = tally.count(0.4, LogEnd.EXHAUSTED);
        assertEquals(new LogCount(5.0, new LogWaves(2, 3.0, 2.0, 40.0, 4.0, 8.0, 3), 2, 1, 0.4, LogEnd.EXHAUSTED),
                     count);
    }

    /**
     * Paddle toward the ocean, without the sprint that would empty the energy before the first wave, until a broken
     * wave has been met.
     * 
     * @param robot The player, in a session.
     */
    private static void meet(PlayRobot robot)
    {
        int steps = 0;
        while (robot.getSession().getCount().passes() + robot.getSession().getCount().tumbles() == 0)
        {
            robot.hold(Key.UP, Game.RATE);
            steps += Game.RATE;
            assertTrue(steps < WAY_OUT, "no wave met");
        }
    }

    /**
     * Test the row of a session played: the time in the water and the waves met on the way out until the surfer is out
     * of energy, with the rides given meanwhile.
     */
    @Test
    void testSession()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.surf(Slot.EVENING);
            robot.step(30);
            assertEquals(0.0, robot.getSession().getCount().seconds());
            robot.getSession().getTally().add(LogScript.ride(1.8, 60.0, 2));
            meet(robot);
            robot.exhaust();
            robot.step(1);
            final double water = robot.getSession().getCount().seconds();
            assertTrue(water > 0.0 && water < robot.getScene().getTime());
            robot.end();

            final LogEntry row = robot.flow.getCareer().flatMap(career -> career.getLog().getLast()).orElseThrow();
            assertEquals(Slot.EVENING, row.slot());
            assertEquals(LogEnd.EXHAUSTED, row.count().end());
            assertTrue(row.count().seconds() >= water - PRECISION);
            assertTrue(row.count().energy() < EnergyTuning.ENERGY_BACK);
            assertTrue(row.count().passes() + row.count().tumbles() > 0);
            assertEquals(1, row.count().waves().count());
            assertEquals(2, row.count().waves().manoeuvres());
        }
    }

    /**
     * Test the row of a session with a wave ridden: the scripted player goes surfing from the calendar, catches a wave,
     * and the log has its height, its length, its time and its manoeuvres.
     */
    @Test
    void testRide()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.surf(Slot.EVENING);
            final FirstScene scene = robot.getScene();
            final ActionFrame actions = new ActionFrame(Controls.ACTIONS);
            try (SurfRobot surf = new SurfRobot(scene, (along, out, act, paddle) ->
            {
                actions.setValue(Controls.MOVE_X, along);
                actions.setValue(Controls.MOVE_Y, out);
                actions.setDigital(Controls.ACT, act, act, false);
                actions.setDigital(Controls.PADDLE, paddle, paddle, false);
                robot.input.advance(actions);
                robot.play.update(PlayRobot.STEP);
            }))
            {
                surf.playRides(1, RIDE_SECONDS);
            }
            final RideRecord ride = scene.getSurfer().getRides().getRecords().get(0);
            assertEquals(LogWaves.of(ride), robot.getSession().getCount().waves());
            robot.end();

            final LogEntry row = robot.flow.getCareer().flatMap(career -> career.getLog().getLast()).orElseThrow();
            assertEquals(LogWaves.of(ride), row.count().waves());
            assertEquals(1, row.count().waves().count());
            assertTrue(row.count().seconds() > ride.duration());
        }
    }

    /**
     * Test the row of a session where nothing was done, ended by the player: all the energy is left.
     */
    @Test
    void testNothing()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.surf(Slot.EVENING);
            robot.hold(Key.RIGHT, 10);
            final double form = robot.flow.getCareer().orElseThrow().getCharacter().form();
            robot.end();
            final LogCount count = robot.flow.getCareer()
                                             .flatMap(career -> career.getLog().getLast())
                                             .orElseThrow()
                                             .count();
            assertEquals(new LogCount(0.0, LogWaves.NONE, 0, 0, count.energy(), LogEnd.ASKED), count);
            assertEquals(form, count.energy(), PRECISION);
        }
    }
}
