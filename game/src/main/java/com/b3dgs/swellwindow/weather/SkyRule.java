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
package com.b3dgs.swellwindow.weather;

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Randomness.Use;
import com.b3dgs.swellwindow.common.Slot;

/**
 * The rule of the sky of a slot (REQ-06): from the wind, the temperatures and the swell the {@link Weather} already
 * gives in the middle of the slot, and from two slow draws of the seed: how wet the air of the lows is, which makes
 * spells of rain of a few slots, and how damp the air is over the sea, which makes days with fog and days without.
 */
public final class SkyRule
{
    /** The number of slots of a day. */
    private static final int SLOTS = Slot.values().length;

    /**
     * Get the sky of a slot.
     * 
     * @param weather The weather.
     * @param seed The seed of the weather.
     * @param day The day index, from 0.
     * @param slot The slot.
     * @return The sky.
     * @throws IllegalArgumentException If the day is negative.
     */
    static Sky at(Weather weather, long seed, int day, Slot slot)
    {
        final Conditions conditions = weather.at(day, slot);
        final double time = Weather.middle(day, slot);
        final int rank = day * SLOTS + slot.ordinal();
        final double rain = getRain(weather.synoptic(time), time, draw(seed, Use.SKY_RAIN, rank, AirTuning.RAIN_SLOTS));
        final Sky sky;
        if (rain > 0.0)
        {
            // it washes the salt and the dust out of the air
            sky = new Sky(0.0, 0.0, 0.0, rain);
        }
        else
        {
            final double damp = draw(seed, Use.SKY_DAMP, rank, AirTuning.FOG_SLOTS);
            final double fog = getFog(conditions, slot, damp);
            sky = fog > 0.0 ? new Sky(fog, 0.0, 0.0, 0.0)
                            : new Sky(0.0, getSeaHaze(conditions), getLandHaze(conditions, slot), 0.0);
        }
        return sky;
    }

    /**
     * Get a draw that changes slowly from slot to slot.
     * 
     * @param seed The seed.
     * @param use The use of the draw.
     * @param rank The rank of the slot since day 0.
     * @param slots The slots from a draw to the next one.
     * @return The number, from 0 to 1.
     */
    private static double draw(long seed, Use use, int rank, int slots)
    {
        final int index = rank / slots;
        final double part = rank % slots / (double) slots;
        return Values.lerp(Randomness.stream(seed, use, index).nextDouble(),
                           Randomness.stream(seed, use, index + 1L).nextDouble(),
                           Curve.smooth(part));
    }

    /**
     * Get the rain: it comes with the lows, whose wind is from the ocean and more than light, in winter above all.
     * 
     * @param wind The synoptic wind, without the breezes of the day.
     * @param time The time, for the season, in seconds.
     * @param dry How dry the air of the lows is, from 0 to 1.
     * @return The strength, from 0 to 1.
     */
    static double getRain(Wind wind, double time, double dry)
    {
        final double side = part(StrictMath.cos(StrictMath.toRadians(wind.direction())), 0.0, AirTuning.RAIN_SIDE);
        final double chance = Curve.seasonal(AirTuning.RAIN_WINTER, AirTuning.RAIN_SUMMER, time)
                              * side
                              * part(wind.speed(), AirTuning.RAIN_WIND_LEAST, AirTuning.RAIN_WIND_FULL);
        return grow((chance - dry) / AirTuning.RAIN_DEPTH);
    }

    /**
     * Get the fog: warm damp air over a colder sea, with little wind, before the sun is high.
     * 
     * @param conditions The conditions of the slot.
     * @param slot The slot.
     * @param damp How damp the air is, from 0 to 1.
     * @return The strength, from 0 to 1.
     */
    static double getFog(Conditions conditions, Slot slot, double damp)
    {
        final boolean early = slot == Slot.DAWN || slot == Slot.MORNING;
        final double excess = conditions.air() - conditions.water();
        if (!early || excess <= AirTuning.FOG_EXCESS_LEAST || conditions.wind().speed() >= AirTuning.FOG_WIND_MOST)
        {
            return 0.0;
        }
        final double calm = 1.0 - part(conditions.wind().speed(), AirTuning.FOG_WIND_FULL, AirTuning.FOG_WIND_MOST);
        final double warm = part(excess, AirTuning.FOG_EXCESS_LEAST, AirTuning.FOG_EXCESS_FULL);
        return grow((damp - AirTuning.FOG_DAMP) / (1.0 - AirTuning.FOG_DAMP) * Math.min(calm, warm));
    }

    /**
     * Get the haze over the sea: the salt and the spray of a fresh wind from the ocean, or of a big swell.
     * 
     * @param conditions The conditions of the slot.
     * @return The strength, from 0 to 1.
     */
    static double getSeaHaze(Conditions conditions)
    {
        return grow(Math.max(ramp(conditions.wind().onshore(), AirTuning.SEA_WIND_LEAST, AirTuning.SEA_WIND_FULL),
                             ramp(conditions.height(), AirTuning.SEA_SWELL_LEAST, AirTuning.SEA_SWELL_FULL)));
    }

    /**
     * Get the haze over the land: a warm afternoon or evening whose wind is calm, light, or from the land.
     * 
     * @param conditions The conditions of the slot.
     * @param slot The slot.
     * @return The strength, from 0 to 1.
     */
    static double getLandHaze(Conditions conditions, Slot slot)
    {
        final boolean late = slot == Slot.AFTERNOON || slot == Slot.EVENING;
        final Wind wind = conditions.wind();
        if (!late || wind.onshore() >= AirTuning.LAND_ONSHORE_MOST || wind.speed() >= AirTuning.LAND_WIND_MOST)
        {
            return 0.0;
        }
        return grow(ramp(conditions.air(), AirTuning.LAND_AIR_LEAST, AirTuning.LAND_AIR_FULL));
    }

    /**
     * Get the place of a value from another to a third one, neither kept over 0 nor under 1.
     * 
     * @param value The value.
     * @param from The value for 0.
     * @param to The value for 1.
     * @return The part of the way, negative before its start.
     */
    private static double ramp(double value, double from, double to)
    {
        return (value - from) / (to - from);
    }

    /**
     * Get the place of a value between two others.
     * 
     * @param value The value.
     * @param from The value for 0.
     * @param to The value for 1.
     * @return The part, from 0 to 1.
     */
    public static double part(double value, double from, double to)
    {
        return Curve.clamp(ramp(value, from, to), 0.0, 1.0);
    }

    /**
     * Get the strength of what is there: never so weak that nobody sees it.
     * 
     * @param way How far it is over its start: nothing up to 0, whole from 1 on.
     * @return The strength: 0, or from {@link AirTuning#SKY_LEAST} to 1.
     */
    private static double grow(double way)
    {
        return way <= 0.0 ? 0.0 : Values.lerp(AirTuning.SKY_LEAST, 1.0, Math.min(1.0, way));
    }

    /**
     * Private constructor.
     */
    private SkyRule()
    {
        throw new UnsupportedOperationException();
    }
}
