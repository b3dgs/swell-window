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
package com.b3dgs.swellwindow.screen.skill;

import java.util.List;

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.swellwindow.body.Skill;
import com.b3dgs.swellwindow.body.Skills;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenPage;
import com.b3dgs.swellwindow.ui.ScreenSheet;

/**
 * The skills of the surfer (REQ-04), a cell for each in two columns, after the one of the technical level: its value
 * with what the last session gave, its gauge, and what it gives now. Under them, what raises the one that has the focus
 * and what it is for. The preparation shows it, and the pause of a session.
 */
public final class SkillGrid
{
    /** Identifier of the first cell. */
    public static final String FIRST = "skill-0";
    /** Top of the first row. */
    public static final int TOP = 124;
    /** Rows of the grid. */
    public static final int ROWS = 7;

    /** Start of the identifiers of the cells. */
    private static final String CELL = "skill-";
    /** Space from a row to the next. */
    private static final int PITCH = 55;
    /** Height of a cell. */
    private static final int HEIGHT = 53;
    /** Space between the columns. */
    private static final int SPACE = 12;
    /** Width of a cell. */
    private static final int WIDTH = (ScreenLayout.WIDTH - SPACE) / 2;
    /** Width of the value. */
    private static final int VALUE_WIDTH = 15 * ScreenLayout.SCALE * ScreenLayout.FONT_WIDTH;
    /** Height of the gauge, on the right of what the skill gives. */
    private static final int GAUGE_HEIGHT = 14;
    /** Width of the gauge. */
    private static final int GAUGE_WIDTH = 100;
    /** Opacity of the icon of a manoeuvre not open yet. */
    private static final double CLOSED = 0.5;
    /** What is said of the cell that has the focus. */
    private static final ScreenArea DETAIL = new ScreenArea(ScreenLayout.LEFT,
                                                            TOP + ROWS * PITCH + 4,
                                                            ScreenLayout.WIDTH,
                                                            2 * ScreenLayout.LINE + 14);

    /** The texts. */
    private final SkillTexts texts;
    /** The skills shown. */
    private final Skills shown;
    /** The skills before what they gained. */
    private final Skills before;
    /** The skills that tell what each gives. */
    private final Skills used;

    /**
     * Create the grid.
     * 
     * @param texts The texts.
     * @param shown The skills to show.
     * @param before The same before what they gained, to tell it.
     * @param used The skills the surfer plays with, to tell what each gives.
     */
    public SkillGrid(ScreenTexts texts, Skills shown, Skills before, Skills used)
    {
        super();
        this.texts = new SkillTexts(texts);
        this.shown = shown;
        this.before = before;
        this.used = used;
    }

    /**
     * Get the place of a cell.
     * 
     * @param rank Its rank, down the first column then the second one.
     * @return The place.
     */
    private static ScreenArea area(int rank)
    {
        return new ScreenArea(ScreenLayout.LEFT + rank / ROWS * (WIDTH + SPACE),
                              TOP + rank % ROWS * PITCH,
                              WIDTH,
                              HEIGHT);
    }

    /**
     * Add the cells to a page. The focus is enough to know more of one.
     * 
     * @param page The page.
     * @param row The rank of its first row for them.
     */
    public static void addTo(ScreenPage page, int row)
    {
        for (int rank = 0; rank <= Skill.values().length; rank++)
        {
            page.addCell(row + rank % ROWS, CELL + rank, area(rank), true, () ->
            {
                // nothing to do but to look at it
            });
        }
    }

    /**
     * Compose the grid.
     * 
     * @param target What is shown.
     * @param focus The identifier of the widget that has the focus, empty for none.
     */
    public void compose(ScreenCanvas target, String focus)
    {
        final double level = shown.getLevel();
        composeCell(target,
                    area(0),
                    texts.getLevelName(),
                    texts.getValue(level, level - before.getLevel()),
                    texts.getNext(shown));
        target.icon("level", area(0).x() + ScreenLayout.PADDING, getIconTop(0));
        composeGauge(target, area(0), level);
        List<String> detail = texts.getLevelDetail();
        for (final Skill skill : Skill.values())
        {
            final int rank = skill.ordinal() + 1;
            final String id = CELL + rank;
            composeSkill(target, skill, area(rank));
            target.picture(getSheet(skill),
                           getIcon(skill),
                           area(rank).x() + ScreenLayout.PADDING,
                           getIconTop(rank),
                           SkillTexts.getClosed(skill, used).isPresent() ? CLOSED : 1.0);
            if (id.equals(focus))
            {
                detail = texts.getDetail(skill);
            }
        }
        target.frame(ScreenFrame.INSET, DETAIL);
        target.text(String.join("\n", detail), DETAIL.inset(ScreenLayout.GAP / 2), TextAlign.CENTER, ScreenLayout.INK);
    }

    /**
     * Compose the cell of a skill.
     * 
     * @param target What is shown.
     * @param skill The skill.
     * @param area Its place.
     */
    private void composeSkill(ScreenCanvas target, Skill skill, ScreenArea area)
    {
        final double value = shown.get(skill);
        composeCell(target,
                    area,
                    texts.getName(skill),
                    texts.getValue(value, value - before.get(skill)),
                    texts.getNow(skill, used));
        composeGauge(target, area, value);
    }

    /**
     * Get the top of the icon of a cell.
     * 
     * @param rank The rank of the cell.
     * @return The top.
     */
    private static int getIconTop(int rank)
    {
        return area(rank).y() + (HEIGHT - ScreenLayout.ICON) / 2;
    }

    /**
     * Compose the texts of a cell.
     * 
     * @param target What is shown.
     * @param area Its place.
     * @param name The name.
     * @param value The value.
     * @param now What it gives now.
     */
    private static void composeCell(ScreenCanvas target, ScreenArea area, String name, String value, String now)
    {
        final int left = area.x() + ScreenLayout.PADDING + ScreenLayout.ICON + ScreenLayout.GAP;
        final int right = area.x() + area.width() - ScreenLayout.PADDING;
        final int top = area.y() + (HEIGHT - 2 * ScreenLayout.LINE) / 2;
        target.frame(ScreenFrame.INSET, area);
        target.text(name,
                    new ScreenArea(left, top, right - VALUE_WIDTH - left, ScreenLayout.LINE),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
        target.text(value,
                    new ScreenArea(right - VALUE_WIDTH, top, VALUE_WIDTH, ScreenLayout.LINE),
                    TextAlign.RIGHT,
                    ScreenLayout.INK);
        target.text(now,
                    new ScreenArea(left,
                                   top + ScreenLayout.LINE,
                                   right - GAUGE_WIDTH - ScreenLayout.GAP - left,
                                   ScreenLayout.LINE),
                    TextAlign.LEFT,
                    ScreenLayout.FAINT);
    }

    /**
     * Compose the gauge of a cell.
     * 
     * @param target What is shown.
     * @param area The place of the cell.
     * @param value The value, from 0 to 1.
     */
    private static void composeGauge(ScreenCanvas target, ScreenArea area, double value)
    {
        final int top = area.y() + (HEIGHT - 2 * ScreenLayout.LINE) / 2 + ScreenLayout.LINE;
        target.gauge(new ScreenArea(area.x() + area.width() - ScreenLayout.PADDING - GAUGE_WIDTH,
                                    top + (ScreenLayout.LINE - GAUGE_HEIGHT) / 2,
                                    GAUGE_WIDTH,
                                    GAUGE_HEIGHT),
                     value);
    }

    /**
     * Get the sheet of the icon of a skill.
     * 
     * @param skill The skill.
     * @return The sheet.
     */
    private static ScreenSheet getSheet(Skill skill)
    {
        final boolean ridden = skill == Skill.TAKE_OFF || SkillTexts.getManoeuvre(skill).isPresent();
        return ridden ? ScreenSheet.RIDE : ScreenSheet.ICONS;
    }

    /**
     * Get the name of the icon of a skill in its sheet.
     * 
     * @param skill The skill.
     * @return The name.
     */
    private static String getIcon(Skill skill)
    {
        return switch (skill)
        {
            case RIDING -> "ride-length";
            case PADDLING -> "paddle";
            case DUCK_DIVE -> "dive";
            default -> ScreenTexts.id(skill);
        };
    }
}
