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

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.swellwindow.body.Character;
import com.b3dgs.swellwindow.career.Availability;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;

/**
 * The character: its height, its weight, its level, its endurance, its form of the day and what it can do today. The
 * money and the leave days are over the panel, as on every screen of the preparation. Nothing can be changed.
 */
final class CharacterScreen extends PreparationScreen
{
    /** Top of the first row. */
    private static final int TOP = 128;
    /** Space from a row to the next. */
    private static final int PITCH = 90;
    /** Height of a row. */
    private static final int HEIGHT = 82;
    /** Width of half a row. */
    private static final int HALF = 594;
    /** Space around what a row holds. */
    private static final int MARGIN = 24;
    /** Width of the name of a value. */
    private static final int NAME_WIDTH = 310;
    /** Width of a value. */
    private static final int VALUE_WIDTH = 190;
    /** Left of a gauge. */
    private static final int GAUGE_LEFT = 440;
    /** Width of a gauge. */
    private static final int GAUGE_WIDTH = 640;
    /** Height of a gauge. */
    private static final int GAUGE_HEIGHT = 24;
    /** Width of the percent on the right of a gauge. */
    private static final int PERCENT_WIDTH = 100;

    /**
     * Create the screen.
     * 
     * @param art What to draw with.
     * @param flow The flow, with a game in progress.
     */
    CharacterScreen(ScreenArt art, Flow flow)
    {
        super(art, flow, FlowScreen.CHARACTER);
    }

    @Override
    String getFirstFocus()
    {
        return tab(FlowScreen.CHARACTER);
    }

    @Override
    void composeContent(ScreenCanvas target)
    {
        final Character character = career.getCharacter();
        final Availability today = career.availability(career.getDay());
        composeTitle(target, ScreenLayout.TITLE_TOP, texts.date(career.getDay()));
        composeValue(target,
                     new ScreenArea(ScreenLayout.LEFT, TOP, HALF, HEIGHT),
                     "height",
                     texts.stature(character.height()));
        composeValue(target,
                     new ScreenArea(ScreenLayout.RIGHT - HALF, TOP, HALF, HEIGHT),
                     "weight",
                     texts.unit("kilograms", character.weight(), 0));
        int rank = 1;
        composeGauge(target, rank, "level", character.level());
        rank++;
        composeGauge(target, rank, "endurance", character.endurance());
        rank++;
        composeGauge(target, rank, "form", character.form());
        rank++;
        final ScreenArea last = row(rank);
        composeName(target, last, "day-" + ScreenTexts.id(today), "today");
        target.text(texts.get("availability", today),
                    new ScreenArea(GAUGE_LEFT, last.y(), ScreenLayout.RIGHT - MARGIN - GAUGE_LEFT, HEIGHT),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
    }

    /**
     * Get the place of a row.
     * 
     * @param rank The rank of the row.
     * @return The place.
     */
    private static ScreenArea row(int rank)
    {
        return new ScreenArea(ScreenLayout.LEFT, TOP + rank * PITCH, ScreenLayout.WIDTH, HEIGHT);
    }

    /**
     * Compose the frame, the icon and the name of a value.
     * 
     * @param target What is shown.
     * @param area The place.
     * @param icon The name of the icon.
     * @param name The end of the key of the name.
     */
    private void composeName(ScreenCanvas target, ScreenArea area, String icon, String name)
    {
        final int left = area.x() + MARGIN;
        target.frame(ScreenFrame.INSET, area);
        target.icon(icon, left, area.y() + (HEIGHT - ScreenLayout.ICON) / 2);
        target.text(texts.get("character." + name),
                    new ScreenArea(left + ScreenLayout.ICON + ScreenLayout.PADDING, area.y(), NAME_WIDTH, HEIGHT),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
    }

    /**
     * Compose a value, on the right of its place.
     * 
     * @param target What is shown.
     * @param area The place.
     * @param name The name of the icon and the end of the key of the name.
     * @param value The value.
     */
    private void composeValue(ScreenCanvas target, ScreenArea area, String name, String value)
    {
        composeName(target, area, name, name);
        target.text(value,
                    new ScreenArea(area.x() + area.width() - MARGIN - VALUE_WIDTH, area.y(), VALUE_WIDTH, HEIGHT),
                    TextAlign.RIGHT,
                    ScreenLayout.INK);
    }

    /**
     * Compose a part of a whole: a gauge and a percent.
     * 
     * @param target What is shown.
     * @param rank The rank of the row.
     * @param name The name of the icon and the end of the key of the name.
     * @param part The part, from 0 to 1.
     */
    private void composeGauge(ScreenCanvas target, int rank, String name, double part)
    {
        final ScreenArea area = row(rank);
        composeName(target, area, name, name);
        target.gauge(new ScreenArea(GAUGE_LEFT, area.y() + (HEIGHT - GAUGE_HEIGHT) / 2, GAUGE_WIDTH, GAUGE_HEIGHT),
                     part);
        target.text(texts.percent(part),
                    new ScreenArea(ScreenLayout.RIGHT - MARGIN - PERCENT_WIDTH, area.y(), PERCENT_WIDTH, HEIGHT),
                    TextAlign.RIGHT,
                    ScreenLayout.INK);
    }
}
