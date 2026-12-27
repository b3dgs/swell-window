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
package com.b3dgs.swellwindow.sea;

import java.util.Arrays;

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * A wave as it comes in along the shore, cut in columns alongshore. Each column has its own times, counted from when
 * the wave crosses the outer line there: when it breaks, when its foam ends, and when it reaches the edge of the water.
 * A wave whose foam ends in deep water again, behind a bar, goes on lower to the edge; in the other columns the last
 * two times are the same.
 */
public final class Breaker
{
    /** Shortest time of the foam over the mean one. */
    private static final double FOAM_SHORTEST = 0.5;
    /** Longest time of the foam over the mean one. */
    public static final double FOAM_LONGEST = 1.5;

    /** The wave. */
    private final Wave wave;
    /** The number of the wave among those that came in the session, from 0. */
    private final int rank;
    /** The time the wave breaks in each column, in seconds. */
    private final double[] breakAt;
    /** The time the foam ends in each column, in seconds. */
    private final double[] endAt;
    /** The time the wave reaches the edge of the water in each column, in seconds. */
    private final double[] edgeAt;
    /** The way to the closest side of the foam in each column, from 0 at the side to 1 where it is far. */
    private final double[] side;

    /**
     * Create a wave that never breaks yet.
     * 
     * @param wave The wave.
     * @param rank The number of the wave among those that came in the session, from 0.
     * @param columns The number of columns.
     */
    public Breaker(Wave wave, int rank, int columns)
    {
        this.wave = wave;
        this.rank = rank;
        breakAt = new double[columns];
        endAt = new double[columns];
        edgeAt = new double[columns];
        side = new double[columns];
    }

    /**
     * Set the times of a column.
     * 
     * @param column The column.
     * @param breaks The time it breaks, in seconds.
     * @param ends The time its foam ends, in seconds.
     * @param edge The time it reaches the edge of the water, in seconds.
     */
    public void set(int column, double breaks, double ends, double edge)
    {
        breakAt[column] = breaks;
        endAt[column] = ends;
        edgeAt[column] = edge;
    }

    /**
     * Forget the times of all the columns: the wave is nowhere.
     */
    public void clear()
    {
        Arrays.fill(breakAt, 0.0);
        Arrays.fill(endAt, 0.0);
        Arrays.fill(edgeAt, 0.0);
    }

    /**
     * Find the sides of the foam: where the wave breaks or its foam ends much farther or nearer in the next column.
     * 
     * @param breaks The distance of the break from the shoreline in each column, in meters.
     * @param ends The distance of the end of the foam in each column, in meters.
     * @param columnSize The width of a column, in meters.
     */
    public void findSides(double[] breaks, double[] ends, double columnSize)
    {
        findSides(breaks, ends, columnSize, 0, side.length);
    }

    /**
     * Find the sides of the foam in a part of the columns, the others left as they are.
     * 
     * @param breaks The distance of the break from the shoreline in each column, in meters.
     * @param ends The distance of the end of the foam in each column, in meters.
     * @param columnSize The width of a column, in meters.
     * @param from The first column.
     * @param end The column after the last one.
     */
    public void findSides(double[] breaks, double[] ends, double columnSize, int from, int end)
    {
        final double step = columnSize / Tuning.VIEW_FOAM_SIDE;
        double way = 1.0;
        for (int column = from; column < end; column++)
        {
            way = isJump(breaks, column, from) || isJump(ends, column, from) ? 0.0 : Math.min(1.0, way + step);
            side[column] = way;
        }
        for (int column = end - 2; column >= from; column--)
        {
            // a jump is told by the column after it: the one before is at the side too
            final boolean jump = isJump(breaks, column + 1, from) || isJump(ends, column + 1, from);
            side[column] = jump ? 0.0 : Math.min(side[column], side[column + 1] + step);
        }
    }

    /**
     * Check if a place jumps from the column before to a column.
     * 
     * @param places The distance from the shoreline in each column, in meters.
     * @param column The column.
     * @param from The first column looked at, that has none before it.
     * @return <code>true</code> if it jumps.
     */
    private static boolean isJump(double[] places, int column, int from)
    {
        return column > from && Math.abs(places[column] - places[column - 1]) > Tuning.VIEW_FOAM_SIDE;
    }

    /**
     * Get the wave.
     * 
     * @return The wave.
     */
    public Wave getWave()
    {
        return wave;
    }

    /**
     * Get the number of the wave among those that came in the session.
     * 
     * @return The number, from 0.
     */
    public int getRank()
    {
        return rank;
    }

    /**
     * Get the time the wave breaks in a column.
     * 
     * @param column The column.
     * @return The time, in seconds.
     */
    public double getBreakAt(int column)
    {
        return breakAt[column];
    }

    /**
     * Get the time the foam ends in a column.
     * 
     * @param column The column.
     * @return The time, in seconds.
     */
    public double getEndAt(int column)
    {
        return endAt[column];
    }

    /**
     * Get the time the wave reaches the edge of the water in a column.
     * 
     * @param column The column.
     * @return The time, in seconds.
     */
    public double getEdgeAt(int column)
    {
        return edgeAt[column];
    }

    /**
     * Get the way of a column to the closest side of the foam.
     * 
     * @param column The column.
     * @return The way, from 0 at the side to 1 where it is far.
     */
    public double getSide(int column)
    {
        return side[column];
    }

    /**
     * Check if the wave runs without foam in a column: before it breaks, or behind a bar.
     * 
     * @param column The column.
     * @param time The time since the wave crossed the outer line there, in seconds.
     * @return <code>true</code> if it runs without foam.
     */
    public boolean isLine(int column, double time)
    {
        return time >= 0.0 && time < breakAt[column] || time >= endAt[column] && time < edgeAt[column];
    }

    /**
     * Check if the front of the wave is foam in a column.
     * 
     * @param column The column.
     * @param time The time since the wave crossed the outer line there, in seconds.
     * @return <code>true</code> if broken.
     */
    public boolean isBroken(int column, double time)
    {
        return time >= breakAt[column] && time < endAt[column];
    }

    /**
     * Get the height of the wave in a column. It grows up to the break, then falls in the foam; behind a bar only a
     * part is left, that vanishes at the edge.
     * 
     * @param column The column.
     * @param time The time since the wave crossed the outer line there, in seconds.
     * @return The height, in meters.
     */
    public double getHeight(int column, double time)
    {
        final double part;
        if (time < breakAt[column])
        {
            // one that is broken as it comes has no way to rise on
            final double way = breakAt[column] > 0.0 ? Math.max(0.0, time) / breakAt[column] : 0.0;
            part = Values.lerp(Tuning.VIEW_LINE_OUTER, 1.0, way * way);
        }
        else
        {
            final double foam = Math.min(time, endAt[column]) - breakAt[column];
            final double broken = Values.lerp(1.0,
                                              Tuning.VIEW_FOAM_LEFT,
                                              Math.min(1.0, foam / Tuning.VIEW_FOAM_LIFE));
            final double left = Math.min(1.0, (edgeAt[column] - time) / Tuning.VIEW_REFORMED_SECONDS);
            part = isLine(column, time) ? broken * Tuning.VIEW_REFORMED * left : broken;
        }
        return wave.height() * part;
    }

    /**
     * Get the time the foam stays on the water behind the wave.
     * 
     * @return The time, in seconds.
     */
    public double getFoamSeconds()
    {
        return Tuning.VIEW_FOAM_SECONDS * Curve.clamp(wave.height() / Tuning.VIEW_FOAM_HEIGHT,
                                                      FOAM_SHORTEST,
                                                      FOAM_LONGEST);
    }
}
