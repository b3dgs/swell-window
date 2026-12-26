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
package com.b3dgs.swellwindow.beach;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.RatingBounds;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Season;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.Weather;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * Test {@link Sandbanks}: the banks moved by the weather.
 */
final class SandbanksTest
{
    /** Seed of the tests of one beach. */
    private static final long SEED = 7L;
    /** Units of the beach. */
    private static final int UNITS = Tuning.BEACH_UNITS;
    /** Seeds of the statistics. */
    private static final int SEEDS = 5;
    /** Years of the statistics. */
    private static final int YEARS = 3;

    /**
     * Create the sandbanks of a game.
     * 
     * @param seed The seed.
     * @return The sandbanks.
     */
    private static Sandbanks create(long seed)
    {
        return new Sandbanks(new Weather(seed), seed, UNITS, Tuning.BEACH_FACE_SLOPE);
    }

    /**
     * Test that the banks added at the end of the beach leave the first ones as they were, day after day: a game in
     * progress keeps the beach it knows. Only the two ends, that lead to other banks, change.
     */
    @Test
    void testAdded()
    {
        final Weather weather = new Weather(SEED);
        final Sandbanks before = new Sandbanks(weather, SEED, SeaTuning.SEA_BANKS, Tuning.BEACH_FACE_SLOPE);
        final Sandbanks after = create(SEED);
        for (final int day : new int[] {0, 1, 40, 200})
        {
            final Beach old = before.at(day);
            final Beach beach = after.at(day);
            final int first = Spot.TOWN.getFirst();
            final double moved = Spot.TOWN.getLeft();
            assertEquals(old.getBanks(), beach.getBanks().subList(first, first + SeaTuning.SEA_BANKS));
            assertEquals(old.getStart() + moved, beach.getStart());
            for (double x = Tuning.BEACH_UNIT_WIDTH; x < old.getLength() - Tuning.BEACH_UNIT_WIDTH; x += 37.0)
            {
                for (double y = -20.0; y < Tuning.BEACH_OUTER_LINE; y += 19.0)
                {
                    assertEquals(old.depth(x, y), beach.depth(x + moved, y), 1.0E-9);
                }
            }
        }
    }

    /**
     * Get the beach after days of the same power.
     * 
     * @param power The power, in kilowatts per meter.
     * @param days The number of days.
     * @return The beach.
     */
    private static Beach run(double power, int days)
    {
        Beach beach = Beach.first(SEED, UNITS, Tuning.BEACH_FACE_SLOPE);
        for (int day = 0; day < days; day++)
        {
            beach = beach.next(SEED, day, power);
        }
        return beach;
    }

    /**
     * Test that one seed gives one beach on any day, whatever the order of the questions, and that two seeds differ.
     */
    @Test
    void testSameSeed()
    {
        final Sandbanks sandbanks = create(SEED);
        final int day = 100;

        assertEquals(create(SEED).at(day).getBanks(), sandbanks.at(day).getBanks());
        assertEquals(create(SEED).at(3).getBanks(), sandbanks.at(3).getBanks());
        assertNotEquals(sandbanks.at(day).getBanks(), sandbanks.at(day + 1).getBanks());
        assertNotEquals(create(SEED + 1L).at(0).getBanks(), sandbanks.at(0).getBanks());
        assertEquals(UNITS, sandbanks.at(0).getBanks().size());
    }

    /**
     * Test that ten days of storm move every bar out and straighten it.
     */
    @Test
    void testStorms()
    {
        for (final Bank bank : run(1.5 * Tuning.BANK_POWER_FULL, 10).getBanks())
        {
            assertEquals(Tuning.BANK_DISTANCE_MAX, bank.distance(), 15.0);
            assertEquals(Tuning.BANK_CREST_MAX, bank.crest(), 0.2);
            assertEquals(0.0, bank.shape(), 0.15);
        }
    }

    /**
     * Get how much the edge of the water of a beach is curved at mean sea level.
     * 
     * @param beach The beach.
     * @return The distance from its deepest bay to its farthest horn, in meters.
     */
    private static double curve(Beach beach)
    {
        final double[] line = IntStream.range(0, (int) beach.getLength())
                                       .mapToDouble(x -> beach.waterline(x, 0.0))
                                       .toArray();
        return Arrays.stream(line).max().orElseThrow() - Arrays.stream(line).min().orElseThrow();
    }

    /**
     * Test that a storm straightens the shore as it straightens the bars, but for a few meters, that a moderate swell
     * curves it, and that a calm fills the bays again.
     */
    @Test
    void testShore()
    {
        final double storm = curve(run(1.5 * Tuning.BANK_POWER_FULL, 10));
        final double swell = curve(run(3.0 * Tuning.BANK_POWER_CALM, 40));
        final double calm = curve(run(Tuning.BANK_POWER_CALM / 5.0, 60));

        assertTrue(storm > 2.0 && storm <= 2.0 * Tuning.SHORE_WANDER, "storm " + storm);
        assertTrue(swell > Tuning.SHORE_BAY / 2.0 + storm, "swell " + swell);
        assertTrue(calm < swell - Tuning.SHORE_BAY / 3.0, "calm " + calm);
    }

    /**
     * Test that the same seed and the same day give the same bed at every place, and that it moves a little from a day
     * to the next one.
     */
    @Test
    void testSameBed()
    {
        final Beach beach = create(SEED).at(60);
        final Beach same = create(SEED).at(60);
        final Beach next = create(SEED).at(61);
        double most = 0.0;
        for (double x = 0.0; x < beach.getLength(); x += 7.0)
        {
            assertEquals(beach.waterline(x, 0.3), same.waterline(x, 0.3));
            assertEquals(beach.depth(x, 150.0), same.depth(x, 150.0));
            most = Math.max(most, Math.abs(beach.waterline(x, 0.3) - next.waterline(x, 0.3)));
        }
        assertTrue(most > 0.1 && most < 10.0, "moved " + most);
    }

    /**
     * Test that forty calm days weld every bar to the beach, and leave it nearly straight.
     */
    @Test
    void testCalm()
    {
        final Beach first = Beach.first(SEED, UNITS, Tuning.BEACH_FACE_SLOPE);
        final Beach last = run(Tuning.BANK_POWER_CALM / 5.0, 40);
        for (int unit = 0; unit < UNITS; unit++)
        {
            final Bank bank = last.getBanks().get(unit);
            assertEquals(Tuning.BANK_DISTANCE_MIN, bank.distance(), 35.0);
            assertEquals(Tuning.BANK_CREST_MIN, bank.crest(), 0.4);
            assertTrue(bank.shape() < Math.max(first.getBanks().get(unit).shape(), 0.2));
        }
    }

    /**
     * Test that the banks of a beach differ on any day, months after the first one.
     */
    @Test
    void testBanksDiffer()
    {
        final Sandbanks sandbanks = create(SEED);
        for (final int day : new int[] {100, 400, 700})
        {
            final double[] shapes = sandbanks.at(day).getBanks().stream().mapToDouble(Bank::shape).sorted().toArray();
            assertTrue(shapes[UNITS - 1] - shapes[0] > Tuning.BANK_CHANCE_SHAPE);
        }
    }

    /**
     * Test that a moderate steady swell builds the shape of every bar, but those between two spots, always straight.
     */
    @Test
    void testBuild()
    {
        final List<Bank> banks = run(3.0 * Tuning.BANK_POWER_CALM, 40).getBanks();
        for (int unit = 0; unit < UNITS; unit++)
        {
            assertEquals(!Landmark.isAt(unit), banks.get(unit).shape() > 0.6);
        }
    }

    /**
     * Test the banks over the years and many seeds: better formed in spring and autumn than in the middle of winter,
     * the closest and the shallowest in the last month of summer.
     */
    @Test
    void testSeasons()
    {
        final int months = Tuning.CALENDAR_MONTHS;
        final double[] shape = new double[months + 1];
        final double[] distance = new double[months + 1];
        final double[] crest = new double[months + 1];
        final Set<PeelSide> sides = EnumSet.noneOf(PeelSide.class);
        for (int seed = 0; seed < SEEDS; seed++)
        {
            final Sandbanks sandbanks = create(seed);
            for (int day = 0; day < YEARS * Calendar.DAYS_PER_YEAR; day++)
            {
                for (final Bank bank : sandbanks.at(day).getBanks())
                {
                    shape[Calendar.month(day)] += bank.shape();
                    distance[Calendar.month(day)] += bank.distance();
                    crest[Calendar.month(day)] += bank.crest();
                    sides.add(bank.side());
                }
            }
        }
        final double winter = shape[Season.WINTER.getFirstMonth() % months + 1];
        double spring = 0.0;
        double autumn = 0.0;
        for (int month = 0; month < Season.MONTHS; month++)
        {
            spring += shape[Season.SPRING.getFirstMonth() + month] / Season.MONTHS;
            autumn += shape[Season.AUTUMN.getFirstMonth() + month] / Season.MONTHS;
        }
        assertTrue(spring > winter);
        assertTrue(autumn > winter);
        final int late = Season.AUTUMN.getFirstMonth() - 1;
        for (int month = 1; month <= months; month++)
        {
            assertTrue(distance[late] <= distance[month]);
            assertTrue(crest[late] <= crest[month]);
        }
        assertEquals(EnumSet.allOf(PeelSide.class), sides);
    }

    /**
     * Test the surf of a year on the beach, with its tide and its wind: an onshore wind from moderate is always bad,
     * and the days without it are good or bad.
     */
    @Test
    void testSurf()
    {
        final Weather weather = new Weather(SEED);
        final Sandbanks sandbanks = new Sandbanks(weather, SEED, UNITS, Tuning.BEACH_FACE_SLOPE);
        final Set<BreakZone> zones = EnumSet.noneOf(BreakZone.class);
        int good = 0;
        int bad = 0;
        for (int day = 0; day < Calendar.DAYS_PER_YEAR; day++)
        {
            for (final Slot slot : Slot.values())
            {
                final Conditions conditions = weather.at(day, slot);
                final Wind wind = conditions.wind();
                final double level = Tide.level(Calendar.time(day, slot) + slot.getDuration() / 2.0);
                for (int unit = 0; unit < UNITS; unit++)
                {
                    final BreakReport report = sandbanks.at(day)
                                                        .report(unit,
                                                                conditions.primary(),
                                                                level,
                                                                wind,
                                                                Tuning.SURFER_SPEED);
                    zones.add(report.zone());
                    assertTrue(report.rating() >= 0.0 && report.rating() <= 1.0);
                    if (wind.side() == WaveMath.WindSide.ONSHORE && wind.speed() >= Tuning.WIND_MODERATE)
                    {
                        assertTrue(report.rating() < RatingBounds.RATING_POOR);
                    }
                    else if (wind.speed() < Tuning.WIND_MODERATE)
                    {
                        good += report.rating() >= RatingBounds.RATING_GOOD ? 1 : 0;
                        bad += report.rating() < RatingBounds.RATING_POOR ? 1 : 0;
                    }
                }
            }
        }
        assertEquals(EnumSet.allOf(BreakZone.class), zones);
        assertTrue(good > 0);
        assertTrue(bad > good);
    }

    /**
     * Test that the values without meaning are refused.
     */
    @Test
    void testRefused()
    {
        final Sandbanks sandbanks = create(SEED);
        final Weather weather = new Weather(SEED);
        assertThrows(IllegalArgumentException.class, () -> sandbanks.at(-1));
        assertThrows(IllegalArgumentException.class, () -> new Sandbanks(weather, SEED, 0, Tuning.BEACH_FACE_SLOPE));
        assertThrows(IllegalArgumentException.class, () -> new Sandbanks(weather, SEED, 1, 0.0));
    }
}
