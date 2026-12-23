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
package com.b3dgs.swellwindow.paddle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * Test {@link PaddleSprint}.
 */
final class PaddleSprintTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-6;
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;

    /**
     * Press at a rate for a time.
     * 
     * @param sprint The sprint.
     * @param rate The rate, in presses per second.
     * @param seconds The time, in seconds.
     */
    private static void press(PaddleSprint sprint, double rate, double seconds)
    {
        final long steps = Math.round(seconds / STEP);
        final long every = Math.round(1.0 / rate / STEP);
        for (long i = 0; i < steps; i++)
        {
            sprint.update(STEP);
            if (i % every == 0)
            {
                sprint.press();
            }
        }
    }

    /**
     * Test the rate and the speed: normal without a press, faster with slow presses, whole at the full rate, no more
     * over it.
     */
    @Test
    void testRate()
    {
        assertTrue(Tuning.SPRINT_FACTOR > 1.0);
        final PaddleSprint none = new PaddleSprint();
        none.update(STEP);
        assertEquals(0.0, none.getRate());
        assertEquals(1.0, none.getFactor());

        final PaddleSprint slow = new PaddleSprint();
        press(slow, 2.0, 3.0);
        assertEquals(2.0, slow.getRate(), 1.0 / Tuning.SPRINT_MEMORY_SECONDS);
        assertTrue(slow.getFactor() > 1.0 && slow.getFactor() < Tuning.SPRINT_FACTOR);

        final PaddleSprint full = new PaddleSprint();
        press(full, Tuning.SPRINT_RATE, 3.0);
        assertEquals(Tuning.SPRINT_RATE, full.getRate(), PRECISION);
        assertEquals(Tuning.SPRINT_FACTOR, full.getFactor(), PRECISION);

        press(full, 2.0 * Tuning.SPRINT_RATE, 1.0);
        assertEquals(Tuning.SPRINT_FACTOR, full.getFactor(), PRECISION);
    }

    /**
     * Test that the sprint fades when the presses stop, down to nothing.
     */
    @Test
    void testFade()
    {
        final PaddleSprint sprint = new PaddleSprint();
        press(sprint, Tuning.SPRINT_RATE, 2.0);
        double previous = sprint.getFactor();
        boolean between = false;
        for (double time = 0.0; time < Tuning.SPRINT_MEMORY_SECONDS; time += STEP)
        {
            sprint.update(STEP);
            assertTrue(sprint.getFactor() <= previous);
            previous = sprint.getFactor();
            between |= previous > 1.0 && previous < Tuning.SPRINT_FACTOR;
        }
        assertTrue(between);
        assertEquals(1.0, sprint.getFactor());
    }
}
