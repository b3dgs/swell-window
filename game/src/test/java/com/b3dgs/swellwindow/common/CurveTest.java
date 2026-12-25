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
package com.b3dgs.swellwindow.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Test {@link Curve}.
 */
final class CurveTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-9;

    /**
     * Get the middle of a season of the second year.
     * 
     * @param season The season.
     * @return The time, in seconds.
     */
    private static double middle(Season season)
    {
        final double days = (season.getFirstMonth() - 1 + Season.MONTHS / 2.0) * Tuning.CALENDAR_MONTH_DAYS;
        return Calendar.time(Calendar.DAYS_PER_YEAR) + days * Calendar.SECONDS_PER_DAY;
    }

    /**
     * Test the constructor.
     * 
     * @throws ReflectiveOperationException If the constructor is not found.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        Utility.assertConstructorPrivate(Curve.class);
    }

    /**
     * Test the way between two values and the range.
     */
    @Test
    void testMixClamp()
    {
        assertEquals(2.0, Curve.mix(2.0, 6.0, 0.0));
        assertEquals(3.0, Curve.mix(2.0, 6.0, 0.25));
        assertEquals(6.0, Curve.mix(2.0, 6.0, 1.0));
        assertEquals(1.0, Curve.clamp(0.0, 1.0, 2.0));
        assertEquals(1.5, Curve.clamp(1.5, 1.0, 2.0));
        assertEquals(2.0, Curve.clamp(3.0, 1.0, 2.0));
        assertEquals(1, Curve.clamp(0, 1, 3));
        assertEquals(2, Curve.clamp(2, 1, 3));
        assertEquals(3, Curve.clamp(4, 1, 3));
    }

    /**
     * Test the colors between two others, each component on its own and without the opacity.
     */
    @Test
    void testMixColor()
    {
        assertEquals(0x102030, Curve.mixColor(0x102030, 0xF0E0D0, 0.0));
        assertEquals(0xF0E0D0, Curve.mixColor(0xFF102030, 0xFFF0E0D0, 1.0));
        assertEquals(0x808080, Curve.mixColor(0x102030, 0xF0E0D0, 0.5));
        assertEquals(0x4000FF, Curve.mixColor(0x0000FF, 0xFF00FF, 0.25));
    }

    /**
     * Test that the smooth way always grows between its flat ends.
     */
    @Test
    void testSmooth()
    {
        assertEquals(0.0, Curve.smooth(-1.0));
        assertEquals(0.0, Curve.smooth(0.0));
        assertEquals(0.5, Curve.smooth(0.5));
        assertEquals(1.0, Curve.smooth(1.0));
        assertEquals(1.0, Curve.smooth(2.0));
        double previous = 0.0;
        for (double part = 0.01; part < 1.0; part += 0.01)
        {
            assertTrue(Curve.smooth(part) > previous);
            previous = Curve.smooth(part);
        }
        assertEquals(0.0, Curve.smoothSlope(0.0));
        assertEquals(1.5, Curve.smoothSlope(0.5));
        assertEquals(0.0, Curve.smoothSlope(1.0));
    }

    /**
     * Test that a yearly value goes from its start to its opposite and back.
     */
    @Test
    void testYearly()
    {
        final double year = Calendar.time(Calendar.DAYS_PER_YEAR);

        assertEquals(12.0, Curve.yearly(12.0, 22.0, 0.25, year / 4.0), PRECISION);
        assertEquals(17.0, Curve.yearly(12.0, 22.0, 0.25, year / 2.0), PRECISION);
        assertEquals(22.0, Curve.yearly(12.0, 22.0, 0.25, year * 3.0 / 4.0), PRECISION);
        assertEquals(17.0, Curve.yearly(12.0, 22.0, 0.25, year), PRECISION);
    }

    /**
     * Test that a seasonal value has its extremes in the middle of winter and summer, and its mean in between.
     */
    @Test
    void testSeasonal()
    {
        assertEquals(1.0, Curve.seasonal(1.0, 3.0, middle(Season.WINTER)), PRECISION);
        assertEquals(2.0, Curve.seasonal(1.0, 3.0, middle(Season.SPRING)), PRECISION);
        assertEquals(3.0, Curve.seasonal(1.0, 3.0, middle(Season.SUMMER)), PRECISION);
        assertEquals(2.0, Curve.seasonal(1.0, 3.0, middle(Season.AUTUMN)), PRECISION);
    }
}
