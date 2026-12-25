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

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.career.CareerCost;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.ride.Manoeuvre;
import com.b3dgs.swellwindow.ride.RideEnd;
import com.b3dgs.swellwindow.ride.RideMove;
import com.b3dgs.swellwindow.ride.RideRecord;

/**
 * Plays careers of several sessions without playing them: the counts are given or drawn from a seed.
 */
public final class LogScript
{
    /** Most rides of a session drawn. */
    private static final int RIDES = 9;

    /**
     * Create a ride.
     * 
     * @param height The height of the wave, in meters.
     * @param length The length, in meters. It lasts a tenth of a second for each.
     * @param manoeuvres The number of manoeuvres.
     * @return The ride.
     */
    public static RideRecord ride(double height, double length, int manoeuvres)
    {
        return new RideRecord(height,
                              PeelSide.values()[0],
                              length / 10.0,
                              length,
                              8.0,
                              Collections.nCopies(manoeuvres, new RideMove(Manoeuvre.values()[0], 1.0, 0.5)),
                              RideEnd.LEFT);
    }

    /**
     * Create what was counted in a session.
     * 
     * @param seconds The time in the water, in seconds.
     * @param rides The rides.
     * @return The count, half of the energy left.
     */
    public static LogCount count(double seconds, RideRecord... rides)
    {
        final LogTally tally = new LogTally();
        tally.update(seconds, Optional.empty());
        List.of(rides).forEach(tally::add);
        return tally.count(0.5, LogEnd.ASKED);
    }

    /**
     * Let the days pass until one is open.
     * 
     * @param career The career.
     */
    public static void reachOpen(Career career)
    {
        while (career.isSessionDone() || !career.availability(career.getDay()).isOpen())
        {
            career.nextDay();
        }
    }

    /**
     * Play a session on the next open day.
     * 
     * @param career The career.
     * @param slot The slot.
     * @param count What is counted.
     */
    public static void surf(Career career, Slot slot, LogCount count)
    {
        reachOpen(career);
        career.startSession(slot, Difficulty.REAL);
        career.endSession(new CareerCost(count.seconds(), 1.0 - count.energy()), count);
    }

    /**
     * Play sessions drawn from a seed, on the open days of a career.
     * 
     * @param career The career.
     * @param seed The seed of the sessions.
     * @param sessions The number of sessions.
     */
    public static void play(Career career, long seed, int sessions)
    {
        final RandomSource random = new RandomSource(seed);
        for (int session = 0; session < sessions; session++)
        {
            final RideRecord[] rides = new RideRecord[random.nextInt(RIDES + 1)];
            for (int ride = 0; ride < rides.length; ride++)
            {
                rides[ride] = ride(0.5 + 2.5 * random.nextDouble(),
                                   10.0 + 190.0 * random.nextDouble(),
                                   random.nextInt(4));
            }
            final LogCount count = count(1500.0 * random.nextDouble(), rides);
            surf(career,
                 Slot.values()[random.nextInt(Slot.values().length)],
                 new LogCount(count.seconds(),
                              count.waves(),
                              random.nextInt(12),
                              random.nextInt(6),
                              random.nextDouble(),
                              LogEnd.values()[random.nextInt(2)]));
        }
    }

    /**
     * Private constructor.
     */
    private LogScript()
    {
        throw new UnsupportedOperationException();
    }
}
