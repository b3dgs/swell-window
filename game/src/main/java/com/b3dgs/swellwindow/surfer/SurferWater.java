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
package com.b3dgs.swellwindow.surfer;

import com.b3dgs.swellwindow.beach.Current;

/**
 * The water around the player, at the time of an update step.
 */
public interface SurferWater
{
    /**
     * Get the depth of the water at a point.
     * 
     * @param x The point alongshore, in meters.
     * @param y The distance from the shoreline, in meters, positive toward the ocean.
     * @return The depth, in meters, negative on the dry sand.
     */
    double depth(double x, double y);

    /**
     * Get the current at a point.
     * 
     * @param x The point alongshore, in meters.
     * @param y The distance from the shoreline, in meters, positive toward the ocean.
     * @return The current, at its true speed.
     */
    Current current(double x, double y);
}
