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
package com.b3dgs.swellwindow.settings;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Test {@link Units}.
 */
final class UnitsTest
{
    /** Precision of a conversion. */
    private static final double PRECISION = 1.0E-9;
    /** Last speed of each force of the Beaufort scale but the last, in knots. */
    private static final int[] LIMITS =
    {
        0, 3, 6, 10, 16, 21, 27, 33, 40, 47, 55, 63
    };

    /**
     * Test both sides of each limit of the Beaufort scale.
     */
    @Test
    void testBeaufort()
    {
        final Units units = Units.DEFAULT.with(WindUnit.BEAUFORT);
        for (int force = 0; force < LIMITS.length; force++)
        {
            final double last = LIMITS[force];
            assertEquals(force, Units.beaufort(last));
            assertEquals(force, Units.beaufort(last + 0.4));
            assertEquals(force + 1, Units.beaufort(last + 0.6));
            assertEquals(force + 1.0, units.toWind(last + 1.0));
        }
        assertEquals(12, Units.beaufort(120.0));
    }

    /**
     * Test the conversions of known values.
     */
    @Test
    void testKnown()
    {
        final Units other = new Units(WindUnit.KILOMETERS, HeightUnit.FEET, TemperatureUnit.FAHRENHEIT);
        assertEquals(18.52, other.toWind(10.0), PRECISION);
        assertEquals(3.28, other.toHeight(1.0), 0.005);
        assertEquals(1.0, other.toHeight(0.3048), PRECISION);
        assertEquals(32.0, other.toTemperature(0.0), PRECISION);
        assertEquals(212.0, other.toTemperature(100.0), PRECISION);
        assertEquals(-40.0, other.toTemperature(-40.0), PRECISION);
    }

    /**
     * Test that the default units are those of the simulation.
     */
    @Test
    void testDefault()
    {
        assertEquals(9.3, Units.DEFAULT.toWind(9.3));
        assertEquals(2.2, Units.DEFAULT.toHeight(2.2));
        assertEquals(12.5, Units.DEFAULT.toTemperature(12.5));
    }

    /**
     * Test that a change of unit leaves the others.
     */
    @Test
    void testWith()
    {
        final Units expected = new Units(WindUnit.BEAUFORT, HeightUnit.FEET, TemperatureUnit.FAHRENHEIT);
        assertEquals(expected,
                     Units.DEFAULT.with(TemperatureUnit.FAHRENHEIT)
                                  .with(HeightUnit.FEET)
                                  .with(WindUnit.BEAUFORT));
        assertEquals(Units.DEFAULT,
                     expected.with(WindUnit.KNOTS).with(HeightUnit.METERS).with(TemperatureUnit.CELSIUS));
    }
}
