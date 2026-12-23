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

import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.WaveMath;

/**
 * Test {@link Profile}.
 */
final class ProfileTest
{
    /** Precision of the distances. */
    private static final double PRECISION = 1.0E-3;
    /** Half of the way a slope takes to start: how much farther than a sharp edge it is whole, in meters. */
    private static final double ROUND = Tuning.SHORE_ROUND / 2.0;
    /** The bed across a shoal: a trough of 2 m, 60 m away if its edge were sharp, a crest of 1 m at 150 m. */
    private static final Profile SHOAL = new Profile(1.0 / 30.0, 2.0, 150.0, 1.0, 0.05);
    /** The bed across a channel, deeper than the trough. */
    private static final Profile CHANNEL = new Profile(1.0 / 30.0, 2.0, 150.0, 2.8, 0.05);
    /** The bed across a bay cut 25 meters in the beach, the outer bed 20 meters nearer. */
    private static final Profile BAY = new Profile(1.0 / 30.0, 2.0, 150.0, 2.6, 0.05, -25.0, -20.0);
    /** The bed across a horn 10 meters out, the outer bed 8 meters farther. */
    private static final Profile HORN = new Profile(1.0 / 30.0, 2.0, 150.0, 1.0, 0.05, 10.0, 8.0);

    /**
     * Test the depth of each part, and that it has no jump.
     */
    @Test
    void testDepth()
    {
        assertEquals(-1.0, SHOAL.depth(-30.0), PRECISION);
        assertEquals(0.0, SHOAL.depth(0.0));
        assertEquals(1.0, SHOAL.depth(30.0), PRECISION);
        assertEquals(2.0, SHOAL.depth(60.0 + ROUND), PRECISION);
        assertEquals(1.5, SHOAL.depth((60.0 + ROUND + 150.0) / 2.0), PRECISION);
        assertEquals(1.0, SHOAL.depth(150.0));
        assertEquals(1.5 + ROUND * 0.05, SHOAL.depth(150.0 + 2.0 * ROUND + 10.0), PRECISION);
        assertEquals(8.0, SHOAL.depth(400.0), PRECISION);
        for (double y = -50.0; y < 400.0; y += 0.1)
        {
            assertEquals(SHOAL.depth(y), SHOAL.depth(y + 0.1), 0.01);
            assertEquals(CHANNEL.depth(y), CHANNEL.depth(y + 0.1), 0.01);
        }
    }

    /**
     * Test the bed of a bay and of a horn: the edge of the water is moved at mean sea level, half as much at the
     * highest tides, not at all where the beach is straight again, and the outer bed is moved too.
     */
    @Test
    void testShore()
    {
        for (final Profile profile : new Profile[] {BAY, HORN})
        {
            assertEquals(0.0, profile.depth(profile.shore()), PRECISION);
            assertEquals(profile.shore(), profile.fromLand(0.0), PRECISION);
            assertEquals(profile.shore() + 30.0, profile.fromLand(1.0), PRECISION);
            final double back = Tuning.SHORE_BACK;
            assertEquals(-back / 30.0, profile.depth(-back), PRECISION);
            assertEquals(profile.shore() / 2.0 - back / 2.0, profile.fromLand(-back / 60.0), PRECISION);
            assertEquals(Tuning.BEACH_OUTER_SLOPE * (400.0 - profile.outer()), profile.depth(400.0), PRECISION);
            assertEquals(400.0, profile.fromOcean(profile.depth(400.0)), PRECISION);
        }
        assertTrue(BAY.slope(-60.0) > SHOAL.slope(-60.0));
        assertTrue(HORN.slope(-60.0) < SHOAL.slope(-60.0));
    }

    /**
     * Test that a point found from a depth has that depth, and that the depth and the slope never jump, on each bed.
     */
    @Test
    void testRound()
    {
        for (final Profile profile : new Profile[] {SHOAL, CHANNEL, BAY, HORN})
        {
            for (double depth = -3.0; depth < 8.0; depth += 0.07)
            {
                assertEquals(depth, profile.depth(profile.fromLand(depth)), PRECISION);
                assertEquals(depth, profile.depth(profile.fromOcean(depth)), PRECISION);
            }
            for (double y = profile.shore() + 0.1; y < 400.0; y += 0.1)
            {
                assertEquals(profile.depth(y), profile.depth(y + 0.1), 0.01);
                // but where the bar joins the outer bed
                final boolean join = profile.slope(y + 0.1) == Tuning.BEACH_OUTER_SLOPE;
                assertTrue(join || Math.abs(profile.slope(y) - profile.slope(y + 0.1)) < 1.0E-3, "slope at " + y);
            }
        }
    }

    /**
     * Test that the slope is the change of the depth.
     */
    @Test
    void testSlope()
    {
        for (final double y : new double[] {-10.0, 30.0, 80.0, 105.0, 140.0, 160.0, 180.0, 300.0})
        {
            assertEquals((SHOAL.depth(y + 0.01) - SHOAL.depth(y - 0.01)) / 0.02, SHOAL.slope(y), 1.0E-5);
        }
        assertTrue(SHOAL.slope(105.0) < 0.0);
        assertTrue(CHANNEL.slope(105.0) > 0.0);
    }

    /**
     * Test the first points of a depth from the land and from the ocean, in each part.
     */
    @Test
    void testFirstPoints()
    {
        assertEquals(-15.0, SHOAL.fromLand(-0.5), PRECISION);
        assertEquals(45.0, SHOAL.fromLand(1.5), PRECISION);
        assertEquals(150.0 + 1.5 / 0.05 + ROUND, SHOAL.fromLand(2.5), PRECISION);
        assertEquals((60.0 + ROUND + 150.0) / 2.0, CHANNEL.fromLand(2.4), PRECISION);

        assertEquals(400.0, SHOAL.fromOcean(8.0), PRECISION);
        assertEquals(150.0 + 1.5 / 0.05 + ROUND, SHOAL.fromOcean(2.5), PRECISION);
        assertEquals(150.0, SHOAL.fromOcean(1.0), PRECISION);
        assertEquals(15.0, SHOAL.fromOcean(0.5), PRECISION);
        assertEquals((60.0 + ROUND + 150.0) / 2.0, CHANNEL.fromOcean(2.4), PRECISION);
        assertEquals(45.0, CHANNEL.fromOcean(1.5), PRECISION);
    }

    /**
     * Test the end of the foam: in the trough when it is deep enough for the wave, or else at the edge of the water.
     */
    @Test
    void testFoamEnd()
    {
        assertEquals((60.0 + ROUND + 150.0) / 2.0, SHOAL.foamEnd(1.5, 0.0), PRECISION);
        assertEquals(0.0, SHOAL.foamEnd(2.5, 0.0), PRECISION);
        assertEquals(0.0, SHOAL.foamEnd(0.5, 0.0), PRECISION);
        assertEquals(SHOAL.fromOcean(1.2), SHOAL.foamEnd(1.5, 1.2), PRECISION);
    }

    /**
     * Test that the foot of the seaward face is on both beds.
     */
    @Test
    void testOuter()
    {
        final double y = SHOAL.barFoot() / Tuning.BEACH_OUTER_SLOPE;

        assertEquals(SHOAL.barFoot(), SHOAL.crest() + SHOAL.bar() * (y - SHOAL.distance() - ROUND), PRECISION);
        assertEquals(SHOAL.barFoot(), SHOAL.depth(y), PRECISION);
        assertEquals(HORN.barFoot(), HORN.depth(HORN.outer() + HORN.barFoot() / Tuning.BEACH_OUTER_SLOPE), PRECISION);
    }

    /**
     * Test that a wave takes longer to come closer, at low tide than at high tide, and no time from the outer line.
     */
    @Test
    void testTravel()
    {
        final double line = Tuning.BEACH_OUTER_LINE;

        assertEquals(0.0, SHOAL.travel(line, 0.0));
        assertEquals(0.0, SHOAL.travel(line + 10.0, 0.0));
        assertEquals(1.0 / WaveMath.shallowSpeed(8.0), SHOAL.travel(line - 1.0, 0.0), PRECISION);
        assertTrue(SHOAL.travel(100.0, 0.0) > SHOAL.travel(200.0, 0.0));
        assertTrue(SHOAL.travel(100.0, -1.5) > SHOAL.travel(100.0, 1.5));
    }
}
