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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.b3dgs.lionengine.render.CpuFilter;
import com.b3dgs.lionengine.render.CustomFilter;
import com.b3dgs.lionengine.render.FilterKind;
import com.b3dgs.lionengine.render.FilterParameter;
import com.b3dgs.lionengine.render.OutputFilter;
import com.b3dgs.lionengine.resources.ResourceKey;

/**
 * The light of the hour given to the world of a frame: by a shader where the renderer draws with one, by
 * {@link LightGrade} where it draws in software. Its parameters are the values of a {@link LightTone}.
 */
public final class LightFilter implements CustomFilter
{
    /** The filter. */
    public static final OutputFilter FILTER = new OutputFilter("swellwindow:light", FilterKind.POST);
    /** How much more blue than red a color starts to be water, from 0 to 1. */
    static final double WATER_FROM = 0.02;
    /** How much more blue than red a color is only water, from 0 to 1. */
    static final double WATER_TO = 0.22;
    /** How much more red than blue a color starts to be a paint, over the sand and the skin, from 0 to 1. */
    static final double WARM_FROM = 0.42;
    /** How much more red than blue a color is only a paint, from 0 to 1. */
    static final double WARM_TO = 0.62;
    /** How much more green than both others a color starts to be a paint, over shallow water, from 0 to 1. */
    static final double GREEN_FROM = 0.19;
    /** How much more green than both others a color is only a paint, from 0 to 1. */
    static final double GREEN_TO = 0.26;
    /** How much more blue than green a color starts to be a paint, over the deep water, from 0 to 1. */
    static final double BLUE_FROM = 0.22;
    /** How much more blue than green a color is only a paint, from 0 to 1. */
    static final double BLUE_TO = 0.29;
    /** The names of the parameters, in the order of the values of a {@link LightTone}. */
    public static final List<String> NAMES = Collections.unmodifiableList(createNames());

    /** The shader. */
    private static final ResourceKey SHADER = new ResourceKey("shaders/light.frag");

    /**
     * Create the filter, to register once with a renderer.
     */
    public LightFilter()
    {
        super();
    }

    /**
     * Create the names of the parameters.
     * 
     * @return The names.
     */
    private static List<String> createNames()
    {
        final List<String> names = new ArrayList<>();
        names.add("strength");
        for (final String matter : List.of("water", "land"))
        {
            addTones(names, matter);
        }
        return names;
    }

    /**
     * Add the names of the three tones of a matter, each with its three components.
     * 
     * @param names The names to add to.
     * @param matter The matter: the water or the land.
     */
    private static void addTones(List<String> names, String matter)
    {
        for (final String part : List.of("Dark", "Middle", "Bright"))
        {
            for (final String component : List.of("Red", "Green", "Blue"))
            {
                names.add(matter + part + component);
            }
        }
    }

    @Override
    public OutputFilter getFilter()
    {
        return FILTER;
    }

    @Override
    public ResourceKey getFragmentShader()
    {
        return SHADER;
    }

    @Override
    public List<FilterParameter> getParameters()
    {
        return NAMES.stream().map(name -> new FilterParameter(name, 0.0F, 0.0F, 1.0F)).toList();
    }

    @Override
    public CpuFilter getCpuFilter()
    {
        return new LightGrade();
    }
}
