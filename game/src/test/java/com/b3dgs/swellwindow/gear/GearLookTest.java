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
package com.b3dgs.swellwindow.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Test {@link GearLook}.
 */
final class GearLookTest
{
    /** The temperature of the water, in degrees Celsius. */
    private static final double WATER = 15.0;

    /**
     * Test that a new equipment in the usual colors looks as the pictures do.
     */
    @Test
    void testUsual()
    {
        assertEquals(new GearLook(GearColor.RED, GearColor.BLACK, GearColor.BLACK, 3),
                     GearLook.of(GearSet.complete(Board.FISH, Wetsuit.SUIT_4_3, WATER)));
    }

    /**
     * Test the colors of the pieces, and the fins that are left.
     */
    @Test
    void testChosen()
    {
        final GearSet set = GearSet.complete(Board.FISH, Wetsuit.SUIT_4_3, WATER)
                                   .with(new GearItem(8,
                                                      new GearPiece(Board.GUN, GearMaterial.WOOD, GearColor.GREEN),
                                                      0.5))
                                   .with(new GearItem(9,
                                                      new GearPiece(FinSetup.QUAD,
                                                                    GearMaterial.CARBON,
                                                                    GearColor.YELLOW),
                                                      0.75));
        assertEquals(new GearLook(GearColor.GREEN, GearColor.BLACK, GearColor.YELLOW, 3), GearLook.of(set));
        assertEquals(0, GearLook.of(set.without(GearKind.FINS)).count());
        assertEquals(GearColor.RED, GearLook.of(set.without(GearKind.BOARD)).board());
    }
}
