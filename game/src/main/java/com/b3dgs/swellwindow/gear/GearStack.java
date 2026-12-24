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

/**
 * The same pieces owned several times, in the same state: a box of the inventory, and one choice before a session.
 * 
 * @param item One of them, the one chosen for the next session if it is among them, or else the oldest.
 * @param count The number of them, one at least.
 */
public record GearStack(GearItem item, int count)
{
    /** Parts of a state that a player can tell from each other. */
    private static final double PARTS = 100.0;

    /**
     * Check if a piece looks the same to a player.
     * 
     * @param other The piece.
     * @return <code>true</code> if it is the same piece, in the same state in percent.
     */
    public boolean isSame(GearItem other)
    {
        return item.piece().equals(other.piece())
               && Math.round(item.state() * PARTS) == Math.round(other.state() * PARTS);
    }
}
