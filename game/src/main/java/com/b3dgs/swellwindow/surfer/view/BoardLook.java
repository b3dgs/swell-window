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
package com.b3dgs.swellwindow.surfer.view;

import java.util.Locale;

import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.gear.GearItem;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearMaterial;
import com.b3dgs.swellwindow.gear.GearSet;

/**
 * What a board shows, from above and in the ride seen from the front.
 * 
 * @param shape The shape, with its length.
 * @param material The material.
 * @param color The color.
 */
public record BoardLook(Board shape, GearMaterial material, GearColor color)
{
    /** The board of the pictures as they are drawn. */
    public static final BoardLook DRAWN = new BoardLook(Board.SHORTBOARD, GearMaterial.FIBERGLASS, GearColor.RED);

    /**
     * Get what the board of an equipment shows.
     * 
     * @param set The equipment.
     * @param last What was shown before, kept for an equipment that has no board any more.
     * @return The look of its board.
     */
    static BoardLook of(GearSet set, BoardLook last)
    {
        return set.getBoard().map(shape -> of(shape, set.get(GearKind.BOARD).orElseThrow())).orElse(last);
    }

    /**
     * Get what a board shows.
     * 
     * @param shape The shape.
     * @param item The board.
     * @return Its look.
     */
    private static BoardLook of(Board shape, GearItem item)
    {
        return new BoardLook(shape, item.piece().material(), item.piece().color());
    }

    /**
     * Get the name of the shape in the names of the sheets of the boards, a sheet for each shape.
     * 
     * @return The name.
     */
    public String getName()
    {
        return shape.name().toLowerCase(Locale.ROOT).replace('_', '-');
    }
}
