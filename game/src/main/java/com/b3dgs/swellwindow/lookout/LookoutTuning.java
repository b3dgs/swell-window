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
package com.b3dgs.swellwindow.lookout;

/**
 * The numbers of the lookout, the spot seen from the beach (REQ-12). The owner asked for a view "at about 30°" on
 * 2026-12-26; every number here is added by the far run, {@code PROPOSED}. The generator of its pictures reads the
 * place of the eye here, so that what it draws lies on the same water.
 */
public final class LookoutTuning
{
    /** Width of the picture, in pixels. */
    public static final int WIDTH = 640;
    /** Height of the picture, in pixels. */
    public static final int HEIGHT = 360;
    /** Pixels of the frame in one of the picture, as in the ride seen from the front. */
    public static final int ZOOM = 2;
    /** Row of the horizon, in pixels. */
    public static final int HORIZON = 68;
    /** Distance of the eye behind the shoreline, in meters. */
    public static final double EYE_BACK = 300.0;
    /** Height of the eye over the sea, in meters: it looks down at the edge of the water by 29 degrees. */
    public static final double EYE_HEIGHT = 165.0;
    /** Pixels a meter takes at a meter of the eye: how much of the coast the picture holds. */
    public static final double FOCAL = 390.0;
    /** Farthest distance from the eye that is drawn, in meters. */
    public static final double EYE_FAR = 100_000.0;
    /** Farthest place of the coast the eye can go to on each side of the player, in meters: the next bank. */
    public static final double SIDE_MOST = 375.0;

    /** Pixels of a meter of a wave, over the ones of a meter of the coast: seen from there a true one is flat. */
    public static final double TALL = 6.0;
    /** Pixels of the tallest wave, the strips of its images. */
    public static final int TALLEST = 24;
    /** Distance from the shoreline of the farthest waves followed, in meters. */
    public static final double WAVES_FAR = 1400.0;
    /** Distance from the shoreline from which the waves fade, in meters. */
    public static final double WAVES_FADE = 750.0;
    /** Time before it breaks a wave starts to show the light through it, in seconds. */
    public static final double RIPE_SECONDS = 7.0;
    /** Time the lip takes to fall down the face, in seconds. */
    public static final double FALL_SECONDS = 0.7;
    /** Time the spray stays over the lip of a wave that has broken, in seconds. */
    public static final double SPRAY_SECONDS = 2.5;

    /** Distance from the shoreline of the farthest ground painted, in meters: the water is deep beyond it. */
    public static final double GROUND_FAR = 220.0;
    /** Depth over which the water is deep, in meters, the one of the view from above. */
    public static final double DEEP = 3.0;
    /** Depth under which the sand shows through the water, in meters: the banks. */
    public static final double BANK = 1.3;
    /** Depth under which the water is a film, in meters, the one of the view from above. */
    public static final double FILM = 0.5;
    /** Change of the tide after which the ground is painted again, in meters. */
    public static final double TIDE_STEP = 0.03;
    /** Rows of the ground painted in a step. */
    public static final int GROUND_ROWS = 16;

    /** Latitude of the coast, in degrees: the one of the Landes, in the south-west of France. */
    public static final double LATITUDE = 44.0;
    /** Tilt of the axis of the Earth, in degrees. */
    public static final double TILT = 23.44;
    /** Day of the year of the spring equinox, from 0. */
    public static final double EQUINOX = 79.0;
    /** Hour the sun rises, all the year: the one the light of the game has. */
    public static final double SUNRISE = 6.25;
    /** Hour the sun sets, all the year: the one the light of the game has. */
    public static final double SUNSET = 19.0;
    /** Pixels from the foot of the picture of the sun to its middle. */
    public static final int SUN_RADIUS = 9;

    /** Way out of the picture over which nothing is drawn, in pixels. */
    public static final int MARGIN = 24;
    /** Part of the height of a wave a surfer at the top of the face is drawn at. */
    public static final double ON_FACE = 0.6;
    /** Rows under the horizon at which two thirds are left of what hides the horizon, in pixels. */
    public static final int AIR_NEAR = 36;
    /** Height of the highest flight of a bird, in meters, with the height of a wave. */
    public static final double FLIGHT = 9.0;
    /** Distance from the shoreline over which a surfer is drawn smaller, in meters. */
    public static final double SMALL = 190.0;
    /** Distance from the shoreline over which a surfer is drawn the smallest, in meters. */
    public static final double SMALLEST = 330.0;

    /** Time of the opening and of the closing, in seconds: half of it under the mist. */
    public static final double MIST_SECONDS = 0.25;
    /** Speed of the eye along the coast, in meters per second. */
    public static final double SIDE_SPEED = 160.0;
    /** Time the eye takes to reach its speed, in seconds. */
    public static final double SIDE_SECONDS = 0.3;

    /**
     * Private constructor.
     */
    private LookoutTuning()
    {
        throw new UnsupportedOperationException();
    }
}
