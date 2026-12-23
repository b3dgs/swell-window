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
package com.b3dgs.swellwindow.screen.log;

import java.util.Optional;

/**
 * The columns of the table of the {@code LogScreen}, each with an icon over it. The totals have the same ones, but for
 * those of the conditions.
 */
public enum LogColumn
{
    /** The height of the swell. */
    SWELL_HEIGHT("swell-height", 312, 84),
    /** The period of the swell. */
    SWELL_PERIOD("swell-period", 408, 68),
    /** The strength and the side of the wind. */
    WIND("wind-moderate", 492, 70),
    /** The time in the water. */
    TIME("water-time", 566, 112),
    /** The waves caught. */
    WAVES("waves", 690, 64),
    /** The average height of the waves. */
    AVERAGE("wave-average", 768, 84),
    /** The height of the largest wave. */
    LARGEST("wave-largest", 862, 84),
    /** The length of the longest ride. */
    LONGEST("ride-length", 956, 98),
    /** The duration of the ride that lasted most. */
    LASTING("ride-time", 1060, 84),
    /** The manoeuvres. */
    MANOEUVRES("manoeuvre", 1148, 64);

    /** The name of the icon. */
    private final String icon;
    /** The left of its values. */
    private final int left;
    /** The width of its values. */
    private final int width;

    /**
     * Create a column.
     * 
     * @param icon The name of the icon.
     * @param left The left of its values.
     * @param width The width of its values.
     */
    LogColumn(String icon, int left, int width)
    {
        this.icon = icon;
        this.left = left;
        this.width = width;
    }

    /**
     * Find the column at a horizontal place.
     * 
     * @param x The place.
     * @return The column, empty between two of them.
     */
    public static Optional<LogColumn> at(double x)
    {
        for (final LogColumn column : values())
        {
            if (x >= column.left && x < column.left + column.width)
            {
                return Optional.of(column);
            }
        }
        return Optional.empty();
    }

    /**
     * Get the name of the icon.
     * 
     * @return The name.
     */
    public String getIcon()
    {
        return icon;
    }

    /**
     * Get the left of its values.
     * 
     * @return The left.
     */
    public int getLeft()
    {
        return left;
    }

    /**
     * Get the width of its values.
     * 
     * @return The width.
     */
    public int getWidth()
    {
        return width;
    }
}
