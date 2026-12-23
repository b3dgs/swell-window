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
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Test {@link Swell}.
 */
final class SwellTest
{
    /**
     * Test that the power is the one of the relation.
     */
    @Test
    void testPower()
    {
        assertEquals(WaveMath.power(2.0, 14.0), new Swell(2.0, 14.0, 10.0).power());
        assertEquals(0.0, new Swell(0.0, 14.0, 10.0).power());
    }

    /**
     * Test that the values without physical meaning are refused.
     */
    @Test
    void testRefused()
    {
        assertThrows(IllegalArgumentException.class, () -> new Swell(-1.0, 10.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new Swell(1.0, 0.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new Swell(1.0, 10.0, Double.NaN));
    }
}
