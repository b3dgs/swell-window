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
     * Private constructor.
     */
    private Tuning()
    {
        throw new UnsupportedOperationException();
    }
}
