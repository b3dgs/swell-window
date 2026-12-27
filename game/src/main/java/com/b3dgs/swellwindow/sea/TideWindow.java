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
package com.b3dgs.swellwindow.sea;

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * The levels of the tide between which a wave breaks on a bar.
 * 
 * @param low The lowest level relative to mean sea level, in meters.
 * @param high The highest level, in meters.
 */
public record TideWindow(double low, double high)
{
    /**
     * Check if a level is in the window.
     * 
     * @param level The level, in meters.
     * @return <code>true</code> if in the window, its ends included.
     */
    public boolean contains(double level)
    {
        return level >= low && level <= high;
    }

    /**
     * Get the factor of the rating of a level: whole in the middle of the window, less toward its ends.
     * 
     * @param level The level, in meters.
     * @return The factor, {@link Tuning#RATING_OFF_BAR} out of the window.
     */
    public double rate(double level)
    {
        double factor = Tuning.RATING_OFF_BAR;
        if (contains(level) && high > low)
        {
            final double part = Math.min(level - low, high - level) / (Tuning.RATING_EDGE_PART * (high - low));
            factor = Values.lerp(Tuning.RATING_EDGE, 1.0, Curve.smooth(part));
        }
        return factor;
    }
}
