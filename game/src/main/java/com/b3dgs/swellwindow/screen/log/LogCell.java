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

import java.util.List;

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;

/**
 * A value of the log in a frame, with its icon and its name: a personal record, or a number of the last session.
 * 
 * @param icon The name of the icon.
 * @param name The name of the value.
 * @param value The value.
 * @param marked <code>true</code> to show it in another color.
 */
public record LogCell(String icon, String name, String value, boolean marked)
{
    /** Space from a row of cells to the next. */
    public static final int PITCH = 42;
    /** Cells in a row. */
    private static final int COLUMNS = 3;
    /** Space between two cells. */
    private static final int SPACE = 12;
    /** Width of a cell. */
    private static final int WIDTH = (ScreenLayout.WIDTH - (COLUMNS - 1) * SPACE) / COLUMNS;
    /** Height of a cell. */
    private static final int HEIGHT = 40;
    /** Width of the value. */
    private static final int VALUE_WIDTH = 96;

    /**
     * Compose cells, in rows.
     * 
     * @param target What is shown.
     * @param top The top of the first row.
     * @param cells The cells.
     */
    public static void compose(ScreenCanvas target, int top, List<LogCell> cells)
    {
        for (int rank = 0; rank < cells.size(); rank++)
        {
            final int row = rank / COLUMNS;
            cells.get(rank)
                 .compose(target,
                          new ScreenArea(ScreenLayout.LEFT + rank % COLUMNS * (WIDTH + SPACE),
                                         top + row * PITCH,
                                         WIDTH,
                                         HEIGHT));
        }
    }

    /**
     * Compose the cell.
     * 
     * @param target What is shown.
     * @param area Its place.
     */
    private void compose(ScreenCanvas target, ScreenArea area)
    {
        final int left = area.x() + ScreenLayout.PADDING;
        final int nameLeft = left + ScreenLayout.ICON + ScreenLayout.GAP;
        final int valueLeft = area.x() + area.width() - ScreenLayout.PADDING - VALUE_WIDTH;
        target.frame(marked ? ScreenFrame.SELECTED : ScreenFrame.INSET, area);
        target.icon(icon, left, area.y() + (HEIGHT - ScreenLayout.ICON) / 2);
        target.text(name,
                    new ScreenArea(nameLeft, area.y(), valueLeft - nameLeft, HEIGHT),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
        target.text(value, new ScreenArea(valueLeft, area.y(), VALUE_WIDTH, HEIGHT), TextAlign.RIGHT, ScreenLayout.INK);
    }
}
