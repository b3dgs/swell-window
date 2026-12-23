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
package com.b3dgs.swellwindow.sea;

import java.util.ArrayList;
import java.util.List;

import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Season;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * The astronomical tide: closed forms of the time, without state nor randomness, so known exactly at any date. With
 * {@code t} the time in seconds and the angles in radians:
 * <ul>
 * <li>High waters are at {@code h + n * P}, {@code h} being {@link Tuning#TIDE_FIRST_HIGH_HOURS} and {@code P}
 * {@link Tuning#TIDE_PERIOD_HOURS}; low waters are half a period after them.</li>
 * <li>{@code coefficient(t) = mean + swing(t) * cos(2 pi (t - s) / S)}, {@code mean} being
 * {@link Tuning#TIDE_COEFFICIENT_MEAN}, {@code s} the first spring tide {@link Tuning#TIDE_FIRST_SPRING_DAYS} and
 * {@code S} the cycle {@link Tuning#TIDE_SPRING_DAYS}.</li>
 * <li>{@code swing(t) = (E + O) / 2 + (E - O) / 2 * cos(4 pi (f(t) - e))}, {@code E} being
 * {@link Tuning#TIDE_SWING_EQUINOX}, {@code O} {@link Tuning#TIDE_SWING_SOLSTICE}, {@code f} the
 * {@link Calendar#yearFraction(double) fraction of the year} and {@code e} its value on the first day of spring. The
 * equinoxes are the first days of spring and autumn, the solstices those of summer and winter.</li>
 * <li>{@code halfRange(t) = coefficient(t) / 100 * R}, {@code R} being {@link Tuning#TIDE_HALF_RANGE}.</li>
 * <li>{@code level(t) = halfRange(t) * cos(2 pi (t - h) / P)}, relative to mean sea level.</li>
 * </ul>
 * The coefficient changes so slowly that the highest level is within a few minutes of the high water of the cosine.
 */
public final class Tide
{
    /** Coefficient of the tide whose half range is {@link Tuning#TIDE_HALF_RANGE}. */
    private static final double COEFFICIENT_UNIT = 100.0;
    /** A full turn, in radians. */
    private static final double TURN = 2.0 * Math.PI;
    /** Time between two high waters, in seconds. */
    private static final double PERIOD = Tuning.TIDE_PERIOD_HOURS * Calendar.SECONDS_PER_HOUR;
    /** Time between a high water and the next low water, in seconds. */
    private static final double HALF_PERIOD = PERIOD / 2.0;
    /** Time of the first high water, in seconds. */
    private static final double FIRST_HIGH = Tuning.TIDE_FIRST_HIGH_HOURS * Calendar.SECONDS_PER_HOUR;

    /**
     * Get the water level.
     * 
     * @param time The time, in seconds.
     * @return The level relative to mean sea level, in meters.
     * @throws IllegalArgumentException If the time is not a time of the {@link Calendar}.
     */
    public static double level(double time)
    {
        return halfRange(time) * StrictMath.cos(TURN * sinceHigh(time) / PERIOD);
    }

    /**
     * Get the height of a level over the lowest low water the model can give, as a tide table does. That water is the
     * one of the largest coefficient, {@link Tuning#TIDE_COEFFICIENT_MEAN} and {@link Tuning#TIDE_SWING_EQUINOX}. It is
     * for the player to read only: the rules use the level.
     * 
     * @param level The level relative to mean sea level, in meters.
     * @return The height, in meters: 0 at the lowest low water, never negative for a level of the tide.
     */
    public static double height(double level)
    {
        return level + (Tuning.TIDE_COEFFICIENT_MEAN + Tuning.TIDE_SWING_EQUINOX)
                       / COEFFICIENT_UNIT
                       * Tuning.TIDE_HALF_RANGE;
    }

    /**
     * Get the half range: the height of high water over mean sea level, and the depth of low water under it.
     * 
     * @param time The time, in seconds.
     * @return The half range, in meters.
     * @throws IllegalArgumentException If the time is not a time of the {@link Calendar}.
     */
    public static double halfRange(double time)
    {
        return coefficient(time) / COEFFICIENT_UNIT * Tuning.TIDE_HALF_RANGE;
    }

    /**
     * Get the coefficient of the tide, between {@link Tuning#TIDE_COEFFICIENT_MIN} and
     * {@link Tuning#TIDE_COEFFICIENT_MAX}.
     * 
     * @param time The time, in seconds.
     * @return The coefficient.
     * @throws IllegalArgumentException If the time is not a time of the {@link Calendar}.
     */
    public static double coefficient(double time)
    {
        final double swing = swing(Calendar.yearFraction(time));
        final double days = time / Calendar.SECONDS_PER_DAY - Tuning.TIDE_FIRST_SPRING_DAYS;
        return Tuning.TIDE_COEFFICIENT_MEAN + swing * StrictMath.cos(TURN * days / Tuning.TIDE_SPRING_DAYS);
    }

    /**
     * Check if the tide is rising: from a low water, included, to the next high water, excluded.
     * 
     * @param time The time, in seconds.
     * @return <code>true</code> if rising, <code>false</code> if falling.
     * @throws IllegalArgumentException If the time is not a time of the {@link Calendar}.
     */
    public static boolean isRising(double time)
    {
        return sinceHigh(time) >= HALF_PERIOD;
    }

    /**
     * Get the time since the last high water.
     * 
     * @param time The time, in seconds.
     * @return The hours, from 0 included to {@link Tuning#TIDE_PERIOD_HOURS} excluded.
     * @throws IllegalArgumentException If the time is not a time of the {@link Calendar}.
     */
    public static double hoursSinceHigh(double time)
    {
        return sinceHigh(time) / Calendar.SECONDS_PER_HOUR;
    }

    /**
     * Get the time since the last low water. While the tide rises, it is the hour of the rising tide.
     * 
     * @param time The time, in seconds.
     * @return The hours, from 0 included to {@link Tuning#TIDE_PERIOD_HOURS} excluded.
     * @throws IllegalArgumentException If the time is not a time of the {@link Calendar}.
     */
    public static double hoursSinceLow(double time)
    {
        final double sinceHigh = sinceHigh(time);
        if (sinceHigh >= HALF_PERIOD)
        {
            return (sinceHigh - HALF_PERIOD) / Calendar.SECONDS_PER_HOUR;
        }
        return (sinceHigh + HALF_PERIOD) / Calendar.SECONDS_PER_HOUR;
    }

    /**
     * Get the high and low waters of a day.
     * 
     * @param day The day index, from 0.
     * @return The waters in order of time, high and low in turn. Each belongs to one day only.
     * @throws IllegalArgumentException If the day is negative.
     */
    public static List<Water> waters(int day)
    {
        final double start = Calendar.time(day);
        final long end = firstWater(start + Calendar.SECONDS_PER_DAY);
        final List<Water> waters = new ArrayList<>();
        for (long index = firstWater(start); index < end; index++)
        {
            final double time = FIRST_HIGH + index * HALF_PERIOD;
            final boolean high = index % 2 == 0;
            waters.add(new Water(time, high, high ? halfRange(time) : -halfRange(time)));
        }
        return List.copyOf(waters);
    }

    /**
     * Get the index of the first water from a time: 0 for the first high water, even for the high waters and odd for
     * the low ones.
     * 
     * @param time The time, in seconds.
     * @return The index, negative before the first high water.
     */
    private static long firstWater(double time)
    {
        return (long) Math.ceil((time - FIRST_HIGH) / HALF_PERIOD);
    }

    /**
     * Get the time since the last high water.
     * 
     * @param time The time, in seconds.
     * @return The time, in seconds, from 0 included to {@link #PERIOD} excluded.
     * @throws IllegalArgumentException If the time is not a time of the {@link Calendar}.
     */
    private static double sinceHigh(double time)
    {
        return (Calendar.checkTime(time) + PERIOD - FIRST_HIGH) % PERIOD;
    }

    /**
     * Get the swing of the coefficient around its mean.
     * 
     * @param yearFraction The fraction of the year.
     * @return The swing.
     */
    private static double swing(double yearFraction)
    {
        final double equinox = (Season.SPRING.getFirstMonth() - 1.0) / Tuning.CALENDAR_MONTHS;
        final double middle = (Tuning.TIDE_SWING_EQUINOX + Tuning.TIDE_SWING_SOLSTICE) / 2.0;
        final double amplitude = (Tuning.TIDE_SWING_EQUINOX - Tuning.TIDE_SWING_SOLSTICE) / 2.0;
        return middle + amplitude * StrictMath.cos(2.0 * TURN * (yearFraction - equinox));
    }

    /**
     * Private constructor.
     */
    private Tide()
    {
        throw new UnsupportedOperationException();
    }

    /**
     * A high or a low water.
     * 
     * @param time The time, in seconds.
     * @param high <code>true</code> for a high water, <code>false</code> for a low one.
     * @param level The level relative to mean sea level, in meters.
     */
    public record Water(double time, boolean high, double level)
    {
        // Values only
    }
}
