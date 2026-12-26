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

/**
 * The water as a bather sees it: its edge, the flag of the lifeguards and how far one may go. It follows the tide and
 * the waves.
 */
final class LifeTide
{
    /** The edge of the water. */
    private final LifeShoreline shoreline;
    /** The place alongshore of the flag of the lifeguards, in meters. */
    private final double flag;
    /** The farthest way from the edge of the water, in meters. */
    private double farthest = LifePeopleTuning.SWIM_MAX;

    /**
     * Create the water.
     * 
     * @param shoreline The lines of the shore, that follow the tide.
     * @param flag The place alongshore of the flag of the lifeguards, in meters.
     */
    LifeTide(LifeShoreline shoreline, double flag)
    {
        super();
        this.shoreline = shoreline;
        this.flag = flag;
    }

    /**
     * Follow the waves: under the red flag nobody swims.
     * 
     * @param height The breaking height, in meters.
     */
    void follow(double height)
    {
        farthest = height < LifePeopleTuning.SWIM_HEIGHT ? LifePeopleTuning.SWIM_MAX : LifePeopleTuning.EDGE_MAX;
    }

    /**
     * Get the edge of the water.
     * 
     * @param x The place alongshore, in meters.
     * @return The distance from the shoreline, in meters.
     */
    double getWater(double x)
    {
        return shoreline.getWater(x);
    }

    /**
     * Get the lines of the shore.
     * 
     * @return The lines, to read only.
     */
    LifeShoreline getShoreline()
    {
        return shoreline;
    }

    /**
     * Get the place of the flag.
     * 
     * @return The place alongshore, in meters.
     */
    double getFlag()
    {
        return flag;
    }

    /**
     * Get how far from the edge of the water one may go.
     * 
     * @return The way, in meters.
     */
    double getFarthest()
    {
        return farthest;
    }
}
