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
package com.b3dgs.swellwindow.career;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

import com.b3dgs.swellwindow.common.Board;
import com.b3dgs.swellwindow.common.GearPiece;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.Wetsuit;

/**
 * The gear the player owns, each piece once and in order.
 * 
 * @param boards The boards, one at least.
 * @param suits The wetsuits, one at least, from the thinnest.
 */
public record Gear(List<Board> boards, List<Wetsuit> suits)
{
    /**
     * Create gear.
     * 
     * @throws IllegalArgumentException If there is no board or no suit.
     */
    public Gear
    {
        boards = List.copyOf(new TreeSet<>(boards));
        suits = List.copyOf(new TreeSet<>(suits));
        if (boards.isEmpty() || suits.isEmpty())
        {
            throw new IllegalArgumentException("a board and a suit are needed: " + boards + ", " + suits);
        }
    }

    /**
     * Get the gear of a new game.
     * 
     * @return The gear.
     */
    public static Gear initial()
    {
        return new Gear(Tuning.GEAR_BOARDS, Tuning.GEAR_SUITS);
    }

    /**
     * Get the suit owned that is the nearest to the one of a water temperature.
     * 
     * @param water The water temperature, in degrees Celsius.
     * @return The suit, the thicker of two as near.
     * @throws IllegalArgumentException If the temperature is not finite.
     */
    public Wetsuit suitFor(double water)
    {
        Wetsuit nearest = suits.get(0);
        for (final Wetsuit suit : suits)
        {
            if (Math.abs(suit.stepsTo(water)) <= Math.abs(nearest.stepsTo(water)))
            {
                nearest = suit;
            }
        }
        return nearest;
    }

    /**
     * Check if a piece is owned.
     * 
     * @param piece The piece.
     * @return <code>true</code> if owned.
     */
    public boolean owns(GearPiece piece)
    {
        return boards.contains(piece) || suits.contains(piece);
    }

    /**
     * Get the gear with a piece more.
     * 
     * @param piece The piece.
     * @return The gear, the same if the piece is already owned.
     */
    public Gear with(GearPiece piece)
    {
        final List<Board> moreBoards = new ArrayList<>(boards);
        final List<Wetsuit> moreSuits = new ArrayList<>(suits);
        if (piece instanceof final Board board)
        {
            moreBoards.add(board);
        }
        else if (piece instanceof final Wetsuit suit)
        {
            moreSuits.add(suit);
        }
        return new Gear(moreBoards, moreSuits);
    }
}
