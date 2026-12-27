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
package com.b3dgs.swellwindow.lookout;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Test {@link LookoutEye}: what is far is high in the picture and small, and the eye looks down at the water.
 */
final class LookoutEyeTest
{
    /** Precision of a place, in meters or in pixels. */
    private static final double PRECISION = 1.0E-6;

    /**
     * Test that the farther a place, the higher and the smaller it is, never over the horizon.
     */
    @Test
    void testFar()
    {
        final LookoutEye eye = new LookoutEye();
        double row = eye.toRow(-120.0);
        double scale = eye.getScale(-120.0);
        for (double y = -110.0; y < LookoutTuning.WAVES_FAR; y += 10.0)
        {
            assertTrue(eye.toRow(y) < row, "row at " + y);
            assertTrue(eye.getScale(y) < scale, "scale at " + y);
            row = eye.toRow(y);
            scale = eye.getScale(y);
            assertTrue(row > LookoutTuning.HORIZON);
            assertEquals(y, LookoutEye.toPlace(row), PRECISION);
        }
    }

    /**
     * Test that the edge of the water is seen at about 30 degrees down, in the lower half of the picture, and the sand
     * under it down to the back of the beach.
     */
    @Test
    void testDown()
    {
        final LookoutEye eye = new LookoutEye();
        final double down = Math.toDegrees(Math.atan2(LookoutTuning.EYE_HEIGHT, LookoutTuning.EYE_BACK));
        assertEquals(30.0, down, 2.0);
        assertTrue(eye.toRow(0.0) > LookoutTuning.HEIGHT / 2.0);
        assertTrue(eye.toRow(0.0) < LookoutTuning.HEIGHT);
        assertTrue(LookoutEye.toPlace(LookoutTuning.HEIGHT) < -60.0);
    }

    /**
     * Test the columns: the eye is before the middle one, the right is up the coast, and a pixel tells its place.
     */
    @Test
    void testColumns()
    {
        final LookoutEye eye = new LookoutEye();
        eye.look(1000.0);
        assertEquals(1000.0, eye.getX(), PRECISION);
        assertEquals(LookoutTuning.WIDTH / 2.0, eye.toColumn(1000.0, 50.0), PRECISION);
        assertTrue(eye.toColumn(1100.0, 50.0) > eye.toColumn(1100.0, 400.0));
        assertTrue(eye.toColumn(1100.0, 400.0) > LookoutTuning.WIDTH / 2.0);
        assertEquals(1100.0, eye.toX(eye.toColumn(1100.0, 200.0), 200.0), PRECISION);
    }
}
