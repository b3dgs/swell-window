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
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Tuning;

/**
 * Test the height of a {@link Breaker} along its way.
 */
final class BreakerTest
{
    /** Precision of a height, in meters. */
    private static final double PRECISION = 1.0E-9;
    /** The breaking height, in meters. */
    private static final double HEIGHT = 5.0;

    /**
     * Test a wave that breaks on its way, then one so large that it is broken as it comes: before it crosses the outer
     * line both have the height of a line of swell.
     */
    @Test
    void testHeight()
    {
        final Breaker breaker = new Breaker(new Wave(0.0, 0.0, new Swell(HEIGHT, 12.0, 0.0), HEIGHT, 0), 1, 2);
        breaker.set(0, 10.0, 30.0, 30.0);
        breaker.set(1, 0.0, 30.0, 30.0);
        for (int column = 0; column < 2; column++)
        {
            assertEquals(HEIGHT * Tuning.VIEW_LINE_OUTER, breaker.getHeight(column, -5.0), PRECISION);
        }
        assertEquals(HEIGHT, breaker.getHeight(0, 10.0), PRECISION);
        assertEquals(HEIGHT, breaker.getHeight(1, 0.0), PRECISION);
        assertTrue(breaker.getHeight(1, 10.0) < HEIGHT);
    }
}
