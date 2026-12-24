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

import java.util.Arrays;

import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Profile;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewScale;

/**
 * The bed of a beach under each pixel, for the drawing: its depth and its slope are worked out once a beach on a grid
 * of {@link #STEP} pixels, then read between its points. Places are in pixels, alongshore from the start of the beach
 * and across the shore from the outer limit toward the land.
 */
final class BeachBed
{
    /** Pixels between two points of the grid. */
    static final int STEP = 4;
    /** Slope under which a bed counts as flat, for a pixel, in meters. */
    private static final double FLAT = 0.004;
    /** Middle of a pixel. */
    private static final double MIDDLE = 0.5;
    /** The part of the way between two points of the grid of the middle of each pixel. */
    private static final double[] PARTS = {MIDDLE / STEP,
                                           (1.0 + MIDDLE) / STEP,
                                           (2.0 + MIDDLE) / STEP,
                                           (3.0 + MIDDLE) / STEP};

    /** The first column, in pixels. */
    private final int left;
    /** The first row, in pixels. */
    private final int top;
    /** The number of columns of the grid. */
    private final int columns;
    /** The depth at each point, by rows, in meters under mean sea level. */
    private final float[] depths;
    /**
     * The change of the depth for a pixel in the steepest direction at each point, by rows, in meters, 0 until it is
     * read: never needed far from the limits.
     */
    private final float[] slopes;
    /** If the depths of each column are those of the beach. */
    private final boolean[] ready;
    /** The beach. */
    private Beach beach;
    /** The rows from the outer limit to the lowest place in view, in pixels. */
    private int beachHeight;

    /**
     * Create a bed without a beach yet.
     * 
     * @param left The first column, in pixels.
     * @param top The first row, in pixels.
     * @param width The width, in pixels, a multiple of {@link #STEP}.
     * @param height The height, in pixels, a multiple of {@link #STEP}.
     */
    BeachBed(int left, int top, int width, int height)
    {
        super();
        this.left = left;
        this.top = top;
        columns = width / STEP + 1;
        depths = new float[columns * (height / STEP + 1)];
        slopes = new float[depths.length];
        ready = new boolean[columns];
    }

    /**
     * Take the bed of a beach, all of it.
     * 
     * @param newBeach The beach.
     * @param newHeight The rows from the outer limit to the lowest place in view, in pixels.
     */
    void take(Beach newBeach, int newHeight)
    {
        show(newBeach, newHeight);
        prepare(left, (columns - 1) * STEP);
    }

    /**
     * Change the beach. Its bed is taken part by part, by {@link #prepare(int, int)}.
     * 
     * @param newBeach The beach.
     * @param newHeight The rows from the outer limit to the lowest place in view, in pixels.
     */
    void show(Beach newBeach, int newHeight)
    {
        beach = newBeach;
        beachHeight = newHeight;
        Arrays.fill(ready, false);
        Arrays.fill(slopes, 0.0F);
    }

    /**
     * Take the bed under some columns, if it is not yet, and one point more on each side for the slopes.
     * 
     * @param x The first column, in pixels, a multiple of {@link #STEP} from the one of the bed.
     * @param width The number of columns, in pixels, a multiple of {@link #STEP}.
     */
    void prepare(int x, int width)
    {
        final int first = (x - left) / STEP;
        final int last = Math.min(columns - 1, first + width / STEP + 1);
        for (int column = Math.max(0, first - 1); column <= last; column++)
        {
            if (!ready[column])
            {
                ready[column] = true;
                takeColumn(column);
            }
        }
    }

    /**
     * Take the depths of a column of points.
     * 
     * @param column The column.
     */
    private void takeColumn(int column)
    {
        final double scale = Tuning.VIEW_SCALE;
        final Profile profile = beach.profile((left + column * STEP) / scale);
        final double foot = profile.foot();
        int row = top;
        for (int index = column; index < depths.length; index += columns)
        {
            depths[index] = (float) profile.depth(ViewScale.toPlace(row, beachHeight), foot);
            row += STEP;
        }
    }

    /**
     * Find the slopes of a line of points, if they are not yet.
     * 
     * @param first The first point.
     * @param count The number of points.
     */
    private void findSlopes(int first, int count)
    {
        for (int index = first; index < first + count; index++)
        {
            if (slopes[index] <= 0.0F)
            {
                slopes[index] = (float) Math.max(FLAT,
                                                 Math.hypot(change(index, 1, index % columns), changeAcross(index)));
            }
        }
    }

    /**
     * Get the change of the depth across the shore at a point.
     * 
     * @param index The point.
     * @return The change for a pixel, in meters.
     */
    private double changeAcross(int index)
    {
        return change(index, columns, index / columns);
    }

    /**
     * Get the change of the depth along a line of points.
     * 
     * @param index The point.
     * @param next The points from one to the next one of the line.
     * @param rank The rank of the point in the line.
     * @return The change for a pixel, in meters.
     */
    private double change(int index, int next, int rank)
    {
        final int count = next == 1 ? columns : depths.length / columns;
        final int before = rank > 0 ? index - next : index;
        final int after = rank < count - 1 ? index + next : index;
        final int points = (after - before) / next;
        final double way = points * (double) STEP;
        final float rise = (float) ((double) depths[after] - depths[before]);
        return rise / way;
    }

    /**
     * Read the bed under the pixels of a square, at their middles. Its columns must be ready.
     * 
     * @param x The first column, in pixels, a multiple of {@link #STEP} from the one of the bed.
     * @param y The first row, in pixels, a multiple of {@link #STEP} from the one of the bed.
     * @param size The side, in pixels, a multiple of {@link #STEP}.
     * @param depth The depths to fill, by rows, in meters under mean sea level.
     * @param slope The slopes to fill, by rows, whatever their direction: the change of the depth for a pixel, in
     *            meters, over zero.
     */
    void read(int x, int y, int size, float[] depth, float[] slope)
    {
        final int first = (y - top) / STEP * columns + (x - left) / STEP;
        for (int line = 0; line <= size / STEP; line++)
        {
            findSlopes(first + line * columns, size / STEP + 1);
        }
        for (int row = 0; row < size; row++)
        {
            final int line = first + row / STEP * columns;
            final double part = (row % STEP + MIDDLE) / STEP;
            read(depths, line, part, depth, row * size, size);
            read(slopes, line, part, slope, row * size, size);
        }
    }

    /**
     * Read the values under a row of pixels.
     * 
     * @param values The values of the grid.
     * @param line The first point over the row.
     * @param part The part of the way from the points over the row to the ones under it.
     * @param target The values to fill.
     * @param first The first one to fill.
     * @param size The number of pixels.
     */
    private void read(float[] values, int line, double part, float[] target, int first, int size)
    {
        float after = mix(values[line], values[line + columns], part);
        for (int point = 0; point < size / STEP; point++)
        {
            final float before = after;
            final int next = line + point + 1;
            after = mix(values[next], values[next + columns], part);
            // as mix does for each pixel, the same for the four
            final float rise = (float) ((double) after - before);
            final int start = first + point * STEP;
            for (int pixel = 0; pixel < STEP; pixel++)
            {
                final float way = (float) (rise * PARTS[pixel]);
                target[start + pixel] = (float) ((double) before + way);
            }
        }
    }

    /**
     * Get a value part of the way between two values of the grid. Each step is rounded to the precision the grid is
     * stored with.
     * 
     * @param from The value at the start.
     * @param to The value at the end.
     * @param part The part of the way, from 0 to 1.
     * @return The value there.
     */
    private static float mix(float from, float to, double part)
    {
        final float rise = (float) ((double) to - from);
        final float way = (float) (rise * part);
        return (float) ((double) from + way);
    }

    /**
     * Get the bounds of the depth in a square. Its columns must be ready.
     * 
     * @param x The first column, in pixels, a multiple of {@link #STEP} from the one of the bed.
     * @param y The first row, in pixels, a multiple of {@link #STEP} from the one of the bed.
     * @param size The side, in pixels, a multiple of {@link #STEP}.
     * @return The least and the greatest depth, in meters under mean sea level.
     */
    Range range(int x, int y, int size)
    {
        final int side = size / STEP + 1;
        final int first = (y - top) / STEP * columns + (x - left) / STEP;
        double least = Double.MAX_VALUE;
        double most = -Double.MAX_VALUE;
        for (int line = first; line < first + side * columns; line += columns)
        {
            for (int point = line; point < line + side; point++)
            {
                final double value = depths[point];
                least = value < least ? value : least;
                most = value > most ? value : most;
            }
        }
        return new Range(least, most);
    }

    /**
     * Get the steepest slope in a square. Its columns must be ready.
     * 
     * @param x The first column, in pixels, a multiple of {@link #STEP} from the one of the bed.
     * @param y The first row, in pixels, a multiple of {@link #STEP} from the one of the bed.
     * @param size The side, in pixels, a multiple of {@link #STEP}.
     * @return The change of the depth for a pixel, in meters: no slope read in the square is over it.
     */
    double findSteepest(int x, int y, int size)
    {
        final int side = size / STEP + 1;
        final int first = (y - top) / STEP * columns + (x - left) / STEP;
        double steepest = 0.0;
        for (int line = first; line < first + side * columns; line += columns)
        {
            findSlopes(line, side);
            for (int point = line; point < line + side; point++)
            {
                steepest = Math.max(steepest, slopes[point]);
            }
        }
        return steepest;
    }

    /**
     * Bounds of a depth.
     * 
     * @param least The least depth, in meters.
     * @param most The greatest depth, in meters.
     */
    record Range(double least, double most)
    {
        // Values only.
    }
}
