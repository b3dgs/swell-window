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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.function.IntPredicate;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.beach.Spot;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Season;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.Utility;
import com.b3dgs.swellwindow.forecast.Forecast;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Test {@link CrowdRule}, {@link Crowd} and {@link CrowdLevel}: who comes to a spot.
 */
final class CrowdRuleTest
{
    /** The seed. */
    private static final long SEED = 5L;
    /** Hour of the most surfers and bathers. */
    private static final double AFTERNOON = 16.0;

    /** The weather. */
    private final Weather weather = new Weather(SEED);
    /** The banks. */
    private final Sandbanks banks = new Sandbanks(weather, SEED, Tuning.BEACH_UNITS, Tuning.BEACH_FACE_SLOPE);

    /**
     * Get the crowd of a spot.
     * 
     * @param spot The spot.
     * @param day The day.
     * @param hour The hour of the day.
     * @return The crowd.
     */
    private Crowd at(Spot spot, int day, double hour)
    {
        return CrowdRule.at(SEED,
                            weather,
                            banks.at(day),
                            spot,
                            Calendar.time(day) + hour * Calendar.SECONDS_PER_HOUR);
    }

    /**
     * Get the mean number of surfers of the afternoons of a year.
     * 
     * @param spot The spot.
     * @param days The days taken.
     * @return The number.
     */
    private double getMean(Spot spot, IntPredicate days)
    {
        return IntStream.range(0, Calendar.DAYS_PER_YEAR)
                                         .filter(days)
                                         .map(day -> at(spot, day, AFTERNOON).surfers())
                                         .average()
                                         .orElseThrow();
    }

    /**
     * Test the constructors of what only has functions.
     * 
     * @throws ReflectiveOperationException If error.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        Utility.assertConstructorPrivate(CrowdRule.class);
        Utility.assertConstructorPrivate(CrowdTuning.class);
    }

    /**
     * Test that the same question has the same answer, whatever was asked before, and that another game has another one.
     */
    @Test
    void testSame()
    {
        int others = 0;
        for (int day = 0; day < 60; day++)
        {
            final Crowd crowd = at(Spot.TOWN, day, AFTERNOON);
            at(Spot.DUNES, day + 1, 10.0);
            assertEquals(crowd, at(Spot.TOWN, day, AFTERNOON));
            final double time = Calendar.time(day) + AFTERNOON * Calendar.SECONDS_PER_HOUR;
            final Crowd other = CrowdRule.at(SEED + 1L, weather, banks.at(day), Spot.TOWN, time);
            others += crowd.surfers() == other.surfers() ? 0 : 1;
        }
        assertTrue(others > 5, "others " + others);
    }

    /**
     * Test the number of surfers of a year: from nobody to the most, more at the town than at the spots beside it and
     * than at the far ones, more on the free days, more in summer than in winter.
     */
    @Test
    void testYear()
    {
        final double town = getMean(Spot.TOWN, day -> true);
        final double near = getMean(Spot.PINES, day -> true);
        final double far = getMean(Spot.STREAM, day -> true);
        assertTrue(town > 2.0 * near && near > 1.3 * far, town + " " + near + " " + far);
        final double free = getMean(Spot.TOWN, CrowdRule::isFree);
        final double work = getMean(Spot.TOWN, day -> !CrowdRule.isFree(day));
        assertTrue(free > 1.2 * work, free + " " + work);
        final double summer = getMean(Spot.TOWN, day -> Calendar.season(day) == Season.SUMMER);
        final double winter = getMean(Spot.TOWN, day -> Calendar.season(day) == Season.WINTER);
        assertTrue(summer > winter, summer + " " + winter);

        int most = 0;
        int none = 0;
        for (int day = 0; day < Calendar.DAYS_PER_YEAR; day++)
        {
            final int surfers = at(Spot.TOWN, day, AFTERNOON).surfers();
            most = Math.max(most, surfers);
            none += surfers == 0 ? 1 : 0;
        }
        assertEquals(CrowdTuning.SURFERS, most);
        assertTrue(none > 10, "none " + none);
    }

    /**
     * Test that the best days bring the most surfers, and the best ones.
     */
    @Test
    void testBest()
    {
        double good = 0.0;
        double poor = 0.0;
        double goodSkill = 0.0;
        double poorSkill = 0.0;
        int goods = 0;
        int poors = 0;
        for (int day = 0; day < Calendar.DAYS_PER_YEAR; day++)
        {
            final Crowd crowd = at(Spot.TOWN, day, AFTERNOON);
            if (crowd.quality() > 0.6)
            {
                good += crowd.surfers();
                goodSkill += crowd.skill();
                goods++;
            }
            else if (crowd.surfers() > 0 && crowd.quality() < 0.3)
            {
                poor += crowd.surfers();
                poorSkill += crowd.skill();
                poors++;
            }
        }
        assertTrue(goods > 10 && poors > 10, goods + " " + poors);
        assertTrue(good / goods > 1.8 * poor / poors, good / goods + " " + poor / poors);
        assertTrue(goodSkill / goods > poorSkill / poors + 0.1, goodSkill / goods + " " + poorSkill / poors);
    }

    /**
     * Test that nobody is in the water at night, nor on a flat sea, and that there are more surfers in the afternoon than
     * at dawn.
     */
    @Test
    void testHours()
    {
        int dawn = 0;
        int afternoon = 0;
        int flat = 0;
        for (int day = 0; day < Calendar.DAYS_PER_YEAR; day += 3)
        {
            for (final double hour : new double[] {0.0, 3.0, 5.4, 21.5, 23.9})
            {
                final Crowd night = at(Spot.TOWN, day, hour);
                assertEquals(0, night.surfers() + night.bathers());
                assertEquals(0.0, night.skill());
            }
            dawn += at(Spot.TOWN, day, 6.5).surfers();
            afternoon += at(Spot.TOWN, day, AFTERNOON).surfers();
            final Conditions conditions = weather.at(Calendar.time(day) + AFTERNOON * Calendar.SECONDS_PER_HOUR);
            if (conditions.isFlat())
            {
                assertEquals(0, at(Spot.TOWN, day, AFTERNOON).surfers());
                flat++;
            }
        }
        assertTrue(flat > 0);
        assertTrue(afternoon > 1.5 * dawn, afternoon + " " + dawn);
    }

    /**
     * Test the bathers: at the town in summer only, many from 14 to 18 hours, fewer in the morning and in the evening,
     * none in the rain.
     */
    @Test
    void testBathers()
    {
        int most = 0;
        final double[] hours = {10.5, 14.5, 17.5, 19.0};
        final int[] sums = new int[hours.length];
        for (int day = 0; day < Calendar.DAYS_PER_YEAR; day++)
        {
            for (int rank = 0; rank < hours.length; rank++)
            {
                final int bathers = at(Spot.TOWN, day, hours[rank]).bathers();
                assertTrue(bathers == 0 || Calendar.season(day) == Season.SUMMER);
                sums[rank] += bathers;
                most = Math.max(most, bathers);
            }
            assertEquals(0, at(Spot.PINES, day, AFTERNOON).bathers());
            if (weather.sky(day, Slot.AFTERNOON).rain() > 0.0)
            {
                assertEquals(0, at(Spot.TOWN, day, AFTERNOON).bathers());
            }
        }
        assertTrue(most > CrowdTuning.BATHERS / 2, "most " + most);
        assertTrue(sums[1] > 3 * sums[0] && sums[2] > 2 * sums[3], Arrays.toString(sums));
        assertTrue(sums[0] > 0 && sums[3] > 0);
    }

    /**
     * Test the free days: the week ends, and the holidays of the year.
     */
    @Test
    void testFree()
    {
        int free = 0;
        for (int day = 0; day < Calendar.DAYS_PER_YEAR; day++)
        {
            assertTrue(!Calendar.isWeekend(day) || CrowdRule.isFree(day));
            free += CrowdRule.isFree(day) && !Calendar.isWeekend(day) ? 1 : 0;
        }
        assertTrue(free > 0 && free <= CrowdTuning.HOLIDAYS.size(), "free " + free);
        assertTrue(CrowdRule.isFree(6 * Tuning.CALENDAR_MONTH_DAYS + 13));
    }

    /**
     * Test what a forecast tells: a number from 0 to the most, that follows the fame of the spots, near the one that
     * comes.
     */
    @Test
    void testExpect()
    {
        double away = 0.0;
        final int days = 120;
        for (int day = 0; day < days; day++)
        {
            final Forecast forecast = Forecast.of(SEED, weather, day, day, Slot.AFTERNOON);
            final int expected = CrowdRule.expect(forecast, Spot.TOWN);
            assertTrue(expected >= 0 && expected <= CrowdTuning.SURFERS);
            assertTrue(CrowdRule.expect(forecast, Spot.BUNKERS) <= expected);
            away += Math.abs(expected - at(Spot.TOWN, day, 15.0).surfers());
        }
        assertTrue(away / days < 2.5, "away " + away / days);
    }

    /**
     * Test the levels, and the sessions worth a look.
     */
    @Test
    void testCrowd()
    {
        assertSame(CrowdLevel.NOBODY, CrowdLevel.of(0));
        assertSame(CrowdLevel.QUIET, CrowdLevel.of(1));
        assertSame(CrowdLevel.QUIET, CrowdLevel.of(2));
        assertSame(CrowdLevel.SOME, CrowdLevel.of(3));
        assertSame(CrowdLevel.BUSY, CrowdLevel.of(6));
        assertSame(CrowdLevel.PACKED, CrowdLevel.of(CrowdTuning.SURFERS));
        assertEquals("crowd.busy", CrowdLevel.BUSY.getKey());
        final Crowd show = new Crowd(Spot.TOWN, 4, 0.7, 0.8, 0);
        assertTrue(show.isShow());
        assertSame(CrowdLevel.SOME, show.getLevel());
        assertFalse(new Crowd(Spot.TOWN, 2, 0.7, 0.8, 0).isShow());
        assertFalse(new Crowd(Spot.TOWN, 4, 0.5, 0.8, 0).isShow());
        assertFalse(new Crowd(Spot.TOWN, 4, 0.7, 0.4, 0).isShow());
    }

    /**
     * Test the values refused.
     */
    @Test
    void testRefused()
    {
        assertThrows(IllegalArgumentException.class, () -> new Crowd(Spot.TOWN, 11, 0.5, 0.5, 0));
        assertThrows(IllegalArgumentException.class, () -> new Crowd(Spot.TOWN, 1, 1.5, 0.5, 0));
        final Beach other = Beach.first(SEED, 5, Tuning.BEACH_FACE_SLOPE);
        assertThrows(IllegalArgumentException.class, () -> CrowdRule.at(SEED, weather, other, Spot.TOWN, 0.0));
    }
}
