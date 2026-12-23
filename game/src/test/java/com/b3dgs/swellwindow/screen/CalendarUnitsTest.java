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
package com.b3dgs.swellwindow.screen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.career.CareerDay;
import com.b3dgs.swellwindow.career.CareerSlot;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.forecast.Forecast;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.settings.HeightUnit;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.settings.TemperatureUnit;
import com.b3dgs.swellwindow.settings.Units;
import com.b3dgs.swellwindow.settings.WindUnit;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Test {@link CalendarScreen} in each unit of the player.
 */
final class CalendarUnitsTest
{
    /** Texts of a slot: its name, the swell, its period, the wind, the air, the water and the tide. */
    private static final int SLOT_TEXTS = 7;
    /** Characters in the column of the speed of the wind. */
    private static final int SPEED_CHARACTERS = 8;
    /** Half of a unit, the most a whole number is away from what it stands for. */
    private static final double HALF = 0.5 + 1.0E-9;
    /** Half of the last decimal of a height in meters. */
    private static final double HALF_TENTH = 0.05 + 1.0E-9;

    /**
     * Get every set of units.
     * 
     * @return The units.
     */
    private static List<Units> getUnits()
    {
        final List<Units> all = new ArrayList<>();
        for (final WindUnit wind : WindUnit.values())
        {
            for (final HeightUnit height : HeightUnit.values())
            {
                for (final TemperatureUnit temperature : TemperatureUnit.values())
                {
                    all.add(new Units(wind, height, temperature));
                }
            }
        }
        return all;
    }

    /**
     * Create a robot on the calendar.
     * 
     * @param language The language.
     * @param units The units.
     * @return The robot.
     */
    private static ScreenRobot open(String language, Units units)
    {
        final ScreenRobot robot = new ScreenRobot(language);
        robot.flow.getSettings().setUnits(units);
        robot.newGame();
        return robot;
    }

    /**
     * Get the number of a text.
     * 
     * @param text The text, its unit after the number or before.
     * @return The number.
     */
    private static double parse(String text)
    {
        return Double.parseDouble(text.replaceAll("[^-0-9.]", ""));
    }

    /**
     * Assert that a height shown is one in meters, within what it is rounded to.
     * 
     * @param meters The height, in meters.
     * @param text The text.
     * @param units The units.
     */
    private static void assertHeight(double meters, String text, Units units)
    {
        if (units.height() == HeightUnit.FEET)
        {
            assertEquals(meters, parse(text) * 0.3048, HALF * 0.3048);
        }
        else
        {
            assertEquals(meters, parse(text), HALF_TENTH);
        }
    }

    /**
     * Assert that a wind shown is one in knots, within what it is rounded to.
     * 
     * @param knots The speed, in knots.
     * @param text The text.
     * @param units The units.
     */
    private static void assertWind(double knots, String text, Units units)
    {
        switch (units.wind())
        {
            case KNOTS -> assertEquals(knots, parse(text), HALF);
            case KILOMETERS -> assertEquals(knots, parse(text) / 1.852, HALF / 1.852);
            default -> assertEquals("F" + Units.beaufort(knots), text);
        }
    }

    /**
     * Test that the calendar shows the same quantities whatever the units: each converted back is the one of the game.
     * 
     * @param units The units.
     */
    @ParameterizedTest
    @MethodSource("getUnits")
    void testSame(Units units)
    {
        try (ScreenRobot robot = open(Strings.REFERENCE, units))
        {
            for (final CareerDay day : robot.flow.getCareer().orElseThrow().calendar())
            {
                robot.click("day-" + (day.day() - robot.flow.getCareer().orElseThrow().getDay()));
                final List<String> texts = robot.getTexts();
                final int first = texts.indexOf("Today and the next ten days") - Slot.values().length * SLOT_TEXTS;
                for (final CareerSlot slot : day.slots())
                {
                    final int start = first + slot.slot().ordinal() * SLOT_TEXTS;
                    assertSlot(texts.subList(start, start + SLOT_TEXTS), slot.forecast(), units);
                }
            }
        }
    }

    /**
     * Assert the texts of a slot.
     * 
     * @param texts The texts.
     * @param forecast Its forecast.
     * @param units The units.
     */
    private static void assertSlot(List<String> texts, Forecast forecast, Units units)
    {
        final boolean warm = units.temperature() == TemperatureUnit.FAHRENHEIT;
        final double tide = Tide.level(Weather.middle(forecast.day(), forecast.slot()));
        int rank = 1;
        assertHeight(forecast.swell().height(), texts.get(rank), units);
        rank++;
        assertEquals(Math.round(forecast.swell().period()) + " s", texts.get(rank));
        rank++;
        assertWind(forecast.wind().speed(), texts.get(rank), units);
        rank++;
        for (final double celsius : new double[]
        {
            forecast.air(), forecast.water()
        })
        {
            final double shown = parse(texts.get(rank));
            assertEquals(celsius, warm ? (shown - 32.0) / 1.8 : shown, HALF);
            rank++;
        }
        assertTrue(parse(texts.get(rank)) >= 0.0);
        assertHeight(tide - Tide.level(getLowest()), texts.get(rank), units);
    }

    /**
     * Get the time of a low water whose depth is the one the model can give at most, near enough for a height shown.
     * 
     * @return The time, in seconds.
     */
    private static double getLowest()
    {
        double lowest = 0.0;
        double time = 0.0;
        for (int day = 0; day < 20 * Calendar.DAYS_PER_YEAR; day++)
        {
            for (final Tide.Water water : Tide.waters(day))
            {
                if (water.level() < lowest)
                {
                    lowest = water.level();
                    time = water.time();
                }
            }
        }
        return time;
    }

    /**
     * Test that every text of the calendar is whole and none over another, in every unit and every language.
     * 
     * @param units The units.
     */
    @ParameterizedTest
    @MethodSource("getUnits")
    void testReadable(Units units)
    {
        for (final String language : Strings.LANGUAGES)
        {
            try (ScreenRobot robot = open(language, units))
            {
                robot.assertReadable(language + units);
                robot.click("day-" + Tuning.FORECAST_HORIZON);
                robot.assertReadable(language + units);
                robot.click("tab-equipment");
                robot.assertReadable(language + units);
                robot.click("tab-character");
                robot.assertReadable(language + units);
            }
        }
    }

    /**
     * Test the longest texts over the days of a year, the storms of winter included, in the units that take the most
     * room.
     */
    @Test
    void testYear()
    {
        final Units longest = new Units(WindUnit.KILOMETERS, HeightUnit.FEET, TemperatureUnit.FAHRENHEIT);
        try (ScreenRobot robot = open(Strings.REFERENCE, longest);
             ScreenRobot german = open("de", longest.with(WindUnit.BEAUFORT).with(HeightUnit.METERS)))
        {
            for (int day = 0; day < Calendar.DAYS_PER_YEAR; day++)
            {
                robot.assertReadable("km/h, day " + day);
                german.assertReadable("Bft, day " + day);
                robot.click("next-day");
                german.click("next-day");
            }
        }
    }

    /**
     * Test that the fastest wind of the model fits: its column holds three figures and the longest unit.
     */
    @Test
    void testFastest()
    {
        final double fastest = Tuning.SYNOPTIC_SPEED_MAX + 2.0 * Tuning.BREEZE_SEA_SPEED;
        for (final Units units : getUnits())
        {
            final Settings settings = new Settings();
            settings.setUnits(units);
            for (final String language : Strings.LANGUAGES)
            {
                final ScreenTexts texts = new ScreenTexts(Strings.load(Game.createResources(), language), settings);
                assertTrue(texts.wind(fastest).length() <= SPEED_CHARACTERS, texts.wind(fastest));
            }
        }
    }
}
