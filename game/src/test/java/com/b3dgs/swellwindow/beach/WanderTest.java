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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.RandomSource;

/**
 * Test {@link Wander}.
 */
final class WanderTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-9;
    /** Number of turns. */
    private static final int TURNS = 25;
    /** Number of places looked at. */
    private static final int PLACES = 5000;

    /**
     * Test that no irregularity is flat.
     */
    @Test
    void testNone()
    {
        assertEquals(0.0, Wander.NONE.at(0.0));
        assertEquals(0.0, Wander.NONE.at(0.7));
    }

    /**
     * Test that the line stays in its bounds, goes on from its end to its start, and has no jump nor angle.
     */
    @Test
    void testSmooth()
    {
        final Wander wander = Wander.first(3L, 0, TURNS);
        assertEquals(wander.at(0.0), wander.at(1.0), PRECISION);
        final double step = 1.0 / PLACES;
        double most = 0.0;
        for (int place = 1; place < PLACES; place++)
        {
            final double before = wander.at((place - 1) * step);
            final double at = wander.at(place * step);
            final double after = wander.at((place + 1) * step);
            most = Math.max(most, Math.abs(at));
            assertEquals(at, after, 2.0 * TURNS * step);
            assertEquals(at, (before + after) / 2.0, 2.0 * TURNS * TURNS * step * step);
        }
        assertTrue(most > 0.2 && most <= 1.0, "most " + most);
    }

    /**
     * Test that a seed and a line give one irregularity, which moves little by little and never leaves its bounds.
     */
    @Test
    void testDays()
    {
        assertEquals(Wander.first(3L, 0, TURNS).at(0.4), Wander.first(3L, 0, TURNS).at(0.4));
        assertNotEquals(Wander.first(3L, 0, TURNS).at(0.4), Wander.first(3L, 1, TURNS).at(0.4));
        assertNotEquals(Wander.first(3L, 0, TURNS).at(0.4), Wander.first(4L, 0, TURNS).at(0.4));

        final RandomSource random = new RandomSource(5L);
        Wander wander = Wander.first(3L, 0, TURNS);
        double sum = 0.0;
        final int days = 400;
        for (int day = 0; day < days; day++)
        {
            final Wander next = wander.next(random, random, 0);
            assertEquals(wander.at(0.4), next.at(0.4), 1.0);
            assertTrue(Math.abs(next.at(0.4)) <= 1.0);
            sum += Math.abs(next.at(0.4));
            wander = next;
        }
        assertTrue(sum / days > 0.1, "mean " + sum / days);
    }
}
