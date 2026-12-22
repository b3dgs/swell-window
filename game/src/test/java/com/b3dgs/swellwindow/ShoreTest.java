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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Test {@link Shore}.
 */
final class ShoreTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-6;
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
     * Test that the waves wet the sand farther as they break higher.
     */
    @Test
    void testRunUp()
    {
        assertEquals(Tuning.VIEW_RUN_UP, Shore.at(0.0, 0.0).runUp());
        assertEquals(Tuning.VIEW_RUN_UP + 3.0 * Tuning.VIEW_RUN_UP_HEIGHT, Shore.at(0.0, 3.0).runUp());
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
    }

    /**
     * Test the lines along a beach face: the higher the tide, the nearer to the land.
     */
    @Test
    void testLines()
    {
        final Beach beach = new Beach(List.of(new Bank(130.0, 1.0, 0.8, PeelSide.LEFT, 2.4, 0.0)), 1.0 / 30.0);

        final Terrain.Lines lines = new Shore(-0.5, 1.0, 30.0).lines(beach, 100.0, -90.0, 5.0);

        assertEquals(-90.0, lines.dune());
        assertEquals(-65.0, lines.wet(), PRECISION);
        assertEquals(15.0, lines.waterline(), PRECISION);
    }
}
