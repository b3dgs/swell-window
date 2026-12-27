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

import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewScale;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.sea.Breaker;

/**
 * Draws the waves over the beach from the sheet {@code sprites/waves.png}, whose layout is in its generator: the foam
 * left behind, the lines of the swell, the foam fronts, then the swash. Each strip of the sheet is cut in the columns
 * of the {@link WaveField}, at the pixel; the neighbor columns at the same height are drawn at once. A front gets
 * thinner in its last columns, down to a thread, and one of a few columns is not drawn yet.
 */
public final class WavePainter implements AutoCloseable
{
    /** The sheet. */
    private static final ResourceKey SHEET = new ResourceKey("sprites/waves.png");
    /** Sizes of the lines and of the fronts. */
    private static final int SIZES = 8;
    /** Rows of the strip of a line or of a front. */
    public static final int ROWS = 24;
    /** Row of the crest in its strip. */
    static final int CREST = 18;
    /** Ages of the foam left behind. */
    private static final int TRAIL_AGES = 5;
    /** Rows of the foam left behind. */
    private static final int TRAIL_ROWS = 128;
    /** Ages of the swash. */
    private static final int SWASH_AGES = 4;
    /** Rows of the strip of the swash. */
    private static final int SWASH_ROWS = 12;
    /** Row of the edge of the water in the strip of the swash. */
    private static final int SWASH_EDGE = 8;
    /** First row of the fronts. */
    private static final int FRONTS = SIZES * ROWS;
    /** First row of the foam left behind. */
    private static final int TRAILS = FRONTS + SIZES * ROWS;
    /** First row of the swash. */
    private static final int SWASHES = TRAILS + TRAIL_AGES * TRAIL_ROWS;
    /** Columns of a thread at each end of a front, over the line of the wave: one row of foam, then two. */
    private static final int TIP_COLUMNS = 2;
    /** Time after it breaks for which the line of the wave shows under the end of a front, in seconds. */
    private static final double LINE_SECONDS = 0.4;
    /** Columns from the end of a front to where it is whole. */
    private static final int WHOLE_COLUMNS = 5;
    /** Fewest columns of a front: under it, the wave is still a line. */
    private static final int FEWEST_COLUMNS = 3;
    /** Pixels between the patterns of a wave and of the next one, alongshore. */
    static final int SHIFT_X = 89;
    /** Pixels between the patterns of a wave and of the next one, across the shore. */
    private static final int SHIFT_Y = 47;

    /** The waves. */
    private final WaveField field;
    /** The lines of the waves far out. */
    private final FarLines far;
    /** The height of the beach, as high as the view without zoom, in pixels. */
    private final int beachHeight;
    /** The image of the sheet. */
    private final Image image;
    /** The columns drawn at once of each part of a wave at the same place. */
    private final WaveRun[] runs = new WaveRun[TRAIL_AGES];
    /** The columns of foam up to each column of a wave, itself included, from the left, 0 where it is not broken. */
    private final int[] fromLeft;
    /** The same, from the right. */
    private final int[] fromRight;
    /** The first column in the view. */
    private int first;
    /** The column after the last one in the view. */
    private int end;
    /** The first row in the view, in pixels from the outer limit. */
    private int viewTop;
    /** The row after the last one in the view, in pixels from the outer limit. */
    private int viewBottom;

    /**
     * Create a painter.
     * 
     * @param images The images of the game.
     * @param field The waves.
     * @param beachHeight The height of the beach, as high as the view without zoom, in pixels.
     */
    public WavePainter(ImageCache images, WaveField field, int beachHeight)
    {
        super();
        this.field = field;
        this.beachHeight = beachHeight;
        far = new FarLines(field, beachHeight);
        image = images.load(SHEET);
        fromLeft = new int[field.getColumns()];
        fromRight = new int[field.getColumns()];
        for (int age = 0; age < runs.length; age++)
        {
            runs[age] = new WaveRun(image);
        }
    }

    /**
     * Get the first column of the waves in the view.
     * 
     * @param window The part of the beach in view.
     * @return The column of the {@link WaveField}.
     */
    private static int getFirst(ViewWindow window)
    {
        return window.getLeft() / Tuning.VIEW_WAVE_COLUMN;
    }

    /**
     * Get the column of the waves after the last one in the view.
     * 
     * @param window The part of the beach in view.
     * @return The column of the {@link WaveField}.
     */
    private int getEnd(ViewWindow window)
    {
        final int last = window.getLeft() + window.getWidth() - 1;
        return Math.min(field.getColumns(), last / Tuning.VIEW_WAVE_COLUMN + 1);
    }

    /**
     * Get the distance from the shoreline of a row.
     * 
     * @param row The row, in pixels from the outer limit.
     * @return The distance, in meters, positive toward the ocean.
     */
    private double toPlace(int row)
    {
        return ViewScale.toPlace(row, beachHeight);
    }

    /**
     * Count the waves that have a part without foam in the view.
     * 
     * @param window The part of the beach in view.
     * @return The number of waves.
     */
    public int countLines(ViewWindow window)
    {
        final int from = getFirst(window);
        final int to = getEnd(window);
        final double high = toPlace(window.getTop());
        return field.countLines(from, to, toPlace(window.getTop() + window.getHeight()), high)
               + far.count(from, to, high);
    }

    /**
     * Count the waves that have a broken part in the view.
     * 
     * @param window The part of the beach in view.
     * @return The number of waves.
     */
    public int countBroken(ViewWindow window)
    {
        return field.countBroken(getFirst(window),
                                 getEnd(window),
                                 toPlace(window.getTop() + window.getHeight()),
                                 toPlace(window.getTop()));
    }

    /**
     * Draw the waves.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     */
    public void render(CommandBuffer commands, ViewWindow window)
    {
        first = getFirst(window);
        end = getEnd(window);
        viewTop = window.getTop();
        viewBottom = viewTop + window.getHeight();
        for (final WaveRun run : runs)
        {
            run.look(window.getLeft(), viewTop);
        }
        // all the foam left behind is under all the crests
        renderTrails(commands);
        renderCrests(commands);
    }

    /**
     * Draw the foam left behind by all the waves.
     * 
     * @param commands The frame to fill.
     */
    private void renderTrails(CommandBuffer commands)
    {
        for (final Breaker breaker : field.getBreakers())
        {
            renderTrail(commands, breaker);
        }
    }

    /**
     * Draw the crests of all the waves.
     * 
     * @param commands The frame to fill.
     */
    private void renderCrests(CommandBuffer commands)
    {
        for (final Breaker breaker : field.getBreakers())
        {
            renderCrest(commands, breaker);
        }
        far.render(commands, runs[0], first, end, viewTop);
    }

    /**
     * Draw the foam a wave has left on the water, older and thinner from its front to where it broke.
     * 
     * @param commands The frame to fill.
     * @param breaker The wave.
     */
    private void renderTrail(CommandBuffer commands, Breaker breaker)
    {
        final double seconds = breaker.getFoamSeconds();
        for (int age = 0; age < TRAIL_AGES; age++)
        {
            runs[age].start(breaker.getRank() * SHIFT_X, breaker.getRank() * SHIFT_Y, TRAIL_ROWS);
        }
        measureFronts(breaker);
        for (int column = first; column < end; column++)
        {
            final double since = field.getSince(breaker, column);
            final double broken = getTrailStart(breaker, column, since);
            // near its side the foam is thinner, as if older
            final double older = (1.0 - breaker.getSide(column)) * seconds;
            double to = Math.min(since, breaker.getEndAt(column));
            for (int age = 0; age < TRAIL_AGES; age++)
            {
                final double from = Math.max(broken, since - Math.max(0.0, (age + 1) * seconds / TRAIL_AGES - older));
                if (from < to)
                {
                    final int top = Math.max(viewTop, toStep(field.getPlace(column, from)));
                    final int bottom = Math.min(viewBottom, toStep(field.getPlace(column, to)));
                    runs[age].add(commands, column, TRAILS + age * TRAIL_ROWS, top, bottom - top);
                    to = from;
                }
                else
                {
                    runs[age].end(commands);
                }
            }
        }
        for (final WaveRun run : runs)
        {
            run.end(commands);
        }
    }

    /**
     * Get the time from which a wave left its foam in a column: when it broke, or later near an end of its front, where
     * the foam left behind gets shorter with it.
     * 
     * @param breaker The wave.
     * @param column The column.
     * @param since The time since the wave crossed the outer line there, in seconds.
     * @return The time, in seconds since then.
     */
    private double getTrailStart(Breaker breaker, int column, double since)
    {
        final double broken = breaker.getBreakAt(column);
        final int way = getWay(column);
        return way > 0 && way < WHOLE_COLUMNS ? since - (since - broken) * way / WHOLE_COLUMNS : broken;
    }

    /**
     * Draw the crest of a wave: a line of darker water, a front of foam, or its swash on the sand.
     * 
     * @param commands The frame to fill.
     * @param breaker The wave.
     */
    private void renderCrest(CommandBuffer commands, Breaker breaker)
    {
        final WaveRun run = runs[0];
        run.start(breaker.getRank() * SHIFT_X, 0, ROWS);
        measureFronts(breaker);
        renderEnds(commands, run, breaker);
        for (int column = first; column < end; column++)
        {
            final double since = field.getSince(breaker, column);
            final double height = breaker.getHeight(column, since);
            if (getWay(column) > 0)
            {
                final double rise = since - breaker.getBreakAt(column);
                final double full = Math.min(1.0, (1.0 + rise) / (1.0 + Tuning.VIEW_FOAM_RISE));
                final double size = height * full * (1.0 + breaker.getSide(column)) / 2.0;
                addFront(commands, run, column, size, since);
            }
            else if (breaker.isLine(column, since) || breaker.isBroken(column, since))
            {
                addCrest(commands, run, column, toSize(height) * ROWS, since);
            }
            else
            {
                // the swash never joins the front beside it
                endUnless(commands, run, run.getStrip() >= SWASHES);
                addSwash(commands, run, column, since - breaker.getEdgeAt(column), height, breaker);
            }
        }
        run.end(commands);
    }

    /**
     * Measure the fronts of a wave: the columns of foam on each side of each column in the view, as far as a front is
     * whole. The ends of the beach are no ends of a front.
     * 
     * @param breaker The wave.
     */
    private void measureFronts(Breaker breaker)
    {
        final int from = Math.max(0, first - WHOLE_COLUMNS);
        final int to = Math.min(field.getColumns(), end + WHOLE_COLUMNS);
        int foam = WHOLE_COLUMNS;
        for (int column = from; column < to; column++)
        {
            foam = breaker.isBroken(column, field.getSince(breaker, column)) ? foam + 1 : 0;
            fromLeft[column] = foam;
        }
        foam = WHOLE_COLUMNS;
        for (int column = to - 1; column >= from; column--)
        {
            foam = fromLeft[column] > 0 ? foam + 1 : 0;
            fromRight[column] = foam;
        }
    }

    /**
     * Get the columns from one of a front to its closest end.
     * 
     * @param column The column.
     * @return The columns, from 1 at the end, 0 out of a front.
     */
    private int getWay(int column)
    {
        final boolean front = fromLeft[column] + fromRight[column] > FEWEST_COLUMNS;
        return front ? Math.min(fromLeft[column], fromRight[column]) : 0;
    }

    /**
     * Draw the line of a wave under the ends of its fronts, whose threads do not hide it.
     * 
     * @param commands The frame.
     * @param run The columns drawn at once, empty before and after.
     * @param breaker The wave.
     */
    private void renderEnds(CommandBuffer commands, WaveRun run, Breaker breaker)
    {
        for (int column = first; column < end; column++)
        {
            final int way = getWay(column);
            final double since = field.getSince(breaker, column);
            // the foam left behind already hides the line of a column broken for a while
            if (way > 0 && way <= TIP_COLUMNS && since - breaker.getBreakAt(column) < LINE_SECONDS)
            {
                addCrest(commands, run, column, toSize(breaker.getHeight(column, since)) * ROWS, since);
            }
            else
            {
                run.end(commands);
            }
        }
        run.end(commands);
    }

    /**
     * Add a column of a front, whole or thinner near its ends.
     * 
     * @param commands The frame.
     * @param run The columns drawn at once.
     * @param column The column.
     * @param size The height of the foam, in meters.
     * @param since The time since the wave crossed the outer line there, in seconds.
     */
    private void addFront(CommandBuffer commands, WaveRun run, int column, double size, double since)
    {
        final int way = getWay(column);
        if (way <= TIP_COLUMNS)
        {
            // the lowest rows of the smallest front
            addCrest(commands, run, column, new Slice(FRONTS, CREST + 1 - way, way), since);
        }
        else
        {
            final double part = Math.min(1.0, (way - TIP_COLUMNS) / (double) (WHOLE_COLUMNS - TIP_COLUMNS));
            addCrest(commands, run, column, FRONTS + toSize(size * part) * ROWS, since);
        }
    }

    /**
     * Add a column of a crest.
     * 
     * @param commands The frame to fill.
     * @param run The columns drawn at once.
     * @param column The column.
     * @param strip The first row of its strip in the sheet.
     * @param since The time since the wave crossed the outer line there, in seconds.
     */
    private void addCrest(CommandBuffer commands, WaveRun run, int column, int strip, double since)
    {
        addCrest(commands, run, column, new Slice(strip, 0, ROWS), since);
    }

    /**
     * Add a column of a part of a crest.
     * 
     * @param commands The frame to fill.
     * @param run The columns drawn at once.
     * @param column The column.
     * @param slice The rows of its strip.
     * @param since The time since the wave crossed the outer line there, in seconds.
     */
    private void addCrest(CommandBuffer commands, WaveRun run, int column, Slice slice, double since)
    {
        final int row = toRow(field.getPlace(column, since)) - CREST;
        endUnless(commands, run, run.getStrip() < SWASHES);
        if (row > viewTop - ROWS && row < viewBottom)
        {
            run.add(commands, column, slice.strip() + slice.from(), row + slice.from(), slice.count());
        }
        else
        {
            run.end(commands);
        }
    }

    /**
     * Draw the columns of a run unless the next one may go on with them.
     * 
     * @param commands The frame to fill.
     * @param run The columns drawn at once.
     * @param same <code>true</code> if the next column is of the same part of the wave.
     */
    private static void endUnless(CommandBuffer commands, WaveRun run, boolean same)
    {
        if (!same)
        {
            run.end(commands);
        }
    }

    /**
     * Add a column of the swash: it runs up the sand, then slips back and vanishes.
     * 
     * @param commands The frame to fill.
     * @param run The columns drawn at once.
     * @param column The column.
     * @param time The time since the wave reached the edge of the water, in seconds.
     * @param height The height it has there, in meters.
     * @param breaker The wave.
     */
    private void addSwash(CommandBuffer commands, WaveRun run, int column, double time, double height, Breaker breaker)
    {
        if (time < 0.0 || time >= Tuning.VIEW_SWASH_SECONDS)
        {
            run.end(commands);
            return;
        }
        final double way = time / Tuning.VIEW_SWASH_SECONDS;
        final double reach = Tuning.VIEW_SWASH * height * getSwash(way);
        final int age = (int) (way * SWASH_AGES);
        final double edge = field.getPlace(column, breaker.getEdgeAt(column));
        run.add(commands, column, SWASHES + age * SWASH_ROWS, toRow(edge - reach) - SWASH_EDGE, SWASH_ROWS);
    }

    /**
     * Get the reach of the swash: fast up, slower and slower, then a part of the way back.
     * 
     * @param way The time over the duration of the swash, from 0 to 1.
     * @return The part of its longest reach, from 0 to 1.
     */
    private static double getSwash(double way)
    {
        final double left = 1.0 - way / Tuning.VIEW_SWASH_RISE;
        return way < Tuning.VIEW_SWASH_RISE ? 1.0 - left * left
                                            : 1.0 - (way - Tuning.VIEW_SWASH_RISE) / 2.0;
    }

    /**
     * Get the size of a height in the sheet.
     * 
     * @param height The height, in meters.
     * @return The size, from 0 to 7.
     */
    static int toSize(double height)
    {
        return Math.min(SIZES - 1, (int) (height / Tuning.VIEW_WAVE_FULL * SIZES));
    }

    /**
     * Get the row of the beach at a distance from the shoreline.
     * 
     * @param place The distance, in meters.
     * @return The row, from the outer limit.
     */
    private int toRow(double place)
    {
        return beachHeight - (int) Math.round(ViewScale.toHeight(place));
    }

    /**
     * Get the row of the beach at a distance from the shoreline for the foam left behind, by steps toward the ocean:
     * its neighbor columns are then drawn at once, and its front hides the difference.
     * 
     * @param place The distance, in meters.
     * @return The row, from the outer limit.
     */
    private int toStep(double place)
    {
        return Math.floorDiv(toRow(place), Tuning.VIEW_WAVE_COLUMN) * Tuning.VIEW_WAVE_COLUMN;
    }

    /**
     * Release the image.
     */
    @Override
    public void close()
    {
        image.release();
    }

    /**
     * Rows of a strip of the sheet.
     * 
     * @param strip The first row of the strip in the sheet.
     * @param from The first row in the strip.
     * @param count The number of rows.
     */
    private record Slice(int strip, int from, int count)
    {
        // Values only.
    }
}
