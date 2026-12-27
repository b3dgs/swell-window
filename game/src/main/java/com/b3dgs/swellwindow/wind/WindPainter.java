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
package com.b3dgs.swellwindow.wind;

import com.b3dgs.lionengine.Values;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewScale;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.light.LightTuning;
import com.b3dgs.swellwindow.waves.WaveField;

/**
 * Draws the wind on the sea with pieces: the streaks it drags along and the white caps beyond the break. Nothing
 * on the sand, nothing in a calm.
 */
public final class WindPainter
{
    /** Tells the grid of the streaks. */
    private static final long SALT_STREAKS = 0x5712_EA45L;
    /** Tells the grid of the white caps. */
    private static final long SALT_CAPS = 0xCA95L;

    /** Gusts in the period along the shore. */
    private static final int GUST_ACROSS = 3;
    /** Gusts in the period across the shore. */
    private static final int GUST_DOWN = 5;
    /** Gusts that cross the others, in the period along the shore. */
    private static final int SQUALL_ACROSS = -4;
    /** Gusts that cross the others, in the period across the shore. */
    private static final int SQUALL_DOWN = 7;

    /** The pieces. */
    private final WindSheets sheets;
    /** The waves, that know the bed and the tide. */
    private final WaveField field;
    /** The wind. */
    private final WindBreeze breeze;
    /** The height of the beach, as high as the view without zoom, in pixels. */
    private final int beachHeight;
    /** The places of the streaks. */
    private final WindGrid streaks = new WindGrid(LightTuning.STREAK_CELL,
                                                  LightTuning.STREAK_SECONDS,
                                                  1.0,
                                                  SALT_STREAKS);
    /** The places of the white caps. */
    private final WindGrid caps = new WindGrid(LightTuning.CAP_CELL,
                                               LightTuning.CAP_SECONDS,
                                               LightTuning.CAP_PACE,
                                               SALT_CAPS);

    /**
     * Create a painter.
     * 
     * @param sheets The pieces.
     * @param field The waves.
     * @param breeze The wind.
     * @param beachHeight The height of the beach, as high as the view without zoom, in pixels.
     */
    public WindPainter(WindSheets sheets, WaveField field, WindBreeze breeze, int beachHeight)
    {
        super();
        this.sheets = sheets;
        this.field = field;
        this.breeze = breeze;
        this.beachHeight = beachHeight;
    }

    /**
     * Get the height of a wave that is the same again after {@link LightTuning#WIND_PERIOD}.
     * 
     * @param x The column, in pixels.
     * @param y The row, in pixels.
     * @param across The number of waves in the period along the shore.
     * @param down The number of waves in the period across the shore.
     * @return The height, from -1 to 1.
     */
    private static double getWave(double x, double y, int across, int down)
    {
        return Math.sin(2.0 * Math.PI * (across * x + down * y) / LightTuning.WIND_PERIOD);
    }

    /**
     * Get how much a gust is at a place: long bands that go with the wind.
     * 
     * @param x The column from the start of the drift, in pixels.
     * @param y The row from the start of the drift, in pixels.
     * @return The part, from 0 to 1.
     */
    public static double getGust(double x, double y)
    {
        final double gust = getWave(x, y, GUST_ACROSS, GUST_DOWN);
        return (1.0 + gust * getWave(x, y, SQUALL_ACROSS, SQUALL_DOWN)) / 2.0;
    }

    /**
     * Get the distance from the shoreline of a row.
     * 
     * @param row The row, in pixels from the outer limit.
     * @return The distance, in meters, positive toward the ocean.
     */
    private double toPlace(double row)
    {
        return ViewScale.toPlace(row, beachHeight);
    }

    /**
     * Get the depth of the water at a place.
     * 
     * @param grid The place.
     * @return The depth, in meters, negative on the sand.
     */
    private double getDepth(WindGrid grid)
    {
        return field.getBeach().depth(grid.getX() / Tuning.VIEW_SCALE, toPlace(grid.getY())) + field.getLevel();
    }

    /**
     * Get how much the wind has room to mark the water: near the shore the land shelters it from a wind that comes from
     * there.
     * 
     * @param place The distance from the shoreline, in meters.
     * @return The part, from 0 to 1.
     */
    private double getRoom(double place)
    {
        final double fetch = Curve.clamp(place / LightTuning.WIND_FETCH, 0.0, 1.0);
        return Values.lerp(1.0, fetch, breeze.getOffshore());
    }

    /**
     * Draw the streaks on the water.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     */
    public void renderStreaks(CommandBuffer commands, ViewWindow window)
    {
        final double force = breeze.getStreaks();
        final int count = force > 0.0 ? streaks.look(window, breeze) : 0;
        final int turn = breeze.getTurn();
        for (int index = 0; index < count; index++)
        {
            streaks.go(index);
            final double x = streaks.getX() - breeze.getDriftX();
            final double y = streaks.getY() - breeze.getDriftY();
            final double share = force * (LightTuning.STREAK_LEAST + LightTuning.STREAK_GUST * getGust(x, y));
            if (streaks.getChance() < share * getRoom(toPlace(streaks.getY()))
                && getDepth(streaks) > LightTuning.STREAK_DEPTH)
            {
                sheets.drawStreak(commands, window, streaks, getSize(force, streaks.getKind()), turn);
            }
        }
    }

    /**
     * Get the size of a streak.
     * 
     * @param force How much the wind marks the water, from 0 to 1.
     * @param kind The number of the streak, from 0 to 1.
     * @return The size, from 0 to 2, larger in a stronger wind.
     */
    private static int getSize(double force, double kind)
    {
        return Curve.clamp((int) (force * WindSheets.STREAK_SIZES + kind - LightTuning.STREAK_SHORT),
                           0,
                           WindSheets.STREAK_SIZES - 1);
    }

    /**
     * Draw the white caps, in the deep water.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     */
    public void renderCaps(CommandBuffer commands, ViewWindow window)
    {
        final double share = LightTuning.CAP_MOST * breeze.getCaps();
        final int count = share > 0.0 ? caps.look(window, breeze) : 0;
        for (int index = 0; index < count; index++)
        {
            caps.go(index);
            if (caps.getChance() < share && getDepth(caps) > LightTuning.CAP_DEPTH)
            {
                final int piece = breeze.getCap(caps.getKind());
                sheets.drawCap(commands, window, piece, caps.getWay(), caps.getX(), caps.getY());
            }
        }
    }
}
