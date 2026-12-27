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
package com.b3dgs.swellwindow.lookout;

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.swellwindow.common.Curve;

/**
 * Something that stands, floats or flies in the picture of the lookout for a frame.
 */
final class LookoutActor
{
    /** Its frames. */
    private Animation thing;
    /** The time of its animation, in seconds. */
    private double time;
    /** The column of its foot, in pixels. */
    private double column;
    /** The row of its foot, in pixels. */
    private double row;
    /** Its distance from the shoreline, in meters, less for what must be over the wave it is on. */
    private double place;
    /** The opacity, from 0 to 1. */
    private double shown;
    /** If it is drawn already. */
    private boolean drawn;

    /**
     * Create nothing yet.
     */
    LookoutActor()
    {
        super();
    }

    /**
     * Become something.
     * 
     * @param now Its frames.
     * @param clock The time of its animation, in seconds.
     * @param alpha The opacity, from 0 to 1.
     */
    void take(Animation now, double clock, double alpha)
    {
        thing = now;
        time = clock;
        shown = alpha;
        drawn = false;
    }

    /**
     * Go somewhere.
     * 
     * @param x The column of its foot, in pixels.
     * @param y The row of its foot, in pixels.
     * @param distance Its distance from the shoreline for what is before it and behind it, in meters.
     */
    void place(double x, double y, double distance)
    {
        column = x;
        row = y;
        place = distance;
    }

    /**
     * Get its distance from the shoreline, for what is before it and behind it.
     * 
     * @return The distance, in meters.
     */
    double getPlace()
    {
        return place;
    }

    /**
     * Check if it is behind the crest of a wave, and not drawn yet.
     * 
     * @param line The crest.
     * @return <code>true</code> if so.
     */
    boolean isBehind(LookoutLine line)
    {
        final int across = (int) Curve.clamp(column / LookoutRun.STEP, 0.0, LookoutLine.COLUMNS - 1.0);
        return !drawn && place > line.getPlace(across);
    }

    /**
     * Draw it, once.
     * 
     * @param things What draws it.
     */
    void render(LookoutThings things)
    {
        if (!drawn)
        {
            drawn = true;
            things.draw(thing, time, column, row, shown);
        }
    }

    /**
     * Get what it is.
     * 
     * @return Its frames.
     */
    Animation getThing()
    {
        return thing;
    }

    /**
     * Get the column of its foot.
     * 
     * @return The column, in pixels of the picture.
     */
    double getColumn()
    {
        return column;
    }

    /**
     * Get the row of its foot.
     * 
     * @return The row, in pixels of the picture.
     */
    double getRow()
    {
        return row;
    }
}
