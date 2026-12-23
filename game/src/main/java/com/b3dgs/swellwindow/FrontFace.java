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
package com.b3dgs.swellwindow;

/**
 * Draws the face of the wave: the wall of water from the lip to the trough with its shade, the flat water in front, and
 * the lip.
 */
final class FrontFace
{
    /** Part of the face under the shade. */
    private static final double SHADE = 0.55;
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
     */
    void render(double time, double scroll)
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

        final FrontPiece shade = pieces.get(FrontPart.SHADE);
        final int most = shade.sheet().getCellHeight();
        run.start(shade, time, way);
        for (int x = 0; x < FrontTuning.WIDTH; x += FrontRun.WIDTH)
        {
            final int low = shape.getLow(x);
            // by steps of a few rows, so the neighbor columns are laid at once
            final int rows = Math.min(most, (int) Math.round((low - shape.getTop(x)) * SHADE) / 4 * 4);
            run.add(x, FrontRun.WIDTH, low - rows, most - rows, rows);
        }
        run.end();
        final int flat = (int) Math.round(scroll);
        renderFlat(pieces.get(FrontPart.TROUGH), time, flat, 0);
        renderFlat(pieces.get(FrontPart.FLAT), time, flat, most);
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
     * Draw the water in front of the wave.
     * 
     * @param piece The piece.
     * @param time The time, in seconds.
     * @param way The way of its water, in pixels.
     * @param away The rows from the trough to its first one.
     */
    private void renderFlat(FrontPiece piece, double time, int way, int away)
    {
        run.start(piece, time, way);
        for (int x = 0; x < FrontTuning.WIDTH; x += FrontRun.WIDTH)
        {
            run.add(x, FrontRun.WIDTH, shape.getLow(x) + away, 0, piece.sheet().getCellHeight());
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
