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

import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Wave;
import com.b3dgs.swellwindow.waves.WaveField;

/**
 * The line of the crest of a wave across the picture, now or a moment ago: the place of the sea each column shows it
 * at, from the {@link WaveField}, and beyond its outer line at the speed the waves cross it with.
 */
final class LookoutLine
{
    /** The columns of the picture. */
    static final int COLUMNS = LookoutTuning.WIDTH / LookoutRun.STEP;
    /** Times the place of a column is looked for again: the crest bends little from a column to the next one. */
    private static final int LOOKS = 2;
    /** Rows between two columns from which a line is no crest any more. */
    private static final double STEEP = 2.5;

    /** The distance from the shoreline in each column, in meters. */
    private final double[] places = new double[COLUMNS];
    /** The time since the wave crossed the outer line, in seconds. */
    private final double[] times = new double[COLUMNS];
    /** The column of the field, one followed. */
    private final int[] fields = new int[COLUMNS];
    /** The row of the crest in each column, in pixels. */
    private final double[] rows = new double[COLUMNS];
    /** The waves. */
    private WaveField field;

    /**
     * Create a line that follows no wave yet.
     */
    LookoutLine()
    {
        super();
    }

    /**
     * Follow a wave across the picture.
     * 
     * @param eye The eye.
     * @param waves The waves.
     * @param wave The wave.
     * @param ago The time to look back, in seconds.
     */
    void trace(LookoutEye eye, WaveField waves, Wave wave, double ago)
    {
        field = waves;
        final double speed = waves.getOuterSpeed();
        double place = Tuning.BEACH_OUTER_LINE - speed * (waves.getSince(wave, find(eye.getX())) - ago);
        place = Math.max(place, 0.0);
        for (int column = 0; column < COLUMNS; column++)
        {
            final int looks = column == 0 ? 2 * LOOKS + 1 : LOOKS;
            for (int look = 0; look < looks; look++)
            {
                final int found = find(eye.toX((column + 1.0 / 2.0) * LookoutRun.STEP, place));
                final double since = waves.getSince(wave, found) - ago;
                fields[column] = Curve.clamp(found, waves.getFrom(), waves.getEnd() - 1);
                times[column] = since;
                place = since < 0.0 ? Tuning.BEACH_OUTER_LINE - speed * since : waves.getPlace(fields[column], since);
            }
            places[column] = place;
            rows[column] = eye.toRow(place);
        }
    }

    /**
     * Check if the wave goes away from the picture there: on the side of a bank that ends at once, the line is no crest
     * any more but the way from one place it ended at to another one.
     * 
     * @param column The rank of the column in the picture.
     * @return <code>true</code> if nothing of the wave shows there.
     */
    boolean isSteep(int column)
    {
        final int before = Math.max(0, column - 1);
        final int after = Math.min(COLUMNS - 1, column + 1);
        return Math.abs(rows[column] - rows[before]) > STEEP || Math.abs(rows[after] - rows[column]) > STEEP;
    }

    /**
     * Get the column of the field at a place.
     * 
     * @param x The place alongshore, in meters.
     * @return The closest column.
     */
    private int find(double x)
    {
        final double size = field.getX(1) - field.getX(0);
        return Curve.clamp((int) Math.round((x - field.getX(0)) / size), 0, field.getColumns() - 1);
    }

    /**
     * Get the place of the crest.
     * 
     * @param column The rank of the column in the picture.
     * @return The distance from the shoreline, in meters.
     */
    double getPlace(int column)
    {
        return places[column];
    }

    /**
     * Get the time since the wave crossed the outer line.
     * 
     * @param column The rank of the column in the picture.
     * @return The time, in seconds, negative beyond the line.
     */
    double getTime(int column)
    {
        return times[column];
    }

    /**
     * Get the column of the field.
     * 
     * @param column The rank of the column in the picture.
     * @return The column, one followed.
     */
    int getField(int column)
    {
        return fields[column];
    }
}
