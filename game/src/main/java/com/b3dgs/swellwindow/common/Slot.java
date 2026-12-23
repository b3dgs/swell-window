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
 * The slots of a day, in order. A session takes one slot; the hours outside the slots, at night or between two slots,
 * belong to none.
 */
public enum Slot
{
    /** Dawn: light land breeze. */
    DAWN(Tuning.CALENDAR_DAWN_HOUR),
    /** Morning. */
    MORNING(Tuning.CALENDAR_MORNING_HOUR),
    /** Afternoon: the sea breeze builds. */
    AFTERNOON(Tuning.CALENDAR_AFTERNOON_HOUR),
    /** Evening. */
    EVENING(Tuning.CALENDAR_EVENING_HOUR);

    /** Start in the day, in seconds. */
    private final double start;

    /**
     * Create a slot.
     * 
     * @param hour The start, in hours from midnight.
     */
    Slot(double hour)
    {
        start = hour * Calendar.SECONDS_PER_HOUR;
    }

    /**
     * Get the start of the slot in its day.
     * 
     * @return The start, in seconds from midnight.
     */
    public double getStart()
    {
        return start;
    }

    /**
     * Get the duration of the slot.
     * 
     * @return The duration, in simulated seconds.
     */
    public double getDuration()
    {
        return Tuning.CALENDAR_SESSION_HOURS * Calendar.SECONDS_PER_HOUR;
    }
}
