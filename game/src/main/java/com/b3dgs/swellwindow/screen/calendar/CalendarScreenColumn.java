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
package com.b3dgs.swellwindow.screen.calendar;

import java.util.Optional;

import com.b3dgs.swellwindow.ui.ScreenLayout;

/**
 * The columns of the slots of the calendar, from left to right. Only an icon is over them: the pointer over the icons
 * gives their name.
 */
public enum CalendarScreenColumn
{
    /** Height of the swell. */
    SWELL_HEIGHT(270, "swell-height"),
    /** Period of the swell. */
    SWELL_PERIOD(364, "swell-period"),
    /** Direction of the swell. */
    SWELL_DIRECTION(440, "swell-direction"),
    /** Strength, direction, side and speed of the wind. */
    WIND(486, "wind-moderate"),
    /** Temperature of the air. */
    AIR_TEMPERATURE(728, "air-temperature"),
    /** Temperature of the water. */
    WATER_TEMPERATURE(800, "water-temperature"),
    /** Way and height of the tide. */
    TIDE_LEVEL(892, "tide-level"),
    /** Whether a session can start, or an uncertain forecast. */
    SESSION(1038, "session"),
    /** Rating of the conditions. */
    RATING(1084, "rating");

    /** The left. */
    private final int left;
    /** The name of the icon. */
    private final String icon;

    /**
     * Create a column.
     * 
     * @param left The left, in pixels of the logical frame.
     * @param icon The name of the icon.
     */
    CalendarScreenColumn(int left, String icon)
    {
        this.left = left;
        this.icon = icon;
    }

    /**
     * Find the column at a place.
     * 
     * @param x The place across the screen, in pixels of the logical frame.
     * @return The column, empty on the names of the slots and out of the rows.
     */
    public static Optional<CalendarScreenColumn> at(double x)
    {
        Optional<CalendarScreenColumn> found = Optional.empty();
        for (final CalendarScreenColumn column : values())
        {
            if (x >= column.left && x < ScreenLayout.RIGHT)
            {
                found = Optional.of(column);
            }
        }
        return found;
    }

    /**
     * Get the left.
     * 
     * @return The left, in pixels of the logical frame.
     */
    public int getLeft()
    {
        return left;
    }

    /**
     * Get the icon.
     * 
     * @return The name of the icon.
     */
    public String getIcon()
    {
        return icon;
    }
}
