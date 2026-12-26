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

import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.air.AirScene;
import com.b3dgs.swellwindow.air.AirSheets;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.light.Light;
import com.b3dgs.swellwindow.surfer.SlotWaves;
import com.b3dgs.swellwindow.weather.Weather;
import com.b3dgs.swellwindow.weather.Wind;
import com.b3dgs.swellwindow.wind.WindBreeze;
import com.b3dgs.swellwindow.wind.WindCrests;
import com.b3dgs.swellwindow.wind.WindPainter;
import com.b3dgs.swellwindow.wind.WindSheets;

/**
 * The light of the hour, the wind on the sea and the sky of the slot, for the scene of a beach: all follow the clock
 * and the weather of its session. The wind is drawn with pieces laid on the water; the streaks, the light and the
 * veils of the sky are given to the renderer where it can do them.
 */
public final class LightScene implements AutoCloseable
{
    /** The weather of the game. */
    private final Weather weather;
    /** The waves of the slot, and its clock. */
    private final SlotWaves waves;
    /** The light of the hour. */
    private final Light light;
    /** The wind of the rules at the last look. */
    private Wind wind;
    /** Time since the last look at the wind, in seconds. */
    private double windTime;
    /** The wind on the sea. */
    private final WindBreeze breeze;
    /** The pieces of the wind. */
    private final WindSheets sheets;
    /** The drawing of the wind. */
    private final WindPainter painter;
    /** The drawing of the wind on the waves. */
    private final WindCrests crests;
    /** The sky of the slot. */
    private final AirScene air;
    /** What the renderer does to the world drawn. */
    private LightEffects effects = LightEffects.NONE;

    /**
     * Create the light and the wind of a time.
     * 
     * @param sheets The pieces of the wind.
     * @param pieces The pieces of what the air carries.
     * @param weather The weather of the game.
     * @param waves The waves of the slot, which gives the time.
     */
    private LightScene(WindSheets sheets, AirSheets pieces, Weather weather, SlotWaves waves)
    {
        super();
        this.sheets = sheets;
        this.weather = weather;
        this.waves = waves;
        light = new Light(waves.getDate());
        wind = weather.wind(waves.getDate());
        breeze = new WindBreeze(wind);
        painter = new WindPainter(sheets, waves.getField(), breeze, SeaTuning.SEA_ROWS);
        crests = new WindCrests(sheets, waves.getField(), breeze, SeaTuning.SEA_ROWS);
        air = new AirScene(pieces, weather, waves, breeze);
    }

    /**
     * Create the light and the wind of a session.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     * @param weather The weather of the game.
     * @param waves The waves of the slot, which gives the time.
     * @return The light and the wind, closed with the scene.
     */
    static LightScene of(Resources resources, ImageCache images, Weather weather, SlotWaves waves)
    {
        return new LightScene(new WindSheets(resources, images), new AirSheets(resources, images), weather, waves);
    }

    /**
     * Set what the renderer does to the world drawn, from the next frame on.
     * 
     * @param effects The effects, {@link LightEffects#NONE} for none.
     */
    public void setEffects(LightEffects effects)
    {
        this.effects = effects;
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        final double date = waves.getDate();
        light.update(stepSeconds, date);
        windTime += stepSeconds;
        if (windTime >= Tuning.VIEW_WIND_SECONDS)
        {
            windTime = 0.0;
            wind = weather.wind(date);
        }
        breeze.update(stepSeconds, wind);
        air.update(stepSeconds);
    }

    /**
     * Draw the wind on the water, under the waves.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     */
    void renderWater(CommandBuffer commands, ViewWindow window)
    {
        if (!effects.isWindDrawn())
        {
            painter.renderStreaks(commands, window);
        }
    }

    /**
     * Draw the wind on the waves: the white caps, and the spray off those that break; and on the dry sand: the wisps it
     * lifts.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     */
    void renderSpray(CommandBuffer commands, ViewWindow window)
    {
        painter.renderCaps(commands, window);
        crests.render(commands, window);
        air.renderSand(commands, window);
    }

    /**
     * Draw the rain over the beach and all that is on it.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     */
    void renderRain(CommandBuffer commands, ViewWindow window)
    {
        air.renderRain(commands, window);
    }

    /**
     * Give the world drawn so far to the renderer: the wind on the water where it draws it, the light, then the veils
     * of the sky.
     * 
     * @param commands The frame to fill, its viewport the whole frame.
     * @param window The part of the beach in view.
     */
    void renderLight(CommandBuffer commands, ViewWindow window)
    {
        if (effects.isWindDrawn() && breeze.getStreaks() > 0.0)
        {
            effects.wind(commands, window, breeze);
        }
        effects.light(commands, light.getTone());
        effects.air(commands, air.look(window, light.getTone()));
    }

    /**
     * Draw the rain before the ride seen from the front, then give the picture to the renderer: the light, then the
     * darkness of the rain. The veil with the distance is laid behind the wave by the picture itself, with
     * {@link #getAir()}.
     * 
     * @param commands The frame to fill, its viewport the whole frame.
     */
    void renderTone(CommandBuffer commands)
    {
        air.renderFront(commands);
        effects.light(commands, light.getTone());
        effects.air(commands, air.lookFront(light.getTone()));
    }

    /**
     * Get the light of the hour.
     * 
     * @return The light, to read only.
     */
    Light getLight()
    {
        return light;
    }

    /**
     * Get the wind of the rules, as the calendar tells it.
     * 
     * @return The wind at the last look, a second ago at most.
     */
    public Wind getWind()
    {
        return wind;
    }

    /**
     * Get the wind on the sea.
     * 
     * @return The wind, to read only.
     */
    public WindBreeze getBreeze()
    {
        return breeze;
    }

    /**
     * Get the sky.
     * 
     * @return The sky, to read only.
     */
    public AirScene getAir()
    {
        return air;
    }

    /**
     * Release the images.
     */
    @Override
    public void close()
    {
        sheets.close();
        air.close();
    }
}
