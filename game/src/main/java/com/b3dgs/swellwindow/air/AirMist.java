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
package com.b3dgs.swellwindow.air;

import java.util.HashMap;
import java.util.Map;

import com.b3dgs.lionengine.Values;
import com.b3dgs.lionengine.graphics.Argb;
import com.b3dgs.lionengine.render.CpuFilter;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.weather.AirTuning;
import com.b3dgs.swellwindow.wind.WindGrid;

/**
 * The veils of the sky and the darkness of the rain given to a frame in software, with the formula of
 * {@code shaders/air.frag}. The banks are smooth, so they are worked out at places {@link #STEP} pixels apart and
 * followed in a straight line between them. Allocates nothing once it knows the width of the frame.
 */
final class AirMist implements CpuFilter
{
    /** Part of the large banks, the rest being banks half as large. */
    static final double LARGE = 0.65;
    /** Height of the noise a bank starts at. */
    static final double BANK_FROM = 0.3;
    /** Height of the noise a bank is whole at. */
    static final double BANK_TO = 0.75;

    /** Pixels of the frame from a place worked out to the next one. */
    private static final int STEP = 16;
    /** Bits of the part of a color. */
    private static final int BITS = 8;
    /** Highest component. */
    private static final int FULL = 255;
    /** Precision of a cover on its way from a place to the next, in bits. */
    private static final int WAY_BITS = 8;
    /** A cover that hides all. */
    private static final int WHOLE = 1 << BITS;
    /** Middle of a pixel. */
    private static final double HALF = 0.5;
    /** Components of a color. */
    private static final int COMPONENTS = 3;
    /** Tells the small banks from the large ones. */
    private static final long SMALL_SALT = 0xF06L;

    /** The ranks of the values by their name. */
    private final Map<String, Integer> ranks = new HashMap<>();
    /** The values, in the order of {@link AirVeil}. */
    private final double[] values = new double[AirVeil.NAMES.size()];
    /** What the rain leaves of the red, over {@link #WHOLE}. */
    private int red = WHOLE;
    /** What the rain leaves of the green. */
    private int green = WHOLE;
    /** What the rain leaves of the blue. */
    private int blue = WHOLE;
    /** The banks at the places over the current row. */
    private double[] above = new double[0];
    /** The banks at the places under the current row. */
    private double[] below = new double[0];
    /** How much the veil of the row covers each pixel, from 0 to {@link #WHOLE}. */
    private int[] covers = new int[0];
    /** The color of the veil of the row. */
    private int color;
    /** How much the veil of the row covers it between two banks. */
    private double base;
    /** How much a bank adds to it. */
    private double bank;
    /** The part of the way of the row from the places over it to those under it. */
    private double part;

    /**
     * Create without any veil.
     */
    AirMist()
    {
        super();
        for (int rank = 0; rank < values.length; rank++)
        {
            ranks.put(AirVeil.NAMES.get(rank), Integer.valueOf(rank));
        }
        values[ranks.get(AirVeil.ZOOM).intValue()] = 1.0;
    }

    /**
     * Get a value.
     * 
     * @param name Its name.
     * @return The value.
     */
    private double get(String name)
    {
        return values[ranks.get(name).intValue()];
    }

    /**
     * Get the height of the noise at a corner of its cells.
     * 
     * @param column The column of the corner.
     * @param row The row of the corner.
     * @param count The number of corners after which they are the same again.
     * @param salt Tells a noise from another.
     * @return The height, from 0 to 1.
     */
    private static double getCorner(int column, int row, int count, long salt)
    {
        final long place = (long) Math.floorMod(column, count) * count + Math.floorMod(row, count);
        return WindGrid.draw(Randomness.mix(place + (salt << Integer.SIZE)), 1);
    }

    /**
     * Get the height of a smooth noise.
     * 
     * @param x The column, in cells.
     * @param y The row, in cells.
     * @param count The number of cells after which it is the same again.
     * @param salt Tells a noise from another.
     * @return The height, from 0 to 1.
     */
    private static double getNoise(double x, double y, int count, long salt)
    {
        final int column = (int) Math.floor(x);
        final int row = (int) Math.floor(y);
        final double across = Curve.smooth(x - column);
        final double top = Values.lerp(getCorner(column, row, count, salt),
                                       getCorner(column + 1, row, count, salt),
                                       across);
        final double bottom = Values.lerp(getCorner(column, row + 1, count, salt),
                                          getCorner(column + 1, row + 1, count, salt),
                                          across);
        return Values.lerp(top, bottom, Curve.smooth(y - row));
    }

    /**
     * Get how much a bank is at a place.
     * 
     * @param x The column among the banks, in pixels of the beach.
     * @param y The row among the banks, in pixels of the beach.
     * @return The part, from 0 between two banks to 1 in the middle of one.
     */
    static double getBank(double x, double y)
    {
        final double column = x / AirTuning.BANK_WIDTH;
        final double row = y / AirTuning.BANK_HEIGHT;
        final double height = Values.lerp(getNoise(2.0 * column, 2.0 * row, 2 * AirTuning.BANKS, SMALL_SALT),
                                          getNoise(column, row, AirTuning.BANKS, 0L),
                                          LARGE);
        return Curve.smooth((height - BANK_FROM) / (BANK_TO - BANK_FROM));
    }

    /**
     * Work out the banks at the places of a row.
     * 
     * @param places The places to fill.
     * @param frameRow The row of the frame.
     */
    private void look(double[] places, int frameRow)
    {
        final double zoom = get(AirVeil.ZOOM);
        final double y = (frameRow + get(AirVeil.CUT_Y)) / zoom;
        final double left = get(AirVeil.ORIGIN_X) + get(AirVeil.CUT_X) / zoom - get(AirVeil.LEAN) * y;
        final double row = get(AirVeil.ORIGIN_Y) + y;
        for (int place = 0; place < places.length; place++)
        {
            places[place] = getBank(left + place * STEP / zoom, row);
        }
    }

    /**
     * Work out what the rain leaves of each component.
     */
    private void prepare()
    {
        final double dim = get(AirVeil.DIM);
        red = (int) Math.round(WHOLE * (1.0 - dim * AirTuning.DIM_RED));
        green = (int) Math.round(WHOLE * (1.0 - dim * AirTuning.DIM_GREEN));
        blue = (int) Math.round(WHOLE * (1.0 - dim * AirTuning.DIM_BLUE));
    }

    /**
     * Get the color of a veil.
     * 
     * @param name The name of its red.
     * @return The color, as {@code 0xRRGGBB}.
     */
    private int getColor(String name)
    {
        final int first = ranks.get(name).intValue();
        int found = 0;
        for (int rank = first; rank < first + COMPONENTS; rank++)
        {
            found = found << BITS | (int) Math.round(values[rank] * FULL);
        }
        return found;
    }

    /**
     * Take the veil of a row: that of the sea, or that of the land, which never meet.
     * 
     * @param row The row of the frame.
     */
    private void take(int row)
    {
        final double place = get(AirVeil.SHORE) - (row + HALF + get(AirVeil.CUT_Y)) / get(AirVeil.ZOOM);
        final double sea = getSea(place);
        part = row % STEP / (double) STEP;
        if (sea > 0.0)
        {
            color = getColor(AirVeil.SEA_RED);
            base = sea * get(AirVeil.SEA_BASE);
            bank = sea * get(AirVeil.SEA_BANK);
        }
        else
        {
            final double land = getLand(-place);
            color = getColor(AirVeil.LAND_RED);
            base = land * get(AirVeil.LAND_BASE);
            bank = land * get(AirVeil.LAND_BANK);
        }
    }

    /**
     * Get how much the veil of the row covers a place.
     * 
     * @param place The rank of the place.
     * @return The part, from 0 to {@link #WHOLE} with its precision.
     */
    private int getCover(int place)
    {
        final double height = bank > 0.0 ? bank * Values.lerp(above[place], below[place], part) : 0.0;
        return (int) Math.round(Math.min(1.0, base + height) * (WHOLE << WAY_BITS));
    }

    /**
     * Draw a row under its veil.
     * 
     * @param source The frame.
     * @param target The frame under the veil.
     * @param start The first pixel of the row.
     * @param width The number of pixels.
     */
    private void veil(int[] source, int[] target, int start, int width)
    {
        if (bank <= 0.0)
        {
            veil(source, target, start, start + width, getCover(0) >> WAY_BITS);
            return;
        }
        spread(width);
        final int redVeil = color >> 2 * BITS & FULL;
        final int greenVeil = color >> BITS & FULL;
        final int blueVeil = color & FULL;
        for (int column = 0; column < width; column++)
        {
            final int own = source[start + column];
            final int cover = covers[column];
            final int left = WHOLE - cover;
            final int reds = (own >> 2 * BITS & FULL) * red * left + (redVeil * cover << BITS) >> 2 * BITS;
            final int greens = (own >> BITS & FULL) * green * left + (greenVeil * cover << BITS) >> 2 * BITS;
            final int blues = (own & FULL) * blue * left + (blueVeil * cover << BITS) >> 2 * BITS;
            target[start + column] = Argb.OPAQUE + (reds << 2 * BITS) + (greens << BITS) + blues;
        }
    }

    /**
     * Work out how much the veil covers each pixel of the row, in a straight line from a place to the next one.
     * 
     * @param width The number of pixels.
     */
    private void spread(int width)
    {
        int from = getCover(0);
        int step = 0;
        for (int column = 0; column < width; column++)
        {
            if (column % STEP == 0)
            {
                from += step * STEP;
                step = (getCover(column / STEP + 1) - from) / STEP;
            }
            covers[column] = from + step * (column % STEP) >> WAY_BITS;
        }
    }

    /**
     * Draw pixels under the same cover. Without any table nor branch, so that many of them are worked out at once.
     * 
     * @param source The frame.
     * @param target The frame under the veil.
     * @param first The first pixel.
     * @param end The pixel after the last one.
     * @param cover How much the veil covers them, from 0 to {@link #WHOLE}.
     */
    private void veil(int[] source, int[] target, int first, int end, int cover)
    {
        final int left = WHOLE - cover;
        final int redPart = red * left;
        final int greenPart = green * left;
        final int bluePart = blue * left;
        final int redVeil = (color >> 2 * BITS & FULL) * cover << BITS;
        final int greenVeil = (color >> BITS & FULL) * cover << BITS;
        final int blueVeil = (color & FULL) * cover << BITS;
        for (int pixel = first; pixel < end; pixel++)
        {
            final int own = source[pixel];
            final int reds = (own >> 2 * BITS & FULL) * redPart + redVeil >> 2 * BITS;
            final int greens = (own >> BITS & FULL) * greenPart + greenVeil >> 2 * BITS;
            final int blues = (own & FULL) * bluePart + blueVeil >> 2 * BITS;
            target[pixel] = Argb.OPAQUE + (reds << 2 * BITS) + (greens << BITS) + blues;
        }
    }

    @Override
    public void apply(int[] source,
                      int sourceWidth,
                      int sourceHeight,
                      int[] target,
                      int targetWidth,
                      int targetHeight)
    {
        prepare();
        final int count = (targetWidth + STEP - 1) / STEP + 1;
        if (above.length != count)
        {
            above = new double[count];
            below = new double[count];
            covers = new int[count * STEP];
        }
        final boolean banks = get(AirVeil.SEA_BANK) + get(AirVeil.LAND_BANK) > 0.0;
        for (int row = 0; row < targetHeight; row++)
        {
            if (banks && row % STEP == 0)
            {
                look(above, row);
                look(below, row + STEP);
            }
            take(row);
            veil(source, target, row * targetWidth, targetWidth);
        }
    }

    /**
     * Get how much of the veil of the sea a row has.
     * 
     * @param rows The rows from the edge of the water, positive toward the ocean, in pixels of the beach.
     * @return The part, from 0 to 1.
     */
    private double getSea(double rows)
    {
        final double near = AirTuning.SEA_NEAR * Tuning.VIEW_SCALE;
        return Curve.smooth((rows + near) / get(AirVeil.SEA_FAR));
    }

    /**
     * Get how much of the veil of the land a row has.
     * 
     * @param rows The rows from the edge of the water, positive toward the land, in pixels of the beach.
     * @return The part, from 0 to 1.
     */
    private double getLand(double rows)
    {
        final double near = AirTuning.LAND_NEAR * Tuning.VIEW_SCALE;
        return Curve.smooth((rows - near) / get(AirVeil.LAND_FAR));
    }

    @Override
    public void setParameter(String name, float value)
    {
        values[ranks.get(name).intValue()] = value;
    }
}
