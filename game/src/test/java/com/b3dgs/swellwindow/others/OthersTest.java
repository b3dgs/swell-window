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
package com.b3dgs.swellwindow.others;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.crowd.CrowdTuning;
import com.b3dgs.swellwindow.crowd.Grudges;
import com.b3dgs.swellwindow.ride.RideRecord;
import com.b3dgs.swellwindow.scene.PaddleRobot;
import com.b3dgs.swellwindow.scene.SurfRobot;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.surfer.SlotWaves;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Test {@link Others} in whole sessions: who is there, what they ride, and what they and the player do to each other.
 */
final class OthersTest
{
    /** A work day of good waves, with many surfers at the town in the afternoon. */
    private static final int CROWDED = 104;
    /** A day without any. */
    private static final int EMPTY = 75;
    /** Time played, in seconds. */
    private static final double PLAYED = 420.0;
    /** Time played in the next slot, far less than in the one before, in seconds. */
    private static final double NEXT = 180.0;

    /**
     * What a session was.
     * 
     * @param most The most surfers at once.
     * @param ridden The number of waves they rode.
     * @param manners What they and the player did to each other.
     * @param grudges What is left of it.
     * @param places Where they were at the end.
     * @param mine The rides of the player.
     */
    private record Played(int most,
                          int ridden,
                          Manners manners,
                          Grudges grudges,
                          List<Double> places,
                          List<RideRecord> mine)
    {
        // Values only.
    }

    /**
     * Get the same grudge of everybody.
     * 
     * @param grudge The grudge.
     * @return The grudges.
     */
    private static Grudges hold(double grudge)
    {
        final Map<Integer, Double> held = new TreeMap<>();
        for (int id = 0; id < CrowdTuning.REGULARS; id++)
        {
            held.put(Integer.valueOf(id), Double.valueOf(grudge));
        }
        return new Grudges(held);
    }

    /**
     * Play a session with a player that takes each wave it is called for, whoever has it.
     * 
     * @param day The day.
     * @param grudges What the surfers hold against it, <code>null</code> for a beach without them.
     * @param welcome If it is a newcomer.
     * @return What it was.
     */
    private static Played play(int day, Grudges grudges, boolean welcome)
    {
        final CareerSession session = CareerSession.plain(day, Slot.AFTERNOON).with(grudges);
        try (PaddleRobot robot = new PaddleRobot(session, Strings.REFERENCE, () -> false);
             SurfRobot surfer = new SurfRobot(robot))
        {
            final Others others = robot.getScene().getPlayer().getOthers();
            if (welcome)
            {
                others.getMemory().welcome();
            }
            int most = 0;
            int ridden = 0;
            while (robot.getScene().getTime() < PLAYED)
            {
                surfer.play();
                most = Math.max(most, others.getAll().size());
                ridden += (int) others.getAll()
                                      .stream()
                                      .flatMap(other -> other.getRide().stream())
                                      .filter(ride -> ride.getUp() > 0.0 && ride.getUp() <= PaddleRobot.STEP)
                                      .count();
            }
            final List<Double> places = new ArrayList<>();
            others.getAll().forEach(other -> places.add(Double.valueOf(other.getX())));
            return new Played(most,
                              ridden,
                              others.getMemory().getManners(),
                              others.getMemory().getGrudges(),
                              places,
                              robot.getSurfer().getRides().getRecords());
        }
    }

    /**
     * Count the waves the others ride while the player stays on the sand.
     * 
     * @param others The others.
     * @param waves The waves of the slot.
     * @param beach The beach.
     * @param surfer The player.
     * @param seconds The time, in seconds.
     * @return The number of waves.
     */
    private static int countRides(Others others, SlotWaves waves, Beach beach, Surfer surfer, double seconds)
    {
        int ridden = 0;
        for (double time = 0.0; time < seconds; time += PaddleRobot.STEP)
        {
            waves.advance(PaddleRobot.STEP);
            waves.follow();
            waves.watch(surfer.getX());
            others.update(PaddleRobot.STEP, waves, beach, surfer);
            ridden += (int) others.getAll()
                                  .stream()
                                  .flatMap(other -> other.getRide().stream())
                                  .filter(ride -> ride.getUp() > 0.0 && ride.getUp() <= PaddleRobot.STEP)
                                  .count();
        }
        return ridden;
    }

    /**
     * Test that the others take the waves of the next slot as soon as it starts: its clock goes back to 0 and the waves
     * of the last one are no more there.
     */
    @Test
    void testNextSlot()
    {
        final CareerSession session = CareerSession.plain(CROWDED, Slot.AFTERNOON).with(Grudges.NONE);
        final Weather weather = session.createWeather();
        final Beach beach = new Sandbanks(weather,
                                          session.seed(),
                                          Tuning.BEACH_UNITS,
                                          Tuning.BEACH_FACE_SLOPE).at(session.day());
        final SlotWaves waves = SlotWaves.of(session.seed(), weather, beach.getLength());
        waves.enter(beach, session.day(), session.slot());
        final Surfer surfer = session.createSurfer(beach, 0.0);
        final Others others = session.createOthers(weather);
        final int before = countRides(others, waves, beach, surfer, PLAYED);
        assertTrue(before > 5, "before " + before);

        waves.enter(beach, session.day(), Slot.EVENING);
        final int after = countRides(others, waves, beach, surfer, NEXT);
        assertTrue(after > 2, "after " + after);
    }

    /**
     * Test a crowded afternoon: several surfers who ride, some wave stolen both ways, and the same session again.
     */
    @Test
    void testCrowded()
    {
        final Played played = play(CROWDED, Grudges.NONE, false);
        assertTrue(played.most() > 4 && played.most() <= CrowdTuning.SURFERS, "most " + played.most());
        assertTrue(played.ridden() > 15, "ridden " + played.ridden());
        assertTrue(played.manners().robbed() > 0, played.manners().toString());
        assertTrue(played.manners().suffered() > 0, played.manners().toString());
        assertFalse(played.grudges().values().isEmpty());
        assertEquals(played, play(CROWDED, Grudges.NONE, false));
    }

    /**
     * Test that a beach without anybody, by the day or by the session, leaves the rides as they were.
     */
    @Test
    void testAlone()
    {
        final Played empty = play(EMPTY, Grudges.NONE, false);
        assertEquals(0, empty.most());
        assertEquals(Manners.NONE, empty.manners());
        assertEquals(empty, play(EMPTY, null, false));
        assertEquals(0, play(CROWDED, null, false).most());
    }

    /**
     * Test that those who hold something against the player steal more of its waves, and are a little calmer after.
     */
    @Test
    void testGrudge()
    {
        final Played calm = play(CROWDED, Grudges.NONE, true);
        final Played angry = play(CROWDED, hold(0.9), true);
        // nobody steals the wave of a newcomer but for a revenge
        assertEquals(0, calm.manners().suffered());
        assertTrue(angry.manners().suffered() > 1, angry.manners().toString());
        assertTrue(angry.grudges().values().values().stream().anyMatch(grudge -> grudge.doubleValue() < 0.7));
    }
}
