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
package com.b3dgs.swellwindow.save;

import java.util.ArrayList;
import java.util.List;

import com.b3dgs.lionengine.Configuration;
import com.b3dgs.lionengine.JsonArray;
import com.b3dgs.lionengine.JsonWriter;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.log.LogBook;
import com.b3dgs.swellwindow.log.LogConditions;
import com.b3dgs.swellwindow.log.LogCount;
import com.b3dgs.swellwindow.log.LogEnd;
import com.b3dgs.swellwindow.log.LogEntry;
import com.b3dgs.swellwindow.log.LogWaves;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.settings.Settings;

/**
 * The log in the file of a saved game (REQ-19): an object for each session, from the first. It has the version of the
 * {@link SaveFile}.
 */
final class SaveLog
{
    /** Member of the day index. */
    private static final String DAY = "day";
    /** Member of the height of the swell. */
    private static final String HEIGHT = "height";
    /** Member of a slot. */
    private static final String SLOT = "slot";
    /** Member of the difficulty, from the version {@link #DIFFICULTY_VERSION} on. */
    private static final String DIFFICULTY = "difficulty";
    /** First version of the file with the difficulty of a session. */
    private static final int DIFFICULTY_VERSION = 2;
    /** Member of the period of the swell. */
    private static final String PERIOD = "period";
    /** Member of the speed of the wind. */
    private static final String WIND = "wind";
    /** Member of the side of the wind. */
    private static final String SIDE = "side";
    /** Member of the height of the tide. */
    private static final String TIDE = "tide";
    /** Member that tells if the tide rose. */
    private static final String RISING = "rising";
    /** Member of the temperature of the water. */
    private static final String WATER = "water";
    /** Member of a time in seconds. */
    private static final String SECONDS = "seconds";
    /** Member of the broken waves passed. */
    private static final String PASSES = "passes";
    /** Member of the broken waves that took the surfer. */
    private static final String TUMBLES = "tumbles";
    /** Member of the endurance left. */
    private static final String ENERGY = "energy";
    /** Member of the end of the session. */
    private static final String END = "end";
    /** Member of the waves ridden. */
    private static final String WAVES = "waves";
    /** Member of the number of waves. */
    private static final String COUNT = "count";
    /** Member of the sum of the heights of the waves. */
    private static final String HEIGHTS = "heights";
    /** Member of the height of the largest wave. */
    private static final String LARGEST = "largest";
    /** Member of the length of the longest ride. */
    private static final String LONGEST = "longest";
    /** Member of the duration of the ride that lasted most. */
    private static final String LASTING = "lasting";
    /** Member of the largest speed. */
    private static final String FASTEST = "fastest";
    /** Member of the number of manoeuvres. */
    private static final String MANOEUVRES = "manoeuvres";

    /**
     * Write a row of the log.
     * 
     * @param file The file.
     * @param entry The row.
     */
    static void write(JsonWriter file, LogEntry entry)
    {
        final LogConditions conditions = entry.conditions();
        final LogCount count = entry.count();
        file.beginObject();
        SaveFile.write(file, DAY, entry.day());
        SaveFile.write(file, SLOT, ScreenTexts.id(entry.slot()));
        SaveFile.write(file, DIFFICULTY, ScreenTexts.id(entry.difficulty()));
        SaveFile.write(file, HEIGHT, conditions.height());
        SaveFile.write(file, PERIOD, conditions.period());
        SaveFile.write(file, WIND, conditions.wind());
        SaveFile.write(file, SIDE, ScreenTexts.id(conditions.side()));
        SaveFile.write(file, TIDE, conditions.tide());
        file.name(RISING).value(conditions.rising());
        SaveFile.write(file, WATER, conditions.water());
        SaveFile.write(file, SECONDS, count.seconds());
        SaveFile.write(file, PASSES, count.passes());
        SaveFile.write(file, TUMBLES, count.tumbles());
        SaveFile.write(file, ENERGY, count.energy());
        SaveFile.write(file, END, ScreenTexts.id(count.end()));
        final LogWaves waves = count.waves();
        file.name(WAVES).beginObject();
        SaveFile.write(file, COUNT, waves.count());
        SaveFile.write(file, HEIGHTS, waves.heights());
        SaveFile.write(file, LARGEST, waves.largest());
        SaveFile.write(file, LONGEST, waves.longest());
        SaveFile.write(file, LASTING, waves.lasting());
        SaveFile.write(file, FASTEST, waves.fastest());
        SaveFile.write(file, MANOEUVRES, waves.manoeuvres());
        file.endObject().endObject();
    }

    /**
     * Read the log.
     * 
     * @param rows Its rows.
     * @param version The version of the file.
     * @return The log.
     */
    static LogBook read(JsonArray rows, int version)
    {
        final List<LogEntry> entries = new ArrayList<>();
        for (int index = 0; index < rows.size(); index++)
        {
            entries.add(readEntry(new Configuration(rows.get(index).asObject()), version));
        }
        return new LogBook(entries);
    }

    /**
     * Read a row of the log.
     * 
     * @param row Its object.
     * @param version The version of the file.
     * @return The row, in the real difficulty for a file from before the choice of it: the closest to what it was.
     */
    private static LogEntry readEntry(Configuration row, int version)
    {
        final LogConditions conditions = new LogConditions(row.getDouble(HEIGHT),
                                                           row.getDouble(PERIOD),
                                                           row.getDouble(WIND),
                                                           Settings.getChoice(row, SIDE, WaveMath.WindSide.values()),
                                                           row.getDouble(TIDE),
                                                           row.getBoolean(RISING),
                                                           row.getDouble(WATER));
        final LogCount count = new LogCount(row.getDouble(SECONDS),
                                            readWaves(row.getObject(WAVES)),
                                            row.getInt(PASSES),
                                            row.getInt(TUMBLES),
                                            row.getDouble(ENERGY),
                                            Settings.getChoice(row, END, LogEnd.values()));
        final Difficulty difficulty = version < DIFFICULTY_VERSION ? Difficulty.REAL
                                                                   : Settings.getChoice(row,
                                                                                        DIFFICULTY,
                                                                                        Difficulty.values());
        return new LogEntry(row.getInt(DAY),
                            Settings.getChoice(row, SLOT, Slot.values()),
                            difficulty,
                            conditions,
                            count);
    }

    /**
     * Read the waves of a row.
     * 
     * @param object Their object.
     * @return The waves.
     */
    private static LogWaves readWaves(Configuration object)
    {
        return new LogWaves(object.getInt(COUNT),
                            object.getDouble(HEIGHTS),
                            object.getDouble(LARGEST),
                            object.getDouble(LONGEST),
                            object.getDouble(LASTING),
                            object.getDouble(FASTEST),
                            object.getInt(MANOEUVRES));
    }

    /**
     * Private constructor.
     */
    private SaveLog()
    {
        throw new UnsupportedOperationException();
    }
}
