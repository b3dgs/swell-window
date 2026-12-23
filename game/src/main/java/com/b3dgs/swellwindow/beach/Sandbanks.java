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
package com.b3dgs.swellwindow.beach;

import java.util.ArrayList;
import java.util.List;

import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * The days of a beach, moved by the weather of a game: the same seed and the same weather give the same beach on any
 * day, whatever is asked and in any order. The days are worked out one after the other, when first needed, and kept.
 * For one thread.
 */
public final class Sandbanks
{
    /** The weather. */
    private final Weather weather;
    /** The seed of the beach. */
    private final long seed;
    /** The beach of each day already known, from day 0. */
    private final List<Beach> days = new ArrayList<>();

    /**
     * Create a beach.
     * 
     * @param weather The weather of the game.
     * @param seed The seed of the beach: the one of the game for its only beach, a different one for each of several.
     * @param units The number of bank units, one at least, as {@link Tuning#BEACH_UNITS}.
     * @param faceSlope The slope of the beach face, over {@link Tuning#BEACH_OUTER_SLOPE}, as
     *            {@link Tuning#BEACH_FACE_SLOPE}.
     * @throws IllegalArgumentException If there is no unit, or the slope is not finite or too small.
     */
    public Sandbanks(Weather weather, long seed, int units, double faceSlope)
    {
        this.weather = weather;
        this.seed = seed;
        days.add(Beach.first(seed, units, faceSlope));
    }

    /**
     * Get the beach of a day, as the waves of the days before left it.
     * 
     * @param day The day index, from 0.
     * @return The beach.
     * @throws IllegalArgumentException If the day is negative.
     */
    public Beach at(int day)
    {
        Check.range(day, 0, Integer.MAX_VALUE, "day");
        for (int last = days.size() - 1; last < day; last++)
        {
            days.add(days.get(last).next(seed, last, weather.power(last)));
        }
        return days.get(day);
    }
}
