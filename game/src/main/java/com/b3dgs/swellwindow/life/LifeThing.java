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
package com.b3dgs.swellwindow.life;

import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * A thing the sea has left on the sand, never moved.
 * 
 * @param weed <code>true</code> for seaweed, <code>false</code> for wood.
 * @param cell The cell of its sheet, from 0: for the wood, from the smallest piece to the largest one.
 * @param x The place alongshore of its middle, in meters.
 * @param y The distance of its middle from the shoreline, in meters.
 */
record LifeThing(boolean weed, int cell, double x, double y)
{
    /** The cell of the first of the larger pieces of wood, that the sea leaves the highest on the sand. */
    static final int LARGE = 3;
    /** Half of the pixels of each piece of wood alongshore. */
    private static final int[] WOOD_HALVES = {4, 6, 10, 16, 16, 24, 32};
    /** Half of the pixels of each piece of wood across the shore, its shadow included. */
    private static final int[] WOOD_HEIGHTS = {3, 5, 7, 12, 11, 14, 18};
    /** Half of the pixels of a clump of seaweed alongshore. */
    private static final int WEED_HALF = 14;
    /** Half of the pixels of a clump of seaweed across the shore. */
    private static final int WEED_HEIGHT = 9;

    /**
     * Get half of its size alongshore.
     * 
     * @return The size, in meters.
     */
    double halfWidth()
    {
        return (weed ? WEED_HALF : WOOD_HALVES[cell]) / (double) Tuning.VIEW_SCALE;
    }

    /**
     * Get half of its size across the shore.
     * 
     * @return The size, in meters.
     */
    double halfHeight()
    {
        return (weed ? WEED_HEIGHT : WOOD_HEIGHTS[cell]) / (double) Tuning.VIEW_SCALE;
    }

    /**
     * Check if this is one of the larger pieces of wood.
     * 
     * @return <code>true</code> if so.
     */
    boolean isLarge()
    {
        return !weed && cell >= LARGE;
    }

    /**
     * Get the same thing with its foot over a place.
     * 
     * @param low The lowest place, in meters from the shoreline.
     * @return The thing, at its place if it is over it.
     */
    LifeThing over(double low)
    {
        return new LifeThing(weed, cell, x, Math.max(y, low + halfHeight()));
    }

    /**
     * Check if two things lie one on the other.
     * 
     * @param other The other thing.
     * @return <code>true</code> if so.
     */
    boolean isOver(LifeThing other)
    {
        return Math.abs(x - other.x) < halfWidth() + other.halfWidth()
               && Math.abs(y - other.y) < halfHeight() + other.halfHeight();
    }

    /**
     * Get how much of it shows on the sand of a tide.
     * 
     * @param shoreline The edge of the water and the dune.
     * @return The part, from 0 under the water or in the dune to 1 on the sand, between both when it is washed.
     */
    double shown(LifeShoreline shoreline)
    {
        final double part;
        if (y - halfHeight() < shoreline.getDune(x))
        {
            part = 0.0;
        }
        else
        {
            part = Curve.clamp((shoreline.getWater(x) - y - halfHeight()) / LifeTuning.WASH, 0.0, 1.0);
        }
        return part;
    }
}
