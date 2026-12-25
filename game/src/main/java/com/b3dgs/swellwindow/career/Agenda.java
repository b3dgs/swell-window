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

import java.util.List;
import java.util.Optional;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Randomness.Use;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * The days of the character as life gives them: weeks of work days then free days, and random events that block a free
 * day or free a work day. The same day always gives the same answer, whatever was asked before. The leave days are not
 * here: they are a choice of the player, kept by the {@link Career}.
 */
public final class Agenda
{
    /** The seed of the game. */
    private final long seed;

    /**
     * Create the agenda of a game.
     * 
     * @param seed The seed of the game.
     */
    public Agenda(long seed)
    {
        this.seed = seed;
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
        final int inWeek = Check.range(day, 0, Integer.MAX_VALUE, "day") % Tuning.AGENDA_WEEK_DAYS;
        return (inWeek + Tuning.AGENDA_FIRST_WEEKDAY - 1) % Tuning.AGENDA_WEEK_DAYS + 1;
    }

    /**
     * Check if a day is a work day of the week, whatever the events.
     * 
     * @param day The day index, from 0.
     * @return <code>true</code> for a work day, <code>false</code> for a free one.
     * @throws IllegalArgumentException If the day is negative.
     */
    public static boolean isWorkday(int day)
    {
        return weekday(day) <= Tuning.AGENDA_WORK_DAYS;
    }

    /**
     * Get the event of a day.
     * 
     * @param day The day index, from 0.
     * @return The event, or empty for a day as the week has it.
     * @throws IllegalArgumentException If the day is negative.
     */
    public Optional<AgendaEvent> event(int day)
    {
        final boolean work = isWorkday(day);
        final RandomSource random = Randomness.stream(seed, Use.AGENDA, day);
        final boolean happens = random.nextDouble() < (work ? Tuning.AGENDA_FREE_CHANCE : Tuning.AGENDA_BLOCK_CHANCE);
        final List<AgendaEvent> events = AgendaEvent.getAll(!work);
        return happens ? Optional.of(events.get(random.nextInt(events.size()))) : Optional.empty();
    }

    /**
     * Get the availability of the character, without any leave day.
     * 
     * @param day The day index, from 0.
     * @return The availability, never {@link Availability#LEAVE}.
     * @throws IllegalArgumentException If the day is negative.
     */
    public Availability at(int day)
    {
        final boolean event = event(day).isPresent();
        final Availability availability;
        if (isWorkday(day))
        {
            availability = event ? Availability.FREE : Availability.WORK;
        }
        else
        {
            availability = event ? Availability.BLOCKED : Availability.FREE;
        }
        return availability;
    }
}
