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

import com.b3dgs.lionengine.Values;
import com.b3dgs.lionengine.graphics.Argb;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.front.FrontTuning;
import com.b3dgs.swellwindow.light.LightTone;
import com.b3dgs.swellwindow.surfer.SlotWaves;
import com.b3dgs.swellwindow.waves.WaveField;
import com.b3dgs.swellwindow.weather.AirTuning;
import com.b3dgs.swellwindow.weather.Sky;
import com.b3dgs.swellwindow.weather.Weather;
import com.b3dgs.swellwindow.wind.WindBreeze;

/**
 * The sky of the slot, over the beach and behind a ride seen from the front: its strength goes smoothly from
 * the one of a slot to the next one, and a session starts with the whole one. The rain and the sand are drawn with
 * pieces; the fog, the hazes and the darkness of the rain are given to the renderer.
 */
public final class AirScene implements AutoCloseable
{
    /** Places across the view the edge of the water is looked at. */
    private static final int EDGES = 8;
    /** Middle of a place. */
    private static final double HALF = 0.5;

    /** The pieces. */
    private final AirSheets sheets;
    /** The weather of the game. */
    private final Weather weather;
    /** The waves of the slot, which gives the time. */
    private final SlotWaves waves;
    /** The wind. */
    private final WindBreeze breeze;
    /** The rain. */
    private final AirRain rain;
    /** The sand that flies. */
    private final AirSand sand;
    /** What the renderer does to the colors. */
    private final AirVeil veil = new AirVeil();
    /** The start of the slot whose sky is there. */
    private double slotStart;
    /** The sky of the slot. */
    private Sky sky;
    /** The sky left behind. */
    private Sky last;
    /** The sky shown. */
    private Sky shown;
    /** The part of the way from the sky left behind, from 0 to 1. */
    private double way = 1.0;

    /**
     * Create the sky of a slot.
     * 
     * @param sheets The pieces, closed with this.
     * @param weather The weather of the game.
     * @param waves The waves of the slot, which gives the time.
     * @param breeze The wind.
     */
    public AirScene(AirSheets sheets, Weather weather, SlotWaves waves, WindBreeze breeze)
    {
        super();
        this.sheets = sheets;
        this.weather = weather;
        this.waves = waves;
        this.breeze = breeze;
        rain = new AirRain(sheets, waves.getField(), breeze, SeaTuning.SEA_ROWS);
        sand = new AirSand(sheets, waves.getField(), breeze, SeaTuning.SEA_ROWS);
        slotStart = waves.getStart();
        sky = findSky();
        last = sky;
        shown = sky;
    }

    /**
     * Get the sky of the rules for the slot of the waves.
     * 
     * @return The sky.
     */
    private Sky findSky()
    {
        return weather.sky(Calendar.day(slotStart), waves.getSlot());
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    public void update(double stepSeconds)
    {
        if (Double.compare(waves.getStart(), slotStart) != 0)
        {
            slotStart = waves.getStart();
            last = shown;
            sky = findSky();
            way = 0.0;
        }
        if (way < 1.0)
        {
            way = Math.min(1.0, way + stepSeconds / AirTuning.AIR_SECONDS);
            shown = last.mix(sky, Curve.smooth(way));
        }
    }

    /**
     * Draw the rain over the beach.
     * 
     * @param commands The frame to fill, its viewport the one of the window.
     * @param window The part of the beach in view.
     */
    public void renderRain(CommandBuffer commands, ViewWindow window)
    {
        rain.render(commands, window, shown.rain());
    }

    /**
     * Draw the sand the wind lifts.
     * 
     * @param commands The frame to fill, its viewport the one of the window.
     * @param window The part of the beach in view.
     */
    public void renderSand(CommandBuffer commands, ViewWindow window)
    {
        sand.render(commands, window, shown.rain());
    }

    /**
     * Draw the rain before the ride seen from the front.
     * 
     * @param commands The frame to fill, its viewport the whole frame before and after.
     */
    public void renderFront(CommandBuffer commands)
    {
        rain.renderFront(commands, shown.rain());
    }

    /**
     * Get the edge of the water in front of the view, so that the fog stays on the sea at any tide.
     * 
     * @param window The part of the beach in view.
     * @return The mean of its distances from the shoreline across the view, in meters.
     */
    private double getEdge(ViewWindow window)
    {
        final WaveField field = waves.getField();
        double sum = 0.0;
        for (int place = 0; place < EDGES; place++)
        {
            final double column = window.getLeft() + (place + HALF) * window.getWidth() / EDGES;
            sum += field.getBeach().waterline(column / Tuning.VIEW_SCALE, field.getLevel());
        }
        return sum / EDGES;
    }

    /**
     * Get what the sky does to the colors of the beach seen from above.
     * 
     * @param window The part of the beach in view.
     * @param tone The light of the hour.
     * @return The veils, the same ones at each call.
     */
    public AirVeil look(ViewWindow window, LightTone tone)
    {
        veil.look(window, getEdge(window), breeze, shown, tone);
        return veil;
    }

    /**
     * Get what the sky does to the colors of the ride seen from the front.
     * 
     * @param tone The light of the hour.
     * @return The veils, the same ones at each call.
     */
    public AirVeil lookFront(LightTone tone)
    {
        veil.lookFront(shown, AirVeil.light(getFarColor(shown), tone));
        return veil;
    }

    /**
     * Get how much a sky hides the horizon of a ride seen from the front.
     * 
     * @param sky The sky.
     * @return The part, from 0 to 1.
     */
    static double getFar(Sky sky)
    {
        return Math.min(1.0,
                        sky.fog() * AirTuning.FAR_FOG
                             + sky.seaHaze() * AirTuning.FAR_SALT
                             + sky.landHaze() * AirTuning.FAR_WARM
                             + sky.rain() * AirTuning.FAR_RAIN);
    }

    /**
     * Get the color of a sky at the horizon of a ride seen from the front.
     * 
     * @param sky The sky.
     * @return The color, as {@code 0xRRGGBB}.
     */
    private static int getFarColor(Sky sky)
    {
        final double all = Math.max(Double.MIN_NORMAL, sky.fog() + sky.seaHaze() + sky.landHaze() + sky.rain());
        final int hazes = Argb.mix(AirTuning.SALT_COLOR,
                                AirTuning.WARM_COLOR,
                                sky.landHaze() / Math.max(Double.MIN_NORMAL, sky.landHaze() + sky.seaHaze()));
        return Argb.mix(Argb.mix(hazes, AirTuning.FOG_COLOR, sky.fog() / all),
                     AirTuning.RAIN_COLOR,
                     sky.rain() / all);
    }

    /**
     * Draw the veil of the sky over the horizon: thinner higher in the sky, and whole on the sea down
     * to the foot of the wave, whose water covers the rest.
     * 
     * @param commands The frame to fill, its viewport the one of the picture.
     * @param horizon The row of the horizon, in pixels of the picture.
     */
    public void renderFar(CommandBuffer commands, int horizon)
    {
        final double part = getFar(shown);
        final int color = getFarColor(shown);
        final int end = part > 0.0 ? FrontTuning.TROUGH : 0;
        for (int row = 0; row < end; row += AirSheets.VEIL_ROWS)
        {
            final double height = Curve.smooth((horizon - row) / (double) AirTuning.FAR_REACH);
            sheets.drawVeil(commands, row, color, part * Values.lerp(1.0, AirTuning.FAR_LEFT, height));
        }
    }

    /**
     * Draw the veil of the sky over the beach seen from far behind it: as {@link #renderFar(CommandBuffer, int)} over
     * the horizon, then thinner and thinner on the sea toward the eye.
     * 
     * @param commands The frame to fill, its viewport the one of the picture.
     * @param horizon The row of the horizon, in pixels of the picture.
     * @param end The row after the last one of the picture.
     * @param near The rows under the horizon at which about two thirds of the veil are left.
     */
    public void renderFar(CommandBuffer commands, int horizon, int end, int near)
    {
        final double part = getFar(shown);
        final int color = getFarColor(shown);
        final int rows = part > 0.0 ? end : 0;
        for (int row = 0; row < rows; row += AirSheets.VEIL_ROWS)
        {
            final double height = Curve.smooth(Curve.clamp((horizon - row) / (double) AirTuning.FAR_REACH, 0.0, 1.0));
            final double away = Math.max(1.0, (double) row - horizon) / near;
            // the way through the air to the sea of a row is the longer as the row is close to the horizon
            final double through = row < horizon ? 1.0 : 1.0 - StrictMath.exp(-1.0 / away);
            sheets.drawVeil(commands, row, color, part * through * Values.lerp(1.0, AirTuning.FAR_LEFT, height));
        }
    }

    /**
     * Draw a mist over a whole picture, that hides the change to another one.
     * 
     * @param commands The frame to fill, its viewport the one of the picture.
     * @param end The row after the last one of the picture.
     * @param part How much it covers, from 0 to 1.
     */
    public void renderMist(CommandBuffer commands, int end, double part)
    {
        for (int row = 0; row < end; row += AirSheets.VEIL_ROWS)
        {
            sheets.drawVeil(commands, row, AirTuning.FOG_COLOR, part);
        }
    }

    /**
     * Get the sky shown.
     * 
     * @return The sky, between those of two slots while it changes.
     */
    public Sky getShown()
    {
        return shown;
    }

    /**
     * Get the wind.
     * 
     * @return The wind drawn, to read only.
     */
    public WindBreeze getBreeze()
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
