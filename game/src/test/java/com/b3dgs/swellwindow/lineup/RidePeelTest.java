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
package com.b3dgs.swellwindow.lineup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.paddle.PaddleWaves;
import com.b3dgs.swellwindow.paddle.RideFoam;
import com.b3dgs.swellwindow.ride.RideSea;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.waves.PaddleWave;
import com.b3dgs.swellwindow.waves.WaveField;

/**
 * Test {@link RidePeel}, and the foam of {@link RideFoam} that comes of it.
 */
final class RidePeelTest
{
    /** Precision of a time, in seconds. */
    private static final double PRECISION = 0.3;

    /**
     * Get the time the break takes from the peak to a place beside it.
     * 
     * @param reading The reading of the wave.
     * @param way The way from the peak, in meters, positive toward the left.
     * @return The time, in seconds.
     */
    private static double peel(LineupReading reading, double way)
    {
        final double x = reading.peak().x();
        return reading.wave().getBreakIn(x + way) - reading.wave().getBreakIn(x);
    }

    /**
     * Test that a formed bank opens to its side, at the peel speed of its report, and not to the other.
     */
    @Test
    void testOpen()
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final LineupReading reading = sea.waitWave(sea.getShoal(), 200.0, 10.0);
        final LineupPeak peak = reading.peak();
        assertTrue(peak.open());
        assertEquals(PeelSide.LEFT, peak.side());
        assertTrue(peak.left() < Tuning.SURFER_SPEED);
        assertTrue(peak.right() > Tuning.SURFER_SPEED);
        assertEquals(40.0 / peak.left(), peel(reading, 40.0), PRECISION);
        assertTrue(peel(reading, -40.0) < peel(reading, 40.0) / 2.0);
    }

    /**
     * Test that a straight bank closes out.
     */
    @Test
    void testClosed()
    {
        final RideSea sea = RideSea.closed();
        final LineupReading reading = sea.waitWave(sea.getShoal(), 200.0, 10.0);
        assertFalse(reading.peak().open());
        assertTrue(peel(reading, 60.0) < 60.0 / Tuning.SURFER_SPEED / 2.0);
    }

    /**
     * Test that a wave held up never breaks before its depth says, that some foam is left, and that doing it again
     * changes nothing.
     */
    @Test
    void testBounds()
    {
        final RideSea sea = RideSea.open(PeelSide.BOTH);
        final WaveField field = sea.getField();
        final Breaker breaker = field.getBreakers().get(0);
        final double[] held = new double[field.getColumns()];
        for (int column = 0; column < held.length; column++)
        {
            held[column] = breaker.getBreakAt(column);
        }
        new RidePeel().follow(field, RideSea.GLASSY);
        for (int column = 0; column < held.length; column++)
        {
            assertEquals(held[column], breaker.getBreakAt(column), 1.0E-9);
        }
        // the field alone, as it writes the times again for the same tide
        field.settle(field.getLevel(), field.getDepthFactor());
        int later = 0;
        for (int column = 0; column < held.length; column++)
        {
            assertTrue(held[column] >= breaker.getBreakAt(column));
            assertTrue(held[column] <= breaker.getEndAt(column));
            later += held[column] > breaker.getBreakAt(column) + 1.0 ? 1 : 0;
        }
        assertTrue(later > held.length / 4, "later " + later);
    }

    /**
     * Test that the waves peel again after a change of the tide.
     */
    @Test
    void testTide()
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final WaveField field = sea.getField();
        final Breaker breaker = sea.waitWave(sea.getShoal(), 200.0, 10.0).wave().getBreaker();
        field.settle(0.1, 1.0);
        final int column = (int) (sea.getShoal() + 50.0) / 2;
        final double alone = breaker.getBreakAt(column);
        sea.advance(RideSea.STEP);
        assertTrue(breaker.getBreakAt(column) > alone + 1.0);
    }

    /**
     * Test that the foam a surfer meets is the one the field shows.
     */
    @Test
    void testFoam()
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final double shoal = sea.getShoal();
        sea.waitWave(shoal, 170.0, 5.0);
        final WaveField field = sea.getField();
        final PaddleWaves foam = new RideFoam(field, RideSea.GLASSY);
        int met = 0;
        int none = 0;
        for (int column = (int) shoal / 2 - 60; column < shoal / 2 + 60; column += 3)
        {
            for (double y = 60.0; y < 240.0; y += 9.0)
            {
                final double at = field.getTime(column, y);
                final int place = column;
                final Optional<Breaker> shown = field.getBreakers()
                                                     .stream()
                                                     .filter(breaker -> field.getSince(breaker, place) < at)
                                                     .filter(breaker -> breaker.isBroken(place, at))
                                                     .findFirst();
                final Optional<PaddleWave> wave = foam.next(field.getX(column), y, field.getPlayed());
                assertEquals(shown.map(breaker -> breaker.getWave().played()), wave.map(PaddleWave::crossing));
                if (shown.isPresent())
                {
                    assertEquals(shown.get().getHeight(column, at), wave.orElseThrow().height(), 0.01);
                    assertEquals(at - field.getSince(shown.get(), column),
                                 wave.get().arrival() - field.getPlayed(),
                                 0.01);
                    met++;
                }
                else
                {
                    none++;
                }
            }
        }
        assertTrue(met > 50, "met " + met);
        assertTrue(none > 50, "none " + none);
    }
}
