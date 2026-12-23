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
 * Draws what is far behind the wave: the sky, the clouds, that go with the wind, and the sea to the horizon.
 */
final class FrontBack
{
    /** The clouds. */
    private static final FrontPart[] CLOUDS =
    {
        FrontPart.CLOUD_2, FrontPart.CLOUD_4, FrontPart.CLOUD_1, FrontPart.CLOUD_3
    };
    /** The columns of the clouds at the start of a ride. */
    private static final int[] COLUMNS =
    {
        20, 270, 470, 690
    };
    /** The rows of the clouds. */
    private static final int[] ROWS =
    {
        56, 24, 70, 40
    };
    /** Way after which a cloud comes back, in pixels: the picture, then a cloud. */
    private static final int ROUND = 896;
    /** First row of the sea that is laid again under it. */
    private static final int DEEP = 32;

    /** The images. */
    private final FrontPieces pieces;
    /** What lays them. */
    private final FrontPen pen;
    /** The columns laid at once. */
    private final FrontRun run;

    /**
     * Create the drawing.
     * 
     * @param pieces The images.
     * @param pen What lays them.
     */
    FrontBack(FrontPieces pieces, FrontPen pen)
    {
        super();
        this.pieces = pieces;
        this.pen = pen;
        run = new FrontRun(pen);
    }

    /**
     * Draw the sky and the sea.
     * 
     * @param time The time, in seconds.
     * @param scroll The way of the surfer along the wave, in pixels.
     * @param drift The way of the clouds with the wind, in pixels, positive the way of the surfer.
     */
    void render(double time, double scroll, double drift)
    {
        final FrontPiece high = pieces.get(FrontPart.SKY_HIGH);
        final int size = high.sheet().getCellHeight();
        for (int y = FrontTuning.HORIZON - 2 * size; y + size > -FrontTuning.AIR_DOWN; y -= size)
        {
            fill(high, time, 0, y, 0);
        }
        fill(pieces.get(FrontPart.SKY_LOW), time, 0, FrontTuning.HORIZON - size, 0);
        for (int index = 0; index < CLOUDS.length; index++)
        {
            final double way = COLUMNS[index] - scroll * FrontTuning.FAR_CLOUDS + drift;
            pen.take(pieces.get(CLOUDS[index]), time);
            pen.lay((int) Math.floorMod(Math.round(way), (long) ROUND) - (ROUND - FrontTuning.WIDTH), ROWS[index]);
        }
        final FrontPiece sea = pieces.get(FrontPart.SEA);
        final int way = (int) Math.round(scroll * FrontTuning.FAR_SEA);
        fill(sea, time, way, FrontTuning.HORIZON, 0);
        fill(sea, time, way, FrontTuning.HORIZON + size, DEEP);
    }

    /**
     * Draw the light of the sky over the whole picture.
     */
    void renderMist()
    {
        final FrontPiece sky = pieces.get(FrontPart.SKY_HIGH);
        for (int y = 0; y < FrontTuning.HEIGHT; y += sky.sheet().getCellHeight())
        {
            fill(sky, 0.0, 0, y, 0);
        }
    }

    /**
     * Lay a piece across the whole picture.
     * 
     * @param piece The piece.
     * @param time The time of its animation, in seconds.
     * @param way The way of the piece, in pixels.
     * @param y The row.
     * @param top The first row of the cell.
     */
    private void fill(FrontPiece piece, double time, int way, int y, int top)
    {
        run.start(piece, time, way);
        run.add(0, FrontTuning.WIDTH, y, top, piece.sheet().getCellHeight() - top);
        run.end();
    }
}
