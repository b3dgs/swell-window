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
package com.b3dgs.swellwindow.beach;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.RatingBounds;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.TideWindow;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.sea.WaveMath.BreakerType;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * Test {@link BreakReport}: the wave on the bank at a level of the tide.
 */
final class BreakReportTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-9;
    /** No wind. */
    private static final Wind GLASSY = new Wind(0.0, 0.0);
    /** A clean swell. */
    private static final Swell SWELL = new Swell(1.3, 11.0, 0.0);
    /** A formed bank that peels to the left. */
    private static final Bank FORMED = new Bank(130.0, 1.0, 0.8, PeelSide.LEFT, 2.4, 0.0);
    /** A straight bank. */
    private static final Bank STRAIGHT = new Bank(130.0, 1.0, 0.0, PeelSide.LEFT, 1.0, 0.0);
    /** Every kind of bank: straight or formed, far or welded. */
    private static final List<Bank> BANKS = List.of(FORMED,
                                                    STRAIGHT,
                                                    new Bank(130.0, 1.0, 1.0, PeelSide.BOTH, 2.6, 0.0),
                                                    new Bank(130.0, 1.0, 1.0, PeelSide.RIGHT, 2.6, 20.0),
                                                    new Bank(240.0, 2.4, 0.1, PeelSide.RIGHT, 3.0, 0.0),
                                                    new Bank(80.0, 0.3, 0.2, PeelSide.LEFT, 0.5, 0.0));

    /**
     * Get the report of a wave on a bank.
     * 
     * @param bank The bank.
     * @param swell The wave.
     * @param level The level of the tide, in meters.
     * @param wind The wind.
     * @return The report.
     */
    private static BreakReport report(Bank bank, Swell swell, double level, Wind wind)
    {
        return new Beach(List.of(bank), Tuning.BEACH_FACE_SLOPE).report(0, swell, level, wind, Tuning.SURFER_SPEED);
    }

    /**
     * Test where a wave breaks as the tide falls: on the beach at high tide, on the bar in the window, at once when the
     * bar is nearly dry, and that a storm wave breaks before the bar.
     */
    @Test
    void testZones()
    {
        final TideWindow window = report(FORMED, SWELL, 0.0, GLASSY).window();
        assertTrue(window.low() < window.high());

        final BreakReport high = report(FORMED, SWELL, window.high() + 0.01, GLASSY);
        assertSame(BreakZone.SHORE, high.zone());
        assertTrue(high.position() < 60.0);
        for (double part = 0.01; part < 1.0; part += 0.07)
        {
            final double level = Curve.mix(window.low(), window.high(), part);
            final BreakReport bar = report(FORMED, SWELL, level, GLASSY);
            assertSame(BreakZone.BAR, bar.zone());
            assertTrue(bar.position() >= FORMED.distance());
        }
        assertSame(BreakZone.SHALLOW, report(FORMED, SWELL, window.low() - 0.01, GLASSY).zone());
        assertSame(BreakZone.OUTSIDE, report(FORMED, new Swell(6.0, 15.0, 0.0), 0.0, GLASSY).zone());
    }

    /**
     * Test the height, the depth and the type of the break, and what the wind changes to the depth.
     */
    @Test
    void testBreak()
    {
        final BreakReport clean = report(FORMED, SWELL, 0.5, GLASSY);
        final double height = WaveMath.breakingHeight(SWELL.height(), SWELL.period());

        assertEquals(height, clean.height());
        assertEquals(WaveMath.breakingDepth(height), clean.depth(), PRECISION);
        assertEquals(WaveMath.peelSpeed(WaveMath.shallowSpeed(clean.depth()), clean.angle()), clean.speed());
        assertSame(BreakerType.PLUNGING, clean.type());
        assertSame(BreakerType.SPILLING, report(STRAIGHT, SWELL, 0.5, GLASSY).type());
        assertTrue(report(FORMED, SWELL, 0.5, new Wind(0.0, 15.0)).position() > clean.position());
        assertTrue(report(FORMED, SWELL, 0.5, new Wind(180.0, 15.0)).position() < clean.position());
        final Beach steep = new Beach(List.of(FORMED), 1.0);
        final BreakReport surging = steep.report(0, new Swell(0.3, 14.0, 0.0), 2.0, GLASSY, Tuning.SURFER_SPEED);
        assertSame(BreakerType.SURGING, surging.type());
        assertEquals(0.0, surging.rating());
    }

    /**
     * Test that a formed bank opens and a straight one closes out, for a surfer fast enough.
     */
    @Test
    void testOpen()
    {
        assertTrue(report(FORMED, SWELL, 0.5, GLASSY).open());
        assertFalse(report(STRAIGHT, SWELL, 0.5, GLASSY).open());
        assertFalse(new Beach(List.of(FORMED), Tuning.BEACH_FACE_SLOPE).report(0, SWELL, 0.5, GLASSY, 1.0).open());
    }

    /**
     * Test the side of the peel: the one of the bank, and the one the swell runs to on a peak or a straight beach.
     */
    @Test
    void testSide()
    {
        final Bank peak = BANKS.get(2);
        final Swell fromPositive = new Swell(1.3, 11.0, 30.0);
        final Swell fromNegative = new Swell(1.3, 11.0, -30.0);

        assertSame(PeelSide.LEFT, report(FORMED, fromPositive, 0.5, GLASSY).side());
        assertSame(PeelSide.BOTH, report(peak, SWELL, 0.5, GLASSY).side());
        assertSame(PeelSide.RIGHT, report(peak, fromPositive, 0.5, GLASSY).side());
        assertSame(PeelSide.LEFT, report(peak, fromNegative, 0.5, GLASSY).side());
        assertSame(PeelSide.RIGHT, report(FORMED, fromPositive, 3.0, GLASSY).side());
        assertTrue(report(FORMED, fromNegative, 0.5, GLASSY).angle() > report(FORMED, SWELL, 0.5, GLASSY).angle());
    }

    /**
     * Test the peel angle: more with the shape and a swell that helps, less with a long period, in its bounds.
     */
    @Test
    void testPeelAngle()
    {
        assertEquals(Tuning.PEEL_STRAIGHT, BreakReport.peelAngle(0.0, 12.0, 0.0), PRECISION);
        assertEquals(Tuning.PEEL_STRAIGHT + Tuning.PEEL_SHOAL, BreakReport.peelAngle(1.0, 8.0, 0.0), PRECISION);
        assertTrue(BreakReport.peelAngle(1.0, 16.0, 0.0) < BreakReport.peelAngle(1.0, 12.0, 0.0));
        assertEquals(Tuning.PEEL_STRAIGHT + Tuning.PEEL_DIRECTION * 20.0,
                     BreakReport.peelAngle(0.0, 12.0, 20.0),
                     PRECISION);
        assertEquals(Tuning.PEEL_STRAIGHT, BreakReport.peelAngle(0.0, 12.0, -20.0), PRECISION);
        assertEquals(90.0, BreakReport.peelAngle(1.0, 8.0, 180.0), PRECISION);
    }

    /**
     * Test the rule of the owner: an onshore wind, moderate or more, always gives a bad surf, whatever the bank, the
     * swell and the tide.
     */
    @Test
    void testBadWind()
    {
        for (final Bank bank : BANKS)
        {
            for (double level = -2.3; level <= 2.3; level += 0.2)
            {
                for (double height = 0.5; height < 5.0; height += 0.5)
                {
                    for (double direction = -59.0; direction <= 59.0; direction += 29.5)
                    {
                        final Wind wind = new Wind(direction, Tuning.WIND_MODERATE);
                        final BreakReport report = report(bank, new Swell(height, 12.0, 0.0), level, wind);
                        assertTrue(report.rating() < RatingBounds.RATING_POOR);
                    }
                }
            }
        }
    }

    /**
     * Test the rule of the owner: a good wind is not enough, the bank and the tide decide.
     */
    @Test
    void testGoodWind()
    {
        final double level = 0.5;

        assertTrue(report(FORMED, SWELL, level, GLASSY).rating() >= RatingBounds.RATING_GOOD);
        assertTrue(report(STRAIGHT, SWELL, level, GLASSY).rating() < RatingBounds.RATING_POOR);
        assertTrue(report(FORMED, SWELL, 2.3, GLASSY).rating() < RatingBounds.RATING_POOR);
        assertTrue(report(FORMED, SWELL, -2.3, GLASSY).rating() < RatingBounds.RATING_POOR);
        assertTrue(report(FORMED, new Swell(0.2, 8.0, 0.0), level, GLASSY).rating() < RatingBounds.RATING_POOR);
    }

    /**
     * Test that the values without physical meaning are refused.
     */
    @Test
    void testRefused()
    {
        final Beach beach = new Beach(List.of(FORMED), Tuning.BEACH_FACE_SLOPE);
        final Swell none = new Swell(0.0, 10.0, 0.0);
        assertThrows(IllegalArgumentException.class, () -> beach.report(0, none, 0.0, GLASSY, 10.0));
        assertThrows(IllegalArgumentException.class, () -> beach.report(0, SWELL, Double.NaN, GLASSY, 10.0));
        assertThrows(IllegalArgumentException.class, () -> beach.report(0, SWELL, 0.0, GLASSY, 0.0));
        assertThrows(IllegalArgumentException.class, () -> beach.report(1, SWELL, 0.0, GLASSY, 10.0));
    }
}
