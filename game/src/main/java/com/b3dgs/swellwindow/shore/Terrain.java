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
package com.b3dgs.swellwindow.shore;

/**
 * The terrains of the beach seen from above, from the land to the ocean, in the order of the terrains of
 * {@code tiles/beach-terrains.json}: the number of a terrain in the rules of the tiles is its ordinal.
 */
public enum Terrain
{
    /** The dune, over the reach of the water. */
    DUNE,
    /** The sand the water has not covered lately. */
    DRY_SAND,
    /** The sand the water has left: the beach face, or the top of a bar. */
    WET_SAND,
    /** The edge of the water. */
    SPLASH,
    /** Shallow water. */
    WATER,
    /** Deep water. */
    DEEP_WATER;

    /**
     * The lines of the sand at a place alongshore, each a distance from the shoreline in meters, positive toward the
     * ocean.
     * 
     * @param dune The foot of the dune.
     * @param wet The edge of the sand the water has covered lately.
     */
    public record Lines(double dune, double wet)
    {
        // Values only.
    }
}
