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
package com.b3dgs.swellwindow.common;

/**
 * The numbers of the limits of the sea, beside those of {@link Tuning}, whose file is full. The owner asked for a
 * larger sea, with a limit, on 2026-12-25; the numbers are {@code PROPOSED}.
 */
public final class SeaTuning
{
    /**
     * Height of the beach drawn from above, from the land to the farthest water, in pixels of the beach. The view on
     * the sand shows {@link Tuning#VIEW_HEIGHT} of them, the closest to the land.
     */
    public static final int SEA_ROWS = 1008;
    /**
     * Distance of the farthest water drawn from the shoreline, in meters: a little inside of
     * {@link Tuning#BEACH_OUTER_LINE}, where the waves start.
     */
    public static final double SEA_OUT = SEA_ROWS / (double) Tuning.VIEW_SCALE - Tuning.VIEW_LAND;
    /**
     * Rows of open sea over {@link #SEA_ROWS} that only the far view shows, in pixels of the beach (REQ-13; added by
     * the far run of 2026-12-26, PROPOSED): from the limit of the sea, it still has its whole height of ocean.
     */
    public static final int SEA_FAR_ROWS = 512;
    /** Distance of the farthest water of the far view from the shoreline, in meters. */
    public static final double SEA_FAR = SEA_OUT + SEA_FAR_ROWS / (double) Tuning.VIEW_SCALE;
    /** Place alongshore where a session starts, in meters: the middle of the town, in the middle of the coast. */
    public static final double SEA_START = Tuning.BEACH_UNITS * Tuning.BEACH_UNIT_WIDTH / 2.0;
    /** Place alongshore the time of a wave is told at, in meters: the column of waves of the middle of the town. */
    public static final double SEA_MIDDLE = SEA_START + 0.5;
    /** Number of the banks the first beach had, those of the town: their days are still drawn as they were. */
    public static final int SEA_BANKS = 5;
    /**
     * Time before a wave crosses {@link Tuning#BEACH_OUTER_LINE} from which the lineup knows it, in seconds: a surfer
     * far out would read it too late otherwise.
     */
    public static final double SEA_AHEAD = 14.0;
    /** Distance from the shoreline from which the open sea brings the surfer back, in meters. */
    public static final double SEA_LIMIT = 345.0;
    /** Way over the limit where it brings back the most, in meters. */
    public static final double SEA_LIMIT_WAY = 35.0;
    /** Distance from an end of the beach from which the water brings the surfer back, in meters. */
    public static final double SEA_SIDE = 60.0;
    /** Way over the limit of a side where it brings back the most, in meters. */
    public static final double SEA_SIDE_WAY = 40.0;
    /** Part of a short beach its limits take at most, on each side, from 0 to 1. */
    public static final double SEA_SIDE_PART = 0.125;
    /** Fastest current that brings the surfer back, in meters per second: more than any sprint. */
    public static final double SEA_BACK = 16.0;
    /** Distance of the end of the beach from which the surfer that walks to it is told, in meters. */
    public static final double SEA_END = 24.0;

    /**
     * Private constructor.
     */
    private SeaTuning()
    {
        throw new UnsupportedOperationException();
    }
}
