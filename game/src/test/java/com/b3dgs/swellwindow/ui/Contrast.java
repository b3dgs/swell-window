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
package com.b3dgs.swellwindow.ui;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

import com.b3dgs.lionengine.graphics.PixelBuffer;
import com.b3dgs.lionengine.graphics.PngDecoder;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.swellwindow.Game;

/**
 * Measures how well a text is told from what it is written on.
 */
public final class Contrast
{
    /** Least contrast of a text. */
    public static final double TEXT = 4.5;
    /** Least contrast of a sign. */
    public static final double SIGN = 3.0;

    /**
     * Get the contrast of two colors, as the web content accessibility guidelines define it.
     * 
     * @param one The first color.
     * @param other The second color.
     * @return The contrast, from 1 to 21.
     */
    public static double of(int one, int other)
    {
        final double first = getLuminance(one) + 0.05;
        final double second = getLuminance(other) + 0.05;
        return Math.max(first, second) / Math.min(first, second);
    }

    /**
     * Get the color in the middle of a frame.
     * 
     * @param frame The name of its image.
     * @return The color.
     */
    public static int getGround(String frame)
    {
        try (InputStream input = Game.createResources().open(new ResourceKey("ui/" + frame + ".png")))
        {
            final PixelBuffer image = new PngDecoder().decode(input);
            return image.getPixel(image.getWidth() / 2, image.getHeight() / 2);
        }
        catch (final IOException exception)
        {
            throw new UncheckedIOException(exception);
        }
    }

    /**
     * Get how bright a color is.
     * 
     * @param color The color.
     * @return The luminance, from 0 to 1.
     */
    private static double getLuminance(int color)
    {
        return 0.2126 * getLinear(color >> 16) + 0.7152 * getLinear(color >> 8) + 0.0722 * getLinear(color);
    }

    /**
     * Get the light of a component.
     * 
     * @param component The component, in the lowest bits.
     * @return The light, from 0 to 1.
     */
    private static double getLinear(int component)
    {
        final double value = (component & 0xFF) / 255.0;
        return value <= 0.04045 ? value / 12.92 : StrictMath.pow((value + 0.055) / 1.055, 2.4);
    }

    /**
     * Private constructor.
     */
    private Contrast()
    {
        throw new UnsupportedOperationException();
    }
}
