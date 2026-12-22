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
package com.b3dgs.swellwindow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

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
        return new ScreenTexts(Strings.load(Game.createResources(), language));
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
        for (final FlowRefusal refusal : FlowRefusal.values())
        {
            lines.add(texts.get("refusal", FlowRefusal.WORK_DAY) + " " + texts.get("refusal", refusal));
        }
        for (final Board board : Board.values())
        {
            final String name = texts.get("board", board);
            lines.add(texts.get("equipment.board", name, texts.number(1.25, 2), texts.number(1.25, 2)));
            for (final Slot slot : Slot.values())
            {
                lines.add(texts.get("session.slot", texts.get("slot", slot))
                          + " "
                          + texts.get("session.gear", name, texts.suit(Wetsuit.SUIT_5_4)));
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
    }

    /**
     * Test the decimal mark of another language.
     */
    @Test
    void testDecimal()
    {
        assertEquals("1,5 m", load("fr").unit("meters", 1.5, 1));
    }
}
