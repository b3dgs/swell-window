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

import java.util.ArrayList;
import java.util.List;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.Randomness.Use;

/**
 * The waves of a session, known from its start: sets, their waves one period apart, separated by lulls. A long period
 * and a far storm give distinct sets, with long lulls nearly without waves; a short wind swell gives short lulls with
 * waves nearly as large as the sets. The sets are played at real speed and the lulls compressed
 * {@link Tuning#CALENDAR_COMPRESSION} times. A wave of a lull stands for as many, so that the waves come one period
 * apart as they are played.
 */
public final class WaveSets
{
    /** Waves of the session, by growing time. */
    private final List<Wave> waves = new ArrayList<>();
    /** Changes of speed of the session time, by growing time. */
    private final List<Pace> paces = new ArrayList<>();
    /** The swell. */
    private final Swell swell;
    /** The breaking height of the swell, in meters. */
    private final double height;

    /**
     * Draw the waves of a session.
     * 
     * @param seed The seed of the game.
     * @param day The day index, from 0.
     * @param slot The slot.
     * @param swell The swell in deep water.
     * @param distance The distance of its storm, in meters, 0 for a swell without one.
     * @throws IllegalArgumentException If the day or the distance is negative, or the distance not finite.
     */
    public WaveSets(long seed, int day, Slot slot, Swell swell, double distance)
    {
        Check.range(day, 0, Integer.MAX_VALUE, "day");
        Check.positive(distance, "distance");
        this.swell = swell;
        height = WaveMath.breakingHeight(swell.height(), swell.period());

        final double length = Curve.clamp((swell.period() - Tuning.SET_PERIOD_MIN)
                                          / (Tuning.SET_PERIOD_MAX - Tuning.SET_PERIOD_MIN),
                                          0.0,
                                          1.0);
        final double distinct = Curve.mix(Math.min(1.0, distance / Tuning.SET_DISTANCE_MAX),
                                          length,
                                          Tuning.SET_PERIOD_PART);
        final long index = (long) day * Slot.values().length + slot.ordinal();
        final RandomSource random = Randomness.stream(seed, Use.SETS, index);
        paces.add(new Pace(0.0, 0.0, Tuning.CALENDAR_COMPRESSION));
        double start = random.nextDouble() * drawLull(random, distinct);
        for (int set = 0; start < slot.getDuration(); set++)
        {
            addLull(start, distinct);
            addSet(random, start, set);
            start = lastPace().session() + drawLull(random, distinct);
        }
        addLull(slot.getDuration(), distinct);
    }

    /**
     * Draw the waves of a slot, those of its primary swell.
     * 
     * @param seed The seed of the game.
     * @param weather The weather of the game.
     * @param day The day index, from 0.
     * @param slot The slot.
     * @return The waves.
     * @throws IllegalArgumentException If the day is negative.
     */
    public static WaveSets of(long seed, Weather weather, int day, Slot slot)
    {
        final Swell primary = weather.at(day, slot).primary();
        final double middle = Calendar.time(day, slot) + slot.getDuration() / 2.0;
        final double distance = weather.events(day)
                                       .stream()
                                       .filter(event -> event.at(middle).equals(primary))
                                       .mapToDouble(SwellEvent::distance)
                                       .findFirst()
                                       .orElse(0.0);
        return new WaveSets(seed, day, slot, primary, distance);
    }

    /**
     * Draw the duration of a lull.
     * 
     * @param random The stream.
     * @param distinct How distinct the sets are, from 0 to 1.
     * @return The duration, in seconds of session time.
     */
    private static double drawLull(RandomSource random, double distinct)
    {
        final double part = distinct + Tuning.SET_LULL_SPREAD * Randomness.even(random);
        return Curve.mix(Tuning.SET_LULL_MIN, Tuning.SET_LULL_MAX, Curve.clamp(part, 0.0, 1.0));
    }

    /**
     * Get the waves.
     * 
     * @return The waves of the whole session, by growing time.
     */
    public List<Wave> getWaves()
    {
        return List.copyOf(waves);
    }

    /**
     * Get the waves between two times, found by halves.
     * 
     * @param from The first time since the start of the session, included, in seconds as played.
     * @param to The last time, excluded, in seconds as played.
     * @return The waves that cross the outer line between both, by growing time.
     * @throws IllegalArgumentException If a time is not finite or the last one is before the first.
     */
    public List<Wave> between(double from, double to)
    {
        if (Check.finite(from, "from") > Check.finite(to, "to"))
        {
            throw new IllegalArgumentException("to is before from: " + to);
        }
        return List.copyOf(waves.subList(count(from), count(to)));
    }

    /**
     * Get the session time, which gives the tide and the wind, at a time as played.
     * 
     * @param played The time since the start of the session as played, in seconds.
     * @return The time since the start of the session, in seconds of session time.
     * @throws IllegalArgumentException If the time is negative or not finite.
     */
    public double sessionTime(double played)
    {
        Check.positive(played, "played");
        Pace current = paces.get(0);
        for (final Pace pace : paces)
        {
            if (pace.played() <= played)
            {
                current = pace;
            }
        }
        return current.session() + (played - current.played()) * current.speed();
    }

    /**
     * Count the waves before a time.
     * 
     * @param played The time as played, in seconds.
     * @return The number of waves.
     */
    private int count(double played)
    {
        int low = 0;
        int high = waves.size();
        while (low < high)
        {
            final int middle = (low + high) / 2;
            if (waves.get(middle).played() < played)
            {
                low = middle + 1;
            }
            else
            {
                high = middle;
            }
        }
        return low;
    }

    /**
     * Add the small waves of a lull, from the last set.
     * 
     * @param end The end of the lull, in seconds of session time.
     * @param distinct How distinct the sets are, from 0 to 1.
     */
    private void addLull(double end, double distinct)
    {
        final Pace pace = lastPace();
        final double factor = Curve.mix(Tuning.SET_LULL_HEIGHT_MAX, Tuning.SET_LULL_HEIGHT_MIN, distinct);
        final double step = swell.period() * pace.speed();
        for (double time = pace.session() + step; time <= end - step / 2.0; time += step)
        {
            addWave(time, factor, Wave.LULL);
        }
    }

    /**
     * Add a set, and the changes of speed at its start and its end.
     * 
     * @param random The stream.
     * @param start The time of the first wave, in seconds of session time.
     * @param set The number of the set.
     */
    private void addSet(RandomSource random, double start, int set)
    {
        final Pace lull = lastPace();
        final double played = lull.played() + (start - lull.session()) / lull.speed();
        paces.add(new Pace(start, played, 1.0));

        final int number = Tuning.SET_WAVES_MIN + random.nextInt(Tuning.SET_WAVES_MAX - Tuning.SET_WAVES_MIN + 1);
        final int largest = random.nextInt(number);
        for (int i = 0; i < number; i++)
        {
            final double part = random.nextDouble();
            final double factor;
            if (i == largest)
            {
                factor = Curve.mix(Tuning.SET_LARGEST_MIN, Tuning.SET_LARGEST_MAX, part);
            }
            else
            {
                factor = Curve.mix(1.0 - Tuning.SET_HEIGHT_SPREAD, 1.0 + Tuning.SET_HEIGHT_SPREAD, part);
            }
            addWave(start + i * swell.period(), factor, set);
        }
        final double duration = (number - 1) * swell.period();
        paces.add(new Pace(start + duration, played + duration, Tuning.CALENDAR_COMPRESSION));
    }

    /**
     * Add a wave.
     * 
     * @param time The time, in seconds of session time.
     * @param factor The breaking height over the one of the swell.
     * @param set The number of the set, or {@link Wave#LULL}.
     */
    private void addWave(double time, double factor, int set)
    {
        final Pace pace = lastPace();
        // The breaking height grows with the height in deep water to the power 2 * 0.4.
        final double deep = swell.height() * StrictMath.pow(factor, 1.0 / (2.0 * WaveMath.BREAKING_EXPONENT));
        waves.add(new Wave(time,
                           pace.played() + (time - pace.session()) / pace.speed(),
                           new Swell(deep, swell.period(), swell.direction()),
                           height * factor,
                           set));
    }

    /**
     * Get the last change of speed.
     * 
     * @return The change.
     */
    private Pace lastPace()
    {
        return paces.get(paces.size() - 1);
    }

    /**
     * A change of speed of the session time.
     * 
     * @param session The time, in seconds of session time.
     * @param played The time as played, in seconds.
     * @param speed The seconds of session time in a second played from there.
     */
    private record Pace(double session, double played, double speed)
    {
        // Values only
    }
}
