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
package com.b3dgs.swellwindow.settings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.career.AgendaEvent;
import com.b3dgs.swellwindow.career.Availability;
import com.b3dgs.swellwindow.career.FlowRefusal;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.TimingAid;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.forecast.Forecast;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.log.LogWaves;
import com.b3dgs.swellwindow.screen.log.LogColumn;
import com.b3dgs.swellwindow.screen.log.LogTexts;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.weather.SkyKind;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * Test {@link ScreenTexts}: the texts that depend on the day are all short enough, in each language.
 */
final class ScreenTextsTest
{
    /** Characters of a line of information. */
    private static final int LINE = 70;
    /** Characters of the date of the calendar. */
    private static final int DATE = 30;

    /**
     * Load the texts of a language.
     * 
     * @param language The language.
     * @return The texts.
     */
    private static ScreenTexts load(String language)
    {
        return new ScreenTexts(Strings.load(Game.createResources(), language), new Settings());
    }

    /**
     * Get the conditions of every kind of swell and of wind, in words.
     * 
     * @param texts The texts.
     * @return The conditions.
     */
    private static List<String> getConditions(ScreenTexts texts)
    {
        final List<String> found = new ArrayList<>();
        final List<Tide.Water> tides = Tide.waters(0);
        for (final double period : new double[]
        {
            6.0, 11.0, 18.0
        })
        {
            for (final Wind wind : getWinds())
            {
                final Forecast forecast = new Forecast(0,
                                                       Slot.DAWN,
                                                       0,
                                                       new Swell(1.0, period, 0.0),
                                                       wind,
                                                       15.0,
                                                       15.0,
                                                       tides,
                                                       70.0,
                                                       0.5);
                found.add(texts.conditions(forecast, true));
                found.add(texts.conditions(forecast, false));
                for (final SkyKind sky : SkyKind.values())
                {
                    found.add(texts.conditions(forecast, false, sky));
                }
            }
        }
        return found;
    }

    /**
     * Get a wind of each strength from each side.
     * 
     * @return The winds.
     */
    private static List<Wind> getWinds()
    {
        final List<Wind> winds = new ArrayList<>();
        for (final double direction : new double[]
        {
            0.0, 90.0, 180.0
        })
        {
            for (final double speed : new double[]
            {
                1.0, 6.0, 14.0, 25.0
            })
            {
                winds.add(new Wind(direction, speed));
            }
        }
        return winds;
    }

    /**
     * Test the length of every line that depends on the day or on the gear.
     * 
     * @param language The language.
     */
    @ParameterizedTest
    @ValueSource(strings =
    {
        "en", "fr", "es", "de", "pt", "it"
    })
    void testLengths(String language)
    {
        final ScreenTexts texts = load(language);
        final List<String> lines = new ArrayList<>(getConditions(texts));
        for (final Availability availability : Availability.values())
        {
            for (int lead = 1; lead <= Tuning.FORECAST_HORIZON; lead++)
            {
                lines.add(texts.get("availability", availability) + " " + texts.forecast(lead));
            }
        }
        for (final AgendaEvent event : AgendaEvent.values())
        {
            for (int lead = 1; lead <= Tuning.FORECAST_HORIZON; lead++)
            {
                lines.add(texts.get("event", event) + " " + texts.forecast(lead));
            }
        }
        for (final FlowRefusal refusal : FlowRefusal.values())
        {
            lines.add(texts.get("refusal", FlowRefusal.WORK_DAY) + " " + texts.get("refusal", refusal));
        }
        for (final Board board : Board.values())
        {
            final String name = texts.get("board", board);
            for (final Slot slot : Slot.values())
            {
                lines.add(texts.get("session.slot", texts.get("slot", slot))
                          + " "
                          + texts.get("session.gear", name, texts.suit(Wetsuit.SUIT_5_4)));
                lines.add(texts.get("session.slot", texts.get("slot", slot)) + " " + texts.get("session.check"));
            }
        }
        for (final String line : lines)
        {
            assertTrue(line.length() <= LINE, line);
        }
        for (int day = 0; day < Calendar.DAYS_PER_YEAR; day++)
        {
            assertTrue(texts.date(day).length() <= DATE, texts.date(day));
        }
    }

    /**
     * Test the texts of the reference language.
     */
    @Test
    void testReference()
    {
        final ScreenTexts texts = load(Strings.REFERENCE);
        assertEquals("no-saved-game", ScreenTexts.id(FlowRefusal.NO_SAVED_GAME));
        assertEquals("Tuesday 1 January", texts.date(0));
        assertEquals("45%", texts.percent(0.45));
        assertEquals("4/3 mm", texts.suit(Wetsuit.SUIT_4_3));
        assertEquals("Forecast for tomorrow: very reliable.", texts.forecast(1));
        assertEquals("Forecast 3 days ahead: very reliable.", texts.forecast(3));
        assertEquals("Forecast 4 days ahead: fairly reliable.", texts.forecast(4));
        assertEquals("Forecast 8 days ahead: only a trend.", texts.forecast(8));
        final List<String> conditions = getConditions(texts);
        assertEquals("Short wind swell, no wind, rising tide.", conditions.get(0));
        assertTrue(conditions.contains("Long ground swell, strong offshore wind, falling tide."));
        // the sky takes the place of the tide, except a clear one
        assertTrue(conditions.contains("Short wind swell, strong onshore wind, steady rain."));
        assertTrue(conditions.contains("Mid-period swell, no wind, fog over the sea."));
    }

    /**
     * Test the measures in each unit, rounded to what each shows.
     */
    @Test
    void testUnits()
    {
        final Settings settings = new Settings();
        final ScreenTexts texts = new ScreenTexts(Strings.load(Game.createResources(), Strings.REFERENCE), settings);
        assertEquals(List.of("9 kn", "2.2 m", "2.2", "1.80 m", "12°"), getMeasures(texts));
        settings.setUnits(new Units(WindUnit.KILOMETERS, HeightUnit.FEET, TemperatureUnit.FAHRENHEIT));
        assertEquals(List.of("17 km/h", "7 ft", "7", "5'11\"", "54°"), getMeasures(texts));
        settings.setUnits(Units.DEFAULT.with(WindUnit.BEAUFORT));
        assertEquals(List.of("F3", "2.2 m", "2.2", "1.80 m", "12°"), getMeasures(texts));
        settings.setUnits(Units.DEFAULT.with(HeightUnit.FEET));
        // the inches never reach a foot
        assertEquals("6'0\"", texts.stature(1.825));
        // the way to a place is told by tens of feet, as it is by five meters
        assertEquals("1480 ft", texts.way(450));
        settings.setUnits(Units.DEFAULT);
        assertEquals("450 m", texts.way(450));
    }

    /**
     * Get the texts of a wind, of a swell, of a person and of a temperature.
     * 
     * @param texts The texts.
     * @return The measures.
     */
    private static List<String> getMeasures(ScreenTexts texts)
    {
        return List.of(texts.wind(9.0),
                       texts.height(2.2),
                       texts.heightNumber(2.2),
                       texts.stature(1.8),
                       texts.temperature(12.0));
    }

    /**
     * Test the decimal mark of another language.
     */
    @Test
    void testDecimal()
    {
        assertEquals("1,5 m", load("fr").height(1.5));
    }

    /**
     * Test the durations, each in the units that tell it, and the distances.
     */
    @Test
    void testDuration()
    {
        final ScreenTexts texts = load(Strings.REFERENCE);
        assertEquals("0 s", texts.duration(0.0));
        assertEquals("59 s", texts.duration(59.9));
        assertEquals("1 min", texts.duration(60.0));
        assertEquals("59 min", texts.duration(3599.0));
        assertEquals("1 h 00", texts.duration(3600.0));
        assertEquals("99 h 59", texts.duration(359_999.0));
        assertEquals("100 h", texts.duration(360_000.0));
        assertEquals("80 m", texts.length(80.4));
        assertEquals("4 May", texts.day(Tuning.CAREER_START_DAY));
        final LogTexts log = new LogTexts(texts);
        assertThrows(IllegalArgumentException.class, () -> log.getValue(LogColumn.WIND, 0.0, LogWaves.NONE));
    }

    /**
     * Test that a hint says to tap or to hold as the player chose, and that the dive tells who does it.
     */
    @Test
    void testHints()
    {
        final Settings settings = new Settings();
        final ScreenTexts texts = new ScreenTexts(Strings.load(Game.createResources(), "en"), settings);
        assertEquals(texts.get("hint.tap"), texts.hint(Hint.TAP));
        assertEquals(texts.get("hint.dive"), texts.hint(Hint.DIVE));
        settings.setPaddle(PaddleOption.HOLD);
        assertEquals("Hold to paddle, until the wave lifts you.", texts.hint(Hint.TAP));
        assertEquals(texts.get("hint.dive"), texts.hint(Hint.DIVE));
        assertEquals(texts.get("hint.rest"), texts.hint(Hint.REST));
        settings.setTiming(TimingAid.WIDE);
        assertEquals(texts.get("hint.dive"), texts.hint(Hint.DIVE));
        settings.setTiming(TimingAid.AUTOMATIC);
        assertEquals("Broken wave! You dive under it by yourself.", texts.hint(Hint.DIVE));
    }

    /**
     * Some hints.
     */
    private enum Hint
    {
        /** To tap. */
        TAP,
        /** To dive. */
        DIVE,
        /** To rest. */
        REST
    }
}
