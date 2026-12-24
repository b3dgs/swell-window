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

import java.util.ArrayList;
import java.util.List;

/**
 * What is missing in an equipment, or does not fit, before a session. The worst comes first.
 */
public enum GearWarning
{
    /** No board: no session. */
    NO_BOARD(GearKind.BOARD, (set, water) -> !set.has(GearKind.BOARD)),
    /** The damage of the board is felt, and it may break. */
    BOARD_DAMAGED(GearKind.BOARD, (set, water) -> isUnder(set, GearKind.BOARD, GearTuning.BOARD_SOUND)),
    /** No fins: the board barely holds its line. */
    NO_FINS(GearKind.FINS, (set, water) -> !set.has(GearKind.FINS)),
    /** Some fins are missing. */
    FIN_MISSING(GearKind.FINS, (set, water) -> isUnder(set, GearKind.FINS, 1.0)),
    /** No leash: each fall sends the board to the shore. */
    NO_LEASH(GearKind.LEASH, (set, water) -> !set.has(GearKind.LEASH)),
    /** The leash is worn and may snap. */
    LEASH_WORN(GearKind.LEASH, (set, water) -> isUnder(set, GearKind.LEASH, GearTuning.LEASH_WORN)),
    /** No wax: the feet do not grip. */
    NO_WAX(GearKind.WAX, (set, water) -> !set.has(GearKind.WAX)),
    /** The wax is made for another water: the feet grip less. */
    WAX_UNFIT(GearKind.WAX,
              (set, water) -> set.getModel(GearKind.WAX, Wax.class).filter(wax -> !wax.isFor(water)).isPresent()),
    /** The suit is too thin for the water. */
    SUIT_THIN(GearKind.SUIT, (set, water) -> getSteps(set, water) > 0),
    /** The suit is too thick for the water. */
    SUIT_THICK(GearKind.SUIT, (set, water) -> getSteps(set, water) < 0),
    /** The suit is worn and lets the cold in. */
    SUIT_WORN(GearKind.SUIT, (set, water) -> isUnder(set, GearKind.SUIT, GearTuning.SUIT_WORN));

    /** The kind of the piece to look at. */
    private final GearKind kind;
    /** What tells it. */
    private final Check check;

    /**
     * Create a warning.
     * 
     * @param kind The kind of the piece to look at.
     * @param check What tells it.
     */
    GearWarning(GearKind kind, Check check)
    {
        this.kind = kind;
        this.check = check;
    }

    /**
     * Get the warnings of an equipment.
     * 
     * @param set The equipment.
     * @param water The water temperature, in degrees Celsius.
     * @return The warnings, the worst first, empty if the equipment is right.
     */
    public static List<GearWarning> of(GearSet set, double water)
    {
        final List<GearWarning> found = new ArrayList<>();
        for (final GearWarning warning : values())
        {
            if (warning.check.isIn(set, water))
            {
                found.add(warning);
            }
        }
        return found;
    }

    /**
     * Get the kind of the piece to look at.
     * 
     * @return The kind.
     */
    public GearKind getKind()
    {
        return kind;
    }

    /**
     * Check the state of a piece.
     * 
     * @param set The equipment.
     * @param kind The kind of the piece.
     * @param state The state it should have at least.
     * @return <code>true</code> if it is there and in a worse state, <code>false</code> else.
     */
    private static boolean isUnder(GearSet set, GearKind kind, double state)
    {
        return set.get(kind).filter(item -> item.state() < state).isPresent();
    }

    /**
     * Get how far the suit is from the one of the water.
     * 
     * @param set The equipment.
     * @param water The water temperature, in degrees Celsius.
     * @return The number of steps toward a thicker one, 0 without suit.
     */
    private static int getSteps(GearSet set, double water)
    {
        return set.getSuit().map(suit -> suit.stepsTo(water)).orElse(0).intValue();
    }

    /**
     * What tells a warning.
     */
    private interface Check
    {
        /**
         * Check if an equipment asks for the warning.
         * 
         * @param set The equipment.
         * @param water The water temperature, in degrees Celsius.
         * @return <code>true</code> if so, <code>false</code> else.
         */
        boolean isIn(GearSet set, double water);
    }
}
