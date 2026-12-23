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

import java.util.Arrays;
import java.util.List;

import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.light.LightTone;
import com.b3dgs.swellwindow.weather.AirTuning;
import com.b3dgs.swellwindow.weather.Sky;
import com.b3dgs.swellwindow.weather.SkyRule;
import com.b3dgs.swellwindow.wind.WindBreeze;

/**
 * What the sky of the moment does to the colors of a frame: a veil over the sea and one over the land, each with its
 * color, its place and its banks, and the darkness of the rain. The values an {@link AirFilter} draws with. Allocates
 * nothing once created.
 */
public final class AirVeil
{
    /** Pixels of the frame in one of the beach. */
    static final String ZOOM = "zoom";
    /** Pixels of the frame cut from the first column. */
    static final String CUT_X = "cutX";
    /** Pixels of the frame cut from the first row. */
    static final String CUT_Y = "cutY";
    /** Row of the edge of the water in the view, in pixels of the beach. */
    static final String SHORE = "shore";
    /** Column of the left of the view among the banks. */
    static final String ORIGIN_X = "originX";
    /** Row of the top of the view among the banks. */
    static final String ORIGIN_Y = "originY";
    /** Columns the banks lean in a row. */
    static final String LEAN = "lean";
    /** Red of the veil of the sea, the green and the blue after it. */
    static final String SEA_RED = "seaRed";
    /** Red of the veil of the land, the green and the blue after it. */
    static final String LAND_RED = "landRed";
    /** How much the veil covers the sea between two banks. */
    static final String SEA_BASE = "seaBase";
    /** How much a bank adds to it. */
    static final String SEA_BANK = "seaBank";
    /** Rows from the start of the veil of the sea to its whole part, in pixels of the beach. */
    static final String SEA_FAR = "seaFar";
    /** How much the veil covers the land between two banks. */
    static final String LAND_BASE = "landBase";
    /** How much a bank adds to it. */
    static final String LAND_BANK = "landBank";
    /** Rows from the start of the veil of the land to its whole part, in pixels of the beach. */
    static final String LAND_FAR = "landFar";
    /** How much the rain darkens the frame. */
    static final String DIM = "dim";

    /** The names of the values, in their order. */
    public static final List<String> NAMES = List.of(ZOOM,
                                                     CUT_X,
                                                     CUT_Y,
                                                     SHORE,
                                                     ORIGIN_X,
                                                     ORIGIN_Y,
                                                     LEAN,
                                                     SEA_RED,
                                                     "seaGreen",
                                                     "seaBlue",
                                                     LAND_RED,
                                                     "landGreen",
                                                     "landBlue",
                                                     SEA_BASE,
                                                     SEA_BANK,
                                                     SEA_FAR,
                                                     LAND_BASE,
                                                     LAND_BANK,
                                                     LAND_FAR,
                                                     DIM);

    /** Bits of a component. */
    private static final int BITS = 8;
    /** Highest component. */
    private static final int FULL = 255;
    /** Components of a color. */
    private static final int COMPONENTS = 3;

    /** The values. */
    private final double[] values = new double[NAMES.size()];

    /**
     * Create without any veil.
     */
    AirVeil()
    {
        super();
        clear();
    }

    /**
     * Set a value.
     * 
     * @param name The name.
     * @param value The value.
     */
    private void set(String name, double value)
    {
        values[NAMES.indexOf(name)] = value;
    }

    /**
     * Take the veil away.
     */
    private void clear()
    {
        Arrays.fill(values, 0.0);
        set(ZOOM, 1.0);
        set(SEA_FAR, 1.0);
        set(LAND_FAR, 1.0);
    }

    /**
     * Look at the beach from above under a sky.
     * 
     * @param window The part of the beach in view.
     * @param edge The edge of the water, as a distance from the shoreline, in meters.
     * @param breeze The wind.
     * @param sky The sky shown.
     * @param tone The light of the hour, that colors the veils too.
     */
    void look(ViewWindow window, double edge, WindBreeze breeze, Sky sky, LightTone tone)
    {
        set(ZOOM, window.getViewport().zoom());
        set(CUT_X, -window.getViewport().x());
        set(CUT_Y, -window.getViewport().y());
        set(SHORE, Tuning.VIEW_HEIGHT - (edge + Tuning.VIEW_LAND) * Tuning.VIEW_SCALE - window.getTop());
        final double lean = AirTuning.BANK_LEAN * breeze.getRight()
                            * SkyRule.part(breeze.getSpeed(), 0.0, Tuning.WIND_STRONG);
        final double drift = breeze.getDriftX() * AirTuning.BANK_PACE;
        set(LEAN, lean);
        set(ORIGIN_X, toOrigin(window.getLeft() - drift - lean * window.getTop(), AirTuning.BANK_WIDTH));
        set(ORIGIN_Y, toOrigin(window.getTop() - breeze.getDriftY() * AirTuning.BANK_PACE, AirTuning.BANK_HEIGHT));
        setSea(sky, tone);
        setLand(sky, tone);
        set(DIM, sky.rain());
    }

    /**
     * Look at a ride from the front under a sky: a thin veil over the wave too, and the darkness of the rain. The rest
     * of the veil is laid behind the wave.
     * 
     * @param sky The sky shown.
     * @param color The color of its veil in the light of the hour, as {@code 0xRRGGBB}.
     */
    void lookFront(Sky sky, int color)
    {
        clear();
        // as far on the sea: the veil is the same over the whole picture
        set(SHORE, Tuning.VIEW_WIDTH);
        set(SEA_BASE,
            sky.fog() * AirTuning.NEAR_FOG + Math.max(sky.seaHaze(), sky.landHaze()) * AirTuning.NEAR_HAZE);
        setColor(SEA_RED, color);
        set(DIM, sky.rain());
    }

    /**
     * Set the veil of the sea: the fog, the haze of salt or the rain in the distance, in their parts.
     * 
     * @param sky The sky shown.
     * @param tone The light of the hour.
     */
    private void setSea(Sky sky, LightTone tone)
    {
        final double all = Math.max(Double.MIN_NORMAL, sky.fog() + sky.seaHaze() + sky.rain());
        set(SEA_BASE,
            sky.fog() * AirTuning.FOG_BASE + sky.seaHaze() * AirTuning.SALT_BASE + sky.rain() * AirTuning.RAIN_BASE);
        set(SEA_BANK, sky.fog() * AirTuning.FOG_BANK + sky.seaHaze() * AirTuning.SALT_BANK);
        set(SEA_FAR,
            toRows((AirTuning.FOG_FAR * sky.fog() + AirTuning.SALT_FAR * (sky.seaHaze() + sky.rain())) / all));
        final int hazes = mix(AirTuning.RAIN_COLOR, AirTuning.SALT_COLOR, sky.seaHaze() / all);
        setColor(SEA_RED, light(mix(hazes, AirTuning.FOG_COLOR, sky.fog() / all), tone));
    }

    /**
     * Set the veil of the land: the warm haze, or the sand that gets wet.
     * 
     * @param sky The sky shown.
     * @param tone The light of the hour.
     */
    private void setLand(Sky sky, LightTone tone)
    {
        final double all = Math.max(Double.MIN_NORMAL, sky.landHaze() + sky.rain());
        final double wet = sky.rain() / all;
        set(LAND_BASE, sky.landHaze() * AirTuning.WARM_BASE + sky.rain() * AirTuning.WET_BASE);
        set(LAND_BANK, sky.landHaze() * AirTuning.WARM_BANK);
        set(LAND_FAR, toRows(Curve.mix(AirTuning.WARM_FAR, AirTuning.WET_FAR, wet)));
        setColor(LAND_RED, light(mix(AirTuning.WARM_COLOR, AirTuning.WET_COLOR, wet), tone));
    }

    /**
     * Set the three components of a color.
     * 
     * @param red The name of the first one.
     * @param color The color, as {@code 0xRRGGBB}.
     */
    private void setColor(String red, int color)
    {
        final int first = NAMES.indexOf(red);
        for (int component = 0; component < COMPONENTS; component++)
        {
            values[first + component] = (color >> (COMPONENTS - 1 - component) * BITS & FULL) / (double) FULL;
        }
    }

    /**
     * Get the color of a veil in the light of the hour, of which it takes a part: it stays paler than what it covers.
     * 
     * @param color The color, as {@code 0xRRGGBB}.
     * @param tone The light of the hour.
     * @return The color in the light, as {@code 0xRRGGBB}.
     */
    static int light(int color, LightTone tone)
    {
        return mix(color, tone.light(color), AirTuning.VEIL_LIGHT);
    }

    /**
     * Go from a color to another.
     * 
     * @param from The first one, as {@code 0xRRGGBB}.
     * @param to The other one.
     * @param part The part of the way, from 0 to 1.
     * @return The color between both.
     */
    static int mix(int from, int to, double part)
    {
        int color = 0;
        for (int shift = 0; shift < COMPONENTS * BITS; shift += BITS)
        {
            color |= (int) Math.round(Curve.mix(from >> shift & FULL, to >> shift & FULL, part)) << shift;
        }
        return color;
    }

    /**
     * Get a distance across the shore in rows.
     * 
     * @param meters The distance, in meters.
     * @return The rows, in pixels of the beach.
     */
    private static double toRows(double meters)
    {
        return Math.max(1.0, meters * Tuning.VIEW_SCALE);
    }

    /**
     * Get a place among the banks in the part that is the same again and again.
     * 
     * @param place The place, in pixels.
     * @param size The size of a bank, in pixels.
     * @return The place, from 0 to {@link AirTuning#BANKS} banks.
     */
    private static double toOrigin(double place, int size)
    {
        final double period = (double) size * AirTuning.BANKS;
        return place - Math.floor(place / period) * period;
    }

    /**
     * Get a value.
     * 
     * @param index The rank of its name.
     * @return The value.
     */
    public double get(int index)
    {
        return values[index];
    }

    /**
     * Get a value.
     * 
     * @param name Its name.
     * @return The value.
     */
    double get(String name)
    {
        return values[NAMES.indexOf(name)];
    }

    /**
     * Check if nothing is seen of the sky.
     * 
     * @return <code>true</code> if a frame keeps its colors.
     */
    public boolean isClear()
    {
        return get(DIM) + get(SEA_BASE) + get(SEA_BANK) + get(LAND_BASE) + get(LAND_BANK) <= 0.0;
    }
}
