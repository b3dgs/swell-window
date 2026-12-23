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
package com.b3dgs.swellwindow.scene;

import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.sea.Swell;

/**
 * The scripted rides seen from the front: a small, a typical and a big wave, to both sides.
 */
enum FrontSwell
{
    /** A small wave to the left of the surfer. */
    SMALL_LEFT(PeelSide.LEFT, FrontScript.SMALL),
    /** A small wave to the right of the surfer. */
    SMALL_RIGHT(PeelSide.RIGHT, FrontScript.SMALL),
    /** A typical wave to the left of the surfer. */
    TYPICAL_LEFT(PeelSide.LEFT, FrontScript.TYPICAL),
    /** A typical wave to the right of the surfer. */
    TYPICAL_RIGHT(PeelSide.RIGHT, FrontScript.TYPICAL),
    /** A big wave to the left of the surfer. */
    BIG_LEFT(PeelSide.LEFT, FrontScript.BIG),
    /** A big wave to the right of the surfer. */
    BIG_RIGHT(PeelSide.RIGHT, FrontScript.BIG);

    /** The side ridden. */
    private final PeelSide side;
    /** The swell. */
    private final Swell swell;

    /**
     * Create a scene.
     * 
     * @param side The side ridden.
     * @param swell The swell.
     */
    FrontSwell(PeelSide side, Swell swell)
    {
        this.side = side;
        this.swell = swell;
    }

    /**
     * Start the ride.
     * 
     * @param level The technical level.
     * @return The ride.
     */
    FrontScript open(double level)
    {
        return new FrontScript(side, swell, level);
    }

    /**
     * Get the side ridden.
     * 
     * @return The side.
     */
    PeelSide getSide()
    {
        return side;
    }
}
