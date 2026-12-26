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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

/**
 * Test {@link Calendar}.
 */
final class CalendarTest
{
    /** Precision of a fraction of the year. */
    private static final double PRECISION = 1.0E-12;
    /** Years walked by the calendar test: enough to cross the end of a year. */
    private static final int YEARS = 3;

    /**
     * Test the constructor.
     * 
     * @throws ReflectiveOperationException If the constructor is not found.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        Utility.assertConstructorPrivate(Calendar.class);
    }

    /**
     * Test the days of the week: they follow each other, and the last ones are the week end.
     */
    @Test
    void testWeek()
    {
        assertEquals(Tuning.AGENDA_FIRST_WEEKDAY, Calendar.weekday(0));
        for (int day = 0; day < 3 * Tuning.AGENDA_WEEK_DAYS; day++)
        {
            assertEquals(Calendar.weekday(day) % Tuning.AGENDA_WEEK_DAYS + 1, Calendar.weekday(day + 1));
            assertEquals(Calendar.weekday(day) > Tuning.AGENDA_WORK_DAYS, Calendar.isWeekend(day));
        }
        assertThrows(IllegalArgumentException.class, () -> Calendar.weekday(-1));
    }

    /**
     * Test every date of successive years, counted one day at a time.
     */
    @Test
    void testDates()
    {
        int day = 0;
        for (int year = 1; year <= YEARS; year++)
        {
            int dayOfYear = 1;
            for (int month = 1; month <= Tuning.CALENDAR_MONTHS; month++)
            {
                for (int dayOfMonth = 1; dayOfMonth <= Tuning.CALENDAR_MONTH_DAYS; dayOfMonth++)
                {
                    assertEquals(year, Calendar.year(day));
                    assertEquals(month, Calendar.month(day));
                    assertEquals(dayOfMonth, Calendar.dayOfMonth(day));
                    assertEquals(dayOfYear, Calendar.dayOfYear(day));
                    assertSame(Season.of(month), Calendar.season(day));
                    day++;
                    dayOfYear++;
                }
            }
        }
        assertEquals(YEARS * Calendar.DAYS_PER_YEAR, day);
    }

    /**
     * Test that the time of a day and the day of a time agree, up to the last instant of the day.
     */
    @Test
    void testDayTime()
    {
        for (int day = 0; day < YEARS * Calendar.DAYS_PER_YEAR; day++)
        {
            final double start = Calendar.time(day);
            final double last = Math.nextDown(start + Calendar.SECONDS_PER_DAY);

            assertEquals((double) day * Calendar.SECONDS_PER_DAY, start);
            assertEquals(day, Calendar.day(start));
            assertEquals(0.0, Calendar.timeOfDay(start));
            assertEquals(day, Calendar.day(last));
            assertTrue(Calendar.timeOfDay(last) < Calendar.SECONDS_PER_DAY);
        }
    }

    /**
     * Test the slot of a time: its start is included, its end is not, and the hours outside the slots have none.
     */
    @Test
    void testSlot()
    {
        final int day = Calendar.DAYS_PER_YEAR - 1;
        for (final Slot slot : Slot.values())
        {
            final double start = Calendar.time(day, slot);
            final double end = start + slot.getDuration();

            assertEquals(Calendar.time(day) + slot.getStart(), start);
            assertEquals(day, Calendar.day(start));
            assertEquals(Optional.of(slot), Calendar.slot(start));
            assertEquals(Optional.of(slot), Calendar.slot(Math.nextDown(end)));
            assertTrue(Calendar.slot(end).filter(slot::equals).isEmpty());
        }
        assertEquals(Optional.empty(), Calendar.slot(Calendar.time(day)));
        assertEquals(Optional.empty(), Calendar.slot(Math.nextDown(Calendar.time(day + 1))));
    }

    /**
     * Test that the fraction of the year grows from 0 to under 1 and starts again.
     */
    @Test
    void testYearFraction()
    {
        final double newYear = Calendar.time(Calendar.DAYS_PER_YEAR);

        assertEquals(0.0, Calendar.yearFraction(0.0));
        assertEquals(0.5, Calendar.yearFraction(newYear / 2.0), PRECISION);
        assertEquals(1.0, Calendar.yearFraction(Math.nextDown(newYear)), PRECISION);
        assertTrue(Calendar.yearFraction(Math.nextDown(newYear)) < 1.0);
        assertEquals(0.0, Calendar.yearFraction(newYear));
        for (int day = 0; day < Calendar.DAYS_PER_YEAR; day++)
        {
            final double noon = Calendar.time(day) + Calendar.SECONDS_PER_DAY / 2.0;
            assertEquals((day + 0.5) / Calendar.DAYS_PER_YEAR, Calendar.yearFraction(newYear + noon), PRECISION);
        }
    }

    /**
     * Test that the days and the times before day 0, the times after the last day and the times that are not finite are
     * refused.
     */
    @Test
    void testRefused()
    {
        final double end = Calendar.time(Integer.MAX_VALUE) + Calendar.SECONDS_PER_DAY;
        assertEquals(Integer.MAX_VALUE, Calendar.day(Math.nextDown(end)));

        assertThrows(IllegalArgumentException.class, () -> Calendar.year(-1));
        assertThrows(IllegalArgumentException.class, () -> Calendar.month(-1));
        assertThrows(IllegalArgumentException.class, () -> Calendar.dayOfMonth(-1));
        assertThrows(IllegalArgumentException.class, () -> Calendar.dayOfYear(-1));
        assertThrows(IllegalArgumentException.class, () -> Calendar.season(-1));
        assertThrows(IllegalArgumentException.class, () -> Calendar.time(-1));
        assertThrows(IllegalArgumentException.class, () -> Calendar.time(-1, Slot.DAWN));
        for (final double time : new double[] {-1.0, end, Double.NaN, Double.POSITIVE_INFINITY})
        {
            assertThrows(IllegalArgumentException.class, () -> Calendar.day(time));
            assertThrows(IllegalArgumentException.class, () -> Calendar.timeOfDay(time));
            assertThrows(IllegalArgumentException.class, () -> Calendar.slot(time));
            assertThrows(IllegalArgumentException.class, () -> Calendar.yearFraction(time));
        }
    }
}
