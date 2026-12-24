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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Season;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.SwellEvent;
import com.b3dgs.swellwindow.sea.WaveMath.WindSide;

/**
 * Test {@link Weather}.
 */
final class WeatherTest
{
    /** Seed of the tests of one game. */
    private static final long SEED = 42L;
    /** Seeds of the statistics. */
    private static final int SEEDS = 20;
    /** Days in a year. */
    private static final int YEAR = Calendar.DAYS_PER_YEAR;
    /** Years of the long runs. */
    private static final int YEARS = 3;
    /**
     * Lowest mean combined height of the swells per season, in meters, in the order of {@link Season} (REQ-06; added
     * by the foundation run, PROPOSED).
     */
    private static final List<Double> STATS_HEIGHT_MIN = List.of(1.7, 1.0, 0.5, 1.0);
    /**
     * Highest mean combined height of the swells per season, in meters, in the order of {@link Season} (REQ-06; added
     * by the foundation run, PROPOSED).
     */
    private static final List<Double> STATS_HEIGHT_MAX = List.of(2.5, 1.7, 0.9, 1.7);
    /**
     * Lowest mean period of the primary swell per season, in seconds, in the order of {@link Season} (REQ-06; added
     * by the foundation run, PROPOSED).
     */
    private static final List<Double> STATS_PERIOD_MIN = List.of(11.5, 9.5, 7.5, 9.5);
    /**
     * Highest mean period of the primary swell per season, in seconds, in the order of {@link Season} (REQ-06; added
     * by the foundation run, PROPOSED).
     */
    private static final List<Double> STATS_PERIOD_MAX = List.of(13.5, 11.5, 9.5, 11.5);
    /**
     * Lowest mean number of events arriving per season, in the order of {@link Season} (REQ-06; added by the
     * foundation run, PROPOSED).
     */
    private static final List<Double> STATS_EVENTS_MIN = List.of(30.0, 22.0, 17.0, 22.0);
    /**
     * Highest mean number of events arriving per season, in the order of {@link Season} (REQ-06; added by the
     * foundation run, PROPOSED).
     */
    private static final List<Double> STATS_EVENTS_MAX = List.of(42.0, 34.0, 27.0, 34.0);
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-9;

    /**
     * Get the conditions of each slot of some days.
     * 
     * @param weather The weather.
     * @param first The first day.
     * @param days The number of days.
     * @return The conditions.
     */
    private static List<Conditions> slots(Weather weather, int first, int days)
    {
        final List<Conditions> conditions = new ArrayList<>();
        for (int day = first; day < first + days; day++)
        {
            for (final Slot slot : Slot.values())
            {
                conditions.add(weather.at(day, slot));
            }
        }
        return conditions;
    }

    /**
     * Get the first day of a season of the second year.
     * 
     * @param season The season.
     * @return The day index.
     */
    private static int firstDay(Season season)
    {
        return YEAR + (season.getFirstMonth() - 1) * Tuning.CALENDAR_MONTH_DAYS;
    }

    /**
     * Assert that a value is in a range.
     * 
     * @param min The lowest value.
     * @param max The highest value.
     * @param value The value.
     */
    private static void assertRange(double min, double max, double value)
    {
        assertTrue(value >= min && value <= max, value + " is not from " + min + " to " + max);
    }

    /**
     * Assert that a statistic of each season is in its bounds.
     * 
     * @param min The lowest value of each season.
     * @param max The highest value of each season.
     * @param values The value of each season.
     */
    private static void assertSeasons(List<Double> min, List<Double> max, double[] values)
    {
        for (final Season season : Season.values())
        {
            final int index = season.ordinal();
            assertRange(min.get(index).doubleValue(), max.get(index).doubleValue(), values[index]);
        }
        assertTrue(values[Season.WINTER.ordinal()] > values[Season.SPRING.ordinal()]);
        assertTrue(values[Season.SPRING.ordinal()] > values[Season.SUMMER.ordinal()]);
        assertTrue(values[Season.WINTER.ordinal()] > values[Season.AUTUMN.ordinal()]);
        assertTrue(values[Season.AUTUMN.ordinal()] > values[Season.SUMMER.ordinal()]);
    }

    /**
     * Test that one seed gives one weather, value for value, whatever the order of the days and the first year asked.
     */
    @Test
    void testSameSeed()
    {
        final List<Conditions> expected = slots(new Weather(SEED), 0, YEAR);
        assertEquals(expected, slots(new Weather(SEED), 0, YEAR));

        final Weather other = new Weather(SEED);
        other.at(2 * YEAR, Slot.DAWN);
        for (int day = YEAR - 1; day >= 0; day--)
        {
            final int first = day * Slot.values().length;
            assertEquals(expected.subList(first, first + Slot.values().length), slots(other, day, 1));
        }
        final Weather direct = new Weather(SEED);
        assertEquals(direct.power(YEAR), other.power(YEAR));
        assertEquals(direct.events(YEAR), other.events(YEAR));
        assertEquals(direct.seaBreeze(YEAR), other.seaBreeze(YEAR));
    }

    /**
     * Test that two seeds and two years differ.
     */
    @Test
    void testDifferent()
    {
        final Weather weather = new Weather(SEED);
        final List<Conditions> year = slots(weather, 0, YEAR);

        assertNotEquals(year, slots(new Weather(SEED + 1L), 0, YEAR));
        assertNotEquals(year, slots(weather, YEAR, YEAR));
    }

    /**
     * Test that the seasonal statistics over many seeds stay within their bounds, winter the largest and summer the
     * smallest, and that some days are flat, more of them in summer.
     */
    @Test
    void testSeasons()
    {
        final int seasons = Season.values().length;
        final double[] height = new double[seasons];
        final double[] period = new double[seasons];
        final double[] events = new double[seasons];
        final double[] flat = new double[seasons];
        final double count = (double) SEEDS * YEAR / seasons * Slot.values().length;
        for (int seed = 0; seed < SEEDS; seed++)
        {
            final Weather weather = new Weather(seed);
            for (int day = 0; day < YEAR; day++)
            {
                final int season = Calendar.season(day).ordinal();
                for (final Conditions conditions : slots(weather, day, 1))
                {
                    height[season] += conditions.height() / count;
                    period[season] += conditions.primary().period() / count;
                    flat[season] += conditions.isFlat() ? 1.0 / count : 0.0;
                }
                final double start = Calendar.time(day);
                events[season] += weather.events(day).stream().filter(e -> e.arrival() >= start).count()
                                  / (double) SEEDS;
            }
        }
        assertSeasons(STATS_HEIGHT_MIN, STATS_HEIGHT_MAX, height);
        assertSeasons(STATS_PERIOD_MIN, STATS_PERIOD_MAX, period);
        assertSeasons(STATS_EVENTS_MIN, STATS_EVENTS_MAX, events);
        assertTrue(flat[Season.WINTER.ordinal()] > 0.0);
        assertTrue(flat[Season.SUMMER.ordinal()] > flat[Season.WINTER.ordinal()]);
    }

    /**
     * Test the events over the years: each has its own growing identity, stays in the ranges of its law, and is found
     * on every day from its arrival to its end, the end of the year included.
     */
    @Test
    void testEvents()
    {
        final Weather weather = new Weather(SEED);
        final Set<Long> ids = new TreeSet<>();
        long last = Long.MIN_VALUE;
        double arrival = Double.NEGATIVE_INFINITY;
        int crossing = 0;
        for (int day = 0; day < YEARS * YEAR; day++)
        {
            for (final SwellEvent event : weather.events(day))
            {
                if (ids.add(Long.valueOf(event.id())))
                {
                    assertTrue(event.id() > last);
                    assertTrue(event.arrival() > arrival);
                    last = event.id();
                    arrival = event.arrival();
                    assertTrue(event.arrival() < event.peak() && event.peak() < event.end());
                    assertRange(Tuning.SWELL_HEIGHT_MIN, Tuning.SWELL_HEIGHT_MAX, event.height());
                    assertRange(Tuning.SWELL_PERIOD_MIN, Tuning.SWELL_PERIOD_MAX, event.period());
                    assertRange(-Tuning.SWELL_DIRECTION_MAX, Tuning.SWELL_DIRECTION_MAX, event.direction());
                    for (int next = day; next <= Calendar.day(Math.nextDown(event.end())); next++)
                    {
                        assertTrue(weather.events(next).contains(event));
                    }
                    assertFalse(weather.events(Calendar.day(event.end()) + 1).contains(event));
                    crossing += Calendar.year(day) < Calendar.year(Calendar.day(event.end())) ? 1 : 0;
                }
            }
        }
        assertTrue(crossing > 0);
    }

    /**
     * Test that the conditions hold every active swell and the residual one, the most powerful first, and that the
     * combined height is at least the one of each.
     */
    @Test
    void testSwells()
    {
        final Weather weather = new Weather(SEED);
        int overlaps = 0;
        for (int day = 0; day < YEAR; day++)
        {
            final double noon = Calendar.time(day) + Calendar.SECONDS_PER_DAY / 2.0;
            final Conditions conditions = weather.at(noon);
            final List<Swell> swells = new ArrayList<>(conditions.others());
            swells.add(0, conditions.primary());

            final List<SwellEvent> active = weather.events(day).stream().filter(e -> e.isActive(noon)).toList();
            assertEquals(active.size() + 1, swells.size());
            for (final SwellEvent event : active)
            {
                assertTrue(swells.contains(event.at(noon)));
            }
            assertTrue(swells.contains(new Swell(Tuning.SWELL_REST_HEIGHT, Tuning.SWELL_REST_PERIOD, 0.0)));
            for (int i = 0; i < swells.size(); i++)
            {
                assertTrue(conditions.height() >= swells.get(i).height());
                assertTrue(swells.get(i).power() <= swells.get(Math.max(0, i - 1)).power());
            }
            overlaps += active.size() > 1 ? 1 : 0;
        }
        assertTrue(overlaps > 0);
    }

    /**
     * Test that the power of a day is the mean of its hours, and that the slot is seen in its middle.
     */
    @Test
    void testDay()
    {
        final Weather weather = new Weather(SEED);
        double power = 0.0;
        for (int hour = 0; hour < 24; hour++)
        {
            power += weather.at(Calendar.time(3) + hour * Calendar.SECONDS_PER_HOUR).power() / 24.0;
        }
        assertEquals(power, weather.power(3), PRECISION);
        assertEquals(weather.at(Calendar.time(3, Slot.DAWN) + Slot.DAWN.getDuration() / 2.0),
                     weather.at(3, Slot.DAWN));
    }

    /**
     * Test that the wind sea follows the strength of the wind, with nothing from the land, in its range of periods.
     */
    @Test
    void testWindSea()
    {
        for (final Conditions conditions : slots(new Weather(SEED), 0, YEAR))
        {
            final Wind wind = conditions.wind();
            final Swell sea = conditions.windSea();
            final double most = Tuning.WIND_SEA_HEIGHT * wind.speed() * wind.speed();

            assertEquals(wind.direction(), sea.direction());
            assertRange(Tuning.WIND_SEA_PERIOD_MIN, Tuning.WIND_SEA_PERIOD_MAX, sea.period());
            assertRange(0.0, most, sea.height());
            if (wind.side() == WindSide.ONSHORE)
            {
                assertTrue(sea.height() >= most / 2.0);
            }
            else if (wind.side() == WindSide.OFFSHORE)
            {
                assertTrue(sea.height() <= most / 2.0);
            }
        }
    }

    /**
     * Test that the sea breeze blows in the warm season only, from the ocean, from an hour that differs between days.
     */
    @Test
    void testSeaBreeze()
    {
        final Weather weather = new Weather(SEED);
        final Set<Double> hours = new TreeSet<>();
        int summer = 0;
        for (int day = 0; day < YEARS * YEAR; day++)
        {
            final Optional<SeaBreeze> found = weather.seaBreeze(day);
            if (found.isPresent())
            {
                final SeaBreeze breeze = found.get();
                final double hour = Calendar.timeOfDay(breeze.start()) / Calendar.SECONDS_PER_HOUR;

                assertNotEquals(Season.WINTER, Calendar.season(day));
                assertEquals(day, Calendar.day(breeze.start()));
                assertRange(Tuning.BREEZE_SEA_HOUR_MIN - PRECISION, Tuning.BREEZE_SEA_HOUR_MAX + PRECISION, hour);
                assertTrue(breeze.speed() >= Tuning.WIND_LIGHT);
                assertSame(WindSide.ONSHORE, WindSide.of(breeze.direction()));
                hours.add(Double.valueOf(hour));
                summer += Calendar.season(day) == Season.SUMMER ? 1 : 0;
            }
        }
        assertTrue(summer > YEARS * YEAR / 4 / 2);
        assertTrue(hours.size() > summer / 2);
    }

    /**
     * Test the thermal cycle in the wind of the days of sea breeze: more onshore and stronger in the afternoon than at
     * dawn, when the breeze of the land pulls the other way.
     */
    @Test
    void testThermalCycle()
    {
        double dawn = 0.0;
        double afternoon = 0.0;
        double dawnSpeed = 0.0;
        double afternoonSpeed = 0.0;
        final Weather weather = new Weather(SEED);
        for (int day = 0; day < YEARS * YEAR; day++)
        {
            if (weather.seaBreeze(day).isPresent())
            {
                final Wind early = weather.at(day, Slot.DAWN).wind();
                final Wind late = weather.at(day, Slot.AFTERNOON).wind();
                dawn += early.onshore();
                afternoon += late.onshore();
                dawnSpeed += early.speed();
                afternoonSpeed += late.speed();
            }
        }
        assertTrue(afternoon > dawn);
        assertTrue(afternoonSpeed > dawnSpeed);
    }

    /**
     * Test that the wind and the temperatures change without a jump, across the changes of regime, midnight and the end
     * of the year.
     */
    @Test
    void testContinuous()
    {
        final double step = 300.0;
        final Weather weather = new Weather(SEED);
        for (final int day : new int[] {YEAR - 20, YEAR + YEAR / 2, 2 * YEAR - 20})
        {
            Conditions previous = weather.at(Calendar.time(day));
            for (double time = Calendar.time(day) + step; time < Calendar.time(day + 40); time += step)
            {
                final Conditions conditions = weather.at(time);
                assertEquals(previous.wind().onshore(), conditions.wind().onshore(), 1.5);
                assertEquals(previous.wind().along(), conditions.wind().along(), 1.5);
                assertEquals(previous.air(), conditions.air(), 0.5);
                assertEquals(previous.water(), conditions.water(), 0.01);
                assertEquals(previous.height(), conditions.height(), 0.3);
                previous = conditions;
            }
        }
    }

    /**
     * Test that the water is the coldest at the end of winter, the warmest at the end of summer, and changes little
     * from one day to the next.
     */
    @Test
    void testWater()
    {
        for (int seed = 0; seed < SEEDS; seed++)
        {
            final Weather weather = new Weather(seed);
            final double cold = weather.at(firstDay(Season.SPRING), Slot.MORNING).water();
            final double warm = weather.at(firstDay(Season.AUTUMN), Slot.MORNING).water();
            assertEquals(Tuning.WATER_COLD, cold, Tuning.WATER_DRIFT + PRECISION * YEAR * YEAR);
            assertEquals(Tuning.WATER_WARM, warm, Tuning.WATER_DRIFT + PRECISION * YEAR * YEAR);
        }
        final Weather weather = new Weather(SEED);
        double previous = weather.at(0, Slot.DAWN).water();
        for (int day = 1; day < YEARS * YEAR; day++)
        {
            final double water = weather.at(day, Slot.DAWN).water();
            assertEquals(previous, water, 0.5);
            previous = water;
        }
    }

    /**
     * Test that the air is warmer in summer than in winter, in the afternoon than at dawn, and that the ocean cools a
     * summer afternoon.
     */
    @Test
    void testAir()
    {
        final int month = Tuning.CALENDAR_MONTH_DAYS;
        double winter = 0.0;
        double dawn = 0.0;
        double afternoon = 0.0;
        for (int seed = 0; seed < SEEDS; seed++)
        {
            final Weather weather = new Weather(seed);
            for (int day = 0; day < month; day++)
            {
                winter += weather.at(firstDay(Season.WINTER) + month + day, Slot.AFTERNOON).air();
                dawn += weather.at(firstDay(Season.SUMMER) + month + day, Slot.DAWN).air();
                final Conditions conditions = weather.at(firstDay(Season.SUMMER) + month + day, Slot.AFTERNOON);
                afternoon += conditions.air();
                assertTrue(conditions.air() <= Tuning.AIR_SUMMER + Tuning.AIR_CYCLE_SUMMER + Tuning.AIR_DRIFT);
            }
        }
        assertTrue(afternoon > dawn);
        assertTrue(dawn > winter);
        assertTrue(afternoon / (SEEDS * month) < Tuning.AIR_SUMMER + Tuning.AIR_CYCLE_SUMMER);
    }

    /**
     * Test that every value stays in its physical range over the years.
     */
    @Test
    void testRanges()
    {
        final double warmest = Tuning.AIR_SUMMER + Tuning.AIR_CYCLE_SUMMER + Tuning.AIR_DRIFT;
        final double coldest = Tuning.AIR_WINTER - Tuning.AIR_CYCLE_SUMMER - Tuning.AIR_DRIFT;
        for (final Conditions conditions : slots(new Weather(SEED), 0, YEARS * YEAR))
        {
            assertRange(Tuning.SWELL_REST_HEIGHT, 2.0 * Tuning.SWELL_HEIGHT_MAX, conditions.height());
            assertRange(Tuning.SWELL_PERIOD_MIN * Tuning.SWELL_TAIL,
                        Tuning.SWELL_PERIOD_MAX * Tuning.SWELL_FORERUNNER,
                        conditions.primary().period());
            assertRange(0.0, Tuning.SYNOPTIC_SPEED_MAX + 2.0 * Tuning.BREEZE_SEA_SPEED, conditions.wind().speed());
            assertRange(-180.0, 180.0, conditions.wind().direction());
            assertRange(Tuning.WATER_COLD - Tuning.WATER_DRIFT,
                        Tuning.WATER_WARM + Tuning.WATER_DRIFT,
                        conditions.water());
            assertRange(coldest, warmest, conditions.air());
            assertTrue(Double.isFinite(conditions.power()));
        }
    }

    /**
     * Test that the times and the days out of the calendar are refused.
     */
    @Test
    void testRefused()
    {
        final Weather weather = new Weather(SEED);
        for (final double time : new double[] {-1.0, Double.NaN, Double.POSITIVE_INFINITY})
        {
            assertThrows(IllegalArgumentException.class, () -> weather.at(time));
            assertThrows(IllegalArgumentException.class, () -> weather.wind(time));
        }
        assertThrows(IllegalArgumentException.class, () -> weather.at(-1, Slot.DAWN));
        assertThrows(IllegalArgumentException.class, () -> weather.power(-1));
        assertThrows(IllegalArgumentException.class, () -> weather.events(-1));
        assertThrows(IllegalArgumentException.class, () -> weather.seaBreeze(-1));
    }
}
