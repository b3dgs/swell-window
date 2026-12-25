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
package com.b3dgs.swellwindow.play;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.b3dgs.lionengine.input.Key;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.body.EnergyTank;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.career.Agenda;
import com.b3dgs.swellwindow.career.Availability;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.career.CareerDay;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.hud.action.HudAction;
import com.b3dgs.swellwindow.ride.RideRecord;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.SurfRobot;
import com.b3dgs.swellwindow.sea.Wave;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.waves.WaveSets;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Test that the first session of a new game is kind to a beginner (REQ-05, REQ-17): {@link Tuning#CAREER_START_DAY} and
 * what a missed wave costs.
 */
final class FirstSessionTest
{
    /** Part of the tank a beginner that passes no wave keeps for its first waves. */
    private static final double KEPT = 0.25;
    /** Rating of a day that invites, in pips. */
    private static final int PIPS = 3;
    /** Time a new player tries to take a wave for, in seconds. */
    private static final double LEARNING = 300.0;
    /** Median ride that a first session has to give, in seconds. */
    private static final double ENJOYED = 5.0;
    /** Longest way out, in steps. */
    private static final int LONGEST = 120 * Game.RATE;

    /**
     * Get the distance from which no wave of a session breaks before the surfer.
     * 
     * @param scene The scene.
     * @return The distance, in meters.
     */
    private static double getLineup(FirstScene scene)
    {
        final double highest = WaveSets.of(Tuning.CAREER_SEED,
                                                   new Weather(Tuning.CAREER_SEED),
                                                   scene.getDay(),
                                                   scene.getSlot())
                                       .getWaves()
                                       .stream()
                                       .mapToDouble(Wave::height)
                                       .max()
                                       .orElseThrow();
        return scene.getBeach().breakLine(scene.getSurfer().getX(), WaveMath.breakingDepth(highest), scene.getTide());
    }

    /**
     * Test that a beginner that paddles straight out, without any press, gets to the lineup with endurance left to surf,
     * if it leaves at once or looks around before, in each difficulty: at dawn, where it meets broken waves, and in the
     * slot offered first.
     * 
     * @param difficulty The difficulty.
     * @param seconds The time before it leaves, in seconds.
     * @param slot The slot.
     */
    @ParameterizedTest
    @CsvSource(
    {
        "ARCADE,0,DAWN", "ARCADE,10,DAWN", "ARCADE,20,DAWN", "REAL,0,DAWN", "REAL,10,DAWN", "REAL,20,DAWN",
        "ARCADE,0,AFTERNOON", "ARCADE,20,AFTERNOON", "REAL,0,AFTERNOON", "REAL,20,AFTERNOON"
    })
    void testBeginner(Difficulty difficulty, int seconds, Slot slot)
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.flow.getSettings().setDifficulty(difficulty);
            robot.click("new-game");
            assertEquals(Slot.AFTERNOON, robot.flow.getSlot());
            robot.surf(slot);
            final FirstScene scene = robot.getScene();
            assertEquals(Tuning.CAREER_START_DAY, scene.getDay());
            robot.step(seconds * Game.RATE);
            final Surfer surfer = scene.getSurfer();
            robot.input.press(Key.UP);
            int steps = 0;
            while (surfer.getState() != SurferState.PADDLING || surfer.getY() < getLineup(scene))
            {
                robot.step(1);
                steps++;
                assertTrue(steps < LONGEST, "never at the lineup");
                assertFalse(scene.isExhausted());
            }
            assertTrue(slot != Slot.DAWN || surfer.getLastPass().isPresent());
            final EnergyTank endurance = surfer.getEnergy().getEndurance();
            assertTrue(endurance.getLevel() > KEPT * endurance.getSize());
        }
    }

    /**
     * Test that the first two days are free, a whole week end, and that their first slot invites.
     */
    @Test
    void testWeekEnd()
    {
        final Career career = new Career(Tuning.CAREER_SEED);
        assertEquals(Tuning.AGENDA_WORK_DAYS + 1, Agenda.weekday(career.getDay()));
        for (final CareerDay day : career.calendar().subList(0, 2))
        {
            assertEquals(Availability.FREE, day.availability());
            assertTrue(day.slots().get(0).forecast().getPips() >= PIPS);
        }
    }

    /**
     * Test that a new player who knows nothing but what the interface shows takes a wave in its first session, from the
     * slot offered first: the hints show the key to tap, then the one to stand up.
     */
    @Test
    void testHints()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.click("new-game");
            robot.click("go-surfing");
            robot.arrive();
            final HintPlayer player = new HintPlayer(robot);
            player.play(LEARNING);
            assertEquals(Optional.of(HintPlayer.PADDLE), player.getKnown(HudAction.PADDLE));
            assertEquals(Optional.of(HintPlayer.ACT), player.getKnown(HudAction.TAKE_OFF));
            final int rides = robot.getScene().getSurfer().getRides().getRecords().size();
            assertTrue(2 * rides >= player.getTries() && rides > 1, rides + " rides of " + player.getTries());
        }
    }

    /**
     * Test that the slot offered first gives rides long enough to be enjoyed.
     */
    @Test
    void testRides()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.click("new-game");
            robot.click("go-surfing");
            robot.arrive();
            final FirstScene scene = robot.getScene();
            final SurfRobot surfer = new SurfRobot(scene, robot::play);
            while (scene.getTime() < LEARNING)
            {
                surfer.play();
            }
            final double[] times = scene.getSurfer()
                                        .getRides()
                                        .getRecords()
                                        .stream()
                                        .mapToDouble(RideRecord::duration)
                                        .sorted()
                                        .toArray();
            assertTrue(times.length > 2, "rides " + times.length);
            assertTrue(times[times.length / 2] > ENJOYED, "median " + times[times.length / 2]);
        }
    }
}
