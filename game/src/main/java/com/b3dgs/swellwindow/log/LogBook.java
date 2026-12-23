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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.b3dgs.swellwindow.common.Check;

/**
 * The log of a game (REQ-18): a row for each session, from the first. Improving it is the goal of the game.
 * 
 * @param entries The rows.
 */
public record LogBook(List<LogEntry> entries)
{
    /** The log of a new game. */
    public static final LogBook EMPTY = new LogBook(List.of());

    /**
     * Create a log.
     * 
     * @throws IllegalArgumentException If a session is before the one of the row over it.
     */
    public LogBook
    {
        entries = List.copyOf(entries);
        int last = 0;
        for (final LogEntry entry : entries)
        {
            last = Check.range(entry.day(), last, Integer.MAX_VALUE, "day");
        }
    }

    /**
     * Get the log with a session more.
     * 
     * @param entry The session.
     * @return The log.
     * @throws IllegalArgumentException If the session is before the last one.
     */
    public LogBook with(LogEntry entry)
    {
        final List<LogEntry> more = new ArrayList<>(entries);
        more.add(entry);
        return new LogBook(more);
    }

    /**
     * Get the last session.
     * 
     * @return The session, or empty before the first one.
     */
    public Optional<LogEntry> getLast()
    {
        return entries.isEmpty() ? Optional.empty() : Optional.of(entries.get(entries.size() - 1));
    }

    /**
     * Get the totals of all the sessions.
     * 
     * @return The totals.
     */
    public LogTotal getTotal()
    {
        return LogTotal.of(entries);
    }

    /**
     * Get the totals of a season.
     * 
     * @param season The season.
     * @return The totals.
     */
    public LogTotal getTotal(LogSeason season)
    {
        return LogTotal.of(entries.stream().filter(entry -> LogSeason.of(entry.day()).equals(season)).toList());
    }

    /**
     * Get the days surfed in a row up to a session.
     * 
     * @param rank The rank of the session, from the first.
     * @return The number of days, its own included.
     */
    public int getDays(int rank)
    {
        int days = 1;
        int day = entries.get(rank).day();
        for (int before = rank - 1; before >= 0 && day - entries.get(before).day() <= 1; before--)
        {
            // several sessions of a day are one day
            days += day - entries.get(before).day();
            day = entries.get(before).day();
        }
        return days;
    }

    /**
     * Get the personal records.
     * 
     * @return The records.
     */
    public LogRecords getRecords()
    {
        return new LogRecords(this);
    }
}
