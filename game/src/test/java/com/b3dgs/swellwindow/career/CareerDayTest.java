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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.forecast.Forecast;
import com.b3dgs.swellwindow.log.LogScript;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Test {@link CareerDay} and {@link CareerSlot}, what the calendar shows.
 */
final class CareerDayTest
{
    /** Seed of the tests. */
    private static final long SEED = 5L;

    /**
     * Create a career on a free day.
     * 
     * @return The career.
     */
    private static Career free()
    {
        final Career career = new Career(SEED);
        while (career.availability(career.getDay()) != Availability.FREE)
        {
            career.nextDay();
        }
        return career;
    }

    /**
     * Test the days shown: from today to the horizon, each with its date, its availability and its slots.
     */
    @Test
    void testDays()
    {
        final Career career = new Career(SEED);
        final List<CareerDay> days = career.calendar();
        assertEquals(Tuning.FORECAST_HORIZON + 1, days.size());
        for (int lead = 0; lead < days.size(); lead++)
        {
            final CareerDay shown = days.get(lead);
            final int day = career.getDay() + lead;
            assertEquals(day, shown.day());
            assertEquals(Calendar.year(day), shown.year());
            assertEquals(Calendar.month(day), shown.month());
            assertEquals(Calendar.dayOfMonth(day), shown.dayOfMonth());
            assertEquals(Calendar.season(day), shown.season());
            assertEquals(Agenda.weekday(day), shown.weekday());
            assertEquals(career.availability(day), shown.availability());
            assertEquals(Tide.waters(day), shown.tides());
            assertEquals(List.of(Slot.values()), shown.slots().stream().map(CareerSlot::slot).toList());
        }
    }

    /**
     * Test that each slot shows the forecast made today, its tide exact.
     */
    @Test
    void testForecasts()
    {
        final Career career = new Career(SEED);
        final Weather weather = new Weather(SEED);
        for (final CareerDay shown : career.calendar())
        {
            for (final CareerSlot slot : shown.slots())
            {
                final double middle = Weather.middle(shown.day(), slot.slot());
                assertEquals(Forecast.of(SEED, weather, career.getDay(), shown.day(), slot.slot()), slot.forecast());
                assertEquals(Tide.coefficient(middle), slot.forecast().coefficient());
            }
        }
    }

    /**
     * Test that today shows the true weather.
     */
    @Test
    void testToday()
    {
        final Career career = new Career(SEED);
        for (final CareerSlot slot : career.calendar().get(0).slots())
        {
            final Conditions truth = new Weather(SEED).at(career.getDay(), slot.slot());
            final Forecast shown = slot.forecast();
            assertEquals(0, shown.lead());
            assertEquals(truth.primary(), shown.swell());
            assertEquals(truth.wind(), shown.wind());
            assertEquals(truth.air(), shown.air());
            assertEquals(truth.water(), shown.water());
        }
    }

    /**
     * Test the slots past and allowed, before and after the session of a free day. The days ahead have none.
     */
    @Test
    void testSlots()
    {
        final Career career = free();
        assertTrue(career.calendar().get(0).slots().stream().allMatch(CareerSlot::allowed));
        assertTrue(career.calendar().get(0).slots().stream().noneMatch(CareerSlot::past));

        career.startSession(Slot.MORNING, Difficulty.REAL);
        career.endSession(new CareerCost(600.0, 0.5), LogScript.count(600.0));
        final List<CareerDay> days = career.calendar();
        assertEquals(List.of(true, true, false, false),
                     days.get(0).slots().stream().map(CareerSlot::past).toList());
        for (final CareerDay shown : days)
        {
            assertTrue(shown.slots().stream().noneMatch(CareerSlot::allowed));
        }
        assertTrue(days.get(1).slots().stream().noneMatch(CareerSlot::past));
    }

    /**
     * Test that the best slot has the most pips, waves in reach before any other, and that it is the first of several as
     * good.
     */
    @Test
    void testBest()
    {
        for (final CareerDay shown : new Career(SEED).calendar())
        {
            final CareerSlot best = shown.best();
            assertTrue(shown.slots()
                            .stream()
                            .filter(slot -> best.tooBig() || !slot.tooBig())
                            .allMatch(slot -> slot.forecast().getPips() <= best.forecast().getPips()));
        }
        final Forecast dawn = Forecast.of(SEED, new Weather(SEED), 0, 0, Slot.DAWN);
        final Forecast evening = new Forecast(0,
                                              Slot.EVENING,
                                              0,
                                              dawn.swell(),
                                              dawn.wind(),
                                              dawn.air(),
                                              dawn.water(),
                                              dawn.tides(),
                                              dawn.coefficient(),
                                              dawn.rating());
        final CareerDay same = new CareerDay(0,
                                             Availability.FREE,
                                             List.of(new CareerSlot(dawn, false, true, false),
                                                     new CareerSlot(evening, false, true, false)),
                                             null);
        assertEquals(Slot.DAWN, same.best().slot());
    }

    /**
     * Test that nothing of the calendar knows the sandbanks: they are never forecast.
     * 
     * @throws IOException If a class cannot be read.
     */
    @Test
    void testNoBanks() throws IOException
    {
        for (final Class<?> type : List.of(Career.class, CareerDay.class, CareerSlot.class))
        {
            try (InputStream input = type.getResourceAsStream(type.getSimpleName() + ".class"))
            {
                final String content = new String(input.readAllBytes(), StandardCharsets.ISO_8859_1);
                assertTrue(content.contains("swellwindow/forecast/Forecast"));
                for (final String name : List.of("Sandbanks", "Beach", "Bank", "BreakReport"))
                {
                    assertFalse(content.contains("swellwindow/beach/" + name), name);
                }
            }
        }
    }
}
