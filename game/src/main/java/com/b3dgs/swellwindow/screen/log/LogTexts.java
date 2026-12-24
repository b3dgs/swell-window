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
package com.b3dgs.swellwindow.screen.log;

import com.b3dgs.swellwindow.log.LogConditions;
import com.b3dgs.swellwindow.log.LogCount;
import com.b3dgs.swellwindow.log.LogEnd;
import com.b3dgs.swellwindow.log.LogEntry;
import com.b3dgs.swellwindow.log.LogRecord;
import com.b3dgs.swellwindow.log.LogWaves;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.settings.ScreenTexts;

/**
 * The texts of the log, from its values. What there is nothing of is a dash.
 */
public final class LogTexts
{
    /** Start of the key of the detail of a session the player did not end. */
    private static final String DETAIL = "log.detail-";

    /** What there is nothing of. */
    private static final String NOTHING = "-";
    /** Start of the keys of the names. */
    private static final String NAME = "log.name.";

    /** The texts. */
    private final ScreenTexts texts;

    /**
     * Create the texts.
     * 
     * @param texts The texts of the screens.
     */
    public LogTexts(ScreenTexts texts)
    {
        super();
        this.texts = texts;
    }

    /**
     * Get the name of a value.
     * 
     * @param id The end of its key.
     * @return The name.
     */
    public String getName(String id)
    {
        return texts.get(NAME + id);
    }

    /**
     * Get the name of a record.
     * 
     * @param kind The record.
     * @return The name.
     */
    public String getName(LogRecord kind)
    {
        return getName(ScreenTexts.id(kind));
    }

    /**
     * Get the value of a record.
     * 
     * @param kind The record.
     * @param value The value.
     * @return The text.
     */
    public String getValue(LogRecord kind, double value)
    {
        final String text;
        if (value > 0.0)
        {
            text = switch (kind)
            {
                case LARGEST_WAVE -> texts.height(value);
                case LONGEST_RIDE -> texts.length(value);
                // whole seconds, that tell one ride from another
                case LONGEST_TIME -> texts.unit("seconds", value, 0);
                case LONGEST_SESSION -> texts.duration(value);
                case MOST_WAVES, DAYS_IN_A_ROW -> texts.number(value, 0);
            };
        }
        else
        {
            text = NOTHING;
        }
        return text;
    }

    /**
     * Get the value of a column that the totals have too.
     * 
     * @param column The column, none of those of the conditions.
     * @param seconds The time in the water, in seconds.
     * @param waves The waves.
     * @return The text.
     */
    public String getValue(LogColumn column, double seconds, LogWaves waves)
    {
        return switch (column)
        {
            case TIME -> texts.duration(seconds);
            case WAVES -> texts.number(waves.count(), 0);
            case AVERAGE -> waves.count() == 0 ? NOTHING : texts.height(waves.average());
            case LARGEST -> getValue(LogRecord.LARGEST_WAVE, waves.largest());
            case LONGEST -> getValue(LogRecord.LONGEST_RIDE, waves.longest());
            case LASTING -> getValue(LogRecord.LONGEST_TIME, waves.lasting());
            case MANOEUVRES -> texts.number(waves.manoeuvres(), 0);
            default -> throw new IllegalArgumentException("not a column of the totals: " + column);
        };
    }

    /**
     * Get the conditions of a session in words.
     * 
     * @param conditions The conditions.
     * @return The text.
     */
    public String getConditions(LogConditions conditions)
    {
        return texts.conditions(WaveMath.PeriodClass.of(conditions.period()),
                                conditions.strength(),
                                conditions.side(),
                                conditions.rising());
    }

    /**
     * Get what the table does not show of a session: the difficulty, the water, the broken waves and
     * the endurance.
     * 
     * @param entry The session.
     * @return The text.
     */
    public String getDetail(LogEntry entry)
    {
        final LogCount count = entry.count();
        return texts.get(count.end() == LogEnd.ASKED ? "log.detail" : DETAIL + ScreenTexts.id(count.end()),
                         texts.temperature(entry.conditions().water()),
                         Integer.toString(count.passes()),
                         Integer.toString(count.tumbles()),
                         texts.percent(count.energy()),
                         texts.get("difficulty", entry.difficulty()));
    }
}
