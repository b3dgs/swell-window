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

import java.util.Arrays;

/**
 * The line of a wave across the columns, for a frame: the row of each of them, and the rows its two sides have for the
 * line to go on from column to column without a step.
 */
final class WaveLine
{
    /** The row of each column, not a number where the line is not. */
    private final double[] rows;
    /** The rows between two columns from which they are not the same line. */
    private final double apart;
    /** The kind of each column: only those of the same kind are the same line. */
    private final int[] kinds;

    /**
     * Create a line without any column.
     * 
     * @param columns The number of columns of the waves.
     * @param apart The rows between two columns from which they are not the same line.
     */
    WaveLine(int columns, double apart)
    {
        super();
        this.apart = apart;
        rows = new double[columns];
        kinds = new int[columns];
        Arrays.fill(rows, Double.NaN);
    }

    /**
     * Set the row of a column.
     * 
     * @param column The column.
     * @param row The row on the beach, in pixels.
     * @param kind The kind of the column.
     */
    void set(int column, double row, int kind)
    {
        rows[column] = row;
        kinds[column] = kind;
    }

    /**
     * Take a column out of the line.
     * 
     * @param column The column.
     */
    void clear(int column)
    {
        rows[column] = Double.NaN;
    }

    /**
     * Check if a column is in the line.
     * 
     * @param column The column.
     * @return <code>true</code> if so.
     */
    boolean has(int column)
    {
        return !Double.isNaN(rows[column]);
    }

    /**
     * Get the row of the left side of a column of the line.
     * 
     * @param column The column.
     * @return The row on the beach, in pixels.
     */
    double getLeft(int column)
    {
        return getSide(column, column - 1);
    }

    /**
     * Get the row of the right side of a column of the line.
     * 
     * @param column The column.
     * @return The row on the beach, in pixels.
     */
    double getRight(int column)
    {
        return getSide(column, column + 1);
    }

    /**
     * Get the row of a side of a column: half way to the column beside it, or the one of the column where the line
     * ends.
     * 
     * @param column The column.
     * @param beside The column on this side, that may be out of the beach.
     * @return The row on the beach, in pixels.
     */
    private double getSide(int column, int beside)
    {
        final double row = rows[column];
        return isJoined(column, beside) ? (row + rows[beside]) / 2.0 : row;
    }

    /**
     * Check if two neighbor columns are the same line.
     * 
     * @param column The column.
     * @param beside The other one, that may be out of the beach.
     * @return <code>true</code> if so.
     */
    private boolean isJoined(int column, int beside)
    {
        return beside >= 0
               && beside < rows.length
               && kinds[beside] == kinds[column]
               && Math.abs(rows[beside] - rows[column]) < apart;
    }
}
