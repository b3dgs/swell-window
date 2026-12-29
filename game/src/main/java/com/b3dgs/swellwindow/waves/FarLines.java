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

import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewScale;
import com.b3dgs.swellwindow.sea.Wave;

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
        return field.getOuterSpeed();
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
     * Add the lines.
     * 
     * @param crests The crests of the waves.
     * @param line The line of a wave, for a time.
     * @param first The first column in the view.
     * @param end The column after the last one.
     * @param viewTop The first row in the view, in pixels from the outer limit, negative in the far view.
     */
    void add(WaveMesh crests, WaveLine line, int first, int end, int viewTop)
    {
        if (ViewScale.toRow(Tuning.BEACH_OUTER_LINE, beachHeight) > viewTop)
        {
            for (final Wave wave : field.getOutside(getWay()))
            {
                add(crests, line, wave, first, end);
            }
        }
    }

    /**
     * Add the line of a wave.
     * 
     * @param crests The crests of the waves.
     * @param line The line of a wave, for a time.
     * @param wave The wave.
     * @param first The first column in the view.
     * @param end The column after the last one.
     */
    private void add(WaveMesh crests, WaveLine line, Wave wave, int first, int end)
    {
        // a wave that has crossed the outer line in some columns goes on there without a step
        for (int column = Math.max(0, first - 1); column < Math.min(field.getColumns(), end + 1); column++)
        {
            line.set(column, ViewScale.toRow(getPlace(wave, column), beachHeight) - WavePainter.CREST, 0);
        }
        final int shift = field.getRank(wave) * WavePainter.SHIFT_X;
        for (int column = first; column < end; column++)
        {
            if (field.getSince(wave, column) < 0.0)
            {
                WavePainter.addLine(crests, line, column, shift, wave.height() * Tuning.VIEW_LINE_OUTER);
            }
        }
    }
}
