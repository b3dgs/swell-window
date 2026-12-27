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
package com.b3dgs.swellwindow.waves;

import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewScale;
import com.b3dgs.swellwindow.sea.Wave;
import com.b3dgs.swellwindow.sea.WaveMath;

/**
 * The lines of the waves that have not crossed the outer line yet, seen by who looks far out. The sea is deep there: a
 * wave keeps its height and the speed it crosses the line with, so its line goes on without a jump. No rule knows
 * them before they are in the {@link WaveField}.
 */
final class FarLines
{
    /** The waves. */
    private final WaveField field;
    /** The height of the beach, in pixels. */
    private final int beachHeight;

    /**
     * Create the lines of the waves of a field.
     * 
     * @param field The waves.
     * @param beachHeight The height of the beach, in pixels.
     */
    FarLines(WaveField field, int beachHeight)
    {
        super();
        this.field = field;
        this.beachHeight = beachHeight;
    }

    /**
     * Get the speed of the waves beyond the outer line.
     * 
     * @return The speed, in meters per second.
     */
    double getSpeed()
    {
        return WaveMath.shallowSpeed(Tuning.BEACH_OUTER_SLOPE * Tuning.BEACH_OUTER_LINE + field.getLevel());
    }

    /**
     * Get the place of a wave in a column.
     * 
     * @param wave The wave.
     * @param column The column.
     * @return The distance from the shoreline, in meters, {@link Tuning#BEACH_OUTER_LINE} at least.
     */
    double getPlace(Wave wave, int column)
    {
        return Tuning.BEACH_OUTER_LINE + getSpeed() * Math.max(0.0, -field.getSince(wave, column));
    }

    /**
     * Get the time a wave takes from the farthest water drawn to the outer line.
     * 
     * @return The time, in seconds.
     */
    private double getWay()
    {
        return (SeaTuning.SEA_FAR - Tuning.BEACH_OUTER_LINE) / getSpeed();
    }

    /**
     * Count the waves that are whole beyond the outer line, and in the view.
     * 
     * @param first The first column in the view.
     * @param end The column after the last one.
     * @param high The distance from the shoreline of the top of the view, in meters.
     * @return The number of waves.
     */
    int count(int first, int end, double high)
    {
        int count = 0;
        if (high > Tuning.BEACH_OUTER_LINE)
        {
            for (final Wave wave : field.getOutside(getWay()))
            {
                final boolean outside = field.getSince(wave, first) < 0.0 && field.getSince(wave, end - 1) < 0.0;
                if (outside && Math.min(getPlace(wave, first), getPlace(wave, end - 1)) <= high)
                {
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Draw the lines.
     * 
     * @param commands The frame to fill.
     * @param run The columns drawn at once, empty before and after.
     * @param first The first column in the view.
     * @param end The column after the last one.
     * @param viewTop The first row in the view, in pixels from the outer limit, negative in the far view.
     */
    void render(CommandBuffer commands, WaveRun run, int first, int end, int viewTop)
    {
        if (ViewScale.toRow(Tuning.BEACH_OUTER_LINE, beachHeight) > viewTop)
        {
            for (final Wave wave : field.getOutside(getWay()))
            {
                render(commands, run, wave, first, end, viewTop);
            }
        }
    }

    /**
     * Draw the line of a wave.
     * 
     * @param commands The frame to fill.
     * @param run The columns drawn at once, empty before and after.
     * @param wave The wave.
     * @param first The first column in the view.
     * @param end The column after the last one.
     * @param viewTop The first row in the view, in pixels from the outer limit.
     */
    private void render(CommandBuffer commands, WaveRun run, Wave wave, int first, int end, int viewTop)
    {
        final int strip = WavePainter.toSize(wave.height() * Tuning.VIEW_LINE_OUTER) * WavePainter.ROWS;
        run.start(field.getRank(wave) * WavePainter.SHIFT_X, 0, WavePainter.ROWS);
        for (int column = first; column < end; column++)
        {
            final double height = ViewScale.toHeight(getPlace(wave, column));
            final int row = beachHeight - (int) Math.round(height) - WavePainter.CREST;
            if (field.getSince(wave, column) < 0.0 && row > viewTop - WavePainter.ROWS)
            {
                run.add(commands, column, strip, row, WavePainter.ROWS);
            }
            else
            {
                run.end(commands);
            }
        }
        run.end(commands);
    }
}
