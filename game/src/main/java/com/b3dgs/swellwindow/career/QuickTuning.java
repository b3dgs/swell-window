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
package com.b3dgs.swellwindow.career;

/**
 * The numbers of the quick session the player sets (REQ-03): what each of its lines goes through. All were added by the
 * screens run of 2026-12-23 and are PROPOSED. The values of the first day and slot, {@code VIEW_DAY} and
 * {@code VIEW_SLOT}, take the place of the nearest one of each line, so that nothing changes until the player does it.
 */
final class QuickTuning
{
    /** Lowest swell, in meters: the sea is never flat (added by the screens run, PROPOSED). */
    static final double HEIGHT_MIN = 0.5;
    /** From a height to the next, in meters (added by the screens run, PROPOSED). */
    static final double HEIGHT_STEP = 0.2;
    /**
     * Number of heights, up to 2.5 meters (added by the screens run, PROPOSED). At mean tide with a light wind, those
     * of 2.4 meters still break within reach; at low tide, or with a wind from the sea, lower ones do not: the screen
     * says it.
     */
    static final int HEIGHT_COUNT = 11;
    /** Shortest period, in seconds, as {@code SWELL_PERIOD_MIN} (added by the screens run, PROPOSED). */
    static final double PERIOD_MIN = 6.0;
    /** From a period to the next, in seconds (added by the screens run, PROPOSED). */
    static final double PERIOD_STEP = 1.0;
    /** Number of periods, up to 18 seconds, as {@code SWELL_PERIOD_MAX} (added by the screens run, PROPOSED). */
    static final int PERIOD_COUNT = 13;
    /** Direction the farthest to the left the swell comes from, in degrees (added by the screens run, PROPOSED). */
    static final double DIRECTION_MIN = -40.0;
    /** From a direction of the swell to the next, in degrees (added by the screens run, PROPOSED). */
    static final double DIRECTION_STEP = 20.0;
    /** Number of directions of the swell (added by the screens run, PROPOSED). */
    static final int DIRECTION_COUNT = 5;
    /** From a speed of the wind to the next, from none, in knots (added by the screens run, PROPOSED). */
    static final double WIND_STEP = 3.0;
    /** Number of speeds of the wind, up to 24 knots, a strong one (added by the screens run, PROPOSED). */
    static final int WIND_COUNT = 9;
    /** From a direction of the wind to the next, from the ocean, in degrees (added by the screens run, PROPOSED). */
    static final double WIND_DIRECTION_STEP = 45.0;
    /** Number of directions of the wind, all around (added by the screens run, PROPOSED). */
    static final int WIND_DIRECTION_COUNT = 8;
    /** Coldest water, in degrees Celsius: the end of the winter (added by the screens run, PROPOSED). */
    static final double WATER_MIN = 12.0;
    /** From a temperature of the water to the next, in degrees (added by the screens run, PROPOSED). */
    static final double WATER_STEP = 2.0;
    /** Number of temperatures, up to 22 degrees: the end of the summer (added by the screens run, PROPOSED). */
    static final int WATER_COUNT = 6;
    /**
     * From a technical level of the surfer to the next, from the one of a new game, from 0 to 1 (REQ-04; added by the
     * polish run of 2026-12-24, PROPOSED).
     */
    static final double LEVEL_STEP = 0.2;
    /** Number of levels, up to 70%: from the third one every manoeuvre can be tried (polish run, PROPOSED). */
    static final int LEVEL_COUNT = 4;
    /** Number of tides: high, falling, low and rising, a quarter of the tide apart (screens run, PROPOSED). */
    static final int TIDE_COUNT = 4;

    /** Strength of the fog and of the hazes, from 0 to 1 (added by the screens run, PROPOSED). */
    static final double SKY_STRENGTH = 0.7;
    /** Strength of the light rain, from 0 to 1, under {@code RAIN_STEADY} (added by the screens run, PROPOSED). */
    static final double RAIN_LIGHT = 0.4;
    /** Strength of the steady rain, from 0 to 1 (added by the screens run, PROPOSED). */
    static final double RAIN_STEADY = 0.8;

    /** From a place of the beach looked at to the next, in meters (added by the screens run, PROPOSED). */
    static final double REACH_STEP = 25.0;
    /**
     * Part of the beach where the waves may break farther out than the surfer can go, from 0 to 1: over it, the session
     * is said too big (added by the screens run, PROPOSED).
     */
    static final double REACH_PART = 0.25;

    /**
     * Private constructor.
     */
    private QuickTuning()
    {
        throw new UnsupportedOperationException();
    }
}
