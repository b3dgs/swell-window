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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.common.Randomness.Use;

/**
 * Test {@link Randomness}.
 */
final class RandomnessTest
{
    /** Numbers drawn for a statistic. */
    private static final int DRAWS = 100_000;
    /** Precision of a statistic. */
    private static final double PRECISION = 0.02;

    /**
     * Test the constructor.
     * 
     * @throws ReflectiveOperationException If the constructor is not found.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        Utility.assertConstructorPrivate(Randomness.class);
    }

    /**
     * Test that a stream is always the same, and that close seeds, uses and indexes all give different ones.
     */
    @Test
    void testStream()
    {
        final Set<Long> firsts = new TreeSet<>();
        int streams = 0;
        for (long seed = -2L; seed <= 2L; seed++)
        {
            for (final Use use : Use.values())
            {
                for (long index = -1L; index <= 3L; index++)
                {
                    final long first = Randomness.stream(seed, use, index).nextLong();
                    assertEquals(first, Randomness.stream(seed, use, index).nextLong());
                    firsts.add(Long.valueOf(first));
                    streams++;
                }
            }
        }
        assertEquals(streams, firsts.size());
    }

    /**
     * Test the mean and the standard deviation of the normal law.
     */
    @Test
    void testNormal()
    {
        final RandomSource random = Randomness.stream(1L, Use.SWELL, 0L);
        double sum = 0.0;
        double squares = 0.0;
        for (int i = 0; i < DRAWS; i++)
        {
            final double value = Randomness.normal(random);
            assertTrue(Double.isFinite(value));
            sum += value;
            squares += value * value;
        }
        assertEquals(0.0, sum / DRAWS, PRECISION);
        assertEquals(1.0, squares / DRAWS, PRECISION);
    }

    /**
     * Test the range and the mean of the even law.
     */
    @Test
    void testEven()
    {
        final RandomSource random = Randomness.stream(1L, Use.SWELL, 0L);
        double sum = 0.0;
        for (int i = 0; i < DRAWS; i++)
        {
            final double value = Randomness.even(random);
            assertTrue(value >= -1.0 && value < 1.0);
            sum += value;
        }
        assertEquals(0.0, sum / DRAWS, PRECISION);
    }
}
