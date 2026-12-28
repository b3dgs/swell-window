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
package com.b3dgs.swellwindow.common;

import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.CommandBuffer;

/**
 * Draws a part of a cell of a sheet, whose empty borders an atlas may have cut.
 */
public final class SheetPart
{
    /**
     * Add an entry that draws the visible pixels of a whole cell. Its origin is the top left of the whole cell.
     * 
     * @param commands The frame to fill.
     * @param sheet The sheet.
     * @param cell The cell.
     * @return <code>true</code> if the entry is added, to place it, <code>false</code> if nothing of it shows.
     */
    public static boolean add(CommandBuffer commands, SpriteSheet sheet, int cell)
    {
        return add(commands, sheet, cell, 0, 0, sheet.getCellWidth(), sheet.getCellHeight());
    }

    /**
     * Add an entry that draws the visible pixels of a part of a cell. Its origin is the top left of the part: the
     * caller sets where it goes, and its scale, but not its pivot, that holds the border cut.
     * 
     * @param commands The frame to fill.
     * @param sheet The sheet.
     * @param cell The cell.
     * @param left The first column of the part, in the whole cell.
     * @param top The first row of the part, in the whole cell.
     * @param width The columns of the part.
     * @param height The rows of the part.
     * @return <code>true</code> if the entry is added, to place it, <code>false</code> if nothing of it shows.
     */
    public static boolean add(CommandBuffer commands,
                              SpriteSheet sheet,
                              int cell,
                              int left,
                              int top,
                              int width,
                              int height)
    {
        final int cutLeft = sheet.getCellOffsetX(cell);
        final int cutTop = sheet.getCellOffsetY(cell);
        final int fromX = Math.max(left, cutLeft);
        final int fromY = Math.max(top, cutTop);
        final int columns = Math.min(left + width, cutLeft + sheet.getCellWidth(cell)) - fromX;
        final int rows = Math.min(top + height, cutTop + sheet.getCellHeight(cell)) - fromY;
        final int pivotX = left - fromX;
        final int pivotY = top - fromY;
        final boolean shown = columns > 0 && rows > 0;
        if (shown)
        {
            commands.add(sheet.getImage().getTexture(),
                         sheet.getCellX(cell) + fromX - cutLeft,
                         sheet.getCellY(cell) + fromY - cutTop,
                         columns,
                         rows)
                    .pivot((float) pivotX, (float) pivotY);
        }
        return shown;
    }

    /**
     * Private constructor.
     */
    private SheetPart()
    {
        throw new UnsupportedOperationException();
    }
}
