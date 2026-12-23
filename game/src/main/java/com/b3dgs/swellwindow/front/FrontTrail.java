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
package com.b3dgs.swellwindow.front;

import java.util.Arrays;

import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.ride.Manoeuvre;
import com.b3dgs.swellwindow.ride.Ride;

/**
 * The trail the board leaves on the face: the heights it went by, each at its place on the wave, that go away with the
 * water and fade.
 */
public final class FrontTrail
{
    /** Columns kept. */
    private static final int SIZE = 512;
    /** Way of the tail of the board behind its middle, in pixels. */
    private static final double TAIL = 26.0;
    /** Part of the speed along the wave from which the board points along it. */
    private static final double POINTS = 0.5;
    /** Rows of the middle of the trail under the middle of the board. */
    private static final int UNDER = 2;
    /** First row laid of a cell. */
    private static final int TOP = 32;
    /** Rows laid of a cell, the trail in the middle. */
    private static final int ROWS = 32;
    /** Rows between two neighbor columns from which pieces are laid between them. */
    private static final int STEEP = 3;
    /** Most pieces laid in a column. */
    private static final int MOST = 12;
    /** Width of those pieces, in pixels: a trail that goes straight up or down is as wide as another. */
    private static final int WIDE = 8;
    /** Last column of a cell where such a piece starts. */
    private static final int WIDE_LAST = 88;

    /** The columns on the wave, by their rank in the round. */
    private final long[] columns = new long[SIZE];
    /** The heights on the face. */
    private final double[] heights = new double[SIZE];
    /** The times the board went by, in seconds. */
    private final double[] times = new double[SIZE];
    /** The column of the tail at the last step. */
    private long last;
    /** The height at the last step. */
    private double lastHeight;

    /**
     * Create without any trail.
     */
    public FrontTrail()
    {
        super();
    }

    /**
     * Get the column of the tail of the board.
     * 
     * @param scroll The way of the surfer along the wave, in pixels.
     * @param heading The part of its speed along the wave, from -1 to 1.
     * @return The column on the wave.
     */
    private static long getTail(double scroll, double heading)
    {
        final double back = TAIL * Curve.clamp(heading / POINTS, -1.0, 1.0);
        return Math.round((scroll - back) / FrontRun.WIDTH);
    }

    /**
     * Start with the water as it is.
     * 
     * @param scroll The way of the surfer along the wave, in pixels.
     * @param ride The ride.
     */
    public void start(double scroll, Ride ride)
    {
        Arrays.fill(times, Double.NEGATIVE_INFINITY);
        last = getTail(scroll, ride.getHeading());
        lastHeight = ride.getHeight();
    }

    /**
     * Follow the board for a step.
     * 
     * @param time The time at the end of the step, in seconds.
     * @param scroll The way of the surfer along the wave, in pixels.
     * @param ride The ride.
     */
    public void update(double time, double scroll, Ride ride)
    {
        final long tail = getTail(scroll, ride.getHeading());
        final double height = ride.getHeight();
        final long count = Math.min(SIZE, Math.abs(tail - last));
        final long sense = Long.signum(tail - last);
        // a board in the air leaves nothing
        final boolean flying = height > 1.0 && ride.getManoeuvre().filter(Manoeuvre.AERIAL::equals).isPresent();
        final double at = flying ? Double.NEGATIVE_INFINITY : time;
        for (long step = 1; step <= count; step++)
        {
            final long column = last + sense * step;
            final int index = getIndex(column);
            columns[index] = column;
            heights[index] = Curve.mix(lastHeight, height, step / (double) count);
            times[index] = at;
        }
        last = tail;
        lastHeight = height;
    }

    /**
     * Get the rank of a column in the round.
     * 
     * @param column The column on the wave.
     * @return The rank.
     */
    private static int getIndex(long column)
    {
        return (int) Math.floorMod(column, (long) SIZE);
    }

    /**
     * Get the age of the trail at a column.
     * 
     * @param column The column on the wave.
     * @param time The time, in seconds.
     * @return The age, in seconds, infinite without any trail.
     */
    private double getAge(long column, double time)
    {
        final int index = getIndex(column);
        return columns[index] == column ? time - times[index] : Double.POSITIVE_INFINITY;
    }

    /**
     * Draw the trail.
     * 
     * @param piece Its cells, by age.
     * @param pen What lays them.
     * @param shape The lines of the wave.
     * @param time The time, in seconds.
     * @param scroll The way of the surfer along the wave, in pixels.
     */
    void render(FrontPiece piece, FrontPen pen, FrontShape shape, double time, double scroll)
    {
        final long middle = Math.round(scroll);
        final long first = Math.floorDiv(middle - FrontTuning.SURFER, (long) FrontRun.WIDTH);
        final double seconds = piece.getSeconds();
        final long width = piece.sheet().getCellWidth();
        double before = Double.NaN;
        for (long column = first; column <= first + FrontTuning.WIDTH / FrontRun.WIDTH; column++)
        {
            final double age = getAge(column, time);
            if (age < FrontTuning.TRAIL_SECONDS)
            {
                final int x = (int) (column * FrontRun.WIDTH - middle) + FrontTuning.SURFER;
                final double row = Math.rint(shape.getSpot(x, heights[getIndex(column)]) + UNDER - ROWS / 2.0);
                pen.take(piece, Math.max(0.0, age) / FrontTuning.TRAIL_SECONDS * seconds);
                final int left = (int) Math.floorMod(column * FrontRun.WIDTH, width);
                renderColumn(pen, x, Double.isNaN(before) ? row : before, row, left);
                before = row;
            }
            else
            {
                before = Double.NaN;
            }
        }
    }

    /**
     * Draw a column of the trail, that joins the one before it.
     * 
     * @param pen What lays the pieces, with the cell taken.
     * @param x The column, in pixels.
     * @param from The row of the column before it, in pixels.
     * @param to The row, in pixels.
     * @param left The first column of the cell.
     */
    private static void renderColumn(FrontPen pen, int x, double from, double to, int left)
    {
        final int steps = Curve.clamp((int) (Math.abs(to - from) / STEEP), 1, MOST);
        final boolean steep = steps > 1;
        final int width = steep ? WIDE : FrontRun.WIDTH;
        for (int step = 1; step <= steps; step++)
        {
            pen.lay(steep ? Math.min(left, WIDE_LAST) : left,
                    TOP,
                    width,
                    ROWS,
                    x - (width - FrontRun.WIDTH) / 2,
                    Math.rint(Curve.mix(from, to, step / (double) steps)));
        }
    }
}
