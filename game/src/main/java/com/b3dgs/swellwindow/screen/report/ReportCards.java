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
package com.b3dgs.swellwindow.screen.report;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.swellwindow.career.CareerReport;
import com.b3dgs.swellwindow.log.LogRecord;
import com.b3dgs.swellwindow.log.LogWaves;
import com.b3dgs.swellwindow.others.Manners;
import com.b3dgs.swellwindow.ride.Manoeuvre;
import com.b3dgs.swellwindow.screen.log.LogCell;
import com.b3dgs.swellwindow.screen.log.LogColumn;
import com.b3dgs.swellwindow.screen.log.LogTexts;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenSheet;

/**
 * What was done in a session: the waves, the longest ride and the manoeuvres in large numbers that count up, then the
 * other numbers, and the manoeuvres by kind.
 */
final class ReportCards
{
    /** Height of a card. */
    static final int HEIGHT = 136;
    /** Space between two cards. */
    private static final int SPACE = 12;
    /** Number of cards. */
    static final int COUNT = 3;
    /** Width of a card. */
    private static final int WIDTH = (ScreenLayout.WIDTH - (COUNT - 1) * SPACE) / COUNT;
    /** Scale of the icons. */
    private static final int ICON_SCALE = 2;
    /** Side of an icon. */
    private static final int ICON = ICON_SCALE * ScreenLayout.ICON;
    /** Left of the texts in a card. */
    private static final int TEXT_LEFT = 2 * ScreenLayout.PADDING + ICON;
    /** Top of the number in a card. */
    private static final int NUMBER_TOP = 24;
    /** Height of the number, for its largest scale. */
    private static final int NUMBER_HEIGHT = 72;
    /** Scale of the number. */
    private static final int NUMBER_SCALE = 5;
    /** Top of the name in a card. */
    private static final int NAME_TOP = NUMBER_TOP + NUMBER_HEIGHT + 4;
    /** Width of the mark of a record. */
    private static final int BEST_WIDTH = 180;
    /** Height of the mark of a record. */
    private static final int BEST_HEIGHT = 34;
    /** How far over its card the mark of a record goes. */
    private static final int BEST_OVER = 12;
    /** Height of the row of the manoeuvres. */
    private static final int MOVE_HEIGHT = 36;
    /** Width of a manoeuvre. */
    private static final int MOVE_WIDTH = ScreenLayout.WIDTH / Manoeuvre.values().length;
    /** What there is nothing of. */
    private static final String NOTHING = "-";

    /** The texts. */
    private final ScreenTexts texts;
    /** The texts of the log. */
    private final LogTexts names;
    /** The session. */
    private final CareerReport report;

    /**
     * Create the cards.
     * 
     * @param texts The texts.
     * @param report The session.
     */
    ReportCards(ScreenTexts texts, CareerReport report)
    {
        super();
        this.texts = texts;
        this.report = report;
        names = new LogTexts(texts);
    }

    /**
     * Get the height of all that is shown.
     * 
     * @return The height, in pixels.
     */
    int getHeight()
    {
        final int others = report.manners().isAny() ? LogCell.PITCH : 0;
        return HEIGHT + SPACE + LogCell.PITCH + others + (report.moves().isEmpty() ? 0 : MOVE_HEIGHT);
    }

    /**
     * Compose what is there at a time.
     * 
     * @param target What is shown.
     * @param top The top.
     * @param time The time.
     */
    void compose(ScreenCanvas target, int top, ReportTime time)
    {
        final LogWaves waves = report.count().waves();
        composeCard(target, top, time, 0, LogColumn.WAVES, LogRecord.MOST_WAVES);
        composeCard(target, top, time, 1, LogColumn.LASTING, LogRecord.LONGEST_TIME);
        composeCard(target, top, time, 2, LogColumn.MANOEUVRES, null);
        if (time.isPast(ReportTuning.FACT_START))
        {
            final int under = top + HEIGHT + SPACE;
            LogCell.compose(target,
                            under,
                            List.of(createCell(LogColumn.TIME, LogRecord.LONGEST_SESSION, waves),
                                    createCell(LogColumn.LARGEST, LogRecord.LARGEST_WAVE, waves),
                                    new LogCell("bail",
                                                names.getName("tumbles"),
                                                Integer.toString(report.count().tumbles()),
                                                false)));
            composeMoves(target, under + LogCell.PITCH, time);
            composeOthers(target, top + getHeight() - LogCell.PITCH);
        }
    }

    /**
     * Compose how the player got on with the other surfers, if anything happened between them.
     * 
     * @param target What is shown.
     * @param top The top of the row.
     */
    private void composeOthers(ScreenCanvas target, int top)
    {
        final Manners manners = report.manners();
        if (manners.isAny())
        {
            LogCell.compose(target,
                            top,
                            List.of(createCell("arrow-north", "given", manners.given()),
                                    createCell("warning", "robbed", manners.robbed()),
                                    createCell("waves", "suffered", manners.suffered())));
        }
    }

    /**
     * Create the cell of a count between the player and the other surfers.
     * 
     * @param icon The name of its icon.
     * @param name The name of what is counted.
     * @param value The count.
     * @return The cell.
     */
    private LogCell createCell(String icon, String name, int value)
    {
        return new LogCell(icon, texts.get("sum-up." + name), Integer.toString(value), false);
    }

    /**
     * Create the cell of a number.
     * 
     * @param column The column of the log it is in.
     * @param kind The record it can be.
     * @param waves The waves.
     * @return The cell.
     */
    private LogCell createCell(LogColumn column, LogRecord kind, LogWaves waves)
    {
        return new LogCell(column.getIcon(),
                           names.getName(kind),
                           names.getValue(column, report.count().seconds(), waves),
                           report.records().contains(kind));
    }

    /**
     * Compose a card, that rises to its place while its number counts up.
     * 
     * @param target What is shown.
     * @param top The top of the cards.
     * @param time The time.
     * @param rank The rank of the card.
     * @param column What it tells.
     * @param kind The record it can be, <code>null</code> for none.
     */
    private void composeCard(ScreenCanvas target,
                             int top,
                             ReportTime time,
                             int rank,
                             LogColumn column,
                             LogRecord kind)
    {
        final double start = ReportTime.getCardStart(rank);
        if (time.isPast(start))
        {
            final double risen = time.getPart(start, ReportTuning.RISE_SECONDS);
            final double end = start + ReportTuning.CARD_SECONDS;
            final boolean best = kind != null && report.records().contains(kind) && time.isPast(end);
            final ScreenArea area = new ScreenArea(ScreenLayout.LEFT + rank * (WIDTH + SPACE),
                                                   top + (int) Math.round(ReportTuning.RISE * (1.0 - risen)),
                                                   WIDTH,
                                                   HEIGHT);
            final int width = WIDTH - TEXT_LEFT - ScreenLayout.PADDING;
            final boolean larger = time.isPast(end) && !time.isPast(end + ReportTuning.POP_SECONDS);
            target.frame(best ? ScreenFrame.SELECTED : ScreenFrame.INSET, area);
            target.picture(ScreenSheet.ICONS,
                           column.getIcon(),
                           area.x() + ScreenLayout.PADDING,
                           area.y() + (HEIGHT - ICON) / 2,
                           1.0,
                           ICON_SCALE);
            target.text(getNumber(column, time.getPart(start, ReportTuning.CARD_SECONDS)),
                        new ScreenArea(area.x() + TEXT_LEFT, area.y() + NUMBER_TOP, width, NUMBER_HEIGHT),
                        TextAlign.LEFT,
                        ScreenLayout.INK,
                        larger ? NUMBER_SCALE + 1 : NUMBER_SCALE);
            target.text(getName(column),
                        new ScreenArea(area.x() + TEXT_LEFT, area.y() + NAME_TOP, width, ScreenLayout.LINE),
                        TextAlign.LEFT,
                        ScreenLayout.INK);
            if (best)
            {
                composeBest(target, area);
            }
        }
    }

    /**
     * Compose the mark of a record, over the upper right corner of its card.
     * 
     * @param target What is shown.
     * @param card The place of the card.
     */
    private void composeBest(ScreenCanvas target, ScreenArea card)
    {
        final ScreenArea area = new ScreenArea(card.x() + card.width() - BEST_WIDTH - ScreenLayout.PADDING / 2,
                                               card.y() - BEST_OVER,
                                               BEST_WIDTH,
                                               BEST_HEIGHT);
        target.frame(ScreenFrame.TITLE, area);
        target.text(texts.get("sum-up.best"), area, TextAlign.CENTER, SumUp.GOLD);
    }

    /**
     * Get the name of a large number.
     * 
     * @param column What it tells.
     * @return The name.
     */
    private String getName(LogColumn column)
    {
        return switch (column)
        {
            case WAVES -> names.getName(LogRecord.MOST_WAVES);
            case LASTING -> texts.get("sum-up.ride");
            default -> names.getName("manoeuvres");
        };
    }

    /**
     * Get a large number while it counts up.
     * 
     * @param column What it tells.
     * @param part The part of the way, from 0 to 1.
     * @return The text.
     */
    private String getNumber(LogColumn column, double part)
    {
        final LogWaves waves = report.count().waves();
        return switch (column)
        {
            case WAVES -> Long.toString(Math.round(waves.count() * part));
            case LASTING -> waves.count() == 0 ? NOTHING : texts.unit("seconds", waves.lasting() * part, 1);
            default -> Long.toString(Math.round(waves.manoeuvres() * part));
        };
    }

    /**
     * Compose the manoeuvres by kind, one after the other.
     * 
     * @param target What is shown.
     * @param top The top of their row.
     * @param time The time.
     */
    private void composeMoves(ScreenCanvas target, int top, ReportTime time)
    {
        final List<Map.Entry<Manoeuvre, Integer>> done = new ArrayList<>(report.moves().entrySet());
        final int left = ScreenLayout.LEFT + (ScreenLayout.WIDTH - done.size() * MOVE_WIDTH) / 2;
        for (int rank = 0; rank < done.size(); rank++)
        {
            if (time.isPast(ReportTuning.FACT_START + rank * ReportTuning.MOVE_PITCH))
            {
                final int icon = left + rank * MOVE_WIDTH + ScreenLayout.PADDING;
                final int text = icon + ScreenLayout.ICON + ScreenLayout.GAP;
                target.picture(ScreenSheet.RIDE, ScreenTexts.id(done.get(rank).getKey()), icon, top, 1.0);
                target.text(texts.get("gear.count", done.get(rank).getValue().toString()),
                            new ScreenArea(text, top, MOVE_WIDTH + left + rank * MOVE_WIDTH - text, ScreenLayout.ICON),
                            TextAlign.LEFT,
                            ScreenLayout.INK);
            }
        }
    }
}
