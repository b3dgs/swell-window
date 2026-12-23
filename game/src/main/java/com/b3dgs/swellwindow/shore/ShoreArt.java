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
package com.b3dgs.swellwindow.shore;

import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.resources.ResourceKey;

/**
 * The parts the limits of the beach are painted with, from {@code tiles/limits.png} and {@code sprites/shore.png},
 * whose layouts are in their generator: the grains of the passages, the foot of the dune and the edge of the water.
 */
final class ShoreArt
{
    /** Frames of the edge of the water. */
    static final int LACE_FRAMES = 6;
    /** Rows of a frame of the edge of the water. */
    static final int LACE_ROWS = 16;
    /** Row of the waterline in the edge of the water. */
    static final int LACE_LINE = 10;
    /** First row of the grain of the water. */
    static final int WATER_GRAIN = 0;
    /** First row of the grain of the sand. */
    static final int SAND_GRAIN = 64;
    /** Rows of the foot of the dune. */
    static final int FOOT_ROWS = 16;
    /** Row of the foot in the foot of the dune. */
    static final int FOOT_LINE = 8;

    /** The sheet of the limits. */
    private static final ResourceKey LIMITS_KEY = new ResourceKey("tiles/limits.png");
    /** The sheet of the edge of the water. */
    private static final ResourceKey LACE_KEY = new ResourceKey("sprites/shore.png");
    /** Rows of a grain. */
    private static final int GRAIN_ROWS = 64;
    /** First row of the foot of the dune. */
    private static final int FOOT = 128;
    /** The values of a component of a color. */
    private static final int VALUES = 256;
    /** An opaque component of a color. */
    private static final int OPAQUE = 255;

    /** The colors of the limits, by rows. */
    private final int[] limits;
    /** The width of the limits. */
    private final int limitsWidth;
    /** The colors of the edge of the water, by rows. */
    private final int[] lace;
    /** The width of the edge of the water. */
    private final int laceWidth;

    /**
     * Load the parts. Their images are released at once: only their colors are kept.
     * 
     * @param images The images of the game.
     */
    ShoreArt(ImageCache images)
    {
        super();
        final Image parts = images.load(LIMITS_KEY);
        limits = parts.copyToBuffer().copyPixels();
        limitsWidth = parts.getWidth();
        parts.release();
        final Image strip = images.load(LACE_KEY);
        lace = strip.copyToBuffer().copyPixels();
        laceWidth = strip.getWidth();
        strip.release();
    }

    /**
     * Get how opaque a terrain is at a pixel of its passage to another one. The passage goes through a few steps, each
     * with the grain, so it is soft without any band.
     * 
     * @param grain The first row of the grain.
     * @param x The column of the beach, in pixels.
     * @param y The row of the beach, in pixels.
     * @param part The part of the ground the terrain covers there, from 0 to 1.
     * @param steps The steps from nothing to the whole terrain.
     * @return The opacity, from 0 to 255.
     */
    int cover(int grain, int x, int y, double part, int steps)
    {
        final int row = grain + Math.floorMod(y, GRAIN_ROWS);
        final int gray = limits[row * limitsWidth + Math.floorMod(x, limitsWidth)] & OPAQUE;
        final int step = (int) (part * steps + gray / (double) VALUES);
        return OPAQUE * Math.min(steps, step) / steps;
    }

    /**
     * Get a pixel of the foot of the dune.
     * 
     * @param x The column of the beach, in pixels.
     * @param row The row, from 0 on the side of the sand to {@link #FOOT_ROWS}.
     * @return The color, 0 for nothing.
     */
    int getFoot(int x, int row)
    {
        return limits[(FOOT + row) * limitsWidth + Math.floorMod(x, limitsWidth)];
    }

    /**
     * Get a pixel of the edge of the water.
     * 
     * @param x The column of the beach, in pixels.
     * @param row The row, from 0 on the side of the water to {@link #LACE_ROWS}.
     * @param frame The frame.
     * @return The color.
     */
    int getLace(int x, int row, int frame)
    {
        return lace[(frame * LACE_ROWS + row) * laceWidth + Math.floorMod(x, laceWidth)];
    }
}
