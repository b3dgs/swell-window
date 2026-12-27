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

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.SwellEvent;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.WaveFace;
import com.b3dgs.swellwindow.weather.Weather;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * The forecast of a slot, made some days before. Each value is the true one with an error that grows with the lead, and
 * the forecast made on the day gives the true conditions. Two exceptions: the tide is always exact, and the start of
 * the sea breeze never certain ({@link BreezeWindow}). The sandbanks are not forecast, and nothing here depends on
 * them: a bad wind means a bad session almost for sure, but a good forecast does not promise good waves.
 * 
 * @param day The day index of the target, from 0.
 * @param slot The slot of the target.
 * @param lead The days between the forecast and the target.
 * @param swell The primary swell.
 * @param wind The local wind.
 * @param air The air temperature, in degrees Celsius.
 * @param water The water temperature, in degrees Celsius.
 * @param tides The high and low waters of the day, exact.
 * @param coefficient The coefficient of the tide in the middle of the slot, exact.
 * @param rating The rating of the values above, from 0 to 1.
 */
public record Forecast(int day,
                       Slot slot,
                       int lead,
                       Swell swell,
                       Wind wind,
                       double air,
                       double water,
                       List<Tide.Water> tides,
                       double coefficient,
                       double rating)
{
    /**
     * Get the forecast of a slot.
     * 
     * @param seed The seed of the game.
     * @param weather The weather of the game.
     * @param today The day index the forecast is made on, from 0.
     * @param day The day index of the target, {@link Tuning#FORECAST_HORIZON} days later at most.
     * @param slot The slot of the target.
     * @return The forecast, the same whatever was asked before.
     * @throws IllegalArgumentException If the first day is negative, or the target before it or beyond the horizon.
     */
    public static Forecast of(long seed, Weather weather, int today, int day, Slot slot)
    {
        final int lead = lead(today, day);
        final double time = Weather.middle(day, slot);
        final Conditions conditions = weather.at(time);
        final Swell swell = swell(seed, weather, day, slot, lead);
        final Wind wind = wind(seed, weather, day, slot, lead);
        return new Forecast(day,
                            slot,
                            lead,
                            swell,
                            wind,
                            conditions.air() + ForecastError.AIR.draw(seed, day, slot, lead),
                            conditions.water() + ForecastError.WATER.draw(seed, day, slot, lead),
                            Tide.waters(day),
                            Tide.coefficient(time),
                            rate(swell, wind));
    }

    /**
     * Get the rating as it is shown.
     * 
     * @return The pips, from 0 to {@link Tuning#RATING_PIPS}.
     */
    public int getPips()
    {
        return (int) Math.round(rating * Tuning.RATING_PIPS);
    }

    /**
     * Get the lead of a forecast.
     * 
     * @param today The day index the forecast is made on, from 0.
     * @param day The day index of the target.
     * @return The lead, in days.
     * @throws IllegalArgumentException If the first day is negative, or the target before it or beyond the horizon.
     */
    static int lead(int today, int day)
    {
        Check.range(today, 0, Integer.MAX_VALUE, "today");
        Check.range(day, 0, Integer.MAX_VALUE, "day");
        return Check.range(day - today, 0, Tuning.FORECAST_HORIZON, "lead");
    }

    /**
     * Rate a swell and a wind, without the banks nor the tide: a product, so a bad wind always gives a bad rating. The
     * swell needs some height at breaking and is better with a long period, up to a power that is too much. Waves
     * higher than the surfer can well go out through are worth less, whatever the rest.
     * 
     * @param swell The swell.
     * @param wind The local wind.
     * @return The rating, from 0 to 1.
     */
    static double rate(Swell swell, Wind wind)
    {
        final double height = WaveMath.breakingHeight(swell.height(), swell.period());
        final double size = part(height, Tuning.RATING_HEIGHT_MIN, Tuning.RATING_HEIGHT_FULL);
        final double large = part(height, Tuning.RATING_LARGE_MIN, Tuning.RATING_LARGE_FULL);
        final double length = part(swell.period(), Tuning.FORECAST_PERIOD_POOR, Tuning.FORECAST_PERIOD_FULL);
        final double excess = part(swell.power(), Tuning.FORECAST_POWER_HIGH, Tuning.FORECAST_POWER_MAX);
        return WaveFace.of(wind).quality()
               * size
               * Values.lerp(1.0, Tuning.RATING_LARGE_FACTOR, large)
               * Values.lerp(Tuning.FORECAST_PERIOD_FACTOR, 1.0, length)
               * Values.lerp(1.0, Tuning.FORECAST_POWER_FACTOR, excess);
    }

    /**
     * Get the error of the arrival of the swell: the forecast shows the swell of this much later.
     * 
     * @param seed The seed of the game.
     * @param weather The weather of the game.
     * @param day The day index of the target.
     * @param slot The slot of the target.
     * @param lead The lead, in days.
     * @return The error, in hours, negative when the swell is forecast too late.
     */
    static double arrival(long seed, Weather weather, int day, Slot slot, int lead)
    {
        return steadiness(weather, day, slot) * ForecastError.ARRIVAL.draw(seed, day, slot, lead);
    }

    /**
     * Get the factor of the errors of the swell: a ground swell is steadier than a shorter one.
     * 
     * @param weather The weather of the game.
     * @param day The day index of the target.
     * @param slot The slot of the target.
     * @return The factor.
     */
    private static double steadiness(Weather weather, int day, Slot slot)
    {
        final boolean ground = weather.primaryEvent(Weather.middle(day, slot)).filter(SwellEvent::isGround).isPresent();
        return ground ? Tuning.FORECAST_GROUND : Tuning.FORECAST_SHORT;
    }

    /**
     * Forecast the primary swell: the true one of a time that slips, with errors of its own.
     * 
     * @param seed The seed of the game.
     * @param weather The weather of the game.
     * @param day The day index of the target.
     * @param slot The slot of the target.
     * @param lead The lead, in days.
     * @return The swell.
     */
    private static Swell swell(long seed, Weather weather, int day, Slot slot, int lead)
    {
        final double factor = steadiness(weather, day, slot);
        final double arrival = arrival(seed, weather, day, slot, lead);
        final Swell swell = weather.swells(slip(Weather.middle(day, slot), arrival)).get(0);
        final double height = factor * ForecastError.HEIGHT.draw(seed, day, slot, lead);
        final double period = factor * ForecastError.PERIOD.draw(seed, day, slot, lead);
        return new Swell(swell.height() * StrictMath.exp(height),
                         Curve.clamp(swell.period() * StrictMath.exp(period),
                                     Tuning.SWELL_PERIOD_MIN * Tuning.SWELL_TAIL,
                                     Tuning.SWELL_PERIOD_MAX * Tuning.SWELL_FORERUNNER),
                         swell.direction() + factor * ForecastError.DIRECTION.draw(seed, day, slot, lead));
    }

    /**
     * Forecast the local wind: the true one of a time that slips, with an error on each of its parts.
     * 
     * @param seed The seed of the game.
     * @param weather The weather of the game.
     * @param day The day index of the target.
     * @param slot The slot of the target.
     * @param lead The lead, in days.
     * @return The wind.
     */
    private static Wind wind(long seed, Weather weather, int day, Slot slot, int lead)
    {
        final double timing = ForecastError.WIND_TIME.draw(seed, day, slot, lead);
        final Wind wind = weather.wind(slip(Weather.middle(day, slot), timing));
        Wind forecast = wind;
        if (lead > 0)
        {
            forecast = Wind.of(wind.along() + ForecastError.WIND_ALONG.draw(seed, day, slot, lead),
                               wind.onshore() + ForecastError.WIND_ONSHORE.draw(seed, day, slot, lead));
        }
        return forecast;
    }

    /**
     * Move a time, no earlier than the start of the game.
     * 
     * @param time The time, in seconds.
     * @param hours The move, in hours.
     * @return The moved time, in seconds.
     */
    private static double slip(double time, double hours)
    {
        return Math.max(0.0, time + hours * Calendar.SECONDS_PER_HOUR);
    }

    /**
     * Get the smooth part of the way of a value between two others.
     * 
     * @param value The value.
     * @param from The value worth 0.
     * @param to The value worth 1.
     * @return The part, from 0 to 1.
     */
    private static double part(double value, double from, double to)
    {
        return Curve.smooth((value - from) / (to - from));
    }
}
