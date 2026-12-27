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
import com.b3dgs.swellwindow.wind.WindBreeze;

/**
 * The open sea of the lookout: the deep water down from the horizon, the ripples of the wind on it, and the sun on it.
 */
final class LookoutSea
{
    /** Columns of the images, that join themselves. */
    private static final int REPEAT = 320;
    /** Rows under the horizon. */
    private static final int ROWS = LookoutTuning.HEIGHT - LookoutTuning.HORIZON;
    /** Frames of the ripples and of the sun. */
    private static final int FRAMES = 4;
    /** Frames of the ripples in a second. */
    private static final double RIPPLE_SPEED = 3.0;
    /** Frames of the sun in a second. */
    private static final double SUN_SPEED = 5.0;
    /** Kinds of ripples, from a smooth sea to a strong wind. */
    private static final int WINDS = 3;
    /** How much rougher the water is under a wind from the ocean than under one from the land. */
    private static final double SMOOTH = 0.45;
    /** Rows of the sun laid at once. */
    private static final int BAND = 4;
    /** How far from its mirror the sun lights the water, in degrees: over it, then under it toward the eye. */
    private static final double SPREAD = 11.0;
    /** The least the sun lights the water between the horizon and its mirror. */
    private static final double PATH = 0.85;

    /** Height of the sun over which there is no light between its mirror and the horizon, in degrees. */
    private static final double HIGH = 33.0;
    /** The least light drawn. */
    private static final double DIM = 1.0 / 16;

    /** The images. */
    private final LookoutPictures pictures;
    /** The rows of the water. */
    private final LookoutRows lines = new LookoutRows(LookoutTuning.HORIZON, ROWS);

    /**
     * Create the drawing.
     * 
     * @param pictures The images.
     */
    LookoutSea(LookoutPictures pictures)
    {
        super();
        this.pictures = pictures;
    }

    /**
     * Follow the eye.
     * 
     * @param side The way of the eye along the coast since it looks, in meters.
     */
    void look(double side)
    {
        lines.look(side, 0, REPEAT);
    }

    /**
     * Lay some rows of the sea across the picture.
     * 
     * @param commands The frame to fill.
     * @param image The image.
     * @param x The first column of the image.
     * @param y The first row of the image.
     * @param alpha The opacity, from 0 to 1.
     */
    private void lay(CommandBuffer commands, Image image, int x, int y, double alpha)
    {
        lines.lay(commands, image.getTexture(), image.getTextureX() + x, image.getTextureY() + y, REPEAT, alpha);
    }

    /**
     * Draw the deep water.
     * 
     * @param commands The frame to fill.
     */
    void renderDeep(CommandBuffer commands)
    {
        lay(commands, pictures.get(LookoutPart.GROUND), 0, 0, 1.0);
    }

    /**
     * Get how rough the wind makes the water.
     * 
     * @param breeze The wind.
     * @return The part, from 0 for a mirror to 1. A wind from the land leaves it smoother.
     */
    static double getRough(WindBreeze breeze)
    {
        return breeze.getStreaks() * (breeze.getDown() < 0.0 ? 1.0 + SMOOTH * breeze.getDown() : 1.0);
    }

    /**
     * Draw the ripples: those of a wind, then those of the next stronger one over them as it rises.
     * 
     * @param commands The frame to fill.
     * @param breeze The wind.
     * @param time The time in the picture, in seconds.
     */
    void renderRipples(CommandBuffer commands, WindBreeze breeze, double time)
    {
        final Image image = pictures.get(LookoutPart.WATER);
        final double strength = getRough(breeze) * (WINDS - 1);
        final int wind = Math.min(WINDS - 1, (int) strength);
        final int x = Math.floorMod((int) (time * RIPPLE_SPEED), FRAMES) * REPEAT;
        final double more = strength - wind;
        if (more < 1.0)
        {
            lay(commands, image, x, wind * ROWS, 1.0 - more);
        }
        if (more > 0.0)
        {
            lay(commands, image, x, (wind + 1) * ROWS, more);
        }
    }

    /**
     * Get how much the sun lights the water of a row: most around its mirror, as far under the horizon as the sun is
     * over it, and all the way to the horizon when it is low.
     * 
     * @param row The row under the horizon, in pixels.
     * @param altitude The height of the sun, in degrees.
     * @return The part, from 0 to 1.
     */
    static double getShine(double row, double altitude)
    {
        final double under = Math.toDegrees(StrictMath.atan(row / LookoutTuning.FOCAL));
        final double away = (under - altitude) / SPREAD;
        final double mirror = StrictMath.exp(-away * away);
        final double path = PATH * Curve.clamp(1.0 - altitude / HIGH, 0.0, 1.0);
        return under < altitude ? Math.max(mirror, path) : mirror;
    }

    /**
     * Draw the sun on the water.
     * 
     * @param commands The frame to fill.
     * @param star The sun.
     * @param time The time in the picture, in seconds.
     * @param shown How much of its light comes through the air, from 0 to 1.
     */
    void renderSun(CommandBuffer commands, LookoutSun star, double time, double shown)
    {
        final int left = (int) Math.round(star.getColumn()) - REPEAT / 2;
        if (star.getLight() * shown > 0.0 && left > -REPEAT && left < LookoutTuning.WIDTH)
        {
            final Image image = pictures.get(LookoutPart.GLITTER);
            final int x = Math.floorMod((int) (time * SUN_SPEED), FRAMES) * REPEAT;
            final double light = star.getLight() * shown;
            final double altitude = Math.max(0.0, star.getAltitude());
            for (int row = 0; row < ROWS; row += BAND)
            {
                final double alpha = getShine(row + BAND / 2.0, altitude) * light;
                if (alpha > DIM)
                {
                    final int top = LookoutTuning.HORIZON + row;
                    commands.add(image.getTexture(),
                                 image.getTextureX() + x,
                                 image.getTextureY() + row,
                                 REPEAT,
                                 BAND)
                            .position((float) left, (float) top)
                            .alpha((float) alpha);
                }
            }
        }
    }
}
