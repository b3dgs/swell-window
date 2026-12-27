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
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Season;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.SwellEvent;
import com.b3dgs.swellwindow.weather.WeatherYear.Regime;

/**
 * The fictional weather of a game, from its seed: the same seed gives the same weather, whatever is asked and in any
 * order. The draws are made a year at a time, when first needed, and kept. For one thread.
 * 
 * <p>
 * A weather can be chosen instead, for a session that belongs to no game: {@link #at(double)}, {@link #wind(double)},
 * {@link #sky(int, Slot)} and {@link #getTideShift()} then give what was chosen at any time. The rest, which makes the
 * sandbanks and the sets, still comes from the seed.
 * </p>
 */
public final class Weather
{
    /** Hours in a day. */
    private static final int DAY_HOURS = Calendar.SECONDS_PER_DAY / Calendar.SECONDS_PER_HOUR;
    /** Direction of a wind from the land, in degrees. */
    private static final double FROM_LAND = 180.0;
    /** The first day of spring, when the water is the coldest, as a fraction of the year. */
    private static final double SPRING_START = (Season.SPRING.getFirstMonth() - 1.0) / Tuning.CALENDAR_MONTHS;
    /** The swell that remains without any event. */
    private static final Swell REST = new Swell(Tuning.SWELL_REST_HEIGHT, Tuning.SWELL_REST_PERIOD, 0.0);

    /** The years already drawn, by index. */
    private final Map<Integer, WeatherYear> years = new HashMap<>();
    /** The seed of the game. */
    private final long seed;
    /** What is chosen, <code>null</code> when everything comes from the seed. */
    private final ChosenWeather chosen;

    /**
     * Create the weather of a game.
     * 
     * @param seed The seed of the game.
     */
    public Weather(long seed)
    {
        this(seed, null);
    }

    /**
     * Create a weather chosen by the player.
     * 
     * @param seed The seed, for what is not chosen.
     * @param chosen What is chosen, <code>null</code> when everything comes from the seed.
     */
    public Weather(long seed, ChosenWeather chosen)
    {
        super();
        this.seed = seed;
        this.chosen = chosen;
    }

    /**
     * Get the conditions at a time.
     * 
     * @param time The time, in seconds.
     * @return The conditions.
     * @throws IllegalArgumentException If the time is not a time of the {@link Calendar}.
     */
    public Conditions at(double time)
    {
        final List<Swell> swells = chosen == null ? swells(time) : List.of(chosen.swell());
        final Wind wind = wind(time);
        final double water = chosen == null ? water(time) : chosen.water();
        return new Conditions(swells.get(0),
                              swells.subList(1, swells.size()),
                              windSea(wind),
                              wind,
                              air(time, wind, water),
                              water);
    }

    /**
     * Get the swells of the seed present at a time, the residual one included.
     * 
     * @param time The time, in seconds.
     * @return The swells, from the greatest power to the least, one at least.
     * @throws IllegalArgumentException If the time is not a time of the {@link Calendar}.
     */
    public List<Swell> swells(double time)
    {
        return swells(time, events(Calendar.day(time)));
    }

    /**
     * Get the swells present at a time.
     * 
     * @param time The time, in seconds.
     * @param events The events active in its day.
     * @return The swells, from the greatest power to the least, never empty.
     */
    private static List<Swell> swells(double time, List<SwellEvent> events)
    {
        final List<Swell> swells = new ArrayList<>();
        swells.add(REST);
        for (final SwellEvent event : events)
        {
            if (event.isActive(time))
            {
                swells.add(event.at(time));
            }
        }
        swells.sort(Comparator.comparingDouble(Swell::power).reversed());
        return List.copyOf(swells);
    }

    /**
     * Get the event of the primary swell at a time.
     * 
     * @param time The time, in seconds.
     * @return The event, or empty when the primary swell is the residual one.
     * @throws IllegalArgumentException If the time is not a time of the {@link Calendar}.
     */
    public Optional<SwellEvent> primaryEvent(double time)
    {
        final Swell primary = swells(time).get(0);
        return events(Calendar.day(time)).stream()
                                         .filter(event -> event.isActive(time) && event.at(time).equals(primary))
                                         .findFirst();
    }

    /**
     * Get the conditions of a slot, in its middle.
     * 
     * @param day The day index, from 0.
     * @param slot The slot.
     * @return The conditions.
     * @throws IllegalArgumentException If the day is negative.
     */
    public Conditions at(int day, Slot slot)
    {
        return at(middle(day, slot));
    }

    /**
     * Get the sky of a slot: the fog, the hazes and the rain, bound to its conditions. No rule of a session reads it.
     * 
     * @param day The day index, from 0.
     * @param slot The slot.
     * @return The sky, the same for the whole slot.
     * @throws IllegalArgumentException If the day is negative.
     */
    public Sky sky(int day, Slot slot)
    {
        return chosen == null ? SkyRule.at(this, seed, day, slot) : chosen.sky();
    }

    /**
     * Get how much later than the date the tide is taken.
     * 
     * @return The time, in seconds, 0 unless a weather is chosen.
     */
    public double getTideShift()
    {
        return chosen == null ? 0.0 : chosen.tideShift();
    }

    /**
     * Get the middle of a slot, the time that stands for it.
     * 
     * @param day The day index, from 0.
     * @param slot The slot.
     * @return The time, in seconds.
     * @throws IllegalArgumentException If the day is negative.
     */
    public static double middle(int day, Slot slot)
    {
        return Calendar.time(day, slot) + slot.getDuration() / 2.0;
    }

    /**
     * Get the mean power of the waves of a day in deep water, the wind sea included, from a value each hour.
     * 
     * @param day The day index, from 0.
     * @return The power per meter of crest, in kilowatts per meter.
     * @throws IllegalArgumentException If the day is negative.
     */
    public double power(int day)
    {
        final double start = Calendar.time(day);
        // the same for the whole day, and long to find
        final List<SwellEvent> events = events(day);
        final double thermal = thermal(day);
        final Optional<SeaBreeze> breeze = seaBreeze(day, thermal);
        double sum = 0.0;
        for (int hour = 0; hour < DAY_HOURS; hour++)
        {
            final double time = start + (double) hour * Calendar.SECONDS_PER_HOUR;
            final List<Swell> swells = swells(time, events);
            final Wind land = landWind(time, thermal);
            final Wind wind = breeze.map(sea -> land.plus(sea.wind(time))).orElse(land);
            // the temperatures have no power
            final List<Swell> others = swells.subList(1, swells.size());
            sum += new Conditions(swells.get(0), others, windSea(wind), wind, 0.0, 0.0).power();
        }
        return sum / DAY_HOURS;
    }

    /**
     * Get the swell events active in a day, a part of it at least.
     * 
     * @param day The day index, from 0.
     * @return The events, in order of arrival.
     * @throws IllegalArgumentException If the day is negative.
     */
    public List<SwellEvent> events(int day)
    {
        final double start = Calendar.time(day);
        final int current = yearIndex(day);
        final List<SwellEvent> active = new ArrayList<>();
        for (int index = current - 1; index <= current; index++)
        {
            for (final SwellEvent event : year(index).getEvents())
            {
                if (event.arrival() < start + Calendar.SECONDS_PER_DAY && event.end() > start)
                {
                    active.add(event);
                }
            }
        }
        return List.copyOf(active);
    }

    /**
     * Get the local wind: the synoptic wind and the thermal cycle.
     * 
     * @param time The time, in seconds.
     * @return The wind.
     * @throws IllegalArgumentException If the time is not a time of the {@link Calendar}.
     */
    public Wind wind(double time)
    {
        if (chosen != null)
        {
            // a time out of the calendar is refused as without a chosen wind
            Calendar.day(time);
            return chosen.wind();
        }
        final int day = Calendar.day(time);
        final double thermal = thermal(day);
        final Wind wind = landWind(time, thermal);
        return seaBreeze(day, thermal).map(breeze -> wind.plus(breeze.wind(time))).orElse(wind);
    }

    /**
     * Get the local wind without the sea breeze: the synoptic wind and the one that comes from the land at night.
     * 
     * @param time The time, in seconds.
     * @param thermal The strength of the thermal cycle of its day, from 0 to 1.
     * @return The wind.
     */
    private Wind landWind(double time, double thermal)
    {
        final double hour = Calendar.timeOfDay(time) / Calendar.SECONDS_PER_HOUR;
        final double part = (hour - Tuning.BREEZE_LAND_START_HOUR)
                            / (Tuning.BREEZE_LAND_END_HOUR - Tuning.BREEZE_LAND_START_HOUR);
        final double wave = StrictMath.sin(Math.PI * Curve.clamp(part, 0.0, 1.0));
        final Wind land = new Wind(FROM_LAND, Tuning.BREEZE_LAND_SPEED * thermal * wave * wave);
        return synoptic(time).plus(land);
    }

    /**
     * Get the sea breeze of a day. The wind of the day already has it.
     * 
     * @param day The day index, from 0.
     * @return The breeze, or empty in the cold season, when the synoptic wind is too strong, and when the breeze would
     *         be under a light wind.
     * @throws IllegalArgumentException If the day is negative.
     */
    public Optional<SeaBreeze> seaBreeze(int day)
    {
        return seaBreeze(day, thermal(day));
    }

    /**
     * Get the sea breeze of a day.
     * 
     * @param day The day index, from 0.
     * @param thermal The strength of the thermal cycle of the day, from 0 to 1.
     * @return The breeze, or empty.
     */
    private Optional<SeaBreeze> seaBreeze(int day, double thermal)
    {
        final SeaBreeze full = year(yearIndex(day)).getBreezes().get(Calendar.dayOfYear(day) - 1);
        return Optional.of(new SeaBreeze(full.start(), full.direction(), full.speed() * thermal))
                       .filter(breeze -> breeze.speed() >= Tuning.WIND_LIGHT);
    }

    /**
     * Get the strength of the thermal cycle of a day: it follows the warm half of the year, centered on the middle of
     * summer, and the lack of synoptic wind at noon.
     * 
     * @param day The day index.
     * @return The strength, from 0 to 1.
     */
    private double thermal(int day)
    {
        final double noon = Calendar.time(day) + Calendar.SECONDS_PER_DAY / 2.0;
        final double warmth = Math.max(0.0, Curve.seasonal(-1.0, 1.0, noon));
        return warmth * (1.0 - Curve.smooth(synoptic(noon).speed() / Tuning.BREEZE_SYNOPTIC_MAX));
    }

    /**
     * Get the synoptic wind: the one of the current regime, which replaces the previous one smoothly at its start.
     * 
     * @param time The time, in seconds.
     * @return The wind.
     */
    Wind synoptic(double time)
    {
        final int index = yearIndex(Calendar.day(time));
        final List<Regime> before = year(index - 1).getRegimes();
        Regime previous = before.get(before.size() - 1);
        Regime current = previous;
        final List<Regime> regimes = year(index).getRegimes();
        for (int rank = 0; rank < regimes.size() && regimes.get(rank).start() <= time; rank++)
        {
            previous = current;
            current = regimes.get(rank);
        }
        final double part = (time - current.start()) / (Tuning.SYNOPTIC_CHANGE_HOURS * Calendar.SECONDS_PER_HOUR);
        return previous.wind().mix(current.wind(), Curve.smooth(part));
    }

    /**
     * Get the wind sea. The land leaves no room to the waves of an offshore wind.
     * 
     * @param wind The local wind.
     * @return The wind sea.
     */
    private static Swell windSea(Wind wind)
    {
        final double fetch = (1.0 + StrictMath.cos(StrictMath.toRadians(wind.direction()))) / 2.0;
        return new Swell(Tuning.WIND_SEA_HEIGHT * wind.speed() * wind.speed() * fetch,
                         Values.lerp(Tuning.WIND_SEA_PERIOD_MIN,
                                     Tuning.WIND_SEA_PERIOD_MAX,
                                     Math.min(1.0, wind.speed() / Tuning.WIND_SEA_SPEED)),
                         wind.direction());
    }

    /**
     * Get the water temperature.
     * 
     * @param time The time, in seconds.
     * @return The temperature, in degrees Celsius.
     */
    private double water(double time)
    {
        return Curve.yearly(Tuning.WATER_COLD, Tuning.WATER_WARM, SPRING_START, time)
               + Tuning.WATER_DRIFT * drift(time, Tuning.WATER_DRIFT_DAYS, WeatherYear::getWaterDrifts);
    }

    /**
     * Get the air temperature: the season, the hour, a drift, and the ocean when the wind comes from it.
     * 
     * @param time The time, in seconds.
     * @param wind The local wind.
     * @param water The water temperature, in degrees Celsius.
     * @return The temperature, in degrees Celsius.
     */
    private double air(double time, Wind wind, double water)
    {
        final double hour = Calendar.timeOfDay(time) / Calendar.SECONDS_PER_HOUR;
        final double turn = 2.0 * Math.PI * (hour - Tuning.AIR_WARM_HOUR) / DAY_HOURS;
        final double land = Curve.seasonal(Tuning.AIR_WINTER, Tuning.AIR_SUMMER, time)
                            + Curve.seasonal(Tuning.AIR_CYCLE_WINTER, Tuning.AIR_CYCLE_SUMMER, time)
                              * StrictMath.cos(turn)
                            + Tuning.AIR_DRIFT * drift(time, Tuning.AIR_DRIFT_DAYS, WeatherYear::getAirDrifts);
        return Values.lerp(land,
                           water,
                           Tuning.AIR_SEA_PULL * Curve.clamp(wind.onshore() / Tuning.WIND_STRONG, 0.0, 1.0));
    }

    /**
     * Get a drift, smooth between its draws.
     * 
     * @param time The time, in seconds.
     * @param days The days between two draws.
     * @param table The draws of a year.
     * @return The drift, from -1 to 1.
     */
    private double drift(double time, int days, Function<WeatherYear, List<Double>> table)
    {
        final int day = Calendar.day(time);
        final int dayOfYear = Calendar.dayOfYear(day) - 1;
        final List<Double> draws = table.apply(year(yearIndex(day)));
        final int index = dayOfYear / days;
        final double next;
        if (index + 1 < draws.size())
        {
            next = draws.get(index + 1).doubleValue();
        }
        else
        {
            next = table.apply(year(yearIndex(day) + 1)).get(0).doubleValue();
        }
        final double part = (dayOfYear % days + Calendar.timeOfDay(time) / Calendar.SECONDS_PER_DAY) / days;
        return Values.lerp(draws.get(index).doubleValue(), next, Curve.smooth(part));
    }

    /**
     * Get the index of the year of a day.
     * 
     * @param day The day index, from 0.
     * @return The year index, from 0.
     */
    private static int yearIndex(int day)
    {
        return Calendar.year(day) - 1;
    }

    /**
     * Get the draws of a year.
     * 
     * @param index The year index, -1 for the year before the game.
     * @return The draws, made the first time.
     */
    private WeatherYear year(int index)
    {
        return years.computeIfAbsent(Integer.valueOf(index), key -> new WeatherYear(seed, index));
    }
}
