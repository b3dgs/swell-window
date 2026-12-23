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
package com.b3dgs.swellwindow.shore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.beach.Bank;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.beach.Relief;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Tide;

/**
 * Test {@link Shore}.
 */
final class ShoreTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-6;
    /** A beach with a well-formed shoal and its channel. */
    private static final Beach BEACH = new Beach(List.of(new Bank(130.0, 1.0, 0.8, PeelSide.LEFT, 2.8, 0.0)),
                                                 1.0 / 30.0);
    /** Time between two high waters, in seconds. */
    private static final double PERIOD = Tuning.TIDE_PERIOD_HOURS * Calendar.SECONDS_PER_HOUR;

    /**
     * Test that the highest level is the greatest of the last hours, at any time of ten days.
     */
    @Test
    void testHighest()
    {
        final double wet = Tuning.VIEW_WET_HOURS * Calendar.SECONDS_PER_HOUR;
        for (double time = 0.0; time < Calendar.time(10); time += 1700.0)
        {
            double highest = Tide.level(time);
            for (double before = Math.max(0.0, time - wet); before < time; before += 60.0)
            {
                highest = Math.max(highest, Tide.level(before));
            }
            final Shore shore = Shore.at(time, 0.0);

            assertEquals(Tide.level(time), shore.level());
            assertEquals(highest, shore.highest(), 0.01);
        }
    }

    /**
     * Test the highest level while the tide falls, the one of the high water, and when it is high again.
     */
    @Test
    void testHighestAtHighWater()
    {
        final double high = Calendar.time(9) + Tide.waters(9).get(0).time() % 1.0;
        final double start = high - Tide.hoursSinceHigh(high) * Calendar.SECONDS_PER_HOUR;

        assertEquals(Tide.level(start), Shore.at(start + 7200.0, 1.0).highest(), PRECISION);
        assertEquals(Tide.level(start + PERIOD - 1.0), Shore.at(start + PERIOD - 1.0, 1.0).highest(), PRECISION);
    }

    /**
     * Test that the waves wet the sand farther as they are higher, and in line with a channel than behind a shoal that
     * takes a part of their height, but the same everywhere for small waves.
     */
    @Test
    void testRunUp()
    {
        final double shoal = BEACH.shoal(0);
        final double channel = shoal + Tuning.BANK_CHANNEL_PLACE * Tuning.BEACH_UNIT_WIDTH;
        final Shore large = new Shore(0.0, 0.0, 2.0);
        final Shore small = new Shore(0.0, 0.0, 0.3);

        assertSame(Relief.CHANNEL, BEACH.relief(channel));
        assertTrue(large.runUp(BEACH, channel) > large.runUp(BEACH, shoal) + 5.0);
        assertEquals(small.runUp(BEACH, channel), small.runUp(BEACH, shoal));
        assertTrue(large.runUp(BEACH, shoal) > small.runUp(BEACH, shoal));
        assertEquals(Tuning.VIEW_RUN_UP, new Shore(0.0, 0.0, 0.0).runUp(BEACH, channel));
        // a bar out of the water lets nothing through
        assertEquals(Tuning.VIEW_RUN_UP, new Shore(-2.0, -2.0, 2.0).runUp(BEACH, shoal));
        assertEquals(Tuning.VIEW_RUN_UP + 2.0 * Tuning.VIEW_RUN_UP_HEIGHT, large.runUp(BEACH, channel), PRECISION);
    }

    /**
     * Test that a shore is drawn again once a level is a step away, or for other waves.
     */
    @Test
    void testIsAway()
    {
        final Shore shore = new Shore(0.5, 1.0, 30.0);
        final double step = Tuning.VIEW_TIDE_STEP;

        assertFalse(shore.isAway(shore));
        assertFalse(shore.isAway(new Shore(0.5 + step * 0.9, 1.0 - step * 0.9, 30.0)));
        assertTrue(shore.isAway(new Shore(0.5 + step * 1.1, 1.0, 30.0)));
        assertTrue(shore.isAway(new Shore(0.5 - step * 1.1, 1.0, 30.0)));
        assertTrue(shore.isAway(new Shore(0.5, 1.0 - step * 1.1, 30.0)));
        assertTrue(shore.isAway(new Shore(0.5, 1.0, 31.0)));
        assertTrue(shore.isNear(new Shore(0.5 + step * 2.0, 1.0 - step * 2.0, 30.0)));
        assertFalse(shore.isNear(new Shore(0.5 + step * 3.0, 1.0, 30.0)));
        assertFalse(shore.isNear(new Shore(0.5, 1.0 + step * 3.0, 30.0)));
        assertFalse(shore.isNear(new Shore(0.5, 1.0, 31.0)));
    }

    /**
     * Test the lines along a beach face: the higher the tide, the nearer to the land, and the dune gives way to the
     * highest ones.
     */
    @Test
    void testLines()
    {
        final Shore shore = new Shore(-0.5, 1.0, 2.0);

        final Terrain.Lines lines = shore.lines(BEACH, 100.0, -90.0);

        assertEquals(-90.0, lines.dune());
        assertEquals(BEACH.waterline(100.0, 1.0) - shore.runUp(BEACH, 100.0), lines.wet(), PRECISION);
        assertEquals(BEACH.waterline(100.0, 2.2) - Tuning.VIEW_RUN_UP,
                     new Shore(2.2, 2.2, 0.0).lines(BEACH, 100.0, -80.0).dune(),
                     PRECISION);
    }
}
