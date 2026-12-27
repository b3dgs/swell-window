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

import com.b3dgs.lionengine.Values;
import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.Argb;
import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.wind.WindBreeze;
import com.b3dgs.swellwindow.wind.WindGrid;

/**
 * The sky of the lookout, down to the horizon: clear or in the rain, the sun with its glow when it is low, and the
 * clouds of the slot, that go with the wind.
 */
final class LookoutSky
{
    /** Rows of a sky. */
    private static final int ROWS = LookoutTuning.HORIZON;
    /** Rank of the glow in the image, after the two skies. */
    private static final int GLOW = 2;
    /** Width of a cloud, in pixels. */
    private static final int CLOUD_WIDTH = 160;
    /** Height of a cloud, in pixels. */
    private static final int CLOUD_HEIGHT = 40;
    /** Kinds of clouds in a row of their image. */
    private static final int CLOUD_COLUMNS = 2;
    /** Kinds of clouds. */
    private static final int KINDS = 6;
    /** Fewest clouds of a clear sky. */
    private static final int LEAST = 3;
    /** More clouds a clear sky may have. */
    private static final int MORE = 4;
    /** Clouds the strongest rain brings. */
    private static final int RAIN = 5;
    /** Way after which a cloud comes back, in pixels. */
    private static final int ROUND = LookoutTuning.WIDTH + CLOUD_WIDTH;
    /** Pixels a cloud goes in a second for a knot of wind. */
    private static final double DRIFT_SPEED = 0.06;
    /** Row of the foot of the highest cloud, in pixels. */
    private static final int HIGHEST = 16;
    /** Color of the clouds of the rain. */
    private static final int GRAY = 0x9FB0BC;
    /** Color of the other clouds. */
    private static final int WHITE = 0xFFFFFF;
    /** How fast the sky is covered as the rain grows. */
    private static final double COVER = 3.0;
    /** Rows between the horizon and the lowest cloud, in pixels. */
    private static final double LOWEST = 3.0;
    /** Height of the sun under which the glow comes, in degrees. */
    private static final double GLOW_HIGH = 16.0;
    /** Height of the sun at which the glow is whole, in degrees. */
    private static final double GLOW_WHOLE = 5.0;
    /** Height of the sun at which the glow is gone, in degrees. */
    private static final double GLOW_GONE = -9.0;
    /** Height of the sun under which it is yellow, then orange, in degrees. */
    private static final double LOW = 8.0;
    /** Height of the sun under which it is orange, in degrees. */
    private static final double SET = 3.0;

    /** The images. */
    private final LookoutPictures pictures;
    /** The way of the clouds, in pixels. */
    private double drift;

    /**
     * Create the drawing.
     * 
     * @param pictures The images.
     */
    LookoutSky(LookoutPictures pictures)
    {
        super();
        this.pictures = pictures;
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param breeze The wind.
     */
    void update(double stepSeconds, WindBreeze breeze)
    {
        drift += breeze.getRight() * breeze.getSpeed() * DRIFT_SPEED * stepSeconds;
    }

    /**
     * Draw a sky.
     * 
     * @param commands The frame to fill.
     * @param rank Its rank in the image.
     * @param column The column of its left.
     * @param alpha The opacity, from 0 to 1.
     */
    private void lay(CommandBuffer commands, int rank, int column, double alpha)
    {
        if (alpha > 0.0)
        {
            final Image image = pictures.get(LookoutPart.SKY);
            commands.add(image.getTexture(),
                         image.getTextureX(),
                         image.getTextureY() + rank * ROWS,
                         LookoutTuning.WIDTH,
                         ROWS)
                    .position((float) column, 0.0F)
                    .alpha((float) alpha);
        }
    }

    /**
     * Draw the sky.
     * 
     * @param commands The frame to fill.
     * @param things What draws the sun.
     * @param star The sun.
     * @param rain The strength of the rain, from 0 to 1.
     * @param shown How much of the light of the sun comes through the air, from 0 to 1.
     * @param seed What the clouds of the slot are drawn from.
     */
    void render(CommandBuffer commands, LookoutThings things, LookoutSun star, double rain, double shown, long seed)
    {
        lay(commands, 0, 0, 1.0);
        final double cover = getCover(rain);
        lay(commands, 1, 0, cover);
        final int count = LEAST + (int) (WindGrid.draw(seed, 0) * MORE) + (int) (rain * RAIN);
        for (int rank = 0; rank < count; rank++)
        {
            renderCloud(commands, Randomness.mix(seed + rank), cover);
        }
        // a cloud before the sun would cut it: the light goes through
        final double altitude = star.getAltitude();
        final double rising = (GLOW_HIGH - altitude) / (GLOW_HIGH - GLOW_WHOLE);
        final double falling = (altitude - GLOW_GONE) / (0.0 - GLOW_GONE);
        final double light = Curve.clamp(Math.min(rising, falling), 0.0, 1.0) * shown;
        lay(commands, GLOW, (int) Math.round(star.getColumn()) - LookoutTuning.WIDTH / 2, light);
        if (shown > 0.0)
        {
            final Animation disc = things.find(getDisc(altitude));
            // a disc is drawn by its foot: its middle is where the sun is
            things.draw(disc, 0.0, star.getColumn(), star.getRow() + LookoutTuning.SUN_RADIUS, shown);
        }
    }

    /**
     * Get how much the rain covers the sky.
     * 
     * @param rain The strength of the rain, from 0 to 1.
     * @return The part, from 0 to 1.
     */
    static double getCover(double rain)
    {
        return Math.min(1.0, COVER * rain);
    }

    /**
     * Get the name of the sun at a height.
     * 
     * @param altitude The height, in degrees.
     * @return The name of the thing.
     */
    private static String getDisc(double altitude)
    {
        final String name;
        if (altitude > LOW)
        {
            name = "sun-high";
        }
        else if (altitude > SET)
        {
            name = "sun-low";
        }
        else
        {
            name = "sun-set";
        }
        return name;
    }

    /**
     * Draw a cloud: the closer to the horizon, the smaller and the slower.
     * 
     * @param commands The frame to fill.
     * @param drawn The random number of the cloud.
     * @param cover How much the rain covers the sky, from 0 to 1.
     */
    private void renderCloud(CommandBuffer commands, long drawn, double cover)
    {
        final Image image = pictures.get(LookoutPart.CLOUDS);
        final double low = WindGrid.draw(drawn, 0);
        final int kind = Math.min(KINDS - 1, (int) ((low + (WindGrid.draw(drawn, 1) - 1.0 / 2.0) / 2.0) * KINDS));
        final int cloud = Math.max(0, kind);
        final double way = WindGrid.draw(drawn, 2) * ROUND + drift * (1.0 - low / 2.0);
        final int column = Math.floorMod((int) Math.round(way), ROUND) - CLOUD_WIDTH;
        final int row = (int) Math.round(Values.lerp(HIGHEST, ROWS - LOWEST, low)) - CLOUD_HEIGHT;
        commands.add(image.getTexture(),
                     image.getTextureX() + cloud % CLOUD_COLUMNS * CLOUD_WIDTH,
                     image.getTextureY() + cloud / CLOUD_COLUMNS * CLOUD_HEIGHT,
                     CLOUD_WIDTH,
                     CLOUD_HEIGHT)
                .position((float) column, (float) row)
                .tint(Argb.mix(WHITE, GRAY, cover) | Argb.OPAQUE);
    }
}
