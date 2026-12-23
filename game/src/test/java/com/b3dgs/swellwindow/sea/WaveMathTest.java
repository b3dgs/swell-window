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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.Utility;
import com.b3dgs.swellwindow.sea.WaveMath.BreakerType;
import com.b3dgs.swellwindow.sea.WaveMath.PeriodClass;
import com.b3dgs.swellwindow.sea.WaveMath.WindSide;
import com.b3dgs.swellwindow.sea.WaveMath.WindStrength;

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
    /** Rows worked out by hand: height (m), period (s), breaking height (m), breaking depth (m). */
    private static final double[][] BREAKING =
    {
        {0.0, 10.0, 0.0, 0.0},
        {0.5, 8.0, 0.8125, 1.0416},
        {1.0, 1.0, 0.6157, 0.7894},
        {1.0, 10.0, 1.5467, 1.9829},
        {2.0, 12.5, 2.9443, 3.7748},
        {3.0, 14.0, 4.2613, 5.4633}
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
     * Test the breaking height and depth on a table, and that a long period grows more on the bank.
     */
    @Test
    void testBreaking()
    {
        for (final double[] row : BREAKING)
        {
            final double height = WaveMath.breakingHeight(row[0], row[1]);
            assertEquals(row[2], height, 1.0E-4);
            assertEquals(row[3], WaveMath.breakingDepth(height), 1.0E-4);
            assertEquals(height, WaveMath.heldHeight(WaveMath.breakingDepth(height)), 1.0E-9);
        }
        assertTrue(WaveMath.breakingHeight(1.0, 16.0) > WaveMath.breakingHeight(1.0, 8.0));
    }

    /**
     * Test the surf similarity number on a table, and its type.
     */
    @Test
    void testIribarren()
    {
        assertEquals(0.2120, WaveMath.iribarren(0.02, 2.0, 12.0), 1.0E-4);
        assertEquals(0.7343, WaveMath.iribarren(0.06, 1.5, 12.0), 1.0E-4);
        assertEquals(12.3645, WaveMath.iribarren(0.5, 0.5, 14.0), 1.0E-4);

        assertSame(BreakerType.SPILLING, BreakerType.of(0.0));
        assertSame(BreakerType.SPILLING, BreakerType.of(Math.nextDown(Tuning.BREAKER_PLUNGING)));
        assertSame(BreakerType.PLUNGING, BreakerType.of(Tuning.BREAKER_PLUNGING));
        assertSame(BreakerType.PLUNGING, BreakerType.of(Tuning.BREAKER_SURGING));
        assertSame(BreakerType.SURGING, BreakerType.of(Math.nextUp(Tuning.BREAKER_SURGING)));
    }

    /**
     * Test the speed of a wave in shallow water and of its peel, faster as the angle closes.
     */
    @Test
    void testSpeeds()
    {
        assertEquals(0.0, WaveMath.shallowSpeed(0.0));
        assertEquals(4.4294, WaveMath.shallowSpeed(2.0), 1.0E-4);
        assertEquals(5.0, WaveMath.peelSpeed(5.0, 90.0), PRECISION);
        assertEquals(10.0, WaveMath.peelSpeed(5.0, 30.0), PRECISION);
        assertTrue(WaveMath.peelSpeed(5.0, 3.0) > 90.0);
    }

    /**
     * Test that the values without physical meaning are refused at breaking.
     */
    @Test
    void testBreakingRefused()
    {
        assertThrows(IllegalArgumentException.class, () -> WaveMath.breakingHeight(-1.0, 10.0));
        assertThrows(IllegalArgumentException.class, () -> WaveMath.breakingHeight(1.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> WaveMath.breakingDepth(-1.0));
        assertThrows(IllegalArgumentException.class, () -> WaveMath.heldHeight(-1.0));
        assertThrows(IllegalArgumentException.class, () -> WaveMath.shallowSpeed(-1.0));
        assertThrows(IllegalArgumentException.class, () -> WaveMath.iribarren(-1.0, 1.0, 10.0));
        assertThrows(IllegalArgumentException.class, () -> WaveMath.iribarren(0.1, 0.0, 10.0));
        assertThrows(IllegalArgumentException.class, () -> WaveMath.iribarren(0.1, 1.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> WaveMath.peelSpeed(-1.0, 45.0));
        assertThrows(IllegalArgumentException.class, () -> WaveMath.peelSpeed(1.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> WaveMath.peelSpeed(1.0, 90.1));
        assertThrows(IllegalArgumentException.class, () -> BreakerType.of(-1.0));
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
