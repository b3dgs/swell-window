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

import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.waves.WaveField;

/**
 * The broken part of a wave as the surfer hears it: how wide it is, where it is heard from, and where it breaks now. A
 * wide wave is heard from its closest parts, that lead its place.
 */
final class SoundFoam
{
    /** The width of a column, in meters. */
    private static final double COLUMN = Tuning.VIEW_WAVE_COLUMN / (double) Tuning.VIEW_SCALE;

    /** The waves. */
    private final WaveField field;
    /** The surfer. */
    private final SoundEar ear;
    /** The first column. */
    private final int first;
    /** The last column. */
    private final int last;
    /** The number of broken columns. */
    private int count;
    /** The whole broken part. */
    private Place all = Place.NONE;
    /** The part that has just broken. */
    private Place fresh = Place.NONE;

    /**
     * Create a search around the surfer, as far as it hears.
     * 
     * @param field The waves.
     * @param ear The surfer.
     */
    SoundFoam(WaveField field, SoundEar ear)
    {
        super();
        this.field = field;
        this.ear = ear;
        first = toColumn(field, ear.getX() - SoundTuning.SOUND_FAR);
        last = toColumn(field, ear.getX() + SoundTuning.SOUND_FAR);
    }

    /**
     * Get the column at a place alongshore.
     * 
     * @param field The waves.
     * @param x The place, in meters.
     * @return The closest column.
     */
    static int toColumn(WaveField field, double x)
    {
        return (int) Curve.clamp(x / COLUMN, 0.0, field.getColumns() - 1.0);
    }

    /**
     * Find the broken part of a wave.
     * 
     * @param wave The wave.
     * @return <code>true</code> if a part is broken.
     */
    boolean find(Breaker wave)
    {
        count = 0;
        final Sum whole = new Sum();
        final Sum start = new Sum();
        for (int column = first; column <= last; column++)
        {
            final double since = field.getSince(wave, column);
            if (wave.isBroken(column, since))
            {
                count++;
                final double x = (column + 1.0 / 2.0) * COLUMN;
                final double y = field.getPlace(column, since);
                final double weight = ear.weigh(x, y);
                whole.add(weight, x, y, wave.getHeight(column, since));
                if (since - wave.getBreakAt(column) < SoundTuning.SOUND_WAVE_START)
                {
                    start.add(weight, x, y, wave.getHeight(column, since));
                }
            }
        }
        all = whole.toPlace();
        fresh = start.toPlace();
        return count > 0;
    }

    /**
     * Get the width of the broken part found.
     * 
     * @return The width, in meters.
     */
    double getWidth()
    {
        return count * COLUMN;
    }

    /**
     * Check if the wave found is breaking now, and is wide enough to be a wave, not only foam that goes on.
     * 
     * @return <code>true</code> if a part broke within {@link SoundTuning#SOUND_WAVE_START}, and all that is broken is
     *         as wide as {@link SoundTuning#SOUND_WAVE_WIDTH} or more.
     */
    boolean isBreaking()
    {
        return fresh != Place.NONE && getWidth() >= SoundTuning.SOUND_WAVE_WIDTH;
    }

    /**
     * Get where the foam found is heard from.
     * 
     * @return The place.
     */
    Place getFoam()
    {
        return all;
    }

    /**
     * Get where the wave found breaks now.
     * 
     * @return The place, {@link Place#NONE} where nothing breaks.
     */
    Place getBreak()
    {
        return fresh;
    }

    /**
     * Where a part of a wave is heard from.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @param height The height of the wave there, in meters.
     */
    record Place(double x, double y, double height)
    {
        /** No part. */
        static final Place NONE = new Place(0.0, 0.0, 0.0);
    }

    /**
     * The places of a part added one after the other.
     */
    private static final class Sum
    {
        /** The weights. */
        private double weights;
        /** The places alongshore, by weight. */
        private double alongs;
        /** The distances from the shoreline, by weight. */
        private double outs;
        /** The heights, by weight. */
        private double heights;

        /**
         * Create without any place.
         */
        Sum()
        {
            super();
        }

        /**
         * Add a place.
         * 
         * @param weight Its weight.
         * @param x The place alongshore, in meters.
         * @param y The distance from the shoreline, in meters.
         * @param height The height of the wave, in meters.
         */
        void add(double weight, double x, double y, double height)
        {
            weights += weight;
            alongs += weight * x;
            outs += weight * y;
            heights += weight * height;
        }

        /**
         * Get the mean of the places.
         * 
         * @return The place, {@link Place#NONE} without any.
         */
        Place toPlace()
        {
            return weights > 0.0 ? new Place(alongs / weights, outs / weights, heights / weights) : Place.NONE;
        }
    }
}
