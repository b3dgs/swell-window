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
package com.b3dgs.swellwindow.scene;

import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.RenderBackend;
import com.b3dgs.swellwindow.air.AirFilter;
import com.b3dgs.swellwindow.air.AirVeil;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.light.LightFilter;
import com.b3dgs.swellwindow.light.LightTone;
import com.b3dgs.swellwindow.wind.WindBreeze;
import com.b3dgs.swellwindow.wind.WindFilter;

/**
 * What a renderer does to the world of a frame once it is drawn: the wind on the water, then
 * the light of the hour, then the veils of the sky. The world is on the layer
 * {@link #WORLD}; all the interface is on the layers over it, which nothing here changes.
 */
public final class LightEffects
{
    /** The layer of the world. */
    public static final int WORLD = 0;
    /** No effect: the world as it is drawn. */
    public static final LightEffects NONE = new LightEffects(null);

    /** The renderer, <code>null</code> for none. */
    private final RenderBackend renderer;
    /** The last light given to the renderer. */
    private LightTone last = LightTone.NEUTRAL;
    /** If pieces are laid even where the renderer draws the wind. */
    private boolean windPieces;
    /** If the renderer draws the wind on the water. */
    private boolean wind;
    /** If the renderer lights the world. */
    private boolean light;
    /** If the renderer lays the veils of the sky. */
    private boolean air;

    /**
     * Create the effects.
     * 
     * @param renderer The renderer, <code>null</code> for none.
     */
    private LightEffects(RenderBackend renderer)
    {
        super();
        this.renderer = renderer;
        if (renderer != null)
        {
            wind = renderer.isSupported(WindFilter.FILTER);
            light = renderer.isSupported(LightFilter.FILTER);
            air = renderer.isSupported(AirFilter.FILTER);
        }
    }

    /**
     * Give the effects to a renderer. To call once for a renderer, before its first frame.
     * 
     * @param renderer The renderer.
     * @return The effects it can do, to {@link #prepare()} once the loop runs.
     */
    public static LightEffects of(RenderBackend renderer)
    {
        renderer.register(new WindFilter());
        renderer.register(new LightFilter());
        renderer.register(new AirFilter());
        return new LightEffects(renderer);
    }

    /**
     * Make the renderer ready for each effect, and learn which ones it cannot do after all: a driver may refuse a
     * shader the renderer supports, and its first frame would then end the game. Such an effect is left out: the
     * wind is laid in pieces, the light and the veils of the sky are not drawn. To call on the thread of the loop
     * once the platform is started, while loading: the renderer compiles its shaders here.
     */
    public void prepare()
    {
        if (renderer != null)
        {
            wind = renderer.prepare(WindFilter.FILTER);
            light = renderer.prepare(LightFilter.FILTER);
            air = renderer.prepare(AirFilter.FILTER);
        }
    }

    /**
     * Light the world drawn so far, inside the current viewport.
     * 
     * @param commands The frame to fill.
     * @param tone The light. The one of the day costs nothing.
     */
    void light(CommandBuffer commands, LightTone tone)
    {
        if (!light || tone.isNeutral())
        {
            return;
        }
        if (!tone.equals(last))
        {
            last = tone;
            for (int index = 0; index < LightTone.SIZE; index++)
            {
                renderer.setParameter(LightFilter.FILTER, LightFilter.NAMES.get(index), (float) tone.get(index));
            }
        }
        commands.effect(WORLD, LightFilter.FILTER);
    }

    /**
     * Lay the veils of the sky over the world drawn so far, lit already, inside the current viewport.
     * 
     * @param commands The frame to fill.
     * @param veil The veils. A clear sky costs nothing.
     */
    void air(CommandBuffer commands, AirVeil veil)
    {
        if (!air || veil.isClear())
        {
            return;
        }
        for (int index = 0; index < AirVeil.NAMES.size(); index++)
        {
            renderer.setParameter(AirFilter.FILTER, AirVeil.NAMES.get(index), (float) veil.get(index));
        }
        commands.effect(WORLD, AirFilter.FILTER);
    }

    /**
     * Choose who draws the streaks of the wind, for a test or to compare both.
     * 
     * @param pieces <code>true</code> to lay pieces even where the renderer draws them itself.
     */
    void setWindPieces(boolean pieces)
    {
        windPieces = pieces;
    }

    /**
     * Check if the renderer draws the streaks of the wind itself.
     * 
     * @return <code>true</code> if so, <code>false</code> to lay pieces.
     */
    boolean isWindDrawn()
    {
        return !windPieces && wind;
    }

    /**
     * Draw the streaks of the wind on the water of the world drawn so far.
     * 
     * @param commands The frame to fill, its viewport the whole frame.
     * @param window The part of the beach in view.
     * @param breeze The wind.
     */
    void wind(CommandBuffer commands, ViewWindow window, WindBreeze breeze)
    {
        WindFilter.set(renderer, window, breeze);
        commands.effect(WORLD, WindFilter.FILTER);
    }
}
