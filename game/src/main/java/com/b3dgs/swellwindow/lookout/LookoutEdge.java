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
package com.b3dgs.swellwindow.lookout;

import com.b3dgs.lionengine.render.CommandBuffer;

/**
 * The thin foam along the edge of the water, where the tide has it, that comes and goes.
 */
final class LookoutEdge
{
    /** Columns of the image, that joins itself. */
    private static final int REPEAT = 128;
    /** First row of the edge in the image. */
    private static final int TOP = 48;
    /** Rows of a frame. */
    private static final int ROWS = 4;
    /** Frames. */
    private static final int FRAMES = 4;
    /** Frames in a second. */
    private static final double SPEED = 2.5;
    /** Row of the edge in a frame. */
    private static final int LINE = 2;

    /** The images. */
    private final LookoutPictures pictures;
    /** The eye. */
    private final LookoutEye eye;
    /** What tells the edge of the water. */
    private final LookoutGround ground;
    /** The columns laid at once. */
    private final LookoutRun run = new LookoutRun();

    /**
     * Create the drawing.
     * 
     * @param pictures The images.
     * @param eye The eye.
     * @param ground What tells the edge of the water.
     */
    LookoutEdge(LookoutPictures pictures, LookoutEye eye, LookoutGround ground)
    {
        super();
        this.pictures = pictures;
        this.eye = eye;
        this.ground = ground;
    }

    /**
     * Get the distance of the edge from the shoreline in a column.
     * 
     * @param column The rank of the column in the picture.
     * @param close A distance close to it, in meters.
     * @return The distance, in meters.
     */
    private double getPlace(int column, double close)
    {
        final double middle = (column + 1.0 / 2.0) * LookoutRun.STEP;
        return ground.getEdge(eye.toX(middle, ground.getEdge(eye.toX(middle, close))));
    }

    /**
     * Draw the edge.
     * 
     * @param commands The frame to fill.
     * @param time The time in the picture, in seconds.
     * @param side The way of the eye along the coast since it looks, in meters.
     */
    void render(CommandBuffer commands, double time, double side)
    {
        run.start(commands, pictures.get(LookoutPart.EDGE));
        final int frame = Math.floorMod((int) (time * SPEED), FRAMES);
        double place = 0.0;
        for (int column = 0; column < LookoutLine.COLUMNS; column++)
        {
            place = getPlace(column, place);
            final int way = (int) Math.round(side * eye.getScale(0.0));
            run.add(column,
                    Math.floorMod(column * LookoutRun.STEP + way, REPEAT) / LookoutRun.STEP * LookoutRun.STEP,
                    TOP + frame * ROWS,
                    ROWS,
                    (int) Math.round(eye.toRow(place)) - LINE,
                    1.0);
        }
        run.end();
    }
}
