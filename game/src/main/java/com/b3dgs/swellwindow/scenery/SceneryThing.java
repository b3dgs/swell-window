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

/**
 * A thing that stands on the coast, the same every day.
 * 
 * @param name The name of its drawing in the sheet of the things.
 * @param x The place of its middle alongshore, in meters.
 * @param y The distance of its middle from the shoreline, in meters.
 */
public record SceneryThing(String name, double x, double y)
{
    /** Start of the names of the rocks. */
    public static final String ROCK = "rock-";
    /** Start of the names of the rocks in the water. */
    static final String WET = "wet-";

    /**
     * Check if the thing is a rock of a groyne, that the sea wets.
     * 
     * @return <code>true</code> if so.
     */
    boolean isRock()
    {
        return name.startsWith(ROCK);
    }
}
