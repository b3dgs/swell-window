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
package com.b3dgs.swellwindow.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Test {@link Check}.
 */
final class CheckTest
{
    /** Name of the checked value. */
    private static final String NAME = "value";
    /** Values that are not finite. */
    private static final double[] NOT_FINITE =
    {
        Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY
    };

    /**
     * Test the constructor.
     * 
     * @throws ReflectiveOperationException If the constructor is not found.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        Utility.assertConstructorPrivate(Check.class);
    }

    /**
     * Test that the accepted values are returned.
     */
    @Test
    void testAccepted()
    {
        assertEquals(-1.5, Check.finite(-1.5, NAME));
        assertEquals(0.0, Check.positive(0.0, NAME));
        assertEquals(Double.MIN_VALUE, Check.strictlyPositive(Double.MIN_VALUE, NAME));
        assertEquals(0.0, Check.part(0.0, NAME));
        assertEquals(1.0, Check.part(1.0, NAME));
        assertEquals(1, Check.range(1, 1, 2, NAME));
        assertEquals(2, Check.range(2, 1, 2, NAME));
    }

    /**
     * Test that the refused values throw, with the name of the value in the message.
     */
    @Test
    void testRefused()
    {
        for (final double value : NOT_FINITE)
        {
            assertThrows(IllegalArgumentException.class, () -> Check.finite(value, NAME));
            assertThrows(IllegalArgumentException.class, () -> Check.positive(value, NAME));
            assertThrows(IllegalArgumentException.class, () -> Check.strictlyPositive(value, NAME));
            assertThrows(IllegalArgumentException.class, () -> Check.part(value, NAME));
        }
        assertThrows(IllegalArgumentException.class, () -> Check.positive(-Double.MIN_VALUE, NAME));
        assertThrows(IllegalArgumentException.class, () -> Check.strictlyPositive(0.0, NAME));
        assertThrows(IllegalArgumentException.class, () -> Check.part(-Double.MIN_VALUE, NAME));
        final double aboveOne = Math.nextUp(1.0);
        assertThrows(IllegalArgumentException.class, () -> Check.part(aboveOne, NAME));
        assertThrows(IllegalArgumentException.class, () -> Check.range(0, 1, 2, NAME));
        assertEquals("value is not from 1 to 2: 3",
                     assertThrows(IllegalArgumentException.class, () -> Check.range(3, 1, 2, NAME)).getMessage());
    }
}
