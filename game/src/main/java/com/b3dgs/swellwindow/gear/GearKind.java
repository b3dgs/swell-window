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

import java.util.List;

/**
 * The kinds of equipment, in the order they are shown. A session takes one piece of each at most.
 */
public enum GearKind
{
    /** Boards. */
    BOARD,
    /** Fins, a whole set. */
    FINS,
    /** Leashes. */
    LEASH,
    /** Bars of wax. */
    WAX,
    /** Wetsuits. */
    SUIT,
    /** Covers of a board on the way to the beach. */
    COVER;

    /**
     * Get the models of this kind, as the surf shop sells them.
     * 
     * @return The models, in their order.
     */
    public List<GearModel> getModels()
    {
        return switch (this)
        {
            case BOARD -> List.of(Board.values());
            case FINS -> List.of(FinSetup.values());
            case LEASH -> List.of(Leash.values());
            case WAX -> List.of(Wax.values());
            case SUIT -> List.of(Wetsuit.values());
            case COVER -> List.of(Cover.values());
        };
    }

    /**
     * Check if a surfer who owns one always takes one.
     * 
     * @return <code>true</code> for a board and a wetsuit, <code>false</code> if a session can start without.
     */
    public boolean isNeeded()
    {
        return this == BOARD || this == SUIT;
    }
}
