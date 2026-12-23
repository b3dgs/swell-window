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

import com.b3dgs.swellwindow.common.Utility;

/**
 * Test {@link TextFormat}.
 */
final class TextFormatTest
{
    /**
     * Test the constructor.
     * 
     * @throws ReflectiveOperationException If the constructor is not found.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        Utility.assertConstructorPrivate(TextFormat.class);
    }

    /**
     * Test the numbers, rounded to the nearest, without the sign of a zero.
     */
    @Test
    void testFixed()
    {
        assertEquals("2.3", TextFormat.fixed(2.26, 1, "."));
        assertEquals("1,05", TextFormat.fixed(1.05, 2, ","));
        assertEquals("13", TextFormat.fixed(12.5, 0, "."));
        assertEquals("-0.4", TextFormat.fixed(-0.41, 1, "."));
        assertEquals("0.0", TextFormat.fixed(-0.04, 1, "."));
        assertEquals("1000.0", TextFormat.fixed(999.96, 1, "."));
    }

    /**
     * Test the times.
     */
    @Test
    void testClock()
    {
        assertEquals("00:00", TextFormat.clock(0.0));
        assertEquals("09:05", TextFormat.clock(9.0 * 3600.0 + 5.0 * 60.0 + 59.0));
        assertEquals("23:59", TextFormat.clock(24.0 * 3600.0 - 1.0));
    }
}
