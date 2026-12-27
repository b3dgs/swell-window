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
package com.b3dgs.swellwindow.air;

import com.b3dgs.lionengine.Values;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewScale;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.front.FrontTuning;
import com.b3dgs.swellwindow.waves.WaveField;
import com.b3dgs.swellwindow.weather.AirTuning;
import com.b3dgs.swellwindow.wind.WindBreeze;
import com.b3dgs.swellwindow.wind.WindGrid;

/**
 * Draws the rain: drops that fall along the wind, each to its place on the beach, where it leaves a ring on the water
 * or a fleck on the sand. Before the ride seen from the front, they only fall.
 */
final class AirRain
{
    /** Tells the grid of the drops. */
    private static final long SALT = 0xD209L;
    /** The lean of a drop that falls straight down the picture. */
    private static final int STRAIGHT = AirSheets.DROP_LEANS / 2;
    /** Cells around the view whose drops cross it on their way. */
    private static final int MARGIN = 4;

    /** The pieces. */
    private final AirSheets sheets;
    /** The waves, that know the bed and the tide. */
    private final WaveField field;
    /** The wind. */
    private final WindBreeze breeze;
    /** The height of the beach, as high as the view without zoom, in pixels. */
    private final int beachHeight;
    /** The places of the drops, which stay where they fall. */
    private final WindGrid grid = new WindGrid(AirTuning.DROP_CELL, AirTuning.DROP_SECONDS, 0.0, SALT);
    /** The part of the picture the rain falls in before a ride seen from the front. */
    private final ViewWindow front = new ViewWindow(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT);

    /**
     * Create a painter.
     * 
     * @param sheets The pieces.
     * @param field The waves.
     * @param breeze The wind.
     * @param beachHeight The height of the beach, as high as the view without zoom, in pixels.
     */
    AirRain(AirSheets sheets, WaveField field, WindBreeze breeze, int beachHeight)
    {
        super();
        this.sheets = sheets;
        this.field = field;
        this.breeze = breeze;
        this.beachHeight = beachHeight;
        front.look(0.0, 0.0, FrontTuning.ZOOM);
    }

    /**
     * Get the share of the places with a drop.
     * 
     * @param rain The strength of the rain, from 0 to 1.
     * @return The share, from 0 to 1, 0 without any rain.
     */
    static double getShare(double rain)
    {
        // the weakest rain of the rules is not zero: its share is the least one, then it fades out with it
        final double way = Values.lerp(AirTuning.DROP_LEAST, AirTuning.DROP_MOST, rain);
        return way * Math.min(1.0, rain / AirTuning.SKY_LEAST);
    }

    /**
     * Get the lean of the drops: the wind across the picture against their fall.
     * 
     * @param breeze The wind.
     * @return The lean, from 0 to the lower left, to 8 to the lower right, 4 straight down.
     */
    static int getLean(WindBreeze breeze)
    {
        final double across = breeze.getRight() * breeze.getSpeed();
        final double angle = Math.toDegrees(StrictMath.atan2(across, AirTuning.DROP_SPEED));
        return Curve.clamp((int) Math.round(angle / AirSheets.DROP_ANGLE), -STRAIGHT, STRAIGHT) + STRAIGHT;
    }

    /**
     * Get the way a drop is seen to fall: longer, so faster, in a wind that blows down or across the picture, and
     * shorter in one that blows up.
     * 
     * @param breeze The wind.
     * @return The way, in pixels of the beach, for the same time.
     */
    static double getWay(WindBreeze breeze)
    {
        final double push = AirTuning.DROP_PUSH * breeze.getSpeed() / AirTuning.DROP_SPEED;
        final double down = breeze.getDown() + Math.abs(breeze.getRight());
        return AirTuning.DROP_WAY * (1.0 + push * Curve.clamp(down, -1.0, 1.0));
    }

    /**
     * Draw the rain over the beach.
     * 
     * @param commands The frame to fill, its viewport the one of the window.
     * @param window The part of the beach in view.
     * @param rain The strength, from 0 to 1.
     */
    void render(CommandBuffer commands, ViewWindow window, double rain)
    {
        final double share = getShare(rain);
        final int count = share > 0.0 ? grid.look(window, breeze, MARGIN) : 0;
        for (int index = 0; index < count; index++)
        {
            grid.go(index);
            if (grid.getChance() < share)
            {
                final double fall = grid.getWay() / AirTuning.DROP_FALL;
                if (fall < 1.0)
                {
                    drawDrop(commands, window, 1.0 - fall);
                }
                else
                {
                    final double way = (grid.getWay() - AirTuning.DROP_FALL) / (1.0 - AirTuning.DROP_FALL);
                    sheets.drawMark(commands, window, isWater(), way, grid);
                }
            }
        }
    }

    /**
     * Draw the rain before the ride seen from the front.
     * 
     * @param commands The frame to fill, its viewport the whole frame before and after.
     * @param rain The strength, from 0 to 1.
     */
    void renderFront(CommandBuffer commands, double rain)
    {
        final double share = getShare(rain);
        final int count = share > 0.0 ? grid.look(front, breeze, MARGIN) : 0;
        commands.setViewport(front.getViewport());
        for (int index = 0; index < count; index++)
        {
            grid.go(index);
            if (grid.getChance() < share)
            {
                // it falls for its whole life: what it falls on is under the picture
                drawDrop(commands, front, 1.0 - grid.getWay() / AirTuning.DROP_FALL);
            }
        }
        commands.resetViewport();
    }

    /**
     * Draw the drop of the place of the grid.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     * @param left The part of its way left to fall, negative under its place.
     */
    private void drawDrop(CommandBuffer commands, ViewWindow window, double left)
    {
        final int lean = getLean(breeze);
        final double angle = Math.toRadians((lean - STRAIGHT) * AirSheets.DROP_ANGLE);
        final double way = left * getWay(breeze);
        final int size = (int) (grid.getKind() * AirSheets.DROP_SIZES);
        sheets.drawDrop(commands,
                        window,
                        size * AirSheets.DROP_LEANS + lean,
                        grid.getX() - way * StrictMath.sin(angle),
                        grid.getY() - way * StrictMath.cos(angle));
    }

    /**
     * Check if the place of the grid is on the water.
     * 
     * @return <code>true</code> if so, <code>false</code> on the sand.
     */
    private boolean isWater()
    {
        final double place = ViewScale.toPlace(grid.getY(), beachHeight);
        return field.getBeach().depth(grid.getX() / Tuning.VIEW_SCALE, place) + field.getLevel() > 0.0;
    }
}
