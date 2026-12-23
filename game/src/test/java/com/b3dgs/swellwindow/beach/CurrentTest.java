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
package com.b3dgs.swellwindow.beach;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Tide;

/**
 * Test {@link Current}.
 */
final class CurrentTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-9;

    /**
     * Test the strength of the rips over a tide: whole for three hours on both sides of low water, none at high water.
     */
    @Test
    void testRipStrength()
    {
        for (final Tide.Water water : Tide.waters(3))
        {
            if (water.high())
            {
                assertEquals(0.0, Current.ripStrength(water.time()), PRECISION);
            }
            else
            {
                for (double hours = -Tuning.RIP_HOURS + 0.1; hours < Tuning.RIP_HOURS; hours += 0.5)
                {
                    final double time = water.time() + hours * Calendar.SECONDS_PER_HOUR;
                    assertEquals(1.0, Current.ripStrength(time), PRECISION);
                }
                final double later = water.time() + (Tuning.RIP_HOURS + 1.0) * Calendar.SECONDS_PER_HOUR;
                assertTrue(Current.ripStrength(later) < 1.0);
            }
        }
    }

    /**
     * Test the speed of a rip: more with the surf, the channel and the shape, up to its highest.
     */
    @Test
    void testRip()
    {
        final Bank formed = new Bank(150.0, 1.0, 1.0, PeelSide.BOTH, 1.0 + Tuning.RIP_CUT, 0.0);
        final Bank half = new Bank(150.0, 1.0, 1.0, PeelSide.BOTH, 1.0 + Tuning.RIP_CUT / 2.0, 0.0);
        final Bank straight = new Bank(150.0, 1.0, 0.0, PeelSide.BOTH, 1.0 + Tuning.RIP_CUT, 0.0);

        assertEquals(Tuning.RIP_SPEED, Current.rip(formed, Tuning.RIP_HEIGHT), PRECISION);
        assertEquals(Tuning.RIP_SPEED / 2.0, Current.rip(half, Tuning.RIP_HEIGHT), PRECISION);
        assertEquals(0.0, Current.rip(straight, Tuning.RIP_HEIGHT), PRECISION);
        assertEquals(Tuning.RIP_SPEED_MAX, Current.rip(formed, 100.0), PRECISION);
    }

    /**
     * Test the drift of a swell: none straight, to the other side, stronger with the surf.
     */
    @Test
    void testDrift()
    {
        assertEquals(0.0, Current.drift(0.0, 2.0), PRECISION);
        assertTrue(Current.drift(20.0, 2.0) < 0.0);
        assertEquals(-Current.drift(20.0, 2.0), Current.drift(-20.0, 2.0), PRECISION);
        assertTrue(Current.drift(-20.0, 2.0) > Current.drift(-20.0, 1.0));
    }
}
