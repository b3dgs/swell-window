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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * Test {@link Agenda}, {@link AgendaEvent} and {@link Availability}.
 */
final class AgendaTest
{
    /** Days of the statistics: ten years. */
    private static final int DAYS = 10 * Calendar.DAYS_PER_YEAR;
    /** Seeds of the statistics. */
    private static final int SEEDS = 10;
    /** Precision of a share. */
    private static final double PRECISION = 0.01;

    /**
     * Get the availability of many days.
     * 
     * @param seed The seed.
     * @return The availability of each day, from day 0.
     */
    private static List<Availability> days(long seed)
    {
        final Agenda agenda = new Agenda(seed);
        final List<Availability> days = new ArrayList<>();
        for (int day = 0; day < DAYS; day++)
        {
            days.add(agenda.at(day));
        }
        return days;
    }

    /**
     * Test that the weeks follow one another from the day of the week of day 0, work days first.
     */
    @Test
    void testWeek()
    {
        assertTrue(Tuning.AGENDA_WORK_DAYS > 0 && Tuning.AGENDA_WORK_DAYS < Tuning.AGENDA_WEEK_DAYS);
        assertEquals(Tuning.AGENDA_FIRST_WEEKDAY, Agenda.weekday(0));
        for (int day = 0; day < Calendar.DAYS_PER_YEAR; day++)
        {
            final int weekday = Agenda.weekday(day);
            assertEquals(weekday % Tuning.AGENDA_WEEK_DAYS + 1, Agenda.weekday(day + 1));
            assertEquals(weekday, Agenda.weekday(day + Tuning.AGENDA_WEEK_DAYS));
            assertEquals(weekday <= Tuning.AGENDA_WORK_DAYS, Agenda.isWorkday(day));
        }
    }

    /**
     * Test that the shares of each availability over ten years match the week and the chances of the events.
     */
    @Test
    void testShares()
    {
        final Map<Availability, Integer> counts = new EnumMap<>(Availability.class);
        for (int seed = 0; seed < SEEDS; seed++)
        {
            days(seed).forEach(day -> counts.merge(day, Integer.valueOf(1), Integer::sum));
        }
        final double total = (double) SEEDS * DAYS;
        final double work = (double) Tuning.AGENDA_WORK_DAYS / Tuning.AGENDA_WEEK_DAYS;
        final double blocked = (1.0 - work) * Tuning.AGENDA_BLOCK_CHANCE;
        final double freed = work * Tuning.AGENDA_FREE_CHANCE;

        assertEquals(work - freed, counts.get(Availability.WORK).intValue() / total, PRECISION);
        assertEquals(blocked, counts.get(Availability.BLOCKED).intValue() / total, PRECISION);
        assertEquals(1.0 - work - blocked + freed, counts.get(Availability.FREE).intValue() / total, PRECISION);
        assertFalse(counts.containsKey(Availability.LEAVE));
    }

    /**
     * Test that an event, and only an event, changes the day of the week.
     */
    @Test
    void testEvent()
    {
        final Agenda agenda = new Agenda(1L);
        int events = 0;
        for (int day = 0; day < Calendar.DAYS_PER_YEAR; day++)
        {
            final boolean event = agenda.event(day).isPresent();
            final Availability usual = Agenda.isWorkday(day) ? Availability.WORK : Availability.FREE;
            assertEquals(event, agenda.at(day) != usual);
            events += event ? 1 : 0;
            final int today = day;
            agenda.event(day).ifPresent(found -> assertEquals(!Agenda.isWorkday(today), found.isBlocking()));
        }
        assertTrue(events > 0);
    }

    /**
     * Test that every event happens, those of a free day and those of a work day.
     */
    @Test
    void testEvents()
    {
        final Set<AgendaEvent> seen = EnumSet.noneOf(AgendaEvent.class);
        for (int seed = 0; seed < SEEDS; seed++)
        {
            final Agenda agenda = new Agenda(seed);
            for (int day = 0; day < Calendar.DAYS_PER_YEAR; day++)
            {
                agenda.event(day).ifPresent(seen::add);
            }
        }
        assertEquals(EnumSet.allOf(AgendaEvent.class), seen);
    }

    /**
     * Test that a day is the same asked twice or in another order, and that another seed gives other days.
     */
    @Test
    void testDeterminism()
    {
        final List<Availability> expected = days(3L);
        final Agenda agenda = new Agenda(3L);
        final List<Availability> backward = new ArrayList<>();
        for (int day = DAYS - 1; day >= 0; day--)
        {
            assertEquals(agenda.at(day), agenda.at(day));
            backward.add(agenda.at(day));
        }
        Collections.reverse(backward);
        assertEquals(expected, backward);
        assertNotEquals(expected, days(4L));
    }

    /**
     * Test the days a session is possible.
     */
    @Test
    void testOpen()
    {
        assertTrue(Availability.FREE.isOpen());
        assertTrue(Availability.LEAVE.isOpen());
        assertFalse(Availability.WORK.isOpen());
        assertFalse(Availability.BLOCKED.isOpen());
    }

    /**
     * Test that a negative day is refused.
     */
    @Test
    void testInvalid()
    {
        final Agenda agenda = new Agenda(1L);
        assertThrows(IllegalArgumentException.class, () -> Agenda.weekday(-1));
        assertThrows(IllegalArgumentException.class, () -> agenda.at(-1));
        assertThrows(IllegalArgumentException.class, () -> agenda.event(-1));
    }
}
