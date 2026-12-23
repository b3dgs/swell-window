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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.WaveMath.WindSide;
import com.b3dgs.swellwindow.sea.WaveMath.WindStrength;

/**
 * Test {@link Wind}.
 */
final class WindTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-9;

    /**
     * Assert the direction and the speed of a wind.
     * 
     * @param direction The expected direction, in degrees.
     * @param speed The expected speed, in knots.
     * @param wind The wind.
     */
    private static void assertWind(double direction, double speed, Wind wind)
    {
        assertEquals(direction, wind.direction(), PRECISION);
        assertEquals(speed, wind.speed(), PRECISION);
    }

    /**
     * Test the components: from the ocean at 0, from the positive side at 90, from the land at 180.
     */
    @Test
    void testComponents()
    {
        assertEquals(10.0, new Wind(0.0, 10.0).onshore(), PRECISION);
        assertEquals(0.0, new Wind(0.0, 10.0).along(), PRECISION);
        assertEquals(10.0, new Wind(90.0, 10.0).along(), PRECISION);
        assertEquals(-10.0, new Wind(180.0, 10.0).onshore(), PRECISION);
        assertWind(0.0, 0.0, Wind.of(0.0, 0.0));
        for (double direction = -170.0; direction <= 180.0; direction += 10.0)
        {
            final Wind wind = new Wind(direction, 7.0);
            assertWind(direction, 7.0, Wind.of(wind.along(), wind.onshore()));
        }
    }

    /**
     * Test the sum of two winds and the way from one to the other.
     */
    @Test
    void testPlusMix()
    {
        final Wind ocean = new Wind(0.0, 10.0);
        final Wind side = new Wind(90.0, 10.0);

        assertWind(45.0, 10.0 * Math.sqrt(2.0), ocean.plus(side));
        assertWind(0.0, 4.0, ocean.plus(new Wind(180.0, 6.0)));
        assertWind(0.0, 10.0, ocean.mix(side, 0.0));
        assertWind(45.0, 5.0 * Math.sqrt(2.0), ocean.mix(side, 0.5));
        assertWind(90.0, 10.0, ocean.mix(side, 1.0));
    }

    /**
     * Test the classes of a wind.
     */
    @Test
    void testClasses()
    {
        final Wind wind = new Wind(180.0, Tuning.WIND_LIGHT);

        assertSame(WindSide.OFFSHORE, wind.side());
        assertSame(WindStrength.LIGHT, wind.strength());
    }

    /**
     * Test that the values without physical meaning are refused.
     */
    @Test
    void testRefused()
    {
        assertThrows(IllegalArgumentException.class, () -> new Wind(Double.NaN, 1.0));
        assertThrows(IllegalArgumentException.class, () -> new Wind(0.0, -1.0));
        assertThrows(IllegalArgumentException.class, () -> new Wind(0.0, Double.POSITIVE_INFINITY));
    }
}
