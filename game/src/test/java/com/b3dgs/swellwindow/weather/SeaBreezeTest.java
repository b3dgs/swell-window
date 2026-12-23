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
package com.b3dgs.swellwindow.weather;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * Test {@link SeaBreeze}.
 */
final class SeaBreezeTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-9;
    /** Start of the day of the breeze, in seconds. */
    private static final double MIDNIGHT = Calendar.time(200);

    /**
     * Get a time of the day.
     * 
     * @param hour The hour from midnight.
     * @return The time, in seconds.
     */
    private static double at(double hour)
    {
        return MIDNIGHT + hour * Calendar.SECONDS_PER_HOUR;
    }

    /**
     * Test that the breeze builds from its start, holds, then fades to its end, from its direction.
     */
    @Test
    void testDay()
    {
        final double start = Tuning.BREEZE_SEA_HOUR_MIN;
        final SeaBreeze breeze = new SeaBreeze(at(start), 10.0, 12.0);
        final double built = start + Tuning.BREEZE_SEA_RISE_HOURS;

        assertEquals(0.0, breeze.wind(MIDNIGHT).speed());
        assertEquals(0.0, breeze.wind(at(start)).speed());
        assertEquals(6.0, breeze.wind(at(start + Tuning.BREEZE_SEA_RISE_HOURS / 2.0)).speed(), PRECISION);
        assertEquals(12.0, breeze.wind(at(built)).speed(), PRECISION);
        assertEquals(12.0, breeze.wind(at(Tuning.BREEZE_SEA_FADE_HOUR)).speed(), PRECISION);
        assertTrue(breeze.wind(at(Tuning.BREEZE_SEA_FADE_HOUR + 1.0)).speed() < 12.0);
        assertEquals(0.0, breeze.wind(at(Tuning.BREEZE_SEA_END_HOUR)).speed(), PRECISION);
        assertEquals(10.0, breeze.wind(at(built)).direction());
    }
}
