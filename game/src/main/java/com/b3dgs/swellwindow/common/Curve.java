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
package com.b3dgs.swellwindow.common;

/**
 * The curves the simulation is made of.
 */
public final class Curve
{
    /** Factor of the slope of the smooth way. */
    private static final double SMOOTH_SLOPE = 6.0;
    /** Bits of a component of a color. */
    private static final int BITS = 8;
    /** Full value of a component. */
    private static final int FULL = 255;
    /** Bits of a color without its opacity. */
    private static final int COLOR_BITS = 3 * BITS;
    /** Middle of winter, as a fraction of the year. */
    private static final double MID_WINTER = (Season.WINTER.getFirstMonth() - 1 + Season.MONTHS / 2.0)
                                             / Tuning.CALENDAR_MONTHS;

    /**
     * Go from a value to another.
     * 
     * @param from The value at 0.
     * @param to The value at 1.
     * @param part The part of the way.
     * @return The value.
     */
    public static double mix(double from, double to, double part)
    {
        return from + (to - from) * part;
    }

    /**
     * Go from a color to another, component by component.
     * 
     * @param from The color at 0, as {@code 0xRRGGBB}. Its opacity, if any, is ignored.
     * @param to The color at 1.
     * @param part The part of the way, from 0 to 1.
     * @return The color between both, without opacity.
     */
    public static int mixColor(int from, int to, double part)
    {
        int color = 0;
        for (int shift = 0; shift < COLOR_BITS; shift += BITS)
        {
            color |= (int) Math.round(mix(from >> shift & FULL, to >> shift & FULL, part)) << shift;
        }
        return color;
    }

    /**
     * Keep a value in a range.
     * 
     * @param value The value.
     * @param min The lowest value.
     * @param max The highest value.
     * @return The value, or the bound it exceeds.
     */
    public static double clamp(double value, double min, double max)
    {
        double result = value;
        if (value < min)
        {
            result = min;
        }
        else if (value > max)
        {
            result = max;
        }
        return result;
    }

    /**
     * Keep a whole value in a range.
     * 
     * @param value The value.
     * @param min The lowest value.
     * @param max The highest value.
     * @return The value, or the bound it exceeds.
     */
    public static int clamp(int value, int min, int max)
    {
        int result = value;
        if (value < min)
        {
            result = min;
        }
        else if (value > max)
        {
            result = max;
        }
        return result;
    }

    /**
     * Go smoothly from 0 to 1, flat at both ends: {@code x^2 + 2 * x^2 * (1 - x)}.
     * 
     * @param part The part of the way: the result is 0 under 0 and 1 over 1.
     * @return The smooth part, from 0 to 1.
     */
    public static double smooth(double part)
    {
        final double x = clamp(part, 0.0, 1.0);
        return x * x + 2.0 * x * x * (1.0 - x);
    }

    /**
     * Get the slope of {@link #smooth(double)}: {@code 6 * x * (1 - x)}.
     * 
     * @param part The part of the way, from 0 to 1.
     * @return The slope.
     */
    public static double smoothSlope(double part)
    {
        return SMOOTH_SLOPE * part * (1.0 - part);
    }

    /**
     * Get the value of a yearly cosine.
     * 
     * @param first The value at the start.
     * @param opposite The value half a year after the start.
     * @param start The start, as a fraction of the year.
     * @param time The time, in seconds.
     * @return The value, between both.
     */
    public static double yearly(double first, double opposite, double start, double time)
    {
        final double turn = 2.0 * Math.PI * (Calendar.yearFraction(time) - start);
        return mix(first, opposite, (1.0 - StrictMath.cos(turn)) / 2.0);
    }

    /**
     * Get a value that follows the seasons, spring and autumn being between winter and summer.
     * 
     * @param winter The value in the middle of winter.
     * @param summer The value in the middle of summer.
     * @param time The time, in seconds.
     * @return The value.
     */
    public static double seasonal(double winter, double summer, double time)
    {
        return yearly(winter, summer, MID_WINTER, time);
    }

    /**
     * Private constructor.
     */
    private Curve()
    {
        throw new UnsupportedOperationException();
    }
}
