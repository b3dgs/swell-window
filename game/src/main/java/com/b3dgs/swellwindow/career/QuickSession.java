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

import java.util.EnumMap;
import java.util.Map;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.body.Character;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Randomness.Use;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearSet;
import com.b3dgs.swellwindow.gear.GearTuning;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.weather.ChosenWeather;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.Sky;
import com.b3dgs.swellwindow.weather.SkyKind;
import com.b3dgs.swellwindow.weather.WaveFace;
import com.b3dgs.swellwindow.weather.Weather;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * The quick session the player sets before it starts (REQ-03), on the beach of {@link Tuning#VIEW_DAY} and with the
 * character of a new game. Until something is changed it is the one of {@link CareerSession#quick(Difficulty)}, its
 * weather with it; then all that is shown is what is played, and stays until the end. What is drawn at random comes
 * from a seed.
 */
public final class QuickSession
{
    /** The values of the day, each at the place of the nearest one of its setting. */
    private final Map<QuickSetting, Double> natural = new EnumMap<>(QuickSetting.class);
    /** The ranks chosen. */
    private final Map<QuickSetting, Integer> ranks = new EnumMap<>(QuickSetting.class);
    /** What draws the sessions at random. */
    private RandomSource random;
    /** The beach of the day, <code>null</code> until it is looked at. */
    private Beach beach;

    /**
     * Create the quick session as it is before the player changes it.
     */
    public QuickSession()
    {
        super();
        final Weather weather = new Weather(Tuning.VIEW_SEED);
        final Conditions day = weather.at(Tuning.VIEW_DAY, Tuning.VIEW_SLOT);
        final double quarter = Tuning.TIDE_PERIOD_HOURS / QuickTuning.TIDE_COUNT;
        final double tide = Tide.hoursSinceHigh(Weather.middle(Tuning.VIEW_DAY, Tuning.VIEW_SLOT)) / quarter;
        put(QuickSetting.SLOT, Tuning.VIEW_SLOT.ordinal());
        put(QuickSetting.SKY, weather.sky(Tuning.VIEW_DAY, Tuning.VIEW_SLOT).kind().ordinal());
        put(QuickSetting.TIDE, tide);
        put(QuickSetting.WATER, day.water());
        put(QuickSetting.BOARD, GearTuning.GEAR_BOARDS.get(0).ordinal());
        put(QuickSetting.SWELL_HEIGHT, day.primary().height());
        put(QuickSetting.SWELL_PERIOD, day.primary().period());
        put(QuickSetting.SWELL_DIRECTION, day.primary().direction());
        put(QuickSetting.WIND_SPEED, day.wind().speed());
        put(QuickSetting.WIND_DIRECTION, day.wind().direction());
        reset();
        seed(Tuning.VIEW_SEED);
    }

    /**
     * Put a value of the day.
     * 
     * @param setting The setting.
     * @param value The value.
     */
    private void put(QuickSetting setting, double value)
    {
        natural.put(setting, Double.valueOf(value));
    }

    /**
     * Get the rank of the value of the day.
     * 
     * @param setting The setting.
     * @return The rank.
     */
    private int getNatural(QuickSetting setting)
    {
        return setting.getRank(natural.get(setting).doubleValue());
    }

    /**
     * Go back to the session as it is before any change.
     */
    public void reset()
    {
        for (final QuickSetting setting : QuickSetting.values())
        {
            choose(setting, getNatural(setting));
        }
    }

    /**
     * Start again what draws the sessions at random.
     * 
     * @param seed The seed: the same gives the same sessions.
     */
    public void seed(long seed)
    {
        random = Randomness.stream(seed, Use.QUICK, 0L);
    }

    /**
     * Draw a whole session at random. A swell too big for the rest is lowered until its waves break within reach.
     */
    public void draw()
    {
        for (final QuickSetting setting : QuickSetting.values())
        {
            choose(setting, random.nextInt(setting.getCount()));
        }
        while (isTooBig() && getRank(QuickSetting.SWELL_HEIGHT) > 0)
        {
            choose(QuickSetting.SWELL_HEIGHT, getRank(QuickSetting.SWELL_HEIGHT) - 1);
        }
    }

    /**
     * Choose a value.
     * 
     * @param setting The setting.
     * @param rank The rank of the value, from 0.
     * @throws IllegalArgumentException If the setting has no such rank.
     */
    public void choose(QuickSetting setting, int rank)
    {
        ranks.put(setting, Integer.valueOf(Check.range(rank, 0, setting.getCount() - 1, setting.name())));
    }

    /**
     * Get the value chosen.
     * 
     * @param setting The setting.
     * @return Its rank, from 0.
     */
    public int getRank(QuickSetting setting)
    {
        return ranks.get(setting).intValue();
    }

    /**
     * Get a value.
     * 
     * @param setting The setting.
     * @param rank Its rank, from 0.
     * @return The value in the unit of the setting, exactly the one of the day at its place.
     */
    public double getValue(QuickSetting setting, int rank)
    {
        return rank == getNatural(setting) ? natural.get(setting).doubleValue() : setting.getValue(rank);
    }

    /**
     * Get the value chosen.
     * 
     * @param setting The setting.
     * @return The value, in the unit of the setting.
     */
    private double getValue(QuickSetting setting)
    {
        return getValue(setting, getRank(setting));
    }

    /**
     * Check if nothing is changed.
     * 
     * @return <code>true</code> for the session as it is before any change.
     */
    public boolean isNatural()
    {
        for (final QuickSetting setting : QuickSetting.values())
        {
            if (getRank(setting) != getNatural(setting))
            {
                return false;
            }
        }
        return true;
    }

    /**
     * Get the slot chosen.
     * 
     * @return The slot.
     */
    private Slot getSlot()
    {
        return Slot.values()[getRank(QuickSetting.SLOT)];
    }

    /**
     * Get the wind chosen.
     * 
     * @return The wind.
     */
    public Wind getWind()
    {
        return new Wind(getValue(QuickSetting.WIND_DIRECTION), getValue(QuickSetting.WIND_SPEED));
    }

    /**
     * Get the suit of the water chosen.
     * 
     * @return The suit, any of the table: a quick session has them all.
     */
    public Wetsuit getSuit()
    {
        return Wetsuit.forWater(getValue(QuickSetting.WATER));
    }

    /**
     * Get the sky of a kind.
     * 
     * @param kind The kind.
     * @return The sky, of that kind.
     */
    static Sky getSky(SkyKind kind)
    {
        final double strength = QuickTuning.SKY_STRENGTH;
        return switch (kind)
        {
            case CLEAR -> Sky.CLEAR;
            case FOG -> new Sky(strength, 0.0, 0.0, 0.0);
            case HAZE_SEA -> new Sky(0.0, strength, 0.0, 0.0);
            case HAZE_LAND -> new Sky(0.0, 0.0, strength, 0.0);
            case HAZE_BOTH -> new Sky(0.0, strength, strength, 0.0);
            case RAIN_LIGHT -> new Sky(0.0, 0.0, 0.0, QuickTuning.RAIN_LIGHT);
            case RAIN_STEADY -> new Sky(0.0, 0.0, 0.0, QuickTuning.RAIN_STEADY);
        };
    }

    /**
     * Get the weather chosen.
     * 
     * @return The weather.
     */
    private ChosenWeather getWeather()
    {
        final double hours = Tide.hoursSinceHigh(Weather.middle(Tuning.VIEW_DAY, getSlot()));
        final double wanted = getValue(QuickSetting.TIDE) * Tuning.TIDE_PERIOD_HOURS / QuickTuning.TIDE_COUNT;
        // the nearest tide as it is wanted, before or after
        final double shift = Math.IEEEremainder(wanted - hours, Tuning.TIDE_PERIOD_HOURS);
        return new ChosenWeather(new Swell(getValue(QuickSetting.SWELL_HEIGHT),
                                           getValue(QuickSetting.SWELL_PERIOD),
                                           getValue(QuickSetting.SWELL_DIRECTION)),
                                 getWind(),
                                 getSky(SkyKind.values()[getRank(QuickSetting.SKY)]),
                                 getValue(QuickSetting.WATER),
                                 shift * Calendar.SECONDS_PER_HOUR);
    }

    /**
     * Check if the waves would break farther out than the surfer can go along a good part of the beach.
     * 
     * @return <code>true</code> if so: few of them could be caught.
     */
    public boolean isTooBig()
    {
        if (beach == null)
        {
            beach = new Sandbanks(new Weather(Tuning.VIEW_SEED),
                                  Tuning.VIEW_SEED,
                                  Tuning.BEACH_UNITS,
                                  Tuning.BEACH_FACE_SLOPE).at(Tuning.VIEW_DAY);
        }
        final ChosenWeather weather = getWeather();
        final double height = WaveMath.breakingHeight(weather.swell().height(), weather.swell().period());
        final double depth = WaveMath.breakingDepth(height) * WaveFace.of(weather.wind()).depthFactor();
        final double level = Tide.level(Weather.middle(Tuning.VIEW_DAY, getSlot()) + weather.tideShift());
        int far = 0;
        int places = 0;
        for (double x = 0.0; x < beach.getLength(); x += QuickTuning.REACH_STEP)
        {
            final double line = beach.breakLine(x, depth, level);
            places++;
            if (line > Surfer.limitAcross(line))
            {
                far++;
            }
        }
        return far > QuickTuning.REACH_PART * places;
    }

    /**
     * Create the session to play.
     * 
     * @param difficulty The difficulty.
     * @return The session, in no game.
     */
    public CareerSession create(Difficulty difficulty)
    {
        final CareerSession session;
        if (isNatural())
        {
            session = CareerSession.quick(difficulty);
        }
        else
        {
            session = CareerSession.of(Tuning.VIEW_SEED,
                                       Tuning.VIEW_DAY,
                                       getSlot(),
                                       GearSet.complete(Board.values()[getRank(QuickSetting.BOARD)],
                                                        getSuit(),
                                                        getValue(QuickSetting.WATER)),
                                       Character.initial(),
                                       getValue(QuickSetting.WATER))
                                   .with(difficulty)
                                   .with(getWeather());
        }
        return session;
    }
}
