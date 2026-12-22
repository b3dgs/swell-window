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

import java.util.Locale;

import com.b3dgs.lionengine.StringTable;

/**
 * The texts of the screens in the language of the player: each comes from the strings files, the numbers written in it.
 */
final class ScreenTexts
{
    /** Between two parts of a key. */
    private static final String SEPARATOR = ".";
    /** A whole, in percent. */
    private static final double PERCENT = 100.0;

    /** The texts. */
    private final StringTable strings;
    /** The decimal mark. */
    private final String mark;

    /**
     * Create the texts.
     * 
     * @param strings The strings of the language.
     */
    ScreenTexts(StringTable strings)
    {
        super();
        this.strings = strings;
        mark = strings.get("format.decimal");
    }

    /**
     * Get the name a constant has in the keys and in the sheets.
     * 
     * @param constant The constant.
     * @return Its name in lower case, its words separated by hyphens.
     */
    static String id(Enum<?> constant)
    {
        return constant.name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    /**
     * Get a text.
     * 
     * @param key The key.
     * @param arguments What its placeholders stand for.
     * @return The text.
     */
    String get(String key, String... arguments)
    {
        return strings.append(new StringBuilder(), key, arguments).toString();
    }

    /**
     * Get the text of a constant.
     * 
     * @param group The start of the key.
     * @param constant The constant.
     * @return The text.
     */
    String get(String group, Enum<?> constant)
    {
        return get(group + SEPARATOR + id(constant));
    }

    /**
     * Get a number.
     * 
     * @param value The number.
     * @param decimals The number of decimals.
     * @return The text.
     */
    String number(double value, int decimals)
    {
        return TextFormat.fixed(value, decimals, mark);
    }

    /**
     * Get a number with its unit.
     * 
     * @param unit The end of the key of the format.
     * @param value The number.
     * @param decimals The number of decimals.
     * @return The text.
     */
    String unit(String unit, double value, int decimals)
    {
        return get("format." + unit, number(value, decimals));
    }

    /**
     * Get a part of a whole.
     * 
     * @param part The part, from 0 to 1.
     * @return The text, in percent.
     */
    String percent(double part)
    {
        return unit("percent", part * PERCENT, 0);
    }

    /**
     * Get the thickness of a suit.
     * 
     * @param suit The suit.
     * @return The text.
     */
    String suit(Wetsuit suit)
    {
        return get("format.suit", Integer.toString(suit.getBody()), Integer.toString(suit.getLimbs()));
    }

    /**
     * Get a date in words.
     * 
     * @param day The day index, from 0.
     * @return The day of the week, the day of the month and the month.
     */
    String date(int day)
    {
        return get("format.date",
                   get("weekday." + Agenda.weekday(day)),
                   Integer.toString(Calendar.dayOfMonth(day)),
                   get("month." + Calendar.month(day)));
    }

    /**
     * Get what the forecast of a day is worth.
     * 
     * @param lead The days ahead, from 1.
     * @return The text.
     */
    String forecast(int lead)
    {
        final String text;
        if (lead <= ScreenLayout.FORECAST_SURE_DAYS)
        {
            text = strings.appendPlural(new StringBuilder(), "forecast.sure", lead).toString();
        }
        else if (lead <= ScreenLayout.FORECAST_FAIR_DAYS)
        {
            text = get("forecast.fair", Integer.toString(lead));
        }
        else
        {
            text = get("forecast.trend", Integer.toString(lead));
        }
        return text;
    }

    /**
     * Get the conditions of a slot in words.
     * 
     * @param forecast The forecast.
     * @param rising <code>true</code> if the tide rises.
     * @return The swell, the wind and the tide.
     */
    String conditions(Forecast forecast, boolean rising)
    {
        final WaveMath.WindStrength strength = forecast.wind().strength();
        final String side = strength == WaveMath.WindStrength.GLASSY ? "" : SEPARATOR + id(forecast.wind().side());
        return get("conditions.slot",
                   get("swell", WaveMath.PeriodClass.of(forecast.swell().period())),
                   get("wind." + id(strength) + side),
                   get(rising ? "tide.rising" : "tide.falling"));
    }
}
