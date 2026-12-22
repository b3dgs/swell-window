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

import com.b3dgs.swellwindow.ShorePage.Clock;

/**
 * Paints the cells of the beach a limit goes through, at the pixel and where the bed and the tide put it, from the
 * tiles of both sides: the deep water fades into the shallow one, that one into the splash, the edge of the water lies
 * on the waterline, and the wet sand fades into the dry one, up to the foot of the dune. What is the same as the tile
 * of the map under it is left out, so that one goes on with its frames. To use on the thread that runs the game only.
 */
final class ShorePainter
{
    /** Side of a cell, in pixels. */
    private static final int CELL = ShorePage.CELL;
    /** Pixels of a cell. */
    private static final int PIXELS = ShorePage.PIXELS;
    /** An opaque component of a color. */
    private static final int OPAQUE = 255;
    /** Steps of the passage to the deep water. */
    private static final int DEEP_STEPS = 5;
    /** Steps of the other passages. */
    private static final int STEPS = 3;
    /** A pixel far from the edge of the water. */
    private static final int NO_LACE = -1;
    /** Bits of a component of a color. */
    private static final int BITS = 8;
    /** Bits under the opacity of a color. */
    private static final int COLORS = 3 * BITS;
    /** Middle of a pixel, and middle of a passage. */
    private static final double HALF = 0.5;

    /** The parts of the limits. */
    private final ShoreArt art;
    /** The tiles. */
    private final BeachTiles tiles;
    /** The bed. */
    private final BeachBed bed;
    /** The lines of the sand. */
    private final ShoreLines lines;
    /** The level of the tide, in meters. */
    private double level;
    /** The depth of the bed at each pixel, in meters under mean sea level. */
    private final float[] depths = new float[PIXELS];
    /** The slope of the bed at each pixel, in meters for a pixel. */
    private final float[] slopes = new float[PIXELS];
    /** If each pixel is sand out of the water. */
    private final boolean[] land = new boolean[PIXELS];
    /** The opacity of the terrain nearer to the ocean at each pixel: the deep water, or the wet sand. */
    private final int[] outer = new int[PIXELS];
    /** The opacity of the terrain nearer to the land at each pixel: the splash, or the dune. */
    private final int[] inner = new int[PIXELS];
    /** The foot of the dune at each pixel, a color or 0. */
    private final int[] foot = new int[PIXELS];
    /** The row of the edge of the water at each pixel, or {@link #NO_LACE}. */
    private final int[] lace = new int[PIXELS];
    /** The pixels whose color changes with the frame, from the first one. */
    private final int[] moving = new int[PIXELS];
    /** The colors of a frame. */
    private final int[] colors = new int[PIXELS];
    /** If the edge of the water goes through the cell. */
    private boolean laced;

    /**
     * Create a painter.
     * 
     * @param art The parts of the limits.
     * @param tiles The tiles.
     * @param bed The bed.
     * @param lines The lines of the sand, of the part of the beach painted.
     */
    ShorePainter(ShoreArt art, BeachTiles tiles, BeachBed bed, ShoreLines lines)
    {
        super();
        this.art = art;
        this.tiles = tiles;
        this.bed = bed;
        this.lines = lines;
    }

    /**
     * Get the part of a passage at a distance from its middle.
     * 
     * @param way The distance, in pixels, positive toward the terrain.
     * @param reach The half width of the passage, in pixels.
     * @return The part of the ground the terrain covers, from 0 to 1.
     */
    private static double part(double way, double reach)
    {
        return Curve.smooth(way / (2.0 * reach) + HALF);
    }

    /**
     * Put a color over another one.
     * 
     * @param under The color under, 0 for nothing.
     * @param color The color, its opacity left out.
     * @param opacity The opacity of the color, from 0 to 255.
     * @return The color of both.
     */
    private static int over(int under, int color, int opacity)
    {
        final int result;
        if (opacity == 0)
        {
            result = under;
        }
        else if (opacity == OPAQUE)
        {
            result = color;
        }
        else
        {
            result = blend(under, color, opacity);
        }
        return result;
    }

    /**
     * Mix a color with the one under it.
     * 
     * @param under The color under, 0 for nothing.
     * @param color The color, its opacity left out.
     * @param opacity The opacity of the color, from 1 to 254.
     * @return The color of both.
     */
    private static int blend(int under, int color, int opacity)
    {
        final int left = (under >>> COLORS) * (OPAQUE - opacity) / OPAQUE;
        final int whole = opacity + left;
        int result = whole << COLORS;
        for (int shift = 0; shift < COLORS; shift += BITS)
        {
            final int mixed = (color >> shift & OPAQUE) * opacity + (under >> shift & OPAQUE) * left;
            result |= (mixed + whole / 2) / whole << shift;
        }
        return result;
    }

    /**
     * Set the level of the tide.
     * 
     * @param level The level, in meters.
     */
    void setLevel(double level)
    {
        this.level = level;
    }

    /**
     * Paint a cell, if a limit goes through it.
     * 
     * @param page The page to paint in.
     * @param cell The rank of the cell in the map, for the variants of its tiles.
     * @param x The first column of the cell, in pixels of the beach.
     * @param y The first row of the cell, in pixels of the beach.
     * @return The terrain of the tile under it.
     */
    Terrain paint(ShorePage page, int cell, int x, int y)
    {
        Terrain base = findPlain(x, y);
        if (base == null)
        {
            measure(x, y);
            base = findBase();
            final Clock clock = findClock(base);
            if (clock != null)
            {
                paintGround(page, page.reserve(x, y, clock), clock, base, cell);
            }
            if (laced)
            {
                paintLace(page, page.reserve(x, y, Clock.LACE), x);
            }
        }
        return base;
    }

    /**
     * Get the terrain of a cell without any limit near it, by the bounds of its depth.
     * 
     * @param x The first column of the cell, in pixels.
     * @param y The first row of the cell, in pixels.
     * @return The terrain, <code>null</code> if the pixels must be looked at.
     */
    private Terrain findPlain(int x, int y)
    {
        final BeachBed.Range depth = bed.range(x, y, CELL);
        final double least = depth.least() + level;
        final double most = depth.most() + level;
        Terrain plain = null;
        if (least > Tuning.VIEW_DEEP + Tuning.VIEW_LIMIT_NEAR)
        {
            plain = Terrain.DEEP_WATER;
        }
        else if (least > Tuning.VIEW_SPLASH + Tuning.VIEW_LIMIT_NEAR
                 && most < Tuning.VIEW_DEEP - Tuning.VIEW_LIMIT_NEAR)
        {
            plain = Terrain.WATER;
        }
        else if (most < -Tuning.VIEW_LIMIT_NEAR)
        {
            plain = findPlainSand(x, y);
        }
        return plain;
    }

    /**
     * Get the terrain of a cell of sand out of the water, without any limit near it.
     * 
     * @param x The first column of the cell, in pixels.
     * @param y The first row of the cell, in pixels.
     * @return The terrain, <code>null</code> if the pixels must be looked at.
     */
    private Terrain findPlainSand(int x, int y)
    {
        double wetTop = Double.MAX_VALUE;
        double wetBottom = -Double.MAX_VALUE;
        double duneTop = Double.MAX_VALUE;
        double duneBottom = -Double.MAX_VALUE;
        for (int column = x; column <= x + CELL; column += BeachBed.STEP)
        {
            wetTop = Math.min(wetTop, lines.getWet(column));
            wetBottom = Math.max(wetBottom, lines.getWet(column));
            duneTop = Math.min(duneTop, lines.getDune(column) - ShoreArt.FOOT_LINE);
            duneBottom = Math.max(duneBottom, lines.getDune(column) + ShoreArt.FOOT_LINE);
        }
        final int bottom = y + CELL;
        Terrain plain = null;
        if (y > duneBottom)
        {
            plain = Terrain.DUNE;
        }
        else if (bottom < duneTop && bottom < wetTop - Tuning.VIEW_LIMIT_WET)
        {
            plain = Terrain.WET_SAND;
        }
        else if (bottom < duneTop && y > wetBottom + Tuning.VIEW_LIMIT_WET)
        {
            plain = Terrain.DRY_SAND;
        }
        return plain;
    }

    /**
     * Look at what each pixel of a cell shows.
     * 
     * @param left The first column of the cell, in pixels.
     * @param top The first row of the cell, in pixels.
     */
    private void measure(int left, int top)
    {
        laced = false;
        bed.read(left, top, CELL, depths, slopes);
        for (int pixel = 0; pixel < PIXELS; pixel++)
        {
            final int x = left + pixel % CELL;
            final int y = top + pixel / CELL;
            final double depth = depths[pixel] + level;
            final double slope = slopes[pixel];
            land[pixel] = depth <= 0.0;
            final int row = ShoreArt.LACE_LINE - (int) Math.floor(depth / slope);
            lace[pixel] = row >= 0 && row < ShoreArt.LACE_ROWS ? row : NO_LACE;
            laced |= lace[pixel] != NO_LACE;
            foot[pixel] = 0;
            if (land[pixel])
            {
                measureSand(pixel, x, y);
            }
            else
            {
                outer[pixel] = art.cover(ShoreArt.WATER_GRAIN,
                                         x,
                                         y,
                                         part((depth - Tuning.VIEW_DEEP) / slope, Tuning.VIEW_LIMIT_DEEP),
                                         DEEP_STEPS);
                inner[pixel] = art.cover(ShoreArt.WATER_GRAIN,
                                         x,
                                         y,
                                         part((Tuning.VIEW_SPLASH - depth) / slope, Tuning.VIEW_LIMIT_SPLASH),
                                         STEPS);
            }
        }
    }

    /**
     * Look at what a pixel of sand shows.
     * 
     * @param pixel The rank of the pixel in its cell.
     * @param x The column, in pixels.
     * @param y The row, in pixels.
     */
    private void measureSand(int pixel, int x, int y)
    {
        final double wet = lines.getWet(x) - y - HALF;
        final double dune = y + HALF - lines.getDune(x);
        outer[pixel] = art.cover(ShoreArt.SAND_GRAIN, x, y, part(wet, Tuning.VIEW_LIMIT_WET), STEPS);
        inner[pixel] = dune >= 0.0 ? OPAQUE : 0;
        final int row = (int) Math.floor(dune) + ShoreArt.FOOT_LINE;
        if (row >= 0 && row < ShoreArt.FOOT_ROWS)
        {
            foot[pixel] = art.getFoot(x, row);
        }
    }

    /**
     * Get the terrain that is under all the others in the cell.
     * 
     * @return The terrain, the one of the whole cell when it has only one.
     */
    private Terrain findBase()
    {
        boolean water = false;
        boolean whole = true;
        boolean dune = true;
        for (int pixel = 0; pixel < PIXELS; pixel++)
        {
            water |= !land[pixel];
            whole &= outer[pixel] == OPAQUE && (inner[pixel] == 0 || !land[pixel]) && land[pixel] == land[0];
            dune &= land[pixel] && inner[pixel] == OPAQUE;
        }
        final Terrain base;
        if (water)
        {
            base = whole ? Terrain.DEEP_WATER : Terrain.WATER;
        }
        else if (dune)
        {
            base = Terrain.DUNE;
        }
        else
        {
            base = whole ? Terrain.WET_SAND : Terrain.DRY_SAND;
        }
        return base;
    }

    /**
     * Get what moves the ground of the cell.
     * 
     * @param base The terrain under it.
     * @return The clock, <code>null</code> when there is nothing to paint over the terrain.
     */
    private Clock findClock(Terrain base)
    {
        final boolean mixed = base == Terrain.WATER || base == Terrain.DRY_SAND;
        boolean splash = false;
        boolean deep = false;
        boolean still = false;
        for (int pixel = 0; pixel < PIXELS; pixel++)
        {
            splash |= !land[pixel] && inner[pixel] > 0;
            deep |= !land[pixel] && outer[pixel] > 0;
            still |= foot[pixel] != 0 || mixed && inner[pixel] + outer[pixel] > 0;
        }
        Clock clock = null;
        if (still)
        {
            clock = deep ? Clock.DEEP : Clock.STILL;
            clock = splash ? Clock.SPLASH : clock;
        }
        return clock;
    }

    /**
     * Paint the frames of the ground of the cell.
     * 
     * @param page The page.
     * @param first The cell of the texture of the first frame.
     * @param clock What moves it.
     * @param base The terrain under it.
     * @param cell The rank of the cell in the map.
     */
    private void paintGround(ShorePage page, int first, Clock clock, Terrain base, int cell)
    {
        final int moved = paintStill(base == Terrain.WATER, cell);
        for (int frame = 0; frame < clock.getFrames(); frame++)
        {
            if (moved > 0)
            {
                final int[] splash = tiles.getPixels(Terrain.SPLASH, cell, clock.getStep(frame));
                final int[] deep = tiles.getPixels(Terrain.DEEP_WATER, cell, clock.getStep(frame));
                for (int index = 0; index < moved; index++)
                {
                    final int pixel = moving[index];
                    colors[pixel] = over(over(0, deep[pixel], outer[pixel]), splash[pixel], inner[pixel]);
                }
            }
            page.set(first + frame, colors);
        }
    }

    /**
     * Paint what is the same in all the frames of the ground, and find the pixels that move.
     * 
     * @param water If the sand is over a tile of water, that hides none of it.
     * @param cell The rank of the cell in the map.
     * @return The number of pixels that move.
     */
    private int paintStill(boolean water, int cell)
    {
        final int[] dry = tiles.getPixels(Terrain.DRY_SAND, cell, 0);
        final int[] wet = tiles.getPixels(Terrain.WET_SAND, cell, 0);
        final int[] dune = tiles.getPixels(Terrain.DUNE, cell, 0);
        int moved = 0;
        for (int pixel = 0; pixel < PIXELS; pixel++)
        {
            colors[pixel] = 0;
            if (foot[pixel] != 0)
            {
                colors[pixel] = foot[pixel];
            }
            else if (land[pixel])
            {
                final int sand = over(water ? dry[pixel] : 0, wet[pixel], outer[pixel]);
                colors[pixel] = over(sand, dune[pixel], inner[pixel]);
            }
            else if (outer[pixel] + inner[pixel] > 0)
            {
                moving[moved] = pixel;
                moved++;
            }
        }
        return moved;
    }

    /**
     * Paint the frames of the edge of the water in the cell.
     * 
     * @param page The page.
     * @param first The cell of the texture of the first frame.
     * @param left The first column of the cell, in pixels.
     */
    private void paintLace(ShorePage page, int first, int left)
    {
        int count = 0;
        for (int pixel = 0; pixel < PIXELS; pixel++)
        {
            colors[pixel] = 0;
            if (lace[pixel] != NO_LACE)
            {
                moving[count] = pixel;
                count++;
            }
        }
        for (int frame = 0; frame < ShoreArt.LACE_FRAMES; frame++)
        {
            for (int index = 0; index < count; index++)
            {
                final int pixel = moving[index];
                colors[pixel] = art.getLace(left + pixel % CELL, lace[pixel], frame);
            }
            page.set(first + frame, colors);
        }
    }
}
