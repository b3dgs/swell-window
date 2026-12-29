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

/**
 * Rows of a side of a wave from column to column, as long as one straight line shows them all: a mesh then needs its
 * two ends only.
 */
final class WaveLean
{
    /** The most rows between a column and the straight line that shows it, in pixels: less than the eye sees. */
    static final double LARGEST_GAP = 0.25;

    /** The row at the start. */
    private double from;
    /** The row at the end. */
    private double to;
    /** The smallest rise by pixel that shows every row up to now. */
    private double least;
    /** The largest one. */
    private double most;

    /**
     * Create a line without length.
     */
    WaveLean()
    {
        super();
    }

    /**
     * Start a line.
     * 
     * @param row The row at the start.
     */
    void start(double row)
    {
        from = row;
        to = row;
        least = Double.NEGATIVE_INFINITY;
        most = Double.POSITIVE_INFINITY;
    }

    /**
     * Check if a straight line from the start to a further row shows the rows between them.
     * 
     * @param row The row.
     * @param length The pixels from the start to it, positive.
     * @return <code>true</code> if so.
     */
    boolean isStraight(double row, double length)
    {
        final double rise = (row - from) / length;
        return rise >= least && rise <= most;
    }

    /**
     * Go on to a further row.
     * 
     * @param row The row.
     * @param length The pixels from the start to it, positive.
     */
    void extend(double row, double length)
    {
        to = row;
        least = Math.max(least, (row - LARGEST_GAP - from) / length);
        most = Math.min(most, (row + LARGEST_GAP - from) / length);
    }

    /**
     * Get the row at the start.
     * 
     * @return The row.
     */
    double getFrom()
    {
        return from;
    }

    /**
     * Get the row at the end.
     * 
     * @return The row.
     */
    double getTo()
    {
        return to;
    }
}
