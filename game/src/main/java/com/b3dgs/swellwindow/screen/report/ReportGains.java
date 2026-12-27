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

import java.util.List;

import com.b3dgs.lionengine.Values;
import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.swellwindow.career.CareerProgress;
import com.b3dgs.swellwindow.career.CareerReport;
import com.b3dgs.swellwindow.ride.Manoeuvre;
import com.b3dgs.swellwindow.screen.log.LogColumn;
import com.b3dgs.swellwindow.screen.skill.SkillGrid;
import com.b3dgs.swellwindow.screen.skill.SkillTexts;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;

/**
 * What a session taught: the score of the experience and the technical level, then each skill that rose, with its
 * points and its gauge that fill, and the manoeuvre opened. When nothing is kept of the session, a line says why.
 */
final class ReportGains
{
    /** Height of the band of the score. */
    private static final int BAND_HEIGHT = 46;
    /** Space under the band. */
    private static final int SPACE = 8;
    /** Skills in a row. */
    private static final int COLUMNS = 3;
    /** Space between two skills of a row. */
    private static final int GAP = 12;
    /** Width of a skill. */
    private static final int WIDTH = (ScreenLayout.WIDTH - (COLUMNS - 1) * GAP) / COLUMNS;
    /** Height of a skill. */
    private static final int HEIGHT = 40;
    /** Space from a row of skills to the next. */
    private static final int PITCH = 42;
    /** Width of the points of a skill. */
    private static final int POINTS_WIDTH = 5 * ScreenLayout.SCALE * ScreenLayout.FONT_WIDTH;
    /** Height of the gauge of a skill. */
    private static final int GAUGE_HEIGHT = 8;
    /** Width of half of the band. */
    private static final int HALF = (ScreenLayout.WIDTH - GAP) / 2;
    /** Width of the gauge of the technical level. */
    private static final int LEVEL_GAUGE = 150;
    /** Height of the gauge of the technical level. */
    private static final int LEVEL_HEIGHT = 16;
    /** Width of the value of the technical level. */
    private static final int LEVEL_WIDTH = 112;
    /** Width of the score. */
    private static final int SCORE_WIDTH = 200;
    /** Scale of the score. */
    private static final int SCORE_SCALE = 3;
    /** Least width of what a gauge gained, for it to be seen. */
    private static final int GAINED = 4;
    /** Height of a line. */
    private static final int LINE_HEIGHT = 42;
    /** Top of the texts of a skill. */
    private static final int SKILL_TOP = 3;
    /** Space under the gauge of a skill. */
    private static final int SKILL_BOTTOM = 5;
    /** Sign before what is gained. */
    private static final String MORE = "+";
    /** Color of what a gauge gained. */
    private static final int NEW = 0xFFF0943F;

    /** The texts. */
    private final ScreenTexts texts;
    /** The texts of the skills. */
    private final SkillTexts names;
    /** The session. */
    private final CareerReport report;
    /** What it gave. */
    private final List<ReportGain> gains;

    /**
     * Create the gains.
     * 
     * @param texts The texts.
     * @param report The session.
     */
    ReportGains(ScreenTexts texts, CareerReport report)
    {
        super();
        this.texts = texts;
        this.report = report;
        names = new SkillTexts(texts);
        gains = ReportGain.of(report);
    }

    /**
     * Get the number of skills told.
     * 
     * @return The number.
     */
    int getCount()
    {
        return gains.size();
    }

    /**
     * Get the score at a time: the sum of the points shown.
     * 
     * @param time The time.
     * @return The points.
     */
    int getScore(ReportTime time)
    {
        int score = 0;
        for (int rank = 0; rank < gains.size(); rank++)
        {
            score += gains.get(rank).getPoints(getPart(rank, time));
        }
        return score;
    }

    /**
     * Get how far a skill is.
     * 
     * @param rank The rank of the skill.
     * @param time The time.
     * @return The part, from 0 to 1.
     */
    private static double getPart(int rank, ReportTime time)
    {
        return time.getPart(ReportTime.getGainStart(rank), ReportTuning.GAIN_SECONDS);
    }

    /**
     * Get the height of all that is shown.
     * 
     * @return The height, in pixels.
     */
    int getHeight()
    {
        final int rows = (gains.size() + COLUMNS - 1) / COLUMNS;
        final int opened = report.getOpened().isEmpty() ? 0 : LINE_HEIGHT;
        return report.progress() == null ? LINE_HEIGHT : BAND_HEIGHT + SPACE + rows * PITCH + opened;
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
        if (time.isPast(ReportTuning.FACT_START))
        {
            if (report.progress() == null)
            {
                composeLine(target,
                            top,
                            report.quick() ? "sky" : "calendar",
                            texts.get(report.quick() ? "sum-up.quick" : "pause.short"));
            }
            else
            {
                composeLevel(target, top, time);
                composeScore(target, top, time);
                composeSkills(target, top + BAND_HEIGHT + SPACE, time);
            }
        }
    }

    /**
     * Compose a line of text on a dark band.
     * 
     * @param target What is shown.
     * @param top The top.
     * @param icon The name of its icon.
     * @param text The text.
     */
    private static void composeLine(ScreenCanvas target, int top, String icon, String text)
    {
        final int length = text.length() * ScreenLayout.SCALE * ScreenLayout.FONT_WIDTH;
        final int left = ScreenLayout.LEFT + (ScreenLayout.WIDTH - length - ScreenLayout.ICON - ScreenLayout.GAP) / 2;
        final int start = left + ScreenLayout.ICON + ScreenLayout.GAP;
        target.frame(ScreenFrame.TITLE,
                     new ScreenArea(ScreenLayout.LEFT, top, ScreenLayout.WIDTH, ScreenLayout.TITLE_HEIGHT));
        target.icon(icon, left, top + (ScreenLayout.TITLE_HEIGHT - ScreenLayout.ICON) / 2);
        target.text(text,
                    new ScreenArea(start, top, ScreenLayout.RIGHT - start, ScreenLayout.TITLE_HEIGHT),
                    TextAlign.LEFT,
                    SumUp.GOLD);
    }

    /**
     * Compose the technical level, that rises with the skills.
     * 
     * @param target What is shown.
     * @param top The top.
     * @param time The time.
     */
    private void composeLevel(ScreenCanvas target, int top, ReportTime time)
    {
        final CareerProgress progress = report.progress();
        final double from = progress.before().getLevel();
        final double seconds = getCount() * ReportTuning.GAIN_PITCH + ReportTuning.GAIN_SECONDS;
        final double value = Values.lerp(from,
                                         progress.after().getLevel(),
                                         time.getPart(ReportTuning.GAIN_START, seconds));
        final int left = ScreenLayout.LEFT + ScreenLayout.PADDING;
        final int text = left + ScreenLayout.ICON + ScreenLayout.GAP;
        final int right = ScreenLayout.LEFT + HALF - ScreenLayout.PADDING;
        final int gauge = right - LEVEL_WIDTH - ScreenLayout.GAP - LEVEL_GAUGE;
        target.frame(ScreenFrame.INSET, new ScreenArea(ScreenLayout.LEFT, top, HALF, BAND_HEIGHT));
        target.icon("level", left, top + (BAND_HEIGHT - ScreenLayout.ICON) / 2);
        target.text(names.getLevelName(),
                    new ScreenArea(text, top, gauge - text, BAND_HEIGHT),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
        composeGauge(target,
                     new ScreenArea(gauge, top + (BAND_HEIGHT - LEVEL_HEIGHT) / 2, LEVEL_GAUGE, LEVEL_HEIGHT),
                     from,
                     value);
        target.text(names.getPercent(value),
                    new ScreenArea(right - LEVEL_WIDTH, top, LEVEL_WIDTH, BAND_HEIGHT),
                    TextAlign.RIGHT,
                    ScreenLayout.INK);
    }

    /**
     * Compose the score.
     * 
     * @param target What is shown.
     * @param top The top.
     * @param time The time.
     */
    private void composeScore(ScreenCanvas target, int top, ReportTime time)
    {
        final int left = ScreenLayout.LEFT + HALF + GAP;
        final int right = ScreenLayout.RIGHT - ScreenLayout.PADDING;
        target.frame(ScreenFrame.TITLE, new ScreenArea(left, top, HALF, BAND_HEIGHT));
        target.text(texts.get("sum-up.experience"),
                    new ScreenArea(left + ScreenLayout.PADDING,
                                   top,
                                   right - SCORE_WIDTH - left - ScreenLayout.PADDING,
                                   BAND_HEIGHT),
                    TextAlign.LEFT,
                    ScreenLayout.LIGHT);
        target.text(MORE + getScore(time),
                    new ScreenArea(right - SCORE_WIDTH, top, SCORE_WIDTH, BAND_HEIGHT),
                    TextAlign.RIGHT,
                    SumUp.GOLD,
                    SCORE_SCALE);
    }

    /**
     * Compose the skills that rose, one after the other, then the manoeuvre opened.
     * 
     * @param target What is shown.
     * @param top The top of the first row.
     * @param time The time.
     */
    private void composeSkills(ScreenCanvas target, int top, ReportTime time)
    {
        for (int rank = 0; rank < gains.size(); rank++)
        {
            if (time.isPast(ReportTime.getGainStart(rank)))
            {
                composeSkill(target,
                             new ScreenArea(ScreenLayout.LEFT + rank % COLUMNS * (WIDTH + GAP),
                                            top + rank / COLUMNS * PITCH,
                                            WIDTH,
                                            HEIGHT),
                             gains.get(rank),
                             getPart(rank, time));
            }
        }
        final List<Manoeuvre> opened = report.getOpened();
        if (!opened.isEmpty() && time.isReady())
        {
            composeLine(target,
                        top + (gains.size() + COLUMNS - 1) / COLUMNS * PITCH,
                        LogColumn.MANOEUVRES.getIcon(),
                        texts.get("log.opened", texts.get("manoeuvre", opened.get(opened.size() - 1))));
        }
    }

    /**
     * Compose a skill: its name, its points and its gauge.
     * 
     * @param target What is shown.
     * @param area Its place.
     * @param gain What it gained.
     * @param part How far it is, from 0 to 1.
     */
    private void composeSkill(ScreenCanvas target, ScreenArea area, ReportGain gain, double part)
    {
        final int left = area.x() + ScreenLayout.PADDING;
        final int text = left + ScreenLayout.ICON + ScreenLayout.GAP;
        final int right = area.x() + area.width() - ScreenLayout.PADDING;
        target.frame(ScreenFrame.INSET, area);
        target.picture(SkillGrid.getSheet(gain.skill()),
                       SkillGrid.getIcon(gain.skill()),
                       left,
                       area.y() + (HEIGHT - ScreenLayout.ICON) / 2,
                       1.0);
        target.text(names.getName(gain.skill()),
                    new ScreenArea(text, area.y() + SKILL_TOP, right - POINTS_WIDTH - text, ScreenLayout.LINE),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
        target.text(MORE + gain.getPoints(part),
                    new ScreenArea(right - POINTS_WIDTH, area.y() + SKILL_TOP, POINTS_WIDTH, ScreenLayout.LINE),
                    TextAlign.RIGHT,
                    ScreenLayout.INK);
        composeGauge(target,
                     new ScreenArea(text, area.y() + HEIGHT - GAUGE_HEIGHT - SKILL_BOTTOM, right - text, GAUGE_HEIGHT),
                     gain.from(),
                     Values.lerp(gain.from(), gain.to(), part));
    }

    /**
     * Compose a gauge, what it gained in another color.
     * 
     * @param target What is shown.
     * @param area Its place.
     * @param from The value before the session, from 0 to 1.
     * @param value The value shown, from 0 to 1.
     */
    private static void composeGauge(ScreenCanvas target, ScreenArea area, double from, double value)
    {
        final ScreenArea inside = area.inset(ScreenLayout.SCALE);
        target.gauge(area, value);
        if (value > from)
        {
            final int end = (int) Math.round(inside.width() * value);
            final int wide = (int) Math.round(inside.width() * (value - from));
            final int gained = Math.min(end, wide < GAINED ? GAINED : wide);
            target.fill(new ScreenArea(inside.x() + end - gained, inside.y(), gained, inside.height()), NEW);
        }
    }
}
