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
package com.b3dgs.swellwindow;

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

    /** The first column, in pixels. */
    private final int left;
    /** The first row, in pixels. */
    private final int top;
    /** The number of columns of the grid. */
    private final int columns;
    /** The depth at each point, by rows, in meters under mean sea level. */
    private final float[] depths;
    /** The change of the depth for a pixel in the steepest direction at each point, by rows, in meters. */
    private final float[] slopes;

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
    }

    /**
     * Take the bed of a beach.
     * 
     * @param beach The beach.
     * @param beachHeight The rows from the outer limit to the lowest place in view, in pixels.
     */
    void take(Beach beach, int beachHeight)
    {
        final double scale = Tuning.VIEW_SCALE;
        for (int column = 0; column < columns; column++)
        {
            final Profile profile = beach.profile((left + column * STEP) / scale);
            for (int index = column; index < depths.length; index += columns)
            {
                final int row = top + index / columns * STEP;
                depths[index] = (float) profile.depth((beachHeight - row) / scale - Tuning.VIEW_LAND);
            }
        }
        for (int index = 0; index < slopes.length; index++)
        {
            slopes[index] = (float) Math.max(FLAT, Math.hypot(change(index, 1, index % columns), changeAcross(index)));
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
     * Read the bed under the pixels of a square, at their middles.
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
            for (int pixel = 0; pixel < STEP; pixel++)
            {
                target[first + point * STEP + pixel] = mix(before, after, (pixel + MIDDLE) / STEP);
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
     * Get the bounds of the depth in a square.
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
        for (int point = 0; point < side * side; point++)
        {
            final double value = depths[first + point / side * columns + point % side];
            least = Math.min(least, value);
            most = Math.max(most, value);
        }
        return new Range(least, most);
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
