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
package com.b3dgs.swellwindow.others;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.beach.Spot;
import com.b3dgs.swellwindow.crowd.Regular;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.gear.GearMaterial;
import com.b3dgs.swellwindow.ride.RideSea;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.ride.RideWave;

/**
 * Test {@link OtherRide}.
 */
final class OtherRideTest
{
    /** Precision of the speeds, in meters per second. */
    private static final double PRECISION = 1.0E-6;

    /**
     * Test the speed over the ground: the way along the wave and the one of the wave to the shore, then only the last
     * one straight with the foam.
     */
    @Test
    void testGroundSpeed()
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final double start = sea.getShoal() + RideTuning.LINEUP_SHOAL;
        final RideWave wave = sea.waitWave(start, OthersTuning.SEAT_FIRST * 10.0, 10.0).wave();
        final Regular regular = new Regular(0,
                                            Spot.TOWN,
                                            1.0,
                                            0.0,
                                            Board.SHORTBOARD,
                                            GearMaterial.FIBERGLASS,
                                            GearColor.BLUE,
                                            GearColor.BLUE);
        final OtherRide ride = new OtherRide(new OtherTake(wave, 1.0, start, start, 0.0),
                                             wave.getFront(start),
                                             null,
                                             regular,
                                             new RandomSource(1L));
        int steps = 0;
        while (ride.isOn())
        {
            final double x = ride.getX();
            sea.advance(RideSea.STEP);
            ride.update(RideSea.STEP);
            if (ride.isOn() && ride.getUp() > RideSea.STEP)
            {
                final double along = (ride.getX() - x) / RideSea.STEP;
                assertEquals(along, ride.getSpeed(), PRECISION);
                assertEquals(StrictMath.hypot(along, wave.getSpeed(ride.getX())), ride.getGroundSpeed(), PRECISION);
                steps++;
            }
        }
        assertTrue(steps > 0, "never up");
        assertSame(OtherEnd.INSIDE, ride.getEnd());
        final double y = ride.getY();
        ride.update(RideSea.STEP);
        assertEquals((y - ride.getY()) / RideSea.STEP, ride.getGroundSpeed(), PRECISION);
        assertTrue(ride.getSpeed() > 0.0);
    }
}
