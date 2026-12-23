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
import com.b3dgs.swellwindow.ui.OptionsLine;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenPage;

/**
 * The place of a line where the player chooses something: an icon, a name, then the current choice between two arrows.
 * 
 * @param area The place.
 * @param nameWidth The width of the name, on two lines at most.
 * @param previousLeft The left of the arrow to the choice before.
 */
record ChoiceRow(ScreenArea area, int nameWidth, int previousLeft)
{
    /** Height of a line. */
    static final int HEIGHT = 64;
    /** Space around the arrow to the choice before where a press still goes back, for a finger. */
    private static final int ARROW_MARGIN = 24;

    /**
     * Add the widget of the line.
     * 
     * @param page The widgets.
     * @param row The rank of its row.
     * @param line What to choose.
     */
    void add(ScreenPage page, int row, OptionsLine line)
    {
        page.addChoice(row,
                       line,
                       area,
                       new ScreenArea(previousLeft - ARROW_MARGIN,
                                      area.y(),
                                      ScreenLayout.ICON + 2 * ARROW_MARGIN,
                                      area.height()));
    }

    /**
     * Compose the line.
     * 
     * @param target What is shown.
     * @param icon The name of the icon.
     * @param name The name of what is chosen.
     * @param choice The current choice.
     */
    void compose(ScreenCanvas target, String icon, String name, String choice)
    {
        final int top = area.y() + (area.height() - ScreenLayout.ICON) / 2;
        final int iconLeft = area.x() + ScreenLayout.PADDING;
        final int choiceLeft = previousLeft + ScreenLayout.ICON;
        final int nextLeft = area.x() + area.width() - ScreenLayout.PADDING - ScreenLayout.ICON;
        target.frame(ScreenFrame.INSET, area);
        target.icon(icon, iconLeft, top);
        target.text(name,
                    new ScreenArea(iconLeft + ScreenLayout.ICON + ScreenLayout.GAP, area.y(), nameWidth, area.height()),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
        target.icon("previous", previousLeft, top);
        target.text(choice,
                    new ScreenArea(choiceLeft, area.y(), nextLeft - choiceLeft, area.height()),
                    TextAlign.CENTER,
                    ScreenLayout.INK);
        target.icon("next", nextLeft, top);
    }
}
