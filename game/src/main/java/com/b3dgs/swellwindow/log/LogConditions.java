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
package com.b3dgs.swellwindow.log;

import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.forecast.Forecast;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * The conditions of a session in the log: those the calendar showed for its slot on the day.
 * 
 * @param height The height of the swell, in meters.
 * @param period The period of the swell, in seconds.
 * @param wind The speed of the wind, in knots.
 * @param side The side of the wind.
 * @param tide The height of the tide over its lowest level, in meters.
 * @param rising <code>true</code> if the tide rose.
 * @param water The temperature of the water, in degrees Celsius.
 */
public record LogConditions(double height,
                            double period,
                            double wind,
                            WaveMath.WindSide side,
                            double tide,
                            boolean rising,
                            double water)
{
    /**
     * Create conditions.
     * 
     * @throws IllegalArgumentException If a number is not finite, or the height, the period or the wind negative.
     */
    public LogConditions
    {
        Check.positive(height, "height");
        Check.positive(period, "period");
        Check.positive(wind, "wind");
        Check.finite(tide, "tide");
        Check.finite(water, "water");
    }

    /**
     * Get the conditions of a slot.
     * 
     * @param forecast The forecast of the slot, made on its day.
     * @return The conditions.
     */
    public static LogConditions of(Forecast forecast)
    {
        final double middle = Weather.middle(forecast.day(), forecast.slot());
        return new LogConditions(forecast.swell().height(),
                                 forecast.swell().period(),
                                 forecast.wind().speed(),
                                 forecast.wind().side(),
                                 Tide.height(Tide.level(middle)),
                                 Tide.isRising(middle),
                                 forecast.water());
    }

    /**
     * Get the class of the wind.
     * 
     * @return The strength.
     */
    public WaveMath.WindStrength strength()
    {
        return WaveMath.WindStrength.of(wind);
    }
}
