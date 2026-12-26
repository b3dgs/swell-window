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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.Weather;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * Test {@link Beach}.
 */
final class BeachTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-6;
    /** Width of a unit, in meters. */
    private static final double WIDTH = Tuning.BEACH_UNIT_WIDTH;
    /** Distance from a shoal to its channel, in meters. */
    private static final double AWAY = Tuning.BANK_CHANNEL_PLACE * WIDTH;
    /** A beach with a bank of each side, and a straight one. */
    private static final Beach BEACH = new Beach(List.of(new Bank(130.0, 1.0, 0.8, PeelSide.LEFT, 2.4, 10.0),
                                                         new Bank(150.0, 1.2, 0.6, PeelSide.RIGHT, 2.5, -20.0),
                                                         new Bank(120.0, 0.9, 0.9, PeelSide.BOTH, 2.3, 0.0),
                                                         new Bank(200.0, 2.0, 0.0, PeelSide.BOTH, 2.0, 0.0)),
                                                 Tuning.BEACH_FACE_SLOPE);

    /**
     * Create conditions.
     * 
     * @param height The height of the swell, in meters.
     * @param direction The direction of the swell, in degrees.
     * @param wind The wind.
     * @return The conditions.
     */
    private static Conditions conditions(double height, double direction, Wind wind)
    {
        final Swell swell = new Swell(height, 11.0, direction);
        return new Conditions(swell, List.of(), new Swell(0.0, 4.0, 0.0), wind, 15.0, 15.0);
    }

    /**
     * Get the time of a water of day 0.
     * 
     * @param high <code>true</code> for a high water, <code>false</code> for a low one.
     * @return The time, in seconds.
     */
    private static double water(boolean high)
    {
        return Tide.waters(0).stream().filter(water -> water.high() == high).findFirst().orElseThrow().time();
    }

    /**
     * Test the units, their shoals and their channels, on the side of the peel, and that the row repeats.
     */
    @Test
    void testUnits()
    {
        assertEquals(4, BEACH.getBanks().size());
        assertEquals(4.0 * WIDTH, BEACH.getLength());
        assertEquals(WIDTH / 2.0 + 10.0, BEACH.shoal(0), PRECISION);
        for (int unit = 0; unit < 4; unit++)
        {
            assertEquals(unit, BEACH.unit(BEACH.shoal(unit)));
            assertEquals(unit, BEACH.unit(BEACH.shoal(unit) - BEACH.getLength()));
            assertSame(Relief.SHOAL, BEACH.relief(BEACH.shoal(unit)));
        }
        assertSame(Relief.CHANNEL, BEACH.relief(BEACH.shoal(0) + AWAY));
        assertSame(Relief.BAR, BEACH.relief(BEACH.shoal(0) - WIDTH / 4.0));
        assertSame(Relief.CHANNEL, BEACH.relief(BEACH.shoal(1) - AWAY));
        assertSame(Relief.CHANNEL, BEACH.relief(BEACH.shoal(2) - AWAY));
        assertSame(Relief.CHANNEL, BEACH.relief(BEACH.shoal(2) + AWAY));
        assertEquals(BEACH.depth(100.0, 90.0), BEACH.depth(100.0 + BEACH.getLength(), 90.0), PRECISION);
    }

    /**
     * Test that the depth has no jump alongshore, also at the ends of the units and of the row.
     */
    @Test
    void testDepthContinuous()
    {
        for (final double y : new double[] {-20.0, 20.0, 60.0, 100.0, 130.0, 150.0, 200.0, 300.0})
        {
            for (double x = -WIDTH; x < BEACH.getLength() + WIDTH; x += 0.5)
            {
                assertEquals(BEACH.depth(x, y), BEACH.depth(x + 0.5, y), 0.05);
                assertEquals(BEACH.depth(x, y), BEACH.depth(x, y + 0.5), 0.05);
            }
        }
    }

    /**
     * Test that the crest is shallower on the shoal and deeper in the channel than on the even bar.
     */
    @Test
    void testRelief()
    {
        final double shoal = BEACH.depth(BEACH.shoal(0), 130.0);
        final double channel = BEACH.depth(BEACH.shoal(0) + AWAY, 135.0);

        assertEquals(1.0 - Tuning.BANK_SHOAL_LIFT * 0.8, shoal, 0.05);
        assertTrue(channel > 2.0);
        assertTrue(BEACH.slope(BEACH.shoal(0), 130.0 + Tuning.SHORE_ROUND) > Tuning.BANK_SLOPE_STRAIGHT);
        assertEquals(Tuning.BEACH_FACE_SLOPE, BEACH.slope(0.0, BEACH.waterline(0.0, 0.0) + 5.0), PRECISION);
        // the trough is filled behind the shoal
        assertTrue(BEACH.depth(BEACH.shoal(0), 90.0) < BEACH.depth(BEACH.shoal(0) + AWAY, 90.0) - 0.5);
    }

    /**
     * Test that the shoreline of straight bars is straight, wherever the bars are.
     */
    @Test
    void testStraightShore()
    {
        final Beach straight = new Beach(List.of(new Bank(240.0, 2.4, 0.0, PeelSide.LEFT, 2.4, 0.0),
                                                 new Bank(200.0, 2.0, 0.0, PeelSide.BOTH, 2.0, 10.0)),
                                         Tuning.BEACH_FACE_SLOPE);
        for (double x = 0.0; x < straight.getLength(); x += 5.0)
        {
            assertEquals(0.0, straight.waterline(x, 0.0), PRECISION);
            assertEquals(-30.0, straight.waterline(x, 1.0), PRECISION);
        }
    }

    /**
     * Test that the shoreline follows formed bars: out in front of a shoal, cut back in line with a channel, the more
     * the more its rip is strong, within the bound, and less at a higher tide.
     */
    @Test
    void testCurvedShore()
    {
        final double[] pulls = {0.2, 0.5, 0.8, 1.0};
        double last = 0.0;
        for (final double pull : pulls)
        {
            final Bank bank = new Bank(150.0, 1.2, pull, PeelSide.LEFT, 1.2 + Tuning.RIP_CUT, 0.0);
            final Beach beach = new Beach(List.of(bank), Tuning.BEACH_FACE_SLOPE);
            final double bay = -beach.waterline(beach.shoal(0) + AWAY, 0.0);
            assertEquals(pull, bank.pull(), PRECISION);
            assertEquals(Tuning.SHORE_BAY * pull, bay, 0.5);
            assertTrue(bay > last + 1.0 && bay <= Tuning.SHORE_BAY);
            assertEquals(Tuning.SHORE_HORN * pull, beach.waterline(beach.shoal(0), 0.0), 0.5);
            // the whole line goes up with the tide, less curved
            final double high = beach.waterline(beach.shoal(0), 1.5) - beach.waterline(beach.shoal(0) + AWAY, 1.5);
            assertTrue(high > 0.0 && high < bay + Tuning.SHORE_HORN * pull);
            last = bay;
        }
    }

    /**
     * Test that the edge of the water has no jump alongshore on the beach of a game, at any tide, but where a bar holds
     * to the shore, that its slope is bounded, and that the depth has no jump either.
     */
    @Test
    void testShoreContinuous()
    {
        // few banks, without one that holds to the shore at the lowest level of the test
        final Beach beach = new Sandbanks(new Weather(11L), 11L, 7, Tuning.BEACH_FACE_SLOPE).at(80);
        for (final double level : new double[] {-1.5, 0.0, 1.0, 2.2})
        {
            for (double x = 0.0; x < beach.getLength(); x += 1.0)
            {
                assertEquals(beach.waterline(x, level), beach.waterline(x + 1.0, level), 0.6, "at " + x);
                assertEquals(0.0, beach.depth(x, beach.waterline(x, level)) + level, 1.0E-4);
            }
        }
        for (double y = -100.0; y < 380.0; y += 10.0)
        {
            for (double x = 0.0; x < beach.getLength(); x += 3.0)
            {
                assertEquals(beach.depth(x, y), beach.depth(x + 1.0, y), 0.1);
                assertEquals(beach.depth(x, y), beach.depth(x, y + 1.0), 0.1);
            }
        }
    }

    /**
     * Test that the waterline goes up the beach with the tide, where the water is as deep as nothing.
     */
    @Test
    void testWaterline()
    {
        double previous = Double.POSITIVE_INFINITY;
        for (double level = -2.3; level <= 2.3; level += 0.1)
        {
            final double line = BEACH.waterline(BEACH.shoal(1), level);
            assertEquals(0.0, BEACH.depth(BEACH.shoal(1), line) + level, 1.0E-4);
            assertTrue(line < previous);
            previous = line;
        }
    }

    /**
     * Test that a wave breaks farther out on the shoal than in the channel, at its breaking depth, and leaves its foam
     * toward the land.
     */
    @Test
    void testBreakLine()
    {
        final double depth = 2.0;
        for (int unit = 0; unit < 3; unit++)
        {
            final double shoal = BEACH.shoal(unit);
            final double channel = shoal + (unit == 1 ? -AWAY : AWAY);
            assertTrue(BEACH.breakLine(shoal, depth, 0.0) > BEACH.breakLine(channel, depth, 0.0));
        }
        for (double x = 0.0; x < BEACH.getLength(); x += 5.0)
        {
            final double line = BEACH.breakLine(x, depth, 0.3);
            assertEquals(depth, BEACH.depth(x, line) + 0.3, 1.0E-4);
            assertTrue(BEACH.foamEnd(x, depth, 0.3) < line);
            assertTrue(BEACH.foamEnd(x, depth, 0.3) >= BEACH.waterline(x, 0.3) - PRECISION);
            assertTrue(BEACH.travel(x, BEACH.waterline(x, 0.3), 0.3) > BEACH.travel(x, line, 0.3));
        }
    }

    /**
     * Test that the times to the places toward the land are those of each place, always growing, also on the dry sand.
     */
    @Test
    void testTravels()
    {
        final double[] times = new double[240];
        for (final double x : new double[] {0.0, BEACH.shoal(0), BEACH.shoal(0) + AWAY})
        {
            BEACH.travels(x, -0.4, times);

            assertEquals(0.0, times[0]);
            for (int i = 1; i < times.length; i++)
            {
                final double place = Tuning.BEACH_OUTER_LINE - i * Profile.TRAVEL_STEP;
                assertEquals(BEACH.travel(x, place, -0.4), times[i], PRECISION);
                assertTrue(times[i] > times[i - 1]);
            }
        }
        assertThrows(IllegalArgumentException.class, () -> BEACH.travels(0.0, Double.NaN, times));
    }

    /**
     * Test that the bar is the shallowest water before the trough, less deep on a shoal than in its channel.
     */
    @Test
    void testBarDepth()
    {
        final double shoal = BEACH.shoal(0);
        double least = Double.MAX_VALUE;
        for (double y = 100.0; y < 200.0; y += 0.5)
        {
            least = Math.min(least, BEACH.depth(shoal, y));
        }

        assertEquals(least, BEACH.barDepth(shoal), 0.01);
        assertTrue(BEACH.barDepth(shoal) < BEACH.barDepth(shoal + AWAY) - 1.0);
    }

    /**
     * Test the rip: outward in the channel, the strongest around low water, none at high water, on a shoal or on a
     * straight bar, stronger with the surf.
     */
    @Test
    void testRip()
    {
        final Conditions surf = conditions(1.0, 0.0, new Wind(0.0, 0.0));
        final double x = BEACH.shoal(0) + AWAY;
        final double y = 135.0;
        final double low = water(false);

        final Current rip = BEACH.current(x, y, low, surf);
        assertTrue(rip.out() > 0.2);
        assertEquals(0.0, rip.along(), PRECISION);
        assertEquals(rip.out(), BEACH.current(x, y, low + 2.0 * Calendar.SECONDS_PER_HOUR, surf).out(), 0.05);
        assertTrue(BEACH.current(x, y, low + 5.0 * Calendar.SECONDS_PER_HOUR, surf).out() < rip.out() / 2.0);
        assertEquals(0.0, BEACH.current(x, y, water(true), surf).out(), PRECISION);
        assertTrue(BEACH.current(x, y, low, conditions(2.0, 0.0, new Wind(0.0, 0.0))).out() > rip.out());
        assertEquals(0.0, BEACH.current(BEACH.shoal(0), y, low, surf).out(), PRECISION);
        assertEquals(0.0, BEACH.current(BEACH.shoal(3) + AWAY, 200.0, low, surf).out(), PRECISION);
        assertEquals(0.0, BEACH.current(x, 390.0, low, surf).out(), PRECISION);
    }

    /**
     * Test the drift: an oblique swell and a cross-shore wind both drive the water to the other side, and the dry sand
     * has no current.
     */
    @Test
    void testDrift()
    {
        final double x = BEACH.shoal(1);
        final double time = water(true);
        final Wind calm = new Wind(0.0, 0.0);

        assertTrue(BEACH.current(x, 120.0, time, conditions(1.5, 30.0, calm)).along() < 0.0);
        assertTrue(BEACH.current(x, 120.0, time, conditions(1.5, -30.0, calm)).along() > 0.0);
        assertTrue(BEACH.current(x, 390.0, time, conditions(1.5, 0.0, new Wind(90.0, 20.0))).along() < 0.0);
        assertSame(Current.NONE, BEACH.current(x, -100.0, time, conditions(1.5, 30.0, calm)));
    }

    /**
     * Test that the values without meaning are refused.
     */
    @Test
    void testRefused()
    {
        final double nan = Double.NaN;
        final List<Bank> none = List.of();
        final List<Bank> banks = BEACH.getBanks();
        final Conditions conditions = conditions(1.0, 0.0, new Wind(0.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new Beach(none, Tuning.BEACH_FACE_SLOPE));
        assertThrows(IllegalArgumentException.class, () -> new Beach(banks, Tuning.BEACH_OUTER_SLOPE));
        assertThrows(IllegalArgumentException.class, () -> new Beach(banks, nan));
        assertThrows(IllegalArgumentException.class, () -> BEACH.shoal(-1));
        assertThrows(IllegalArgumentException.class, () -> BEACH.shoal(4));
        assertThrows(IllegalArgumentException.class, () -> BEACH.unit(nan));
        assertThrows(IllegalArgumentException.class, () -> BEACH.relief(nan));
        assertThrows(IllegalArgumentException.class, () -> BEACH.depth(nan, 0.0));
        assertThrows(IllegalArgumentException.class, () -> BEACH.depth(0.0, nan));
        assertThrows(IllegalArgumentException.class, () -> BEACH.slope(0.0, nan));
        assertThrows(IllegalArgumentException.class, () -> BEACH.waterline(0.0, nan));
        assertThrows(IllegalArgumentException.class, () -> BEACH.breakLine(0.0, -1.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> BEACH.breakLine(0.0, 1.0, nan));
        assertThrows(IllegalArgumentException.class, () -> BEACH.foamEnd(0.0, -1.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> BEACH.foamEnd(0.0, 1.0, nan));
        assertThrows(IllegalArgumentException.class, () -> BEACH.travel(0.0, nan, 0.0));
        assertThrows(IllegalArgumentException.class, () -> BEACH.travel(0.0, 0.0, nan));
        assertThrows(IllegalArgumentException.class, () -> BEACH.current(0.0, nan, 0.0, conditions));
        assertThrows(IllegalArgumentException.class, () -> BEACH.current(0.0, 0.0, -1.0, conditions));
    }
}
