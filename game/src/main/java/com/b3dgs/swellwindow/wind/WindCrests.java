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

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewScale;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.light.LightTuning;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.waves.WaveField;

/**
 * Draws what the wind does to the top of the waves: from the land it tears spray off those that break, blown back to
 * the ocean; from the ocean or along the shore it makes the lines of the swell crumble before they break. At most a
 * piece on each part of a wave, that moves with it.
 */
public final class WindCrests
{
    /** Tells the pieces of a wave from those of the others. */
    private static final int WAVE_BITS = 32;

    /** The pieces. */
    private final WindSheets sheets;
    /** The waves. */
    private final WaveField field;
    /** The wind. */
    private final WindBreeze breeze;
    /** The height of the beach, as high as the view without zoom, in pixels. */
    private final int beachHeight;
    /** The first part of a wave in the view. */
    private int first;
    /** The last part of a wave in the view. */
    private int last;

    /**
     * Create a painter.
     * 
     * @param sheets The pieces.
     * @param field The waves.
     * @param breeze The wind.
     * @param beachHeight The height of the beach, as high as the view without zoom, in pixels.
     */
    public WindCrests(WindSheets sheets, WaveField field, WindBreeze breeze, int beachHeight)
    {
        super();
        this.sheets = sheets;
        this.field = field;
        this.breeze = breeze;
        this.beachHeight = beachHeight;
    }

    /**
     * Get the column in the middle of a part of the waves.
     * 
     * @param part The part.
     * @return The column of the {@link WaveField}.
     */
    private int getColumn(int part)
    {
        return Math.min(field.getColumns() - 1, part * LightTuning.CREST_COLUMNS + LightTuning.CREST_COLUMNS / 2);
    }

    /**
     * Draw what the wind does to the waves in the view.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     */
    public void render(CommandBuffer commands, ViewWindow window)
    {
        final int width = LightTuning.CREST_COLUMNS * Tuning.VIEW_WAVE_COLUMN;
        first = Math.max(0, window.getLeft() / width - 1);
        last = Math.min((field.getColumns() - 1) / LightTuning.CREST_COLUMNS,
                        (window.getLeft() + window.getWidth()) / width + 1);
        if (breeze.getSpray() > 0.0)
        {
            field.getBreakers().forEach(breaker -> renderSpray(commands, window, breaker));
        }
        if (breeze.getCaps() > 0.0)
        {
            field.getBreakers().forEach(breaker -> renderCrumbs(commands, window, breaker));
        }
    }

    /**
     * Get the life of the pieces of a part of a wave, in lives since the start.
     * 
     * @param breaker The wave.
     * @param part The part.
     * @param seconds The life of a piece, in seconds.
     * @return The life, its whole part telling a piece from the one before.
     */
    private double getLife(Breaker breaker, int part, double seconds)
    {
        return breeze.getClock() / seconds + WindGrid.draw(getSeed(breaker, part), 0);
    }

    /**
     * Get the number a part of a wave draws from.
     * 
     * @param breaker The wave.
     * @param part The part.
     * @return The number.
     */
    private static long getSeed(Breaker breaker, int part)
    {
        return RandomSource.mix64(((long) breaker.getRank() << WAVE_BITS) + part);
    }

    /**
     * Draw the spray off a wave where it has just broken.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     * @param breaker The wave.
     */
    private void renderSpray(CommandBuffer commands, ViewWindow window, Breaker breaker)
    {
        final double force = breeze.getSpray();
        for (int part = first; part <= last; part++)
        {
            final int column = getColumn(part);
            final double since = field.getSince(breaker, column);
            final double age = (since - breaker.getBreakAt(column)) / LightTuning.SPRAY_AGE;
            if (breaker.isBroken(column, since) && age < 1.0)
            {
                final double life = getLife(breaker, part, LightTuning.SPRAY_SECONDS);
                final double turn = Math.floor(life);
                final long drawn = RandomSource.mix64(getSeed(breaker, part) + (long) turn);
                if (WindGrid.draw(drawn, 0) < force * (1.0 + LightTuning.SPRAY_MORE - age))
                {
                    final double height = breaker.getHeight(column, since) / LightTuning.SPRAY_HEIGHT;
                    final int size = force * height > WindGrid.draw(drawn, 1) ? WindSheets.SPRAY_SIZES - 1 : 0;
                    sheets.drawSpray(commands,
                                     window,
                                     size * WindBreeze.LEANS + breeze.getLean(),
                                     life - turn,
                                     toBeachX(column, WindGrid.draw(drawn, 2)),
                                     toBeachY(field.getPlace(column, since)) - LightTuning.SPRAY_RISE);
                }
            }
        }
    }

    /**
     * Draw the foam of the line of a wave that crumbles before it breaks.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     * @param breaker The wave.
     */
    private void renderCrumbs(CommandBuffer commands, ViewWindow window, Breaker breaker)
    {
        final double share = LightTuning.CRUMB_MOST * breeze.getCaps();
        for (int part = first; part <= last; part++)
        {
            final int column = getColumn(part);
            final double since = field.getSince(breaker, column);
            if (since >= 0.0 && since < breaker.getBreakAt(column))
            {
                final double life = getLife(breaker, part, LightTuning.CAP_SECONDS);
                final double turn = Math.floor(life);
                final long drawn = RandomSource.mix64(getSeed(breaker, part) - (long) turn);
                if (WindGrid.draw(drawn, 0) < share)
                {
                    sheets.drawCap(commands,
                                   window,
                                   breeze.getCap(WindGrid.draw(drawn, 1)),
                                   life - turn,
                                   toBeachX(column, WindGrid.draw(drawn, 2)),
                                   toBeachY(field.getPlace(column, since)));
                }
            }
        }
    }

    /**
     * Get a column of the beach on a part of a wave.
     * 
     * @param column The middle column of the part.
     * @param aside The place on the part, from 0 to 1.
     * @return The column, in pixels of the beach.
     */
    private static double toBeachX(int column, double aside)
    {
        return (column + (aside - 1.0 / 2.0) * LightTuning.CREST_COLUMNS) * Tuning.VIEW_WAVE_COLUMN;
    }

    /**
     * Get the row of a wave.
     * 
     * @param place The distance of the wave from the shoreline, in meters.
     * @return The row, in pixels from the outer limit.
     */
    private double toBeachY(double place)
    {
        return ViewScale.toRow(place, beachHeight);
    }
}
