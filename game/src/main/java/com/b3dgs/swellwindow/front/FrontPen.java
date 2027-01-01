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

import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.graphics.SheetGrid;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.common.TrimmedSheet;

/**
 * Lays the pieces of the picture. All of it is placed as for a surfer that goes to the right; for one that goes to the
 * left, each piece is laid from the other side, with the cells of that side. A second foam, ahead of the surfer, is the
 * first one seen from the other side of the picture: the pen is turned for it.
 */
final class FrontPen
{
    /** The frame, <code>null</code> before the first one. */
    private CommandBuffer commands;
    /** If the surfer goes to the left. */
    private boolean left;
    /** If the pen is turned. */
    private boolean turned;
    /** The rows the picture goes down, in pixels. */
    private int down;
    /** How much the pieces show, from 0 to 1. */
    private double alpha = 1.0;
    /** The image of the cell taken, the one of its sheet or a layer of it, <code>null</code> before the first one. */
    private Image image;
    /** The color of the cell taken. */
    private int tint;
    /** The column of the image where the cell taken would start with its empty border. */
    private int cellX;
    /** The row of the image where the cell taken would start with its empty border. */
    private int cellY;
    /** The first column of the cell taken that the image has. */
    private int cutX;
    /** The first row of the cell taken that the image has. */
    private int cutY;
    /** The columns of the cell taken that the image has. */
    private int cutWidth;
    /** The rows of the cell taken that the image has. */
    private int cutHeight;
    /** The columns of the cell taken. */
    private int cellWidth;
    /** The rows of the cell taken. */
    private int cellHeight;

    /**
     * Create without any frame.
     */
    FrontPen()
    {
        super();
    }

    /**
     * Start a frame.
     * 
     * @param frame The frame to fill, its viewport the one of the picture.
     * @param toLeft <code>true</code> if the surfer goes to the left.
     * @param rows The rows the picture goes down, in pixels.
     */
    void start(CommandBuffer frame, boolean toLeft, int rows)
    {
        commands = frame;
        left = toLeft;
        down = rows;
        turned = false;
        alpha = 1.0;
    }

    /**
     * Turn the pen, or turn it back.
     * 
     * @param other <code>true</code> to place the pieces from the side the surfer goes to.
     */
    void setTurned(boolean other)
    {
        turned = other;
    }

    /**
     * Check if the pen is turned.
     * 
     * @return <code>true</code> if the pieces are placed from the side the surfer goes to.
     */
    boolean isTurned()
    {
        return turned;
    }

    /**
     * Set how much the pieces to come show.
     * 
     * @param value The part, from 0 to 1.
     */
    void setAlpha(double value)
    {
        alpha = value;
    }

    /**
     * Check if the pieces are laid from the right of the picture, with the cells to the left.
     * 
     * @return <code>true</code> if so.
     */
    boolean isMirrored()
    {
        return left != turned;
    }

    /**
     * Take a cell.
     * 
     * @param piece The piece.
     * @param time The time of its animation, in seconds.
     */
    void take(FrontPiece piece, double time)
    {
        take(piece.sheet(), piece.getCell(time, isMirrored()));
    }

    /**
     * Take a cell.
     * 
     * @param cells The sheet.
     * @param rank The cell, the one of the side the piece is laid from.
     */
    void take(SpriteSheet cells, int rank)
    {
        take(cells, rank, CommandBuffer.NO_TINT);
    }

    /**
     * Take a cell of a layer.
     * 
     * @param cells The sheet.
     * @param rank The cell, the one of the side the piece is laid from.
     * @param color The color it takes.
     */
    void take(SpriteSheet cells, int rank, int color)
    {
        image = cells.getImage();
        cutX = cells.getCellOffsetX(rank);
        cutY = cells.getCellOffsetY(rank);
        cutWidth = cells.getCellWidth(rank);
        cutHeight = cells.getCellHeight(rank);
        cellX = cells.getCellX(rank) - cutX;
        cellY = cells.getCellY(rank) - cutY;
        cellWidth = cells.getCellWidth();
        cellHeight = cells.getCellHeight();
        tint = color;
    }

    /**
     * Take a cell without its empty border.
     * 
     * @param grid The grid of the whole cells.
     * @param cells The cells.
     * @param rank The cell, the one of the side the piece is laid from.
     */
    void take(SheetGrid grid, TrimmedSheet cells, int rank)
    {
        image = cells.getImage();
        cutX = cells.getLeft(rank);
        cutY = cells.getTop(rank);
        cutWidth = cells.getWidth(rank);
        cutHeight = cells.getHeight(rank);
        cellX = image.getTextureX() + cells.getX(rank) - cutX;
        cellY = image.getTextureY() + cells.getY(rank) - cutY;
        cellWidth = grid.cellWidth();
        cellHeight = grid.cellHeight();
        tint = CommandBuffer.NO_TINT;
    }

    /**
     * Lay a part of the cell taken, if some of it is in the picture.
     * 
     * @param partX The first column of the part, as in the cell of a surfer that goes to the right.
     * @param partY The first row of the part.
     * @param width The columns of the part.
     * @param height The rows of the part.
     * @param x The column of its left, in pixels.
     * @param y The row of its top, in pixels.
     */
    void lay(int partX, int partY, int width, int height, int x, double y)
    {
        final boolean mirrored = isMirrored();
        final int first = mirrored ? cellWidth - partX - width : partX;
        // what an image without the empty border of the cell has of the part
        final int sourceX = Math.max(first, cutX);
        final int sourceY = Math.max(partY, cutY);
        final int columns = Math.min(first + width, cutX + cutWidth) - sourceX;
        final int rows = Math.min(partY + height, cutY + cutHeight) - sourceY;
        final int column = (mirrored ? FrontTuning.WIDTH - x - width : x) + sourceX - first;
        final double row = y + down + sourceY - partY;
        final boolean across = columns > 0 && column < FrontTuning.WIDTH && column + columns > 0;
        final boolean upright = rows > 0 && row < FrontTuning.HEIGHT && row + rows > 0.0;
        if (across && upright)
        {
            commands.add(image.getTexture(), cellX + sourceX, cellY + sourceY, columns, rows)
                    .position((float) column, (float) row)
                    .tint(tint)
                    .alpha((float) alpha);
        }
    }

    /**
     * Lay the whole cell taken, if some of it is in the picture.
     * 
     * @param x The column of its left, in pixels.
     * @param y The row of its top, in pixels.
     */
    void lay(int x, double y)
    {
        lay(0, 0, cellWidth, cellHeight, x, y);
    }
}
