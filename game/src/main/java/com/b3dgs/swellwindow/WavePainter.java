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

import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.ResourceKey;

/**
 * Draws the waves over the beach from the sheet {@code sprites/waves.png}, whose layout is in its generator: the foam
 * left behind, the lines of the swell, the foam fronts, then the swash. Each strip of the sheet is cut in the columns
 * of the {@link WaveField}, at the pixel; the neighbor columns at the same height are drawn at once.
 */
final class WavePainter implements AutoCloseable
{
    /** The sheet. */
    private static final ResourceKey SHEET = new ResourceKey("sprites/waves.png");
    /** Sizes of the lines and of the fronts. */
    private static final int SIZES = 8;
    /** Rows of the strip of a line or of a front. */
    private static final int ROWS = 24;
    /** Row of the crest in its strip. */
    private static final int CREST = 18;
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
    /** Pixels between the patterns of a wave and of the next one, alongshore. */
    private static final int SHIFT_X = 89;
    /** Pixels between the patterns of a wave and of the next one, across the shore. */
    private static final int SHIFT_Y = 47;

    /** The waves. */
    private final WaveField field;
    /** The height of the view, in pixels. */
    private final int viewHeight;
    /** The image of the sheet. */
    private final Image image;
    /** The columns drawn at once of each part of a wave at the same place. */
    private final Run[] runs = new Run[TRAIL_AGES];

    /**
     * Create a painter.
     * 
     * @param images The images of the game.
     * @param field The waves.
     * @param viewHeight The height of the view, in pixels.
     */
    WavePainter(ImageCache images, WaveField field, int viewHeight)
    {
        super();
        this.field = field;
        this.viewHeight = viewHeight;
        image = images.load(SHEET);
        for (int age = 0; age < runs.length; age++)
        {
            runs[age] = new Run(image);
        }
    }

    /**
     * Draw the waves.
     * 
     * @param commands The frame to fill.
     */
    void render(CommandBuffer commands)
    {
        for (final Breaker breaker : field.getBreakers())
        {
            renderTrail(commands, breaker);
        }
        for (final Breaker breaker : field.getBreakers())
        {
            renderCrest(commands, breaker);
        }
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
        for (int column = 0; column < field.getColumns(); column++)
        {
            final double since = field.getSince(breaker, column);
            final double first = breaker.getBreakAt(column);
            // near its side the foam is thinner, as if older
            final double older = (1.0 - breaker.getSide(column)) * seconds;
            double to = Math.min(since, breaker.getEndAt(column));
            for (int age = 0; age < TRAIL_AGES; age++)
            {
                final double from = Math.max(first, since - Math.max(0.0, (age + 1) * seconds / TRAIL_AGES - older));
                if (from < to)
                {
                    final int top = Math.max(0, toStep(field.getPlace(column, from)));
                    final int bottom = Math.min(viewHeight, toStep(field.getPlace(column, to)));
                    runs[age].add(commands, column, TRAILS + age * TRAIL_ROWS, top, bottom - top);
                    to = from;
                }
                else
                {
                    runs[age].end(commands);
                }
            }
        }
        for (final Run run : runs)
        {
            run.end(commands);
        }
    }

    /**
     * Draw the crest of a wave: a line of darker water, a front of foam, or its swash on the sand.
     * 
     * @param commands The frame to fill.
     * @param breaker The wave.
     */
    private void renderCrest(CommandBuffer commands, Breaker breaker)
    {
        final Run run = runs[0];
        run.start(breaker.getRank() * SHIFT_X, 0, ROWS);
        for (int column = 0; column < field.getColumns(); column++)
        {
            final double since = field.getSince(breaker, column);
            final double height = breaker.getHeight(column, since);
            if (breaker.isBroken(column, since))
            {
                final double rise = since - breaker.getBreakAt(column);
                final double full = Math.min(1.0, (1.0 + rise) / (1.0 + Tuning.VIEW_FOAM_RISE));
                final double size = height * full * (1.0 + breaker.getSide(column)) / 2.0;
                addCrest(commands, run, column, FRONTS + toSize(size) * ROWS, since);
            }
            else if (breaker.isLine(column, since))
            {
                addCrest(commands, run, column, toSize(height) * ROWS, since);
            }
            else
            {
                addSwash(commands, run, column, since - breaker.getEdgeAt(column), height, breaker);
            }
        }
        run.end(commands);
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
    private void addCrest(CommandBuffer commands, Run run, int column, int strip, double since)
    {
        final int row = toRow(field.getPlace(column, since)) - CREST;
        if (row > -ROWS && row < viewHeight)
        {
            run.add(commands, column, strip, row, ROWS);
        }
        else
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
    private void addSwash(CommandBuffer commands, Run run, int column, double time, double height, Breaker breaker)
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
    private static int toSize(double height)
    {
        return Math.min(SIZES - 1, (int) (height / Tuning.VIEW_WAVE_FULL * SIZES));
    }

    /**
     * Get the row of the view at a distance from the shoreline.
     * 
     * @param place The distance, in meters.
     * @return The row, from the top.
     */
    private int toRow(double place)
    {
        return viewHeight - (int) Math.round((place + Tuning.VIEW_LAND) * Tuning.VIEW_SCALE);
    }

    /**
     * Get the row of the view at a distance from the shoreline for the foam left behind, by steps toward the ocean: its
     * neighbor columns are then drawn at once, and its front hides the difference.
     * 
     * @param place The distance, in meters.
     * @return The row, from the top.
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
     * Neighbor columns drawn at once: the same rows of the sheet at the same rows of the view.
     */
    private static final class Run
    {
        /** The image of the sheet. */
        private final Image image;
        /** The first column of the sheet, before going round, in pixels. */
        private int shiftX;
        /** The first row in a part that repeats, before going round, in pixels. */
        private int shiftY;
        /** Rows of the part of the sheet. */
        private int period;
        /** The first column of the run, in pixels. */
        private int left;
        /** The column after the last one of the run, in pixels, none when it is the first one. */
        private int right;
        /** The first row of the part in the sheet. */
        private int strip;
        /** The first row in the view. */
        private int top;
        /** The number of rows. */
        private int rows;

        /**
         * Create an empty run.
         * 
         * @param image The image of the sheet.
         */
        Run(Image image)
        {
            this.image = image;
        }

        /**
         * Start a wave.
         * 
         * @param x The shift of its pattern alongshore, in pixels.
         * @param y The shift of its pattern across the shore, in pixels, 0 for a strip.
         * @param partRows The rows of the part of the sheet.
         */
        void start(int x, int y, int partRows)
        {
            shiftX = x;
            shiftY = y;
            period = partRows;
            left = 0;
            right = 0;
        }

        /**
         * Add a column, after drawing the others when it does not go on with them.
         * 
         * @param commands The frame to fill.
         * @param column The column.
         * @param partTop The first row of the part in the sheet.
         * @param viewTop The first row in the view.
         * @param count The number of rows, none to draw nothing.
         */
        void add(CommandBuffer commands, int column, int partTop, int viewTop, int count)
        {
            final int x = column * Tuning.VIEW_WAVE_COLUMN;
            if (right != x || strip != partTop || top != viewTop || rows != count)
            {
                end(commands);
                left = x;
                strip = partTop;
                top = viewTop;
                rows = count;
            }
            right = x + Tuning.VIEW_WAVE_COLUMN;
        }

        /**
         * Draw the columns of the run, which is then empty.
         * 
         * @param commands The frame to fill.
         */
        void end(CommandBuffer commands)
        {
            int y = top;
            while (left < right && y < top + rows)
            {
                // a strip starts at its first row, the foam left behind keeps its place on the water
                final int sourceY = period == ROWS ? y - top : Math.floorMod(y + shiftY, period);
                final int height = Math.min(top + rows - y, period - sourceY);
                int x = left;
                while (x < right)
                {
                    final int sourceX = Math.floorMod(x + shiftX, image.getWidth());
                    final int width = Math.min(right - x, image.getWidth() - sourceX);
                    commands.add(image.getTexture(),
                                 image.getTextureX() + sourceX,
                                 image.getTextureY() + strip + sourceY,
                                 width,
                                 height)
                            .position(x, y);
                    x += width;
                }
                y += height;
            }
            left = 0;
            right = 0;
        }
    }
}
