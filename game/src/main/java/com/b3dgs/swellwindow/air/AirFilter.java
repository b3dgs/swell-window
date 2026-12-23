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

import java.util.ArrayList;
import java.util.List;

import com.b3dgs.lionengine.render.CpuFilter;
import com.b3dgs.lionengine.render.CustomFilter;
import com.b3dgs.lionengine.render.FilterKind;
import com.b3dgs.lionengine.render.FilterParameter;
import com.b3dgs.lionengine.render.OutputFilter;
import com.b3dgs.lionengine.resources.ResourceKey;

/**
 * The fog, the hazes and the darkness of the rain given to the world of a frame: by a shader where the renderer draws
 * with one, by {@link AirMist} where it draws in software. Its parameters are the values of an {@link AirVeil}.
 */
public final class AirFilter implements CustomFilter
{
    /** The filter. */
    public static final OutputFilter FILTER = new OutputFilter("swellwindow:air", FilterKind.POST);

    /** The shader. */
    private static final ResourceKey SHADER = new ResourceKey("shaders/air.frag");
    /** Largest number of pixels of any place and of any size. */
    private static final float PIXELS = 4096.0F;

    /**
     * Create the filter, to register once with a renderer.
     */
    public AirFilter()
    {
        super();
    }

    /**
     * Create a parameter.
     * 
     * @param name The name, one of those of {@link AirVeil}.
     * @return The parameter, over the whole range it can need.
     */
    private static FilterParameter create(String name)
    {
        return switch (name)
        {
            case AirVeil.ZOOM, AirVeil.CUT_X, AirVeil.CUT_Y, AirVeil.ORIGIN_X, AirVeil.ORIGIN_Y, AirVeil.SEA_FAR,
                 AirVeil.LAND_FAR -> new FilterParameter(name, 1.0F, 0.0F, PIXELS);
            case AirVeil.SHORE -> new FilterParameter(name, 0.0F, -PIXELS, PIXELS);
            case AirVeil.LEAN -> new FilterParameter(name, 0.0F, -1.0F, 1.0F);
            default -> new FilterParameter(name, 0.0F, 0.0F, 1.0F);
        };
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
        final List<FilterParameter> parameters = new ArrayList<>();
        AirVeil.NAMES.forEach(name -> parameters.add(create(name)));
        return parameters;
    }

    @Override
    public CpuFilter getCpuFilter()
    {
        return new AirMist();
    }
}
