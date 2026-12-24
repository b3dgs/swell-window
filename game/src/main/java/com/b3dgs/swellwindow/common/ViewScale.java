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
package com.b3dgs.swellwindow.common;

/**
 * The places across the shore in the pixels of the beach, one same way for all that is drawn over it: a place is a
 * distance from the shoreline in meters, positive toward the ocean, and a row goes down from the outer limit of the
 * view, {@link Tuning#VIEW_LAND} of land at its bottom.
 */
public final class ViewScale
{
    /**
     * Get the height of a place over the bottom of the view.
     * 
     * @param place The distance from the shoreline, in meters.
     * @return The height, in pixels of the beach.
     */
    public static double toHeight(double place)
    {
        return (place + Tuning.VIEW_LAND) * Tuning.VIEW_SCALE;
    }

    /**
     * Get the place at a height over the bottom of the view.
     * 
     * @param height The height, in pixels of the beach.
     * @return The distance from the shoreline, in meters.
     */
    public static double fromHeight(double height)
    {
        return height / Tuning.VIEW_SCALE - Tuning.VIEW_LAND;
    }

    /**
     * Get the row of a place.
     * 
     * @param place The distance from the shoreline, in meters.
     * @param beachHeight The height of the view without zoom, in pixels of the beach.
     * @return The row, in pixels from the outer limit.
     */
    public static double toRow(double place, int beachHeight)
    {
        return beachHeight - toHeight(place);
    }

    /**
     * Get the place of a row.
     * 
     * @param row The row, in pixels from the outer limit.
     * @param beachHeight The height of the view without zoom, in pixels of the beach.
     * @return The distance from the shoreline, in meters.
     */
    public static double toPlace(double row, int beachHeight)
    {
        return fromHeight(beachHeight - row);
    }

    /**
     * Private constructor.
     */
    private ViewScale()
    {
        throw new UnsupportedOperationException();
    }
}
