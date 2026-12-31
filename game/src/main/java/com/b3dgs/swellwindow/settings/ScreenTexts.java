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

import java.util.Locale;
import java.util.Set;
import java.util.function.Function;

import com.b3dgs.lionengine.StringTable;
import com.b3dgs.swellwindow.career.Agenda;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.forecast.Forecast;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearMaterial;
import com.b3dgs.swellwindow.gear.GearModel;
import com.b3dgs.swellwindow.gear.GearPiece;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.weather.SkyKind;

/**
 * The texts of the screens in the language of the player: each comes from the strings files, the numbers written in it.
 * The measures are in the units of the player: whole knots, km/h and forces, tenths of a meter, whole feet and degrees.
 */
public final class ScreenTexts
{
    /** Between two parts of a key. */
    private static final String SEPARATOR = ".";
    /** Between two parts of an identifier. */
    private static final String HYPHEN = "-";
    /** Start of the key of a format. */
    private static final String FORMAT = "format.";
    /** Start of the key of a month. */
    private static final String MONTH = "month.";
    /** Format of a height in meters. */
    private static final String METERS = "meters";
    /** Inches in a foot. */
    private static final int INCHES = 12;
    /** Decimals of the height of a person in meters. */
    private static final int STATURE_DECIMALS = 2;
    /** A whole, in percent. */
    private static final double PERCENT = 100.0;
    /** Meters a way is told by. */
    private static final int ROUND_METERS = 5;
    /** Feet a way is told by. */
    private static final int ROUND_FEET = 10;
    /** Seconds in a minute, and minutes in an hour. */
    private static final int MINUTE = 60;
    /** Number from which the minutes have two digits. */
    private static final int TEN = 10;
    /** Hours from which the minutes do not count any more. */
    private static final int MANY_HOURS = 100;

    /** The hint of a swell, and the key of the size of the sea. */
    private static final String SWELL = "swell";
    /** The hints that say another thing to a player that holds the paddle. */
    private static final Set<String> HELD = Set.of("sprint", "tap", "under", "catch", SWELL, "foam");
    /** The hint of the dive, that says another thing to a player who dives without a press. */
    private static final String DIVE = "dive";

    /** The strings of the language of the system. */
    private final StringTable system;
    /** Loads the strings of a language. */
    private final Function<String, StringTable> loader;
    /** The strings of the language chosen. */
    private StringTable strings;
    /** The language of the strings. */
    private Language language = Language.SYSTEM;
    /** What the player chose, the units among it. */
    private final Settings settings;
    /** The decimal mark. */
    private String mark;

    /**
     * Create the texts in one language, whatever the player chooses.
     * 
     * @param strings The strings of the language.
     * @param settings What the player chose, read at each measure.
     */
    public ScreenTexts(StringTable strings, Settings settings)
    {
        this(strings, settings, code -> strings);
    }

    /**
     * Create the texts in the language chosen.
     * 
     * @param system The strings of the language of the system.
     * @param settings What the player chose, read at each measure.
     * @param loader Loads the strings of a language from its code.
     */
    public ScreenTexts(StringTable system, Settings settings, Function<String, StringTable> loader)
    {
        super();
        this.system = system;
        this.settings = settings;
        this.loader = loader;
        strings = system;
        mark = getMark();
        follow();
    }

    /**
     * Get the decimal mark of the strings.
     * 
     * @return The mark.
     */
    private String getMark()
    {
        return strings.get("format.decimal");
    }

    /**
     * Take the language the player chose. What is already written stays as it is.
     * 
     * @return <code>true</code> if the language changed: all that is shown is to be written again.
     */
    public boolean follow()
    {
        final Language chosen = settings.getLanguage();
        final boolean changed = chosen != language;
        if (changed)
        {
            language = chosen;
            strings = chosen == Language.SYSTEM ? system : loader.apply(chosen.getCode(""));
            mark = getMark();
        }
        return changed;
    }

    /**
     * Get the text of a hint, that follows how the player chose to press.
     * 
     * @param hint The hint.
     * @return The text.
     */
    public String hint(Enum<?> hint)
    {
        final String name = id(hint);
        final String key;
        if (settings.getPaddle() == PaddleOption.HOLD && HELD.contains(name))
        {
            key = name + "-hold";
        }
        else if (settings.getTiming().isDiving() && DIVE.equals(name))
        {
            key = name + "-alone";
        }
        else
        {
            key = name;
        }
        return get("hint." + key);
    }

    /**
     * Get a volume.
     * 
     * @param volume The volume.
     * @return The part in percent, or that there is none.
     */
    public String volume(SoundVolume volume)
    {
        return volume == SoundVolume.OFF ? get("volume.off") : percent(volume.getPart());
    }

    /**
     * Get the name a constant has in the keys and in the sheets.
     * 
     * @param constant The constant.
     * @return Its name in lower case, its words separated by hyphens.
     */
    public static String id(Enum<?> constant)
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
    public String get(String key, String... arguments)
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
    public String get(String group, Enum<?> constant)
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
    public String number(double value, int decimals)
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
    public String unit(String unit, double value, int decimals)
    {
        return get(FORMAT + unit, number(value, decimals));
    }

    /**
     * Get the speed of a wind.
     * 
     * @param knots The speed, in knots.
     * @return The text, in the unit of the player.
     */
    public String wind(double knots)
    {
        final Units units = settings.getUnits();
        return unit(id(units.wind()), units.toWind(knots), 0);
    }

    /**
     * Get the height of a swell or of the tide.
     * 
     * @param meters The height, in meters.
     * @return The text, in the unit of the player.
     */
    public String height(double meters)
    {
        return get(FORMAT + id(settings.getUnits().height()), heightNumber(meters));
    }

    /**
     * Get the height of a swell without its unit, where there is no room for it.
     * 
     * @param meters The height, in meters.
     * @return The text, in the unit of the player.
     */
    public String heightNumber(double meters)
    {
        final Units units = settings.getUnits();
        // a foot is about three tenths of a meter, and a surfer counts them whole
        return number(units.toHeight(meters), units.height() == HeightUnit.FEET ? 0 : 1);
    }

    /**
     * Get a distance on the water.
     * 
     * @param meters The distance, in meters.
     * @return The text, whole, in the unit of the heights of the player.
     */
    public String length(double meters)
    {
        final Units units = settings.getUnits();
        return unit(id(units.height()), units.toHeight(meters), 0);
    }

    /**
     * Get the way to a place, told by round numbers since it changes with each stroke.
     * 
     * @param meters The distance, in meters.
     * @return The text, by five meters or by tens of feet, in the unit of the heights of the player.
     */
    public String way(double meters)
    {
        final Units units = settings.getUnits();
        final int round = units.height() == HeightUnit.FEET ? ROUND_FEET : ROUND_METERS;
        return unit(id(units.height()), (double) Math.round(units.toHeight(meters) / round) * round, 0);
    }

    /**
     * Get a duration.
     * 
     * @param seconds The duration, in seconds.
     * @return The text: the seconds under a minute, the whole minutes under an hour, then the hours and the minutes, or
     *         the hours alone when there are many.
     */
    public String duration(double seconds)
    {
        final long minutes = (long) (seconds / MINUTE);
        final long hours = minutes / MINUTE;
        final String text;
        if (minutes == 0)
        {
            text = unit("seconds", Math.floor(seconds), 0);
        }
        else if (hours == 0)
        {
            text = get(FORMAT + "minutes", Long.toString(minutes));
        }
        else if (hours < MANY_HOURS)
        {
            final long rest = minutes % MINUTE;
            text = get(FORMAT + "hours-minutes", Long.toString(hours), (rest < TEN ? "0" : "") + rest);
        }
        else
        {
            text = get(FORMAT + "hours", Long.toString(hours));
        }
        return text;
    }

    /**
     * Get a text that depends on a number.
     * 
     * @param key The key, whose forms have the number.
     * @param count The number.
     * @return The text.
     */
    public String plural(String key, int count)
    {
        return strings.appendPlural(new StringBuilder(), key, count).toString();
    }

    /**
     * Get the height of a person.
     * 
     * @param meters The height, in meters.
     * @return The text, in meters or in feet and inches.
     */
    public String stature(double meters)
    {
        final Units units = settings.getUnits();
        final String text;
        if (units.height() == HeightUnit.FEET)
        {
            final long inches = Math.round(units.toHeight(meters) * INCHES);
            text = get(FORMAT + "feet-inches", Long.toString(inches / INCHES), Long.toString(inches % INCHES));
        }
        else
        {
            text = unit(METERS, meters, STATURE_DECIMALS);
        }
        return text;
    }

    /**
     * Get a temperature.
     * 
     * @param celsius The temperature, in degrees Celsius.
     * @return The text, in the unit of the player.
     */
    public String temperature(double celsius)
    {
        return unit("degrees", settings.getUnits().toTemperature(celsius), 0);
    }

    /**
     * Get a part of a whole.
     * 
     * @param part The part, from 0 to 1.
     * @return The text, in percent.
     */
    public String percent(double part)
    {
        return unit("percent", part * PERCENT, 0);
    }

    /**
     * Get the identifier of what a piece of equipment is, as in the keys of the texts, the pictures and the files.
     * 
     * @param model The model.
     * @return The identifier, unique among those of its kind.
     */
    public static String modelId(GearModel model)
    {
        return model.name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    /**
     * Get the identifier of what a piece of equipment is, with its kind.
     * 
     * @param model The model.
     * @return The identifier, unique among those of all the kinds.
     */
    public static String kindId(GearModel model)
    {
        // a suit already has its kind in its name
        return model.getKind() == GearKind.SUIT ? modelId(model) : id(model.getKind()) + HYPHEN + modelId(model);
    }

    /**
     * Get the name of the picture of a piece of equipment.
     * 
     * @param piece The piece.
     * @return The identifier of its model, then its material and its color if it is made in several.
     */
    public static String pieceId(GearPiece piece)
    {
        final StringBuilder name = new StringBuilder(kindId(piece.model()));
        if (piece.material() != GearMaterial.PLAIN)
        {
            name.append(HYPHEN).append(id(piece.material()));
        }
        if (piece.color() != GearColor.PLAIN)
        {
            name.append(HYPHEN).append(id(piece.color()));
        }
        return name.toString();
    }

    /**
     * Get the name of what a piece of equipment is.
     * 
     * @param model The model.
     * @return The name, the thickness for a suit.
     */
    public String gear(GearModel model)
    {
        return model instanceof final Wetsuit suit ? suit(suit)
                                                   : get(id(model.getKind()) + SEPARATOR + modelId(model));
    }

    /**
     * Get the thickness of a suit.
     * 
     * @param suit The suit.
     * @return The text.
     */
    public String suit(Wetsuit suit)
    {
        return get("format.suit", Integer.toString(suit.getBody()), Integer.toString(suit.getLimbs()));
    }

    /**
     * Get a date in words.
     * 
     * @param day The day index, from 0.
     * @return The day of the week, the day of the month and the month.
     */
    public String date(int day)
    {
        return get("format.date",
                   get("weekday." + Agenda.weekday(day)),
                   Integer.toString(Calendar.dayOfMonth(day)),
                   get(MONTH + Calendar.month(day)));
    }

    /**
     * Get a day of the year in words.
     * 
     * @param day The day index, from 0.
     * @return The day of the month and the month.
     */
    public String day(int day)
    {
        return get(FORMAT + "day",
                   Integer.toString(Calendar.dayOfMonth(day)),
                   get(MONTH + Calendar.month(day)));
    }

    /**
     * Get what the forecast of a day is worth.
     * 
     * @param lead The days ahead, from 1.
     * @return The text.
     */
    public String forecast(int lead)
    {
        final String text;
        if (lead <= Tuning.SCREEN_SURE_DAYS)
        {
            text = plural("forecast.sure", lead);
        }
        else if (lead <= Tuning.SCREEN_FAIR_DAYS)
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
        return conditions(WaveMath.PeriodClass.of(forecast.swell().period()),
                          forecast.wind().strength(),
                          forecast.wind().side(),
                          rising);
    }

    /**
     * Get the conditions of a slot in words under a sky. A sky that is not clear takes the place of the tide, which the
     * row of the slot already shows.
     * 
     * @param forecast The forecast.
     * @param rising <code>true</code> if the tide rises.
     * @param sky The sky.
     * @return The swell, the wind, and the sky or the tide.
     */
    public String conditions(Forecast forecast, boolean rising, SkyKind sky)
    {
        return conditions(WaveMath.PeriodClass.of(forecast.swell().period()),
                          forecast.wind().strength(),
                          forecast.wind().side(),
                          sky == SkyKind.CLEAR ? tide(rising) : get("sky", sky));
    }

    /**
     * Get conditions in words.
     * 
     * @param swell The class of the period of the swell.
     * @param strength The strength of the wind.
     * @param side The side of the wind.
     * @param rising <code>true</code> if the tide rises.
     * @return The swell, the wind and the tide.
     */
    public String conditions(WaveMath.PeriodClass swell,
                             WaveMath.WindStrength strength,
                             WaveMath.WindSide side,
                             boolean rising)
    {
        return conditions(swell, strength, side, tide(rising));
    }

    /**
     * Get the way of the tide in words.
     * 
     * @param rising <code>true</code> if the tide rises.
     * @return The text.
     */
    private String tide(boolean rising)
    {
        return get(rising ? "tide.rising" : "tide.falling");
    }

    /**
     * Get conditions in words.
     * 
     * @param swell The class of the period of the swell.
     * @param strength The strength of the wind.
     * @param side The side of the wind.
     * @param last What is said last.
     * @return The swell, the wind and what is last.
     */
    private String conditions(WaveMath.PeriodClass swell,
                              WaveMath.WindStrength strength,
                              WaveMath.WindSide side,
                              String last)
    {
        final String end = strength == WaveMath.WindStrength.GLASSY ? "" : SEPARATOR + id(side);
        return get("conditions.slot", get(SWELL, swell), get("wind." + id(strength) + end), last);
    }
}
