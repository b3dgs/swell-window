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

import com.b3dgs.lionengine.Values;

/**
 * Draws the broken part of the wave, from an edge of the foam to the side of the picture: the wall of white water, that
 * goes by with the wave, its edge, that runs after the surfer, its top, its foot and the ball where they meet.
 */
final class FrontFoam
{
    /** Rows laid at once, in pixels. */
    private static final int ROWS = 4;
    /** Column of the edge in its cells. */
    private static final int EDGE = 64;
    /** Row of the top of the foam in its cells. */
    private static final int TOP = 60;
    /** Rows of the top of the foam. */
    private static final int TOP_ROWS = 80;
    /** Way of the top of the foam ahead of the edge, in pixels. */
    private static final int TOP_AHEAD = 10;
    /** First row laid of the foot of the foam. */
    private static final int FOOT = 56;
    /** Rows of the foot of the foam under the trough. */
    private static final int FOOT_UNDER = 64;
    /** Rows of the lip that hide the foam under it. */
    private static final int HIDDEN = 6;
    /** Place of the ball in its cells: its middle. */
    private static final int BALL = 48;
    /** Row of the trough in the cell of the ball. */
    private static final int BALL_LOW = 58;
    /** Row of the board in the cell of the ball that covers a surfer. */
    private static final int BALL_OVER = 44;
    /** Way of the foot behind the edge, in pixels. */
    private static final int FOOT_BEHIND = 4;
    /** Way of the lip ahead of the edge on a soft wave, in pixels. */
    private static final double SPILL_TOP = 26.0;
    /** Way of the foot of the foam behind its lip on a soft wave, in pixels. */
    private static final double SPILL = 90.0;
    /** How much the foam of a soft wave bends. */
    private static final double SPILL_BEND = 0.83;
    /** Way of the lip ahead of the middle of the edge on a steep wave, in pixels. */
    private static final double LIP = 34.0;
    /** Way of the foot of the foam ahead of the middle of the edge on a steep wave, in pixels. */
    private static final double CORNER = 16.0;
    /** Height of that foot, as a part of the face. */
    private static final double CORNER_HIGH = 0.2;
    /** Way of the middle of the edge behind the place where the wave breaks, in pixels. */
    private static final double BACK = 6.0;
    /** Way of the foam behind the edge in a tube, as a part of the face. */
    private static final double TUBE_WALL = 0.1;
    /** The same way for a face without any height, in pixels. */
    private static final double TUBE_BACK = 14.0;
    /** Pixels of a step of the seam between the edge and the wall of foam. */
    private static final int SEAM = 3;
    /** Steps of that seam. */
    private static final int SEAMS = 16;
    /** Mixes the rows of that seam. */
    private static final int SEAM_MIX = 37;

    /** The images. */
    private final FrontPieces pieces;
    /** What lays them. */
    private final FrontPen pen;
    /** The lines of the wave. */
    private final FrontShape shape;
    /** The columns laid at once. */
    private final FrontRun run;

    /**
     * Create the drawing.
     * 
     * @param pieces The images.
     * @param pen What lays them.
     * @param shape The lines of the wave.
     */
    FrontFoam(FrontPieces pieces, FrontPen pen, FrontShape shape)
    {
        super();
        this.pieces = pieces;
        this.pen = pen;
        this.shape = shape;
        run = new FrontRun(pen);
    }

    /**
     * Get the way of the edge of the foam at a row: on a steep or hollow wave the lip falls first, on a soft one the
     * foam spills down from the lip.
     * 
     * @param kind The kind of the face.
     * @param high The height of the row on the face, from 0 at the trough to 1 at the lip.
     * @return The way ahead of the place where the wave breaks, in pixels.
     */
    private static double getAway(FrontKind kind, double high)
    {
        final double away;
        if (kind == FrontKind.SOFT)
        {
            final double left = Math.max(0.0, 1.0 - high);
            // close to the power 1.4 of the part left, for which the edge was drawn
            away = SPILL_TOP - SPILL * left * Values.lerp(1.0, Math.sqrt(left), SPILL_BEND);
        }
        else
        {
            away = LIP * high * high + CORNER * Math.max(0.0, 1.0 - high / CORNER_HIGH) - BACK;
        }
        return away;
    }

    /**
     * Get the column of the edge of the foam at a row: in a tube it is straight, behind the curtain.
     * 
     * @param high The height of the row on the face, from 0 at the trough to 1 at the lip.
     * @return The column, in pixels.
     */
    private int getFront(double high)
    {
        final double away = Values.lerp(getAway(shape.getLastKind(), high),
                                        getAway(shape.getKind(), high),
                                        shape.getKindPart());
        final double inTube = -TUBE_WALL * shape.getWall() - TUBE_BACK;
        return shape.getEdge() + (int) Math.round(Values.lerp(away, inTube, shape.getTube()));
    }

    /**
     * Draw the foam from its edge to the left of the picture, as the pen and the shape are turned.
     * 
     * @param time The time, in seconds.
     * @param scroll The way of the surfer along the wave, in pixels.
     */
    void render(double time, double scroll)
    {
        // seen from the other side, the water goes the other way
        final int way = (int) Math.round(pen.isTurned() ? -scroll : scroll);
        final int edge = shape.getEdge();
        int top = shape.getTop(edge);
        for (int x = 0; x < edge; x += ROWS)
        {
            top = Math.min(top, shape.getTop(x));
        }
        final int first = FrontTuning.TROUGH - Math.floorDiv(FrontTuning.TROUGH - top, ROWS) * ROWS;
        for (int y = first; y < FrontTuning.TROUGH; y += ROWS)
        {
            renderRow(getFront((FrontTuning.TROUGH - y) / shape.getWall()), y, time, way);
        }
        final FrontPiece crest = pieces.get(FrontPart.FOAM_TOP);
        run.start(crest, time, way);
        for (int x = 0; x < edge + TOP_AHEAD; x += FrontRun.WIDTH)
        {
            run.add(x, FrontRun.WIDTH, shape.getTop(x) - TOP, 0, TOP_ROWS);
        }
        run.end();
        final int last = getFront(0.0) - FOOT_BEHIND;
        pen.take(pieces.get(FrontPart.BALL), time);
        final int row = FrontTuning.TROUGH - BALL_LOW;
        pen.lay(last - BALL, row);
        final FrontPiece foot = pieces.get(FrontPart.FOAM_FOOT);
        run.start(foot, time, way);
        for (int x = 0; x < last; x += FrontRun.WIDTH)
        {
            run.add(x, FrontRun.WIDTH, shape.getLow(x) + FOOT - FOOT_UNDER, FOOT, foot.sheet().getCellHeight() - FOOT);
        }
        run.end();
    }

    /**
     * Draw a ball of foam over the legs of a surfer that ends in the foam.
     * 
     * @param time The time, in seconds.
     * @param row The row of the board, in pixels.
     */
    void renderOver(double time, double row)
    {
        pen.take(pieces.get(FrontPart.BALL), time);
        pen.lay(FrontTuning.SURFER - BALL, Math.rint(row) - BALL_OVER);
    }

    /**
     * Draw some rows of the wall of foam: the edge, that stays with the surfer, then the foam that goes by behind it.
     * The seam between both changes from row to row, or it would show.
     * 
     * @param front The column of the edge there, in pixels.
     * @param y The first row, in pixels.
     * @param time The time, in seconds.
     * @param way The way of the surfer along the wave, in pixels.
     */
    private void renderRow(int front, int y, double time, int way)
    {
        final FrontPiece body = pieces.get(FrontPart.FOAM_BODY);
        final int width = body.sheet().getCellWidth();
        final int row = Math.floorMod(y - FrontTuning.TROUGH, body.sheet().getCellHeight());
        final int seam = row / ROWS * SEAM_MIX % SEAMS * SEAM;
        int hidden = 0;
        while (hidden < front + EDGE && shape.getTop(hidden) + HIDDEN > y)
        {
            hidden += ROWS;
        }
        final int left = front - EDGE;
        final int middle = Math.max(hidden, left + seam);
        run.start(body, time, way);
        run.add(hidden, Math.max(0, middle - hidden), y, row, ROWS);
        run.end();
        pen.take(pieces.get(FrontPart.FOAM_EDGE), time);
        pen.lay(middle - left, row, width - middle + left, ROWS, middle, y);
    }
}
