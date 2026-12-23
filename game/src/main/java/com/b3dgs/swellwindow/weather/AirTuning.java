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
package com.b3dgs.swellwindow.weather;

import com.b3dgs.swellwindow.common.Tuning;

/**
 * The numbers of the sky of a slot and of its ambiance (REQ-02, REQ-06), beside those of {@link Tuning}, whose file is
 * full. The design states none of them: all are added by the air run, {@code PROPOSED}.
 */
public final class AirTuning
{
    /** Strength of the weakest sky that is there (REQ-06; added by the air run, PROPOSED). */
    public static final double SKY_LEAST = 0.3;

    /** Slots from a draw of the rain to the next one, so its spells last a few (REQ-06; air run, PROPOSED). */
    public static final int RAIN_SLOTS = 3;
    /** Chance of rain in a full low in the middle of winter (REQ-06; added by the air run, PROPOSED). */
    public static final double RAIN_WINTER = 0.75;
    /** Chance of rain in a full low in the middle of summer (REQ-06; added by the air run, PROPOSED). */
    public static final double RAIN_SUMMER = 0.4;
    /** Synoptic wind a low rains from, in knots (REQ-06; added by the air run, PROPOSED). */
    public static final double RAIN_WIND_LEAST = 8.0;
    /** Synoptic wind of a full low, in knots (REQ-06; added by the air run, PROPOSED). */
    public static final double RAIN_WIND_FULL = 18.0;
    /** How much the wind of a full low comes from the ocean, from 0 to 1 (REQ-06; air run, PROPOSED). */
    public static final double RAIN_SIDE = 0.5;
    /** How far under its chance a draw makes the strongest rain (REQ-06; added by the air run, PROPOSED). */
    public static final double RAIN_DEPTH = 0.5;
    /** Strength a rain is steady from, a light one under it (REQ-06; added by the air run, PROPOSED). */
    public static final double RAIN_STEADY = 0.6;

    /** Slots from a draw of the damp air to the next one: two days (REQ-06; added by the air run, PROPOSED). */
    public static final int FOG_SLOTS = 8;
    /** How damp the air has to be for a fog, from 0 to 1 (REQ-06; added by the air run, PROPOSED). */
    public static final double FOG_DAMP = 0.3;
    /** Least excess of the air over the water for a fog, in degrees (REQ-06; added by the air run, PROPOSED). */
    public static final double FOG_EXCESS_LEAST = 0.5;
    /** Excess of the air over the water of the thickest fog, in degrees (REQ-06; added by the air run, PROPOSED). */
    public static final double FOG_EXCESS_FULL = 3.0;
    /** Wind up to which a fog is whole, in knots (REQ-06; added by the air run, PROPOSED). */
    public static final double FOG_WIND_FULL = 5.0;
    /** Wind that blows a fog away, in knots (REQ-06; added by the air run, PROPOSED). */
    public static final double FOG_WIND_MOST = 8.0;

    /** Wind from the ocean a haze of salt starts at, in knots (REQ-06; added by the air run, PROPOSED). */
    public static final double SEA_WIND_LEAST = 13.0;
    /** Wind from the ocean of the thickest haze of salt, in knots (REQ-06; added by the air run, PROPOSED). */
    public static final double SEA_WIND_FULL = 24.0;
    /** Height of the swell a haze of spray starts at, in meters (REQ-06; added by the air run, PROPOSED). */
    public static final double SEA_SWELL_LEAST = 2.4;
    /** Height of the swell of the thickest haze of spray, in meters (REQ-06; added by the air run, PROPOSED). */
    public static final double SEA_SWELL_FULL = 4.5;

    /** Air a haze over the land starts at, in degrees (REQ-06; added by the air run, PROPOSED). */
    public static final double LAND_AIR_LEAST = 19.0;
    /** Air of the thickest haze over the land, in degrees (REQ-06; added by the air run, PROPOSED). */
    public static final double LAND_AIR_FULL = 26.0;
    /** Wind from the ocean that blows the haze off the land, in knots (REQ-06; added by the air run, PROPOSED). */
    public static final double LAND_ONSHORE_MOST = 6.0;
    /** Wind from any side that blows it off, in knots (REQ-06; added by the air run, PROPOSED). */
    public static final double LAND_WIND_MOST = 12.0;

    /** Time the sky drawn takes to follow the one of a new slot, in seconds (REQ-02; air run, PROPOSED). */
    public static final double AIR_SECONDS = 10.0;

    /** Width of a bank of fog, in pixels of the beach (REQ-02; added by the air run, PROPOSED). */
    public static final int BANK_WIDTH = 224;
    /** Height of a bank of fog, in pixels of the beach (REQ-02; added by the air run, PROPOSED). */
    public static final int BANK_HEIGHT = 96;
    /** Banks after which they are the same again, each way (REQ-02; added by the air run, PROPOSED). */
    public static final int BANKS = 16;
    /** Part of the way of the wind the banks go (REQ-02; added by the air run, PROPOSED). */
    public static final double BANK_PACE = 0.6;
    /** How much a strong wind leans the banks, in columns a row (REQ-02; added by the air run, PROPOSED). */
    public static final double BANK_LEAN = 0.7;

    /** Distance over the sand the veil of the sea starts at, in meters (REQ-02; air run, PROPOSED). */
    public static final double SEA_NEAR = 8.0;
    /** Distance from the shore of a whole fog, in meters (REQ-02; added by the air run, PROPOSED). */
    public static final double FOG_FAR = 150.0;
    /** How much the veils take the light of the hour, from 0 to 1 (REQ-02; air run, PROPOSED). */
    public static final double VEIL_LIGHT = 0.5;
    /** How much the thickest fog covers the sea between two banks (REQ-02; added by the air run, PROPOSED). */
    public static final double FOG_BASE = 0.24;
    /** How much a bank of the thickest fog adds to it (REQ-02; added by the air run, PROPOSED). */
    public static final double FOG_BANK = 0.5;
    /** Color of the fog (REQ-02; added by the air run, PROPOSED). */
    public static final int FOG_COLOR = 0xE4EBEC;

    /** Distance from the shore of a whole haze of salt, in meters (REQ-02; added by the air run, PROPOSED). */
    public static final double SALT_FAR = 260.0;
    /** How much the thickest haze of salt covers the open water (REQ-02; added by the air run, PROPOSED). */
    public static final double SALT_BASE = 0.5;
    /** How much its thicker parts add to it (REQ-02; added by the air run, PROPOSED). */
    public static final double SALT_BANK = 0.16;
    /** Color of the haze of salt (REQ-02; added by the air run, PROPOSED). */
    public static final int SALT_COLOR = 0xBFDADC;

    /** Distance from the sea the veil of the land starts at, in meters (REQ-02; air run, PROPOSED). */
    public static final double LAND_NEAR = 6.0;
    /** Distance from the sea of a whole haze over the land, in meters (REQ-02; air run, PROPOSED). */
    public static final double WARM_FAR = 80.0;
    /** How much the thickest haze covers the dune (REQ-02; added by the air run, PROPOSED). */
    public static final double WARM_BASE = 0.5;
    /** How much its thicker parts add to it (REQ-02; added by the air run, PROPOSED). */
    public static final double WARM_BANK = 0.36;
    /** Color of the haze over the land (REQ-02; added by the air run, PROPOSED). */
    public static final int WARM_COLOR = 0xFFF3D8;

    /** Distance from the sea of a sand as wet as it gets, in meters (REQ-02; added by the air run, PROPOSED). */
    public static final double WET_FAR = 34.0;
    /** How much the strongest rain darkens the dry sand (REQ-02; added by the air run, PROPOSED). */
    public static final double WET_BASE = 0.26;
    /** Color the wet sand goes toward (REQ-02; added by the air run, PROPOSED). */
    public static final int WET_COLOR = 0x6E5444;
    /** How much the strongest rain pales the open water (REQ-02; added by the air run, PROPOSED). */
    public static final double RAIN_BASE = 0.2;
    /** Color of the rain in the distance (REQ-02; added by the air run, PROPOSED). */
    public static final int RAIN_COLOR = 0xA9BCC6;
    /** Red the strongest rain takes from the picture, from 0 to 1 (REQ-02; added by the air run, PROPOSED). */
    public static final double DIM_RED = 0.2;
    /** Green the strongest rain takes from the picture (REQ-02; added by the air run, PROPOSED). */
    public static final double DIM_GREEN = 0.15;
    /** Blue the strongest rain takes from the picture (REQ-02; added by the air run, PROPOSED). */
    public static final double DIM_BLUE = 0.09;

    /** Side of the part of the beach that has a drop, in pixels (REQ-02; added by the air run, PROPOSED). */
    public static final int DROP_CELL = 40;
    /** Life of a drop, from the air to the end of its ring, in seconds (REQ-02; added by the air run, PROPOSED). */
    public static final double DROP_SECONDS = 0.6;
    /** Part of its life a drop falls for (REQ-02; added by the air run, PROPOSED). */
    public static final double DROP_FALL = 0.6;
    /** Way of a drop on the picture without any wind, in pixels (REQ-02; added by the air run, PROPOSED). */
    public static final double DROP_WAY = 90.0;
    /** Speed of a drop down the picture for its lean, in knots of wind (REQ-02; air run, PROPOSED). */
    public static final double DROP_SPEED = 20.0;
    /** Part of the wind up or down the picture that a drop takes (REQ-02; added by the air run, PROPOSED). */
    public static final double DROP_PUSH = 0.35;
    /** Share of the places with a drop in the strongest rain (REQ-02; added by the air run, PROPOSED). */
    public static final double DROP_MOST = 0.95;
    /** Share of the places with a drop in the lightest one (REQ-02; added by the air run, PROPOSED). */
    public static final double DROP_LEAST = 0.05;

    /** Wind that starts to lift the sand, in knots (REQ-02; added by the air run, PROPOSED). */
    public static final double WISP_LEAST = 12.0;
    /** Wind that lifts the most sand, in knots (REQ-02; added by the air run, PROPOSED). */
    public static final double WISP_FULL = 26.0;
    /** Side of the part of the sand that has a wisp, in pixels (REQ-02; added by the air run, PROPOSED). */
    public static final int WISP_CELL = 56;
    /** Life of a wisp, in seconds (REQ-02; added by the air run, PROPOSED). */
    public static final double WISP_SECONDS = 1.1;
    /** Way of a wisp for the one of the water (REQ-02; added by the air run, PROPOSED). */
    public static final double WISP_PACE = 2.4;
    /** Share of the places with a wisp in a gust, at most (REQ-02; added by the air run, PROPOSED). */
    public static final double WISP_MOST = 0.8;
    /** Height over the water of a sand dry enough to fly, in meters (REQ-02; added by the air run, PROPOSED). */
    public static final double WISP_DRY = 1.0;
    /** Rain under which the sand still flies, from 0 to 1 (REQ-02; added by the air run, PROPOSED). */
    public static final double WISP_RAIN = 0.15;

    /** How much the thickest fog hides the horizon of a ride seen from the front (REQ-15; air run, PROPOSED). */
    public static final double FAR_FOG = 0.95;
    /** How much the thickest haze of salt hides it (REQ-15; added by the air run, PROPOSED). */
    public static final double FAR_SALT = 0.5;
    /** How much the thickest haze over the land warms it (REQ-15; added by the air run, PROPOSED). */
    public static final double FAR_WARM = 0.3;
    /** How much the strongest rain hides it (REQ-15; added by the air run, PROPOSED). */
    public static final double FAR_RAIN = 0.75;
    /** Rows over the horizon the veil reaches, in pixels of the picture (REQ-15; air run, PROPOSED). */
    public static final int FAR_REACH = 190;
    /** Part of the veil left at the top of the sky (REQ-15; added by the air run, PROPOSED). */
    public static final double FAR_LEFT = 0.6;

    /** How much the thickest fog covers the wave in front of it too (REQ-15; added by the air run, PROPOSED). */
    public static final double NEAR_FOG = 0.24;
    /** How much the thickest haze covers it (REQ-15; added by the air run, PROPOSED). */
    public static final double NEAR_HAZE = 0.12;

    /** Volume of the strongest rain, from 0 to 1 (REQ-02; added by the air run, PROPOSED). */
    public static final double SOUND_RAIN = 0.4;
    /** Volume of the lightest one (REQ-02; added by the air run, PROPOSED). */
    public static final double SOUND_RAIN_LEAST = 0.1;
    /** Volume of the strongest wind (REQ-02; added by the air run, PROPOSED). */
    public static final double SOUND_WIND = 0.32;
    /** Wind that is heard, in knots (REQ-02; added by the air run, PROPOSED). */
    public static final double SOUND_WIND_LEAST = 7.0;
    /** Wind of the largest volume, in knots (REQ-02; added by the air run, PROPOSED). */
    public static final double SOUND_WIND_FULL = 28.0;

    /**
     * Private constructor.
     */
    private AirTuning()
    {
        throw new UnsupportedOperationException();
    }
}
