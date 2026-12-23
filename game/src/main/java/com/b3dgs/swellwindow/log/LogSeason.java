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
package com.b3dgs.swellwindow.log;

import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Season;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * A season of a year of the log. The winter that goes from a year to the next belongs to the one it ends in.
 * 
 * @param season The season.
 * @param year The year, from 1.
 */
public record LogSeason(Season season, int year)
{
    /**
     * Get the season of a day.
     * 
     * @param day The day index, from 0.
     * @return The season.
     * @throws IllegalArgumentException If the day is negative.
     */
    public static LogSeason of(int day)
    {
        final Season season = Calendar.season(day);
        final int year = Calendar.year(day);
        // the months before the end of the year of the season that goes over it
        final boolean over = season.getFirstMonth() + Season.MONTHS - 1 > Tuning.CALENDAR_MONTHS;
        return new LogSeason(season, over && Calendar.month(day) >= season.getFirstMonth() ? year + 1 : year);
    }
}
