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
package com.b3dgs.swellwindow.common;

import com.b3dgs.lionengine.RandomSource;

/**
 * The random streams of the simulation. Each use has its own stream for each index (a year, a day), seeded from the
 * seed of the game by a fixed mixing, so that a draw never depends on the order of the questions nor on another use:
 * {@code mix(mix(mix(seed + G) + G * salt) + G * index)}, {@code G} being the golden ratio of 64 bits and {@code mix}
 * the output function of SplitMix64.
 */
public final class Randomness
{
    /** The odd number nearest to 2^64 over the golden ratio. */
    private static final long GOLDEN = 0x9E37_79B9_7F4A_7C15L;
    /** First multiplier of SplitMix64. */
    private static final long FACTOR_1 = 0xBF58_476D_1CE4_E5B9L;
    /** Second multiplier of SplitMix64. */
    private static final long FACTOR_2 = 0x94D0_49BB_1331_11EBL;
    /** Last shift of SplitMix64. */
    private static final int LAST_SHIFT = 31;

    /**
     * Create the stream of a use.
     * 
     * @param seed The seed of the game.
     * @param use The use.
     * @param index The index in the use, as a year or a day.
     * @return The stream, at its start.
     */
    public static RandomSource stream(long seed, Use use, long index)
    {
        return new RandomSource(mix(mix(mix(seed + GOLDEN) + GOLDEN * use.salt) + GOLDEN * index));
    }

    /**
     * Draw a number of the normal law of mean 0 and standard deviation 1, by the method of Box and Muller. It takes two
     * numbers of the stream.
     * 
     * @param random The stream.
     * @return The number.
     */
    public static double normal(RandomSource random)
    {
        final double radius = StrictMath.sqrt(-2.0 * StrictMath.log(1.0 - random.nextDouble()));
        return radius * StrictMath.cos(2.0 * Math.PI * random.nextDouble());
    }

    /**
     * Draw a number evenly between -1 and 1.
     * 
     * @param random The stream.
     * @return The number, from -1 included to 1 excluded.
     */
    public static double even(RandomSource random)
    {
        return 2.0 * random.nextDouble() - 1.0;
    }

    /**
     * Mix the bits of a number.
     * 
     * @param value The number.
     * @return The mixed number.
     */
    public static long mix(long value)
    {
        final long first = (value ^ value >>> 30) * FACTOR_1;
        final long second = (first ^ first >>> 27) * FACTOR_2;
        return second ^ second >>> LAST_SHIFT;
    }

    /**
     * Private constructor.
     */
    private Randomness()
    {
        throw new UnsupportedOperationException();
    }

    /**
     * The uses of the randomness. The salt of a use never changes: it would change every game.
     */
    public enum Use
    {
        /** Swell events of a year. */
        SWELL(1L),
        /** Regimes of the synoptic wind of a year. */
        SYNOPTIC(2L),
        /** Sea breezes of a year. */
        BREEZE(3L),
        /** Drift of the temperatures of a year. */
        TEMPERATURE(4L),
        /** Sandbanks of a day, -1 for the state before day 0. */
        BANK(5L),
        /** Sets of waves of a slot. */
        SETS(6L),
        /** Errors of the forecast of a slot, for a day of lead. */
        FORECAST(7L),
        /** Window of the start of the sea breeze of a day in the forecast. */
        BREEZE_WINDOW(8L),
        /** Foot of the dune, for a turn of its line. */
        DUNE(9L),
        /** Variant of the tile of a cell of the beach. */
        TILE(10L),
        /** Waves that crossed the outer line before a session: an index per slot. */
        SETS_BEFORE(11L),
        /** Random events of the agenda of a day. */
        AGENDA(12L),
        /** Irregularities of the shore of a day, an index per line and day. */
        SHORE(13L),
        /** Wood and seaweed on the sand of a day. */
        LIFE_SAND(20L),
        /** Gulls of a slot: an index per slot. */
        LIFE_GULLS(21L),
        /** Birds over the sea in a slot: an index per slot. */
        LIFE_BIRDS(22L),
        /** Dolphins of a slot: an index per slot. */
        LIFE_DOLPHINS(23L),
        /** Air of the lows, wet or dry: an index per spell of slots. */
        SKY_RAIN(24L),
        /** Damp air over the sea: an index per spell of slots. */
        SKY_DAMP(25L),
        /** Quick sessions drawn at random. */
        QUICK(26L),
        /** Wear and accidents of the equipment, by day and slot. */
        GEAR(27L),
        /** Who comes to a spot on a day: an index per day and spot. */
        CROWD(28L),
        /** The regulars of the coast: an index per person. */
        REGULAR(29L),
        /** Which regulars come to a spot on a day: an index per day and spot. */
        REGULAR_DAY(30L),
        /** What the other surfers of a session do: an index per slot and spot. */
        OTHERS(31L);

        /** Number that tells the use from the others. */
        private final long salt;

        /**
         * Create a use.
         * 
         * @param salt The number that tells the use from the others.
         */
        Use(long salt)
        {
            this.salt = salt;
        }
    }
}
