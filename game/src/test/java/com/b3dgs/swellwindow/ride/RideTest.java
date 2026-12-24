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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.common.Board;
import com.b3dgs.swellwindow.common.Facing;

/**
 * Test {@link Ride}.
 */
final class RideTest
{
    /** A beginner. */
    private static final Rider RIDER = new Rider(0.1, Board.FUNBOARD, 0.0);
    /** An expert. */
    private static final Rider EXPERT = new Rider(1.0, Board.SHORTBOARD, 0.0);

    /**
     * Ride to the end.
     * 
     * @param sea The sea.
     * @param ride The ride.
     * @param input The input of each step.
     * @return The record.
     */
    private static RideRecord play(RideSea sea, Ride ride, Function<Ride, RideInput> input)
    {
        while (!ride.isOver())
        {
            sea.advance(RideSea.STEP);
            ride.update(RideSea.STEP, input.apply(ride));
            assertTrue(ride.getTime() < 60.0, "endless");
        }
        return ride.getRecord().orElseThrow();
    }

    /**
     * Get a move that keeps some time ahead of the foam, for a ride to the left.
     * 
     * @param ride The ride.
     * @return The input.
     */
    private static RideInput hold(Ride ride)
    {
        return new RideInput(ride.getBreakIn() < 1.5 ? 1.0 : 0.0, 0.0, false, false);
    }

    /**
     * Test a ride held along the peel: it lasts, on the way of the peel, and its record tells it.
     */
    @Test
    void testHeld()
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final Ride ride = sea.takeOff(RIDER);
        assertFalse(ride.isOver());
        assertTrue(ride.getRecord().isEmpty());
        assertTrue(ride.getFall().isEmpty());
        assertEquals(Facing.DOWN, ride.getFacing());
        final double x = ride.getX();
        final RideRecord ridden = play(sea, ride, RideTest::hold);
        assertTrue(ridden.duration() > 5.0, "duration " + ridden.duration());
        assertEquals(ride.getTime(), ridden.duration());
        assertEquals(PeelSide.LEFT, ridden.side());
        assertTrue(ride.getX() > x + 30.0);
        assertTrue(ridden.length() > ride.getX() - x);
        assertTrue(ridden.topSpeed() >= ridden.length() / ridden.duration());
        assertTrue(ridden.topSpeed() <= 1.5 * RideTuning.RIDE_SPEED_MAX);
        assertEquals(ride.getWave().getHeight(), ridden.height());
        assertTrue(ridden.manoeuvres().isEmpty());
        // nothing more once over
        ride.update(RideSea.STEP, RideInput.NONE);
        assertEquals(ridden, ride.getRecord().orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> ride.update(0.0, RideInput.NONE));
    }

    /**
     * Test that the ride to the right mirrors the one to the left.
     */
    @Test
    void testRight()
    {
        final RideSea sea = RideSea.open(PeelSide.RIGHT);
        final Ride ride = sea.takeOff(RIDER);
        final double x = ride.getX();
        sea.advance(RideSea.STEP);
        ride.update(RideSea.STEP, new RideInput(-1.0, 0.0, false, false));
        assertEquals(PeelSide.RIGHT, ride.getSide());
        assertTrue(ride.getX() < x);
        assertTrue(ride.getHeading() > RideTuning.RIDE_TRIM);
    }

    /**
     * Test the face: going down gives speed, going up takes it, and the surfer is between the bottom and the lip.
     */
    @Test
    void testFace()
    {
        final double[] speeds = new double[2];
        for (int i = 0; i < speeds.length; i++)
        {
            final RideSea sea = RideSea.open(PeelSide.LEFT);
            final Ride ride = sea.takeOff(RIDER);
            final double height = ride.getHeight();
            final double move = i == 0 ? -1.0 : 1.0;
            for (int step = 0; step < Game.RATE / 3; step++)
            {
                sea.advance(RideSea.STEP);
                ride.update(RideSea.STEP, new RideInput(0.0, move, false, false));
            }
            assertEquals(move, Math.signum(ride.getHeight() - height));
            assertEquals(move, Math.signum(ride.getClimb()));
            speeds[i] = ride.getSpeed();
        }
        assertTrue(speeds[0] > speeds[1] + 0.5);

        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final Ride ride = sea.takeOff(RIDER);
        for (int step = 0; step < 2 * Game.RATE; step++)
        {
            sea.advance(RideSea.STEP);
            ride.update(RideSea.STEP, new RideInput(0.0, -1.0, false, false));
        }
        assertEquals(0.0, ride.getHeight());
        final RideWave wave = ride.getWave();
        assertEquals(wave.getFront(ride.getX()) - wave.getFaceLength(), ride.getY(), 0.01);
        assertTrue(ride.getFoamDistance(60.0) > 0.0);
        assertTrue(ride.getFoamDistance(60.0) <= 60.0);
        assertEquals(1.0, ride.getFacing().getAngle() >= 180.0 ? 1.0 : 0.0);
    }

    /**
     * Test that a move back toward the foam never takes the surfer backward along the wave, on both sides: it slows
     * down to a stall, and the foam comes to it.
     */
    @Test
    void testNoWayBack()
    {
        for (final PeelSide side : List.of(PeelSide.LEFT, PeelSide.RIGHT))
        {
            final RideSea sea = RideSea.open(side);
            final Ride ride = sea.takeOff(RIDER);
            final double way = side == PeelSide.LEFT ? 1.0 : -1.0;
            double lowest = 1.0;
            while (!ride.isOver())
            {
                final double x = ride.getX();
                sea.advance(RideSea.STEP);
                ride.update(RideSea.STEP, new RideInput(-way, 0.0, false, false));
                assertTrue((ride.getX() - x) * way >= 0.0, "backward");
                lowest = Math.min(lowest, ride.getHeading());
            }
            assertEquals(RideTuning.RIDE_STALL, lowest, 1.0E-9);
            assertEquals(RideEnd.CAUGHT, ride.getRecord().orElseThrow().end());
        }
    }

    /**
     * Test that a cutback is the way back: it turns the surfer back toward the foam, then with the peel again, and
     * the move back held after it only stalls.
     */
    @Test
    void testCutback()
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final Ride ride = sea.takeOff(EXPERT);
        double turned = 1.0;
        double steered = 1.0;
        boolean done = false;
        while (!ride.isOver())
        {
            final boolean offered = ride.getOffer().filter(Manoeuvre.CUTBACK::equals).isPresent();
            final boolean act = offered && ride.getGauge().filter(gauge -> gauge.getLeft() <= RideSea.STEP).isPresent();
            sea.advance(RideSea.STEP);
            // to the shoulder, where the cutback is offered, then back for good
            ride.update(RideSea.STEP, new RideInput(done ? -1.0 : 1.0, 0.0, act, false));
            if (ride.getManoeuvre().filter(Manoeuvre.CUTBACK::equals).isPresent())
            {
                done = true;
                turned = Math.min(turned, ride.getHeading());
            }
            else if (done)
            {
                steered = Math.min(steered, ride.getHeading());
            }
        }
        assertTrue(done);
        assertTrue(turned < 0.0, String.valueOf(turned));
        assertTrue(steered >= RideTuning.RIDE_STALL, String.valueOf(steered));
    }

    /**
     * Test the foam: a surfer that stalls lets it come, falls, and is handed to the pass.
     */
    @Test
    void testCaught()
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final Ride ride = sea.takeOff(RIDER);
        final RideRecord ridden = play(sea, ride, one -> new RideInput(-1.0, 0.0, false, false));
        assertEquals(RideEnd.CAUGHT, ridden.end());
        final RideFall fall = ride.getFall().orElseThrow();
        assertFalse(fall.gentle());
        assertEquals(fall.foam().tumbleEnergy(), fall.energy());
        assertEquals(0.0, ride.getFoamDistance(60.0));
    }

    /**
     * Test a straight bar: the section ahead closes at once and ends the wave without a fall, for half of the energy.
     */
    @Test
    void testClosed()
    {
        final RideSea sea = RideSea.closed();
        final Ride ride = sea.takeOff(RIDER);
        final RideRecord ridden = play(sea, ride, one -> new RideInput(1.0, 0.0, false, false));
        assertTrue(ride.isClosing());
        assertEquals(RideEnd.CLOSED, ridden.end());
        assertTrue(ridden.duration() < 5.0);
        final RideFall fall = ride.getFall().orElseThrow();
        assertTrue(fall.gentle());
        assertEquals(RideTuning.RIDE_ENERGY_CLOSED * fall.foam().tumbleEnergy(), fall.energy());
    }

    /**
     * Test that a surfer that runs as fast as it can on the shoulder, without any turn back, is left behind.
     */
    @Test
    void testBehind()
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final Ride ride = sea.takeOff(EXPERT);
        final RideRecord ridden = play(sea, ride, one -> new RideInput(1.0, 0.0, false, false));
        assertEquals(RideEnd.BEHIND, ridden.end());
        assertFalse(ridden.end().isInFoam());
        assertTrue(ride.getFall().isEmpty());
    }

    /**
     * Test that the move that climbs the face never leaves the wave, however long it is held: the surfer rides on at
     * the lip until the wave ends.
     */
    @Test
    void testHeldUp()
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final Ride ride = sea.takeOff(RIDER);
        final RideRecord ridden = play(sea, ride, one -> new RideInput(0.0, 1.0, false, false));
        assertNotEquals(RideEnd.LEFT, ridden.end());
        assertTrue(ridden.duration() > 3.0, "after " + ridden.duration());
        assertEquals(1.0, ride.getHeight());
    }

    /**
     * Test that the surfer leaves the wave over the shoulder, by a move up asked again at the lip.
     */
    @Test
    void testLeft()
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final Ride ride = sea.takeOff(RIDER);
        final RideRecord ridden = play(sea, ride, one ->
        {
            final boolean up = one.getHeight() < 1.0 || one.getTime() > 1.0;
            return new RideInput(0.0, up ? 1.0 : 0.0, false, false);
        });
        assertEquals(RideEnd.LEFT, ridden.end());
        assertTrue(ride.getFall().isEmpty());
        assertFalse(ridden.end().isFall());
    }

    /**
     * Test the manoeuvres in a ride: one is offered on the line held, a press at the best moment does it and records
     * it, and a press at once is a fall.
     */
    @Test
    void testManoeuvres()
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final Ride ride = sea.takeOff(RIDER);
        final RideRecord ridden = play(sea, ride, one ->
        {
            final boolean act = one.getGauge().filter(gauge -> gauge.getLeft() <= RideSea.STEP).isPresent();
            return new RideInput(one.getBreakIn() < 1.5 ? 1.0 : 0.0, 0.0, act, false);
        });
        assertFalse(ridden.manoeuvres().isEmpty());
        final RideMove move = ridden.manoeuvres().get(0);
        assertTrue(move.quality() > 0.8);
        assertTrue(move.time() > 0.0 && move.time() < ridden.duration());

        final RideSea other = RideSea.open(PeelSide.LEFT);
        final Ride pressed = other.takeOff(RIDER);
        final RideRecord missed = play(other,
                                       pressed,
                                       one -> new RideInput(0.0, 0.0, one.getOffer().isPresent(), false));
        assertEquals(RideEnd.MISSED, missed.end());
        assertTrue(missed.manoeuvres().isEmpty());
        assertTrue(pressed.getFall().isPresent());
    }

    /**
     * Test the energy of a ride: some each second, more for a manoeuvre, taken once.
     */
    @Test
    void testEnergy()
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final Ride ride = sea.takeOff(RIDER);
        final RideRecord ridden = play(sea, ride, RideTest::hold);
        assertEquals(RideTuning.RIDE_ENERGY * ridden.duration(), ride.takeEnergy(), 1.0E-6);
        assertEquals(0.0, ride.takeEnergy());
    }

    /**
     * Play recorded inputs.
     * 
     * @param inputs The inputs.
     * @return The places and the record of the ride.
     */
    private static List<Object> replay(List<RideInput> inputs)
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final Ride ride = sea.takeOff(RIDER);
        final List<Object> told = new ArrayList<>();
        for (final RideInput input : inputs)
        {
            sea.advance(RideSea.STEP);
            ride.update(RideSea.STEP, input);
            told.add(List.of(ride.getX(), ride.getY(), ride.getHeight(), ride.getSpeed()));
        }
        told.add(ride.getRecord());
        return told;
    }

    /**
     * Test that the same inputs give the same ride again.
     */
    @Test
    void testReplay()
    {
        final RandomSource random = new RandomSource(5L);
        final List<RideInput> inputs = new ArrayList<>();
        for (int i = 0; i < 20 * Game.RATE; i++)
        {
            inputs.add(new RideInput(random.nextDouble(),
                                     2.0 * random.nextDouble() - 1.0,
                                     random.nextDouble() < 0.002,
                                     false));
        }
        assertEquals(replay(inputs), replay(inputs));
    }
}
