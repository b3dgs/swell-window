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
package com.b3dgs.swellwindow.light;

import java.util.Arrays;

import com.b3dgs.swellwindow.common.Curve;

/**
 * The light of an hour: what it does to the colors of the beach. The water and the land each go toward the colors of a
 * {@link LightRamp}, by how bright they are, so that a low sun can redden the sand and leave the deep water blue. Never
 * changed once created.
 */
public final class LightTone
{
    /** Brightness of the dark color of a ramp, from 0 to 1. */
    static final double DARK = 0.31;
    /** Brightness of the middle color of a ramp, from 0 to 1. */
    static final double MIDDLE = 0.62;
    /** Number of values: the strength, then the components of the colors of the water, then of those of the land. */
    public static final int SIZE = 19;
    /** The light of the day: the colors as they are drawn. */
    public static final LightTone NEUTRAL = new LightTone(new double[SIZE]);

    /** Colors of a ramp. */
    private static final int COLORS = 3;
    /** Components of a color. */
    private static final int COMPONENTS = 3;
    /** Bits of a component. */
    private static final int BITS = 8;
    /** Highest component. */
    private static final int FULL = 255;

    /** The strength, from 0 to 1, then the components of the colors, from 0 to 1. */
    private final double[] values;

    /**
     * Create a light.
     * 
     * @param values The values, kept.
     */
    private LightTone(double[] values)
    {
        super();
        this.values = values;
    }

    /**
     * Create a light.
     * 
     * @param strength How far the colors go toward those of the light, from 0 to 1.
     * @param water The colors of the water.
     * @param land The colors of all the rest.
     * @return The light.
     */
    static LightTone of(double strength, LightRamp water, LightRamp land)
    {
        final double[] values = new double[SIZE];
        values[0] = strength;
        for (int index = 1; index < SIZE; index++)
        {
            final int rank = (index - 1) / COMPONENTS;
            final int shift = (COMPONENTS - 1 - (index - 1) % COMPONENTS) * BITS;
            final int color = rank < COLORS ? water.get(rank) : land.get(rank - COLORS);
            values[index] = (color >> shift & FULL) / (double) FULL;
        }
        return new LightTone(values);
    }

    /**
     * Go from this light to another. The colors of the stronger one count more, so that a light grows from the day in
     * its own colors.
     * 
     * @param other The other light.
     * @param part The part of the way, from 0 to 1.
     * @return The light between both.
     */
    LightTone mix(LightTone other, double part)
    {
        final double strength = Curve.mix(values[0], other.values[0], part);
        if (part <= 0.0 || strength <= 0.0)
        {
            return part <= 0.0 ? this : NEUTRAL;
        }
        final double share = other.values[0] * part / strength;
        final double[] mixed = new double[SIZE];
        mixed[0] = strength;
        for (int index = 1; index < SIZE; index++)
        {
            mixed[index] = Curve.mix(values[index], other.values[index], share);
        }
        return new LightTone(mixed);
    }

    /**
     * Get a value.
     * 
     * @param index The rank of the value, 0 for the strength.
     * @return The value, from 0 to 1.
     */
    public double get(int index)
    {
        return values[index];
    }

    /**
     * Get a color in the light.
     * 
     * @param color The color, as {@code 0xRRGGBB}.
     * @return The color in the light, opaque, as {@code 0xAARRGGBB}.
     */
    public int light(int color)
    {
        return LightGrade.light(values, color);
    }

    /**
     * Check if the light changes nothing.
     * 
     * @return <code>true</code> in the clear light of the day.
     */
    public boolean isNeutral()
    {
        return values[0] <= 0.0;
    }

    @Override
    public boolean equals(Object object)
    {
        return object instanceof final LightTone other && Arrays.equals(values, other.values);
    }

    @Override
    public int hashCode()
    {
        return Arrays.hashCode(values);
    }

    @Override
    public String toString()
    {
        return Arrays.toString(values);
    }
}
