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
 * drawing. Two neighbor columns with the same rows at the side they share join without a step, and those that a
 * straight line shows are a single piece of the mesh: a long flat wave costs few of them.
 */
final class WaveMesh
{
    /** Pieces held at first: the mesh takes more when it needs to. */
    private static final int PIECES = 512;
    /** Corners of a piece. */
    private static final int CORNERS = 4;
    /** Triangles of a piece. */
    private static final int TRIANGLES = 2;
    /** Longest piece, in pixels: they end at the same places of the beach wherever the view is, so nothing shivers. */
    private static final int LONGEST = 64;
    /** Rows under which two sides are the same, in pixels. */
    private static final double SAME = 1.0E-6;

    /** The image of the sheet. */
    private final Image image;
    /** The first row of the part of the sheet. */
    private final int first;
    /** The rows of the part of the sheet, that repeats beyond them. */
    private final int rows;
    /** Width of a column, in pixels. */
    private final int width;
    /** The columns. */
    private final Mesh mesh = new Mesh(PIECES * CORNERS, PIECES * TRIANGLES);
    /** The left side of the column of a strip. */
    private final Side stripLeft = new Side();
    /** The right side of the column of a strip. */
    private final Side stripRight = new Side();
    /** The top of the piece not added yet. */
    private final WaveLean pieceTop = new WaveLean();
    /** The bottom of this piece. */
    private final WaveLean pieceBottom = new WaveLean();
    /** The left of this piece, in pixels of the beach. */
    private int pieceLeft;
    /** The length of this piece, in pixels, 0 for none. */
    private int pieceLength;
    /** The column of the image at the left of this piece. */
    private int pieceColumn;
    /** The row of the part of the sheet at the top left of this piece. */
    private double pieceSource;
    /** The same, at the top right. */
    private double pieceEnd;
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
        pieceLength = 0;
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
            if (!isNext(x, source, left) || !isStraight(right))
            {
                addPiece();
                pieceLeft = x;
                pieceColumn = source;
                pieceSource = left.source;
                pieceTop.start(left.top);
                pieceBottom.start(left.bottom);
            }
            pieceLength += width;
            pieceEnd = right.source;
            pieceTop.extend(right.top, pieceLength);
            pieceBottom.extend(right.bottom, pieceLength);
        }
    }

    /**
     * Check if a column goes on where the piece ends, without a step nor another picture.
     * 
     * @param x The left of the column, in pixels of the beach.
     * @param source The column of the image there.
     * @param left The left side of the column.
     * @return <code>true</code> if so.
     */
    private boolean isNext(int x, int source, Side left)
    {
        final boolean place = pieceLength > 0 && x % LONGEST != 0 && x == pieceLeft + pieceLength;
        return place && source == pieceColumn + pieceLength && left.isSame(pieceTop, pieceBottom, pieceEnd);
    }

    /**
     * Check if the piece stays straight with one more column.
     * 
     * @param right The right side of the column.
     * @return <code>true</code> if so.
     */
    private boolean isStraight(Side right)
    {
        final double length = (double) pieceLength + width;
        return pieceTop.isStraight(right.top, length) && pieceBottom.isStraight(right.bottom, length);
    }

    /**
     * Add the piece to the mesh, if any.
     */
    private void addPiece()
    {
        if (pieceLength > 0)
        {
            final double left = (double) pieceLeft - viewLeft;
            final double right = left + pieceLength;
            final double end = (double) pieceColumn + pieceLength;
            final double leftTop = pieceTop.getFrom();
            final double rightTop = pieceTop.getTo();
            final double leftBottom = pieceBottom.getFrom();
            final double rightBottom = pieceBottom.getTo();
            final int corner = mesh.addVertex(left, leftTop - viewTop, pieceColumn, pieceSource);
            mesh.addVertex(right, rightTop - viewTop, end, pieceEnd);
            mesh.addVertex(right, rightBottom - viewTop, end, pieceEnd + rightBottom - rightTop);
            mesh.addVertex(left, leftBottom - viewTop, pieceColumn, pieceSource + leftBottom - leftTop);
            mesh.addTriangle(corner, corner + 1, corner + 2);
            mesh.addTriangle(corner, corner + 2, corner + CORNERS - 1);
            pieceLength = 0;
        }
    }

    /**
     * Draw the columns, if any.
     * 
     * @param commands The frame to fill. The columns are kept until the next start.
     */
    void render(CommandBuffer commands)
    {
        addPiece();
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
         * Check if the side is where a piece ends.
         * 
         * @param pieceTop The top of the piece.
         * @param pieceBottom The bottom of the piece.
         * @param pieceSource The row of the part of the sheet at the top of its end.
         * @return <code>true</code> if so.
         */
        private boolean isSame(WaveLean pieceTop, WaveLean pieceBottom, double pieceSource)
        {
            return Math.abs(top - pieceTop.getTo()) < SAME
                   && Math.abs(bottom - pieceBottom.getTo()) < SAME
                   && Math.abs(source - pieceSource) < SAME;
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
