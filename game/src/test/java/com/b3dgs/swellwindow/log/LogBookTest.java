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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.career.CareerCost;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Season;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.forecast.Forecast;
import com.b3dgs.swellwindow.screen.calendar.CalendarScreenSlots;
import com.b3dgs.swellwindow.sea.WaveMath;

/**
 * Test {@link LogBook}, {@link LogRecords}, {@link LogSeason} and {@link LogTotal}: the check of REQ-18, a scripted
 * session gives the expected row and totals.
 */
final class LogBookTest
{
    /** Precision of the sums. */
    private static final double PRECISION = 1.0E-9;
    /** The seed of the careers. */
    private static final long SEED = 11L;

    /**
     * Create a log of sessions, one a day given.
     * 
     * @param days The days.
     * @return The log, a session of a minute each time.
     */
    private static LogBook create(int... days)
    {
        LogBook book = LogBook.EMPTY;
        for (final int day : days)
        {
            book = book.with(new LogEntry(day,
                                          Slot.DAWN,
                                          Difficulty.REAL,
                                          new LogConditions(1.0, 10.0, 5.0, WaveMath.WindSide.ONSHORE, 2.0, true, 15.0),
                                          LogScript.count(60.0)));
        }
        return book;
    }

    /**
     * Test the row of a session: its date, the conditions the calendar showed, and what was counted.
     */
    @Test
    void testRow()
    {
        final Career career = new Career(SEED);
        final Forecast shown = career.calendar().get(0).slots().get(Slot.AFTERNOON.ordinal()).forecast();
        final LogCount count = new LogCount(840.0,
                                            LogWaves.of(LogScript.ride(2.0, 80.0, 2)),
                                            5,
                                            1,
                                            0.25,
                                            LogEnd.EXHAUSTED);
        LogScript.surf(career, Slot.AFTERNOON, count);
        assertEquals(1, career.getLog().entries().size());
        final LogEntry row = career.getLog().getLast().orElseThrow();
        assertEquals(career.getDay(), row.day());
        assertEquals(Slot.AFTERNOON, row.slot());
        assertEquals(count, row.count());
        final LogConditions conditions = row.conditions();
        assertEquals(shown.swell().height(), conditions.height());
        assertEquals(shown.swell().period(), conditions.period());
        assertEquals(shown.wind().strength(), conditions.strength());
        assertEquals(shown.wind().side(), conditions.side());
        assertEquals(CalendarScreenSlots.isRising(shown), conditions.rising());
        assertEquals(shown.water(), conditions.water());
        assertTrue(conditions.tide() >= 0.0);
    }

    /**
     * Test the totals and the records of a scripted career of three sessions, and that a session without any count is a
     * row too.
     */
    @Test
    void testTotals()
    {
        final Career career = new Career(SEED);
        assertEquals(new LogTotal(0, 0.0, LogWaves.NONE), career.getLog().getTotal());
        assertEquals(0.0, career.getLog().getTotal().waves().average());
        LogScript.surf(career,
                       Slot.DAWN,
                       LogScript.count(600.0, LogScript.ride(1.0, 50.0, 1), LogScript.ride(2.0, 30.0, 0)));
        LogScript.surf(career, Slot.EVENING, LogScript.count(900.0, LogScript.ride(1.5, 120.0, 3)));
        LogScript.reachOpen(career);
        career.startSession(Slot.DAWN, Difficulty.REAL);
        career.endSession(new CareerCost(60.0, 0.0), LogScript.count(60.0));

        final LogTotal total = career.getLog().getTotal();
        assertEquals(3, total.sessions());
        assertEquals(1560.0, total.seconds(), PRECISION);
        assertEquals(3, total.waves().count());
        assertEquals(1.5, total.waves().average(), PRECISION);
        assertEquals(2.0, total.waves().largest());
        assertEquals(120.0, total.waves().longest());
        assertEquals(12.0, total.waves().lasting(), PRECISION);
        assertEquals(8.0, total.waves().fastest());
        assertEquals(4, total.waves().manoeuvres());
        assertEquals(LogScript.count(60.0), career.getLog().getLast().orElseThrow().count());

        final LogRecords records = career.getLog().getRecords();
        assertEquals(2.0, records.getBest(LogRecord.LARGEST_WAVE));
        assertEquals(Optional.of(0), records.getHolder(LogRecord.LARGEST_WAVE));
        assertEquals(120.0, records.getBest(LogRecord.LONGEST_RIDE));
        assertEquals(Optional.of(1), records.getHolder(LogRecord.LONGEST_RIDE));
        assertEquals(12.0, records.getBest(LogRecord.LONGEST_TIME), PRECISION);
        assertEquals(2.0, records.getBest(LogRecord.MOST_WAVES));
        assertEquals(Optional.of(0), records.getHolder(LogRecord.MOST_WAVES));
        assertEquals(900.0, records.getBest(LogRecord.LONGEST_SESSION));
        assertTrue(records.getBroken(1)
                          .containsAll(Set.of(LogRecord.LONGEST_RIDE,
                                              LogRecord.LONGEST_TIME,
                                              LogRecord.LONGEST_SESSION)));
        assertFalse(records.getBroken(1).contains(LogRecord.LARGEST_WAVE));
        assertFalse(records.getBroken(2).contains(LogRecord.MOST_WAVES));
    }

    /**
     * Test that a record is set again only by a better session, and that the row that set it first keeps it.
     */
    @Test
    void testRecordsBeaten()
    {
        final LogBook book = create(10, 20, 30);
        assertEquals(Set.of(LogRecord.LONGEST_SESSION), book.getRecords().getBroken(0));
        assertEquals(Set.of(), book.getRecords().getBroken(1));
        assertEquals(Optional.of(0), book.getRecords().getHolder(LogRecord.LONGEST_SESSION));
        assertEquals(Optional.empty(), book.getRecords().getHolder(LogRecord.LARGEST_WAVE));
        assertEquals(0.0, book.getRecords().getBest(LogRecord.LARGEST_WAVE));
        assertEquals(0.0, new LogRecords(LogBook.EMPTY).getBest(LogRecord.MOST_WAVES));
    }

    /**
     * Test the days surfed in a row: one alone is no record, a day without a session starts again, and two sessions of
     * a day count once.
     */
    @Test
    void testDays()
    {
        final LogBook book = create(3, 4, 4, 5, 7, 8, 9, 10);
        assertEquals(1, book.getDays(0));
        assertEquals(2, book.getDays(1));
        assertEquals(2, book.getDays(2));
        assertEquals(3, book.getDays(3));
        assertEquals(1, book.getDays(4));
        assertEquals(4, book.getDays(7));
        final LogRecords records = book.getRecords();
        assertFalse(records.getBroken(0).contains(LogRecord.DAYS_IN_A_ROW));
        assertTrue(records.getBroken(1).contains(LogRecord.DAYS_IN_A_ROW));
        assertFalse(records.getBroken(6).contains(LogRecord.DAYS_IN_A_ROW));
        assertEquals(4.0, records.getBest(LogRecord.DAYS_IN_A_ROW));
        assertEquals(Optional.of(7), records.getHolder(LogRecord.DAYS_IN_A_ROW));
        assertEquals(Optional.empty(), create(1, 3).getRecords().getHolder(LogRecord.DAYS_IN_A_ROW));
    }

    /**
     * Test the seasons: the winter over two years is one, of the year it ends in, and the totals of the seasons make
     * the one of all.
     */
    @Test
    void testSeasons()
    {
        assertEquals(new LogSeason(Season.WINTER, 1), LogSeason.of(0));
        assertEquals(new LogSeason(Season.SPRING, 1), LogSeason.of(Tuning.CAREER_START_DAY));
        assertEquals(LogSeason.of(Calendar.DAYS_PER_YEAR), LogSeason.of(Calendar.DAYS_PER_YEAR - 1));
        assertEquals(new LogSeason(Season.WINTER, 2), LogSeason.of(Calendar.DAYS_PER_YEAR - 1));
        for (int day = 0; day < 2 * Calendar.DAYS_PER_YEAR; day++)
        {
            assertEquals(Calendar.season(day), LogSeason.of(day).season());
        }

        final Career career = new Career(SEED);
        LogScript.play(career, 3L, 150);
        final LogBook book = career.getLog();
        final List<LogTotal> totals = book.entries()
                                          .stream()
                                          .map(entry -> LogSeason.of(entry.day()))
                                          .distinct()
                                          .map(book::getTotal)
                                          .toList();
        assertTrue(totals.size() > 4);
        final LogTotal total = book.getTotal();
        assertEquals(total.sessions(), totals.stream().mapToInt(LogTotal::sessions).sum());
        assertEquals(total.seconds(), totals.stream().mapToDouble(LogTotal::seconds).sum(), 1.0E-6);
        assertEquals(total.waves().count(), totals.stream().mapToInt(season -> season.waves().count()).sum());
        assertEquals(total.waves().largest(),
                     totals.stream().mapToDouble(season -> season.waves().largest()).max().orElseThrow());
    }

    /**
     * Test that a log never goes back in time, and that nothing is less than none.
     */
    @Test
    void testRefused()
    {
        final LogBook book = create(5);
        final LogEntry before = create(4).entries().get(0);
        assertThrows(IllegalArgumentException.class, () -> book.with(before));
        assertThrows(IllegalArgumentException.class, () -> new LogWaves(-1, 0.0, 0.0, 0.0, 0.0, 0.0, 0));
        assertThrows(IllegalArgumentException.class, () -> new LogCount(1.0, LogWaves.NONE, 0, 0, 1.5, LogEnd.ASKED));
    }
}
