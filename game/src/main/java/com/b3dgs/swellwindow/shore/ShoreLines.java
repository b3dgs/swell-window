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
package com.b3dgs.swellwindow.shore;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Profile;
import com.b3dgs.swellwindow.common.CoastTuning;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewScale;

/**
 * The lines of the sand in the columns of a part of the beach, at the pixel: the foot of the dune and the edge of the
 * wet sand, worked out every {@link BeachBed#STEP} pixels and straight between.
 */
public final class ShoreLines
{
    /** The foot of the dune in each column, in pixels from the outer limit. */
    private final double[] dune;
    /** The edge of the wet sand in each column, in pixels from the outer limit. */
    private final double[] wet;
    /** The seed of the foot of the dune. */
    private final long seed;
    /** The rows from the outer limit to the lowest place in view, in pixels. */
    private final int beachHeight;
    /** The first column, in pixels. */
    private int left;

    /**
     * Create the lines of a part of the beach.
     * 
     * @param width The width of the part, in pixels, a multiple of {@link BeachBed#STEP}.
     * @param beachHeight The rows from the outer limit to the lowest place in view, in pixels.
     * @param seed The seed of the game, for the foot of the dune.
     */
    ShoreLines(int width, int beachHeight, long seed)
    {
        super();
        this.beachHeight = beachHeight;
        this.seed = seed;
        dune = new double[width + 1];
        wet = new double[width + 1];
    }

    /**
     * Fill the columns between two points.
     * 
     * @param rows The rows by column.
     * @param end The column of the last point.
     */
    private static void fill(double[] rows, int end)
    {
        final int start = end - BeachBed.STEP;
        for (int column = start + 1; column < end; column++)
        {
            rows[column] = Values.lerp(rows[start], rows[end], (column - start) / (double) BeachBed.STEP);
        }
    }

    /**
     * Get the place of a line that wanders smoothly between random turns.
     * 
     * @param seed The seed of the game.
     * @param place The place along the line, a turn being at each whole number.
     * @return The distance from the mean line, from -1 to 1.
     */
    private static double wander(long seed, double place)
    {
        final double turn = Math.floor(place);
        final RandomSource from = Randomness.stream(seed, Randomness.Use.DUNE, (long) turn);
        final RandomSource to = Randomness.stream(seed, Randomness.Use.DUNE, (long) turn + 1L);
        return Values.lerp(Randomness.even(from), Randomness.even(to), Curve.smooth(place - turn));
    }

    /**
     * Get the distance of the foot of the dune from the shoreline of a straight beach: it wanders on its own, and
     * follows the curve of the shore more gently.
     * 
     * @param beach The beach.
     * @param seed The seed of the game.
     * @param x The place alongshore, in meters.
     * @return The distance, in meters.
     */
    public static double findDune(Beach beach, long seed, double x)
    {
        return findDune(beach, beach.profile(x), seed, x);
    }

    /**
     * Get the distance of the foot of the dune from the shoreline of a straight beach, that of the sea wall in front of
     * the town.
     * 
     * @param beach The beach.
     * @param profile The bed at the place.
     * @param seed The seed of the game.
     * @param x The place alongshore, in meters.
     * @return The distance, in meters.
     */
    private static double findDune(Beach beach, Profile profile, long seed, double x)
    {
        final double foot = Tuning.VIEW_DUNE_FOOT
                            + Tuning.VIEW_DUNE_WANDER * wander(seed, x / Tuning.VIEW_DUNE_TURN)
                            + Tuning.VIEW_DUNE_FOLLOW * profile.fromLand(0.0);
        return Values.lerp(foot, CoastTuning.WALL, beach.getTown(x));
    }

    /**
     * Get the row of the beach at a distance from the shoreline.
     * 
     * @param place The distance, in meters.
     * @return The row, in pixels from the outer limit.
     */
    private double toRow(double place)
    {
        return ViewScale.toRow(place, beachHeight);
    }

    /**
     * Take the lines of a part of the beach.
     * 
     * @param beach The beach.
     * @param shore What the tide and the waves have done to it.
     * @param first The first column, in pixels.
     */
    void take(Beach beach, Shore shore, int first)
    {
        left = first;
        for (int column = 0; column < dune.length; column += BeachBed.STEP)
        {
            final double x = (first + column) / (double) Tuning.VIEW_SCALE;
            final Profile profile = beach.profile(x);
            final Terrain.Lines lines = shore.lines(profile, findDune(beach, profile, seed, x));
            dune[column] = toRow(lines.dune());
            wet[column] = toRow(lines.wet());
            if (column > 0)
            {
                fill(dune, column);
                fill(wet, column);
            }
        }
    }

    /**
     * Get the foot of the dune in a column.
     * 
     * @param x The column, in pixels.
     * @return The row, in pixels from the outer limit.
     */
    double getDune(int x)
    {
        return dune[x - left];
    }

    /**
     * Get the edge of the wet sand in a column.
     * 
     * @param x The column, in pixels.
     * @return The row, in pixels from the outer limit.
     */
    double getWet(int x)
    {
        return wet[x - left];
    }
}
