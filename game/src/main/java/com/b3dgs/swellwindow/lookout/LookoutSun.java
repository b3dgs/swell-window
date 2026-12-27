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

import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Curve;

/**
 * Where the sun is for who looks at the ocean, to the west: behind the eye in the morning, on the left at midday, then
 * down on the sea in the evening, to the left in winter and to the right in summer. Its way in the sky is the one of
 * the day of the year at the latitude of the coast. It rises and sets at the hours the light of the game has, all the
 * year.
 */
public final class LookoutSun
{
    /** A quarter of a turn, in degrees. */
    private static final double QUARTER = 90.0;
    /** Way from the west over which the sun is not before the eye any more, in degrees. */
    private static final double SIDE = 85.0;
    /** Height under which the sun is gone, in degrees. */
    private static final double GONE = -1.5;
    /** Height from which it lights the water in full, in degrees. */
    private static final double FULL = 1.5;

    /** The height over the horizon, in degrees. */
    private double altitude;
    /** The way to the right of the west, in degrees. */
    private double away;

    /**
     * Create the sun of the first midnight.
     */
    public LookoutSun()
    {
        super();
        set(0.0);
    }

    /**
     * Go to a time.
     * 
     * @param date The time of the {@link Calendar}, in seconds.
     */
    public void set(double date)
    {
        final double day = Calendar.dayOfYear(Calendar.day(date)) - LookoutTuning.EQUINOX;
        final double tilt = Math.toRadians(LookoutTuning.TILT)
                            * StrictMath.sin(2.0 * Math.PI * day / Calendar.DAYS_PER_YEAR);
        final double latitude = Math.toRadians(LookoutTuning.LATITUDE);
        final double hour = Calendar.timeOfDay(date) / Calendar.SECONDS_PER_HOUR;
        final double half = (LookoutTuning.SUNSET - LookoutTuning.SUNRISE) / 2.0;
        final double noon = LookoutTuning.SUNRISE + half;
        // the turn of the sun at which it sets that day, at the hour it does in the game
        final double sets = StrictMath.acos(-StrictMath.tan(latitude) * StrictMath.tan(tilt));
        final double turn = Curve.clamp((hour - noon) / half * sets, -Math.PI, Math.PI);
        altitude = Math.toDegrees(StrictMath.asin(StrictMath.sin(latitude) * StrictMath.sin(tilt)
                                                  + StrictMath.cos(latitude)
                                                    * StrictMath.cos(tilt)
                                                    * StrictMath.cos(turn)));
        final double fromSouth = StrictMath.atan2(StrictMath.sin(turn),
                                                  StrictMath.cos(turn) * StrictMath.sin(latitude)
                                                                        - StrictMath.tan(tilt)
                                                                          * StrictMath.cos(latitude));
        away = Math.toDegrees(fromSouth) - QUARTER;
    }

    /**
     * Get the height over the horizon.
     * 
     * @return The angle, in degrees, negative once it has set.
     */
    public double getAltitude()
    {
        return altitude;
    }

    /**
     * Get the way from the middle of the picture, the west.
     * 
     * @return The angle, in degrees, positive to the right, the north.
     */
    public double getAway()
    {
        return away;
    }

    /**
     * Get the column of the sun and of its light on the water.
     * 
     * @return The column, in pixels of the picture, far out of it when the sun is behind the eye.
     */
    double getColumn()
    {
        final double column;
        if (Math.abs(away) < SIDE)
        {
            column = LookoutTuning.WIDTH / 2.0 + LookoutTuning.FOCAL * StrictMath.tan(Math.toRadians(away));
        }
        else
        {
            column = -LookoutTuning.EYE_FAR;
        }
        return column;
    }

    /**
     * Get the row of the sun.
     * 
     * @return The row, in pixels of the picture.
     */
    double getRow()
    {
        return LookoutTuning.HORIZON - LookoutTuning.FOCAL * StrictMath.tan(Math.toRadians(altitude));
    }

    /**
     * Get how much light it gives to the water.
     * 
     * @return The part, 0 once it has set, 1 as soon as it is whole over the horizon.
     */
    double getLight()
    {
        return Curve.clamp((altitude - GONE) / (FULL - GONE), 0.0, 1.0);
    }
}
