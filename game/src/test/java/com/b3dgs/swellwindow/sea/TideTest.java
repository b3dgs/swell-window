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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Season;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.Utility;

/**
 * Test {@link Tide} against the closed forms its documentation states.
 */
final class TideTest
{
    /** Precision of the levels, the coefficients and the hours. */
    private static final double PRECISION = 1.0E-6;
    /** Time between two high waters, in seconds. */
    private static final double PERIOD = Tuning.TIDE_PERIOD_HOURS * Calendar.SECONDS_PER_HOUR;
    /** Time of the first high water, in seconds. */
    private static final double FIRST_HIGH = Tuning.TIDE_FIRST_HIGH_HOURS * Calendar.SECONDS_PER_HOUR;
    /** Years of the long runs. */
    private static final int YEARS = 10;
    /** Step of the walks over the time, in seconds: not a divisor of the periods. */
    private static final double STEP = 1709.0;

    /**
     * Get the first day of a season of the first year.
     * 
     * @param season The season.
     * @return The day index.
     */
    private static int firstDay(Season season)
    {
        return (season.getFirstMonth() - 1) * Tuning.CALENDAR_MONTH_DAYS;
    }

    /**
     * Get the coefficient from its closed form.
     * 
     * @param time The time, in seconds.
     * @return The coefficient.
     */
    private static double expectedCoefficient(double time)
    {
        final double days = time / Calendar.SECONDS_PER_DAY;
        final double fromEquinox = (days - firstDay(Season.SPRING)) / Calendar.DAYS_PER_YEAR;
        final double swing = (Tuning.TIDE_SWING_EQUINOX + Tuning.TIDE_SWING_SOLSTICE) / 2.0
                             + (Tuning.TIDE_SWING_EQUINOX - Tuning.TIDE_SWING_SOLSTICE)
                               / 2.0
                               * StrictMath.cos(4.0 * Math.PI * fromEquinox);
        final double cycles = (days - Tuning.TIDE_FIRST_SPRING_DAYS) / Tuning.TIDE_SPRING_DAYS;
        return Tuning.TIDE_COEFFICIENT_MEAN + swing * StrictMath.cos(2.0 * Math.PI * cycles);
    }

    /**
     * Get the largest distance of the coefficient from its mean over the spring and neap cycle around a day.
     * 
     * @param day The day index.
     * @return The largest distance.
     */
    private static double largestSwing(int day)
    {
        final double half = Tuning.TIDE_SPRING_DAYS * Calendar.SECONDS_PER_DAY / 2.0;
        double largest = 0.0;
        for (double time = Calendar.time(day) - half; time <= Calendar.time(day) + half; time += STEP)
        {
            largest = Math.max(largest, Math.abs(Tide.coefficient(time) - Tuning.TIDE_COEFFICIENT_MEAN));
        }
        return largest;
    }

    /**
     * Get the waters of the first days.
     * 
     * @param days The number of days.
     * @return The waters in order.
     */
    private static List<Tide.Water> firstWaters(int days)
    {
        final List<Tide.Water> waters = new ArrayList<>();
        for (int day = 0; day < days; day++)
        {
            waters.addAll(Tide.waters(day));
        }
        return waters;
    }

    /**
     * Test the constructor.
     * 
     * @throws ReflectiveOperationException If the constructor is not found.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        Utility.assertConstructorPrivate(Tide.class);
    }

    /**
     * Test that the coefficient, the half range and the level equal their closed forms over two years.
     */
    @Test
    void testClosedForm()
    {
        final double end = Calendar.time(2 * Calendar.DAYS_PER_YEAR);
        for (double time = 0.0; time < end; time += STEP)
        {
            final double coefficient = expectedCoefficient(time);
            final double halfRange = coefficient / 100.0 * Tuning.TIDE_HALF_RANGE;

            assertEquals(coefficient, Tide.coefficient(time), PRECISION);
            assertEquals(halfRange, Tide.halfRange(time), PRECISION);
            assertEquals(halfRange * StrictMath.cos(2.0 * Math.PI * (time - FIRST_HIGH) / PERIOD),
                         Tide.level(time),
                         PRECISION);
        }
    }

    /**
     * Test that the same time always has the same values, whatever was asked before.
     */
    @Test
    void testPure()
    {
        final double time = Calendar.time(Calendar.DAYS_PER_YEAR, Slot.MORNING);
        final double level = Tide.level(time);
        final double coefficient = Tide.coefficient(time);
        final List<Tide.Water> waters = Tide.waters(Calendar.DAYS_PER_YEAR);
        Tide.level(0.0);
        Tide.waters(1);

        assertEquals(level, Tide.level(time));
        assertEquals(coefficient, Tide.coefficient(time));
        assertEquals(waters, Tide.waters(Calendar.DAYS_PER_YEAR));
    }

    /**
     * Test that the coefficient stays within its bounds over ten years, each cycle having its spring and its neap.
     */
    @Test
    void testCoefficientBounds()
    {
        final double end = Calendar.time(YEARS * Calendar.DAYS_PER_YEAR);
        for (double time = 0.0; time < end; time += STEP)
        {
            final double coefficient = Tide.coefficient(time);
            assertTrue(coefficient >= Tuning.TIDE_COEFFICIENT_MIN && coefficient <= Tuning.TIDE_COEFFICIENT_MAX);
        }
        final double spring = Tuning.TIDE_FIRST_SPRING_DAYS * Calendar.SECONDS_PER_DAY;
        final double cycle = Tuning.TIDE_SPRING_DAYS * Calendar.SECONDS_PER_DAY;
        for (double time = spring; time < end - cycle; time += cycle)
        {
            assertTrue(Tide.coefficient(time) >= Tuning.TIDE_COEFFICIENT_MEAN + Tuning.TIDE_SWING_SOLSTICE - PRECISION);
            assertTrue(Tide.coefficient(time + cycle / 2.0) <= Tuning.TIDE_COEFFICIENT_MEAN
                                                               - Tuning.TIDE_SWING_SOLSTICE
                                                               + PRECISION);
        }
    }

    /**
     * Test that the coefficient swings more around each equinox than around each solstice.
     */
    @Test
    void testEquinoxes()
    {
        final double solstices = Math.max(largestSwing(firstDay(Season.SUMMER)), largestSwing(firstDay(Season.WINTER)));

        assertTrue(largestSwing(firstDay(Season.SPRING)) > solstices);
        assertTrue(largestSwing(firstDay(Season.AUTUMN)) > solstices);
    }

    /**
     * Test that the level is continuous, also across midnight and the end of the year, and within the half range.
     */
    @Test
    void testLevelContinuous()
    {
        final double seconds = 60.0;
        final double highest = Tuning.TIDE_COEFFICIENT_MAX / 100.0 * Tuning.TIDE_HALF_RANGE;
        // The steepest slope of the cosine, with a margin for the slow change of the coefficient.
        final double largest = 1.1 * highest * 2.0 * Math.PI / PERIOD * seconds;
        final double start = Calendar.time(Calendar.DAYS_PER_YEAR - 20);
        final double end = Calendar.time(Calendar.DAYS_PER_YEAR + 20);
        double previous = Tide.level(start);
        for (double time = start + seconds; time < end; time += seconds)
        {
            final double level = Tide.level(time);
            assertEquals(previous, level, largest);
            assertTrue(Math.abs(level) <= Tide.halfRange(time));
            assertTrue(Math.abs(level) <= highest);
            previous = level;
        }
    }

    /**
     * Test that the high and low waters come in turn, half a period apart, none lost nor repeated between two days, and
     * that the level reaches the half range at each.
     */
    @Test
    void testWaters()
    {
        final int days = Calendar.DAYS_PER_YEAR + 1;
        final List<Tide.Water> waters = firstWaters(days);

        assertEquals(2.0 * days * Calendar.SECONDS_PER_DAY / PERIOD, waters.size(), 1.0);
        Tide.Water previous = null;
        for (final Tide.Water water : waters)
        {
            assertEquals(water.level(), Tide.level(water.time()), PRECISION);
            assertEquals(water.high() ? Tide.halfRange(water.time()) : -Tide.halfRange(water.time()), water.level());
            if (previous != null)
            {
                assertEquals(PERIOD / 2.0, water.time() - previous.time(), PRECISION);
                assertEquals(!previous.high(), water.high());
            }
            previous = water;
        }
        for (int day = 0; day < days; day++)
        {
            for (final Tide.Water water : Tide.waters(day))
            {
                assertEquals(day, Calendar.day(water.time()));
            }
        }
    }

    /**
     * Test that successive high waters are a period apart, so that the tide comes about 50 minutes later each day.
     */
    @Test
    void testHighWaters()
    {
        final List<Tide.Water> highs = firstWaters(Calendar.DAYS_PER_YEAR).stream().filter(Tide.Water::high).toList();
        final double delay = 2.0 * PERIOD - Calendar.SECONDS_PER_DAY;

        assertEquals(FIRST_HIGH, highs.get(0).time());
        assertEquals(50.0 * 60.0, delay, 5.0 * 60.0);
        for (int i = 2; i < highs.size(); i++)
        {
            assertEquals(PERIOD, highs.get(i).time() - highs.get(i - 1).time(), PRECISION);
            assertEquals(Calendar.SECONDS_PER_DAY + delay, highs.get(i).time() - highs.get(i - 2).time(), PRECISION);
        }
    }

    /**
     * Test the direction and the hours of the tide around each high and low water, also before the first high water.
     */
    @Test
    void testHours()
    {
        final double half = Tuning.TIDE_PERIOD_HOURS / 2.0;
        final double first = Tide.hoursSinceHigh(0.0);
        assertEquals(Tuning.TIDE_PERIOD_HOURS - Tuning.TIDE_FIRST_HIGH_HOURS, first, PRECISION);
        assertEquals(first >= half, Tide.isRising(0.0));

        for (final Tide.Water water : firstWaters(Calendar.DAYS_PER_YEAR))
        {
            final double after = water.time() + Calendar.SECONDS_PER_HOUR;
            final double sinceWater = water.high() ? Tide.hoursSinceHigh(after) : Tide.hoursSinceLow(after);
            final double sinceOther = water.high() ? Tide.hoursSinceLow(after) : Tide.hoursSinceHigh(after);

            assertEquals(!water.high(), Tide.isRising(after));
            assertEquals(!water.high(), Tide.level(after + 1.0) > Tide.level(after));
            assertEquals(1.0, sinceWater, PRECISION);
            assertEquals(1.0 + half, sinceOther, PRECISION);
        }
        assertFalse(Tide.isRising(FIRST_HIGH));
        assertEquals(0.0, Tide.hoursSinceHigh(FIRST_HIGH));
        assertTrue(Tide.isRising(FIRST_HIGH + PERIOD / 2.0));
        assertEquals(0.0, Tide.hoursSinceLow(FIRST_HIGH + PERIOD / 2.0));
    }

    /**
     * Test that the times and the days out of the calendar are refused.
     */
    @Test
    void testRefused()
    {
        for (final double time : new double[] {-1.0, Double.MAX_VALUE, Double.NaN, Double.POSITIVE_INFINITY})
        {
            assertThrows(IllegalArgumentException.class, () -> Tide.level(time));
            assertThrows(IllegalArgumentException.class, () -> Tide.halfRange(time));
            assertThrows(IllegalArgumentException.class, () -> Tide.coefficient(time));
            assertThrows(IllegalArgumentException.class, () -> Tide.isRising(time));
            assertThrows(IllegalArgumentException.class, () -> Tide.hoursSinceHigh(time));
            assertThrows(IllegalArgumentException.class, () -> Tide.hoursSinceLow(time));
        }
        assertThrows(IllegalArgumentException.class, () -> Tide.waters(-1));
    }

    /**
     * Test the height the player reads: 0 at the lowest low water of the largest coefficient, half of the range at mean
     * sea level, and never negative at any low water.
     */
    @Test
    void testHeight()
    {
        final double coefficient = Tuning.TIDE_COEFFICIENT_MEAN + Tuning.TIDE_SWING_EQUINOX;
        final double half = coefficient / 100.0 * Tuning.TIDE_HALF_RANGE;
        assertEquals(0.0, Tide.height(-half), PRECISION);
        assertEquals(half, Tide.height(0.0), PRECISION);
        assertEquals(2.0 * half, Tide.height(half), PRECISION);
        double lowest = half;
        double highest = half;
        for (final Tide.Water water : firstWaters(20 * Calendar.DAYS_PER_YEAR))
        {
            final double height = Tide.height(water.level());
            lowest = Math.min(lowest, height);
            highest = Math.max(highest, height);
        }
        assertTrue(lowest >= 0.0);
        assertEquals(0.0, lowest, 0.05);
        assertEquals(2.0 * half, highest, 0.05);
        // what the owner reads on the coast: from 0 to nearly 5 meters
        assertEquals(4.6, highest, 0.05);
    }
}
