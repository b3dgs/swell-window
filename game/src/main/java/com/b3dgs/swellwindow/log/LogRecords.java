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
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * The personal records of a log, and the sessions that set them. A session as good as the best sets none.
 */
public final class LogRecords
{
    /** The value of each record set. */
    private final Map<LogRecord, Double> best = new EnumMap<>(LogRecord.class);
    /** The rank of the session that holds each record set. */
    private final Map<LogRecord, Integer> holders = new EnumMap<>(LogRecord.class);
    /** The records each session set when it ended. */
    private final List<Set<LogRecord>> broken = new ArrayList<>();

    /**
     * Find the records of a log.
     * 
     * @param book The log.
     */
    LogRecords(LogBook book)
    {
        super();
        for (int rank = 0; rank < book.entries().size(); rank++)
        {
            broken.add(find(book, rank));
        }
    }

    /**
     * Find the records a session sets over those before it, and take them.
     * 
     * @param book The log.
     * @param rank The rank of the session.
     * @return The records.
     */
    private Set<LogRecord> find(LogBook book, int rank)
    {
        final Set<LogRecord> found = EnumSet.noneOf(LogRecord.class);
        final LogCount count = book.entries().get(rank).count();
        final int days = book.getDays(rank);
        for (final LogRecord kind : LogRecord.values())
        {
            final double value = kind.getValue(count, days);
            if (value > getBest(kind))
            {
                best.put(kind, Double.valueOf(value));
                holders.put(kind, Integer.valueOf(rank));
                found.add(kind);
            }
        }
        return found;
    }

    /**
     * Get the value of a record.
     * 
     * @param kind The record.
     * @return The value, 0 if none is set.
     */
    public double getBest(LogRecord kind)
    {
        final Double value = best.get(kind);
        return value == null ? 0.0 : value.doubleValue();
    }

    /**
     * Get the session that holds a record.
     * 
     * @param kind The record.
     * @return Its rank from the first session, or empty if none is set.
     */
    public Optional<Integer> getHolder(LogRecord kind)
    {
        return Optional.ofNullable(holders.get(kind));
    }

    /**
     * Get the records a session set when it ended, whether they were beaten since or not.
     * 
     * @param rank The rank of the session, from the first.
     * @return The records, in order.
     */
    public Set<LogRecord> getBroken(int rank)
    {
        return Collections.unmodifiableSet(broken.get(rank));
    }
}
