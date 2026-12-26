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

import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import com.b3dgs.swellwindow.log.LogBook;
import com.b3dgs.swellwindow.log.LogCount;
import com.b3dgs.swellwindow.log.LogRecord;
import com.b3dgs.swellwindow.others.Manners;
import com.b3dgs.swellwindow.ride.Manoeuvre;

/**
 * What the player is told of a session just over (REQ-18): what was counted in it, the records it set and what the
 * character learned.
 * 
 * @param count What was counted.
 * @param moves The number of manoeuvres of each kind done.
 * @param records The records it set, none if it is no row of the log.
 * @param progress What it taught, <code>null</code> if nothing is kept of it.
 * @param quick <code>true</code> for a quick session, that belongs to no game.
 * @param manners How the player got on with the other surfers.
 */
public record CareerReport(LogCount count,
                           Map<Manoeuvre, Integer> moves,
                           Set<LogRecord> records,
                           CareerProgress progress,
                           boolean quick,
                           Manners manners)
{
    /**
     * Get the report of a quick session, of which nothing is kept.
     * 
     * @param count What was counted.
     * @param moves The number of manoeuvres of each kind done.
     * @return The report.
     */
    public static CareerReport ofQuick(LogCount count, Map<Manoeuvre, Integer> moves)
    {
        return new CareerReport(count, moves, Set.of(), null, true, Manners.NONE);
    }

    /**
     * Get the report of the session a game has just ended. One too short to count has neither record nor progress.
     * 
     * @param career The game, after {@link Career#endSession}.
     * @param count What was counted.
     * @param moves The number of manoeuvres of each kind done.
     * @return The report.
     */
    public static CareerReport of(Career career, LogCount count, Map<Manoeuvre, Integer> moves)
    {
        final LogBook book = career.getLog();
        final CareerReport report;
        if (count.isShort())
        {
            report = new CareerReport(count, moves, Set.of(), null, false, Manners.NONE);
        }
        else
        {
            report = new CareerReport(count,
                                      moves,
                                      book.getRecords().getBroken(book.entries().size() - 1),
                                      career.getProgress().orElseThrow(),
                                      false,
                                      Manners.NONE);
        }
        return report;
    }

    /**
     * Get the same report with how the player got on with the other surfers.
     * 
     * @param counted The counts.
     * @return The report.
     */
    public CareerReport with(Manners counted)
    {
        return new CareerReport(count, moves, records, progress, quick, counted);
    }

    /**
     * Get the manoeuvres the character can try since the session.
     * 
     * @return The manoeuvres, from the easiest one.
     */
    public List<Manoeuvre> getOpened()
    {
        return Optional.ofNullable(progress).map(CareerProgress::getOpened).orElseGet(List::of);
    }

    /**
     * Check if the session is one to celebrate: a wave record, or a manoeuvre opened. The first look at the water,
     * whose time is a record, is not.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isBest()
    {
        final Set<LogRecord> ridden = EnumSet.of(LogRecord.LARGEST_WAVE,
                                                 LogRecord.LONGEST_RIDE,
                                                 LogRecord.LONGEST_TIME,
                                                 LogRecord.MOST_WAVES);
        ridden.retainAll(records);
        return !ridden.isEmpty() || !getOpened().isEmpty();
    }
}
