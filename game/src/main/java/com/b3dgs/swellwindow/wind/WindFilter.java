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
package com.b3dgs.swellwindow.wind;

import java.util.List;

import com.b3dgs.lionengine.Values;
import com.b3dgs.lionengine.render.CpuFilter;
import com.b3dgs.lionengine.render.CustomFilter;
import com.b3dgs.lionengine.render.FilterKind;
import com.b3dgs.lionengine.render.FilterParameter;
import com.b3dgs.lionengine.render.OutputFilter;
import com.b3dgs.lionengine.render.RenderBackend;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.ViewScale;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.light.LightTuning;

/**
 * The streaks of the wind drawn on the water by a shader, as {@link WindPainter} lays its pieces: the same kind of
 * places on the water that go with the wind, the same gusts and the same shelter of the land, but each along the very
 * direction of the wind. A renderer in software does not have it.
 */
public final class WindFilter implements CustomFilter
{
    /** The filter. */
    public static final OutputFilter FILTER = new OutputFilter("swellwindow:wind", FilterKind.POST);

    /** The shader. */
    private static final ResourceKey SHADER = new ResourceKey("shaders/wind.frag");
    /** Column of the left of the view on the water that goes with the wind. */
    private static final String ORIGIN_X = "originX";
    /** Row of the top of the view on the water that goes with the wind. */
    private static final String ORIGIN_Y = "originY";
    /** Pixels of the frame cut from the first column. */
    private static final String CUT_X = "cutX";
    /** Pixels of the frame cut from the first row. */
    private static final String CUT_Y = "cutY";
    /** Pixels of the frame in one of the beach. */
    private static final String ZOOM = "zoom";
    /** Time, in lives of a streak. */
    private static final String LIVES = "lives";
    /** How much the wind marks the water. */
    private static final String FORCE = "force";
    /** Way of the wind to the right. */
    private static final String WAY_X = "wayX";
    /** Way of the wind to the bottom. */
    private static final String WAY_Y = "wayY";
    /** How much the wind comes from the land. */
    private static final String OFFSHORE = "offshore";
    /** Row of the shoreline in the view, in pixels of the beach. */
    private static final String SHORE = "shore";
    /** Lives after which the time starts again. */
    private static final double LIVES_MAX = 64.0;
    /** Largest zoom. */
    private static final float ZOOM_MAX = 8.0F;

    /**
     * Create the filter, to register once with a renderer.
     */
    public WindFilter()
    {
        super();
    }

    /**
     * Give the wind of a frame to a renderer.
     * 
     * @param renderer The renderer, with the filter registered.
     * @param window The part of the beach in view.
     * @param breeze The wind.
     */
    public static void set(RenderBackend renderer, ViewWindow window, WindBreeze breeze)
    {
        final double shore = ViewScale.toRow(0.0, SeaTuning.SEA_ROWS) - window.getTop();
        final double lives = breeze.getClock() / LightTuning.STREAK_SECONDS;
        set(renderer, ORIGIN_X, toOrigin(window.getLeft() - breeze.getDriftX()));
        set(renderer, ORIGIN_Y, toOrigin(window.getTop() - breeze.getDriftY()));
        set(renderer, CUT_X, -window.getViewport().x());
        set(renderer, CUT_Y, -window.getViewport().y());
        set(renderer, ZOOM, window.getViewport().zoom());
        set(renderer, LIVES, Values.wrap(lives, LIVES_MAX));
        set(renderer, FORCE, breeze.getStreaks());
        set(renderer, WAY_X, breeze.getRight());
        set(renderer, WAY_Y, breeze.getDown());
        set(renderer, OFFSHORE, breeze.getOffshore());
        set(renderer, SHORE, shore);
    }

    /**
     * Give a value to a renderer.
     * 
     * @param renderer The renderer.
     * @param name The name of the parameter.
     * @param value The value.
     */
    private static void set(RenderBackend renderer, String name, double value)
    {
        renderer.setParameter(FILTER, name, (float) value);
    }

    /**
     * Get a place on the water in the part that is the same again and again, on a whole pixel.
     * 
     * @param place The place, in pixels.
     * @return The place, from 0 to {@link LightTuning#WIND_PERIOD}.
     */
    private static double toOrigin(double place)
    {
        final long origin = Math.floorMod(Math.round(place), (long) LightTuning.WIND_PERIOD);
        return (double) origin;
    }

    /**
     * Create a parameter that starts at the bottom of its range.
     * 
     * @param name The name.
     * @param minimum The least value.
     * @param maximum The largest value.
     * @return The parameter.
     */
    private static FilterParameter create(String name, float minimum, float maximum)
    {
        return new FilterParameter(name, minimum, minimum, maximum);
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
        final int cycle = LightTuning.WIND_PERIOD;
        final float period = (float) cycle;
        final int rows = SeaTuning.SEA_ROWS + SeaTuning.SEA_FAR_ROWS;
        final float height = (float) rows;
        return List.of(create(ORIGIN_X, 0.0F, period),
                       create(ORIGIN_Y, 0.0F, period),
                       create(CUT_X, 0.0F, ZOOM_MAX),
                       create(CUT_Y, 0.0F, ZOOM_MAX),
                       create(ZOOM, 1.0F, ZOOM_MAX),
                       create(LIVES, 0.0F, (float) LIVES_MAX),
                       create(FORCE, 0.0F, 1.0F),
                       create(WAY_X, -1.0F, 1.0F),
                       create(WAY_Y, -1.0F, 1.0F),
                       create(OFFSHORE, 0.0F, 1.0F),
                       create(SHORE, -height, height));
    }

    @Override
    public CpuFilter getCpuFilter()
    {
        return null;
    }
}
