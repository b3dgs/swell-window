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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.render.CpuFilter;
import com.b3dgs.lionengine.render.CustomFilter;
import com.b3dgs.lionengine.render.FilterParameter;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.wind.WindFilter;

/**
 * Test {@link LightFilter}, {@link LightGrade} and {@link WindFilter}: their shaders cannot run here, so their text is
 * read.
 */
final class LightFilterTest
{
    /**
     * Read the shader of a filter.
     * 
     * @param filter The filter.
     * @return Its text.
     */
    private static String read(CustomFilter filter)
    {
        return new String(Game.createResources().readBytes(filter.getFragmentShader(), 1 << 16),
                          StandardCharsets.UTF_8);
    }

    /**
     * Get a constant of a shader.
     * 
     * @param shader The text of the shader.
     * @param name The name of the constant.
     * @return Its value.
     */
    private static double getConstant(String shader, String name)
    {
        final Matcher matcher = Pattern.compile("const float " + name + " = ([0-9.]+);").matcher(shader);
        assertTrue(matcher.find(), name);
        return Double.parseDouble(matcher.group(1));
    }

    /**
     * Assert that a shader declares each parameter of its filter, and nothing the engine does not give.
     * 
     * @param filter The filter.
     */
    private static void assertParameters(CustomFilter filter)
    {
        final String shader = read(filter);
        for (final FilterParameter parameter : filter.getParameters())
        {
            assertTrue(shader.contains("uniform float " + parameter.name() + ";"), parameter.name());
        }
        assertEquals(filter.getParameters().size(), shader.split("uniform float ", -1).length - 1);
    }

    /**
     * Test that the shader of the light has the parameters of its filter and the numbers of the Java code.
     */
    @Test
    void testLightShader()
    {
        final LightFilter light = new LightFilter();
        assertParameters(light);
        assertEquals(LightTone.SIZE, light.getParameters().size());
        final String lights = read(light);
        assertEquals(LightTone.DARK, getConstant(lights, "DARK"));
        assertEquals(LightTone.MIDDLE, getConstant(lights, "MIDDLE"));
        assertEquals(LightFilter.WATER_FROM, getConstant(lights, "WATER_FROM"));
        assertEquals(LightFilter.WATER_TO, getConstant(lights, "WATER_TO"));
        assertEquals(LightFilter.WARM_FROM, getConstant(lights, "WARM_FROM"));
        assertEquals(LightFilter.WARM_TO, getConstant(lights, "WARM_TO"));
        assertEquals(LightFilter.GREEN_FROM, getConstant(lights, "GREEN_FROM"));
        assertEquals(LightFilter.GREEN_TO, getConstant(lights, "GREEN_TO"));
        assertEquals(LightFilter.BLUE_FROM, getConstant(lights, "BLUE_FROM"));
        assertEquals(LightFilter.BLUE_TO, getConstant(lights, "BLUE_TO"));
        assertEquals(LightTuning.PAINT_KEPT, getConstant(lights, "PAINT_KEPT"));
    }

    /**
     * Test that the shader of the wind has the parameters of its filter and the numbers of the Java code.
     */
    @Test
    void testWindShader()
    {
        final WindFilter wind = new WindFilter();
        assertParameters(wind);
        assertNull(wind.getCpuFilter());
        final String winds = read(wind);
        assertEquals(LightTuning.STREAK_CELL, getConstant(winds, "CELL"));
        assertEquals(LightTuning.WIND_PERIOD, getConstant(winds, "PERIOD"));
        assertEquals(LightTuning.WIND_PERIOD, getConstant(winds, "CELL") * getConstant(winds, "CELLS"));
        assertEquals(LightTuning.WIND_FETCH * Tuning.VIEW_SCALE, getConstant(winds, "FETCH"));
        assertEquals(LightTuning.STREAK_LEAST, getConstant(winds, "LEAST"));
        assertEquals(LightTuning.STREAK_GUST, getConstant(winds, "GUST"));
        assertEquals(LightTuning.STREAK_SHORT, getConstant(winds, "SHORT"));
    }

    /**
     * Test the light given to a frame in software: each pixel is the color of the light, whatever the frames before.
     */
    @Test
    void testFrame()
    {
        final LightGrade grade = new LightGrade();
        final int count = 1 << 16;
        final int[] source = new int[count];
        for (int pixel = 0; pixel < count; pixel++)
        {
            source[pixel] = 0xFF000000 | pixel / 3 * 0x2F1D;
        }
        final int[] target = new int[count];
        apply(grade, source, target);
        assertArrayEquals(source, target);
        for (final LightTone tone : Arrays.asList(LightTuning.DAWN, LightTuning.COPPER))
        {
            for (int index = 0; index < LightTone.SIZE; index++)
            {
                grade.setParameter(LightFilter.NAMES.get(index), (float) tone.get(index));
            }
            apply(grade, source, target);
            assertArrayEquals(Arrays.stream(source).map(grade::light).toArray(), target);
        }
    }

    /**
     * Give the light to a frame.
     * 
     * @param filter The light.
     * @param source The frame.
     * @param target The frame in the light.
     */
    private static void apply(CpuFilter filter, int[] source, int[] target)
    {
        filter.apply(source, 256, 256, target, 256, 256);
    }
}
