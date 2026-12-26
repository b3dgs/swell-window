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
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import com.b3dgs.swellwindow.paddle.PaddleResult;
import com.b3dgs.swellwindow.ride.Manoeuvre;
import com.b3dgs.swellwindow.ride.RideMove;
import com.b3dgs.swellwindow.ride.RideRecord;
import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * Counts what the log keeps of a session while it is played (REQ-18): the time in the water, the broken waves met on
 * the way out, and the waves ridden, that what plays a ride gives to {@link #add(RideRecord)} when it ends.
 */
public final class LogTally
{
    /** The time in the water, in seconds. */
    private double seconds;
    /** The waves ridden. */
    private LogWaves waves = LogWaves.NONE;
    /** The number of manoeuvres of each kind done. */
    private final Map<Manoeuvre, Integer> moves = new EnumMap<>(Manoeuvre.class);
    /** The broken waves passed. */
    private int passes;
    /** The broken waves that took the surfer. */
    private int tumbles;
    /** The last broken wave met. */
    private Optional<PaddleResult> last = Optional.empty();

    /**
     * Create a tally of nothing yet.
     */
    public LogTally()
    {
        super();
    }

    /**
     * Count a step.
     * 
     * @param waterSeconds The part of the step the surfer was in the water, in seconds: 0 on the sand.
     * @param pass The last broken wave met, as {@link Surfer#getLastPass()}.
     */
    public void update(double waterSeconds, Optional<PaddleResult> pass)
    {
        seconds += waterSeconds;
        if (pass.isPresent() && !pass.equals(last))
        {
            if (pass.get().isPassed())
            {
                passes++;
            }
            else
            {
                tumbles++;
            }
        }
        last = pass;
    }

    /**
     * Add a wave caught, once its ride is over, however it ended.
     * 
     * @param ride The ride.
     */
    public void add(RideRecord ride)
    {
        waves = waves.plus(LogWaves.of(ride));
        for (final RideMove move : ride.manoeuvres())
        {
            moves.merge(move.manoeuvre(), Integer.valueOf(1), Integer::sum);
        }
    }

    /**
     * Get the manoeuvres done so far, by kind. The log keeps only their number.
     * 
     * @return The number of each kind done, from the easiest one, without those not done.
     */
    public Map<Manoeuvre, Integer> getMoves()
    {
        return Collections.unmodifiableMap(new EnumMap<>(moves));
    }

    /**
     * Get what was counted so far.
     * 
     * @param energy The endurance left, as a part of the tank, from 0 to 1.
     * @param end How the session ends.
     * @return The count.
     * @throws IllegalArgumentException If the energy is out of its bounds.
     */
    public LogCount count(double energy, LogEnd end)
    {
        return new LogCount(seconds, waves, passes, tumbles, energy, end);
    }
}
