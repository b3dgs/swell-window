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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Test {@link Wetsuit}.
 */
final class WetsuitTest
{
    /** Water temperatures made for each suit, in the order of the suits. */
    private static final double[] WATERS =
    {
        22.0, 18.0, 14.5, 10.0
    };

    /**
     * Test the table of the design, each limit given to the thinner suit.
     */
    @Test
    void testTable()
    {
        assertEquals(Wetsuit.SUIT_2_2, Wetsuit.forWater(25.0));
        assertEquals(Wetsuit.SUIT_2_2, Wetsuit.forWater(20.0));
        assertEquals(Wetsuit.SUIT_3_2, Wetsuit.forWater(Math.nextDown(20.0)));
        assertEquals(Wetsuit.SUIT_3_2, Wetsuit.forWater(16.0));
        assertEquals(Wetsuit.SUIT_4_3, Wetsuit.forWater(Math.nextDown(16.0)));
        assertEquals(Wetsuit.SUIT_4_3, Wetsuit.forWater(13.0));
        assertEquals(Wetsuit.SUIT_5_4, Wetsuit.forWater(Math.nextDown(13.0)));
        assertEquals(Wetsuit.SUIT_5_4, Wetsuit.forWater(-1.0));
        assertThrows(IllegalArgumentException.class, () -> Wetsuit.forWater(Double.NaN));
    }

    /**
     * Test that the suits are ordered by thickness.
     */
    @Test
    void testThickness()
    {
        assertEquals(2, Wetsuit.SUIT_2_2.getBody());
        assertEquals(2, Wetsuit.SUIT_2_2.getLimbs());
        assertEquals(3, Wetsuit.SUIT_3_2.getBody());
        assertEquals(2, Wetsuit.SUIT_3_2.getLimbs());
        assertEquals(4, Wetsuit.SUIT_4_3.getBody());
        assertEquals(3, Wetsuit.SUIT_4_3.getLimbs());
        assertEquals(5, Wetsuit.SUIT_5_4.getBody());
        assertEquals(4, Wetsuit.SUIT_5_4.getLimbs());
    }

    /**
     * Test that a thicker suit tires more at each stroke, each in its water and all in the same water.
     */
    @Test
    void testEnergyOrder()
    {
        final Wetsuit[] suits = Wetsuit.values();
        for (int i = 1; i < suits.length; i++)
        {
            assertTrue(suits[i].getEnergy() > suits[i - 1].getEnergy());
            for (final double water : WATERS)
            {
                assertTrue(suits[i].stroke(water) > suits[i - 1].stroke(water));
            }
        }
        assertTrue(Wetsuit.SUIT_2_2.getEnergy() >= 1.0);
    }

    /**
     * Test that a suit too thick costs at each stroke, a suit too thin costs by cold, and the right one neither.
     */
    @Test
    void testFactors()
    {
        for (final Wetsuit suit : Wetsuit.values())
        {
            for (int i = 0; i < WATERS.length; i++)
            {
                final double water = WATERS[i];
                final int steps = i - suit.ordinal();
                final double thick = Tuning.GEAR_SUIT_THICK * Math.max(0, -steps);
                assertEquals(steps, suit.stepsTo(water));
                assertEquals(suit.getEnergy() * (1.0 + thick), suit.stroke(water));
                assertEquals(Tuning.GEAR_SUIT_COLD * Math.max(0, steps), suit.cold(water));
            }
        }
        assertTrue(Tuning.GEAR_SUIT_THICK > 0.0);
        assertTrue(Tuning.GEAR_SUIT_COLD > 0.0);
    }
}
