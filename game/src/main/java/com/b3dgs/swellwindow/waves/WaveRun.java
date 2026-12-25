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
package com.b3dgs.swellwindow.waves;

import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * Neighbor columns drawn at once: the same rows of the sheet at the same rows of the view.
 */
final class WaveRun
{
    /** Width of a column, in pixels. */
    private static final int WIDTH = Tuning.VIEW_WAVE_COLUMN;
    /** Rows between two columns from which a strip would be cut in pieces. */
    private static final int STEEP = 2;

    /** The image of the sheet. */
    private final Image image;
    /** The column of the waves at the left of the view, in pixels. */
    private int viewLeft;
    /** The row of the beach at the top of the view, in pixels. */
    private int viewTop;
    /** The first column of the sheet, before going round, in pixels. */
    private int shiftX;
    /** The first row in a part that repeats, before going round, in pixels. */
    private int shiftY;
    /** Rows of the part of the sheet. */
    private int period;
    /** The first column of the run, in pixels. */
    private int left;
    /** The column after the last one of the run, in pixels, none when it is the first one. */
    private int right;
    /** The first row of the part in the sheet. */
    private int strip;
    /** The first row on the beach. */
    private int top;
    /** The number of rows. */
    private int rows;

    /**
     * Create an empty run.
     * 
     * @param image The image of the sheet.
     */
    WaveRun(Image image)
    {
        this.image = image;
    }

    /**
     * Set the view of the runs to come.
     * 
     * @param x The column of the waves at the left of the view, in pixels.
     * @param y The row of the beach at the top of the view, in pixels.
     */
    void look(int x, int y)
    {
        viewLeft = x;
        viewTop = y;
    }

    /**
     * Start a wave.
     * 
     * @param x The shift of its pattern alongshore, in pixels.
     * @param y The shift of its pattern across the shore, in pixels, 0 for a strip.
     * @param partRows The rows of the part of the sheet.
     */
    void start(int x, int y, int partRows)
    {
        shiftX = x;
        shiftY = y;
        period = partRows;
        left = 0;
        right = 0;
    }

    /**
     * Get the part of the sheet of the last columns added.
     * 
     * @return The first row of the part in the sheet.
     */
    int getStrip()
    {
        return strip;
    }

    /**
     * Add a column, after drawing the others when it does not go on with them. A strip that climbs steeply from the
     * column before is cut thinner, so that it stays a line.
     * 
     * @param commands The frame to fill.
     * @param column The column.
     * @param partTop The first row of the part in the sheet.
     * @param firstRow The first row on the beach, in pixels from the outer limit.
     * @param count The number of rows, none to draw nothing.
     */
    void add(CommandBuffer commands, int column, int partTop, int firstRow, int count)
    {
        final int x = column * WIDTH;
        final int before = top;
        final int climb = left < right && right == x && rows == count ? Math.abs(firstRow - before) : 0;
        if (period == WavePainter.ROWS && climb > STEEP && climb < WavePainter.ROWS)
        {
            final int size = climb > WIDTH ? 1 : 2;
            for (int end = size; end <= WIDTH; end += size)
            {
                final int row = before + Math.floorDiv((firstRow - before) * end, WIDTH);
                add(commands, new Part(x + end - size, size, partTop, row, count));
            }
        }
        else
        {
            add(commands, new Part(x, WIDTH, partTop, firstRow, count));
        }
    }

    /**
     * Add a part, after drawing the others when it does not go on with them.
     * 
     * @param commands The frame to fill.
     * @param part The part.
     */
    private void add(CommandBuffer commands, Part part)
    {
        if (right != part.x || strip != part.strip || top != part.row || rows != part.count)
        {
            end(commands);
            left = part.x;
            strip = part.strip;
            top = part.row;
            rows = part.count;
        }
        right = part.x + part.width;
    }

    /**
     * Draw the columns of the run, which is then empty.
     * 
     * @param commands The frame to fill.
     */
    void end(CommandBuffer commands)
    {
        int y = top;
        while (left < right && y < top + rows)
        {
            // a strip starts at its first row, the foam left behind keeps its place on the water
            final int sourceY = period == WavePainter.ROWS ? y - top : Math.floorMod(y + shiftY, period);
            final int height = Math.min(top + rows - y, period - sourceY);
            int x = left;
            while (x < right)
            {
                final int sourceX = Math.floorMod(x + shiftX, image.getWidth());
                final int width = Math.min(right - x, image.getWidth() - sourceX);
                final int screenX = x - viewLeft;
                final int screenY = y - viewTop;
                commands.add(image.getTexture(),
                             image.getTextureX() + sourceX,
                             image.getTextureY() + strip + sourceY,
                             width,
                             height)
                        .position((float) screenX, (float) screenY);
                x += width;
            }
            y += height;
        }
        left = 0;
        right = 0;
    }

    /**
     * A part of a wave.
     * 
     * @param x Its first column on the beach, in pixels.
     * @param width Its width, in pixels.
     * @param strip Its first row in the sheet.
     * @param row Its first row on the beach, in pixels.
     * @param count The number of rows.
     */
    private record Part(int x, int width, int strip, int row, int count)
    {
        // Values only.
    }
}
