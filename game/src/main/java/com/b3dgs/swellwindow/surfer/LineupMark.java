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

import java.util.Optional;

import com.b3dgs.swellwindow.lineup.LineupPeak;
import com.b3dgs.swellwindow.ride.RideTuning;

/**
 * A mark on the water at the place to wait for the waves of a peak (REQ-14). It slides to the place of the next wave,
 * or fades there when that is far away.
 */
public final class LineupMark
{
    /** Way to a new place from which the mark goes there at once instead of sliding, in meters. */
    private static final double FAR = 2.0 * RideTuning.LINEUP_ALONG;

    /** The peak, <code>null</code> for none. */
    private LineupPeak peak;
    /** The place of the wave alongshore, in meters. */
    private double targetX;
    /** The distance of the place of the wave from the shoreline, in meters. */
    private double targetY;
    /** The place shown alongshore, in meters. */
    private double x;
    /** The distance of the place shown from the shoreline, in meters. */
    private double y;
    /** The opacity, from 0 to 1. */
    private double opacity;

    /**
     * Create without any peak.
     */
    LineupMark()
    {
        super();
    }

    /**
     * Mark the place of a wave.
     * 
     * @param next The peak of the wave.
     * @param placeX The place alongshore, in meters.
     * @param placeY The distance from the shoreline, in meters.
     */
    void aim(LineupPeak next, double placeX, double placeY)
    {
        peak = next;
        targetX = placeX;
        targetY = placeY;
    }

    /**
     * Mark nothing any more: what is shown fades where it is.
     */
    void clear()
    {
        peak = null;
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param wanted The opacity to go to with a peak, from 0 to 1.
     */
    void update(double stepSeconds, double wanted)
    {
        final double part = Math.min(1.0, stepSeconds / RideTuning.LINEUP_MARK_SECONDS);
        if (StrictMath.hypot(targetX - x, targetY - y) > FAR)
        {
            x = targetX;
            y = targetY;
            opacity = 0.0;
        }
        x += (targetX - x) * part;
        y += (targetY - y) * part;
        opacity += ((peak == null ? 0.0 : wanted) - opacity) * part;
    }

    /**
     * Get the peak.
     * 
     * @return The peak, empty for none.
     */
    public Optional<LineupPeak> getPeak()
    {
        return Optional.ofNullable(peak);
    }

    /**
     * Get the place shown alongshore.
     * 
     * @return The place, in meters.
     */
    public double getX()
    {
        return x;
    }

    /**
     * Get the distance of the place shown from the shoreline.
     * 
     * @return The distance, in meters.
     */
    public double getY()
    {
        return y;
    }

    /**
     * Get the opacity.
     * 
     * @return The opacity, from 0 to 1.
     */
    public double getOpacity()
    {
        return opacity;
    }

    /**
     * Check if the mark is seen.
     * 
     * @return <code>true</code> if it is to be drawn.
     */
    public boolean isSeen()
    {
        return opacity > RideTuning.LINEUP_MARK_SEEN;
    }
}
