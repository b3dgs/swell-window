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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.render.FilterParameter;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.light.LightTone;
import com.b3dgs.swellwindow.weather.AirTuning;
import com.b3dgs.swellwindow.weather.Sky;
import com.b3dgs.swellwindow.weather.Wind;
import com.b3dgs.swellwindow.wind.WindBreeze;

/**
 * Test {@link AirFilter}, {@link AirMist} and {@link AirVeil}. The shader cannot run here, so its text is read.
 */
final class AirFilterTest
{
    /** Width of a frame, in pixels, not a whole number of the steps of the software. */
    private static final int WIDTH = 200;
    /** Color of the frame. */
    private static final int COLOR = 0xFF20609C;
    /** An opaque color. */
    private static final int OPAQUE = 0xFF000000;

    /** The veil in software. */
    private final AirMist mist = new AirMist();
    /** The view, over the whole beach across the shore. */
    private final ViewWindow window = new ViewWindow(WIDTH, Tuning.VIEW_HEIGHT);

    /**
     * Get the frame under a sky.
     * 
     * @param sky The sky.
     * @param color The color of the frame.
     * @return The frame, all of one color before.
     */
    private int[] draw(Sky sky, int color)
    {
        final AirVeil veil = new AirVeil();
        window.look(0.0, SeaTuning.SEA_ROWS - (double) Tuning.VIEW_HEIGHT, 1.0);
        veil.look(window, 0.0, new WindBreeze(new Wind(30.0, 5.0)), sky, LightTone.NEUTRAL);
        assertEquals(sky.equals(Sky.CLEAR), veil.isClear());
        for (final String name : AirVeil.NAMES)
        {
            mist.setParameter(name, (float) veil.get(name));
        }
        final int[] source = new int[WIDTH * Tuning.VIEW_HEIGHT];
        Arrays.fill(source, color);
        final int[] target = new int[source.length];
        mist.apply(source, WIDTH, Tuning.VIEW_HEIGHT, target, WIDTH, Tuning.VIEW_HEIGHT);
        return target;
    }

    /**
     * Get the mean brightness of a row.
     * 
     * @param frame The frame.
     * @param meters The distance of the row from the shoreline, in meters, positive toward the ocean.
     * @return The mean of the components, from 0 to 255.
     */
    private static double getLight(int[] frame, double meters)
    {
        final int row = (int) (Tuning.VIEW_HEIGHT - (meters + Tuning.VIEW_LAND) * Tuning.VIEW_SCALE);
        return Arrays.stream(frame, row * WIDTH, (row + 1) * WIDTH)
                     .mapToDouble(color -> ((color >> 16 & 0xFF) + (color >> 8 & 0xFF) + (color & 0xFF)) / 3.0)
                     .average()
                     .orElseThrow();
    }

    /**
     * Test that the shader has the parameters of its filter and the numbers of the Java code.
     */
    @Test
    void testShader()
    {
        final AirFilter filter = new AirFilter();
        final String shader = new String(Game.createResources().readBytes(filter.getFragmentShader(), 1 << 16),
                                         StandardCharsets.UTF_8);
        final List<FilterParameter> parameters = filter.getParameters();
        assertEquals(AirVeil.NAMES, parameters.stream().map(FilterParameter::name).toList());
        for (final String name : AirVeil.NAMES)
        {
            assertTrue(shader.contains("uniform float " + name + ";"), name);
        }
        assertEquals(parameters.size(), shader.split("uniform float ", -1).length - 1);
        final double near = AirTuning.SEA_NEAR * Tuning.VIEW_SCALE;
        final double land = AirTuning.LAND_NEAR * Tuning.VIEW_SCALE;
        final List<String> constants = List.of("BANK_WIDTH = " + (double) AirTuning.BANK_WIDTH,
                                               "BANK_HEIGHT = " + (double) AirTuning.BANK_HEIGHT,
                                               "BANKS = " + (double) AirTuning.BANKS,
                                               "LARGE = " + AirMist.LARGE,
                                               "BANK_FROM = " + AirMist.BANK_FROM,
                                               "BANK_TO = " + AirMist.BANK_TO,
                                               "SEA_NEAR = " + near,
                                               "LAND_NEAR = " + land,
                                               "DIM_RED = " + AirTuning.DIM_RED,
                                               "DIM_GREEN = " + AirTuning.DIM_GREEN,
                                               "DIM_BLUE = " + AirTuning.DIM_BLUE);
        for (final String constant : constants)
        {
            assertTrue(shader.contains("const float " + constant + ";"), constant);
        }
    }

    /**
     * Test that a clear sky leaves the frame as it is, and that every pixel stays opaque under any other.
     */
    @Test
    void testClear()
    {
        final int[] frame = new int[WIDTH * Tuning.VIEW_HEIGHT];
        Arrays.fill(frame, COLOR);
        assertArrayEquals(frame, draw(Sky.CLEAR, COLOR));
        final int[] veiled = draw(new Sky(0.5, 0.5, 0.5, 0.5), COLOR);
        assertTrue(Arrays.stream(veiled).allMatch(color -> (color & OPAQUE) == OPAQUE));
        assertArrayEquals(frame, draw(Sky.CLEAR, COLOR));
    }

    /**
     * Test that the fog and the haze of salt grow toward the open water, leave the sand as it is, and never hide what
     * is under them.
     */
    @Test
    void testSea()
    {
        final double light = getLight(draw(Sky.CLEAR, COLOR), 0.0);
        for (final Sky sky : List.of(new Sky(1.0, 0.0, 0.0, 0.0), new Sky(0.0, 1.0, 0.0, 0.0)))
        {
            final int[] frame = draw(sky, COLOR);
            assertEquals(light, getLight(frame, -20.0), sky.toString());
            assertEquals(light, getLight(frame, -100.0), sky.toString());
            final double edge = getLight(frame, 5.0);
            final double inside = getLight(frame, 60.0);
            final double open = getLight(frame, 230.0);
            assertTrue(edge < light + 6.0, sky + " at the edge " + edge);
            assertTrue(edge < inside && inside < open, sky + ": " + edge + ", " + inside + ", " + open);
            // a white wave over it is still told from the water
            final double white = getLight(draw(sky, 0xFFF4F8F8), 230.0);
            assertTrue(white - open > 30.0, sky + " leaves " + (white - open));
        }
    }

    /**
     * Test that the warm haze pales the sand, more toward the dune, and leaves the sea as it is.
     */
    @Test
    void testLand()
    {
        final int[] frame = draw(new Sky(0.0, 0.0, 1.0, 0.0), COLOR);
        final double light = getLight(draw(Sky.CLEAR, COLOR), 0.0);
        assertEquals(light, getLight(frame, 5.0));
        assertEquals(light, getLight(frame, 200.0));
        assertTrue(getLight(frame, -40.0) > light);
        assertTrue(getLight(frame, -105.0) > getLight(frame, -40.0));
    }

    /**
     * Test that the rain darkens the picture, and a little more when stronger, cooler than it was.
     */
    @Test
    void testRain()
    {
        final int grey = 0xFFB0B0B0;
        final int[] light = draw(new Sky(0.0, 0.0, 0.0, 0.3), grey);
        final int[] strong = draw(new Sky(0.0, 0.0, 0.0, 1.0), grey);
        assertTrue(getLight(light, 0.0) < 0xB0);
        assertTrue(getLight(strong, 0.0) < getLight(light, 0.0));
        assertTrue(getLight(strong, 0.0) > 0.75 * 0xB0);
        final int color = strong[(Tuning.VIEW_HEIGHT - (int) Tuning.VIEW_LAND * Tuning.VIEW_SCALE) * WIDTH];
        assertTrue((color & 0xFF) > (color >> 16 & 0xFF), Integer.toHexString(color));
    }

    /**
     * Test that the banks are soft: no step from a pixel to the next one, even between two places worked out.
     */
    @Test
    void testSoft()
    {
        final int[] frame = draw(new Sky(1.0, 0.0, 0.0, 0.0), COLOR);
        int most = 0;
        boolean banks = false;
        for (int pixel = 1; pixel < WIDTH * Tuning.VIEW_HEIGHT; pixel++)
        {
            if (pixel % WIDTH != 0)
            {
                final int step = Math.abs((frame[pixel] >> 16 & 0xFF) - (frame[pixel - 1] >> 16 & 0xFF));
                most = Math.max(most, step);
                banks |= step > 0;
            }
        }
        assertTrue(banks);
        assertTrue(most <= 4, "step of " + most);
        assertEquals(AirMist.getBank(10.0, 20.0),
                     AirMist.getBank(10.0 + AirTuning.BANK_WIDTH * AirTuning.BANKS, 20.0),
                     1.0e-9);
    }
}
