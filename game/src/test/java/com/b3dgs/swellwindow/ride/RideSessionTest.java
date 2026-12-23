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
package com.b3dgs.swellwindow.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Test the lineup, the take-off and the ride together: a scripted surfer over more than a hundred slots of a year.
 */
final class RideSessionTest
{
    /** Days from a slot to the next one. */
    private static final int STEP = 3;
    /** Time surfed in each slot, in seconds. */
    private static final double SECONDS = 150.0;
    /** The technical level of a new game. */
    private static final double LEVEL = Tuning.CAREER_LEVEL;

    /**
     * Get the middle duration of some rides.
     * 
     * @param rides The rides.
     * @return The middle duration, in seconds.
     */
    private static double middle(List<RideRecord> rides)
    {
        final double[] durations = rides.stream().mapToDouble(RideRecord::duration).sorted().toArray();
        final int half = durations.length / 2;
        return durations[half];
    }

    /**
     * Get the slot of a day.
     * 
     * @param day The day.
     * @return The slot, each in turn.
     */
    private static Slot slot(int day)
    {
        final int turn = day / STEP;
        return Slot.values()[turn % Slot.values().length];
    }

    /**
     * Test the year: on a peak that opens, a well placed surfer catches most of the waves, and the rides last; on one
     * that closes out they are short; small waves give shorter rides than larger ones.
     */
    @Test
    void testYear()
    {
        final Weather weather = new Weather(Tuning.VIEW_SEED);
        final Sandbanks banks = new Sandbanks(weather,
                                              Tuning.VIEW_SEED,
                                              Tuning.BEACH_UNITS,
                                              Tuning.BEACH_FACE_SLOPE);
        final List<RideRecord> small = new ArrayList<>();
        final List<RideRecord> typical = new ArrayList<>();
        final List<RideRecord> closed = new ArrayList<>();
        int slots = 0;
        int paddled = 0;
        int caught = 0;
        int offers = 0;
        for (final int day : RideRobot.days(STEP))
        {
            slots++;
            final RideRobot robot = new RideRobot(weather, banks.at(day), day, slot(day), LEVEL);
            robot.surf(SECONDS);
            paddled += robot.getTakeOffs().size();
            caught += robot.getRides().size();
            if (!robot.isOpen())
            {
                closed.addAll(robot.getRides());
            }
            else if (robot.getHeight() < 1.0)
            {
                small.addAll(robot.getRides());
            }
            else if (robot.getHeight() < 2.0)
            {
                typical.addAll(robot.getRides());
                offers += robot.getOffers().stream().mapToInt(Integer::intValue).sum();
            }
        }
        assertTrue(slots >= 100);
        assertTrue(caught > 0.85 * paddled, caught + " of " + paddled);
        final double duration = middle(typical);
        assertTrue(duration > 5.0 && duration < 20.0, "typical " + duration);
        assertTrue(middle(small) < duration, "small " + middle(small));
        assertTrue(middle(closed) < 5.0, "closed " + middle(closed));
        final double offered = offers / (double) typical.size();
        assertTrue(offered >= 1.0 && offered <= 3.0, "offered " + offered);
    }

    /**
     * Test that the same surfer in the same slot gives the same rides again.
     */
    @Test
    void testSame()
    {
        final Weather weather = new Weather(Tuning.VIEW_SEED);
        final Beach beach = new Sandbanks(weather,
                                          Tuning.VIEW_SEED,
                                          Tuning.BEACH_UNITS,
                                          Tuning.BEACH_FACE_SLOPE).at(90);
        final List<List<RideRecord>> told = new ArrayList<>();
        for (int i = 0; i < 2; i++)
        {
            final RideRobot robot = new RideRobot(weather, beach, 90, Slot.AFTERNOON, LEVEL);
            robot.surf(SECONDS);
            told.add(robot.getRides());
        }
        assertEquals(told.get(0), told.get(1));
        assertFalse(told.get(0).isEmpty());
    }
}
