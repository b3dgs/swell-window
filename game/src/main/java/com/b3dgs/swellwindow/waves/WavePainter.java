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
 * left behind, the lines of the swell, the foam fronts, then the swash. Each strip of the sheet is laid on the columns
 * of the {@link WaveField}, that lean from one to the next, so a wave is a line without steps whatever its slope. All
 * the crests are one drawing, and so is the foam of each age. A front gets thinner in its last columns, down to a
 * thread, and one of a few columns is not drawn yet.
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
    /** First row with something drawn in each strip of a line, then of a front: there is nothing to lay over it. */
    private static final int[] STRIP_TOPS =
    {
        13, 12, 10, 9, 7, 6, 5, 4, 14, 12, 11, 9, 7, 5, 4, 2
    };
    /** Row after the last one with something drawn in a strip of a line. */
    private static final int LINE_END = 20;
    /** Row after the last one with something drawn in a strip of a front. */
    private static final int FRONT_END = 22;
    /** Columns of the waves in one of the foam left behind: its limits lean from one to the next. */
    private static final int TRAIL_COLUMNS = 2;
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
    /** Kind of the columns of a crest. */
    private static final int KIND_CREST = 0;
    /** Kind of the columns of the swash, that never joins the crest beside it. */
    private static final int KIND_SWASH = 1;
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
    /** The foam left behind by all the waves, by its age. */
    private final WaveMesh[] foams = new WaveMesh[TRAIL_AGES];
    /** The crests of all the waves. */
    private final WaveMesh crests;
    /** The line of the crest of the wave drawn. */
    private final WaveLine line;
    /** The limits of the ages of the foam left behind by the wave drawn, from its front to the oldest one. */
    private final WaveLine[] ages = new WaveLine[TRAIL_AGES + 1];
    /** The left side of the column drawn. */
    private final WaveMesh.Side left = new WaveMesh.Side();
    /** The right side of the column drawn. */
    private final WaveMesh.Side right = new WaveMesh.Side();
    /** The columns of foam up to each column of a wave, itself included, from the left, 0 where it is not broken. */
    private final int[] fromLeft;
    /** The same, from the right. */
    private final int[] fromRight;
    /** The first column in the view. */
    private int first;
    /** The column after the last one in the view. */
    private int end;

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
        crests = new WaveMesh(image, 0, image.getHeight(), Tuning.VIEW_WAVE_COLUMN);
        line = new WaveLine(field.getColumns(), ROWS);
        for (int age = 0; age < TRAIL_AGES; age++)
        {
            foams[age] = new WaveMesh(image,
                                       TRAILS + age * TRAIL_ROWS,
                                       TRAIL_ROWS,
                                       TRAIL_COLUMNS * Tuning.VIEW_WAVE_COLUMN);
        }
        for (int age = 0; age <= TRAIL_AGES; age++)
        {
            ages[age] = new WaveLine(field.getColumns() / TRAIL_COLUMNS + 1, Double.POSITIVE_INFINITY);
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
        final int top = window.getTop();
        final int bottom = top + window.getHeight();
        // all the foam left behind is under all the crests
        for (final WaveMesh trail : foams)
        {
            trail.start(window.getLeft(), top, bottom);
        }
        field.getBreakers().forEach(this::addTrail);
        // the oldest first: the foam of a wave goes over the one left by the wave before it
        for (int age = TRAIL_AGES - 1; age >= 0; age--)
        {
            foams[age].render(commands);
        }
        crests.start(window.getLeft(), top, bottom);
        field.getBreakers().forEach(this::addCrest);
        far.add(crests, line, first, end, top);
        crests.render(commands);
    }

    /**
     * Get the first column whose place in a wave counts for the view: the sides of those in it lean to it.
     * 
     * @return The column.
     */
    private int getFirstBeside()
    {
        return Math.max(0, first - 1);
    }

    /**
     * Get the column after the last one whose place in a wave counts for the view.
     * 
     * @return The column.
     */
    private int getEndBeside()
    {
        return Math.min(field.getColumns(), end + 1);
    }

    /**
     * Add the foam a wave has left on the water, older and thinner from its front to where it broke.
     * 
     * @param breaker The wave.
     */
    private void addTrail(Breaker breaker)
    {
        measureFronts(breaker);
        final int from = first / TRAIL_COLUMNS;
        final int to = (end - 1) / TRAIL_COLUMNS;
        final int last = (field.getColumns() - 1) / TRAIL_COLUMNS;
        for (int place = Math.max(0, from - 1); place <= Math.min(last, to + 1); place++)
        {
            measureTrail(breaker, place);
        }
        for (int place = from; place <= to; place++)
        {
            if (ages[0].has(place))
            {
                for (int age = 0; age < TRAIL_AGES; age++)
                {
                    setTrail(left, ages[age + 1].getLeft(place), ages[age].getLeft(place), breaker);
                    setTrail(right, ages[age + 1].getRight(place), ages[age].getRight(place), breaker);
                    foams[age].add(place, breaker.getRank() * SHIFT_X, left, right);
                }
            }
        }
    }

    /**
     * Measure the foam a wave has left in a column of the foam: the limits of its ages.
     * 
     * @param breaker The wave.
     * @param place The column of the foam.
     */
    private void measureTrail(Breaker breaker, int place)
    {
        final int column = place * TRAIL_COLUMNS;
        final double since = field.getSince(breaker, column);
        if (since < 0.0)
        {
            for (final WaveLine age : ages)
            {
                age.clear(place);
            }
            return;
        }
        final double seconds = breaker.getFoamSeconds();
        final double broken = getTrailStart(breaker, column, since);
        // near its side the foam is thinner, as if older
        final double older = (1.0 - breaker.getSide(column)) * seconds;
        double limit = Math.min(since, breaker.getEndAt(column));
        ages[0].set(place, toRow(field.getPlace(column, limit)), KIND_CREST);
        for (int age = 1; age <= TRAIL_AGES; age++)
        {
            final double oldest = Math.max(broken, since - Math.max(0.0, age * seconds / TRAIL_AGES - older));
            limit = Math.min(limit, oldest);
            ages[age].set(place, toRow(field.getPlace(column, limit)), KIND_CREST);
        }
    }

    /**
     * Set a side of a column of the foam left behind, that keeps its place on the water.
     * 
     * @param side The side to set.
     * @param top The first row on the beach.
     * @param bottom The row after the last one.
     * @param breaker The wave.
     */
    private static void setTrail(WaveMesh.Side side, double top, double bottom, Breaker breaker)
    {
        side.set(top, bottom, top + breaker.getRank() * SHIFT_Y % TRAIL_ROWS);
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
     * Add the crest of a wave: a line of darker water, a front of foam, or its swash on the sand.
     * 
     * @param breaker The wave.
     */
    private void addCrest(Breaker breaker)
    {
        measureFronts(breaker);
        for (int column = getFirstBeside(); column < getEndBeside(); column++)
        {
            measureCrest(breaker, column);
        }
        final int shift = breaker.getRank() * SHIFT_X;
        addEnds(breaker, shift);
        for (int column = first; column < end; column++)
        {
            final double since = field.getSince(breaker, column);
            if (getWay(column) > 0)
            {
                final double rise = since - breaker.getBreakAt(column);
                final double full = Math.min(1.0, (1.0 + rise) / (1.0 + Tuning.VIEW_FOAM_RISE));
                final double size = breaker.getHeight(column, since) * full * (1.0 + breaker.getSide(column)) / 2.0;
                addFront(column, shift, size);
            }
            else if (isCrest(breaker, column, since))
            {
                addLine(column, shift, breaker.getHeight(column, since));
            }
            else if (isSwash(breaker, column, since))
            {
                final int age = (int) (getSwashWay(breaker, column, since) * SWASH_AGES);
                crests.add(line, column, shift, SWASHES + age * SWASH_ROWS, 0, SWASH_ROWS);
            }
        }
    }

    /**
     * Measure the row of the crest or of the swash of a wave in a column.
     * 
     * @param breaker The wave.
     * @param column The column.
     */
    private void measureCrest(Breaker breaker, int column)
    {
        final double since = field.getSince(breaker, column);
        if (isCrest(breaker, column, since))
        {
            line.set(column, toRow(field.getPlace(column, since)) - CREST, KIND_CREST);
        }
        else if (isSwash(breaker, column, since))
        {
            // it runs up the sand, then slips back and vanishes
            final double height = breaker.getHeight(column, since);
            final double reach = Tuning.VIEW_SWASH * height * getSwash(getSwashWay(breaker, column, since));
            final double edge = field.getPlace(column, breaker.getEdgeAt(column));
            line.set(column, toRow(edge - reach) - SWASH_EDGE, KIND_SWASH);
        }
        else
        {
            line.clear(column);
        }
    }

    /**
     * Check if a wave has a crest in a column, a line or a front.
     * 
     * @param breaker The wave.
     * @param column The column.
     * @param since The time since the wave crossed the outer line there, in seconds.
     * @return <code>true</code> if so.
     */
    private static boolean isCrest(Breaker breaker, int column, double since)
    {
        return breaker.isLine(column, since) || breaker.isBroken(column, since);
    }

    /**
     * Check if a wave without a crest any more in a column runs up the sand there.
     * 
     * @param breaker The wave.
     * @param column The column.
     * @param since The time since the wave crossed the outer line there, in seconds.
     * @return <code>true</code> if so.
     */
    private static boolean isSwash(Breaker breaker, int column, double since)
    {
        final double way = getSwashWay(breaker, column, since);
        return way >= 0.0 && way < 1.0;
    }

    /**
     * Get how far the swash of a wave is in a column.
     * 
     * @param breaker The wave.
     * @param column The column.
     * @param since The time since the wave crossed the outer line there, in seconds.
     * @return The part of its time, from 0 to 1, out of them when there is none.
     */
    private static double getSwashWay(Breaker breaker, int column, double since)
    {
        return (since - breaker.getEdgeAt(column)) / Tuning.VIEW_SWASH_SECONDS;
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
     * Add the line of a wave under the ends of its fronts, whose threads do not hide it.
     * 
     * @param breaker The wave.
     * @param shift The pixels from the pattern of the sheet to the one of the wave, alongshore.
     */
    private void addEnds(Breaker breaker, int shift)
    {
        for (int column = first; column < end; column++)
        {
            final int way = getWay(column);
            final double since = field.getSince(breaker, column);
            // the foam left behind already hides the line of a column broken for a while
            if (way > 0 && way <= TIP_COLUMNS && since - breaker.getBreakAt(column) < LINE_SECONDS)
            {
                addLine(column, shift, breaker.getHeight(column, since));
            }
        }
    }

    /**
     * Add a column of a front, whole or thinner near its ends.
     * 
     * @param column The column.
     * @param shift The pixels from the pattern of the sheet to the one of the wave, alongshore.
     * @param size The height of the foam, in meters.
     */
    private void addFront(int column, int shift, double size)
    {
        final int way = getWay(column);
        if (way <= TIP_COLUMNS)
        {
            // the lowest rows of the smallest front
            final int from = CREST + 1 - way;
            crests.add(line, column, shift, FRONTS, from, way);
        }
        else
        {
            final double part = Math.min(1.0, (way - TIP_COLUMNS) / (double) (WHOLE_COLUMNS - TIP_COLUMNS));
            addStrip(crests, line, column, shift, SIZES + toSize(size * part));
        }
    }

    /**
     * Add a column of the line of darker water of a wave.
     * 
     * @param column The column.
     * @param shift The pixels from the pattern of the sheet to the one of the wave, alongshore.
     * @param height The height of the wave, in meters.
     */
    private void addLine(int column, int shift, double height)
    {
        addLine(crests, line, column, shift, height);
    }

    /**
     * Add a column of the line of darker water of a wave.
     * 
     * @param crests The crests of the waves.
     * @param line The line of the wave.
     * @param column The column.
     * @param shift The pixels from the pattern of the sheet to the one of the wave, alongshore.
     * @param height The height of the wave, in meters.
     */
    static void addLine(WaveMesh crests, WaveLine line, int column, int shift, double height)
    {
        addStrip(crests, line, column, shift, toSize(height));
    }

    /**
     * Add a column of a strip of the sheet, but its empty rows.
     * 
     * @param crests The crests of the waves.
     * @param line The line of the wave.
     * @param column The column.
     * @param shift The pixels from the pattern of the sheet to the one of the wave, alongshore.
     * @param strip The strip: those of the lines, then those of the fronts.
     */
    private static void addStrip(WaveMesh crests, WaveLine line, int column, int shift, int strip)
    {
        final int from = getStripTop(strip);
        crests.add(line, column, shift, strip * ROWS, from, getStripEnd(strip) - from);
    }

    /**
     * Get the first row laid of a strip of a line or of a front.
     * 
     * @param strip The strip: those of the lines, then those of the fronts.
     * @return The row in the strip.
     */
    static int getStripTop(int strip)
    {
        return STRIP_TOPS[strip];
    }

    /**
     * Get the row after the last one laid of a strip of a line or of a front.
     * 
     * @param strip The strip: those of the lines, then those of the fronts.
     * @return The row in the strip.
     */
    static int getStripEnd(int strip)
    {
        return strip < SIZES ? LINE_END : FRONT_END;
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
    private static int toSize(double height)
    {
        return Math.min(SIZES - 1, (int) (height / Tuning.VIEW_WAVE_FULL * SIZES));
    }

    /**
     * Get the row of the beach at a distance from the shoreline.
     * 
     * @param place The distance, in meters.
     * @return The row, from the outer limit.
     */
    private double toRow(double place)
    {
        return ViewScale.toRow(place, beachHeight);
    }

    /**
     * Release the image.
     */
    @Override
    public void close()
    {
        image.release();
    }
}
