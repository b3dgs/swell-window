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
