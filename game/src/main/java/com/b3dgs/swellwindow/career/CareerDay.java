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
package com.b3dgs.swellwindow.career;

import java.util.Comparator;
import java.util.List;

import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Season;
import com.b3dgs.swellwindow.sea.Tide;

/**
 * A day of the calendar, as it is shown today. The sandbanks are not in it: they are never forecast.
 * 
 * @param day The day index, from 0.
 * @param availability The availability of the character.
 * @param slots The four slots, in order.
 */
public record CareerDay(int day, Availability availability, List<CareerSlot> slots)
{
    /**
     * Create a day.
     */
    public CareerDay
    {
        slots = List.copyOf(slots);
    }

    /**
     * Get the year.
     * 
     * @return The year, from 1.
     */
    public int year()
    {
        return Calendar.year(day);
    }

    /**
     * Get the month.
     * 
     * @return The month, from 1.
     */
    public int month()
    {
        return Calendar.month(day);
    }

    /**
     * Get the day of the month.
     * 
     * @return The day of the month, from 1.
     */
    public int dayOfMonth()
    {
        return Calendar.dayOfMonth(day);
    }

    /**
     * Get the season.
     * 
     * @return The season.
     */
    public Season season()
    {
        return Calendar.season(day);
    }

    /**
     * Get the day of the week.
     * 
     * @return The day of the week, from 1 for the first work day.
     */
    public int weekday()
    {
        return Agenda.weekday(day);
    }

    /**
     * Get the high and low waters of the day, exact.
     * 
     * @return The waters, in order.
     */
    public List<Tide.Water> tides()
    {
        return slots.get(0).forecast().tides();
    }

    /**
     * Get the slot of the best rating, past or not.
     * 
     * @return The slot, the first of several as good.
     */
    public CareerSlot best()
    {
        return slots.stream()
                    .max(Comparator.comparingDouble((CareerSlot slot) -> slot.forecast().rating())
                                   .thenComparing(CareerSlot::slot, Comparator.reverseOrder()))
                    .orElseThrow();
    }
}
