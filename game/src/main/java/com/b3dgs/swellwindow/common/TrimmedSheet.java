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

import java.util.Arrays;
import java.util.Comparator;
import java.util.stream.IntStream;

import com.b3dgs.lionengine.graphics.ColorTransform;
import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.PixelBuffer;
import com.b3dgs.lionengine.graphics.SheetGrid;
import com.b3dgs.lionengine.resources.ResourceKey;

/**
 * The cells of an image in other colors, without their empty borders: the image that holds them takes a part of the
 * memory of the one they come from, that is not kept. A cell is drawn at the same place, with the same pixels.
 */
public final class TrimmedSheet implements AutoCloseable
{
    /** The start of the name of the images among the ones made of the same file. */
    private static final String TRIMMED = "trimmed-cells";
    /** The clear pixels around a cell, so that none of its neighbors ever shows. */
    private static final int SPACE = 1;
    /** The bits of the alpha of a color, under it. */
    private static final int ALPHA = 24;

    /** The images of the game. */
    private final ImageCache images;
    /** The grid of the whole cells. */
    private final SheetGrid grid;
    /** The visible part of each cell. */
    private final Box[] boxes;
    /** The image of the visible parts. */
    private final Image image;

    /**
     * Cut the cells of an image and paint them.
     * 
     * @param images The images of the game.
     * @param key The image, not kept.
     * @param grid Its cells, without any margin.
     * @param colors The colors the cells take.
     */
    public TrimmedSheet(ImageCache images, ResourceKey key, SheetGrid grid, ColorTransform colors)
    {
        super();
        this.images = images;
        this.grid = grid;
        final Image source = images.load(key);
        final int columns = source.getWidth();
        final int[] pixels = source.copyToBuffer().copyPixels();
        source.release();

        boxes = new Box[grid.columns() * grid.rows()];
        Arrays.setAll(boxes, cell -> cut(pixels, columns, cell));
        final int width = getWidth();
        final int height = place(width);
        final String name = TRIMMED + colors;
        // another surfer can have the same board
        image = images.has(key, name) ? images.acquire(key, name)
                                      : images.add(key, name, paint(pixels, columns, colors, width, height));
    }

    /**
     * Share the cells of a sheet.
     * 
     * @param other The sheet, not closed.
     */
    private TrimmedSheet(TrimmedSheet other)
    {
        super();
        images = other.images;
        grid = other.grid;
        boxes = other.boxes;
        image = images.acquire(other.image.getKey(), other.image.getDiscriminator());
    }

    /**
     * Get the same cells once more, without cutting them again.
     * 
     * @return The sheet, to close on its own.
     */
    public TrimmedSheet share()
    {
        return new TrimmedSheet(this);
    }

    /**
     * Find the visible part of a cell.
     * 
     * @param pixels The pixels of the image.
     * @param columns The columns of the image.
     * @param cell The cell.
     * @return Its visible part, without any pixel for an empty cell.
     */
    private Box cut(int[] pixels, int columns, int cell)
    {
        final int left = cell % grid.columns() * grid.cellWidth();
        final int top = cell / grid.columns() * grid.cellHeight();
        int firstX = grid.cellWidth();
        int firstY = grid.cellHeight();
        int lastX = -1;
        int lastY = -1;
        for (int y = 0; y < grid.cellHeight(); y++)
        {
            for (int x = 0; x < grid.cellWidth(); x++)
            {
                if (pixels[(top + y) * columns + left + x] >>> ALPHA != 0)
                {
                    firstX = Math.min(firstX, x);
                    lastX = Math.max(lastX, x);
                    firstY = Math.min(firstY, y);
                    lastY = y;
                }
            }
        }
        return lastX < 0 ? new Box(0, 0, 0, 0) : new Box(firstX, firstY, lastX - firstX + 1, lastY - firstY + 1);
    }

    /**
     * Get the width of an image about square that holds the visible parts.
     * 
     * @return The width, in pixels.
     */
    private int getWidth()
    {
        int widest = 1;
        int surface = 1;
        for (final Box box : boxes)
        {
            widest = Math.max(widest, box.width + SPACE);
            surface += (box.width + SPACE) * (box.height + SPACE);
        }
        return Math.max(widest, (int) Math.ceil(Math.sqrt(surface)));
    }

    /**
     * Place the visible parts in lines, the highest first.
     * 
     * @param width The width of the image, in pixels.
     * @return The height of the image, in pixels.
     */
    private int place(int width)
    {
        final Box[] sorted = boxes.clone();
        Arrays.sort(sorted, Comparator.comparingInt((Box box) -> -box.height));
        int x = 0;
        int y = 0;
        int line = 1;
        for (final Box box : sorted)
        {
            if (x + box.width + SPACE > width)
            {
                x = 0;
                y += line;
                line = 1;
            }
            box.x = x;
            box.y = y;
            x += box.width + SPACE;
            line = Math.max(line, box.height + SPACE);
        }
        return y + line;
    }

    /**
     * Make the image of the visible parts.
     * 
     * @param pixels The pixels of the whole cells.
     * @param columns The columns of their image.
     * @param colors The colors they take.
     * @param width The width of the image, in pixels.
     * @param height The height of the image, in pixels.
     * @return Its pixels.
     */
    private PixelBuffer paint(int[] pixels, int columns, ColorTransform colors, int width, int height)
    {
        final int[] painted = new int[width * height];
        for (int cell = 0; cell < boxes.length; cell++)
        {
            final Box box = boxes[cell];
            final int left = cell % grid.columns() * grid.cellWidth() + box.left;
            final int top = cell / grid.columns() * grid.cellHeight() + box.top;
            IntStream.range(0, box.width * box.height).forEach(pixel ->
            {
                final int x = pixel % box.width;
                final int y = pixel / box.width;
                painted[(box.y + y) * width + box.x + x] = colors.apply(pixels[(top + y) * columns + left + x]);
            });
        }
        final PixelBuffer buffer = new PixelBuffer(width, height);
        buffer.setPixels(painted);
        return buffer;
    }

    /**
     * Get the image of the visible parts.
     * 
     * @return The image, owned by the sheet.
     */
    public Image getImage()
    {
        return image;
    }

    /**
     * Get the first column of the visible part of a cell in the image.
     * 
     * @param cell The cell.
     * @return The column, in pixels.
     */
    public int getX(int cell)
    {
        return boxes[cell].x;
    }

    /**
     * Get the first row of the visible part of a cell in the image.
     * 
     * @param cell The cell.
     * @return The row, in pixels.
     */
    public int getY(int cell)
    {
        return boxes[cell].y;
    }

    /**
     * Get the empty columns cut from the left of a cell.
     * 
     * @param cell The cell.
     * @return The columns, in pixels.
     */
    public int getLeft(int cell)
    {
        return boxes[cell].left;
    }

    /**
     * Get the empty rows cut from the top of a cell.
     * 
     * @param cell The cell.
     * @return The rows, in pixels.
     */
    public int getTop(int cell)
    {
        return boxes[cell].top;
    }

    /**
     * Get the columns of the visible part of a cell.
     * 
     * @param cell The cell.
     * @return The columns, 0 for an empty cell.
     */
    public int getWidth(int cell)
    {
        return boxes[cell].width;
    }

    /**
     * Get the rows of the visible part of a cell.
     * 
     * @param cell The cell.
     * @return The rows, 0 for an empty cell.
     */
    public int getHeight(int cell)
    {
        return boxes[cell].height;
    }

    /**
     * Release the image.
     */
    @Override
    public void close()
    {
        image.release();
    }

    /**
     * The visible part of a cell.
     */
    private static final class Box
    {
        /** The empty columns on its left in the cell. */
        private final int left;
        /** The empty rows over it in the cell. */
        private final int top;
        /** Its columns. */
        private final int width;
        /** Its rows. */
        private final int height;
        /** Its first column in the image. */
        private int x;
        /** Its first row in the image. */
        private int y;

        /**
         * Create a part, not placed yet.
         * 
         * @param left The empty columns on its left in the cell.
         * @param top The empty rows over it in the cell.
         * @param width Its columns.
         * @param height Its rows.
         */
        Box(int left, int top, int width, int height)
        {
            super();
            this.left = left;
            this.top = top;
            this.width = width;
            this.height = height;
        }
    }
}
