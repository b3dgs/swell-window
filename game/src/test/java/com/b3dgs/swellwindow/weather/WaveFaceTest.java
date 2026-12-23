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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Tuning;

/**
 * Test {@link WaveFace}.
 */
final class WaveFaceTest
{
    /** Precision of the factors. */
    private static final double PRECISION = 1.0E-9;

    /**
     * Get the face with a wind.
     * 
     * @param direction The direction, in degrees.
     * @param speed The speed, in knots.
     * @return The face.
     */
    private static WaveFace face(double direction, double speed)
    {
        return WaveFace.of(new Wind(direction, speed));
    }

    /**
     * Test that no wind and a light offshore wind keep the face clean, the offshore wind holding it up.
     */
    @Test
    void testClean()
    {
        assertEquals(new WaveFace(1.0, 0.0, 1.0, 1.0, 0.0), new WaveFace(face(0.0, 0.0).quality(),
                                                                         face(0.0, 0.0).bumps(),
                                                                         face(0.0, 0.0).depthFactor(),
                                                                         face(0.0, 0.0).windowFactor(),
                                                                         Math.abs(face(0.0, 0.0).drift())));
        final WaveFace held = face(180.0, 8.0);
        assertEquals(1.0, held.quality(), PRECISION);
        assertEquals(1.0, held.windowFactor(), PRECISION);
        assertEquals(0.0, held.bumps(), PRECISION);
        assertTrue(held.depthFactor() < 1.0);
    }

    /**
     * Test that an onshore wind crumbles the face: earlier break, bumps, smaller windows.
     */
    @Test
    void testOnshore()
    {
        final WaveFace light = face(0.0, 6.0);
        final WaveFace moderate = face(0.0, Tuning.WIND_MODERATE);

        assertTrue(light.quality() < 1.0 && light.quality() > moderate.quality());
        assertEquals(0.0, moderate.quality(), PRECISION);
        assertEquals(Tuning.FACE_WINDOW_MIN, moderate.windowFactor(), PRECISION);
        assertTrue(moderate.bumps() > light.bumps());
        assertTrue(moderate.depthFactor() > light.depthFactor() && light.depthFactor() > 1.0);
        assertEquals(1.0 + Tuning.FACE_EARLY, face(0.0, 40.0).depthFactor(), PRECISION);
    }

    /**
     * Test that a strong offshore wind makes the break and the take-off late.
     */
    @Test
    void testStrongOffshore()
    {
        final WaveFace strong = face(180.0, 40.0);

        assertEquals(1.0 - Tuning.FACE_OFFSHORE_LOSS, strong.quality(), PRECISION);
        assertEquals(1.0 - Tuning.FACE_LATE, strong.depthFactor(), PRECISION);
        assertTrue(strong.windowFactor() < 1.0);
    }

    /**
     * Test that a cross-shore wind drives the water to the other side and makes bumps.
     */
    @Test
    void testCrossShore()
    {
        final WaveFace cross = face(90.0, 15.0);

        assertTrue(cross.drift() < 0.0);
        assertEquals(-cross.drift(), face(-90.0, 15.0).drift(), PRECISION);
        assertTrue(cross.bumps() > 0.0);
        assertTrue(cross.quality() > face(0.0, 15.0).quality() && cross.quality() < 1.0);
        assertEquals(1.0, cross.depthFactor(), PRECISION);
    }
}
