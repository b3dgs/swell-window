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
package com.b3dgs.swellwindow.lookout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Calendar;

/**
 * Test {@link LookoutSun}: where it is by the hour and by the season.
 */
final class LookoutSunTest
{
    /** The day the sun sets due west. */
    private static final int SPRING = (int) LookoutTuning.EQUINOX;
    /** The longest day. */
    private static final int SUMMER = SPRING + 90;
    /** The shortest day. */
    private static final int WINTER = SPRING + 270;
    /** Precision of an angle, in degrees. */
    private static final double PRECISION = 1.0;

    /**
     * Get the sun at a time.
     * 
     * @param day The day of the year, from 0.
     * @param hour The hour.
     * @return The sun.
     */
    private static LookoutSun at(int day, double hour)
    {
        final LookoutSun sun = new LookoutSun();
        sun.set((day * 24.0 + hour) * Calendar.SECONDS_PER_HOUR);
        return sun;
    }

    /**
     * Test a day: the sun rises behind the eye, over the land, is high at noon and sets over the sea.
     */
    @Test
    void testDay()
    {
        final LookoutSun morning = at(SPRING, 9.0);
        assertTrue(morning.getAltitude() > 0.0);
        assertTrue(Math.abs(morning.getAway()) > 90.0);
        assertTrue(morning.getColumn() < -LookoutTuning.WIDTH);
        assertTrue(at(SPRING, 13.0).getRow() < 0.0);

        double row = Double.NEGATIVE_INFINITY;
        for (double hour = 16.5; hour < LookoutTuning.SUNSET; hour += 0.25)
        {
            final LookoutSun sun = at(SPRING, hour);
            assertTrue(sun.getRow() > row, "row at " + hour);
            assertEquals(1.0, sun.getLight(), hour < 18.8 ? 0.0 : 1.0);
            row = sun.getRow();
        }
        final LookoutSun evening = at(SPRING, LookoutTuning.SUNSET);
        assertEquals(0.0, evening.getAltitude(), PRECISION);
        assertEquals(LookoutTuning.HORIZON, evening.getRow(), LookoutTuning.SUN_RADIUS);
        assertEquals(0.0, evening.getAway(), PRECISION);
        assertEquals(0.0, at(SPRING, LookoutTuning.SUNSET + 0.5).getLight(), 0.0);
        assertEquals(0.0, at(SPRING, LookoutTuning.SUNRISE - 0.5).getLight(), 0.0);
    }

    /**
     * Test the seasons: the sun sets at the hour of the light all the year, to the left in winter, to the right in
     * summer, and is higher at noon in summer.
     */
    @Test
    void testSeasons()
    {
        for (final int day : new int[] {SPRING, SUMMER, WINTER})
        {
            assertEquals(0.0, at(day, LookoutTuning.SUNSET).getAltitude(), PRECISION);
            assertEquals(0.0, at(day, LookoutTuning.SUNRISE).getAltitude(), PRECISION);
        }
        assertTrue(at(SUMMER, LookoutTuning.SUNSET).getAway() > 30.0);
        assertTrue(at(WINTER, LookoutTuning.SUNSET).getAway() < -30.0);
        assertTrue(at(WINTER, LookoutTuning.SUNSET).getColumn() < at(SPRING, LookoutTuning.SUNSET).getColumn());
        final double noon = (LookoutTuning.SUNRISE + LookoutTuning.SUNSET) / 2.0;
        final double latitude = 90.0 - LookoutTuning.LATITUDE;
        assertEquals(latitude, at(SPRING, noon).getAltitude(), PRECISION);
        assertEquals(latitude + LookoutTuning.TILT, at(SUMMER, noon).getAltitude(), PRECISION);
        assertEquals(latitude - LookoutTuning.TILT, at(WINTER, noon).getAltitude(), PRECISION);
    }
}
