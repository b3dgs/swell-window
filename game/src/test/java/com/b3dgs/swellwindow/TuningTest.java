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
package com.b3dgs.swellwindow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Test the rules the numbers of {@link Tuning} must keep whatever their values.
 */
final class TuningTest
{
    /** Largest angle from the normal to the beach, in degrees. */
    private static final double HALF_TURN = 180.0;

    /**
     * Assert that numbers are over zero and strictly growing.
     * 
     * @param values The numbers.
     */
    private static void assertGrowing(double... values)
    {
        double previous = 0.0;
        for (final double value : values)
        {
            assertTrue(value > previous, value + " is not over " + previous);
            previous = value;
        }
    }

    /**
     * Test the constructor.
     * 
     * @throws ReflectiveOperationException If the constructor is not found.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        Utility.assertConstructorPrivate(Tuning.class);
    }

    /**
     * Test that the year is cut in whole seasons and that the slow changes are compressed.
     */
    @Test
    void testCalendar()
    {
        assertEquals(0, Tuning.CALENDAR_MONTHS % Season.values().length);
        assertTrue(Tuning.CALENDAR_MONTH_DAYS > 0);
        assertTrue(Tuning.CALENDAR_WINTER_MONTH >= 1 && Tuning.CALENDAR_WINTER_MONTH <= Tuning.CALENDAR_MONTHS);
        assertTrue(Tuning.CALENDAR_COMPRESSION > 1.0);
    }

    /**
     * Test that the bounds of the classes are in order.
     */
    @Test
    void testClasses()
    {
        assertGrowing(Tuning.PERIOD_MID, Tuning.PERIOD_GROUND);
        assertGrowing(Tuning.WIND_LIGHT, Tuning.WIND_MODERATE, Tuning.WIND_STRONG);
        assertGrowing(Tuning.WIND_CROSS_ANGLE, Tuning.WIND_OFFSHORE_ANGLE, HALF_TURN);
    }

    /**
     * Test the rules of the weather: the drifts divide the year, a regime lasts longer than its change, the longest
     * waves come first, and the hours of the breezes are in order in the day.
     */
    @Test
    void testWeather()
    {
        assertEquals(0, Calendar.DAYS_PER_YEAR % Tuning.WATER_DRIFT_DAYS);
        assertEquals(0, Calendar.DAYS_PER_YEAR % Tuning.AIR_DRIFT_DAYS);
        assertGrowing(Tuning.SYNOPTIC_CHANGE_HOURS / 24.0, Tuning.SYNOPTIC_DAYS_MIN, Tuning.SYNOPTIC_DAYS_MAX);
        assertGrowing(Tuning.SWELL_TAIL, 1.0, Tuning.SWELL_FORERUNNER);
        assertGrowing(Tuning.SWELL_REST_HEIGHT, Tuning.SWELL_FLAT_HEIGHT, Tuning.SWELL_HEIGHT_MAX);
        assertGrowing(1.0 - Tuning.SWELL_GAP_SPREAD, 1.0);
        assertGrowing(1.0 - Tuning.SWELL_DISTANCE_SPREAD, 1.0);
        assertGrowing(1.0 - Tuning.SWELL_STORM_SPREAD, 1.0);
        assertGrowing(Tuning.BREEZE_LAND_START_HOUR, Tuning.BREEZE_LAND_END_HOUR);
        assertGrowing(Tuning.BREEZE_SEA_HOUR_MIN,
                      Tuning.BREEZE_SEA_HOUR,
                      Tuning.BREEZE_SEA_HOUR_MAX,
                      Tuning.BREEZE_SEA_FADE_HOUR,
                      Tuning.BREEZE_SEA_END_HOUR,
                      24.0);
        assertGrowing(Tuning.WATER_COLD, Tuning.WATER_WARM);
    }

    /**
     * Test the rules of the banks and the waves: the bounds are in order, the bars stay over the outer bed and the
     * slopes over its slope.
     */
    @Test
    void testBanks()
    {
        assertGrowing(Tuning.BANK_DISTANCE_MIN,
                      Tuning.BANK_DISTANCE_BUILT,
                      Tuning.BANK_DISTANCE_MAX,
                      Tuning.BEACH_OUTER_LINE);
        assertGrowing(Tuning.BANK_CREST_MIN, Tuning.BANK_CREST_BUILT, Tuning.BANK_CREST_MAX);
        assertTrue(Tuning.BANK_CREST_MIN < Tuning.BEACH_OUTER_SLOPE * Tuning.BANK_DISTANCE_MIN);
        assertTrue(Tuning.BANK_CREST_MAX < Tuning.BEACH_OUTER_SLOPE * Tuning.BANK_DISTANCE_MAX);
        assertGrowing(Tuning.BEACH_OUTER_SLOPE, Tuning.BANK_SLOPE_STRAIGHT, Tuning.BANK_SLOPE_FORMED);
        assertGrowing(Tuning.BEACH_OUTER_SLOPE, Tuning.BEACH_FACE_SLOPE);
        assertGrowing(Tuning.BANK_POWER_CALM, Tuning.BANK_POWER_STORM, Tuning.BANK_POWER_FULL);
        assertGrowing(Tuning.BREAKER_PLUNGING, Tuning.BREAKER_SURGING);
        assertGrowing(Tuning.RATING_POOR, Tuning.RATING_GOOD, 1.0);
        assertGrowing(Tuning.SET_WAVES_MIN, Tuning.SET_WAVES_MAX);
        assertGrowing(Tuning.SET_LULL_MIN, Tuning.SET_LULL_MAX);
        assertGrowing(1.0 + Tuning.SET_HEIGHT_SPREAD, Tuning.SET_LARGEST_MIN, Tuning.SET_LARGEST_MAX);
        assertGrowing(Tuning.RIP_HOURS, Tuning.TIDE_PERIOD_HOURS / 2.0);
    }

    /**
     * Test that the widest swings of the tide stay within the bounds of the coefficient, and that the first high water
     * is within the first period.
     */
    @Test
    void testTide()
    {
        assertGrowing(Tuning.TIDE_COEFFICIENT_MIN, Tuning.TIDE_COEFFICIENT_MEAN, Tuning.TIDE_COEFFICIENT_MAX);
        assertGrowing(Tuning.TIDE_SWING_SOLSTICE, Tuning.TIDE_SWING_EQUINOX);
        assertTrue(Tuning.TIDE_COEFFICIENT_MEAN - Tuning.TIDE_SWING_EQUINOX >= Tuning.TIDE_COEFFICIENT_MIN);
        assertTrue(Tuning.TIDE_COEFFICIENT_MEAN + Tuning.TIDE_SWING_EQUINOX <= Tuning.TIDE_COEFFICIENT_MAX);
        assertTrue(Tuning.TIDE_FIRST_HIGH_HOURS >= 0.0);
        assertTrue(Tuning.TIDE_FIRST_HIGH_HOURS < Tuning.TIDE_PERIOD_HOURS);
        assertGrowing(Tuning.TIDE_HALF_RANGE);
    }
}
