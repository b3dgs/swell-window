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
package com.b3dgs.swellwindow.weather;

import java.util.ArrayList;
import java.util.List;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Randomness.Use;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.SwellEvent;

/**
 * The draws of the weather of one year, never changed once made. They depend on the seed and on the year only; what
 * crosses the end of a year is joined by {@link Weather}.
 */
final class WeatherYear
{
    /** Largest number of events of a year, for their identity. */
    private static final long EVENTS_MAX = 1000L;

    /** Start of the year, in seconds. */
    private final double start;
    /** End of the year, in seconds. */
    private final double end;
    /** Swell events that arrive in the year, in order. */
    private final List<SwellEvent> events;
    /** Regimes of the synoptic wind, in order, the first at the start of the year. */
    private final List<Regime> regimes;
    /** Sea breeze of each day, at its full strength. */
    private final List<SeaBreeze> breezes;
    /** Drift of the water, from -1 to 1, one draw every {@link Tuning#WATER_DRIFT_DAYS}. */
    private final List<Double> waterDrifts;
    /** Drift of the air, from -1 to 1, one draw every {@link Tuning#AIR_DRIFT_DAYS}. */
    private final List<Double> airDrifts;

    /**
     * Draw a year.
     * 
     * @param seed The seed of the game.
     * @param year The year index, 0 for the first year of the game, -1 for the one before.
     */
    WeatherYear(long seed, int year)
    {
        final double duration = (double) Calendar.DAYS_PER_YEAR * Calendar.SECONDS_PER_DAY;
        start = year * duration;
        end = start + duration;
        events = drawEvents(Randomness.stream(seed, Use.SWELL, year), year * EVENTS_MAX);
        regimes = drawRegimes(Randomness.stream(seed, Use.SYNOPTIC, year));
        breezes = drawBreezes(Randomness.stream(seed, Use.BREEZE, year));
        final RandomSource random = Randomness.stream(seed, Use.TEMPERATURE, year);
        waterDrifts = drawDrifts(random, Tuning.WATER_DRIFT_DAYS);
        airDrifts = drawDrifts(random, Tuning.AIR_DRIFT_DAYS);
    }

    /**
     * Get the swell events that arrive in the year.
     * 
     * @return The events, in order of arrival.
     */
    List<SwellEvent> getEvents()
    {
        return events;
    }

    /**
     * Get the regimes of the synoptic wind.
     * 
     * @return The regimes, in order, the first at the start of the year.
     */
    List<Regime> getRegimes()
    {
        return regimes;
    }

    /**
     * Get the sea breezes at their full strength, as in the middle of summer without synoptic wind.
     * 
     * @return The breeze of each day of the year.
     */
    List<SeaBreeze> getBreezes()
    {
        return breezes;
    }

    /**
     * Get the drift of the water.
     * 
     * @return The draws, from -1 to 1, one every {@link Tuning#WATER_DRIFT_DAYS}.
     */
    List<Double> getWaterDrifts()
    {
        return waterDrifts;
    }

    /**
     * Get the drift of the air.
     * 
     * @return The draws, from -1 to 1, one every {@link Tuning#AIR_DRIFT_DAYS}.
     */
    List<Double> getAirDrifts()
    {
        return airDrifts;
    }

    /**
     * Get a value of the season at a time of the year, the year before the game included.
     * 
     * @param winter The value in the middle of winter.
     * @param summer The value in the middle of summer.
     * @param time The time, in seconds.
     * @return The value.
     */
    private double seasonal(double winter, double summer, double time)
    {
        return Curve.seasonal(winter, summer, time - start);
    }

    /**
     * Draw the swell events.
     * 
     * @param random The stream.
     * @param firstId The identity of the first event.
     * @return The events, in order of arrival.
     */
    private List<SwellEvent> drawEvents(RandomSource random, long firstId)
    {
        final List<SwellEvent> drawn = new ArrayList<>();
        double time = start + random.nextDouble() * drawGap(random, start);
        while (time < end)
        {
            drawn.add(drawEvent(random, firstId + drawn.size(), time));
            time += drawGap(random, time);
        }
        return List.copyOf(drawn);
    }

    /**
     * Draw the time from an arrival to the next one.
     * 
     * @param random The stream.
     * @param time The time of the arrival, in seconds.
     * @return The time between both, in seconds.
     */
    private double drawGap(RandomSource random, double time)
    {
        return seasonal(Tuning.SWELL_GAP_WINTER, Tuning.SWELL_GAP_SUMMER, time)
               * (1.0 + Tuning.SWELL_GAP_SPREAD * Randomness.even(random))
               * Calendar.SECONDS_PER_DAY;
    }

    /**
     * Draw a swell event.
     * 
     * @param random The stream.
     * @param id The identity.
     * @param arrival The time of its arrival, in seconds.
     * @return The event.
     */
    private SwellEvent drawEvent(RandomSource random, long id, double arrival)
    {
        final double size = Randomness.normal(random);
        final double height = seasonal(Tuning.SWELL_HEIGHT_WINTER, Tuning.SWELL_HEIGHT_SUMMER, arrival)
                              * StrictMath.exp(Tuning.SWELL_HEIGHT_SPREAD * size);
        final double link = Tuning.SWELL_PERIOD_LINK;
        final double length = link * size + StrictMath.sqrt(1.0 - link * link) * Randomness.normal(random);
        final double period = seasonal(Tuning.SWELL_PERIOD_WINTER, Tuning.SWELL_PERIOD_SUMMER, arrival)
                              + Tuning.SWELL_PERIOD_SPREAD * length;
        final double direction = Tuning.SWELL_DIRECTION + Tuning.SWELL_DIRECTION_SPREAD * Randomness.normal(random);
        final double distance = seasonal(Tuning.SWELL_DISTANCE_WINTER, Tuning.SWELL_DISTANCE_SUMMER, arrival)
                                * (1.0 + Tuning.SWELL_DISTANCE_SPREAD * Randomness.even(random));
        final double storm = seasonal(Tuning.SWELL_STORM_WINTER, Tuning.SWELL_STORM_SUMMER, arrival)
                             * (1.0 + Tuning.SWELL_STORM_SPREAD * Randomness.even(random))
                             * Calendar.SECONDS_PER_DAY;
        final Swell swell = new Swell(Curve.clamp(height, Tuning.SWELL_HEIGHT_MIN, Tuning.SWELL_HEIGHT_MAX),
                                      Curve.clamp(period, Tuning.SWELL_PERIOD_MIN, Tuning.SWELL_PERIOD_MAX),
                                      Curve.clamp(direction, -Tuning.SWELL_DIRECTION_MAX, Tuning.SWELL_DIRECTION_MAX));
        return SwellEvent.of(id, distance, swell, arrival, storm);
    }

    /**
     * Draw the regimes of the synoptic wind. The last one holds to the end of the year: none starts with less than the
     * shortest regime left.
     * 
     * @param random The stream.
     * @return The regimes, in order.
     */
    private List<Regime> drawRegimes(RandomSource random)
    {
        final List<Regime> drawn = new ArrayList<>();
        double time = start;
        while (time <= end - Tuning.SYNOPTIC_DAYS_MIN * Calendar.SECONDS_PER_DAY)
        {
            drawn.add(new Regime(time, drawWind(random, time)));
            time += Values.lerp(Tuning.SYNOPTIC_DAYS_MIN, Tuning.SYNOPTIC_DAYS_MAX, random.nextDouble())
                    * Calendar.SECONDS_PER_DAY;
        }
        return List.copyOf(drawn);
    }

    /**
     * Draw the wind of a regime.
     * 
     * @param random The stream.
     * @param time The start of the regime, in seconds.
     * @return The wind.
     */
    private Wind drawWind(RandomSource random, double time)
    {
        final double direction;
        final double speed;
        if (random.nextDouble() < seasonal(Tuning.SYNOPTIC_LOW_WINTER, Tuning.SYNOPTIC_LOW_SUMMER, time))
        {
            direction = Tuning.SYNOPTIC_LOW_DIRECTION;
            speed = seasonal(Tuning.SYNOPTIC_LOW_SPEED_WINTER, Tuning.SYNOPTIC_LOW_SPEED_SUMMER, time);
        }
        else
        {
            direction = seasonal(Tuning.SYNOPTIC_HIGH_DIRECTION_WINTER, Tuning.SYNOPTIC_HIGH_DIRECTION_SUMMER, time);
            speed = seasonal(Tuning.SYNOPTIC_HIGH_SPEED_WINTER, Tuning.SYNOPTIC_HIGH_SPEED_SUMMER, time);
        }
        final double drawn = speed * (1.0 + Tuning.SYNOPTIC_SPEED_SPREAD * Randomness.normal(random));
        return new Wind(direction + Tuning.SYNOPTIC_DIRECTION_SPREAD * Randomness.normal(random),
                        Curve.clamp(drawn, 0.0, Tuning.SYNOPTIC_SPEED_MAX));
    }

    /**
     * Draw the sea breeze of each day.
     * 
     * @param random The stream.
     * @return The breezes, at their full strength.
     */
    private List<SeaBreeze> drawBreezes(RandomSource random)
    {
        final List<SeaBreeze> drawn = new ArrayList<>();
        for (int day = 0; day < Calendar.DAYS_PER_YEAR; day++)
        {
            final double hour = Curve.clamp(Tuning.BREEZE_SEA_HOUR
                                            + Tuning.BREEZE_SEA_HOUR_SPREAD * Randomness.normal(random),
                                            Tuning.BREEZE_SEA_HOUR_MIN,
                                            Tuning.BREEZE_SEA_HOUR_MAX);
            final double part = Math.max(0.0, 1.0 + Tuning.BREEZE_SEA_SPEED_SPREAD * Randomness.normal(random));
            drawn.add(new SeaBreeze(start + Calendar.time(day) + hour * Calendar.SECONDS_PER_HOUR,
                                    Tuning.BREEZE_SEA_DIRECTION_SPREAD * Randomness.normal(random),
                                    Tuning.BREEZE_SEA_SPEED * part));
        }
        return List.copyOf(drawn);
    }

    /**
     * Draw a drift.
     * 
     * @param random The stream.
     * @param days The days between two draws.
     * @return The draws, from -1 to 1.
     */
    private static List<Double> drawDrifts(RandomSource random, int days)
    {
        final List<Double> drawn = new ArrayList<>();
        for (int day = 0; day < Calendar.DAYS_PER_YEAR; day += days)
        {
            drawn.add(Double.valueOf(Randomness.even(random)));
        }
        return List.copyOf(drawn);
    }

    /**
     * A regime of the synoptic wind.
     * 
     * @param start The time it starts to replace the previous one, in seconds.
     * @param wind The wind once established.
     */
    record Regime(double start, Wind wind)
    {
        // Values only
    }
}
