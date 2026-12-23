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
package com.b3dgs.swellwindow.forecast;

import java.util.List;

import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Randomness.Use;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * The errors of a forecast. An error is a sum of independent draws of the normal law, one for each day left before the
 * target: each new day takes one away, so the forecasts of a target come closer to its true value, and the last draw is
 * the smallest. The draw of a day has the variance the spread gains with this day of lead. Each draw has its own
 * stream, from the seed, the error, the target and the day of lead, so it never depends on the order of the questions.
 */
enum ForecastError
{
    /** Arrival of the swell, in hours. */
    ARRIVAL(0, Tuning.FORECAST_ARRIVAL_DAYS, Tuning.FORECAST_ARRIVAL),
    /** Logarithm of the swell height. */
    HEIGHT(1, Tuning.FORECAST_DAYS, Tuning.FORECAST_HEIGHT),
    /** Logarithm of the swell period. */
    PERIOD(2, Tuning.FORECAST_DAYS, Tuning.FORECAST_PERIOD),
    /** Direction of the swell, in degrees. */
    DIRECTION(3, Tuning.FORECAST_DAYS, Tuning.FORECAST_DIRECTION),
    /** Timing of the wind, in hours. */
    WIND_TIME(4, Tuning.FORECAST_WIND_DAYS, Tuning.FORECAST_WIND_TIME),
    /** Alongshore part of the wind, in knots. */
    WIND_ALONG(5, Tuning.FORECAST_DAYS, Tuning.FORECAST_WIND),
    /** Onshore part of the wind, in knots. */
    WIND_ONSHORE(6, Tuning.FORECAST_DAYS, Tuning.FORECAST_WIND),
    /** Water temperature, in degrees Celsius. */
    WATER(7, Tuning.FORECAST_DAYS, Tuning.FORECAST_WATER),
    /** Air temperature, in degrees Celsius. */
    AIR(8, Tuning.FORECAST_DAYS, Tuning.FORECAST_AIR);

    /** Most errors there can be, for their streams. */
    private static final long ERRORS = 32L;
    /** Most days of lead there can be, for their streams. */
    private static final long LEADS = 64L;

    /** Number that tells the error from the others, which never changes: it would change every forecast. */
    private final long key;
    /** Leads the spread is given at, in days. */
    private final List<Double> days;
    /** Spread at each of these leads. */
    private final List<Double> spreads;

    /**
     * Create an error.
     * 
     * @param key The number that tells the error from the others.
     * @param days The leads the spread is given at, in days, growing from 0.
     * @param spreads The spread at each of these leads, never falling.
     */
    ForecastError(long key, List<Double> days, List<Double> spreads)
    {
        this.key = key;
        this.days = days;
        this.spreads = spreads;
    }

    /**
     * Get the spread of the error.
     * 
     * @param lead The lead, in days.
     * @return The standard deviation, the last one given beyond the last lead given.
     */
    double spread(int lead)
    {
        double spread = 0.0;
        for (int i = 1; i < days.size(); i++)
        {
            final double from = days.get(i - 1).doubleValue();
            final double part = Curve.clamp((lead - from) / (days.get(i).doubleValue() - from), 0.0, 1.0);
            spread += part * (spreads.get(i).doubleValue() - spreads.get(i - 1).doubleValue());
        }
        return spread;
    }

    /**
     * Get the error of the forecast of a slot.
     * 
     * @param seed The seed of the game.
     * @param day The day index of the target, from 0.
     * @param slot The slot of the target.
     * @param lead The lead, in days.
     * @return The error, 0 without lead.
     */
    double draw(long seed, int day, Slot slot, int lead)
    {
        final long target = (long) day * Slot.values().length + slot.ordinal();
        double error = 0.0;
        for (int left = 1; left <= lead; left++)
        {
            final double before = spread(left - 1);
            final double after = spread(left);
            final long index = (target * LEADS + left) * ERRORS + key;
            error += StrictMath.sqrt(after * after - before * before)
                     * Randomness.normal(Randomness.stream(seed, Use.FORECAST, index));
        }
        return error;
    }
}
