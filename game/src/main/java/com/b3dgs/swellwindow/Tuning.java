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

import java.util.List;

/**
 * Every tunable number of the simulation, grouped by requirement of the game design. None is decided by the owner: each
 * states its unit, its requirement and its source.
 */
public final class Tuning
{
    /** Months in a year (REQ-05; design, PROPOSED). A multiple of the number of seasons. */
    public static final int CALENDAR_MONTHS = 12;
    /** Days in a month (REQ-05; design, PROPOSED). */
    public static final int CALENDAR_MONTH_DAYS = 30;
    /**
     * First month of winter, from 1 (REQ-05; added by the foundation run, PROPOSED). With 12, month 1 is the second
     * month of winter, as January in the northern hemisphere.
     */
    public static final int CALENDAR_WINTER_MONTH = 12;
    /** Start of the dawn slot, in hours from midnight (REQ-05; added by the foundation run, PROPOSED). */
    public static final double CALENDAR_DAWN_HOUR = 6.0;
    /** Start of the morning slot, in hours from midnight (REQ-05; added by the foundation run, PROPOSED). */
    public static final double CALENDAR_MORNING_HOUR = 9.5;
    /** Start of the afternoon slot, in hours from midnight (REQ-05; added by the foundation run, PROPOSED). */
    public static final double CALENDAR_AFTERNOON_HOUR = 14.0;
    /** Start of the evening slot, in hours from midnight (REQ-05; added by the foundation run, PROPOSED). */
    public static final double CALENDAR_EVENING_HOUR = 17.5;
    /** Duration of a session, so of a slot, in simulated hours (REQ-05; design, PROPOSED). */
    public static final double CALENDAR_SESSION_HOURS = 2.0;
    /**
     * Simulated seconds of the waiting and of the slow changes (lulls, tide, wind, cold) in one played second, without
     * unit (REQ-05; design, PROPOSED).
     */
    public static final double CALENDAR_COMPRESSION = 10.0;

    /** Width of the logical frame, in pixels (REQ-02; owner, 2026-12-22). The display scales it, black bars around. */
    public static final int VIEW_WIDTH = 1280;
    /** Height of the logical frame, in pixels (REQ-02; owner, 2026-12-22). */
    public static final int VIEW_HEIGHT = 720;
    /**
     * Pixels of the logical frame in a meter of the first scene from the sand, seen from above, and pixels of the
     * images in a meter at any zoom (REQ-02; added by the foundation run, PROPOSED). With 2, a cell of 32 pixels is 16
     * meters and the view 640 by 360 meters.
     */
    public static final int VIEW_SCALE = 2;
    /**
     * Land shown under the mean shoreline, which places the view across the shore, in meters (REQ-02; added by the
     * foundation run, PROPOSED).
     */
    public static final double VIEW_LAND = 110.0;
    /** Seed of the game of the first scene (REQ-02; added by the foundation run, PROPOSED). */
    public static final long VIEW_SEED = 11L;
    /**
     * Day the first scene and the quick session start on, from 0 (REQ-02; set by the life run from measures,
     * PROPOSED). With 110, the morning has a clean swell of 1.6 meters, a light wind from the land that blows spray
     * off the waves, gulls at the edge of the water, and one to five broken waves on the straight way out: an average
     * player is past the break in 55 seconds with 71% of its energy (medians of 12 starts). The paddle-out run had
     * chosen 140, as good to paddle out but without any animal.
     */
    public static final int VIEW_DAY = 110;
    /**
     * Slot of {@link #VIEW_DAY} the first scene starts on (REQ-02; set by the life run from measures, PROPOSED).
     */
    public static final Slot VIEW_SLOT = Slot.MORNING;
    /** Depth from which the water is drawn deep, in meters (REQ-12; added by the foundation run, PROPOSED). */
    public static final double VIEW_DEEP = 3.0;
    /**
     * Time the sand stays wet once the water has left it, in hours: from a high water to the next low one (REQ-12;
     * added by the foundation run, PROPOSED).
     */
    public static final double VIEW_WET_HOURS = 6.25;
    /**
     * Distance the sand is wet beyond the highest waterline on a flat day, in meters (REQ-12; added by the foundation
     * run, PROPOSED). One cell and a half at least, so that wet sand always shows between the water and the dry sand.
     */
    public static final double VIEW_RUN_UP = 24.0;
    /**
     * Distance the waves wet the sand farther, in meters per meter of the height left once over the bar (REQ-12; added
     * by the foundation run, PROPOSED).
     */
    public static final double VIEW_RUN_UP_HEIGHT = 6.0;
    /**
     * Mean distance of the foot of the dune from the shoreline, in meters (REQ-12; added by the foundation run,
     * PROPOSED).
     */
    public static final double VIEW_DUNE_FOOT = -92.0;
    /**
     * Largest distance of the foot of the dune from its mean, on either side, in meters (REQ-12; added by the
     * foundation run, PROPOSED). Drawing only: the simulation has no dune.
     */
    public static final double VIEW_DUNE_WANDER = 14.0;
    /**
     * Distance between two turns of the foot of the dune, in meters (REQ-12; added by the foundation run, PROPOSED).
     */
    public static final double VIEW_DUNE_TURN = 96.0;
    /**
     * Change of the level of the tide after which the limits of the beach are painted again, in meters (REQ-12; added
     * by the foundation run, made finer by the shore run, PROPOSED). With 0.008, the waterline moves by a quarter of a
     * meter on the beach face, a pixel of the closest view.
     */
    public static final double VIEW_TIDE_STEP = 0.008;
    /** Width of the columns the waves are drawn in, in pixels (REQ-14; added by the foundation run, PROPOSED). */
    public static final int VIEW_WAVE_COLUMN = 4;
    /**
     * Change of the level of the tide after which the way of the waves is worked out again, in meters (REQ-14; added by
     * the foundation run, PROPOSED). Small enough for a crest to move by a pixel at most.
     */
    public static final double VIEW_WAVE_TIDE_STEP = 0.005;
    /** Played time between two looks at the wind, in seconds (REQ-08; added by the foundation run, PROPOSED). */
    public static final double VIEW_WIND_SECONDS = 1.0;
    /** Height of a wave drawn the largest, in meters (REQ-14; added by the foundation run, PROPOSED). */
    public static final double VIEW_WAVE_FULL = 3.0;
    /**
     * Height of a swell line at the outer line over its breaking height, without unit (REQ-14; added by the foundation
     * run, PROPOSED).
     */
    public static final double VIEW_LINE_OUTER = 0.6;
    /**
     * Time the foam stays on the water behind a wave of {@link #VIEW_FOAM_HEIGHT}, in seconds (REQ-12; added by the
     * foundation run, PROPOSED).
     */
    public static final double VIEW_FOAM_SECONDS = 5.0;
    /** Height of the wave of {@link #VIEW_FOAM_SECONDS}, in meters (REQ-12; added by the foundation run, PROPOSED). */
    public static final double VIEW_FOAM_HEIGHT = 1.5;
    /** Time a wave takes to be all foam, in seconds (REQ-12; added by the foundation run, PROPOSED). */
    public static final double VIEW_FOAM_RISE = 1.0;
    /**
     * Time in the foam after which a wave falls no more, in seconds (REQ-12; added by the foundation run, PROPOSED).
     */
    public static final double VIEW_FOAM_LIFE = 20.0;
    /** Part of its height a wave then keeps, without unit (REQ-12; added by the foundation run, PROPOSED). */
    public static final double VIEW_FOAM_LEFT = 0.35;
    /**
     * Distance alongshore where the foam gets thinner to its side, in meters (REQ-12; added by the foundation run,
     * PROPOSED).
     */
    public static final double VIEW_FOAM_SIDE = 20.0;
    /**
     * Part of its height a wave keeps when it goes on without foam behind a bar, without unit (REQ-12; added by the
     * foundation run, PROPOSED).
     */
    public static final double VIEW_REFORMED = 0.5;
    /** Time that wave takes to vanish at the edge, in seconds (REQ-12; added by the foundation run, PROPOSED). */
    public static final double VIEW_REFORMED_SECONDS = 4.0;
    /** Water over a bar under which no wave crosses it, in meters (REQ-12; added by the foundation run, PROPOSED). */
    public static final double VIEW_BAR_WATER = 0.4;
    /** Time a frame of the edge of the water lasts, in seconds (REQ-12; added by the polish run, PROPOSED). */
    public static final double VIEW_SHORE_SECONDS = 0.2;
    /** Reach of the swash, in meters per meter of the height left (REQ-12; added by the foundation run, PROPOSED). */
    public static final double VIEW_SWASH = 7.0;
    /** Duration of the swash, in seconds (REQ-12; added by the foundation run, PROPOSED). */
    public static final double VIEW_SWASH_SECONDS = 5.0;
    /** Part of that duration the swash runs up, without unit (REQ-12; added by the foundation run, PROPOSED). */
    public static final double VIEW_SWASH_RISE = 0.4;
    /**
     * Distance from the player to the middle of the view when it walks along the beach at full speed, as a part of the
     * width of the view, in the direction of the walk (REQ-12; added by the polish run, PROPOSED). In proportion for a
     * lower speed, none at rest.
     */
    public static final double VIEW_LEAD = 0.25;
    /** Time the view takes to come near that distance, in seconds (REQ-12; added by the polish run, PROPOSED). */
    public static final double VIEW_LEAD_SECONDS = 1.2;
    /**
     * Distance from the player to the middle of the view in the water, toward the ocean, as a part of the height of the
     * view (REQ-13; added by the polish run, PROPOSED). With 0.2, the player rests at 0.3 of the height, and 126 meters
     * of ocean show over it.
     */
    public static final double VIEW_WATER_LEAD = 0.2;
    /**
     * Zoom of the view in the water, without unit, 1 being the one of the sand (REQ-02; added by the polish run,
     * PROPOSED). A whole number, so each pixel of the images stays a square of whole pixels.
     */
    public static final double VIEW_WATER_ZOOM = 2.0;
    /** Time the zoom takes to change, in seconds (REQ-02; added by the polish run, PROPOSED). */
    public static final double VIEW_ZOOM_SECONDS = 0.8;
    /** Time the view takes to come near the player, in seconds (REQ-12; added by the foundation run, PROPOSED). */
    public static final double VIEW_FOLLOW_SECONDS = 0.3;

    /**
     * Time the player is shown in each direction it goes through when it turns, in seconds (REQ-12; added by the polish
     * run, PROPOSED). Drawing only: the player goes where it is asked at once.
     */
    public static final double VIEW_TURN_SECONDS = 0.05;

    /** Period from which a swell is no more a wind swell but a mid one, in seconds (REQ-06; design, PROPOSED). */
    public static final double PERIOD_MID = 10.0;
    /** Period from which a swell is a ground swell, in seconds (REQ-06; design, PROPOSED). */
    public static final double PERIOD_GROUND = 13.0;
    /** Speed from which a wind is no more glassy but light, in knots (REQ-06; design, PROPOSED). */
    public static final double WIND_LIGHT = 3.0;
    /** Speed from which a wind is moderate, in knots (REQ-06; design, PROPOSED). */
    public static final double WIND_MODERATE = 10.0;
    /** Speed from which a wind is strong, in knots (REQ-06; design, PROPOSED). */
    public static final double WIND_STRONG = 18.0;
    /**
     * Angle from which a wind is no more onshore but cross-shore, in degrees from the normal to the beach, on either
     * side (REQ-06; added by the foundation run, PROPOSED).
     */
    public static final double WIND_CROSS_ANGLE = 60.0;
    /**
     * Angle from which a wind is offshore, in degrees from the normal to the beach, on either side (REQ-06; added by
     * the foundation run, PROPOSED).
     */
    public static final double WIND_OFFSHORE_ANGLE = 120.0;

    /**
     * Mean time between two arrivals in the middle of winter, in days (REQ-06; added by the foundation run,
     * PROPOSED).
     */
    public static final double SWELL_GAP_WINTER = 2.5;
    /**
     * Mean time between two arrivals in the middle of summer, in days (REQ-06; added by the foundation run,
     * PROPOSED).
     */
    public static final double SWELL_GAP_SUMMER = 4.0;
    /**
     * Largest part of the mean time between two arrivals added or removed, without unit (REQ-06; added by the
     * foundation run, PROPOSED).
     */
    public static final double SWELL_GAP_SPREAD = 0.6;
    /**
     * Median peak height of an event in the middle of winter, in meters (REQ-06; added by the foundation run,
     * PROPOSED).
     */
    public static final double SWELL_HEIGHT_WINTER = 2.5;
    /**
     * Median peak height of an event in the middle of summer, in meters (REQ-06; added by the foundation run,
     * PROPOSED).
     */
    public static final double SWELL_HEIGHT_SUMMER = 1.0;
    /**
     * Standard deviation of the natural logarithm of the peak height, without unit (REQ-06; added by the foundation
     * run, PROPOSED).
     */
    public static final double SWELL_HEIGHT_SPREAD = 0.4;
    /** Lowest peak height of an event, in meters (REQ-06; added by the foundation run, PROPOSED). */
    public static final double SWELL_HEIGHT_MIN = 0.4;
    /** Highest peak height of an event, in meters (REQ-06; added by the foundation run, PROPOSED). */
    public static final double SWELL_HEIGHT_MAX = 9.0;
    /**
     * Mean peak period of an event in the middle of winter, in seconds (REQ-06; added by the foundation run,
     * PROPOSED).
     */
    public static final double SWELL_PERIOD_WINTER = 14.0;
    /**
     * Mean peak period of an event in the middle of summer, in seconds (REQ-06; added by the foundation run,
     * PROPOSED).
     */
    public static final double SWELL_PERIOD_SUMMER = 9.0;
    /** Standard deviation of the peak period, in seconds (REQ-06; added by the foundation run, PROPOSED). */
    public static final double SWELL_PERIOD_SPREAD = 1.6;
    /** Lowest peak period of an event, in seconds (REQ-06; added by the foundation run, PROPOSED). */
    public static final double SWELL_PERIOD_MIN = 6.0;
    /** Highest peak period of an event, in seconds (REQ-06; added by the foundation run, PROPOSED). */
    public static final double SWELL_PERIOD_MAX = 18.0;
    /**
     * Correlation of the peak period with the peak height, from 0 to 1, without unit (REQ-06; added by the foundation
     * run, PROPOSED).
     */
    public static final double SWELL_PERIOD_LINK = 0.5;
    /**
     * Mean direction of the events, in degrees from the normal to the beach (REQ-06; added by the foundation run,
     * PROPOSED).
     */
    public static final double SWELL_DIRECTION = 10.0;
    /**
     * Standard deviation of the direction of the events, in degrees (REQ-06; added by the foundation run, PROPOSED).
     */
    public static final double SWELL_DIRECTION_SPREAD = 15.0;
    /**
     * Largest angle of an event from the normal to the beach, on either side, in degrees (REQ-06; added by the
     * foundation run, PROPOSED).
     */
    public static final double SWELL_DIRECTION_MAX = 60.0;
    /**
     * Mean distance of the storms in the middle of winter, in meters (REQ-06; added by the foundation run, PROPOSED).
     */
    public static final double SWELL_DISTANCE_WINTER = 3.5E6;
    /**
     * Mean distance of the storms in the middle of summer, in meters (REQ-06; added by the foundation run, PROPOSED).
     */
    public static final double SWELL_DISTANCE_SUMMER = 2.0E6;
    /**
     * Largest part of the mean distance added or removed, without unit (REQ-06; added by the foundation run,
     * PROPOSED).
     */
    public static final double SWELL_DISTANCE_SPREAD = 0.5;
    /**
     * Mean duration of the storms in the middle of winter, which lengthens the fade of the event, in days (REQ-06;
     * added by the foundation run, PROPOSED).
     */
    public static final double SWELL_STORM_WINTER = 2.5;
    /**
     * Mean duration of the storms in the middle of summer, which lengthens the fade of the event, in days (REQ-06;
     * added by the foundation run, PROPOSED).
     */
    public static final double SWELL_STORM_SUMMER = 2.5;
    /**
     * Largest part of the mean duration of the storms added or removed, without unit (REQ-06; added by the foundation
     * run, PROPOSED).
     */
    public static final double SWELL_STORM_SPREAD = 0.5;
    /**
     * Period of the first waves of an event over its peak period, without unit (REQ-06; added by the foundation run,
     * PROPOSED).
     */
    public static final double SWELL_FORERUNNER = 1.25;
    /**
     * Period of the last waves of an event over its peak period, without unit (REQ-06; added by the foundation run,
     * PROPOSED).
     */
    public static final double SWELL_TAIL = 0.7;
    /** Height of the residual swell always present, in meters (REQ-06; added by the foundation run, PROPOSED). */
    public static final double SWELL_REST_HEIGHT = 0.2;
    /** Period of the residual swell always present, in seconds (REQ-06; added by the foundation run, PROPOSED). */
    public static final double SWELL_REST_PERIOD = 8.0;
    /**
     * Combined height of the swells under which the sea is flat, in meters (REQ-06; added by the foundation run,
     * PROPOSED).
     */
    public static final double SWELL_FLAT_HEIGHT = 0.4;
    /**
     * Lowest mean combined height of the swells per season, in meters, in the order of {@link Season} (REQ-06; added
     * by the foundation run, PROPOSED).
     */
    public static final List<Double> STATS_HEIGHT_MIN = List.of(1.7, 1.0, 0.5, 1.0);
    /**
     * Highest mean combined height of the swells per season, in meters, in the order of {@link Season} (REQ-06; added
     * by the foundation run, PROPOSED).
     */
    public static final List<Double> STATS_HEIGHT_MAX = List.of(2.5, 1.7, 0.9, 1.7);
    /**
     * Lowest mean period of the primary swell per season, in seconds, in the order of {@link Season} (REQ-06; added
     * by the foundation run, PROPOSED).
     */
    public static final List<Double> STATS_PERIOD_MIN = List.of(11.5, 9.5, 7.5, 9.5);
    /**
     * Highest mean period of the primary swell per season, in seconds, in the order of {@link Season} (REQ-06; added
     * by the foundation run, PROPOSED).
     */
    public static final List<Double> STATS_PERIOD_MAX = List.of(13.5, 11.5, 9.5, 11.5);
    /**
     * Lowest mean number of events arriving per season, in the order of {@link Season} (REQ-06; added by the
     * foundation run, PROPOSED).
     */
    public static final List<Double> STATS_EVENTS_MIN = List.of(30.0, 22.0, 17.0, 22.0);
    /**
     * Highest mean number of events arriving per season, in the order of {@link Season} (REQ-06; added by the
     * foundation run, PROPOSED).
     */
    public static final List<Double> STATS_EVENTS_MAX = List.of(42.0, 34.0, 27.0, 34.0);

    /** Shortest regime of the synoptic wind, in days (REQ-06; added by the foundation run, PROPOSED). */
    public static final double SYNOPTIC_DAYS_MIN = 1.0;
    /** Longest regime drawn, in days (REQ-06; added by the foundation run, PROPOSED). */
    public static final double SYNOPTIC_DAYS_MAX = 5.0;
    /**
     * Time a regime takes to replace the previous one, in hours, under the shortest regime (REQ-06; added by the
     * foundation run, PROPOSED).
     */
    public static final double SYNOPTIC_CHANGE_HOURS = 9.0;
    /**
     * Share of the regimes brought by a low in the middle of winter, the others by a high, from 0 to 1, without unit
     * (REQ-06; added by the foundation run, PROPOSED).
     */
    public static final double SYNOPTIC_LOW_WINTER = 0.5;
    /**
     * Share of the regimes brought by a low in the middle of summer, the others by a high, from 0 to 1, without unit
     * (REQ-06; added by the foundation run, PROPOSED).
     */
    public static final double SYNOPTIC_LOW_SUMMER = 0.3;
    /**
     * Mean strength of the wind of a low in the middle of winter, in knots (REQ-06; added by the foundation run,
     * PROPOSED).
     */
    public static final double SYNOPTIC_LOW_SPEED_WINTER = 20.0;
    /**
     * Mean strength of the wind of a low in the middle of summer, in knots (REQ-06; added by the foundation run,
     * PROPOSED).
     */
    public static final double SYNOPTIC_LOW_SPEED_SUMMER = 12.0;
    /**
     * Mean strength of the wind of a high in the middle of winter, in knots (REQ-06; added by the foundation run,
     * PROPOSED).
     */
    public static final double SYNOPTIC_HIGH_SPEED_WINTER = 8.0;
    /**
     * Mean strength of the wind of a high in the middle of summer, in knots (REQ-06; added by the foundation run,
     * PROPOSED).
     */
    public static final double SYNOPTIC_HIGH_SPEED_SUMMER = 6.0;
    /**
     * Standard deviation of the strength over its mean, without unit (REQ-06; added by the foundation run, PROPOSED).
     */
    public static final double SYNOPTIC_SPEED_SPREAD = 0.35;
    /** Highest strength of a regime, in knots (REQ-06; added by the foundation run, PROPOSED). */
    public static final double SYNOPTIC_SPEED_MAX = 45.0;
    /**
     * Mean direction of the wind of a low, in degrees from the normal to the beach (REQ-06; added by the foundation
     * run, PROPOSED).
     */
    public static final double SYNOPTIC_LOW_DIRECTION = -10.0;
    /**
     * Mean direction of the wind of a high in the middle of winter, in degrees from the normal to the beach (REQ-06;
     * added by the foundation run, PROPOSED).
     */
    public static final double SYNOPTIC_HIGH_DIRECTION_WINTER = 170.0;
    /**
     * Mean direction of the wind of a high in the middle of summer, in degrees from the normal to the beach (REQ-06;
     * added by the foundation run, PROPOSED).
     */
    public static final double SYNOPTIC_HIGH_DIRECTION_SUMMER = 90.0;
    /**
     * Standard deviation of the direction of a regime, in degrees (REQ-06; added by the foundation run, PROPOSED).
     */
    public static final double SYNOPTIC_DIRECTION_SPREAD = 35.0;

    /**
     * Synoptic wind at noon from which a day has no thermal cycle, in knots (REQ-06; added by the foundation run,
     * PROPOSED).
     */
    public static final double BREEZE_SYNOPTIC_MAX = 14.0;
    /** Mean strength of the full sea breeze, in knots (REQ-06; added by the foundation run, PROPOSED). */
    public static final double BREEZE_SEA_SPEED = 15.0;
    /**
     * Standard deviation of the strength of the sea breeze over its mean, without unit (REQ-06; added by the
     * foundation run, PROPOSED).
     */
    public static final double BREEZE_SEA_SPEED_SPREAD = 0.2;
    /**
     * Standard deviation of the direction of the sea breeze around the normal to the beach, in degrees (REQ-06; added
     * by the foundation run, PROPOSED).
     */
    public static final double BREEZE_SEA_DIRECTION_SPREAD = 15.0;
    /** Mean hour the sea breeze starts, in hours from midnight (REQ-06; added by the foundation run, PROPOSED). */
    public static final double BREEZE_SEA_HOUR = 12.0;
    /**
     * Standard deviation of the hour the sea breeze starts, in hours (REQ-06; added by the foundation run, PROPOSED).
     */
    public static final double BREEZE_SEA_HOUR_SPREAD = 1.0;
    /**
     * Earliest hour the sea breeze starts, in hours from midnight (REQ-06; added by the foundation run, PROPOSED).
     */
    public static final double BREEZE_SEA_HOUR_MIN = 10.0;
    /** Latest hour the sea breeze starts, in hours from midnight (REQ-06; added by the foundation run, PROPOSED). */
    public static final double BREEZE_SEA_HOUR_MAX = 15.0;
    /** Time the sea breeze takes to build, in hours (REQ-06; added by the foundation run, PROPOSED). */
    public static final double BREEZE_SEA_RISE_HOURS = 3.0;
    /** Hour the sea breeze starts to fade, in hours from midnight (REQ-06; added by the foundation run, PROPOSED). */
    public static final double BREEZE_SEA_FADE_HOUR = 18.5;
    /** Hour the sea breeze ends, in hours from midnight (REQ-06; added by the foundation run, PROPOSED). */
    public static final double BREEZE_SEA_END_HOUR = 21.5;
    /** Strength of the full land breeze, in knots (REQ-06; added by the foundation run, PROPOSED). */
    public static final double BREEZE_LAND_SPEED = 5.0;
    /** Hour the land breeze starts, in hours from midnight (REQ-06; added by the foundation run, PROPOSED). */
    public static final double BREEZE_LAND_START_HOUR = 2.0;
    /**
     * Hour the land breeze ends, in hours from midnight; it is strongest halfway (REQ-06; added by the foundation
     * run, PROPOSED).
     */
    public static final double BREEZE_LAND_END_HOUR = 10.0;

    /**
     * Height of the wind sea of an onshore wind of one knot, growing with the square of the strength, in meters per
     * square knot (REQ-06; added by the foundation run, PROPOSED).
     */
    public static final double WIND_SEA_HEIGHT = 0.0025;
    /** Period of the wind sea without wind, in seconds (REQ-06; design, PROPOSED). */
    public static final double WIND_SEA_PERIOD_MIN = 4.0;
    /** Longest period of the wind sea, in seconds (REQ-06; design, PROPOSED). */
    public static final double WIND_SEA_PERIOD_MAX = 8.0;
    /**
     * Wind strength from which the wind sea has its longest period, in knots (REQ-06; added by the foundation run,
     * PROPOSED).
     */
    public static final double WIND_SEA_SPEED = 30.0;

    /**
     * Water temperature at the end of winter, the lowest of the seasonal curve, in degrees Celsius (REQ-06; design,
     * PROPOSED).
     */
    public static final double WATER_COLD = 12.0;
    /**
     * Water temperature at the end of summer, the highest of the seasonal curve, in degrees Celsius (REQ-06; design,
     * PROPOSED).
     */
    public static final double WATER_WARM = 22.0;
    /**
     * Largest drift of the water around its seasonal curve, in degrees Celsius (REQ-06; added by the foundation run,
     * PROPOSED).
     */
    public static final double WATER_DRIFT = 0.8;
    /**
     * Time between two draws of the drift of the water, in days, a divisor of the year (REQ-06; added by the
     * foundation run, PROPOSED).
     */
    public static final int WATER_DRIFT_DAYS = 10;
    /**
     * Mean air temperature of a day in the middle of winter, in degrees Celsius (REQ-06; added by the foundation run,
     * PROPOSED).
     */
    public static final double AIR_WINTER = 10.0;
    /**
     * Mean air temperature of a day in the middle of summer, in degrees Celsius (REQ-06; added by the foundation run,
     * PROPOSED).
     */
    public static final double AIR_SUMMER = 22.0;
    /**
     * Half range of the air temperature in a day in the middle of winter, in degrees Celsius (REQ-06; added by the
     * foundation run, PROPOSED).
     */
    public static final double AIR_CYCLE_WINTER = 2.5;
    /**
     * Half range of the air temperature in a day in the middle of summer, in degrees Celsius (REQ-06; added by the
     * foundation run, PROPOSED).
     */
    public static final double AIR_CYCLE_SUMMER = 4.0;
    /** Warmest hour of the day, in hours from midnight (REQ-06; added by the foundation run, PROPOSED). */
    public static final double AIR_WARM_HOUR = 15.0;
    /**
     * Largest drift of the air around its seasonal curve, in degrees Celsius (REQ-06; added by the foundation run,
     * PROPOSED).
     */
    public static final double AIR_DRIFT = 3.0;
    /**
     * Time between two draws of the drift of the air, in days, a divisor of the year (REQ-06; added by the foundation
     * run, PROPOSED).
     */
    public static final int AIR_DRIFT_DAYS = 3;
    /**
     * Part of the way from its own temperature to the one of the water the air goes with a strong onshore wind,
     * without unit (REQ-06; added by the foundation run, PROPOSED).
     */
    public static final double AIR_SEA_PULL = 0.6;

    /** Time between two high waters, in hours: 12 h 25 min (REQ-07; design, PROPOSED). */
    public static final double TIDE_PERIOD_HOURS = 12.0 + 25.0 / 60.0;
    /**
     * Time of the first high water, in hours from the start of day 0, under {@link #TIDE_PERIOD_HOURS} (REQ-07; added
     * by the foundation run, PROPOSED).
     */
    public static final double TIDE_FIRST_HIGH_HOURS = 4.0;
    /** Duration of a spring and neap cycle, in days (REQ-07; design, PROPOSED). */
    public static final double TIDE_SPRING_DAYS = 14.8;
    /**
     * Time of the first spring tide, in days from the start of day 0 (REQ-07; added by the foundation run, PROPOSED).
     */
    public static final double TIDE_FIRST_SPRING_DAYS = 2.0;
    /** Lowest coefficient the tide may reach, without unit (REQ-07; design, PROPOSED). A bound the swings respect. */
    public static final double TIDE_COEFFICIENT_MIN = 20.0;
    /** Highest coefficient the tide may reach, without unit (REQ-07; design, PROPOSED). A bound the swings respect. */
    public static final double TIDE_COEFFICIENT_MAX = 120.0;
    /** Mean coefficient, without unit (REQ-07; added by the foundation run, PROPOSED). */
    public static final double TIDE_COEFFICIENT_MEAN = 70.0;
    /**
     * Swing of the coefficient around its mean at the solstices, without unit (REQ-07; added by the foundation run,
     * PROPOSED).
     */
    public static final double TIDE_SWING_SOLSTICE = 25.0;
    /**
     * Swing of the coefficient around its mean at the equinoxes, without unit (REQ-07; added by the foundation run,
     * PROPOSED).
     */
    public static final double TIDE_SWING_EQUINOX = 45.0;
    /**
     * Height of high water over mean sea level for a coefficient of 100, in meters (REQ-07; added by the foundation
     * run, PROPOSED).
     */
    public static final double TIDE_HALF_RANGE = 2.0;

    /**
     * Surf similarity number from which a wave is plunging and no more spilling, without unit (REQ-08; design,
     * PROPOSED).
     */
    public static final double BREAKER_PLUNGING = 0.5;
    /** Surf similarity number over which a wave is surging or collapsing, without unit (REQ-08; design, PROPOSED). */
    public static final double BREAKER_SURGING = 3.3;
    /**
     * Water over the bar, as a part of the breaking depth, under which the bar is nearly dry, without unit (REQ-08;
     * added by the foundation run, PROPOSED).
     */
    public static final double BREAK_SHALLOW = 0.25;
    /**
     * Peel angle of a swell that comes straight on a straight bar, the smallest one, in degrees (REQ-08; added by the
     * foundation run, PROPOSED).
     */
    public static final double PEEL_STRAIGHT = 3.0;
    /** Peel angle a well-formed shoal adds, in degrees (REQ-08; added by the foundation run, PROPOSED). */
    public static final double PEEL_SHOAL = 55.0;
    /**
     * Part of the angle of the swell to the beach left at breaking after refraction, without unit (REQ-08; added by
     * the foundation run, PROPOSED).
     */
    public static final double PEEL_DIRECTION = 0.3;
    /**
     * Part of the angle of the shoal a long lined-up swell removes, without unit (REQ-08; added by the foundation
     * run, PROPOSED).
     */
    public static final double PEEL_LINED = 0.35;
    /** Period from which a swell is lined up, in seconds (REQ-08; added by the foundation run, PROPOSED). */
    public static final double PEEL_LINED_MIN = 10.0;
    /** Period from which a swell is fully lined up, in seconds (REQ-08; added by the foundation run, PROPOSED). */
    public static final double PEEL_LINED_MAX = 20.0;
    /**
     * Speed a reference surfer can hold along a wave, in meters per second (REQ-08; added by the foundation run,
     * PROPOSED).
     */
    public static final double SURFER_SPEED = 10.0;

    /**
     * Harm of a cross-shore wind over the one of an onshore wind of the same strength, without unit (REQ-08; added by
     * the foundation run, PROPOSED).
     */
    public static final double FACE_CROSS = 0.5;
    /**
     * Offshore wind at which the take-off suffers the most, from {@link #WIND_MODERATE}, in knots (REQ-08; added by
     * the foundation run, PROPOSED).
     */
    public static final double FACE_OFFSHORE_MAX = 30.0;
    /**
     * Part of the quality of the face the strongest offshore wind removes, without unit (REQ-08; added by the
     * foundation run, PROPOSED).
     */
    public static final double FACE_OFFSHORE_LOSS = 0.7;
    /**
     * Part added to the breaking depth by a strong onshore wind: the wave breaks earlier, without unit (REQ-08; added
     * by the foundation run, PROPOSED).
     */
    public static final double FACE_EARLY = 0.25;
    /**
     * Part removed from the breaking depth by a strong offshore wind: the wave breaks later, without unit (REQ-08;
     * added by the foundation run, PROPOSED).
     */
    public static final double FACE_LATE = 0.15;
    /**
     * Smallest factor of the timing windows, with the worst wind, without unit (REQ-08; added by the foundation run,
     * PROPOSED).
     */
    public static final double FACE_WINDOW_MIN = 0.4;
    /**
     * Drift of the water over the alongshore part of the wind, without unit (REQ-08; added by the foundation run,
     * PROPOSED).
     */
    public static final double FACE_DRIFT = 0.02;

    /**
     * Breaking height under which the surf is worth nothing, in meters (REQ-08; added by the foundation run,
     * PROPOSED).
     */
    public static final double RATING_HEIGHT_MIN = 0.4;
    /**
     * Breaking height from which the size takes nothing from the rating, in meters (REQ-08; added by the foundation
     * run, PROPOSED).
     */
    public static final double RATING_HEIGHT_FULL = 1.2;
    /**
     * Speed of the surfer over the peel speed under which a close-out is worth nothing, without unit (REQ-08; added
     * by the foundation run, PROPOSED).
     */
    public static final double RATING_PEEL_MIN = 0.6;
    /**
     * Speed of the surfer over the peel speed from which the peel takes nothing, without unit (REQ-08; added by the
     * foundation run, PROPOSED).
     */
    public static final double RATING_PEEL_FULL = 1.3;
    /**
     * Factor of the rating at the ends of the tide window, without unit (REQ-08; added by the foundation run,
     * PROPOSED).
     */
    public static final double RATING_EDGE = 0.5;
    /**
     * Part of the tide window, from each end, where the tide takes from the rating, without unit (REQ-08; added by
     * the foundation run, PROPOSED).
     */
    public static final double RATING_EDGE_PART = 0.25;
    /**
     * Factor of the rating of a wave that does not break on the bar, without unit (REQ-08; added by the foundation
     * run, PROPOSED).
     */
    public static final double RATING_OFF_BAR = 0.2;
    /** Factor of the rating of a spilling wave, without unit (REQ-08; added by the foundation run, PROPOSED). */
    public static final double RATING_SPILLING = 0.7;
    /** Rating under which the surf is bad, without unit (REQ-08; added by the foundation run, PROPOSED). */
    public static final double RATING_POOR = 0.2;
    /** Rating from which the surf is good, without unit (REQ-08; added by the foundation run, PROPOSED). */
    public static final double RATING_GOOD = 0.6;

    /** Smallest number of waves in a set (REQ-08; design, PROPOSED). */
    public static final int SET_WAVES_MIN = 2;
    /** Largest number of waves in a set (REQ-08; design, PROPOSED). */
    public static final int SET_WAVES_MAX = 6;
    /** Shortest lull, in seconds of session time (REQ-08; design, PROPOSED). */
    public static final double SET_LULL_MIN = 180.0;
    /** Longest lull, in seconds of session time (REQ-08; design, PROPOSED). */
    public static final double SET_LULL_MAX = 600.0;
    /**
     * Smallest height of the largest wave of a set over the breaking height, without unit (REQ-08; design, PROPOSED).
     */
    public static final double SET_LARGEST_MIN = 1.3;
    /**
     * Largest height of the largest wave of a set over the breaking height, without unit (REQ-08; design, PROPOSED).
     */
    public static final double SET_LARGEST_MAX = 1.5;
    /**
     * Largest part of the breaking height added to or removed from the other waves of a set, without unit (REQ-08;
     * added by the foundation run, PROPOSED).
     */
    public static final double SET_HEIGHT_SPREAD = 0.2;
    /**
     * Largest part of the range of the lulls added to or removed from a lull, without unit (REQ-08; added by the
     * foundation run, PROPOSED).
     */
    public static final double SET_LULL_SPREAD = 0.2;
    /**
     * Period under which the sets are the least distinct, in seconds (REQ-08; added by the foundation run, PROPOSED).
     */
    public static final double SET_PERIOD_MIN = 6.0;
    /**
     * Period from which the sets are the most distinct, in seconds (REQ-08; added by the foundation run, PROPOSED).
     */
    public static final double SET_PERIOD_MAX = 16.0;
    /**
     * Distance of the storm from which the sets are the most distinct, in meters (REQ-08; added by the foundation
     * run, PROPOSED).
     */
    public static final double SET_DISTANCE_MAX = 5.0E6;
    /**
     * Part of the period in how distinct the sets are, the rest being the distance, without unit (REQ-08; added by
     * the foundation run, PROPOSED).
     */
    public static final double SET_PERIOD_PART = 0.6;
    /**
     * Height of the waves of a lull over the breaking height with the most distinct sets, without unit (REQ-08; added
     * by the foundation run, PROPOSED).
     */
    public static final double SET_LULL_HEIGHT_MIN = 0.2;
    /**
     * Height of the waves of a lull over the breaking height with the least distinct sets, without unit (REQ-08;
     * added by the foundation run, PROPOSED).
     */
    public static final double SET_LULL_HEIGHT_MAX = 0.8;
    /**
     * Time before a session from which its waves are known, in seconds as played: over the longest time a wave takes
     * from the outer line to the end of its swash (REQ-08; added by the living sea batch, PROPOSED).
     */
    public static final double SET_BEFORE_SECONDS = 240.0;

    /** Number of bank units of the beach of the first scene (REQ-09; added by the foundation run, PROPOSED). */
    public static final int BEACH_UNITS = 5;
    /** Width of a bank unit, a shoal and its channel, in meters: 350 to 400 (REQ-09; design, PROPOSED). */
    public static final double BEACH_UNIT_WIDTH = 375.0;
    /** Slope of the beach face of the first scene, without unit (REQ-09; added by the foundation run, PROPOSED). */
    public static final double BEACH_FACE_SLOPE = 1.0 / 30.0;
    /** Slope of the sea bed beyond the bars, without unit (REQ-09; added by the foundation run, PROPOSED). */
    public static final double BEACH_OUTER_SLOPE = 0.02;
    /**
     * Distance from the shoreline of the line where the arrival of a wave is counted, in meters (REQ-09; added by the
     * foundation run, PROPOSED).
     */
    public static final double BEACH_OUTER_LINE = 400.0;

    /**
     * Distance of the crest of a bar welded to the beach, in meters (REQ-09; added by the foundation run, PROPOSED).
     */
    public static final double BANK_DISTANCE_MIN = 80.0;
    /**
     * Distance of the crest a steady moderate swell brings a bar to, in meters (REQ-09; added by the foundation run,
     * PROPOSED).
     */
    public static final double BANK_DISTANCE_BUILT = 130.0;
    /** Distance of the crest of a bar after storms, in meters (REQ-09; added by the foundation run, PROPOSED). */
    public static final double BANK_DISTANCE_MAX = 250.0;
    /** Depth of the crest of a bar welded to the beach, in meters (REQ-09; added by the foundation run, PROPOSED). */
    public static final double BANK_CREST_MIN = 0.3;
    /**
     * Depth of the crest a steady moderate swell brings a bar to, in meters (REQ-09; added by the foundation run,
     * PROPOSED).
     */
    public static final double BANK_CREST_BUILT = 1.0;
    /** Depth of the crest of a bar after storms, in meters (REQ-09; added by the foundation run, PROPOSED). */
    public static final double BANK_CREST_MAX = 2.5;
    /** Slope of the seaward face of a straight bar, without unit (REQ-09; added by the foundation run, PROPOSED). */
    public static final double BANK_SLOPE_STRAIGHT = 0.03;
    /**
     * Slope of the seaward face of a well-formed bar, without unit (REQ-09; added by the foundation run, PROPOSED).
     */
    public static final double BANK_SLOPE_FORMED = 0.06;
    /**
     * Depth of a full trough, as a part of the way from the crest to the bed without a bar, without unit (REQ-09;
     * added by the foundation run, PROPOSED).
     */
    public static final double BANK_TROUGH = 0.8;
    /**
     * Distance of the crest from which the trough is full, in meters (REQ-09; added by the foundation run, PROPOSED).
     */
    public static final double BANK_TROUGH_DISTANCE = 150.0;
    /**
     * Part of the depth of the crest a well-formed shoal removes, without unit (REQ-09; added by the foundation run,
     * PROPOSED).
     */
    public static final double BANK_SHOAL_LIFT = 0.5;
    /** Half width of a shoal, as a part of the unit (REQ-09; added by the foundation run, PROPOSED). */
    public static final double BANK_SHOAL_WIDTH = 0.3;
    /**
     * Distance between the middles of a shoal and of its channel, as a part of the unit (REQ-09; added by the
     * foundation run, PROPOSED).
     */
    public static final double BANK_CHANNEL_PLACE = 0.4;
    /**
     * Half width of a channel, as a part of the unit (REQ-09; added by the foundation run, made wider by the shore run
     * so that a channel opens like a funnel, PROPOSED).
     */
    public static final double BANK_CHANNEL_WIDTH = 0.24;
    /**
     * Mean power of a day under which it is calm, in kilowatts per meter (REQ-09; added by the foundation run,
     * PROPOSED).
     */
    public static final double BANK_POWER_CALM = 5.0;
    /**
     * Mean power of a day from which it resets the bars, in kilowatts per meter (REQ-09; added by the foundation run,
     * PROPOSED).
     */
    public static final double BANK_POWER_STORM = 60.0;
    /**
     * Mean power of a day from which it resets the bars the fastest, in kilowatts per meter (REQ-09; added by the
     * foundation run, PROPOSED).
     */
    public static final double BANK_POWER_FULL = 100.0;
    /**
     * Part of the way to a straight bar far out made in a day of the strongest storm, without unit (REQ-09; added by
     * the foundation run, PROPOSED).
     */
    public static final double BANK_STORM_RATE = 0.8;
    /**
     * Part of the way to a well-formed shoal made in a day of moderate swell, without unit (REQ-09; added by the
     * foundation run, PROPOSED).
     */
    public static final double BANK_BUILD_RATE = 0.06;
    /**
     * Part of the way to the distance and depth of a built bar made in a day of moderate swell, without unit (REQ-09;
     * added by the foundation run, PROPOSED).
     */
    public static final double BANK_CREEP_RATE = 0.03;
    /**
     * Part of the way to a welded bar made in a day without waves, without unit (REQ-09; added by the foundation run,
     * PROPOSED).
     */
    public static final double BANK_WELD_RATE = 0.08;
    /**
     * Part of the shape lost in a day without waves, without unit (REQ-09; added by the foundation run, PROPOSED).
     */
    public static final double BANK_FILL_RATE = 0.04;
    /**
     * Part of the way to the depth its shape calls for a channel makes in a day, without unit (REQ-09; added by the
     * foundation run, PROPOSED).
     */
    public static final double BANK_CHANNEL_RATE = 0.15;
    /**
     * Standard deviation of the move of a shoal alongshore in a day, in meters (REQ-09; added by the foundation run,
     * PROPOSED).
     */
    public static final double BANK_DRIFT = 4.0;
    /**
     * Standard deviation of the move of the crest across the shore a bar makes on its own in a day, in meters (REQ-09;
     * added by the foundation run, PROPOSED).
     */
    public static final double BANK_CHANCE_DISTANCE = 3.0;
    /**
     * Standard deviation of the change of the depth of the crest a bar makes on its own in a day, in meters (REQ-09;
     * added by the foundation run, PROPOSED).
     */
    public static final double BANK_CHANCE_CREST = 0.04;
    /**
     * Standard deviation of the change of shape a bar makes on its own in a day, without unit (REQ-09; added by the
     * foundation run, PROPOSED).
     */
    public static final double BANK_CHANCE_SHAPE = 0.03;
    /**
     * Largest distance of a shoal from the middle of its unit, in meters (REQ-09; added by the foundation run,
     * PROPOSED).
     */
    public static final double BANK_DRIFT_MAX = 40.0;
    /**
     * Shape at which a bar that rebuilds takes its side, without unit (REQ-09; added by the foundation run,
     * PROPOSED).
     */
    public static final double BANK_SIDE_SHAPE = 0.15;
    /**
     * Share of the bars that peel on both sides, the others being left or right evenly, without unit (REQ-09; added
     * by the foundation run, PROPOSED).
     */
    public static final double BANK_BOTH_SHARE = 0.34;
    /** Mean distance of the crest of the bars on day 0, in meters (REQ-09; added by the foundation run, PROPOSED). */
    public static final double BANK_START_DISTANCE = 190.0;
    /** Mean depth of the crest of the bars on day 0, in meters (REQ-09; added by the foundation run, PROPOSED). */
    public static final double BANK_START_CREST = 1.8;
    /** Mean shape of the bars on day 0, without unit (REQ-09; added by the foundation run, PROPOSED). */
    public static final double BANK_START_SHAPE = 0.2;
    /**
     * Largest part of the means of day 0 added or removed, without unit (REQ-09; added by the foundation run,
     * PROPOSED).
     */
    public static final double BANK_START_SPREAD = 0.25;

    /**
     * Speed of the rip of a full channel with a breaking height of {@link #RIP_HEIGHT}, in meters per second (REQ-09;
     * added by the foundation run, PROPOSED).
     */
    public static final double RIP_SPEED = 1.0;
    /** Breaking height of the reference of the rip, in meters (REQ-09; added by the foundation run, PROPOSED). */
    public static final double RIP_HEIGHT = 2.0;
    /** Highest speed of a rip, in meters per second (REQ-09; added by the foundation run, PROPOSED). */
    public static final double RIP_SPEED_MAX = 2.0;
    /**
     * Depth of a channel under the crest from which the rip is full, in meters (REQ-09; added by the foundation run,
     * PROPOSED).
     */
    public static final double RIP_CUT = 1.5;
    /** Time before and after low water during which the rip is the strongest, in hours (REQ-09; design, PROPOSED). */
    public static final double RIP_HOURS = 3.0;
    /**
     * Distance beyond the crest the currents of the waves reach, as a part of the distance of the crest (REQ-09;
     * added by the foundation run, PROPOSED).
     */
    public static final double CURRENT_REACH = 0.5;
    /**
     * Longshore drift over the speed given by the breaking height and the angle at breaking, without unit (REQ-09;
     * added by the foundation run, PROPOSED).
     */
    public static final double DRIFT_SWELL = 1.0;

    /** Longest lead of a forecast, in days (REQ-10; added by the foundation run, PROPOSED). */
    public static final int FORECAST_HORIZON = 10;
    /**
     * Leads the spreads of the errors are given at, in days, the spreads going evenly from one to the next (REQ-10;
     * added by the foundation run, PROPOSED).
     */
    public static final List<Double> FORECAST_DAYS = List.of(0.0, 1.0, 4.0, 7.0, 10.0);
    /**
     * Error of the swell height half of the forecasts stay within, as a part of the height, at the first leads of
     * {@link #FORECAST_DAYS} (REQ-10; design, PROPOSED).
     */
    public static final List<Double> FORECAST_HEIGHT_TYPICAL = List.of(0.0, 0.05, 0.15, 0.3);
    /**
     * Share of the forecasts with the right side and strength class of the wind, at the first leads of {@link
     * #FORECAST_DAYS} (REQ-10; design, PROPOSED).
     */
    public static final List<Double> FORECAST_WIND_RIGHT = List.of(1.0, 0.9, 0.6);

    /**
     * Leads the spread of the arrival of the swell is given at, in days (REQ-10; design for the middle ones, the last
     * one added by the foundation run, PROPOSED).
     */
    public static final List<Double> FORECAST_ARRIVAL_DAYS = List.of(0.0, 3.0, 7.0, 10.0);
    /**
     * Standard deviation of the error of the arrival of the swell at each of {@link #FORECAST_ARRIVAL_DAYS}, in
     * hours: a slot, a quarter of a day, at three days and a day at seven (REQ-10; design for the first ones, the
     * last one added by the foundation run, PROPOSED).
     */
    public static final List<Double> FORECAST_ARRIVAL = List.of(0.0, 6.0, 24.0, 36.0);
    /**
     * Standard deviation of the error of the logarithm of the swell height at each of {@link #FORECAST_DAYS}, without
     * unit: with the one of the arrival it gives {@link #FORECAST_HEIGHT_TYPICAL} (REQ-10; added by the foundation
     * run, PROPOSED).
     */
    public static final List<Double> FORECAST_HEIGHT = List.of(0.0, 0.05, 0.12, 0.18, 0.24);
    /**
     * Standard deviation of the error of the logarithm of the swell period at each of {@link #FORECAST_DAYS}, without
     * unit (REQ-10; added by the foundation run, PROPOSED).
     */
    public static final List<Double> FORECAST_PERIOD = List.of(0.0, 0.02, 0.05, 0.08, 0.1);
    /**
     * Standard deviation of the error of the direction of the swell at each of {@link #FORECAST_DAYS}, in degrees
     * (REQ-10; added by the foundation run, PROPOSED).
     */
    public static final List<Double> FORECAST_DIRECTION = List.of(0.0, 2.0, 5.0, 9.0, 12.0);
    /**
     * Factor of the errors of the swell when the primary one is a ground swell, without unit (REQ-10; added by the
     * foundation run, PROPOSED).
     */
    public static final double FORECAST_GROUND = 0.7;
    /**
     * Factor of the errors of the swell when the primary one is shorter than a ground swell, without unit (REQ-10;
     * added by the foundation run, PROPOSED).
     */
    public static final double FORECAST_SHORT = 1.1;

    /**
     * Standard deviation of the error of each part of the wind, alongshore and onshore, at each of {@link
     * #FORECAST_DAYS}, in knots: it gives {@link #FORECAST_WIND_RIGHT} (REQ-10; added by the foundation run,
     * PROPOSED).
     */
    public static final List<Double> FORECAST_WIND = List.of(0.0, 0.6, 2.6, 5.0, 6.0);
    /**
     * Leads the spread of the timing of the wind is given at, in days (REQ-10; added by the foundation run,
     * PROPOSED).
     */
    public static final List<Double> FORECAST_WIND_DAYS = List.of(0.0, 3.0, 7.0, 10.0);
    /**
     * Standard deviation of the error of the timing of the wind at each of {@link #FORECAST_WIND_DAYS}, in hours
     * (REQ-10; added by the foundation run, PROPOSED).
     */
    public static final List<Double> FORECAST_WIND_TIME = List.of(0.0, 0.0, 12.0, 18.0);
    /**
     * Duration of the window of the start of the sea breeze on its day, in hours (REQ-10; added by the foundation
     * run, PROPOSED).
     */
    public static final double FORECAST_BREEZE_MIN = 2.0;
    /**
     * Duration of the window of the start of the sea breeze at the longest lead, in hours (REQ-10; added by the
     * foundation run, PROPOSED).
     */
    public static final double FORECAST_BREEZE_MAX = 5.0;
    /**
     * Smallest part of the window of the start of the sea breeze left on each side of the start, without unit
     * (REQ-10; added by the foundation run, PROPOSED).
     */
    public static final double FORECAST_BREEZE_EDGE = 0.1;

    /**
     * Standard deviation of the error of the water temperature at each of {@link #FORECAST_DAYS}, in degrees Celsius
     * (REQ-10; added by the foundation run, PROPOSED).
     */
    public static final List<Double> FORECAST_WATER = List.of(0.0, 0.1, 0.25, 0.4, 0.5);
    /**
     * Standard deviation of the error of the air temperature at each of {@link #FORECAST_DAYS}, in degrees Celsius
     * (REQ-10; added by the foundation run, PROPOSED).
     */
    public static final List<Double> FORECAST_AIR = List.of(0.0, 0.8, 1.8, 3.0, 3.5);

    /**
     * Swell period from which the rating of a forecast is over its lowest factor for the period, in seconds (REQ-10;
     * added by the foundation run, PROPOSED).
     */
    public static final double FORECAST_PERIOD_POOR = 6.0;
    /**
     * Swell period from which the period takes nothing from the rating of a forecast, in seconds (REQ-10; added by
     * the foundation run, PROPOSED).
     */
    public static final double FORECAST_PERIOD_FULL = 12.0;
    /**
     * Lowest factor of the rating of a forecast for a short period, without unit (REQ-10; added by the foundation
     * run, PROPOSED).
     */
    public static final double FORECAST_PERIOD_FACTOR = 0.4;
    /**
     * Swell power from which a swell is too strong and takes from the rating of a forecast, in kilowatts per meter
     * (REQ-10; added by the foundation run, PROPOSED).
     */
    public static final double FORECAST_POWER_HIGH = 60.0;
    /**
     * Swell power that takes the most from the rating of a forecast, in kilowatts per meter (REQ-10; added by the
     * foundation run, PROPOSED).
     */
    public static final double FORECAST_POWER_MAX = 200.0;
    /**
     * Lowest factor of the rating of a forecast for a too strong swell, without unit (REQ-10; added by the foundation
     * run, PROPOSED).
     */
    public static final double FORECAST_POWER_FACTOR = 0.3;

    /**
     * Speed of the player on the sand, in meters per second (REQ-12; added by the foundation run, PROPOSED). A speed of
     * the wide view, where the surfer is drawn about eight times its size, not a human one: three cells a second.
     */
    public static final double PLAYER_WALK_SPEED = 48.0;
    /**
     * Speed of the player wading, and during a transition, in meters per second (REQ-12; set by the pace batch of the
     * paddle-out run from measures, PROPOSED). A speed of the wide view, as {@link #PLAYER_WALK_SPEED}. At 24 the
     * player went under the shore break in 1.5 seconds: 44 ways out in 100 of a day of 1 to 1.5 meters met no
     * broken wave, 27 with these values.
     */
    public static final double PLAYER_WADE_SPEED = 12.0;
    /**
     * Speed of the player paddling with a board of factor 1, without the current, in meters per second (REQ-13; set by
     * the pace batch of the paddle-out run from measures, PROPOSED). About the speed of a broken wave. On a day of 1 to
     * 2 meters the way out takes 41 seconds and meets 2.5 broken waves for an average player, 9 seconds and one wave at
     * 20. Over the strongest rip, {@link #RIP_SPEED_MAX} by {@link #PLAYER_CURRENT_FACTOR}, so the player can always
     * come back to the shore.
     */
    public static final double PLAYER_PADDLE_SPEED = 3.5;
    /**
     * Factor of the speed of the current that carries the player, without unit (REQ-13; set by the pace batch of the
     * paddle-out run from measures, PROPOSED). The largest that keeps the strongest rip under
     * {@link #PLAYER_PADDLE_SPEED}; it hardly changes the time of the way out.
     */
    public static final double PLAYER_CURRENT_FACTOR = 1.7;
    /**
     * Depth of the water, over the ankle, from which the player wades, in meters (REQ-12; added by the foundation run,
     * PROPOSED).
     */
    public static final double PLAYER_WADE_DEPTH = 0.1;
    /**
     * Depth of the water down to which the player gets off the board, in meters (REQ-13; added by the foundation run,
     * PROPOSED). Under {@link #PLAYER_ENTRY_DEPTH}, so the state does not flicker at the limit, and deep enough for the
     * player to be on its feet before the sand on the slope of the beach.
     */
    public static final double PLAYER_EXIT_DEPTH = 0.5;
    /**
     * Depth of the water from which the player gets on the board, in meters (REQ-13; added by the foundation run,
     * PROPOSED).
     */
    public static final double PLAYER_ENTRY_DEPTH = 0.7;
    /**
     * Time the player takes to get on the board, and off it, in seconds (REQ-13; added by the foundation run,
     * PROPOSED).
     */
    public static final double PLAYER_TRANSITION_SECONDS = 0.6;
    /**
     * Distance the player keeps from the ends of the beach, and from the bottom and the top of the wide view, in meters
     * (REQ-12; added by the foundation run, PROPOSED). Half a cell, so the surfer is always drawn whole.
     */
    public static final double PLAYER_MARGIN = 8.0;
    /**
     * Distance of the player from the waterline at the start, toward the land, in meters (REQ-12; added by the
     * foundation run, PROPOSED). Over the sand the last tide wets on the start day, so on the dry sand.
     */
    public static final double PLAYER_START_SAND = 40.0;
    /**
     * Distance from the point held by a finger or the mouse at which the player has reached it, in meters (REQ-16;
     * added by the foundation run, PROPOSED). Over the longest step, so the player never goes past the point and back.
     */
    public static final double PLAYER_POINT_REACH = 2.0;
    /**
     * Distance from the point held at which the player goes again toward it once reached, in meters (REQ-16; added by
     * the foundation run, PROPOSED). Over {@link #PLAYER_POINT_REACH}, so the player does not start and stop in a
     * current.
     */
    public static final double PLAYER_POINT_LEAVE = 8.0;

    /**
     * Seed of a new game (REQ-03; added by the calendar run, PROPOSED; working value, the decision stays TO BE
     * DEFINED). That of the first scene.
     */
    public static final long CAREER_SEED = 11L;
    /**
     * Day a new game starts on, from 0 (REQ-05; set by the first session batch of the paddle-out run from measures,
     * PROPOSED; working value, the decision stays TO BE DEFINED). The kindest free day of the year with the seed of a
     * new game, 4 May, late in spring: waves of 1.1 to 1.3 meters under a light wind in its four slots, three pips or
     * more, and the next day the same. A beginner that passes no wave gets beyond their break with energy to surf.
     */
    public static final int CAREER_START_DAY = 123;
    /**
     * Sessions the player can do in a day (REQ-05; added by the calendar run, PROPOSED; working value, the decision
     * stays TO BE DEFINED).
     */
    public static final int CAREER_SESSIONS = 1;

    /**
     * Height of the character at the start, in meters (REQ-04; added by the calendar run, PROPOSED). Its effect stays
     * TO BE DEFINED.
     */
    public static final double CAREER_HEIGHT = 1.75;
    /**
     * Weight of the character at the start, in kilograms (REQ-04; added by the calendar run, PROPOSED). Its effect
     * stays TO BE DEFINED.
     */
    public static final double CAREER_WEIGHT = 70.0;
    /**
     * Technical level of the character at the start, from 0 to 1, without unit (REQ-04; added by the calendar run,
     * PROPOSED). Its progression stays TO BE DEFINED.
     */
    public static final double CAREER_LEVEL = 0.1;
    /**
     * Endurance of the character at the start, from 0 to 1, without unit (REQ-04; added by the calendar run, PROPOSED).
     * Its progression stays TO BE DEFINED.
     */
    public static final double CAREER_ENDURANCE = 0.3;
    /**
     * Form of the character at the start, as a part of the best, without unit (REQ-04; added by the calendar run,
     * PROPOSED).
     */
    public static final double CAREER_FORM = 1.0;
    /** Lowest form of the day, as a part of the best, without unit (REQ-04; added by the calendar run, PROPOSED). */
    public static final double CAREER_FORM_FLOOR = 0.3;
    /**
     * Form a day without session gives back, as a part of the best, without unit (REQ-04; added by the calendar run,
     * PROPOSED).
     */
    public static final double CAREER_REST = 0.15;
    /**
     * Form lost the next day for a whole tank of energy spent, as a part of the best, without unit (REQ-04; added by
     * the calendar run, PROPOSED).
     */
    public static final double CAREER_FATIGUE_ENERGY = 0.25;
    /**
     * Form lost the next day for each minute played in a session, as a part of the best, per minute (REQ-04; added by
     * the calendar run, PROPOSED).
     */
    public static final double CAREER_FATIGUE_MINUTE = 0.01;

    /**
     * Money at the start, in units of the currency of the game (REQ-04; added by the calendar run, PROPOSED; working
     * value, the decision stays TO BE DEFINED).
     */
    public static final int CAREER_MONEY = 500;
    /**
     * Pay of a work day, in units of the currency of the game (REQ-04; added by the calendar run, PROPOSED; working
     * value, the decision stays TO BE DEFINED).
     */
    public static final int CAREER_PAY = 80;
    /**
     * Leave days left at the start, in days (REQ-04; added by the calendar run, PROPOSED; working value, the decision
     * stays TO BE DEFINED).
     */
    public static final int CAREER_LEAVE_START = 10;
    /**
     * Leave days left on the first day of each new year, in days (REQ-04; added by the calendar run, PROPOSED; working
     * value, the decision stays TO BE DEFINED). Those not taken the year before are lost.
     */
    public static final int CAREER_LEAVE_YEAR = 10;

    /**
     * Size of the energy tank without any endurance, in points of energy (REQ-17; added by the calendar run, PROPOSED).
     */
    public static final double CAREER_TANK_MIN = 50.0;
    /**
     * Size of the energy tank at the best endurance, in points of energy (REQ-17; added by the calendar run, PROPOSED).
     */
    public static final double CAREER_TANK_MAX = 150.0;

    /** Days in a week (REQ-04; added by the calendar run, PROPOSED). */
    public static final int AGENDA_WEEK_DAYS = 7;
    /**
     * Work days of a week, its first days, the others being free (REQ-04; added by the calendar run, PROPOSED; working
     * value, the decision stays TO BE DEFINED).
     */
    public static final int AGENDA_WORK_DAYS = 5;
    /**
     * Day of the week of day 0, from 1 for the first work day (REQ-04; added by the calendar run, PROPOSED; working
     * value, the decision stays TO BE DEFINED). Chosen so that the start day of a new game, {@link #CAREER_START_DAY},
     * is the first free day of a week: the game does not open on a work day.
     */
    public static final int AGENDA_FIRST_WEEKDAY = 2;
    /**
     * Chance that an event blocks a free day, without unit (REQ-04; added by the calendar run, PROPOSED; working value,
     * the decision stays TO BE DEFINED).
     */
    public static final double AGENDA_BLOCK_CHANCE = 0.1;
    /**
     * Chance that an event frees a work day, without unit (REQ-04; added by the calendar run, PROPOSED; working value,
     * the decision stays TO BE DEFINED).
     */
    public static final double AGENDA_FREE_CHANCE = 0.05;

    /**
     * Boards owned at the start (REQ-11; added by the calendar run, PROPOSED; working value, the decision stays TO BE
     * DEFINED).
     */
    public static final List<Board> GEAR_BOARDS = List.of(Board.FUNBOARD);
    /**
     * Suits owned at the start (REQ-11; added by the calendar run, PROPOSED; working value, the decision stays TO BE
     * DEFINED). The four of the table while the game has no shop: with fewer, the suit of the table is missing on
     * four days in ten of the first year and nothing can be bought.
     */
    public static final List<Wetsuit> GEAR_SUITS = List.of(Wetsuit.SUIT_2_2,
                                                           Wetsuit.SUIT_3_2,
                                                           Wetsuit.SUIT_4_3,
                                                           Wetsuit.SUIT_5_4);
    /**
     * Factor of the energy of each stroke in a 2/2 mm suit, without unit (REQ-11; added by the calendar run, PROPOSED).
     */
    public static final double GEAR_SUIT_2_2_ENERGY = 1.0;
    /**
     * Factor of the energy of each stroke in a 3/2 mm suit, without unit (REQ-11; added by the calendar run, PROPOSED).
     */
    public static final double GEAR_SUIT_3_2_ENERGY = 1.06;
    /**
     * Factor of the energy of each stroke in a 4/3 mm suit, without unit (REQ-11; added by the calendar run, PROPOSED).
     */
    public static final double GEAR_SUIT_4_3_ENERGY = 1.12;
    /**
     * Factor of the energy of each stroke in a 5/4 mm suit, without unit (REQ-11; added by the calendar run, PROPOSED).
     */
    public static final double GEAR_SUIT_5_4_ENERGY = 1.2;
    /**
     * Factor of the paddling speed of a shortboard, the reference, without unit (REQ-11; added by the calendar run,
     * PROPOSED).
     */
    public static final double GEAR_SHORTBOARD_PADDLE = 1.0;
    /**
     * Factor of the effort of a duck dive with a shortboard, the reference, without unit (REQ-11; added by the calendar
     * run, PROPOSED).
     */
    public static final double GEAR_SHORTBOARD_DIVE = 1.0;
    /**
     * Factor of the paddling speed of a fish, 1 for the shortboard, without unit (REQ-11; added by the calendar run,
     * PROPOSED).
     */
    public static final double GEAR_FISH_PADDLE = 1.04;
    /**
     * Factor of the effort of a duck dive with a fish, 1 for the shortboard, without unit (REQ-11; added by the
     * calendar run, PROPOSED).
     */
    public static final double GEAR_FISH_DIVE = 1.1;
    /**
     * Factor of the paddling speed of a hybrid, 1 for the shortboard, without unit (REQ-11; added by the calendar run,
     * PROPOSED).
     */
    public static final double GEAR_HYBRID_PADDLE = 1.08;
    /**
     * Factor of the effort of a duck dive with a hybrid, 1 for the shortboard, without unit (REQ-11; added by the
     * calendar run, PROPOSED).
     */
    public static final double GEAR_HYBRID_DIVE = 1.2;
    /**
     * Factor of the paddling speed of a funboard, 1 for the shortboard, without unit (REQ-11; added by the calendar
     * run, PROPOSED).
     */
    public static final double GEAR_FUNBOARD_PADDLE = 1.18;
    /**
     * Factor of the effort of a duck dive with a funboard, 1 for the shortboard, without unit (REQ-11; added by the
     * calendar run, PROPOSED).
     */
    public static final double GEAR_FUNBOARD_DIVE = 1.5;
    /**
     * Factor of the paddling speed of an egg, 1 for the shortboard, without unit (REQ-11; added by the calendar run,
     * PROPOSED).
     */
    public static final double GEAR_EGG_PADDLE = 1.15;
    /**
     * Factor of the effort of a duck dive with an egg, 1 for the shortboard, without unit (REQ-11; added by the
     * calendar run, PROPOSED).
     */
    public static final double GEAR_EGG_DIVE = 1.4;
    /**
     * Factor of the paddling speed of a longboard, 1 for the shortboard, without unit (REQ-11; added by the calendar
     * run, PROPOSED).
     */
    public static final double GEAR_LONGBOARD_PADDLE = 1.3;
    /**
     * Factor of the effort of a duck dive with a longboard, 1 for the shortboard, without unit (REQ-11; added by the
     * calendar run, PROPOSED).
     */
    public static final double GEAR_LONGBOARD_DIVE = 2.0;
    /**
     * Factor of the paddling speed of a gun, 1 for the shortboard, without unit (REQ-11; added by the calendar run,
     * PROPOSED).
     */
    public static final double GEAR_GUN_PADDLE = 1.12;
    /**
     * Factor of the effort of a duck dive with a gun, 1 for the shortboard, without unit (REQ-11; added by the calendar
     * run, PROPOSED).
     */
    public static final double GEAR_GUN_DIVE = 1.25;
    /**
     * Factor of the paddling speed of a soft top, 1 for the shortboard, without unit (REQ-11; added by the calendar
     * run, PROPOSED).
     */
    public static final double GEAR_SOFT_TOP_PADDLE = 1.22;
    /**
     * Factor of the effort of a duck dive with a soft top, 1 for the shortboard, without unit (REQ-11; added by the
     * calendar run, PROPOSED).
     */
    public static final double GEAR_SOFT_TOP_DIVE = 1.8;
    /**
     * Factor of the paddling speed of a retro, 1 for the shortboard, without unit (REQ-11; added by the calendar run,
     * PROPOSED).
     */
    public static final double GEAR_RETRO_PADDLE = 1.06;
    /**
     * Factor of the effort of a duck dive with a retro, 1 for the shortboard, without unit (REQ-11; added by the
     * calendar run, PROPOSED).
     */
    public static final double GEAR_RETRO_DIVE = 1.15;
    /**
     * Time of the cursor of a timed action from its start to its end at difficulty 0, in seconds (REQ-16; added by the
     * paddle-out run, PROPOSED).
     */
    public static final double TIMED_SECONDS_EASY = 2.0;
    /**
     * Time of the cursor of a timed action from its start to its end at difficulty 1, in seconds (REQ-16; added by the
     * paddle-out run, PROPOSED).
     */
    public static final double TIMED_SECONDS_HARD = 1.0;
    /**
     * Best moment of a timed action on its gauge, from 0 to 1 (REQ-16; added by the paddle-out run, PROPOSED). Late, so
     * the player sees the cursor come, with room after it for the widest window.
     */
    public static final double TIMED_BEST = 0.75;
    /**
     * Width of the window of a timed action at difficulty 0, in seconds, half on each side of the best moment (REQ-16;
     * added by the paddle-out run, PROPOSED).
     */
    public static final double TIMED_WINDOW_EASY = 0.7;
    /**
     * Width of the window of a timed action at difficulty 1, in seconds (REQ-16; added by the paddle-out run,
     * PROPOSED). Still seven steps of the loop on each side.
     */
    public static final double TIMED_WINDOW_HARD = 0.24;
    /**
     * Quality of a press at the edge of the window, 1 being the best moment, without unit (REQ-16; added by the
     * paddle-out run, PROPOSED).
     */
    public static final double TIMED_QUALITY_EDGE = 0.1;

    /**
     * Height of a broken wave that hits the hardest, in meters (REQ-13; added by the paddle-out run, PROPOSED). A
     * higher one is no worse.
     */
    public static final double PASS_HEIGHT_FULL = 2.5;
    /**
     * Power of a broken wave that makes its pass the hardest, in kilowatts per meter (REQ-13; added by the paddle-out
     * run, PROPOSED). About a wave of 2.5 meters and 11 seconds.
     */
    public static final double PASS_POWER_FULL = 35.0;
    /**
     * Part of the power in the difficulty of a wave, the rest being its height, without unit (REQ-13; added by the
     * paddle-out run, PROPOSED).
     */
    public static final double PASS_POWER_PART = 0.5;
    /** Difficulty added by an empty tank of energy, without unit (REQ-13; added by the paddle-out run, PROPOSED). */
    public static final double PASS_FATIGUE = 0.25;
    /**
     * Height of a broken wave from which a rested surfer cannot dive, in meters (REQ-13; added by the paddle-out run,
     * PROPOSED). Over most waves of a mid-size day, under the sets of a big one.
     */
    public static final double PASS_DIVE_HEIGHT = 2.0;
    /**
     * Height of a broken wave from which a surfer near exhaustion cannot dive, in meters (REQ-13; added by the
     * paddle-out run, PROPOSED).
     */
    public static final double PASS_DIVE_HEIGHT_TIRED = 1.4;
    /**
     * Time under the wave in a duck dive, from its front, in seconds (REQ-13; added by the paddle-out run, PROPOSED).
     */
    public static final double PASS_DIVE_SECONDS = 0.8;
    /**
     * Time lost once the board is thrown away, from the front of the wave, in seconds (REQ-13; added by the paddle-out
     * run, PROPOSED). Under the tumble in such a wave.
     */
    public static final double PASS_BAIL_SECONDS = 2.0;
    /**
     * Speed the surfer drifts toward the shore at without its board, in meters per second (REQ-13; added by the
     * paddle-out run, PROPOSED). Under the speed of the foam.
     */
    public static final double PASS_BAIL_DRIFT = 3.0;
    /**
     * Time a tumble lasts in the smallest wave, in seconds (REQ-13; set by the pace batch of the paddle-out run from
     * measures, PROPOSED).
     */
    public static final double PASS_TUMBLE_SECONDS_MIN = 1.5;
    /**
     * Time a tumble lasts in a wave of {@link #PASS_HEIGHT_FULL}, in seconds (REQ-13; set by the pace batch of the
     * paddle-out run from measures, PROPOSED). The surfer goes with the front, so the ground lost grows with it: 15
     * meters on a day of 1 to 2 meters, 26 on a big one. With 10 seconds, a third of the average players never got out
     * on a big day.
     */
    public static final double PASS_TUMBLE_SECONDS_MAX = 7.0;
    /**
     * Time ahead the meeting with a front is looked for, in seconds (REQ-13; added by the paddle-out run, PROPOSED).
     * Over the time a gauge takes to its best moment.
     */
    public static final double PASS_LOOK_SECONDS = 2.5;
    /**
     * Time ahead the waves that come to a place are looked for, in seconds as played (REQ-13; added by the paddle-out
     * run, PROPOSED). Over the longest period.
     */
    public static final double PASS_AHEAD_SECONDS = 30.0;

    /**
     * Rate of the presses that gives the full sprint, in presses per second (REQ-16; added by the paddle-out run,
     * PROPOSED). Within reach of one thumb, for a short time.
     */
    public static final double SPRINT_RATE = 5.0;
    /**
     * Time over which the presses are counted, in seconds (REQ-16; added by the paddle-out run, PROPOSED). The sprint
     * fades in this time.
     */
    public static final double SPRINT_MEMORY_SECONDS = 1.0;
    /**
     * Paddling speed of the full sprint over the normal one, without unit (REQ-16; set by the pace batch of the
     * paddle-out run from measures, PROPOSED). On a day of 1.5 to 2 meters, sprinting all the way takes 32 seconds
     * instead of 57.
     */
    public static final double SPRINT_FACTOR = 2.0;

    /** Size of the tank of energy, the endurance, in points (REQ-17; added by the paddle-out run, PROPOSED). */
    public static final double ENERGY_TANK = 100.0;
    /** Part of the tank full at the start, the form, from 0 to 1 (REQ-17; added by the paddle-out run, PROPOSED). */
    public static final double ENERGY_FORM = 1.0;
    /**
     * Energy of the paddling at a full move, in points per second (REQ-17; set by the pace batch of the paddle-out run
     * from measures, PROPOSED). The way out of a day of 1 to 2 meters without a wave takes about an eighth of the tank.
     */
    public static final double ENERGY_PADDLE = 0.3;
    /**
     * Part added to the energy of the paddling by an opposite current as fast as the surfer, without unit (REQ-17;
     * added by the paddle-out run, PROPOSED).
     */
    public static final double ENERGY_CURRENT = 1.5;
    /**
     * Energy of a press of the sprint, in points (REQ-17; set by the pace batch of the paddle-out run from measures,
     * PROPOSED). The full sprint takes six times the energy of the paddling: all the way out of a day of 1.5 to 2
     * meters, it leaves 41 points instead of 63.
     */
    public static final double ENERGY_SPRINT = 0.3;
    /**
     * Energy back while floating, in points per second (REQ-17; set by the pace batch of the paddle-out run, PROPOSED).
     * As much as the paddling takes, so that waiting for a lull does not pay more than the way.
     */
    public static final double ENERGY_FLOAT = 0.3;
    /** Energy back while standing on the feet, in points per second (REQ-17; added by the paddle-out run, PROPOSED). */
    public static final double ENERGY_STAND = 3.0;
    /** Energy of a tumble in the smallest wave, in points (REQ-17; set by the paddle-out run, PROPOSED). */
    public static final double ENERGY_TUMBLE_MIN = 2.0;
    /**
     * Energy of a tumble in a wave of {@link #PASS_HEIGHT_FULL}, in points (REQ-17; added by the paddle-out run,
     * PROPOSED). Three empty the tank.
     */
    public static final double ENERGY_TUMBLE_MAX = 35.0;
    /**
     * Power of the strength of a wave that its tumble costs between {@link #ENERGY_TUMBLE_MIN} and
     * {@link #ENERGY_TUMBLE_MAX}, without unit (REQ-17; set by the first session batch of the paddle-out run from
     * measures, PROPOSED). Over 1 the small waves forgive: 4 points at 1 meter, 9 at 1.5, 19 at 2, all at 2.5.
     */
    public static final double ENERGY_TUMBLE_POWER = 3.0;
    /**
     * Energy of the best duck dive over the one of a tumble in the same wave, without unit (REQ-17; added by the
     * paddle-out run, PROPOSED).
     */
    public static final double ENERGY_DIVE_BEST = 0.1;
    /**
     * Energy of the poorest duck dive over the one of a tumble in the same wave, without unit (REQ-17; added by the
     * paddle-out run, PROPOSED).
     */
    public static final double ENERGY_DIVE_POOR = 0.4;
    /**
     * Energy of a thrown board over the one of a tumble in the same wave, without unit (REQ-17; added by the paddle-out
     * run, PROPOSED).
     */
    public static final double ENERGY_BAIL = 0.5;
    /**
     * Part of the tank from which an exhausted surfer is no more so, from 0 to 1 (REQ-17; added by the paddle-out run,
     * PROPOSED).
     */
    public static final double ENERGY_BACK = 0.25;
    /**
     * Paddling speed of an exhausted surfer over the normal one, without unit (REQ-17; added by the paddle-out run,
     * PROPOSED). Slower than the strongest rip, that takes it out.
     */
    public static final double ENERGY_EXHAUSTED_SPEED = 0.6;

    /** Volume of all the sounds, from 0 to 1 (REQ-02; added by the polish run, PROPOSED). */
    public static final double SOUND_MASTER = 0.8;
    /**
     * Volume of the sea at its loudest, on the board with waves of {@link #SOUND_SEA_HEIGHT}, from 0 to 1 (REQ-02;
     * added by the polish run, PROPOSED). It never stops: well under all the others.
     */
    public static final double SOUND_SEA = 0.5;
    /** Breaking height from which the sea is at its loudest, in meters (REQ-02; added by the polish run, PROPOSED). */
    public static final double SOUND_SEA_HEIGHT = 2.5;
    /** Part of the volume of the sea left without waves, from 0 to 1 (REQ-02; added by the polish run, PROPOSED). */
    public static final double SOUND_SEA_CALM = 0.5;
    /**
     * Part of the volume of the sea heard from the sand, from 0 to 1, 1 being on the board (REQ-02; added by the polish
     * run, PROPOSED).
     */
    public static final double SOUND_SEA_ASHORE = 0.7;
    /** Time the volume of the sea takes to change, in seconds (REQ-02; added by the polish run, PROPOSED). */
    public static final double SOUND_SEA_SECONDS = 2.0;
    /**
     * Volume of a wave that breaks at the place of the player, from 0 to 1 (REQ-02; added by the polish run, PROPOSED).
     */
    public static final double SOUND_WAVES = 1.0;
    /**
     * Part of that volume for the lowest wave of each of the three sizes, from 0 to 1 (REQ-02; added by the polish run,
     * PROPOSED). It makes up for the 3 dB from a file to the next, so that the volume grows with the height without a
     * jump.
     */
    public static final double SOUND_WAVE_LOW = 0.7;
    /**
     * Breaking height from which a wave has the medium sound, in meters (REQ-02; added by the polish run, PROPOSED).
     */
    public static final double SOUND_WAVE_MEDIUM = 1.0;
    /** Breaking height from which a wave has the large sound, in meters (REQ-02; added by the polish run, PROPOSED). */
    public static final double SOUND_WAVE_LARGE = 2.0;
    /** Breaking height of the loudest wave, in meters (REQ-02; added by the polish run, PROPOSED). */
    public static final double SOUND_WAVE_FULL = 3.5;
    /**
     * Width of the broken part from which a wave is heard, in meters (REQ-02; added by the polish run, PROPOSED). A few
     * meters of foam at the edge of a shoal are not a wave.
     */
    public static final double SOUND_WAVE_WIDTH = 40.0;
    /**
     * Time after it breaks, or reaches the sand, within which a wave can start to be heard, in seconds (REQ-02; added
     * by the polish run, PROPOSED).
     */
    public static final double SOUND_WAVE_START = 0.5;
    /**
     * Distance beyond the sides of the wide view within which a wave is heard, in meters (REQ-02; added by the polish
     * run, PROPOSED).
     */
    public static final double SOUND_WAVE_MARGIN = 40.0;
    /**
     * Number of breaking waves heard at once: the closest and the highest win (REQ-02; added by the polish run,
     * PROPOSED).
     */
    public static final int SOUND_WAVE_VOICES = 3;
    /** Volume of the swash, from 0 to 1 (REQ-02; added by the polish run, PROPOSED). */
    public static final double SOUND_SWASH = 0.7;
    /** Distance within which a wave is at its full volume, in meters (REQ-02; added by the polish run, PROPOSED). */
    public static final double SOUND_NEAR = 30.0;
    /**
     * Distance from which a wave is not heard, in meters (REQ-02; added by the polish run, PROPOSED). The far corners
     * of the wide view are 400 meters away. A wave there is faint, and mostly on its side.
     */
    public static final double SOUND_FAR = 450.0;
    /** Volume of the board, and of what a wave does, from 0 to 1 (REQ-02; added by the polish run, PROPOSED). */
    public static final double SOUND_SURFER = 0.7;
    /**
     * Volume of the strokes, from 0 to 1 (REQ-02; added by the polish run, PROPOSED). Each one is longer than the time
     * to the next: low, so that they do not make a noise of their own.
     */
    public static final double SOUND_STROKES = 0.4;
    /**
     * Volume of the steps, on the sand and in the water, from 0 to 1 (REQ-02; added by the polish run, PROPOSED). They
     * come often: lower than the board.
     */
    public static final double SOUND_STEPS = 0.6;
    /**
     * Largest change of the pitch from a wave, a step or a stroke to the next, as a part of it (REQ-02; added by the
     * polish run, PROPOSED).
     */
    public static final double SOUND_PITCH = 0.06;
    /**
     * Time from a step to the next at full speed, in seconds (REQ-02; added by the polish run, PROPOSED). Half the
     * cycle of the walk in {@code sprites/surfer.json}.
     */
    public static final double SOUND_STEP_SECONDS = 0.24;
    /**
     * Time from a stroke to the next without any sprint, in seconds (REQ-02; set by the pace batch of the paddle-out
     * run, PROPOSED). Half the cycle of the paddle in {@code sprites/surfer.json}: a stroke takes the player two meters
     * further.
     */
    public static final double SOUND_STROKE_SECONDS = 0.6;

    // The interface of the paddle-out and its sounds, a block of the paddle-out run.

    /**
     * Space between the interface and the edges of the frame, in pixels (REQ-13; added by the paddle-out run,
     * PROPOSED).
     */
    public static final int HUD_MARGIN = 16;
    /** Width of the bar of the energy, in pixels (REQ-17; added by the paddle-out run, PROPOSED). */
    public static final int HUD_ENERGY_WIDTH = 200;
    /**
     * Part of the tank under which the bar of the energy warns, from 0 to 1 (REQ-17; added by the paddle-out run,
     * PROPOSED). Over {@link #ENERGY_BACK}, so that a surfer that just came back from exhaustion is still warned.
     */
    public static final double HUD_ENERGY_LOW = 0.3;
    /**
     * Time the bar of the energy flashes after a wave, with what it cost, in seconds (REQ-17; added by the paddle-out
     * run, PROPOSED).
     */
    public static final double HUD_FLASH_SECONDS = 1.0;
    /** Time of a flash, lit then not, in seconds (REQ-17; added by the paddle-out run, PROPOSED). */
    public static final double HUD_BLINK_SECONDS = 0.25;
    /** Width of the bar of a timed action, in pixels (REQ-16; added by the paddle-out run, PROPOSED). */
    public static final int HUD_GAUGE_WIDTH = 336;
    /**
     * Space between the middle of the surfer and the gauge under it, in pixels (REQ-16; added by the paddle-out run,
     * PROPOSED). The surfer is 96 pixels tall in the water.
     */
    public static final int HUD_GAUGE_AWAY = 60;
    /** Time the result of a timed action stays, in seconds (REQ-16; added by the paddle-out run, PROPOSED). */
    public static final double HUD_RESULT_SECONDS = 1.2;
    /**
     * Quality from which a press is said good, early or late under it, from 0 to 1 (REQ-16; added by the paddle-out
     * run, PROPOSED).
     */
    public static final double HUD_GOOD = 0.55;
    /**
     * Width of a hint, in pixels (REQ-13; added by the paddle-out run, PROPOSED). At the bottom of the frame it leaves
     * the buttons of the touch screen free.
     */
    public static final int HUD_HINT_WIDTH = 608;
    /**
     * Row of the player in the frame above which a hint goes to the bottom, in pixels (REQ-13; added by the paddle-out
     * run, PROPOSED). Near the outer limit the player is at the top of the view.
     */
    public static final double HUD_HINT_CLEAR = 200.0;
    /**
     * Time a hint stays, in seconds (REQ-13; added by the paddle-out run, PROPOSED). With {@link #HUD_HINT_AHEAD}, that
     * of the first wave is still there at the best moment of its gauge.
     */
    public static final double HUD_HINT_SECONDS = 8.0;
    /**
     * Time before the first broken wave reaches the surfer from which its hint shows, in seconds (REQ-13; added by the
     * paddle-out run, PROPOSED). The gauge alone leaves no time to read.
     */
    public static final double HUD_HINT_AHEAD = 5.0;
    /** Side of a button of the touch screen, in pixels (REQ-16; added by the paddle-out run, PROPOSED). */
    public static final int HUD_BUTTON = 136;
    /**
     * Space between the buttons of the touch screen, and around them, in pixels (REQ-16; added by the paddle-out run,
     * PROPOSED). A finger in the half of it beside a button presses it too.
     */
    public static final int HUD_BUTTON_GAP = 24;
    /**
     * Time a surfer that dives stays under water once the front of the wave is there, in seconds (REQ-13; added by the
     * paddle-out run, PROPOSED). The end of {@link #PASS_DIVE_SECONDS} is left to come up.
     */
    public static final double VIEW_DIVE_UNDER = 0.35;
    /** Volume of a dive, from 0 to 1 (REQ-02; added by the paddle-out run, PROPOSED). */
    public static final double SOUND_DIVE = 0.7;
    /** Volume of a tumble, from 0 to 1 (REQ-02; added by the paddle-out run, PROPOSED). */
    public static final double SOUND_TUMBLE = 0.7;
    /**
     * Volume of the result of a timed action, from 0 to 1 (REQ-02; added by the paddle-out run, PROPOSED). Heard over
     * the wave that breaks.
     */
    public static final double SOUND_TICKS = 0.8;

    /** Last day ahead of a forecast said very reliable (REQ-10; added by the calendar run, PROPOSED). */
    public static final int SCREEN_SURE_DAYS = 3;
    /**
     * Last day ahead of a forecast said fairly reliable, a trend after it (REQ-10; added by the calendar run,
     * PROPOSED).
     */
    public static final int SCREEN_FAIR_DAYS = 7;
    /** Pips of the best rating (REQ-10; added by the calendar run, PROPOSED). */
    public static final int SCREEN_PIPS = 5;
    /**
     * Opacity of the picture of a piece of gear not owned and of the icons of a slot past, from 0 to 1 (REQ-11; added
     * by the calendar run, PROPOSED).
     */
    public static final double SCREEN_FAINT = 0.4;
    /**
     * Opacity of the shade over the beach behind the preparation and behind a question, from 0 to 1 (REQ-03; added by
     * the calendar run, PROPOSED).
     */
    public static final double SCREEN_SHADE = 0.6;
    /**
     * Time the picture takes to go dark between the screens and the beach, and as much to come back, in seconds
     * (REQ-03; added by the calendar run, PROPOSED).
     */
    public static final double SCREEN_FADE_SECONDS = 0.35;
    /**
     * Volume of the beach behind the screens, 1 being the one of a session, from 0 to 1 (REQ-02; added by the calendar
     * run, PROPOSED).
     */
    public static final double SCREEN_SOUND = 0.4;
    /**
     * Shortest time an exhausted surfer has to come back to the sand before the session ends, in seconds (REQ-17; added
     * by the calendar run, PROPOSED).
     */
    public static final double SCREEN_TIRED_SECONDS = 30.0;
    /**
     * Time the line that says why a session ends stays, in seconds (REQ-17; added by the calendar run, PROPOSED).
     */
    public static final double SCREEN_END_SECONDS = 3.0;
    /**
     * Side of the button that ends the session, in pixels (REQ-17; added by the calendar run, PROPOSED).
     */
    public static final int SCREEN_LEAVE_BUTTON = 72;

    /**
     * How far the shoreline is cut back toward the land in the middle of the bay of a channel whose pull is whole, in
     * meters (REQ-09; added by the shore run, PROPOSED). The pull is what makes the rip strong: {@link Bank#pull()}.
     */
    public static final double SHORE_BAY = 26.0;
    /**
     * Half width of a bay alongshore, as a part of a unit (REQ-09; added by the shore run, PROPOSED). Wider than its
     * channel, and up to the middle of the shoal at most.
     */
    public static final double SHORE_BAY_WIDTH = 0.36;
    /**
     * How far the shoreline comes out toward the ocean in front of a well-formed shoal, in meters (REQ-09; added by the
     * shore run, PROPOSED).
     */
    public static final double SHORE_HORN = 9.0;
    /**
     * Distance behind the shoreline where the top of the beach is straight again, in meters (REQ-09; added by the shore
     * run, PROPOSED): the higher the tide, the less curved its edge. More than the reach of the highest tide.
     */
    public static final double SHORE_BACK = 150.0;
    /**
     * Part of the curve of the shoreline that the open bed beyond the bar keeps, from 0 to 1 (REQ-09; added by the
     * shore run, PROPOSED).
     */
    public static final double SHORE_OUTER = 0.8;
    /**
     * Part of the trough a well-formed shoal fills behind it, from 0 to 1 (REQ-09; added by the shore run, PROPOSED):
     * the trough deepens from there to the channel.
     */
    public static final double SHORE_TROUGH_FILL = 0.4;
    /**
     * Longest way over which the bed goes from a slope to the next one, at the foot of the beach and at the crest of
     * the bar, in meters (REQ-09; added by the shore run, PROPOSED): no edge in the sand.
     */
    public static final double SHORE_ROUND = 24.0;
    /** Longest irregularity of the shoreline, in meters (REQ-09; added by the shore run, PROPOSED). */
    public static final double SHORE_WANDER = 10.0;
    /**
     * Longest irregularity of the bar and of the open bed beyond it, in meters (REQ-09; added by the shore run,
     * PROPOSED).
     */
    public static final double SHORE_WANDER_OUTER = 20.0;
    /** Turns of an irregularity in a unit (REQ-09; added by the shore run, PROPOSED). */
    public static final int SHORE_WANDER_TURNS = 5;
    /** Part of an irregularity left the next day, from 0 to 1 (REQ-09; added by the shore run, PROPOSED). */
    public static final double SHORE_WANDER_LEFT = 0.9;
    /**
     * Part of the curve of the shoreline that the foot of the dune follows in the drawing, from 0 to 1 (REQ-12; added
     * by the shore run, PROPOSED).
     */
    public static final double VIEW_DUNE_FOLLOW = 0.4;
    /** Depth of the water under the splash at most, in meters (REQ-12; added by the shore run, PROPOSED). */
    public static final double VIEW_SPLASH = 0.5;
    /**
     * Half width of the passage from the shallow water to the deep one, in pixels of the view from the sand (REQ-12;
     * added by the shore run, PROPOSED).
     */
    public static final double VIEW_LIMIT_DEEP = 14.0;
    /**
     * Half width of the passage from the splash to the shallow water, in pixels of the view from the sand (REQ-12;
     * added by the shore run, PROPOSED).
     */
    public static final double VIEW_LIMIT_SPLASH = 7.0;
    /**
     * Half width of the passage from the wet sand to the dry one, in pixels of the view from the sand (REQ-12; added by
     * the shore run, PROPOSED).
     */
    public static final double VIEW_LIMIT_WET = 6.0;
    /**
     * Change of the depth across half a passage at most, in meters (REQ-12; added by the shore run, PROPOSED): a cell
     * whose depths are farther than that from a limit is not painted.
     */
    public static final double VIEW_LIMIT_NEAR = 0.6;

    /**
     * Private constructor.
     */
    private Tuning()
    {
        throw new UnsupportedOperationException();
    }
}
