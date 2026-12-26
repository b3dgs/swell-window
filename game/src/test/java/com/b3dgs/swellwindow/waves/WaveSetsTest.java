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
package com.b3dgs.swellwindow.waves;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.CoastTuning;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.SwellEvent;
import com.b3dgs.swellwindow.sea.Wave;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Test {@link WaveSets}.
 */
final class WaveSetsTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-6;
    /** Seed of the tests of one session. */
    private static final long SEED = 11L;
    /** Sessions of the statistics. */
    private static final int SESSIONS = 200;
    /** A ground swell. */
    private static final Swell GROUND = new Swell(2.0, 15.0, 10.0);
    /** Distance of the storm of the ground swell, in meters. */
    private static final double FAR = 5.0E6;
    /** A wind swell. */
    private static final Swell WIND_SWELL = new Swell(1.0, 7.0, 10.0);
    /** Distance of the storm of the wind swell, in meters. */
    private static final double NEAR = 5.0E5;

    /**
     * Get the sets of a session, checking the small waves between them.
     * 
     * @param sets The waves.
     * @return The waves of each set.
     */
    private static List<List<Wave>> split(WaveSets sets)
    {
        final List<List<Wave>> split = new ArrayList<>();
        for (final Wave wave : sets.getWaves())
        {
            if (wave.set() != Wave.LULL)
            {
                if (wave.set() == split.size())
                {
                    split.add(new ArrayList<>());
                }
                split.get(wave.set()).add(wave);
            }
        }
        return split;
    }

    /**
     * Check the sets of many sessions and get their mean lull.
     * 
     * @param swell The swell.
     * @param distance The distance of the storm, in meters.
     * @return The mean lull, in seconds of session time.
     */
    private static double checkSets(Swell swell, double distance)
    {
        final double height = WaveMath.breakingHeight(swell.height(), swell.period());
        double sum = 0.0;
        int count = 0;
        for (int day = 0; day < SESSIONS; day++)
        {
            Wave last = null;
            for (final List<Wave> set : split(new WaveSets(SEED, day, Slot.DAWN, swell, distance)))
            {
                assertTrue(set.size() >= Tuning.SET_WAVES_MIN && set.size() <= Tuning.SET_WAVES_MAX);
                final double largest = set.stream().mapToDouble(Wave::height).max().orElseThrow() / height;
                assertTrue(largest >= Tuning.SET_LARGEST_MIN - PRECISION);
                assertTrue(largest <= Tuning.SET_LARGEST_MAX + PRECISION);
                for (int i = 1; i < set.size(); i++)
                {
                    assertEquals(swell.period(), set.get(i).time() - set.get(i - 1).time(), PRECISION);
                    assertEquals(swell.period(), set.get(i).played() - set.get(i - 1).played(), PRECISION);
                }
                if (last != null)
                {
                    final double lull = set.get(0).time() - last.time();
                    assertTrue(lull >= Tuning.SET_LULL_MIN - PRECISION && lull <= Tuning.SET_LULL_MAX + PRECISION);
                    sum += lull;
                    count++;
                }
                last = set.get(set.size() - 1);
            }
        }
        return sum / count;
    }

    /**
     * Test the sets over many sessions, and that the lulls of a ground swell are longer than those of a wind swell.
     */
    @Test
    void testSets()
    {
        final double ground = checkSets(GROUND, FAR);
        final double wind = checkSets(WIND_SWELL, NEAR);

        assertTrue(ground > 2.0 * wind);
        assertTrue(ground > checkSets(GROUND, NEAR));
    }

    /**
     * Test that the waves of the lulls are small for a ground swell and nearly as large as the others for a wind swell,
     * and that they come one period apart as played.
     */
    @Test
    void testLulls()
    {
        final double ground = lullHeight(GROUND, FAR);
        final double wind = lullHeight(WIND_SWELL, NEAR);

        assertTrue(ground >= Tuning.SET_LULL_HEIGHT_MIN - PRECISION && ground < 0.4);
        assertTrue(wind <= Tuning.SET_LULL_HEIGHT_MAX + PRECISION && wind > 0.6);
    }

    /**
     * Get the height of the waves of the lulls of a session, checking the time between two waves.
     * 
     * @param swell The swell.
     * @param distance The distance of the storm, in meters.
     * @return The height over the one of the swell.
     */
    private static double lullHeight(Swell swell, double distance)
    {
        final List<Wave> waves = new WaveSets(SEED, 0, Slot.DAWN, swell, distance).getWaves();
        for (int i = 1; i < waves.size(); i++)
        {
            final double apart = waves.get(i).played() - waves.get(i - 1).played();
            assertTrue(apart >= swell.period() / 2.0 - PRECISION && apart <= swell.period() * 1.5 + PRECISION);
        }
        final Wave lull = waves.stream().filter(wave -> wave.set() == Wave.LULL).findFirst().orElseThrow();
        return lull.height() / WaveMath.breakingHeight(swell.height(), swell.period());
    }

    /**
     * Test that the wave in deep water gives the breaking height, with the period and the direction of the swell.
     */
    @Test
    void testSwell()
    {
        for (final Wave wave : new WaveSets(SEED, 0, Slot.DAWN, GROUND, FAR).getWaves())
        {
            assertEquals(wave.height(),
                         WaveMath.breakingHeight(wave.swell().height(), wave.swell().period()),
                         PRECISION);
            assertEquals(GROUND.period(), wave.swell().period());
            assertEquals(GROUND.direction(), wave.swell().direction());
        }
    }

    /**
     * Test that a session is the same for a seed, a day and a slot, and that another one differs.
     */
    @Test
    void testSameSession()
    {
        final List<Wave> waves = new WaveSets(SEED, 5, Slot.DAWN, GROUND, FAR).getWaves();

        assertEquals(waves, new WaveSets(SEED, 5, Slot.DAWN, GROUND, FAR).getWaves());
        assertNotEquals(waves, new WaveSets(SEED + 1L, 5, Slot.DAWN, GROUND, FAR).getWaves());
        assertNotEquals(waves, new WaveSets(SEED, 6, Slot.DAWN, GROUND, FAR).getWaves());
        assertNotEquals(waves, new WaveSets(SEED, 5, Slot.MORNING, GROUND, FAR).getWaves());
    }

    /**
     * Test that the waves between two times are those of the whole session, its ends included and excluded.
     */
    @Test
    void testBetween()
    {
        final WaveSets sets = new WaveSets(SEED, 0, Slot.DAWN, GROUND, FAR);
        final List<Wave> waves = sets.getWaves();
        final double from = waves.get(4).played();
        final double to = waves.get(9).played();

        assertEquals(waves.subList(4, 9), sets.between(from, to));
        assertEquals(waves, sets.between(0.0, Double.MAX_VALUE));
        assertTrue(waves.get(0).time() >= 0.0);
        assertTrue(sets.between(from, from).isEmpty());
    }

    /**
     * Get the waves before a session.
     * 
     * @param sets The waves.
     * @return The waves, by growing time.
     */
    private static List<Wave> before(WaveSets sets)
    {
        return sets.between(-Double.MAX_VALUE, 0.0);
    }

    /**
     * Test that the waves before a session are the same for a seed, a day and a slot, that another one differs, that they
     * reach far enough, and that they have the swell of the session.
     */
    @Test
    void testBeforeSame()
    {
        final List<Wave> before = before(new WaveSets(SEED, 5, Slot.DAWN, GROUND, FAR));

        assertEquals(before, before(new WaveSets(SEED, 5, Slot.DAWN, GROUND, FAR)));
        assertNotEquals(before, before(new WaveSets(SEED + 1L, 5, Slot.DAWN, GROUND, FAR)));
        assertNotEquals(before, before(new WaveSets(SEED, 6, Slot.DAWN, GROUND, FAR)));
        assertNotEquals(before, before(new WaveSets(SEED, 5, Slot.MORNING, GROUND, FAR)));
        assertTrue(before.get(0).played() <= -Tuning.SET_BEFORE_SECONDS + 1.5 * GROUND.period());
        for (final Wave wave : before)
        {
            assertTrue(wave.time() < 0.0 && wave.played() < 0.0);
            assertEquals(wave.height(),
                         WaveMath.breakingHeight(wave.swell().height(), wave.swell().period()),
                         PRECISION);
            assertEquals(GROUND.period(), wave.swell().period());
        }
    }

    /**
     * Test that the waves go on through the start of a session as in it: one period apart as played, within half a
     * period around the sets, and ten times faster in the lulls.
     */
    @Test
    void testBeforeRhythm()
    {
        for (int day = 0; day < SESSIONS; day++)
        {
            for (final Swell swell : List.of(GROUND, WIND_SWELL))
            {
                final WaveSets sets = new WaveSets(SEED, day, Slot.MORNING, swell, FAR);
                final List<Wave> waves = sets.between(-Double.MAX_VALUE, 200.0);
                for (int i = 1; i < waves.size(); i++)
                {
                    final Wave wave = waves.get(i);
                    final Wave last = waves.get(i - 1);
                    final double apart = wave.played() - last.played();
                    final double speed = wave.set() != Wave.LULL && wave.set() == last.set() ? 1.0
                                                                                   : Tuning.CALENDAR_COMPRESSION;
                    assertTrue(apart >= swell.period() / 2.0 - PRECISION && apart <= swell.period() * 1.5 + PRECISION);
                    assertEquals(speed * apart, wave.time() - last.time(), PRECISION);
                }
            }
        }
    }

    /**
     * Test the sets before many sessions: their number of waves, their largest one and their lulls are those of the sets
     * of the sessions, on average too.
     */
    @Test
    void testBeforeSets()
    {
        final double height = WaveMath.breakingHeight(GROUND.height(), GROUND.period());
        double lulls = 0.0;
        double waves = 0.0;
        int count = 0;
        for (int day = 0; day < SESSIONS; day++)
        {
            final WaveSets sets = new WaveSets(SEED, day, Slot.DAWN, GROUND, FAR);
            double next = split(sets).get(0).get(0).time();
            final int first = before(sets).stream().mapToInt(Wave::set).min().orElseThrow();
            for (int number = Wave.BEFORE; number >= first; number--)
            {
                final int current = number;
                final List<Wave> set = before(sets).stream().filter(wave -> wave.set() == current).toList();
                final double largest = set.stream().mapToDouble(Wave::height).max().orElseThrow() / height;
                assertTrue(set.size() >= Tuning.SET_WAVES_MIN && set.size() <= Tuning.SET_WAVES_MAX);
                assertTrue(largest >= Tuning.SET_LARGEST_MIN - PRECISION);
                assertTrue(largest <= Tuning.SET_LARGEST_MAX + PRECISION);
                final double lull = next - set.get(set.size() - 1).time();
                assertTrue(lull >= Tuning.SET_LULL_MIN - PRECISION && lull <= Tuning.SET_LULL_MAX + PRECISION);
                next = set.get(0).time();
                lulls += lull;
                waves += set.size();
                count++;
            }
        }
        assertEquals(checkSets(GROUND, FAR), lulls / count, 20.0);
        assertEquals((Tuning.SET_WAVES_MIN + Tuning.SET_WAVES_MAX) / 2.0, waves / count, 0.2);
    }

    /**
     * Test the session time: the one of each wave, always growing, faster in the lulls.
     */
    @Test
    void testSessionTime()
    {
        final WaveSets sets = new WaveSets(SEED, 0, Slot.DAWN, GROUND, FAR);
        for (final Wave wave : sets.getWaves())
        {
            assertEquals(wave.time(), sets.sessionTime(wave.played()), PRECISION);
        }
        assertEquals(0.0, sets.sessionTime(0.0));
        final double last = sets.getWaves().get(sets.getWaves().size() - 1).played();
        double previous = 0.0;
        for (double played = 1.0; played < last; played += 1.0)
        {
            final double step = sets.sessionTime(played) - previous;
            assertTrue(step >= 1.0 - PRECISION && step <= Tuning.CALENDAR_COMPRESSION + PRECISION);
            previous += step;
        }
    }

    /**
     * Test the waves of the primary swell of a slot, from its storm, or from none for the residual swell.
     */
    @Test
    void testWeather()
    {
        final Weather weather = new Weather(SEED);
        int storms = 0;
        for (int day = 0; day < Calendar.DAYS_PER_YEAR; day++)
        {
            final Swell primary = weather.at(day, Slot.MORNING).primary();
            final double middle = Calendar.time(day, Slot.MORNING) + Slot.MORNING.getDuration() / 2.0;
            double distance = 0.0;
            for (final SwellEvent event : weather.events(day))
            {
                if (event.at(middle).equals(primary))
                {
                    distance = event.distance();
                    storms++;
                }
            }
            assertEquals(new WaveSets(SEED, day, Slot.MORNING, primary, distance).getWaves(),
                         WaveSets.of(SEED, weather, day, Slot.MORNING).getWaves());
        }
        assertTrue(storms > 0 && storms < Calendar.DAYS_PER_YEAR);
    }

    /**
     * Test that the values without meaning are refused.
     */
    @Test
    void testRefused()
    {
        final WaveSets sets = new WaveSets(SEED, 0, Slot.DAWN, GROUND, FAR);
        assertThrows(IllegalArgumentException.class, () -> new WaveSets(SEED, -1, Slot.DAWN, GROUND, FAR));
        assertThrows(IllegalArgumentException.class, () -> new WaveSets(SEED, 0, Slot.DAWN, GROUND, -1.0));
        assertThrows(IllegalArgumentException.class, () -> sets.between(2.0, 1.0));
        assertThrows(IllegalArgumentException.class, () -> sets.between(Double.NaN, 1.0));
        assertThrows(IllegalArgumentException.class, () -> sets.sessionTime(-1.0));
    }

    /**
     * Test that the waves are known after the end of the slot, in sets as before: an oblique swell comes to an end of the
     * coast before it comes to its middle.
     */
    @Test
    void testAfter()
    {
        final WaveSets sets = new WaveSets(SEED, 0, Slot.DAWN, GROUND, FAR);
        double end = 0.0;
        while (sets.sessionTime(end) < Slot.DAWN.getDuration())
        {
            end += 1.0;
        }
        final double after = end + CoastTuning.SET_AFTER_SECONDS;
        double last = end;
        for (final Wave wave : sets.between(end, after))
        {
            assertTrue(wave.played() - last < 2.0 * GROUND.period(), "a gap at " + wave.played());
            last = wave.played();
        }
        assertEquals(after, last, 2.0 * GROUND.period());
    }
}
