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

import java.util.Optional;

/**
 * The fictional year. A date is a day index from 0 and a {@link Slot}; a time is in seconds from the start of day 0,
 * which is the first day of month 1 of year 1. Years, months, days of the month and days of the year count from 1.
 */
public final class Calendar
{
    /** Seconds in an hour. */
    public static final int SECONDS_PER_HOUR = 3600;
    /** Seconds in a day. */
    public static final int SECONDS_PER_DAY = 24 * SECONDS_PER_HOUR;
    /** Days in a year. */
    public static final int DAYS_PER_YEAR = Tuning.CALENDAR_MONTHS * Tuning.CALENDAR_MONTH_DAYS;
    /** End of the last day index, in seconds. */
    private static final double END = (Integer.MAX_VALUE + 1.0) * SECONDS_PER_DAY;

    /**
     * Get the year of a day.
     * 
     * @param day The day index, from 0.
     * @return The year, from 1.
     * @throws IllegalArgumentException If the day is negative.
     */
    public static int year(int day)
    {
        return checkDay(day) / DAYS_PER_YEAR + 1;
    }

    /**
     * Get the month of a day.
     * 
     * @param day The day index, from 0.
     * @return The month, from 1 to {@link Tuning#CALENDAR_MONTHS}.
     * @throws IllegalArgumentException If the day is negative.
     */
    public static int month(int day)
    {
        return checkDay(day) % DAYS_PER_YEAR / Tuning.CALENDAR_MONTH_DAYS + 1;
    }

    /**
     * Get the day of the month of a day.
     * 
     * @param day The day index, from 0.
     * @return The day of the month, from 1 to {@link Tuning#CALENDAR_MONTH_DAYS}.
     * @throws IllegalArgumentException If the day is negative.
     */
    public static int dayOfMonth(int day)
    {
        return checkDay(day) % Tuning.CALENDAR_MONTH_DAYS + 1;
    }

    /**
     * Get the day of the year of a day.
     * 
     * @param day The day index, from 0.
     * @return The day of the year, from 1 to {@link #DAYS_PER_YEAR}.
     * @throws IllegalArgumentException If the day is negative.
     */
    public static int dayOfYear(int day)
    {
        return checkDay(day) % DAYS_PER_YEAR + 1;
    }

    /**
     * Get the day of the week of a day.
     * 
     * @param day The day index, from 0.
     * @return The day of the week, from 1 for the first work day to {@link Tuning#AGENDA_WEEK_DAYS}.
     * @throws IllegalArgumentException If the day is negative.
     */
    public static int weekday(int day)
    {
        final int inWeek = checkDay(day) % Tuning.AGENDA_WEEK_DAYS;
        return (inWeek + Tuning.AGENDA_FIRST_WEEKDAY - 1) % Tuning.AGENDA_WEEK_DAYS + 1;
    }

    /**
     * Check if a day is in a week end, whatever the character has to do.
     * 
     * @param day The day index, from 0.
     * @return <code>true</code> if so, <code>false</code> for a work day.
     * @throws IllegalArgumentException If the day is negative.
     */
    public static boolean isWeekend(int day)
    {
        return weekday(day) > Tuning.AGENDA_WORK_DAYS;
    }

    /**
     * Get the season of a day.
     * 
     * @param day The day index, from 0.
     * @return The season.
     * @throws IllegalArgumentException If the day is negative.
     */
    public static Season season(int day)
    {
        return Season.of(month(day));
    }

    /**
     * Get the start of a day.
     * 
     * @param day The day index, from 0.
     * @return The time of its midnight, in seconds.
     * @throws IllegalArgumentException If the day is negative.
     */
    public static double time(int day)
    {
        return (double) checkDay(day) * SECONDS_PER_DAY;
    }

    /**
     * Get the start of a slot of a day.
     * 
     * @param day The day index, from 0.
     * @param slot The slot.
     * @return The time, in seconds.
     * @throws IllegalArgumentException If the day is negative.
     */
    public static double time(int day, Slot slot)
    {
        return time(day) + slot.getStart();
    }

    /**
     * Get the day of a time.
     * 
     * @param time The time, in seconds.
     * @return The day index, from 0.
     * @throws IllegalArgumentException If the time is negative, not finite or after the last day index.
     */
    public static int day(double time)
    {
        return (int) ((long) checkTime(time) / SECONDS_PER_DAY);
    }

    /**
     * Get the time elapsed since midnight.
     * 
     * @param time The time, in seconds.
     * @return The time in the day, in seconds, from 0 included to {@link #SECONDS_PER_DAY} excluded.
     * @throws IllegalArgumentException If the time is negative, not finite or after the last day index.
     */
    public static double timeOfDay(double time)
    {
        return time - time(day(time));
    }

    /**
     * Get the slot of a time.
     * 
     * @param time The time, in seconds.
     * @return The slot, its start included and its end excluded, or empty at night and between two slots.
     * @throws IllegalArgumentException If the time is negative, not finite or after the last day index.
     */
    public static Optional<Slot> slot(double time)
    {
        final double timeOfDay = timeOfDay(time);
        for (final Slot slot : Slot.values())
        {
            if (timeOfDay >= slot.getStart() && timeOfDay < slot.getStart() + slot.getDuration())
            {
                return Optional.of(slot);
            }
        }
        return Optional.empty();
    }

    /**
     * Get the part of the year elapsed at a time. It grows continuously in the day, for the seasonal curves.
     * 
     * @param time The time, in seconds.
     * @return The fraction, from 0 included at the start of month 1 to 1 excluded.
     * @throws IllegalArgumentException If the time is negative, not finite or after the last day index.
     */
    public static double yearFraction(double time)
    {
        final double year = (double) DAYS_PER_YEAR * SECONDS_PER_DAY;
        return checkTime(time) % year / year;
    }

    /**
     * Check a time.
     * 
     * @param time The time, in seconds.
     * @return The time.
     * @throws IllegalArgumentException If the time is negative, not finite or after the last day index.
     */
    public static double checkTime(double time)
    {
        if (Check.positive(time, "time") >= END)
        {
            throw new IllegalArgumentException("time is after the last day: " + time);
        }
        return time;
    }

    /**
     * Check a day index.
     * 
     * @param day The day index.
     * @return The day index.
     * @throws IllegalArgumentException If the day is negative.
     */
    private static int checkDay(int day)
    {
        return Check.range(day, 0, Integer.MAX_VALUE, "day");
    }

    /**
     * Private constructor.
     */
    private Calendar()
    {
        throw new UnsupportedOperationException();
    }
}
