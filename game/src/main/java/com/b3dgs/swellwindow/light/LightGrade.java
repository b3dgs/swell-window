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

import com.b3dgs.lionengine.Values;
import com.b3dgs.lionengine.graphics.Argb;
import com.b3dgs.lionengine.render.CpuFilter;
import com.b3dgs.swellwindow.common.Curve;

/**
 * The light given to a frame in software, with the formula of {@code shaders/light.frag}. A frame of pixel art has few
 * colors: each is worked out once, then found again as long as the light is the same. Allocates nothing.
 */
final class LightGrade implements CpuFilter
{
    /** Bits of the rank of a color among those kept. */
    private static final int RANK_BITS = 14;
    /** Mixes the bits of a color into its rank. */
    private static final int MIXER = 0x9E3779B1;
    /** Bits of a component. */
    private static final int BITS = 8;
    /** Highest component. */
    private static final int FULL = 255;
    /** Part of the red in the brightness. */
    private static final double RED = 0.299;
    /** Part of the green in the brightness. */
    private static final double GREEN = 0.587;
    /** Part of the blue in the brightness. */
    private static final double BLUE = 0.114;
    /** First component of the colors of the water. */
    private static final int WATER = 1;
    /** First component of the colors of the land. */
    private static final int LAND = 10;
    /** Components of a color. */
    private static final int COMPONENTS = 3;

    /** The values of the light, in the order of {@link LightTone}. */
    private final double[] values = new double[LightTone.SIZE];
    /** The colors met, 0 for none: the frame is opaque. */
    private final int[] colors = new int[1 << RANK_BITS];
    /** The same colors in the light. */
    private final int[] lit = new int[1 << RANK_BITS];

    /**
     * Create without light.
     */
    LightGrade()
    {
        super();
    }

    /**
     * Go from 0 to 1 between two values, as {@code smoothstep}.
     * 
     * @param from The value that gives 0.
     * @param to The value that gives 1.
     * @param value The value.
     * @return The part, from 0 to 1.
     */
    private static double step(double from, double to, double value)
    {
        return Curve.smooth((value - from) / (to - from));
    }

    /**
     * Get how far a color is from all those of the sand, of the sea, of the foam and of the skin: one that only a paint
     * has, that of a board or of a wetsuit.
     * 
     * @param red The red, from 0 to 1.
     * @param green The green, from 0 to 1.
     * @param blue The blue, from 0 to 1.
     * @return The part, from 0 for a color of the beach to 1 for a paint.
     */
    static double getPaint(double red, double green, double blue)
    {
        final double warm = step(LightFilter.WARM_FROM, LightFilter.WARM_TO, red - blue);
        final double fresh = step(LightFilter.GREEN_FROM, LightFilter.GREEN_TO, green - Math.max(red, blue));
        final double cold = step(LightFilter.BLUE_FROM, LightFilter.BLUE_TO, blue - green);
        return Math.max(warm, Math.max(fresh, cold));
    }

    /**
     * Get a component of the color of a ramp.
     * 
     * @param values The values of the light, in the order of {@link LightTone}.
     * @param first The first component of the ramp.
     * @param light The brightness, from 0 to 1.
     * @return The component, from 0 to 1.
     */
    private static double getRamp(double[] values, int first, double light)
    {
        final double value;
        if (light < LightTone.DARK)
        {
            value = values[first] * light / LightTone.DARK;
        }
        else if (light < LightTone.MIDDLE)
        {
            value = Values.lerp(values[first],
                                values[first + COMPONENTS],
                                (light - LightTone.DARK) / (LightTone.MIDDLE - LightTone.DARK));
        }
        else
        {
            value = Values.lerp(values[first + COMPONENTS],
                                values[first + 2 * COMPONENTS],
                                (light - LightTone.MIDDLE) / (1.0 - LightTone.MIDDLE));
        }
        return value;
    }

    /**
     * Get a color in the light.
     * 
     * @param color The color, as {@code 0xAARRGGBB}.
     * @return The color in the light, opaque.
     */
    int light(int color)
    {
        return light(values, color);
    }

    /**
     * Get a color in a light.
     * 
     * @param values The values of the light, in the order of {@link LightTone}.
     * @param color The color, as {@code 0xAARRGGBB}.
     * @return The color in the light, opaque.
     */
    static int light(double[] values, int color)
    {
        final double red = (color >> 2 * BITS & FULL) / (double) FULL;
        final double green = (color >> BITS & FULL) / (double) FULL;
        final double blue = (color & FULL) / (double) FULL;
        final double bright = RED * red + GREEN * green + BLUE * blue;
        final double water = step(LightFilter.WATER_FROM, LightFilter.WATER_TO, blue - red);
        final double strength = values[0] * (1.0 - LightTuning.PAINT_KEPT * getPaint(red, green, blue));
        int result = 0;
        for (int component = 0; component < COMPONENTS; component++)
        {
            final int shift = (COMPONENTS - 1 - component) * BITS;
            final double own = (color >> shift & FULL) / (double) FULL;
            final double land = getRamp(values, LAND + component, bright);
            final double target = Values.lerp(land, getRamp(values, WATER + component, bright), water);
            result |= (int) Math.round(Values.lerp(own, target, strength) * FULL) << shift;
        }
        return Argb.OPAQUE | result;
    }

    @Override
    public void apply(int[] source,
                      int sourceWidth,
                      int sourceHeight,
                      int[] target,
                      int targetWidth,
                      int targetHeight)
    {
        final int count = targetWidth * targetHeight;
        int last = 0;
        int result = 0;
        for (int pixel = 0; pixel < count; pixel++)
        {
            final int color = source[pixel] | Argb.OPAQUE;
            if (color != last)
            {
                final int rank = color * MIXER >>> Integer.SIZE - RANK_BITS;
                if (colors[rank] != color)
                {
                    colors[rank] = color;
                    lit[rank] = light(color);
                }
                last = color;
                result = lit[rank];
            }
            target[pixel] = result;
        }
    }

    @Override
    public void setParameter(String name, float value)
    {
        final int index = LightFilter.NAMES.indexOf(name);
        if (Double.compare(values[index], value) != 0)
        {
            values[index] = value;
            Arrays.fill(colors, 0);
        }
    }
}
