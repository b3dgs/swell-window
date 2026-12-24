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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.ride.RideSea;
import com.b3dgs.swellwindow.ride.RideTuning;

/**
 * Test {@link FoamReading}, as {@link RideFoam} gives it.
 */
final class FoamReadingTest
{
    /**
     * Test the foam read all along its way, at each distance from the shore: it is the wave met there, it loses its
     * height toward the shore, and it is the moment to paddle only shortly before it comes.
     */
    @Test
    void testFoam()
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final RideFoam foam = new RideFoam(sea.getField(), RideSea.GLASSY);
        boolean big = false;
        boolean small = false;
        boolean time = false;
        for (int second = 0; second < 90; second++)
        {
            sea.advance(1.0);
            final double played = sea.getField().getPlayed();
            for (double y = 20.0; y < 200.0; y += 10.0)
            {
                final FoamReading reading = foam.foam(sea.getShoal(), y, played).orElse(null);
                assertEquals(foam.next(sea.getShoal(), y, played).orElse(null), reading == null ? null : reading.foam());
                if (reading != null)
                {
                    assertTrue(reading.seconds() > 0.0);
                    assertEquals(reading.foam().height() > RideTuning.FOAM_HEIGHT_MAX, reading.isTooBig());
                    assertTrue(reading.isNear() || !reading.isTime());
                    big |= reading.isTooBig();
                    small |= !reading.isTooBig();
                    time |= reading.isTime();
                }
            }
        }
        assertTrue(big && small && time);
    }

    /**
     * Test that waves that cannot be ridden give nothing.
     */
    @Test
    void testNone()
    {
        assertFalse(PaddleWaves.NONE.foam(0.0, 0.0, 0.0).isPresent());
    }
}
