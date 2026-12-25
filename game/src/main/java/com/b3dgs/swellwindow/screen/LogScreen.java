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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.lionengine.ui.ListBox;
import com.b3dgs.lionengine.ui.ListRows;
import com.b3dgs.lionengine.ui.UiInput;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.log.LogBook;
import com.b3dgs.swellwindow.log.LogConditions;
import com.b3dgs.swellwindow.log.LogEntry;
import com.b3dgs.swellwindow.log.LogRecord;
import com.b3dgs.swellwindow.log.LogRecords;
import com.b3dgs.swellwindow.log.LogSeason;
import com.b3dgs.swellwindow.log.LogTotal;
import com.b3dgs.swellwindow.log.LogWaves;
import com.b3dgs.swellwindow.screen.log.LogCell;
import com.b3dgs.swellwindow.screen.log.LogColumn;
import com.b3dgs.swellwindow.screen.log.LogTexts;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenSheet;

/**
 * The log of the sessions (REQ-18), the goal of the game: the personal records, the totals of a season and of all, then
 * a row for each session, the last one first. The row selected gives the season of the totals, marks the records it
 * holds, and its details under the table. The rows scroll with the selection, or dragged with the pointer.
 */
final class LogScreen extends PreparationScreen
{
    /** Identifier of the rows. */
    static final String ROWS = "rows";
    /** Rows shown at once. */
    static final int VISIBLE = 5;

    /** Start of the names of the icons of the slots. */
    private static final String SLOT = "slot-";
    /** Start of the names of the icons of the wind. */
    private static final String WIND = "wind-";
    /** Top of the records. */
    private static final int RECORDS_TOP = 124;
    /** Top of the title of the table. */
    private static final int TABLE_TOP = 214;
    /** Top of the totals. */
    private static final int TOTALS_TOP = 254;
    /** Space from a total to the next. */
    private static final int TOTAL_PITCH = 36;
    /** Top of the first row. */
    private static final int ROWS_TOP = 330;
    /** Height of a row, or of a total. */
    private static final int ROW_HEIGHT = 36;
    /** The place of the details of the row selected. */
    private static final ScreenArea DETAIL = new ScreenArea(ScreenLayout.LEFT, 514, ScreenLayout.WIDTH, 64);
    /** Height of a line of the details. */
    private static final int DETAIL_LINE = 28;
    /** Left of the first text or icon of a row. */
    private static final int LEFT = ScreenLayout.LEFT + ScreenLayout.PADDING;
    /** Left of the date of a row. */
    private static final int DATE_LEFT = LEFT + ScreenLayout.ICON + ScreenLayout.GAP - 2;
    /** Space from the strength of the wind to its side. */
    private static final int SIDE_SHIFT = ScreenLayout.ICON + 4;
    /** Width of the number of sessions of a total. */
    private static final int SESSIONS_WIDTH = 208;
    /** Left of the mark of a session that set a record. */
    private static final int MARK_LEFT = 1214;
    /** Left of the bar that shows which rows are visible. */
    private static final int BAR_LEFT = 1231;
    /** Width of that bar. */
    private static final int BAR_WIDTH = 5;

    /** The log. */
    private final LogBook book;
    /** Its records. */
    private final LogRecords records;
    /** The texts of the log. */
    private final LogTexts names;
    /** The rows, <code>null</code> without any. */
    private final ListBox list;
    /** The first row visible in what is shown. */
    private int first;
    /** The column under the pointer. */
    private Optional<LogColumn> column = Optional.empty();

    /**
     * Create the screen.
     * 
     * @param art What to draw with.
     * @param flow The flow, with a game in progress.
     */
    LogScreen(ScreenArt art, Flow flow)
    {
        super(art, flow, FlowScreen.LOG);
        book = career.getLog();
        records = book.getRecords();
        names = new LogTexts(texts);
        final int count = book.entries().size();
        if (count == 0)
        {
            list = null;
        }
        else
        {
            tellNames(LogColumn.values().length);
            list = new ListBox(ROWS, new Rows(count), ROW_HEIGHT);
            page.addList(ROW_CONTENT,
                         list,
                         new ScreenArea(ScreenLayout.LEFT,
                                        ROWS_TOP,
                                        ScreenLayout.WIDTH,
                                        Math.min(count, VISIBLE) * ROW_HEIGHT));
        }
    }

    @Override
    String getFirstFocus()
    {
        return ROWS;
    }

    @Override
    boolean point(UiInput input)
    {
        final Optional<LogColumn> last = column;
        final boolean over = list != null
                             && input.isPointerInside()
                             && input.getPointerY() >= TABLE_TOP
                             && input.getPointerY() < TABLE_TOP + ScreenLayout.TITLE_HEIGHT;
        column = over ? LogColumn.at(input.getPointerX()) : Optional.empty();
        // dragged rows move without any word of the engine
        return !column.equals(last) || list != null && list.getFirstVisible() != first;
    }

    @Override
    void composeContent(ScreenCanvas target)
    {
        composeTitle(target, ScreenLayout.TITLE_TOP, texts.get("log.records"));
        composeRecords(target);
        composeTitle(target, TABLE_TOP, texts.get("log.sessions-title"));
        if (list == null)
        {
            composeLine(target, TOTALS_TOP + 2, "log", texts.get("log.none"));
        }
        else
        {
            composeTable(target);
        }
    }

    /**
     * Get the rank of a session in the log from its rank in the table.
     * 
     * @param row The rank in the table, from the last session.
     * @return The rank from the first session, and the other way round.
     */
    private int toRank(int row)
    {
        return book.entries().size() - 1 - row;
    }

    /**
     * Compose the records, those the session selected holds in another color.
     * 
     * @param target What is shown.
     */
    private void composeRecords(ScreenCanvas target)
    {
        final Optional<Integer> selected = Optional.ofNullable(list).map(rows -> toRank(rows.getSelected()));
        final List<LogCell> cells = new ArrayList<>();
        for (final LogRecord kind : LogRecord.values())
        {
            final Optional<Integer> holder = records.getHolder(kind);
            cells.add(new LogCell(getIcon(kind),
                                  names.getName(kind),
                                  names.getValue(kind, records.getBest(kind)),
                                  holder.isPresent() && holder.equals(selected)));
        }
        LogCell.compose(target, RECORDS_TOP, cells);
    }

    /**
     * Get the icon of a record.
     * 
     * @param kind The record.
     * @return Its name.
     */
    private static String getIcon(LogRecord kind)
    {
        return switch (kind)
        {
            case LARGEST_WAVE -> LogColumn.LARGEST.getIcon();
            case LONGEST_RIDE -> LogColumn.LONGEST.getIcon();
            case LONGEST_TIME -> LogColumn.LASTING.getIcon();
            case MOST_WAVES -> LogColumn.WAVES.getIcon();
            case LONGEST_SESSION -> LogColumn.TIME.getIcon();
            case DAYS_IN_A_ROW -> "calendar";
        };
    }

    /**
     * Compose the icons of the columns, the totals, the rows and the details.
     * 
     * @param target What is shown.
     */
    private void composeTable(ScreenCanvas target)
    {
        for (final LogColumn header : LogColumn.values())
        {
            target.icon(header.getIcon(),
                        header.getLeft() + (header.getWidth() - ScreenLayout.ICON) / 2,
                        TABLE_TOP + (ScreenLayout.TITLE_HEIGHT - ScreenLayout.ICON) / 2);
        }
        first = list.getFirstVisible();
        final LogEntry selected = book.entries().get(toRank(list.getSelected()));
        final LogSeason season = LogSeason.of(selected.day());
        composeTotal(target,
                     TOTALS_TOP,
                     texts.get("log.season", texts.get("season", season.season()), Integer.toString(season.year())),
                     book.getTotal(season));
        composeTotal(target, TOTALS_TOP + TOTAL_PITCH, texts.get("log.all"), book.getTotal());
        final int visible = Math.min(VISIBLE, book.entries().size());
        for (int row = 0; row < visible; row++)
        {
            composeRow(target, first + row, ROWS_TOP + row * ROW_HEIGHT);
        }
        if (visible < book.entries().size())
        {
            composeBar(target);
        }
        composeDetail(target, selected);
    }

    /**
     * Compose totals.
     * 
     * @param target What is shown.
     * @param top The top.
     * @param name What they are the totals of.
     * @param total The totals.
     */
    private void composeTotal(ScreenCanvas target, int top, String name, LogTotal total)
    {
        final int right = LogColumn.TIME.getLeft();
        target.text(name,
                    new ScreenArea(LEFT, top, right - SESSIONS_WIDTH - LEFT, ROW_HEIGHT),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
        target.text(texts.plural("log.sessions", total.sessions()),
                    new ScreenArea(right - SESSIONS_WIDTH, top, SESSIONS_WIDTH, ROW_HEIGHT),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
        composeWaves(target, top, total.seconds(), total.waves());
    }

    /**
     * Compose the columns that the totals and the rows share.
     * 
     * @param target What is shown.
     * @param top The top.
     * @param seconds The time in the water, in seconds.
     * @param waves The waves.
     */
    private void composeWaves(ScreenCanvas target, int top, double seconds, LogWaves waves)
    {
        for (int rank = LogColumn.TIME.ordinal(); rank < LogColumn.values().length; rank++)
        {
            final LogColumn shared = LogColumn.values()[rank];
            composeValue(target, shared, top, names.getValue(shared, seconds, waves));
        }
    }

    /**
     * Compose a value, on the right of its column.
     * 
     * @param target What is shown.
     * @param place The column.
     * @param top The top.
     * @param value The value.
     */
    private static void composeValue(ScreenCanvas target, LogColumn place, int top, String value)
    {
        target.text(value,
                    new ScreenArea(place.getLeft(), top, place.getWidth(), ROW_HEIGHT),
                    TextAlign.RIGHT,
                    ScreenLayout.INK);
    }

    /**
     * Compose a row.
     * 
     * @param target What is shown.
     * @param row The rank of the row in the table.
     * @param top The top.
     */
    private void composeRow(ScreenCanvas target, int row, int top)
    {
        final LogEntry entry = book.entries().get(toRank(row));
        final LogConditions conditions = entry.conditions();
        final int iconTop = top + (ROW_HEIGHT - ScreenLayout.ICON) / 2;
        final int windLeft = LogColumn.WIND.getLeft();
        target.frame(row == list.getSelected() ? ScreenFrame.SELECTED : ScreenFrame.INSET,
                     new ScreenArea(ScreenLayout.LEFT, top, ScreenLayout.WIDTH, ROW_HEIGHT));
        target.icon(SLOT + ScreenTexts.id(entry.slot()), LEFT, iconTop);
        target.text(texts.day(entry.day()),
                    new ScreenArea(DATE_LEFT, top, LogColumn.SWELL_HEIGHT.getLeft() - DATE_LEFT, ROW_HEIGHT),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
        composeValue(target, LogColumn.SWELL_HEIGHT, top, texts.height(conditions.height()));
        composeValue(target, LogColumn.SWELL_PERIOD, top, texts.unit("seconds", conditions.period(), 0));
        target.icon(WIND + ScreenTexts.id(conditions.strength()), windLeft, iconTop);
        target.icon(WIND + ScreenTexts.id(conditions.side()), windLeft + SIDE_SHIFT, iconTop);
        composeWaves(target, top, entry.count().seconds(), entry.count().waves());
        if (!records.getBroken(toRank(row)).isEmpty())
        {
            target.picture(ScreenSheet.SMALL_ICONS,
                           "record",
                           MARK_LEFT,
                           top + (ROW_HEIGHT - ScreenLayout.ICON_SMALL) / 2,
                           1.0);
        }
    }

    /**
     * Compose the bar that shows which rows are visible.
     * 
     * @param target What is shown.
     */
    private void composeBar(ScreenCanvas target)
    {
        final int count = book.entries().size();
        final int height = VISIBLE * ROW_HEIGHT;
        final int size = Math.max(BAR_WIDTH, height * VISIBLE / count);
        final int top = ROWS_TOP + (height - size) * first / (count - VISIBLE);
        target.fill(new ScreenArea(BAR_LEFT, ROWS_TOP, BAR_WIDTH, height), ScreenLayout.GAUGE_EMPTY);
        target.fill(new ScreenArea(BAR_LEFT, top, BAR_WIDTH, size), ScreenLayout.GAUGE_EDGE);
    }

    /**
     * Compose the details of the row selected, or the name of the column under the pointer or told in turn.
     * 
     * @param target What is shown.
     * @param selected The session selected.
     */
    private void composeDetail(ScreenCanvas target, LogEntry selected)
    {
        final String icon;
        final List<String> lines;
        final LogColumn named = column.orElseGet(() -> getTold() < 0 ? null : LogColumn.values()[getTold()]);
        if (named != null)
        {
            icon = named.getIcon();
            lines = List.of(texts.get("log-column", named));
        }
        else
        {
            icon = SLOT + ScreenTexts.id(selected.slot());
            lines = List.of(names.getConditions(selected.conditions()), names.getDetail(selected));
        }
        final int start = LEFT + ScreenLayout.ICON + ScreenLayout.GAP;
        final int margin = (DETAIL.height() - lines.size() * DETAIL_LINE) / 2;
        target.frame(ScreenFrame.INSET, DETAIL);
        target.icon(icon, LEFT, DETAIL.y() + (DETAIL.height() - ScreenLayout.ICON) / 2);
        for (int line = 0; line < lines.size(); line++)
        {
            target.text(lines.get(line),
                        new ScreenArea(start,
                                       DETAIL.y() + margin + line * DETAIL_LINE,
                                       ScreenLayout.RIGHT - ScreenLayout.PADDING - start,
                                       DETAIL_LINE),
                        TextAlign.LEFT,
                        ScreenLayout.INK);
        }
    }

    /**
     * The rows as the engine needs them: their number. The screen draws them.
     * 
     * @param size The number of rows.
     */
    private record Rows(int size) implements ListRows
    {
        @Override
        public void get(int index, StringBuilder builder)
        {
            // drawn by the screen
        }
    }
}
