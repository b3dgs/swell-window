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
package com.b3dgs.swellwindow.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.common.Utility;
import com.b3dgs.swellwindow.lineup.Lineup;

/**
 * Test {@link RideTuning}.
 */
final class RideTuningTest
{
    /**
     * Test the constructor.
     * 
     * @throws ReflectiveOperationException If error.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        Utility.assertConstructorPrivate(RideTuning.class);
        Utility.assertConstructorPrivate(Lineup.class);
    }

    /**
     * Test that each list has a value for each board or manoeuvre.
     */
    @Test
    void testLists()
    {
        for (final List<Double> list : List.of(RideTuning.MANOEUVRE_LEVELS,
                                               RideTuning.MANOEUVRE_DIFFICULTIES,
                                               RideTuning.MANOEUVRE_SECONDS,
                                               RideTuning.MANOEUVRE_SPEEDS,
                                               RideTuning.MANOEUVRE_DRIVES,
                                               RideTuning.MANOEUVRE_BURSTS))
        {
            assertEquals(Manoeuvre.values().length, list.size());
        }
        for (final Manoeuvre manoeuvre : Manoeuvre.values())
        {
            final List<Double> parts = RideTuning.MANOEUVRE_PARTS.get(manoeuvre.ordinal());
            assertEquals(List.copyOf(new TreeSet<>(parts)), parts);
            assertEquals(1.0, parts.get(parts.size() - 1));
            assertEquals(parts.size(), RideTuning.MANOEUVRE_HEIGHTS.get(manoeuvre.ordinal()).size());
            assertEquals(parts.size(), RideTuning.MANOEUVRE_HEADINGS.get(manoeuvre.ordinal()).size());
        }
    }

    /**
     * Test the burst of the manoeuvres: each costs some, less than a full burst, an aerial the most and a bottom turn
     * the least; and one done without any burst is weaker, yet better than one missed.
     */
    @Test
    void testBursts()
    {
        for (final Manoeuvre manoeuvre : Manoeuvre.values())
        {
            assertTrue(manoeuvre.getBurst() >= Manoeuvre.BOTTOM_TURN.getBurst());
            assertTrue(manoeuvre.getBurst() <= Manoeuvre.AERIAL.getBurst());
        }
        assertTrue(Manoeuvre.BOTTOM_TURN.getBurst() > 0.0);
        assertTrue(Manoeuvre.AERIAL.getBurst() < EnergyTuning.BURST_TANK);
        assertTrue(RideTuning.MANOEUVRE_WEAK > 0.0 && RideTuning.MANOEUVRE_WEAK < 1.0);
        assertTrue(RideTuning.MANOEUVRE_WEAK_SPEED > RideTuning.MANOEUVRE_MISS_SPEED);
        assertTrue(RideTuning.MANOEUVRE_WEAK_SPEED < 1.0);
        // a ride of turns one after the other asks more than what comes back
        final double most = RideTuning.MANOEUVRE_REST_SECONDS + Manoeuvre.SNAP.getSeconds();
        assertTrue(Manoeuvre.SNAP.getBurst() > most * EnergyTuning.BURST_RIDE);
    }

    /**
     * Test the order of the numbers a rule needs.
     */
    @Test
    void testOrder()
    {
        assertTrue(RideTuning.TAKEOFF_PADDLE_SLOW < RideTuning.TAKEOFF_SPEED_STEEP);
        assertTrue(RideTuning.TAKEOFF_SPEED_STEEP < RideTuning.TAKEOFF_SPEED_FLAT);
        assertTrue(RideTuning.TAKEOFF_SPEED_FLAT < RideTuning.TAKEOFF_PADDLE_FAST);
        assertTrue(RideTuning.TAKEOFF_PADDLE_FAST < RideTuning.TAKEOFF_PADDLE_MAX);
        assertTrue(RideTuning.TAKEOFF_PADDLE_MAX < 1.0);
        assertTrue(-RideTuning.RIDE_FOAM_SECONDS < RideTuning.MANOEUVRE_CLOSE);
        assertTrue(RideTuning.MANOEUVRE_CLOSE < RideTuning.MANOEUVRE_LEFT);
        assertTrue(RideTuning.TAKEOFF_PADDLE_SLOW < RideTuning.FOAM_SPEED);
        assertTrue(RideTuning.FOAM_SPEED < RideTuning.TAKEOFF_SPEED_STEEP);
        assertTrue(RideTuning.TAKEOFF_LEAST_SECONDS < RideTuning.FOAM_CALL_SECONDS);
        assertTrue(RideTuning.RIDE_STALL >= 0.0);
        assertTrue(RideTuning.RIDE_STALL < RideTuning.RIDE_TRIM);
        assertTrue(RideTuning.RIDE_FLAT < RideTuning.RIDE_FADED);
        assertTrue(RideTuning.MANOEUVRE_LOW < RideTuning.MANOEUVRE_HIGH);
        assertTrue(RideTuning.MANOEUVRE_HIGH < RideTuning.MANOEUVRE_LIP);
    }
}
