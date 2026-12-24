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

import java.util.Optional;

/**
 * What the equipment shows on the surfer: the colors of its board, of its wetsuit and of its fins, and how many of them
 * are left.
 * 
 * @param board The color of the board.
 * @param suit The color of the wetsuit.
 * @param fins The color of the fins.
 * @param count The number of fins on the board, from 0 to 4.
 */
public record GearLook(GearColor board, GearColor suit, GearColor fins, int count)
{
    /**
     * Get what an equipment shows.
     * 
     * @param set The equipment.
     * @return Its look, a kind without any piece having its usual color.
     */
    public static GearLook of(GearSet set)
    {
        final Optional<GearItem> fins = set.get(GearKind.FINS);
        return new GearLook(getColor(set, GearKind.BOARD),
                            getColor(set, GearKind.SUIT),
                            getColor(set, GearKind.FINS),
                            fins.map(GearLook::getCount).orElse(Integer.valueOf(0)).intValue());
    }

    /**
     * Get the color of a piece.
     * 
     * @param set The equipment.
     * @param kind The kind of the piece.
     * @return Its color, or the usual one of the kind without any.
     */
    private static GearColor getColor(GearSet set, GearKind kind)
    {
        return set.get(kind).map(item -> item.piece().color()).orElse(kind.getModels().get(0).getColors().get(0));
    }

    /**
     * Get the number of fins left in a set.
     * 
     * @param fins The set.
     * @return The number of fins.
     */
    private static Integer getCount(GearItem fins)
    {
        return Integer.valueOf((int) Math.round(fins.state() * ((FinSetup) fins.getModel()).getCount()));
    }
}
