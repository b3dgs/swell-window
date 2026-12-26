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
package com.b3dgs.swellwindow.beach;

import com.b3dgs.swellwindow.common.Tuning;

/**
 * What separates two spots of the coast: a bank unit where the bar stays straight, so its waves close out, with
 * something to tell it by from the sand and from the water. By growing {@code x}.
 */
public enum Landmark
{
    /** The mouth of a stream that crosses the beach. */
    STREAM(2),
    /** The groyne at the start of the town. */
    GROYNE_START(5),
    /** The groyne at the end of the town. */
    GROYNE_END(11),
    /** The bunkers of the last war, fallen from the dune. */
    BUNKERS(14);

    /** The bank unit it takes. */
    private final int unit;

    /**
     * Create a landmark.
     * 
     * @param unit The bank unit it takes, from 0.
     */
    Landmark(int unit)
    {
        this.unit = unit;
    }

    /**
     * Get the bank unit between the two spots.
     * 
     * @return The index of the unit, from 0.
     */
    public int getUnit()
    {
        return unit;
    }

    /**
     * Get the place of the thing that marks it: the middle of its unit.
     * 
     * @return The place alongshore, in meters.
     */
    public double getX()
    {
        return (unit + 1.0 / 2.0) * Tuning.BEACH_UNIT_WIDTH;
    }

    /**
     * Check if a bank unit is between two spots.
     * 
     * @param unit The index of the unit, from 0.
     * @return <code>true</code> if no spot has it.
     */
    public static boolean isAt(int unit)
    {
        for (final Landmark landmark : values())
        {
            if (landmark.unit == unit)
            {
                return true;
            }
        }
        return false;
    }
}
