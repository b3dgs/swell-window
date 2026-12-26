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
package com.b3dgs.swellwindow.scenery;

import java.util.Locale;

/**
 * The lengths of the sea front of the town. Any one follows any other, but the two ends.
 */
enum SceneryFront
{
    /** The wall, the paving and the road alone. */
    PLAIN,
    /** The same, worn. */
    JOINT,
    /** A street lamp. */
    LAMP,
    /** A bench. */
    BENCH,
    /** Bicycles on their rack. */
    BIKES,
    /** A tree. */
    TREE,
    /** A kiosk. */
    KIOSK,
    /** A car parked. */
    CAR,
    /** The van of a surfer, its boards on the roof. */
    VAN,
    /** The gap of the wall, for the steps to the sand. */
    STEPS,
    /** The left end. */
    LEFT,
    /** The right end. */
    RIGHT;

    /**
     * Get the name of the animation in the sheet.
     * 
     * @return The name.
     */
    String getAnimation()
    {
        return name().toLowerCase(Locale.ROOT);
    }
}
