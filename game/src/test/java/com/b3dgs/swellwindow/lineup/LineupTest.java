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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.common.Board;
import com.b3dgs.swellwindow.ride.RideSea;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.ride.Rider;

/**
 * Test {@link Lineup}, {@link LineupReading} and {@link LineupPeak}.
 */
final class LineupTest
{
    /** Precision of a place, in meters. */
    private static final double PRECISION = 0.01;
    /** The time at which the wave is read, in seconds. */
    private static final double SECONDS = 12.0;

    /**
     * Read a wave that comes to the peak.
     * 
     * @param sea The sea.
     * @return The reading, of a surfer at the shoal.
     */
    private static LineupReading read(RideSea sea)
    {
        return sea.waitWave(sea.getShoal(), 220.0, SECONDS);
    }

    /**
     * Read the same wave from another place.
     * 
     * @param sea The sea.
     * @param reading The reading of the wave.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @return The reading.
     */
    private static LineupReading move(RideSea sea, LineupReading reading, double x, double y)
    {
        return Lineup.read(sea.getField(), reading.wave().getBreaker(), RideSea.GLASSY, x, y);
    }

    /**
     * Test the peak: the first place to break around the shoal, and its side.
     */
    @Test
    void testPeak()
    {
        for (final PeelSide side : PeelSide.values())
        {
            final RideSea sea = RideSea.open(side);
            final LineupReading reading = read(sea);
            final LineupPeak peak = reading.peak();
            assertEquals(side, peak.side());
            assertTrue(Math.abs(peak.x() - sea.getShoal()) <= RideTuning.LINEUP_SHOAL);
            for (double way = -RideTuning.LINEUP_SHOAL; way <= RideTuning.LINEUP_SHOAL; way += 4.0)
            {
                assertTrue(reading.wave().getBreakIn(sea.getShoal() + way) >= peak.seconds() - PRECISION);
            }
            assertEquals(peak.y(), reading.wave().getBreakPlace(peak.x(), 0.0), PRECISION);
        }
    }

    /**
     * Test the place of a surfer from the peak and from the line where the wave breaks.
     */
    @Test
    void testPlace()
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final LineupReading reading = read(sea);
        final double x = reading.peak().x();
        final double y = reading.peak().y();
        final LineupReading left = move(sea, reading, x + 30.0, y + 50.0);
        assertEquals(30.0, left.along(), PRECISION);
        assertTrue(left.moveX() < 0.0);
        assertTrue(left.isOutside());
        final LineupReading inside = move(sea, reading, x, y - 10.0);
        assertEquals(-10.0, inside.across(), PRECISION);
        assertFalse(inside.isOutside());
        assertFalse(inside.isNear());
        assertTrue(inside.moveY() > 0.0);
        assertThrows(IllegalArgumentException.class, () -> move(sea, reading, x, Double.NaN));
    }

    /**
     * Test the alignment: full at the right place, on the side the wave opens to and beyond the break, none far away.
     */
    @Test
    void testAlignment()
    {
        for (final PeelSide side : new PeelSide[]
        {
            PeelSide.LEFT, PeelSide.RIGHT
        })
        {
            final RideSea sea = RideSea.open(side);
            final LineupReading reading = read(sea);
            final double x = sea.getShoal() + reading.moveX();
            final double y = 220.0 + reading.moveY();
            final LineupReading best = move(sea, reading, x, y);
            assertEquals(1.0, best.getAlignment(), PRECISION);
            assertTrue(best.across() > 0.0);
            assertEquals(side == PeelSide.LEFT, best.along() > 0.0);
            assertTrue(move(sea, reading, x + 10.0, y).getAlignment() < 0.7);
            assertEquals(0.0, move(sea, reading, x + RideTuning.LINEUP_ALONG, y).getAlignment(), PRECISION);
            assertEquals(0.0, move(sea, reading, x, y + 100.0).getAlignment(), PRECISION);
        }
    }

    /**
     * Test that a peak that opens to both sides waits for the surfer on its own side.
     */
    @Test
    void testBoth()
    {
        final RideSea sea = RideSea.open(PeelSide.BOTH);
        final LineupPeak peak = read(sea).peak();
        assertEquals(peak.x() + RideTuning.LINEUP_SHOULDER, peak.getPlace(peak.x() + 1.0), PRECISION);
        assertEquals(peak.x() - RideTuning.LINEUP_SHOULDER, peak.getPlace(peak.x() - 1.0), PRECISION);
    }

    /**
     * Test the next wave: the first one to come, not one that is broken before the surfer nor one too small.
     */
    @Test
    void testNext()
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final double x = sea.getShoal();
        final LineupReading reading = read(sea);
        final LineupReading next = Lineup.next(sea.getField(), RideSea.GLASSY, x, 220.0).orElseThrow();
        assertTrue(next.seconds() > 0.0);
        assertTrue(next.seconds() <= reading.seconds() + PRECISION);
        assertTrue(Lineup.next(sea.getField(), RideSea.GLASSY, x, 220.0, 20.0).isEmpty());
        assertTrue(Lineup.next(sea.getField(), RideSea.GLASSY, x, 60.0)
                         .map(LineupReading::isOutside)
                         .orElse(Boolean.TRUE)
                         .booleanValue());
    }

    /**
     * Test the moment to paddle: near when the wave comes, sooner for a slower surfer.
     */
    @Test
    void testStart()
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final LineupReading far = sea.waitWave(sea.getShoal(), 220.0, SECONDS);
        assertFalse(far.isNear());
        final LineupReading near = sea.waitWave(sea.getShoal(), 220.0, 3.0);
        assertTrue(near.isNear());
        final double strong = near.getStartIn(new Rider(0.1, Board.LONGBOARD, 0.0));
        assertTrue(near.getStartIn(new Rider(0.1, Board.SHORTBOARD, 1.0)) < strong);
        assertTrue(strong < near.seconds());
    }
}
