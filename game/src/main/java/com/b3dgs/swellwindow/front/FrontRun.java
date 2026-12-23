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
package com.b3dgs.swellwindow.front;

import com.b3dgs.lionengine.graphics.SpriteSheet;

/**
 * Lays a piece that joins itself along the wave, by columns: each at the row of the lip or of the trough there, and all
 * of them moved along the piece as the water goes by. The neighbor columns at the same row are laid at once.
 */
final class FrontRun
{
    /** Width of a column, in pixels. */
    static final int WIDTH = 2;

    /** What lays them. */
    private final FrontPen pen;
    /** The sheet. */
    private SpriteSheet sheet;
    /** The cell. */
    private int cell;
    /** The way of the water, in pixels. */
    private int shift;
    /** The first column of the run. */
    private int left;
    /** The column after the last one, the first one for an empty run. */
    private int right;
    /** The row of the picture. */
    private int row;
    /** The first row of the part of the cell. */
    private int top;
    /** The rows of the part. */
    private int rows;

    /**
     * Create an empty run.
     * 
     * @param pen What lays the columns.
     */
    FrontRun(FrontPen pen)
    {
        super();
        this.pen = pen;
    }

    /**
     * Start a piece.
     * 
     * @param piece The piece.
     * @param time The time of its animation, in seconds.
     * @param way The way of the water, in pixels: the column of the piece on the column 0 of the picture.
     */
    void start(FrontPiece piece, double time, int way)
    {
        sheet = piece.sheet();
        cell = piece.getCell(time, pen.isMirrored());
        shift = way;
        left = 0;
        right = 0;
    }

    /**
     * Add columns, after laying the others when these do not go on with them.
     * 
     * @param x The first column of the picture.
     * @param width The number of columns.
     * @param y The row of the picture.
     * @param partTop The first row of the part of the cell.
     * @param partRows The rows of the part.
     */
    void add(int x, int width, int y, int partTop, int partRows)
    {
        if (x != right || y != row || partTop != top || partRows != rows)
        {
            end();
            left = x;
            row = y;
            top = partTop;
            rows = partRows;
        }
        right = x + width;
    }

    /**
     * Lay the columns, in as many parts as the piece goes round. The run is then empty.
     */
    void end()
    {
        final int width = sheet.getCellWidth();
        pen.take(sheet, cell);
        int x = left;
        while (x < right)
        {
            final int from = Math.floorMod(x + shift, width);
            final int size = Math.min(right - x, width - from);
            pen.lay(from, top, size, rows, x, row);
            x += size;
        }
        left = right;
    }
}
