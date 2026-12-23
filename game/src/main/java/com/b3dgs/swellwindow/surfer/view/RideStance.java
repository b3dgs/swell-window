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

import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.common.Facing;

/**
 * How the surfer holds itself from the lineup to the fall: the animations of the sheet {@code ride/surfer-ride.json},
 * each in the eight directions.
 */
enum RideStance
{
    /** Sitting on the board, waiting. */
    SIT,
    /** From sitting to lying, the nose coming round. */
    TURN,
    /** Getting to the feet. */
    POPUP,
    /** Standing, straight along the line. */
    RIDE,
    /** Low on the board: down the face, or in the tube. */
    LOW,
    /** Leaning to the right of the way it goes. */
    LEAN_IN,
    /** Leaning to the left of the way it goes. */
    LEAN_OUT,
    /** The nose turned down at the lip. */
    TOP,
    /** Off the water. */
    AIR,
    /** Thrown off the board. */
    FALL;

    /**
     * Get the stance that leans to the crest or to the shore.
     * 
     * @param side The side ridden.
     * @param crest <code>true</code> to the crest, <code>false</code> to the shore.
     * @return The stance: the crest is on the left of a surfer that goes to the left of the peak, seen from its board.
     */
    static RideStance lean(PeelSide side, boolean crest)
    {
        // to the right of the picture, the crest up the screen is on the left of the way it goes
        final boolean left = side == PeelSide.LEFT;
        return left == crest ? LEAN_OUT : LEAN_IN;
    }

    /**
     * Get the name of the animation in a direction.
     * 
     * @param facing The direction.
     * @return The name in the sheet.
     */
    String getName(Facing facing)
    {
        return name().toLowerCase(Locale.ROOT).replace('_', '-') + '_' + facing.name().toLowerCase(Locale.ROOT);
    }
}
