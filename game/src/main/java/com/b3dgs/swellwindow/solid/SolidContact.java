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
package com.b3dgs.swellwindow.solid;

/**
 * How a point is against a solid, written again at each look so that none is allocated.
 */
final class SolidContact
{
    /** The way from the point to the edge of the solid, in meters, under 0 inside. */
    private double gap;
    /** The part alongshore of the way out of the solid, from -1 to 1. */
    private double outX;
    /** The part across the shore of the way out of the solid, from -1 to 1. */
    private double outY;

    /**
     * Create a contact, to write.
     */
    SolidContact()
    {
        super();
    }

    /**
     * Write how the point is.
     * 
     * @param newGap The way to the edge, in meters.
     * @param newX The part alongshore of the way out.
     * @param newY The part across the shore of the way out.
     */
    void set(double newGap, double newX, double newY)
    {
        gap = newGap;
        outX = newX;
        outY = newY;
    }

    /**
     * Take another one.
     * 
     * @param other The other one.
     */
    void set(SolidContact other)
    {
        set(other.gap, other.outX, other.outY);
    }

    /**
     * Get the way to the edge of the solid.
     * 
     * @return The way, in meters, under 0 inside.
     */
    double getGap()
    {
        return gap;
    }

    /**
     * Get the part alongshore of the way out.
     * 
     * @return The part, from -1 to 1.
     */
    double getOutX()
    {
        return outX;
    }

    /**
     * Get the part across the shore of the way out.
     * 
     * @return The part, from -1 to 1.
     */
    double getOutY()
    {
        return outY;
    }
}
