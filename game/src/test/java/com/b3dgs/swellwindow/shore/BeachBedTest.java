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
package com.b3dgs.swellwindow.shore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.beach.Bank;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Test {@link BeachBed}.
 */
final class BeachBedTest
{
    /** Side of a cell, in pixels. */
    private static final int CELL = 32;
    /** Rows from the outer limit to the lowest place in view, in pixels. */
    private static final int HEIGHT = 720;
    /** Largest difference of the depths, in meters, where the bar joins the outer bed, far under it elsewhere. */
    private static final double PRECISION = 0.02;
    /** A beach of a game, well formed. */
    private static final Beach BEACH = new Sandbanks(new Weather(11L),
                                                     11L,
                                                     Tuning.BEACH_UNITS,
                                                     Tuning.BEACH_FACE_SLOPE).at(80);

    /** The depths under the pixels of a cell. */
    private final float[] depths = new float[CELL * CELL];
    /** The slopes under the pixels of a cell. */
    private final float[] slopes = new float[CELL * CELL];

    /**
     * Test that the depth under each pixel is the one of the beach there, and that the bounds of a cell hold it.
     */
    @Test
    void testDepth()
    {
        final BeachBed bed = new BeachBed(-CELL, -CELL, 3750 / CELL * CELL, HEIGHT + 2 * CELL);
        bed.take(BEACH, HEIGHT);
        for (int left = -CELL; left < 3600; left += 5 * CELL)
        {
            for (int top = -CELL; top <= HEIGHT; top += CELL)
            {
                bed.read(left, top, CELL, depths, slopes);
                final BeachBed.Range range = bed.range(left, top, CELL);
                for (int pixel = 0; pixel < depths.length; pixel += 7)
                {
                    final double x = (left + pixel % CELL + 0.5) / Tuning.VIEW_SCALE;
                    final double y = (HEIGHT - top - pixel / CELL - 0.5) / Tuning.VIEW_SCALE - Tuning.VIEW_LAND;
                    assertEquals(BEACH.depth(x, y), depths[pixel], PRECISION);
                    assertTrue(depths[pixel] >= range.least() - 1.0E-6 && depths[pixel] <= range.most() + 1.0E-6);
                    assertTrue(slopes[pixel] > 0.0F && slopes[pixel] < 0.05F, "slope " + slopes[pixel]);
                }
            }
        }
    }

    /**
     * Test that the slope is the one of the beach face, for a pixel.
     */
    @Test
    void testSlope()
    {
        final Bank straight = new Bank(250.0, 2.5, 0.0, PeelSide.BOTH, 2.5, 0.0);
        final BeachBed bed = new BeachBed(0, 0, 2 * CELL, HEIGHT);
        bed.take(new Beach(List.of(straight), Tuning.BEACH_FACE_SLOPE), HEIGHT);
        bed.read(0, 480, CELL, depths, slopes);
        for (final float slope : slopes)
        {
            assertEquals(Tuning.BEACH_FACE_SLOPE / Tuning.VIEW_SCALE, slope, 1.0E-5);
        }
    }
}
