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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.WaveMath.PeriodClass;
import com.b3dgs.swellwindow.WaveMath.WindSide;
import com.b3dgs.swellwindow.WaveMath.WindStrength;

/**
 * Test {@link WaveMath}.
 */
final class WaveMathTest
{
    /** Precision of the relations. */
    private static final double PRECISION = 1.0E-9;
    /** Rows worked out by hand: height (m), period (s), wavelength (m), power (kW/m), group speed (m/s). */
    private static final double[][] TABLE =
    {
        {1.0, 1.0, 1.56, 0.5, 0.78},
        {0.0, 5.0, 39.0, 0.0, 3.9},
        {2.0, 7.0, 76.44, 14.0, 5.46},
        {2.0, 10.0, 156.0, 20.0, 7.8},
        {2.0, 14.0, 305.76, 28.0, 10.92},
        {4.0, 20.0, 624.0, 160.0, 15.6}
    };
    /** Values that are not a period. */
    private static final double[] BAD_PERIODS =
    {
        0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY
    };

    /**
     * Test the constructor.
     * 
     * @throws ReflectiveOperationException If the constructor is not found.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        Utility.assertConstructorPrivate(WaveMath.class);
    }

    /**
     * Test the relations asked by the owner on a table.
     */
    @Test
    void testRelations()
    {
        for (final double[] row : TABLE)
        {
            assertEquals(row[2], WaveMath.wavelength(row[1]), PRECISION);
            assertEquals(row[3], WaveMath.power(row[0], row[1]), PRECISION);
            assertEquals(row[4], WaveMath.groupSpeed(row[1]), PRECISION);
        }
    }

    /**
     * Test that a 14 s swell carries twice the power of a 7 s one at equal height, and that twice the height carries
     * four times the power.
     */
    @Test
    void testPowerRatios()
    {
        for (double height = 0.5; height < 5.0; height += 0.5)
        {
            assertEquals(2.0 * WaveMath.power(height, 7.0), WaveMath.power(height, 14.0), PRECISION);
            assertEquals(4.0 * WaveMath.power(height, 7.0), WaveMath.power(2.0 * height, 7.0), PRECISION);
        }
    }

    /**
     * Test the class of period on both sides of each bound.
     */
    @Test
    void testPeriodClass()
    {
        assertSame(PeriodClass.WIND_SWELL, PeriodClass.of(Double.MIN_VALUE));
        assertSame(PeriodClass.WIND_SWELL, PeriodClass.of(Math.nextDown(Tuning.PERIOD_MID)));
        assertSame(PeriodClass.MID, PeriodClass.of(Tuning.PERIOD_MID));
        assertSame(PeriodClass.MID, PeriodClass.of(Math.nextDown(Tuning.PERIOD_GROUND)));
        assertSame(PeriodClass.GROUND_SWELL, PeriodClass.of(Tuning.PERIOD_GROUND));
    }

    /**
     * Test the class of wind speed on both sides of each bound.
     */
    @Test
    void testWindStrength()
    {
        assertSame(WindStrength.GLASSY, WindStrength.of(0.0));
        assertSame(WindStrength.GLASSY, WindStrength.of(Math.nextDown(Tuning.WIND_LIGHT)));
        assertSame(WindStrength.LIGHT, WindStrength.of(Tuning.WIND_LIGHT));
        assertSame(WindStrength.LIGHT, WindStrength.of(Math.nextDown(Tuning.WIND_MODERATE)));
        assertSame(WindStrength.MODERATE, WindStrength.of(Tuning.WIND_MODERATE));
        assertSame(WindStrength.MODERATE, WindStrength.of(Math.nextDown(Tuning.WIND_STRONG)));
        assertSame(WindStrength.STRONG, WindStrength.of(Tuning.WIND_STRONG));
    }

    /**
     * Test the side of the wind on both sides of each bound, for both signs and with whole turns added.
     */
    @Test
    void testWindSide()
    {
        for (final double sign : new double[] {-1.0, 1.0})
        {
            assertSame(WindSide.ONSHORE, WindSide.of(sign * 0.0));
            assertSame(WindSide.ONSHORE, WindSide.of(sign * Math.nextDown(Tuning.WIND_CROSS_ANGLE)));
            assertSame(WindSide.CROSS_SHORE, WindSide.of(sign * Tuning.WIND_CROSS_ANGLE));
            assertSame(WindSide.CROSS_SHORE, WindSide.of(sign * Math.nextDown(Tuning.WIND_OFFSHORE_ANGLE)));
            assertSame(WindSide.OFFSHORE, WindSide.of(sign * Tuning.WIND_OFFSHORE_ANGLE));
            assertSame(WindSide.OFFSHORE, WindSide.of(sign * 180.0));
            assertSame(WindSide.ONSHORE, WindSide.of(sign * 360.0));
            assertSame(WindSide.OFFSHORE, WindSide.of(sign * 540.0));
        }
    }

    /**
     * Test that the values without physical meaning are refused.
     */
    @Test
    void testRefused()
    {
        for (final double period : BAD_PERIODS)
        {
            assertThrows(IllegalArgumentException.class, () -> WaveMath.wavelength(period));
            assertThrows(IllegalArgumentException.class, () -> WaveMath.power(1.0, period));
            assertThrows(IllegalArgumentException.class, () -> WaveMath.groupSpeed(period));
            assertThrows(IllegalArgumentException.class, () -> PeriodClass.of(period));
        }
        for (final double value : new double[] {-1.0, Double.NaN, Double.POSITIVE_INFINITY})
        {
            assertThrows(IllegalArgumentException.class, () -> WaveMath.power(value, 1.0));
            assertThrows(IllegalArgumentException.class, () -> WindStrength.of(value));
        }
        assertThrows(IllegalArgumentException.class, () -> WindSide.of(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> WindSide.of(Double.NEGATIVE_INFINITY));
    }
}
