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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.RatingBounds;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.SwellEvent;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.Weather;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * Test {@link Forecast}.
 */
final class ForecastTest
{
    /** Seed of the tests of one game. */
    private static final long SEED = 5L;
    /** Seeds of the statistics. */
    private static final int SEEDS = 4;
    /** First target of the statistics, so that every lead has its day. */
    private static final int FIRST = Tuning.FORECAST_HORIZON;
    /** Leads of the proposal of the design, in days. */
    private static final int[] LEADS =
    {
        1, 4, 7
    };
    /**
     * Error of the swell height half of the forecasts stay within, as a part of the height, at the first leads of
     * {@link Tuning#FORECAST_DAYS} (REQ-10; design, PROPOSED).
     */
    private static final List<Double> FORECAST_HEIGHT_TYPICAL = List.of(0.0, 0.05, 0.15, 0.3);
    /**
     * Share of the forecasts with the right side and strength class of the wind, at the first leads of {@link
     * Tuning#FORECAST_DAYS} (REQ-10; design, PROPOSED).
     */
    private static final List<Double> FORECAST_WIND_RIGHT = List.of(1.0, 0.9, 0.6);
    /** Tolerance of the statistics, as a part of the proposal. */
    private static final double TOLERANCE = 0.2;

    /**
     * The errors of the forecasts of a lead over a year and many seeds.
     */
    private static final class Errors
    {
        /** Errors of the height with a ground swell, as a part of it. */
        private final List<Double> ground = new ArrayList<>();
        /** Errors of the height with a shorter swell. */
        private final List<Double> shorter = new ArrayList<>();
        /** Errors of the height with any swell. */
        private final List<Double> height = new ArrayList<>();
        /** Errors of the arrival, in hours. */
        private final List<Double> arrival = new ArrayList<>();
        /** Errors of the arrival of the ground swells. */
        private final List<Double> arrivalGround = new ArrayList<>();
        /** Errors of the water temperature. */
        private final List<Double> water = new ArrayList<>();
        /** Errors of the air temperature. */
        private final List<Double> air = new ArrayList<>();
        /** 1 for a wrong class of wind, 0 for the right one. */
        private final List<Double> wind = new ArrayList<>();

        /**
         * Measure the errors of a lead.
         * 
         * @param lead The lead, in days.
         */
        Errors(int lead)
        {
            for (int seed = 0; seed < SEEDS; seed++)
            {
                final Weather weather = new Weather(seed);
                for (int day = FIRST; day < FIRST + Calendar.DAYS_PER_YEAR; day++)
                {
                    for (final Slot slot : Slot.values())
                    {
                        add(seed, weather, lead, day, slot);
                    }
                }
            }
        }

        /**
         * Get the mean of errors.
         * 
         * @param errors The errors.
         * @return The mean.
         */
        static double mean(List<Double> errors)
        {
            return errors.stream().mapToDouble(Double::doubleValue).average().orElseThrow();
        }

        /**
         * Get the error half of the errors stay within.
         * 
         * @param errors The errors.
         * @return The median.
         */
        static double median(List<Double> errors)
        {
            return errors.stream().sorted().skip(errors.size() / 2).findFirst().orElseThrow().doubleValue();
        }

        /**
         * Get the standard deviation of errors around nothing.
         * 
         * @param errors The errors.
         * @return The standard deviation.
         */
        static double spread(List<Double> errors)
        {
            return Math.sqrt(errors.stream().mapToDouble(error -> error * error).average().orElseThrow());
        }

        /**
         * Add the errors of a forecast.
         * 
         * @param seed The seed.
         * @param weather The weather.
         * @param lead The lead, in days.
         * @param day The day of the target.
         * @param slot The slot of the target.
         */
        private void add(long seed, Weather weather, int lead, int day, Slot slot)
        {
            final Conditions truth = weather.at(day, slot);
            final Forecast forecast = Forecast.of(seed, weather, day - lead, day, slot);
            final double error = Math.abs(forecast.swell().height() / truth.primary().height() - 1.0);
            final double slip = Math.abs(Forecast.arrival(seed, weather, day, slot, lead));
            height.add(Double.valueOf(error));
            arrival.add(Double.valueOf(slip));
            if (weather.primaryEvent(Weather.middle(day, slot)).filter(SwellEvent::isGround).isPresent())
            {
                ground.add(Double.valueOf(error));
                arrivalGround.add(Double.valueOf(slip));
            }
            else
            {
                shorter.add(Double.valueOf(error));
            }
            final boolean right = forecast.wind().side() == truth.wind().side()
                                  && forecast.wind().strength() == truth.wind().strength();
            wind.add(Double.valueOf(right ? 0.0 : 1.0));
            water.add(Double.valueOf(Math.abs(forecast.water() - truth.water())));
            air.add(Double.valueOf(Math.abs(forecast.air() - truth.air())));
        }
    }

    /**
     * Test that the forecast made on the day gives the true conditions.
     */
    @Test
    void testTruth()
    {
        final Weather weather = new Weather(SEED);
        for (int day = 0; day < Calendar.DAYS_PER_YEAR; day++)
        {
            for (final Slot slot : Slot.values())
            {
                final Conditions truth = weather.at(day, slot);
                final Forecast forecast = Forecast.of(SEED, weather, day, day, slot);

                assertEquals(day, forecast.day());
                assertEquals(slot, forecast.slot());
                assertEquals(0, forecast.lead());
                assertEquals(truth.primary(), forecast.swell());
                assertEquals(truth.wind(), forecast.wind());
                assertEquals(truth.air(), forecast.air());
                assertEquals(truth.water(), forecast.water());
            }
        }
    }

    /**
     * Test that the errors grow with the lead and match the proposal of the design: half of the heights within its
     * part, the spread of the arrival, the share of the right classes of wind. Ground swells err less than shorter
     * ones, the water less than the air.
     */
    @Test
    void testErrors()
    {
        Errors previous = new Errors(0);
        assertEquals(0.0, Errors.mean(previous.height));
        for (int i = 0; i < LEADS.length; i++)
        {
            final Errors errors = new Errors(LEADS[i]);
            final double typical = FORECAST_HEIGHT_TYPICAL.get(i + 1).doubleValue();
            assertEquals(typical, Errors.median(errors.height), TOLERANCE * typical);
            final double arrival = ForecastError.ARRIVAL.spread(LEADS[i]);
            assertEquals(arrival, Errors.spread(errors.arrival), TOLERANCE * arrival);
            if (i + 1 < FORECAST_WIND_RIGHT.size())
            {
                final double right = FORECAST_WIND_RIGHT.get(i + 1).doubleValue();
                assertEquals(right, 1.0 - Errors.mean(errors.wind), 0.03);
            }

            assertTrue(Errors.mean(errors.height) > Errors.mean(previous.height));
            assertTrue(Errors.mean(errors.arrival) > Errors.mean(previous.arrival));
            assertTrue(Errors.mean(errors.wind) > Errors.mean(previous.wind));
            assertTrue(Errors.mean(errors.air) > Errors.mean(previous.air));
            assertTrue(Errors.mean(errors.water) > Errors.mean(previous.water));

            assertTrue(Errors.mean(errors.ground) < Errors.mean(errors.shorter));
            assertTrue(Errors.median(errors.ground) < Errors.median(errors.shorter));
            assertTrue(Errors.mean(errors.arrivalGround) < Errors.mean(errors.arrival));
            assertTrue(Errors.mean(errors.water) < Errors.mean(errors.air));
            previous = errors;
        }
    }

    /**
     * Test that the last revisions of the forecast of a target are the smallest.
     */
    @Test
    void testRevisions()
    {
        final Weather weather = new Weather(SEED);
        final double[] height = new double[LEADS.length];
        final double[] wind = new double[LEADS.length];
        for (int day = FIRST; day < FIRST + Calendar.DAYS_PER_YEAR; day++)
        {
            for (int i = 0; i < LEADS.length; i++)
            {
                final Forecast before = Forecast.of(SEED, weather, day - LEADS[i], day, Slot.MORNING);
                final Forecast after = Forecast.of(SEED, weather, day - LEADS[i] + 1, day, Slot.MORNING);
                height[i] += Math.abs(before.swell().height() - after.swell().height());
                wind[i] += Math.abs(before.wind().onshore() - after.wind().onshore());
            }
        }
        assertTrue(height[0] < height[1] && height[1] < height[2]);
        assertTrue(wind[0] < wind[1] && wind[1] < wind[2]);
    }

    /**
     * Test that the tide is exact at every lead.
     */
    @Test
    void testTide()
    {
        final Weather weather = new Weather(SEED);
        for (int lead = 0; lead <= Tuning.FORECAST_HORIZON; lead++)
        {
            for (final Slot slot : Slot.values())
            {
                final Forecast forecast = Forecast.of(SEED, weather, 100 - lead, 100, slot);
                assertEquals(lead, forecast.lead());
                assertEquals(Tide.waters(100), forecast.tides());
                assertEquals(Tide.coefficient(Calendar.time(100, slot) + slot.getDuration() / 2.0),
                             forecast.coefficient());
            }
        }
    }

    /**
     * Test that a seed gives the same forecasts in any order and for two games, and that another seed differs.
     */
    @Test
    void testSameSeed()
    {
        final Weather weather = new Weather(SEED);
        final List<Forecast> forecasts = new ArrayList<>();
        for (int day = 20; day <= 30; day++)
        {
            forecasts.add(Forecast.of(SEED, weather, 20, day, Slot.EVENING));
        }
        final Weather other = new Weather(SEED);
        for (int day = 30; day >= 20; day--)
        {
            assertEquals(forecasts.get(day - 20), Forecast.of(SEED, other, 20, day, Slot.EVENING));
        }
        assertNotEquals(forecasts.get(5), Forecast.of(SEED + 1L, weather, 20, 25, Slot.EVENING));
    }

    /**
     * Test the rating: whatever the swell, an onshore wind from moderate gives a low one, in the forecasts too; a good
     * wind needs a swell, long enough and not too strong.
     */
    @Test
    void testRating()
    {
        final Wind calm = new Wind(0.0, 0.0);
        final double good = Forecast.rate(new Swell(1.5, 13.0, 0.0), calm);

        assertEquals(1.0, good, 1.0E-9);
        assertEquals(0.0, Forecast.rate(new Swell(0.1, 13.0, 0.0), calm));
        assertTrue(Forecast.rate(new Swell(1.5, 7.0, 0.0), calm) < good);
        assertTrue(Forecast.rate(new Swell(6.0, 16.0, 0.0), calm) < good);
        for (double height = 0.5; height < 6.0; height += 0.5)
        {
            for (double direction = -59.0; direction <= 59.0; direction += 29.5)
            {
                final Wind wind = new Wind(direction, Tuning.WIND_MODERATE);
                assertTrue(Forecast.rate(new Swell(height, 14.0, 0.0), wind) < RatingBounds.RATING_POOR);
            }
        }
        final Weather weather = new Weather(SEED);
        int bad = 0;
        for (int day = FIRST; day < Calendar.DAYS_PER_YEAR; day++)
        {
            final Forecast forecast = Forecast.of(SEED, weather, day - 4, day, Slot.AFTERNOON);
            assertEquals(Forecast.rate(forecast.swell(), forecast.wind()), forecast.rating());
            if (forecast.wind().side() == WaveMath.WindSide.ONSHORE
                && forecast.wind().speed() >= Tuning.WIND_MODERATE)
            {
                assertTrue(forecast.rating() < RatingBounds.RATING_POOR);
                bad++;
            }
        }
        assertTrue(bad > 0);
    }

    /**
     * Test that every value is finite and in its physical range at every lead, from the first days of the game.
     */
    @Test
    void testRanges()
    {
        final Weather weather = new Weather(SEED);
        for (int today = 0; today < Calendar.DAYS_PER_YEAR; today++)
        {
            for (int day = today; day <= today + Tuning.FORECAST_HORIZON; day++)
            {
                final Forecast forecast = Forecast.of(SEED, weather, today, day, Slot.DAWN);
                assertTrue(forecast.swell().height() > 0.0 && forecast.swell().height() < 30.0);
                assertTrue(forecast.swell().period() >= Tuning.SWELL_PERIOD_MIN * Tuning.SWELL_TAIL);
                assertTrue(forecast.swell().period() <= Tuning.SWELL_PERIOD_MAX * Tuning.SWELL_FORERUNNER);
                assertTrue(Math.abs(forecast.swell().direction()) < 180.0);
                assertTrue(forecast.wind().speed() >= 0.0 && forecast.wind().speed() < 100.0);
                assertTrue(forecast.air() > -15.0 && forecast.air() < 45.0);
                assertTrue(forecast.water() > 5.0 && forecast.water() < 30.0);
                assertTrue(forecast.rating() >= 0.0 && forecast.rating() <= 1.0);
            }
        }
    }

    /**
     * Test that the classes of the forecast do not name any class of the banks.
     * 
     * @throws IOException If a class cannot be read.
     */
    @Test
    void testNoBanks() throws IOException
    {
        for (final Class<?> type : List.of(Forecast.class, ForecastError.class, BreezeWindow.class))
        {
            try (InputStream input = type.getResourceAsStream(type.getSimpleName() + ".class"))
            {
                final String content = new String(input.readAllBytes(), StandardCharsets.ISO_8859_1);
                assertTrue(content.contains("swellwindow/common/Tuning"));
                for (final String name : List.of("beach/Sandbanks",
                                                 "beach/Beach",
                                                 "beach/Bank",
                                                 "beach/Profile",
                                                 "beach/BreakReport",
                                                 "sea/TideWindow"))
                {
                    assertFalse(content.contains("swellwindow/" + name), name);
                }
            }
        }
    }

    /**
     * Test that a target before the day of the forecast or beyond the horizon is refused.
     */
    @Test
    void testRefused()
    {
        final Weather weather = new Weather(SEED);
        final int beyond = Tuning.FORECAST_HORIZON + 1;
        assertThrows(IllegalArgumentException.class, () -> Forecast.of(SEED, weather, -1, 0, Slot.DAWN));
        assertThrows(IllegalArgumentException.class, () -> Forecast.of(SEED, weather, 0, -1, Slot.DAWN));
        assertThrows(IllegalArgumentException.class, () -> Forecast.of(SEED, weather, 5, 4, Slot.DAWN));
        assertThrows(IllegalArgumentException.class, () -> Forecast.of(SEED, weather, 0, beyond, Slot.DAWN));
    }
}
