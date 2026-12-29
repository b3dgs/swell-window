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
import com.b3dgs.lionengine.render.Mesh;
import com.b3dgs.lionengine.render.WrapMode;

/**
 * A part of the sheet of the waves laid in many columns at once, whose tops and bottoms may lean: all of them are one
 * drawing. Two neighbor columns with the same rows at the side they share join without a step.
 */
final class WaveMesh
{
    /** Columns held at first: the mesh takes more when it needs to. */
    private static final int COLUMNS = 1024;
    /** Corners of a column. */
    private static final int CORNERS = 4;
    /** Triangles of a column. */
    private static final int TRIANGLES = 2;

    /** The image of the sheet. */
    private final Image image;
    /** The first row of the part of the sheet. */
    private final int first;
    /** The rows of the part of the sheet, that repeats beyond them. */
    private final int rows;
    /** Width of a column, in pixels. */
    private final int width;
    /** The columns. */
    private final Mesh mesh = new Mesh(COLUMNS * CORNERS, COLUMNS * TRIANGLES);
    /** The left side of the column of a strip. */
    private final Side stripLeft = new Side();
    /** The right side of the column of a strip. */
    private final Side stripRight = new Side();
    /** The column of the beach at the left of the view, in pixels. */
    private int viewLeft;
    /** The row of the beach at the top of the view, in pixels. */
    private int viewTop;
    /** The row of the beach after the last one of the view, in pixels. */
    private int viewBottom;

    /**
     * Create without any column.
     * 
     * @param image The image of the sheet.
     * @param first The first row of the part of the sheet.
     * @param rows The rows of the part of the sheet.
     * @param width The width of a column, in pixels.
     */
    WaveMesh(Image image, int first, int rows, int width)
    {
        super();
        this.image = image;
        this.first = first;
        this.rows = rows;
        this.width = width;
    }

    /**
     * Start a frame, without any column.
     * 
     * @param left The column of the beach at the left of the view, in pixels.
     * @param top The row of the beach at the top of the view, in pixels.
     * @param bottom The row of the beach after the last one of the view, in pixels.
     */
    void start(int left, int top, int bottom)
    {
        mesh.clear();
        viewLeft = left;
        viewTop = top;
        viewBottom = bottom;
    }

    /**
     * Add a column of a strip of the sheet, laid along the line of a wave, if some of it is in the view.
     * 
     * @param line The line, at the first row of the strip.
     * @param column The column, from the left of the beach.
     * @param shift The pixels from the pattern of the sheet to the one of the beach, alongshore.
     * @param strip The first row of the strip in the part of the sheet.
     * @param from The first row to lay in the strip.
     * @param count The number of rows to lay.
     */
    void add(WaveLine line, int column, int shift, int strip, int from, int count)
    {
        final double source = (double) strip + from;
        final double leftTop = line.getLeft(column) + from;
        final double rightTop = line.getRight(column) + from;
        stripLeft.set(leftTop, leftTop + count, source);
        stripRight.set(rightTop, rightTop + count, source);
        add(column, shift, stripLeft, stripRight);
    }

    /**
     * Add a column, if some of it is in the view.
     * 
     * @param column The column, from the left of the beach.
     * @param shift The pixels from the pattern of the sheet to the one of the beach, alongshore.
     * @param left The side on the left.
     * @param right The side on the right.
     */
    void add(int column, int shift, Side left, Side right)
    {
        final boolean inside = Math.max(left.bottom, right.bottom) > viewTop
                               && Math.min(left.top, right.top) < viewBottom;
        if (inside && (left.isSeen() || right.isSeen()))
        {
            final int x = column * width;
            final int source = Math.floorMod(x + shift, image.getWidth());
            final double screenX = (double) x - viewLeft;
            final int corner = mesh.addVertex(screenX, left.top - viewTop, source, left.source);
            mesh.addVertex(screenX + width, right.top - viewTop, (double) source + width, right.source);
            mesh.addVertex(screenX + width,
                           right.bottom - viewTop,
                           (double) source + width,
                           right.source + right.bottom - right.top);
            mesh.addVertex(screenX, left.bottom - viewTop, source, left.source + left.bottom - left.top);
            mesh.addTriangle(corner, corner + 1, corner + 2);
            mesh.addTriangle(corner, corner + 2, corner + CORNERS - 1);
        }
    }

    /**
     * Draw the columns, if any.
     * 
     * @param commands The frame to fill. The columns are kept until the next start.
     */
    void render(CommandBuffer commands)
    {
        if (mesh.getTriangleCount() > 0)
        {
            commands.add(image.getTexture(), image.getTextureX(), image.getTextureY() + first, image.getWidth(), rows)
                    .mesh(mesh, WrapMode.REPEAT);
        }
    }

    /**
     * A side of a column, kept from column to column.
     */
    static final class Side
    {
        /** The first row, on the beach. */
        private double top;
        /** The row after the last one, on the beach. */
        private double bottom;
        /** The row of the part of the sheet at the first row. */
        private double source;

        /**
         * Create a side without rows.
         */
        Side()
        {
            super();
        }

        /**
         * Check if the side has any row.
         * 
         * @return <code>true</code> if so.
         */
        private boolean isSeen()
        {
            return top < bottom;
        }

        /**
         * Set the rows.
         * 
         * @param from The first row, on the beach.
         * @param to The row after the last one, on the beach.
         * @param row The row of the part of the sheet at the first row.
         */
        void set(double from, double to, double row)
        {
            top = from;
            bottom = to;
            source = row;
        }
    }
}
