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
 * water and fade. They are kept in the order of the ride, so a surfer that turns back crosses its own trail.
 */
public final class FrontTrail
{
    /** Places kept. */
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
    /** Change of the height from which a board that goes straight up or down leaves a place. */
    private static final double CLIMB = 0.03;
    /** Width of those pieces, in pixels: a trail that goes straight up or down is as wide as another. */
    private static final int WIDE = 8;
    /** Last column of a cell where such a piece starts. */
    private static final int WIDE_LAST = 88;

    /** The columns on the wave, in the order of the ride, from {@link #next} on round the array. */
    private final long[] columns = new long[SIZE];
    /** The heights on the face. */
    private final double[] heights = new double[SIZE];
    /** The times the board went by, in seconds. */
    private final double[] times = new double[SIZE];
    /** The rank of the next place. */
    private int next;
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
            add(last + sense * step, Curve.mix(lastHeight, height, step / (double) count), at);
        }
        if (count > 0)
        {
            last = tail;
            lastHeight = height;
        }
        else if (Math.abs(height - lastHeight) >= CLIMB)
        {
            add(tail, height, at);
            lastHeight = height;
        }
    }

    /**
     * Keep a place the board went by.
     * 
     * @param column The column on the wave.
     * @param height The height on the face.
     * @param time The time, in seconds.
     */
    private void add(long column, double height, double time)
    {
        columns[next] = column;
        heights[next] = height;
        times[next] = time;
        next = (next + 1) % SIZE;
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
        final double seconds = piece.getSeconds();
        final long width = piece.sheet().getCellWidth();
        double before = Double.NaN;
        for (int rank = 0; rank < SIZE; rank++)
        {
            final int index = (next + rank) % SIZE;
            final double age = time - times[index];
            final int x = (int) (columns[index] * FrontRun.WIDTH - middle) + FrontTuning.SURFER;
            if (age < FrontTuning.TRAIL_SECONDS && x >= 0 && x <= FrontTuning.WIDTH)
            {
                final double row = Math.rint(shape.getSpot(x, heights[index]) + UNDER - ROWS / 2.0);
                pen.take(piece, Math.max(0.0, age) / FrontTuning.TRAIL_SECONDS * seconds);
                final int left = (int) Math.floorMod(columns[index] * FrontRun.WIDTH, width);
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
