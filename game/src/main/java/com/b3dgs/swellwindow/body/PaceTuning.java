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
package com.b3dgs.swellwindow.body;

import com.b3dgs.swellwindow.common.Tuning;

/**
 * The numbers of the comfort and of the pace of a session (REQ-11, REQ-13, REQ-17), in the form of {@link Tuning}.
 */
public final class PaceTuning
{
    /**
     * Largest comfort without any effect, on both sides of the middle of a scale from -1 for the coldest to 1 for the
     * hottest (REQ-11; owner for the rule, added by the pace batch of the paddle-out run, PROPOSED).
     */
    public static final double COMFORT_BAND = 0.4;
    /**
     * Comfort lost to the cold for each step a suit is too thin for the water, and taken to the heat for each step it
     * is too thick, on the same scale (REQ-11; added by the pace batch of the paddle-out run, PROPOSED). Over
     * {@link #COMFORT_BAND}, so that a wrong suit is felt.
     */
    public static final double COMFORT_SUIT = 0.55;
    /**
     * Comfort lost in the coldest water with the suit it asks for, on the same scale (REQ-11; added by the pace batch
     * of the paddle-out run, PROPOSED).
     */
    public static final double COMFORT_CHILL = 0.15;
    /**
     * Water that takes all of {@link #COMFORT_CHILL}, in degrees Celsius (REQ-11; added by the pace batch of the
     * paddle-out run, PROPOSED). The water of the thinnest suit takes none.
     */
    public static final double COMFORT_WATER_COLD = 10.0;
    /**
     * Comfort the paddling gives, on the same scale (REQ-11; added by the pace batch of the paddle-out run, PROPOSED).
     */
    public static final double COMFORT_PADDLE = 0.2;
    /**
     * Comfort the full sprint adds to the one of the paddling, on the same scale (REQ-11; added by the pace batch of
     * the paddle-out run, PROPOSED). Both stay in the band with the right suit.
     */
    public static final double COMFORT_SPRINT = 0.15;
    /**
     * Comfort lost while floating, on the same scale (REQ-11; added by the pace batch of the paddle-out run, PROPOSED).
     */
    public static final double COMFORT_REST = 0.15;
    /**
     * Time the comfort takes to go two thirds of the way to its balance, in seconds (REQ-11; added by the pace batch of
     * the paddle-out run, PROPOSED). With a suit one step too thin in a water of 14 degrees, it leaves the band after
     * one minute at rest, and after three and a half while paddling.
     */
    public static final double COMFORT_SECONDS = 90.0;
    /**
     * Endurance the coldest comfort takes, in points per second (REQ-17; added by the pace batch of the paddle-out run,
     * PROPOSED). Twice what the paddling takes.
     */
    public static final double COMFORT_DRAIN = 0.6;
    /**
     * Part the hottest comfort adds to the endurance spent by the paddling, without unit (REQ-17; added by the pace
     * batch of the paddle-out run, PROPOSED).
     */
    public static final double COMFORT_HEAT = 2.0;
    /**
     * Time before a front from which a surfer that gets on its board can see it come, in seconds (REQ-13; added by the
     * pace batch of the paddle-out run, PROPOSED). A front nearer than that goes by: its gauge would leave no time to
     * press, as for one wave out of 20 on a day of 1 to 2 meters.
     */
    public static final double PASS_NOTICE_SECONDS = 0.5;
    /**
     * Longest time an exhausted surfer has to come back to the sand before the session ends, in seconds (REQ-17; added
     * by the pace batch of the paddle-out run, PROPOSED). Over the way from the outer limit at the highest tide.
     */
    public static final double SCREEN_TIRED_SECONDS_MAX = 330.0;
    /**
     * Time an exhausted surfer has to come back to the sand over the one of the straight way at its speed, without unit
     * (REQ-17; added by the pace batch of the paddle-out run, PROPOSED). The rest is for the rips: of 720 ways
     * back from the outer limit over a year, the longest took 2.15 times the straight one.
     */
    public static final double SCREEN_TIRED_MARGIN = 2.2;

    /**
     * Private constructor.
     */
    private PaceTuning()
    {
        throw new UnsupportedOperationException();
    }
}
