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

import com.b3dgs.swellwindow.common.Check;

/**
 * A piece the surfer owns, with its state.
 * 
 * @param id The number that tells it from the other pieces owned, even from the same ones.
 * @param piece What it is.
 * @param state Its state, from 1, new, to 0, worn out. For fins it is the part of them still there.
 */
public record GearItem(int id, GearPiece piece, double state)
{
    /** State under which nothing is left, whatever the rounding. */
    private static final double NOTHING = 1.0E-6;

    /**
     * Create a piece owned.
     * 
     * @throws IllegalArgumentException If the state is not from 0 to 1.
     */
    public GearItem
    {
        if (Check.positive(state, "state") > 1.0)
        {
            throw new IllegalArgumentException("state is over 1: " + state);
        }
    }

    /**
     * Get what it is.
     * 
     * @return The model.
     */
    public GearModel getModel()
    {
        return piece.model();
    }

    /**
     * Get the kind of equipment.
     * 
     * @return The kind.
     */
    public GearKind getKind()
    {
        return piece.getKind();
    }

    /**
     * Wear it.
     * 
     * @param part The state lost, worn out at most.
     * @return The same piece in its new state.
     */
    GearItem worn(double part)
    {
        return new GearItem(id, piece, Math.max(0.0, state - Check.positive(part, "part")));
    }

    /**
     * Check if nothing is left of it: a bar of wax used, a broken board. A wetsuit worn out can still be worn.
     * 
     * @return <code>true</code> if it is to be thrown away, <code>false</code> if it can be used.
     */
    public boolean isGone()
    {
        return state < NOTHING && getKind() != GearKind.SUIT;
    }
}
