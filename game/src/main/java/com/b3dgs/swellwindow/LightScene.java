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
package com.b3dgs.swellwindow;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.Resources;

/**
 * The light of the hour and the wind on the sea, for the scene of a beach: both follow the clock and the weather of its
 * session. The wind is drawn with pieces laid on the water; the streaks and the light are given to the renderer where
 * it can do them.
 */
final class LightScene implements AutoCloseable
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
    /** What the renderer does to the world drawn. */
    private LightEffects effects = LightEffects.NONE;

    /**
     * Create the light and the wind of a time.
     * 
     * @param sheets The pieces of the wind.
     * @param weather The weather of the game.
     * @param waves The waves of the slot, which gives the time.
     */
    private LightScene(WindSheets sheets, Weather weather, SlotWaves waves)
    {
        super();
        this.sheets = sheets;
        this.weather = weather;
        this.waves = waves;
        light = new Light(waves.getDate());
        wind = weather.wind(waves.getDate());
        breeze = new WindBreeze(wind);
        painter = new WindPainter(sheets, waves.getField(), breeze, Tuning.VIEW_HEIGHT);
        crests = new WindCrests(sheets, waves.getField(), breeze, Tuning.VIEW_HEIGHT);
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
        return new LightScene(new WindSheets(resources, images), weather, waves);
    }

    /**
     * Set what the renderer does to the world drawn, from the next frame on.
     * 
     * @param effects The effects, {@link LightEffects#NONE} for none.
     */
    void setEffects(LightEffects effects)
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
     * Draw the wind on the waves: the white caps, and the spray off those that break.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     */
    void renderSpray(CommandBuffer commands, ViewWindow window)
    {
        painter.renderCaps(commands, window);
        crests.render(commands, window);
    }

    /**
     * Give the world drawn so far to the renderer: the wind on the water where it draws it, then the light.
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
    }

    /**
     * Give a picture without any beach to the renderer: the light only.
     * 
     * @param commands The frame to fill, its viewport the whole frame.
     */
    void renderTone(CommandBuffer commands)
    {
        effects.light(commands, light.getTone());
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
     * Get the wind on the sea.
     * 
     * @return The wind, to read only.
     */
    WindBreeze getBreeze()
    {
        return breeze;
    }

    /**
     * Release the images.
     */
    @Override
    public void close()
    {
        sheets.close();
    }
}
