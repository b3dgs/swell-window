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
package com.b3dgs.swellwindow.career;

import java.util.OptionalInt;
import java.util.stream.IntStream;

import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.beach.Spot;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.forecast.Forecast;
import com.b3dgs.swellwindow.gear.GearTuning;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Where a new game starts (REQ-05): each has a year of its own, drawn from a seed, and starts on a week end of the
 * spring kind to a beginner. A year without any is left for another, so that every game starts well. The same seed
 * always gives the same year and the same day.
 * 
 * @param seed The seed of the year.
 * @param day The first day.
 */
public record CareerStart(long seed, int day)
{
    /**
     * Find the start of a new game.
     * 
     * @param seed The seed.
     * @return The start.
     */
    public static CareerStart find(long seed)
    {
        long year = seed;
        for (int turn = 0; turn < CareerTuning.START_YEARS; turn++)
        {
            final OptionalInt day = findDay(year);
            if (day.isPresent())
            {
                return new CareerStart(year, day.getAsInt());
            }
            year = getNext(year);
        }
        return new CareerStart(seed, Tuning.CAREER_START_DAY);
    }

    /**
     * Find the first day of a year, the nearest one to {@link Tuning#CAREER_START_DAY}.
     * 
     * @param seed The seed of the year.
     * @return The day, empty if none is kind enough.
     */
    private static OptionalInt findDay(long seed)
    {
        final Weather weather = new Weather(seed);
        return IntStream.rangeClosed(0, 2 * CareerTuning.START_WEEKS)
                        .map(CareerStart::getDay)
                        .filter(day -> isKind(weather, seed, day))
                        .findFirst();
    }

    /**
     * Get a day to look at: that of the first game, then the same day of the weeks around it, one after it and one
     * before it in turn.
     * 
     * @param rank The rank of the day, from 0.
     * @return The day.
     */
    private static int getDay(int rank)
    {
        final int days = (rank + 1) / 2 * Tuning.AGENDA_WEEK_DAYS;
        return Tuning.CAREER_START_DAY + (rank % 2 == 0 ? -days : days);
    }

    /**
     * Get the seed of the year after one, for another game.
     * 
     * @param seed The seed.
     * @return The next seed, far from it.
     */
    public static long getNext(long seed)
    {
        return Randomness.mix(seed + 1L);
    }

    /**
     * Check if a day is kind to a beginner: free as the next one, with waves neither small nor big and a good rating in
     * its four slots, less on the next day, a water for the suits of a new game, and waves that open in the slot
     * offered first. The last one asks for the days of the sandbanks, so it is looked at last.
     * 
     * @param weather The weather of the game.
     * @param seed The seed of the game.
     * @param day The day.
     * @return <code>true</code> if it is.
     */
    private static boolean isKind(Weather weather, long seed, int day)
    {
        return isFree(new Agenda(seed), day)
               && isKind(seed,
                         weather,
                         day,
                         CareerTuning.START_HEIGHT_MIN,
                         CareerTuning.START_HEIGHT_MAX,
                         CareerTuning.START_PIPS)
               && isKind(seed,
                         weather,
                         day + 1,
                         CareerTuning.START_NEXT_HEIGHT_MIN,
                         CareerTuning.START_NEXT_HEIGHT_MAX,
                         CareerTuning.START_NEXT_PIPS)
               && isOpen(new Career(seed, day));
    }

    /**
     * Check if a day and the next one are free, without any leave day.
     * 
     * @param agenda The agenda of the game.
     * @param day The day.
     * @return <code>true</code> if they are.
     */
    private static boolean isFree(Agenda agenda, int day)
    {
        return agenda.at(day) == Availability.FREE && agenda.at(day + 1) == Availability.FREE;
    }

    /**
     * Check the waves of the four slots of a day.
     * 
     * @param seed The seed of the game.
     * @param weather The weather of the game.
     * @param day The day.
     * @param min The lowest breaking height, in meters.
     * @param max The highest breaking height, in meters.
     * @param pips The least rating.
     * @return <code>true</code> if all of them are as asked.
     */
    private static boolean isKind(long seed, Weather weather, int day, double min, double max, int pips)
    {
        for (final Slot slot : Slot.values())
        {
            final Forecast forecast = Forecast.of(seed, weather, day, day, slot);
            final double height = getHeight(forecast.swell());
            if (height < min || height > max || forecast.getPips() < pips)
            {
                return false;
            }
        }
        return true;
    }

    /**
     * Get the height at which a swell breaks.
     * 
     * @param swell The swell.
     * @return The height, in meters.
     */
    private static double getHeight(Swell swell)
    {
        return WaveMath.breakingHeight(swell.height(), swell.period());
    }

    /**
     * Check that a new game has a suit for the water, and that the waves open on most of the banks of the town, where
     * the session starts, in the slot offered first.
     * 
     * @param career The game on its first day.
     * @return <code>true</code> if so.
     */
    private static boolean isOpen(Career career)
    {
        if (!GearTuning.GEAR_SUITS.contains(Wetsuit.forWater(career.getWater())))
        {
            return false;
        }
        final Slot slot = career.getBestSlot();
        final Beach beach = new Sandbanks(career.getWeather(),
                                          career.getSeed(),
                                          Tuning.BEACH_UNITS,
                                          Tuning.BEACH_FACE_SLOPE).at(career.getDay());
        final Forecast forecast = Forecast.of(career.getSeed(),
                                              career.getWeather(),
                                              career.getDay(),
                                              career.getDay(),
                                              slot);
        final double level = Tide.level(Weather.middle(career.getDay(), slot));
        final int units = Spot.TOWN.getBanks();
        int open = 0;
        for (int bank = 0; bank < units; bank++)
        {
            final int unit = Spot.TOWN.getFirst() + bank;
            if (beach.report(unit, forecast.swell(), level, forecast.wind(), Tuning.SURFER_SPEED).open())
            {
                open++;
            }
        }
        return open >= CareerTuning.START_OPEN * units;
    }
}
