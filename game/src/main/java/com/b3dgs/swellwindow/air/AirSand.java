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

import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewScale;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.waves.WaveField;
import com.b3dgs.swellwindow.weather.AirTuning;
import com.b3dgs.swellwindow.weather.SkyRule;
import com.b3dgs.swellwindow.wind.WindBreeze;
import com.b3dgs.swellwindow.wind.WindGrid;
import com.b3dgs.swellwindow.wind.WindPainter;

/**
 * Draws the sand a fresh wind lifts off the dry beach: thin wisps close to the ground that run with it, in gusts,
 * between the sand the sea wets and the foot of the dune. Nothing in a light wind, nor under the rain.
 */
final class AirSand
{
    /** Tells the grid of the wisps. */
    private static final long SALT = 0x5A9DL;
    /** Distance from the shoreline of the last wisps, before the foot of the dune, in meters. */
    private static final double DUNE = Tuning.VIEW_DUNE_FOOT + Tuning.VIEW_DUNE_WANDER / 2.0;

    /** The pieces. */
    private final AirSheets sheets;
    /** The waves, that know the beach and the tide. */
    private final WaveField field;
    /** The wind. */
    private final WindBreeze breeze;
    /** The height of the beach, as high as the view without zoom, in pixels. */
    private final int beachHeight;
    /** The places of the wisps. */
    private final WindGrid grid = new WindGrid(AirTuning.WISP_CELL,
                                               AirTuning.WISP_SECONDS,
                                               AirTuning.WISP_PACE,
                                               SALT);

    /**
     * Create a painter.
     * 
     * @param sheets The pieces.
     * @param field The waves.
     * @param breeze The wind.
     * @param beachHeight The height of the beach, as high as the view without zoom, in pixels.
     */
    AirSand(AirSheets sheets, WaveField field, WindBreeze breeze, int beachHeight)
    {
        super();
        this.sheets = sheets;
        this.field = field;
        this.breeze = breeze;
        this.beachHeight = beachHeight;
    }

    /**
     * Get how much sand flies.
     * 
     * @param speed The wind, in knots.
     * @param rain The rain, from 0 to 1.
     * @return The part, from 0 to 1.
     */
    static double getForce(double speed, double rain)
    {
        return SkyRule.part(speed, AirTuning.WISP_LEAST, AirTuning.WISP_FULL)
               * (1.0 - SkyRule.part(rain, 0.0, AirTuning.WISP_RAIN));
    }

    /**
     * Draw the wisps.
     * 
     * @param commands The frame to fill, its viewport the one of the window.
     * @param window The part of the beach in view.
     * @param rain The rain, from 0 to 1.
     */
    void render(CommandBuffer commands, ViewWindow window, double rain)
    {
        final double force = getForce(breeze.getSpeed(), rain);
        final int count = force > 0.0 ? grid.look(window, breeze) : 0;
        final int turn = breeze.getTurn();
        for (int index = 0; index < count; index++)
        {
            grid.go(index);
            final double gust = WindPainter.getGust(grid.getX() - breeze.getDriftX(),
                                                    grid.getY() - breeze.getDriftY());
            if (grid.getChance() < AirTuning.WISP_MOST * force * 2.0 * gust && isDry())
            {
                final int size = grid.getKind() < force ? 1 : 0;
                sheets.drawWisp(commands, window, size * WindBreeze.TURNS + turn, grid);
            }
        }
    }

    /**
     * Check if the place of the grid is on the dry sand.
     * 
     * @return <code>true</code> if the sea has not wetted it and it is not on the dune.
     */
    private boolean isDry()
    {
        final double place = ViewScale.toPlace(grid.getY(), beachHeight);
        final double depth = field.getBeach().depth(grid.getX() / Tuning.VIEW_SCALE, place) + field.getLevel();
        return place > DUNE && depth < -AirTuning.WISP_DRY;
    }
}
