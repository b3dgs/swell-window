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

import com.b3dgs.lionengine.Values;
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
    /** Columns that get shorter where the board turned back, each side of the turn. */
    private static final int TURN_COLUMNS = 4;
    /** Rows cut of the farthest one, that are nearly empty. */
    private static final int TURN_CUT = 10;
    /** Rows cut more of each one nearer to the turn. */
    private static final int TURN_CUT_MORE = 6;
    /** Part of its time after which a steep part of the trail, in pieces, is gone. */
    private static final double STEEP_LIFE = 0.5;
    /** Columns the board has to come back by for a turn. */
    private static final int TURN_LEAST = 8;
    /** Places looked at before the end of a turn, for those near where the board turned back. */
    private static final int TURN_PLACES = 96;
    /** No turn yet: far from any column, on both sides. */
    private static final long NOWHERE = Long.MAX_VALUE / 2L;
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
    /** The rows cut of each place, near where the board turned back. */
    private final int[] cuts = new int[SIZE];
    /** The way the board goes along the wave, 1 or -1, 0 before its first column. */
    private long way;
    /** The farthest column it went to that way. */
    private long farthest;
    /** The column where the board turned back the last time. */
    private long turnedAt = NOWHERE;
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
        way = 0L;
        turnedAt = NOWHERE;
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
            add(last + sense * step, Values.lerp(lastHeight, height, step / (double) count), at);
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
        follow(column);
        columns[next] = column;
        heights[next] = height;
        times[next] = time;
        cuts[next] = getCut(column);
        next = (next + 1) % SIZE;
    }

    /**
     * Follow the way of the board along the wave: where it turned back, the trail ends in a point and not on a straight
     * edge. It has to come back by some columns: the tail moves a little with each change of its heading.
     * 
     * @param column The next column.
     */
    private void follow(long column)
    {
        if (way == 0L)
        {
            way = Long.signum(column - last);
            farthest = column;
        }
        else if ((column - farthest) * way > 0L)
        {
            farthest = column;
        }
        else if ((farthest - column) * way > TURN_LEAST)
        {
            turnedAt = farthest;
            for (int back = 1; back <= TURN_PLACES; back++)
            {
                final int index = Math.floorMod(next - back, SIZE);
                cuts[index] = Math.max(cuts[index], getCut(columns[index]));
            }
            way = -way;
            farthest = column;
        }
    }

    /**
     * Get the rows cut of a column, by how near it is to where the board turned back.
     * 
     * @param column The column on the wave.
     * @return The rows, 0 far from it.
     */
    private int getCut(long column)
    {
        final long away = Math.abs(turnedAt - column);
        return away < TURN_COLUMNS ? TURN_CUT + TURN_CUT_MORE * (int) (TURN_COLUMNS - 1 - away) : 0;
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
        final long width = piece.sheet().getCellWidth();
        double before = Double.NaN;
        boolean gone = false;
        for (int rank = 0; rank < SIZE; rank++)
        {
            final int index = (next + rank) % SIZE;
            final double age = time - times[index];
            final int x = (int) (columns[index] * FrontRun.WIDTH - middle) + FrontTuning.SURFER;
            if (isSeen(age, x))
            {
                final double row = Math.rint(shape.getSpot(x, heights[index]) + UNDER - ROWS / 2.0);
                final double part = Math.max(0.0, age) / FrontTuning.TRAIL_SECONDS;
                final double from = Double.isNaN(before) ? row : before;
                final Steps steps = new Steps((int) Math.floorMod(columns[index] * FrontRun.WIDTH, width),
                                              Curve.clamp((int) (Math.abs(row - from) / STEEP), 1, MOST),
                                              cuts[index]);
                gone = isGone(steps, part, gone);
                if (!gone)
                {
                    pen.take(piece, getAge(steps, part) * piece.getSeconds());
                    renderColumn(pen, x, from, row, steps);
                }
                before = row;
            }
            else
            {
                before = Double.NaN;
            }
        }
    }

    /**
     * Check if a column of the trail is seen.
     * 
     * @param age Its age, in seconds.
     * @param x The column, in pixels.
     * @return <code>true</code> if young enough and in the frame.
     */
    private static boolean isSeen(double age, int x)
    {
        return age < FrontTuning.TRAIL_SECONDS && x >= 0 && x <= FrontTuning.WIDTH;
    }

    /**
     * Check if a column has faded: a steep one early, and what is left of a turn between two steep parts with them.
     * 
     * @param steps The pieces of the column.
     * @param part The part of its life gone, from 0 to 1.
     * @param gone <code>true</code> if the column before it has faded.
     * @return <code>true</code> if not drawn.
     */
    private static boolean isGone(Steps steps, double part, boolean gone)
    {
        if (steps.count() > 1)
        {
            return part >= STEEP_LIFE;
        }
        return gone && steps.cut() > 0;
    }

    /**
     * Get the age drawn of a column: a steep one keeps the fresh trail.
     * 
     * @param steps The pieces of the column.
     * @param part The part of its life gone, from 0 to 1.
     * @return The age drawn, from 0 to 1.
     */
    private static double getAge(Steps steps, double part)
    {
        return steps.count() > 1 ? 0.0 : part;
    }

    /**
     * Draw a column, shorter near where the board turned back. Where the board went nearly straight up or down, it is
     * made of pieces over each other from the column before it, of the fresh trail alone, that hides where each of them
     * ends.
     * 
     * @param pen What lays the pieces, with the cell taken.
     * @param x The column, in pixels.
     * @param from The row of the column before it, in pixels.
     * @param to The row, in pixels.
     * @param steps The pieces.
     */
    private static void renderColumn(FrontPen pen, int x, double from, double to, Steps steps)
    {
        final boolean wide = steps.count() > 1 && steps.cut() == 0;
        final int width = wide ? WIDE : FrontRun.WIDTH;
        final int half = steps.cut() / 2;
        for (int step = 1; step <= steps.count(); step++)
        {
            pen.lay(wide ? Math.min(steps.left(), WIDE_LAST) : steps.left(),
                    TOP + half,
                    width,
                    ROWS - steps.cut(),
                    x - (width - FrontRun.WIDTH) / 2,
                    Math.rint(Values.lerp(from, to, step / (double) steps.count())) + half);
        }
    }

    /**
     * The pieces of a column.
     * 
     * @param left The first column of the cell.
     * @param count The number of pieces, over 1 where the trail is steep.
     * @param cut The rows cut of each of them.
     */
    private record Steps(int left, int count, int cut)
    {
        // Values only.
    }
}
