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
package com.b3dgs.swellwindow.screen;

import java.util.List;
import java.util.Set;

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.career.CareerProgress;
import com.b3dgs.swellwindow.log.LogBook;
import com.b3dgs.swellwindow.log.LogCount;
import com.b3dgs.swellwindow.log.LogEntry;
import com.b3dgs.swellwindow.log.LogRecord;
import com.b3dgs.swellwindow.log.LogWaves;
import com.b3dgs.swellwindow.ride.Manoeuvre;
import com.b3dgs.swellwindow.screen.log.LogCell;
import com.b3dgs.swellwindow.screen.log.LogColumn;
import com.b3dgs.swellwindow.screen.log.LogTexts;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenLayout;

/**
 * What the calendar shows of the session of the day once it is done, in place of the slots of today: what it was, what
 * the character learned, then the manoeuvre it opened, the records it set, or its conditions.
 */
final class LogSummary
{
    /** Name of the endurance left, and of its icon. */
    private static final String ENDURANCE = "endurance";
    /** Percents in a whole. */
    private static final double PERCENT = 100.0;
    /** Left of what the session changed in the skills. */
    private static final int GAIN_LEFT = 560;
    /** Top of the name of the session. */
    private static final int NAME_TOP = 118;
    /** Top of the numbers. */
    private static final int CELLS_TOP = 154;
    /** Rows of numbers. */
    private static final int ROWS = 3;
    /** Top of the line of the records. */
    private static final int LINE_TOP = CELLS_TOP + ROWS * LogCell.PITCH + 2;

    /** The texts of the screens. */
    private final ScreenTexts texts;
    /** The texts of the log. */
    private final LogTexts names;
    /** The session. */
    private final LogEntry entry;
    /** The records it set. */
    private final Set<LogRecord> broken;
    /** The days surfed in a row. */
    private final int days;
    /** What it changed in the skills of the character. */
    private final CareerProgress progress;

    /**
     * Create the summary of the last session of a log.
     * 
     * @param texts The texts.
     * @param career The game, with a session done today.
     */
    LogSummary(ScreenTexts texts, Career career)
    {
        super();
        this.texts = texts;
        names = new LogTexts(texts);
        progress = career.getProgress().orElseThrow();
        final LogBook book = career.getLog();
        final int last = book.entries().size() - 1;
        entry = book.entries().get(last);
        broken = book.getRecords().getBroken(last);
        days = book.getDays(last);
    }

    /**
     * Compose the summary.
     * 
     * @param target What is shown.
     */
    void compose(ScreenCanvas target)
    {
        final LogCount count = entry.count();
        final LogWaves waves = count.waves();
        target.text(texts.get("log.session", texts.get("slot", entry.slot())),
                    new ScreenArea(ScreenLayout.LEFT + ScreenLayout.PADDING,
                                   NAME_TOP,
                                   GAIN_LEFT - ScreenLayout.LEFT - 2 * ScreenLayout.PADDING,
                                   ScreenLayout.ICON),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
        target.text(texts.get("log.gain", getGain(progress.level()), getGain(progress.endurance())),
                    new ScreenArea(GAIN_LEFT,
                                   NAME_TOP,
                                   ScreenLayout.RIGHT - ScreenLayout.PADDING - GAIN_LEFT,
                                   ScreenLayout.ICON),
                    TextAlign.RIGHT,
                    ScreenLayout.INK);
        LogCell.compose(target,
                        CELLS_TOP,
                        List.of(createCell(LogColumn.TIME, LogRecord.LONGEST_SESSION),
                                createCell(LogColumn.WAVES, LogRecord.MOST_WAVES),
                                createCell(LogColumn.MANOEUVRES.getIcon(),
                                           "manoeuvres",
                                           Integer.toString(waves.manoeuvres())),
                                createCell(LogColumn.LARGEST, LogRecord.LARGEST_WAVE),
                                createCell(LogColumn.LONGEST, LogRecord.LONGEST_RIDE),
                                createCell(LogColumn.LASTING, LogRecord.LONGEST_TIME),
                                createCell("dive", "passes", Integer.toString(count.passes())),
                                createCell("bail", "tumbles", Integer.toString(count.tumbles())),
                                createCell(ENDURANCE, ENDURANCE, texts.percent(count.energy()))));
        composeLine(target);
    }

    /**
     * Compose the line: a manoeuvre the character can try from now on, or the records, or else the conditions.
     * 
     * @param target What is shown.
     */
    private void composeLine(ScreenCanvas target)
    {
        final List<Manoeuvre> opened = progress.getOpened();
        if (!opened.isEmpty())
        {
            PreparationScreen.composeLine(target,
                                          LINE_TOP,
                                          LogColumn.MANOEUVRES.getIcon(),
                                          texts.get("log.opened",
                                                    texts.get("manoeuvre", opened.get(opened.size() - 1))));
        }
        else if (broken.isEmpty())
        {
            PreparationScreen.composeLine(target,
                                          LINE_TOP,
                                          "slot-" + ScreenTexts.id(entry.slot()),
                                          names.getConditions(entry.conditions()));
        }
        else
        {
            PreparationScreen.composeLine(target, LINE_TOP, "record", getRecordsText());
        }
    }

    /**
     * Get the text of what a skill gained, small for a single session.
     * 
     * @param gain The gain, from 0 to 1.
     * @return The text, in percent.
     */
    private String getGain(double gain)
    {
        return texts.unit("percent", gain * PERCENT, 1);
    }

    /**
     * Get the text of the records.
     * 
     * @return Their number, and the days in a row, which no cell shows, if they are one.
     */
    private String getRecordsText()
    {
        final String text = texts.plural("log.new-records", broken.size());
        return broken.contains(LogRecord.DAYS_IN_A_ROW) ? text + " " + texts.plural("log.days", days) : text;
    }

    /**
     * Create the cell of a number that can be a record.
     * 
     * @param column The column of the log it is in.
     * @param kind The record.
     * @return The cell, marked if the session set the record.
     */
    private LogCell createCell(LogColumn column, LogRecord kind)
    {
        return new LogCell(column.getIcon(),
                           names.getName(kind),
                           names.getValue(column, entry.count().seconds(), entry.count().waves()),
                           broken.contains(kind));
    }

    /**
     * Create the cell of another number.
     * 
     * @param icon The name of the icon.
     * @param id The end of the key of its name.
     * @param value The value.
     * @return The cell.
     */
    private LogCell createCell(String icon, String id, String value)
    {
        return new LogCell(icon, names.getName(id), value, false);
    }
}
