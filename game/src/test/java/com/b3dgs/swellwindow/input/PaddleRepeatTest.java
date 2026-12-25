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
package com.b3dgs.swellwindow.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.AidTuning;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * Test {@link PaddleRepeat}.
 */
final class PaddleRepeatTest
{
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;

    /** The repeated press. */
    private final PaddleRepeat repeat = new PaddleRepeat();

    /**
     * Count the presses of a paddle that goes down, then stays down.
     * 
     * @param seconds The time, in seconds.
     * @param held <code>true</code> if holding counts.
     * @return The number of presses.
     */
    private int count(double seconds, boolean held)
    {
        int count = 0;
        for (int step = 0; step < seconds * Game.RATE; step++)
        {
            count += repeat.update(STEP, step == 0, held) ? 1 : 0;
        }
        return count;
    }

    /**
     * Test that a paddle held is one press for a player that taps, and presses at its rate for one that holds, under
     * the full sprint, from the very first step.
     */
    @Test
    void testHeld()
    {
        assertEquals(1, count(10.0, false));
        assertTrue(repeat.update(STEP, true, true));
        final double rate = count(10.0, true) / 10.0;
        assertEquals(AidTuning.AID_PADDLE_RATE, rate, 0.11);
        assertTrue(AidTuning.AID_PADDLE_RATE < Tuning.SPRINT_RATE);
    }

    /**
     * Test that the presses of a player that holds count too, without one more just after.
     */
    @Test
    void testTapped()
    {
        assertEquals(1, count(0.2, true));
        assertEquals(1, count(0.2, true));
    }
}
