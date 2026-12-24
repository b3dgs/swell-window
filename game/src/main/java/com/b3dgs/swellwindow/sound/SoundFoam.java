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
package com.b3dgs.swellwindow.sound;

import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.waves.WaveField;

/**
 * The broken part of a wave within some columns: how wide it is, its middle, and if a part of it has just broken.
 */
final class SoundFoam
{
    /** The width of a column, in meters. */
    private static final double COLUMN = Tuning.VIEW_WAVE_COLUMN / (double) Tuning.VIEW_SCALE;

    /** The waves. */
    private final WaveField field;
    /** The first column. */
    private final int first;
    /** The last column. */
    private final int last;
    /** The number of broken columns. */
    private int count;
    /** If one of them has just broken. */
    private boolean fresh;
    /** The place alongshore of the middle, in meters. */
    private double x;
    /** The distance from the shoreline of the middle, in meters. */
    private double y;

    /**
     * Create a search.
     * 
     * @param field The waves.
     * @param first The first column.
     * @param last The last column.
     */
    SoundFoam(WaveField field, int first, int last)
    {
        super();
        this.field = field;
        this.first = first;
        this.last = last;
    }

    /**
     * Find the broken part of a wave.
     * 
     * @param wave The wave.
     * @return <code>true</code> if a part is broken, <code>false</code> to keep the middle of the last one found.
     */
    boolean find(Breaker wave)
    {
        count = 0;
        fresh = false;
        double sumX = 0.0;
        double sumY = 0.0;
        for (int column = first; column <= last; column++)
        {
            final double since = field.getSince(wave, column);
            if (wave.isBroken(column, since))
            {
                count++;
                sumX += (column + 1.0 / 2.0) * COLUMN;
                sumY += field.getPlace(column, since);
                fresh |= since - wave.getBreakAt(column) < SoundTuning.SOUND_WAVE_START;
            }
        }
        if (count > 0)
        {
            x = sumX / count;
            y = sumY / count;
        }
        return count > 0;
    }

    /**
     * Check if the broken part found is wide enough to be a wave.
     * 
     * @return <code>true</code> if as wide as {@link SoundTuning#SOUND_WAVE_WIDTH} or more.
     */
    boolean isWide()
    {
        return count * COLUMN >= SoundTuning.SOUND_WAVE_WIDTH;
    }

    /**
     * Check if the wave found is breaking now, and not only foam that goes on.
     * 
     * @return <code>true</code> if a part broke within {@link SoundTuning#SOUND_WAVE_START}.
     */
    boolean isFresh()
    {
        return fresh;
    }

    /**
     * Get the place alongshore of the middle of the broken part.
     * 
     * @return The place, in meters.
     */
    double getX()
    {
        return x;
    }

    /**
     * Get the distance from the shoreline of the middle of the broken part.
     * 
     * @return The distance, in meters.
     */
    double getY()
    {
        return y;
    }
}
