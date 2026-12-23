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
package com.b3dgs.swellwindow.common;

/**
 * The seasons of the year, in order from winter, each the same number of whole months.
 */
public enum Season
{
    /** Winter, from month {@link Tuning#CALENDAR_WINTER_MONTH}. */
    WINTER,
    /** Spring. */
    SPRING,
    /** Summer. */
    SUMMER,
    /** Autumn. */
    AUTUMN;

    /** Months in a season. */
    public static final int MONTHS = Tuning.CALENDAR_MONTHS / values().length;

    /**
     * Get the season of a month.
     * 
     * @param month The month, from 1 to {@link Tuning#CALENDAR_MONTHS}.
     * @return The season.
     * @throws IllegalArgumentException If the month is out of the year.
     */
    public static Season of(int month)
    {
        Check.range(month, 1, Tuning.CALENDAR_MONTHS, "month");
        return values()[Math.floorMod(month - Tuning.CALENDAR_WINTER_MONTH, Tuning.CALENDAR_MONTHS) / MONTHS];
    }

    /**
     * Get the first month of the season. Its first day is the solstice or the equinox that opens the season.
     * 
     * @return The month, from 1 to {@link Tuning#CALENDAR_MONTHS}.
     */
    public int getFirstMonth()
    {
        return Math.floorMod(Tuning.CALENDAR_WINTER_MONTH - 1 + ordinal() * MONTHS, Tuning.CALENDAR_MONTHS) + 1;
    }
}
