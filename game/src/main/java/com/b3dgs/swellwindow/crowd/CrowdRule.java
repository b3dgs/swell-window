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
package com.b3dgs.swellwindow.crowd;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Spot;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Randomness.Use;
import com.b3dgs.swellwindow.common.Season;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.forecast.Forecast;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.WaveFace;
import com.b3dgs.swellwindow.weather.Weather;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * Tells who comes to a spot: a pure rule, the same for the same game, the same spot and the same time, whatever was
 * asked before. The other surfers are more at the town, on free days, in summer, at the comfortable hours, and
 * above all for the best waves; nobody surfs at night or what cannot be surfed. The bathers come to the town in
 * summer only, when it is warm, dry and not too windy. The luck of a day is the same all day long, so the number only
 * follows the hour, the tide and the wind.
 */
public final class CrowdRule
{
    /** Factor of the month in the number of a date. */
    private static final int MONTH = 100;

    /**
     * Get who is at a spot at a time.
     * 
     * @param seed The seed of the game.
     * @param weather The weather of the game, or the one chosen for a session.
     * @param beach The coast of the day of the time.
     * @param spot The spot.
     * @param time The time of the {@link Calendar}, in seconds.
     * @return The crowd, the player left out.
     * @throws IllegalArgumentException If the time is not a time of the calendar, or the beach has no spot.
     */
    public static Crowd at(long seed, Weather weather, Beach beach, Spot spot, double time)
    {
        if (!beach.isCoast())
        {
            throw new IllegalArgumentException("a beach without spots: " + beach.getLength());
        }
        final int day = Calendar.day(time);
        final double hour = getHour(time);
        final Conditions conditions = weather.at(time);
        final double quality = rate(beach, spot, conditions, Tide.level(time + weather.getTideShift()));
        final long index = (long) day * Spot.values().length + spot.ordinal();
        final RandomSource luck = Randomness.stream(seed, Use.CROWD, index);

        final double expected = expect(spot, day, hour, conditions.primary(), conditions.wind(), quality);
        final double drawn = expected * (1.0 + CrowdTuning.LUCK_PART * Randomness.even(luck))
                             + Math.min(expected, CrowdTuning.LUCK_MORE) * Randomness.even(luck);
        final int surfers = (int) Math.round(Curve.clamp(drawn, 0.0, CrowdTuning.SURFERS));
        final double bathers = CrowdTuning.BATHERS
                               * getBathers(spot, day, hour, conditions)
                               * (1.0 - CrowdTuning.FOG_LOSS * weather.sky(day, getSlot(hour)).fog())
                               * (weather.sky(day, getSlot(hour)).rain() > 0.0 ? 0.0 : 1.0)
                               * (1.0 + CrowdTuning.BATHE_LUCK * Randomness.even(luck));
        return new Crowd(spot,
                         surfers,
                         surfers == 0 ? 0.0 : getSkill(spot, getHeight(conditions.primary()), quality),
                         quality,
                         (int) Math.round(Curve.clamp(bathers, 0.0, CrowdTuning.BATHERS)));
    }

    /**
     * Get the crowd to expect at a spot by a forecast: what a calendar can tell of it. The sandbanks are never forecast
     * (REQ-10), nor the luck of the day, so the real number may be another one.
     * 
     * @param forecast The forecast.
     * @param spot The spot.
     * @return The number of other surfers to expect, from 0 to {@link CrowdTuning#SURFERS}.
     */
    public static int expect(Forecast forecast, Spot spot)
    {
        final double hour = (forecast.slot().getStart() + forecast.slot().getDuration() / 2.0)
                            / Calendar.SECONDS_PER_HOUR;
        return (int) Math.round(expect(spot,
                                       forecast.day(),
                                       hour,
                                       forecast.swell(),
                                       forecast.wind(),
                                       forecast.rating()));
    }

    /**
     * Get the number of surfers to expect, before the luck of the day.
     * 
     * @param spot The spot.
     * @param day The day index, from 0.
     * @param hour The hour of the day.
     * @param swell The primary swell.
     * @param wind The local wind.
     * @param quality The quality of the waves, from 0 to 1.
     * @return The number, from 0 to {@link CrowdTuning#SURFERS}.
     */
    private static double expect(Spot spot, int day, double hour, Swell swell, Wind wind, double quality)
    {
        final double best = Curve.smooth(quality / CrowdTuning.WISH_FULL);
        final double clean = Values.lerp(CrowdTuning.WISH_SPOILED, CrowdTuning.WISH_POOR, WaveFace.of(wind).quality());
        final double come = Values.lerp(getDay(day, hour), 1.0, CrowdTuning.BEST_PULL * best);
        return CrowdTuning.SURFERS
               * spot.getFame()
               * CrowdTuning.SEASONS.get(Calendar.season(day).ordinal()).doubleValue()
               * come
               * read(CrowdTuning.SURF_HOURS, hour)
               * getSurfable(getHeight(swell))
               * Values.lerp(clean, 1.0, best);
    }

    /**
     * Rate the waves of a spot: those of its best bank, where everybody goes.
     * 
     * @param beach The coast of the day.
     * @param spot The spot.
     * @param conditions The conditions.
     * @param level The level of the tide, in meters.
     * @return The rating, from 0 to 1, 0 for a flat sea.
     */
    private static double rate(Beach beach, Spot spot, Conditions conditions, double level)
    {
        double best = 0.0;
        for (int bank = 0; bank < spot.getBanks() && !conditions.isFlat(); bank++)
        {
            best = Math.max(best,
                            beach.report(spot.getFirst() + bank,
                                         conditions.primary(),
                                         level,
                                         conditions.wind(),
                                         Tuning.SURFER_SPEED)
                                 .rating());
        }
        return best;
    }

    /**
     * Get the breaking height of a swell.
     * 
     * @param swell The swell.
     * @return The height, in meters, 0 for a flat sea.
     */
    private static double getHeight(Swell swell)
    {
        return swell.height() < Tuning.SWELL_FLAT_HEIGHT ? 0.0
                                                         : WaveMath.breakingHeight(swell.height(), swell.period());
    }

    /**
     * Get how many of the surfers go out by the height of the waves alone.
     * 
     * @param height The breaking height, in meters.
     * @return The part, 0 for a flat sea and for a storm.
     */
    private static double getSurfable(double height)
    {
        final double low = getPart(height, CrowdTuning.HEIGHT_MIN, CrowdTuning.HEIGHT_LOW);
        return low * (1.0 - getPart(height, CrowdTuning.HEIGHT_HIGH, CrowdTuning.HEIGHT_MAX));
    }

    /**
     * Get how many of the surfers are free on a day.
     * 
     * @param day The day index, from 0.
     * @param hour The hour of the day.
     * @return The part, from 0 to 1.
     */
    private static double getDay(int day, double hour)
    {
        final double part;
        if (isFree(day))
        {
            part = 1.0;
        }
        else if (isSchoolHoliday(day))
        {
            part = CrowdTuning.DAY_SCHOOL;
        }
        else
        {
            part = hour < CrowdTuning.WORK_END ? CrowdTuning.DAY_WORK : CrowdTuning.DAY_EVENING;
        }
        return part;
    }

    /**
     * Check if a day is free for all: a week end or a public holiday.
     * 
     * @param day The day index, from 0.
     * @return <code>true</code> if so.
     * @throws IllegalArgumentException If the day is negative.
     */
    public static boolean isFree(int day)
    {
        final int date = MONTH * Calendar.month(day) + Calendar.dayOfMonth(day);
        return Calendar.isWeekend(day) || CrowdTuning.HOLIDAYS.contains(Integer.valueOf(date));
    }

    /**
     * Check if a day is in the summer holidays of the schools.
     * 
     * @param day The day index, from 0.
     * @return <code>true</code> if so.
     */
    private static boolean isSchoolHoliday(int day)
    {
        final int month = Calendar.month(day);
        return month >= CrowdTuning.SCHOOL_FIRST && month <= CrowdTuning.SCHOOL_LAST;
    }

    /**
     * Get the mean skill of the surfers in the water: the best ones come for the best and the biggest waves, and those
     * of the quiet spots know what they look for.
     * 
     * @param spot The spot.
     * @param height The breaking height, in meters.
     * @param quality The quality of the waves, from 0 to 1.
     * @return The skill, from 0 to 1.
     */
    private static double getSkill(Spot spot, double height, double quality)
    {
        return Math.min(CrowdTuning.SKILL_MAX,
                        CrowdTuning.SKILL_TOWN
                                               + CrowdTuning.SKILL_QUIET * (1.0 - spot.getFame())
                                               + CrowdTuning.SKILL_QUALITY
                                                 * Curve.smooth(quality / CrowdTuning.WISH_FULL)
                                               + CrowdTuning.SKILL_SIZE
                                                 * getPart(height, CrowdTuning.SKILL_LOW, CrowdTuning.SKILL_HIGH));
    }

    /**
     * Get how many of the bathers come, whatever the sky.
     * 
     * @param spot The spot.
     * @param day The day index, from 0.
     * @param hour The hour of the day.
     * @param conditions The conditions.
     * @return The part, 0 out of the summer and out of the town.
     */
    private static double getBathers(Spot spot, int day, double hour, Conditions conditions)
    {
        final double part;
        if (spot.isTown() && Calendar.season(day) == Season.SUMMER)
        {
            final double work = isSchoolHoliday(day) ? CrowdTuning.BATHE_SCHOOL : CrowdTuning.BATHE_WORK;
            part = (isFree(day) ? 1.0 : work)
                   * read(CrowdTuning.BATHE_HOURS, hour)
                   * getPart(conditions.air(), CrowdTuning.AIR_COLD, CrowdTuning.AIR_WARM)
                   * getPart(conditions.water(), CrowdTuning.WATER_COLD, CrowdTuning.WATER_WARM)
                   * (1.0 - getPart(conditions.wind().speed(), CrowdTuning.WIND_LOW, CrowdTuning.WIND_HIGH));
        }
        else
        {
            part = 0.0;
        }
        return part;
    }

    /**
     * Get the hour of a time.
     * 
     * @param time The time, in seconds.
     * @return The hour of the day, from 0 to 24.
     */
    private static double getHour(double time)
    {
        return Calendar.timeOfDay(time) / Calendar.SECONDS_PER_HOUR;
    }

    /**
     * Get the slot whose sky is the one of an hour.
     * 
     * @param hour The hour of the day.
     * @return The last slot that has started, the first one before it.
     */
    private static Slot getSlot(double hour)
    {
        Slot found = Slot.DAWN;
        for (final Slot slot : Slot.values())
        {
            if (hour * Calendar.SECONDS_PER_HOUR >= slot.getStart())
            {
                found = slot;
            }
        }
        return found;
    }

    /**
     * Read a table by hour.
     * 
     * @param table The hours and their parts, by growing hour.
     * @param hour The hour of the day.
     * @return The part, straight between two hours, 0 out of the table.
     */
    private static double read(double[][] table, double hour)
    {
        double part = 0.0;
        for (int row = 1; row < table.length; row++)
        {
            final double from = table[row - 1][0];
            final double to = table[row][0];
            if (hour >= from && hour < to)
            {
                part = Values.lerp(table[row - 1][1], table[row][1], (hour - from) / (to - from));
            }
        }
        return part;
    }

    /**
     * Get the smooth part of the way of a value between two others.
     * 
     * @param value The value.
     * @param from The value worth 0.
     * @param to The value worth 1.
     * @return The part, from 0 to 1.
     */
    private static double getPart(double value, double from, double to)
    {
        return Curve.smooth((value - from) / (to - from));
    }

    /**
     * Private constructor.
     */
    private CrowdRule()
    {
        throw new UnsupportedOperationException();
    }
}
