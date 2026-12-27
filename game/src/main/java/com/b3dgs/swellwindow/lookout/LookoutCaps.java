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

import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.wind.WindBreeze;
import com.b3dgs.swellwindow.wind.WindGrid;

/**
 * The white caps a wind from the ocean raises on the open sea: each one opens, runs a little toward the land and is
 * gone, then another one comes elsewhere.
 */
final class LookoutCaps
{
    /** Caps of the strongest wind. */
    private static final int MOST = 110;
    /** Time a cap lasts, in seconds. */
    private static final double SECONDS = 1.7;
    /** Row of the farthest caps, in pixels under the horizon. */
    private static final int TOP = 9;
    /** Way of a cap over the coast each side of the picture, in pixels. */
    private static final int MARGIN = 60;
    /** Length of a cap, in meters. */
    private static final double LENGTH = 7.0;
    /** Way of a cap toward the land, in meters. */
    private static final double RUN = 7.0;
    /** Way from the edge of the water under which there is none, in meters. */
    private static final double SHORE = 40.0;
    /** Longest cap, in pixels. */
    private static final int WIDEST = 12;
    /** Column of the foam in the image of the waves. */
    private static final int FOAM_X = 384;
    /** Row of a low foam in it, its foot. */
    private static final int FOAM_Y = 50;

    /** The images. */
    private final LookoutPictures pictures;
    /** The eye. */
    private final LookoutEye eye;
    /** What tells the edge of the water. */
    private final LookoutGround ground;

    /**
     * Create the drawing.
     * 
     * @param pictures The images.
     * @param eye The eye.
     * @param ground What tells the edge of the water.
     */
    LookoutCaps(LookoutPictures pictures, LookoutEye eye, LookoutGround ground)
    {
        super();
        this.pictures = pictures;
        this.eye = eye;
        this.ground = ground;
    }

    /**
     * Draw the caps.
     * 
     * @param commands The frame to fill.
     * @param breeze The wind.
     * @param time The time in the picture, in seconds.
     */
    void render(CommandBuffer commands, WindBreeze breeze, double time)
    {
        final int count = (int) Math.round(breeze.getCaps() * MOST);
        for (int rank = 0; rank < count; rank++)
        {
            final double life = time / SECONDS + rank * 0.618;
            final long round = (long) Math.floor(life);
            render(commands, Randomness.mix(rank + MOST * round), life - round);
        }
    }

    /**
     * Draw a cap.
     * 
     * @param commands The frame to fill.
     * @param drawn Its random number.
     * @param way The part of its life, from 0 to 1.
     */
    private void render(CommandBuffer commands, long drawn, double way)
    {
        final double part = WindGrid.draw(drawn, 0);
        final double reach = WindGrid.draw(drawn, 1);
        final double row = Curve.mix(TOP, LookoutTuning.HEIGHT - LookoutTuning.HORIZON - 1.0, part * Math.sqrt(part));
        final double place = LookoutEye.toPlace(LookoutTuning.HORIZON + row);
        final double column = Curve.mix(-MARGIN, LookoutTuning.WIDTH + (double) MARGIN, reach);
        // a cap stays on its water while the eye goes along the coast
        final double x = ground.getMiddle() + (column - LookoutTuning.WIDTH / 2.0) / eye.getScale(place);
        final double now = place - way * RUN;
        if (place > ground.getEdge(x) + SHORE)
        {
            final double open = 4.0 * way * (1.0 - way);
            final int width = (int) Math.min(WIDEST, Math.round(LENGTH * eye.getScale(place) * open));
            final int height = row > 2 * MARGIN ? 2 : 1;
            if (width > 0)
            {
                final Image image = pictures.get(LookoutPart.WAVES);
                commands.add(image.getTexture(),
                             image.getTextureX() + FOAM_X,
                             image.getTextureY() + FOAM_Y,
                             width,
                             height)
                        .position((float) Math.rint(eye.toColumn(x, now) - width / 2.0),
                                  (float) Math.rint(eye.toRow(now)));
            }
        }
    }
}
