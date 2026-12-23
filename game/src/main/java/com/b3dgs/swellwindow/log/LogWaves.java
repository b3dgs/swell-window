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

import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.ride.RideRecord;

/**
 * What the log keeps of the waves ridden in a session, or in several (REQ-18).
 * 
 * @param count The number of waves caught.
 * @param heights The sum of their heights where they break, in meters.
 * @param largest The height of the largest, in meters.
 * @param longest The way over the ground of the longest ride, in meters.
 * @param lasting The duration of the ride that lasted most, in seconds.
 * @param fastest The largest speed over the ground, in meters per second.
 * @param manoeuvres The number of manoeuvres done.
 */
public record LogWaves(int count,
                       double heights,
                       double largest,
                       double longest,
                       double lasting,
                       double fastest,
                       int manoeuvres)
{
    /** No wave. */
    public static final LogWaves NONE = new LogWaves(0, 0.0, 0.0, 0.0, 0.0, 0.0, 0);

    /**
     * Create waves.
     * 
     * @throws IllegalArgumentException If a number is negative or not finite.
     */
    public LogWaves
    {
        Check.range(count, 0, Integer.MAX_VALUE, "count");
        Check.positive(heights, "heights");
        Check.positive(largest, "largest");
        Check.positive(longest, "longest");
        Check.positive(lasting, "lasting");
        Check.positive(fastest, "fastest");
        Check.range(manoeuvres, 0, Integer.MAX_VALUE, "manoeuvres");
    }

    /**
     * Get the wave of a ride.
     * 
     * @param ride The ride.
     * @return The wave.
     */
    static LogWaves of(RideRecord ride)
    {
        return new LogWaves(1,
                            ride.height(),
                            ride.height(),
                            ride.length(),
                            ride.duration(),
                            ride.topSpeed(),
                            ride.manoeuvres().size());
    }

    /**
     * Get these waves and others.
     * 
     * @param other The others.
     * @return All of them.
     */
    LogWaves plus(LogWaves other)
    {
        return new LogWaves(count + other.count,
                            heights + other.heights,
                            Math.max(largest, other.largest),
                            Math.max(longest, other.longest),
                            Math.max(lasting, other.lasting),
                            Math.max(fastest, other.fastest),
                            manoeuvres + other.manoeuvres);
    }

    /**
     * Get the average height.
     * 
     * @return The height, in meters, 0 without any wave.
     */
    public double average()
    {
        return count == 0 ? 0.0 : heights / count;
    }
}
