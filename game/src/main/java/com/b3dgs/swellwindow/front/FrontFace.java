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

/**
 * Draws the face of the wave: the wall of water from the lip to the trough with its shade, the flat water in front, and
 * the lip.
 */
final class FrontFace
{
    /** Part of the face under the shade. */
    private static final double SHADE = 0.55;
    /** First row of the shade in its cells: its crests. */
    private static final int SHADE_TOP = 14;
    /** Row of the darkest part of the shade in its cells. */
    private static final int SHADE_DARK = 42;
    /** Rows of the cells of the shade. */
    private static final int SHADE_ROWS = 64;
    /** Part of a low shade that is of the darkest. */
    private static final double SHADE_LOW = 0.4;
    /** Highest row of the foot of the wave. */
    private static final int FOOT = FrontTuning.TROUGH - (int) FrontTuning.TROUGH_RISE;
    /** Rows from the trough to the water farther in front. */
    private static final int FLAT = 64;
    /** Row of the lip in its cells. */
    static final int LIP = 16;
    /** Way of the lip from the edge of the foam, in pixels. */
    private static final int LIP_START = 6;
    /** Width the lip that falls gains when a section is about to close, in pixels. */
    private static final double LIP_CLOSING = 160.0;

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
    FrontFace(FrontPieces pieces, FrontPen pen, FrontShape shape)
    {
        super();
        this.pieces = pieces;
        this.pen = pen;
        this.shape = shape;
        run = new FrontRun(pen);
    }

    /**
     * Draw the wall, its shade and the flat water.
     * 
     * @param time The time, in seconds.
     * @param scroll The way of the surfer along the wave, in pixels.
     * @param shaded <code>true</code> with the dark waves of the foot of a face, <code>false</code> for a smooth one.
     */
    void render(double time, double scroll, boolean shaded)
    {
        final int way = getWay(time, scroll);
        final double part = shape.getKindPart();
        if (part < 1.0)
        {
            renderWall(shape.getLastKind(), way);
        }
        pen.setAlpha(part);
        renderWall(shape.getKind(), way);
        pen.setAlpha(1.0);

        if (shaded)
        {
            renderShade(time, way, false);
            renderShade(time, way, true);
        }
        final int flat = (int) Math.round(scroll);
        renderFlat(pieces.get(FrontPart.TROUGH), time, flat, FOOT);
        renderFlat(pieces.get(FrontPart.FLAT), time, flat, FOOT + FLAT);
    }

    /**
     * Draw a part of the shade at the foot of the wave: its crests, or its darkest part under them. On a low face both
     * are cut at their bottom and at their top, so the crests always show.
     * 
     * @param time The time, in seconds.
     * @param way The way of its water, in pixels.
     * @param dark <code>true</code> for the darkest part.
     */
    private void renderShade(double time, int way, boolean dark)
    {
        run.start(pieces.get(FrontPart.SHADE), time, way);
        for (int x = 0; x < FrontTuning.WIDTH; x += FrontRun.WIDTH)
        {
            final int low = shape.getLow(x);
            final int rows = Math.min(SHADE_ROWS - SHADE_TOP, (int) Math.round((low - shape.getTop(x)) * SHADE));
            final int under = Math.min(SHADE_ROWS - SHADE_DARK, (int) Math.round(rows * SHADE_LOW));
            if (dark)
            {
                run.add(x, FrontRun.WIDTH, low - under, SHADE_ROWS - under, under);
            }
            else
            {
                run.add(x, FrontRun.WIDTH, low - rows, SHADE_TOP, rows - under);
            }
        }
        run.end();
    }

    /**
     * Get the way of the water of the wall, that is drawn up while it goes by.
     * 
     * @param time The time, in seconds.
     * @param scroll The way of the surfer along the wave, in pixels.
     * @return The way, in pixels.
     */
    private static int getWay(double time, double scroll)
    {
        return (int) Math.round(scroll + time * FrontTuning.RISE_SPEED);
    }

    /**
     * Draw the wall, from the lip to the trough.
     * 
     * @param kind The kind of the face.
     * @param way The way of its water, in pixels.
     */
    private void renderWall(FrontKind kind, int way)
    {
        run.start(pieces.get(kind.getFace()), 0.0, way);
        for (int x = 0; x < FrontTuning.WIDTH; x += FrontRun.WIDTH)
        {
            final int top = shape.getTop(x);
            run.add(x, FrontRun.WIDTH, top, 0, shape.getLow(x) - top);
        }
        run.end();
    }

    /**
     * Draw the water in front of the wave. It stays at its row, whatever the foot of the wave does, that only hides
     * more or less of its first rows: laid from the foot, its rows would step with it.
     * 
     * @param piece The water.
     * @param time The time, in seconds.
     * @param way The way of the water along the wave, in pixels.
     * @param row The row of the picture where it starts.
     */
    private void renderFlat(FrontPiece piece, double time, int way, int row)
    {
        run.start(piece, time, way);
        for (int x = 0; x < FrontTuning.WIDTH; x += FrontRun.WIDTH)
        {
            final int hidden = Math.max(0, shape.getLow(x) - row);
            run.add(x, FrontRun.WIDTH, row + hidden, hidden, piece.sheet().getCellHeight() - hidden);
        }
        run.end();
    }

    /**
     * Draw the lip between the foams, from the one on the left of the side seen: it falls close to the foam, then it
     * holds. The lip that falls beside the other foam is left to it.
     * 
     * @param time The time, in seconds.
     * @param scroll The way of the surfer along the wave, in pixels.
     */
    void renderLip(double time, double scroll)
    {
        final double part = shape.getKindPart();
        if (part < 1.0)
        {
            pen.setAlpha(1.0 - part);
            renderLip(shape.getLastKind(), time, scroll);
        }
        pen.setAlpha(part);
        renderLip(shape.getKind(), time, scroll);
        pen.setAlpha(1.0);
    }

    /**
     * Draw the lip of a kind of face.
     * 
     * @param kind The kind of the face.
     * @param time The time, in seconds.
     * @param scroll The way of the surfer along the wave, in pixels.
     */
    private void renderLip(FrontKind kind, double time, double scroll)
    {
        final int start = shape.getEdge() + LIP_START;
        final FrontPiece end = pieces.get(kind.getLipEnd());
        final int width = end.sheet().getCellWidth();
        final int falls = start + kind.getLipWidth() + (int) Math.round(LIP_CLOSING * shape.getClosing());
        final int holds = falls + width;
        final int other = shape.getEdgeAhead() - LIP_START;
        final int middle = (start + other) / 2;
        final int last = pen.isTurned() ? Math.min(middle, holds) : Math.max(middle, start + other - holds);
        renderLip(pieces.get(kind.getLip()), time, -falls, start, Math.min(last, falls));
        renderLip(end, time, -falls, falls, Math.min(last, holds));
        renderLip(pieces.get(FrontPart.LIP_CREST),
                  time,
                  getWay(time, scroll),
                  Math.max(0, holds),
                  Math.min(FrontTuning.WIDTH, last));
    }

    /**
     * Draw a piece of the lip.
     * 
     * @param piece The piece.
     * @param time The time, in seconds.
     * @param way The way of its water, in pixels.
     * @param from The first column, in pixels.
     * @param to The column after the last one, in pixels.
     */
    private void renderLip(FrontPiece piece, double time, int way, int from, int to)
    {
        run.start(piece, time, way);
        for (int x = Math.max(from, -FrontRun.WIDTH); x < to; x += FrontRun.WIDTH)
        {
            run.add(x, Math.min(FrontRun.WIDTH, to - x), shape.getTop(x) - LIP, 0, piece.sheet().getCellHeight());
        }
        run.end();
    }
}
