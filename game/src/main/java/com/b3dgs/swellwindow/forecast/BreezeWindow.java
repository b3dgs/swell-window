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

import java.util.Optional;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Randomness.Use;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * The hours between which the sea breeze of a day is forecast to start. The true start is always between them, and
 * never told: even on the day it is not certain. The window closes on it as the day comes.
 * 
 * @param earliest The earliest time, in seconds.
 * @param latest The latest time, in seconds.
 */
public record BreezeWindow(double earliest, double latest)
{
    /**
     * Get the forecast of the sea breeze of a day.
     * 
     * @param seed The seed of the game.
     * @param weather The weather of the game.
     * @param today The day index the forecast is made on, from 0.
     * @param day The day index of the target, {@link Tuning#FORECAST_HORIZON} days later at most.
     * @return The window, or empty for a day without sea breeze.
     * @throws IllegalArgumentException If the first day is negative, or the target before it or beyond the horizon.
     */
    public static Optional<BreezeWindow> of(long seed, Weather weather, int today, int day)
    {
        final double lead = Forecast.lead(today, day);
        final double hours = Values.lerp(Tuning.FORECAST_BREEZE_MIN,
                                         Tuning.FORECAST_BREEZE_MAX,
                                         lead / Tuning.FORECAST_HORIZON);
        final RandomSource random = Randomness.stream(seed, Use.BREEZE_WINDOW, day);
        final double before = Values.lerp(Tuning.FORECAST_BREEZE_EDGE,
                                          1.0 - Tuning.FORECAST_BREEZE_EDGE,
                                          random.nextDouble());
        final double duration = hours * Calendar.SECONDS_PER_HOUR;
        return weather.seaBreeze(day)
                      .map(breeze -> new BreezeWindow(breeze.start() - before * duration,
                                                      breeze.start() + (1.0 - before) * duration));
    }
}
