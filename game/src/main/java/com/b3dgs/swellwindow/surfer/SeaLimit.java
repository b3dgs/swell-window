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
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.SeaTuning;

/**
 * How far a surfer goes on the water: over the limits, the sea brings it back, softly at first, faster than it paddles
 * farther out. The game tells it before anything stops it.
 */
public final class SeaLimit
{
    /**
     * Private constructor.
     */
    private SeaLimit()
    {
        throw new UnsupportedOperationException();
    }

    /**
     * Get the current that brings a surfer back.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @param length The length of the beach, in meters.
     * @return The current, none within the limits.
     */
    static Current getBack(double x, double y, double length)
    {
        final double left = getBack(getSide(length) - x, SeaTuning.SEA_SIDE_WAY);
        final double right = getBack(x - (length - getSide(length)), SeaTuning.SEA_SIDE_WAY);
        return new Current(left - right, -getBack(y - SeaTuning.SEA_LIMIT, SeaTuning.SEA_LIMIT_WAY));
    }

    /**
     * Get the speed of the way back.
     * 
     * @param over The way over a limit, in meters, under 0 within it.
     * @param way The way over it where it is the fastest, in meters.
     * @return The speed, in meters per second.
     */
    private static double getBack(double over, double way)
    {
        return SeaTuning.SEA_BACK * Curve.smooth(over / way);
    }

    /**
     * Get the way kept from the ends of a beach.
     * 
     * @param length The length of the beach, in meters.
     * @return The way, in meters, shorter on a beach that would be all limits.
     */
    private static double getSide(double length)
    {
        return Math.min(SeaTuning.SEA_SIDE, SeaTuning.SEA_SIDE_PART * length);
    }

    /**
     * Check if a surfer is over the limit toward the open sea.
     * 
     * @param surfer The surfer.
     * @return <code>true</code> if the sea brings it back to the shore.
     */
    public static boolean isOut(Surfer surfer)
    {
        return surfer.getState().isAfloat() && surfer.getY() > SeaTuning.SEA_LIMIT;
    }

    /**
     * Check if a surfer is at an end of the beach: over the limit on the water, or close to the last sand.
     * 
     * @param surfer The surfer.
     * @return <code>true</code> if it goes no farther that way.
     */
    public static boolean isAside(Surfer surfer)
    {
        final double length = surfer.getBeachLength();
        final double side = surfer.getState().isAfloat() ? getSide(length) : SeaTuning.SEA_END;
        return !surfer.getState().isOnWave() && (surfer.getX() < side || surfer.getX() > length - side);
    }
}
