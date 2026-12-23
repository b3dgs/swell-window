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

import com.b3dgs.swellwindow.common.Curve;

/**
 * Draws the tube around the surfer: its inside under it, and the lip that falls over it. Both come out of the foam when
 * it opens, and go back in it.
 */
final class FrontTube
{
    /** Columns of a cell for some rows of the face: the edge of the foam is on the column of three parts of eight. */
    private static final int PART = 8;
    /** Parts of the face from the first column of a cell to the edge of the foam. */
    private static final int EDGE_PARTS = 3;
    /** Rows of the splash of the lip under the trough, in pixels. */
    private static final int SPLASH = 8;
    /** Way of the ball of foam behind the surfer, in pixels. */
    private static final int BALL = 66;
    /** Middle of the ball of foam in its cell. */
    private static final int BALL_MIDDLE = 48;
    /** Row of the ball of foam in its cell at the board. */
    private static final int BALL_LOW = 52;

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
    FrontTube(FrontPieces pieces, FrontPen pen, FrontShape shape)
    {
        super();
        this.pieces = pieces;
        this.pen = pen;
        this.shape = shape;
        run = new FrontRun(pen);
    }

    /**
     * Draw the inside of the tube.
     * 
     * @param time The time, in seconds.
     */
    void renderBack(double time)
    {
        if (shape.getTube() > 0.0)
        {
            render(pieces.getBack(FrontWave.getTubeRank(shape.getWall())), time, true);
        }
    }

    /**
     * Draw the lip that falls in front of the surfer.
     * 
     * @param time The time, in seconds.
     */
    void renderCurtain(double time)
    {
        if (shape.getTube() > 0.0)
        {
            render(pieces.getCurtain(FrontWave.getTubeRank(shape.getWall())), time, false);
        }
    }

    /**
     * Draw a layer of the tube, by columns that follow the lip.
     * 
     * @param piece The layer.
     * @param time The time, in seconds.
     * @param back <code>true</code> for the inside, that stops at the trough.
     */
    private void render(FrontPiece piece, double time, boolean back)
    {
        final int wall = FrontTuning.TUBE_WALLS.get(FrontWave.getTubeRank(shape.getWall())).intValue();
        final int width = piece.sheet().getCellWidth();
        final int height = piece.sheet().getCellHeight();
        final int edge = shape.getEdge();
        final int first = edge - wall / PART * EDGE_PARTS - (int) Math.round((1.0 - shape.getTube()) * wall);
        final int low = back ? FrontTuning.TROUGH : FrontTuning.TROUGH + SPLASH;
        run.start(piece, time, -first);
        for (int x = first; x < first + width; x += FrontRun.WIDTH)
        {
            // straight over the foam once open, before it the layers come out from under the top of the foam
            final double lip = Curve.mix(shape.getTop(x), shape.getTop(Math.max(x, edge)), shape.getTube());
            final int top = (int) Math.round(lip) - FrontFace.LIP;
            run.add(x, FrontRun.WIDTH, top, 0, Math.min(height, low - top));
        }
        run.end();
    }

    /**
     * Draw the ball of foam that runs after the surfer in the tube.
     * 
     * @param time The time, in seconds.
     * @param row The row of the board, in pixels.
     */
    void renderBall(double time, double row)
    {
        if (shape.getTube() > 0.0)
        {
            final int away = (int) Math.round(BALL * (2.0 - shape.getTube()));
            pen.take(pieces.get(FrontPart.BALL), time);
            pen.setAlpha(shape.getTube());
            pen.lay(FrontTuning.SURFER - away - BALL_MIDDLE, Math.rint(row) - BALL_LOW);
            pen.setAlpha(1.0);
        }
    }
}
