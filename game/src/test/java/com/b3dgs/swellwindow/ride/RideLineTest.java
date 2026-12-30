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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.function.Function;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.common.TimingAid;
import com.b3dgs.swellwindow.gear.Board;

/**
 * Test the place and the speed of a surfer on a face (REQ-15), as asked by the owner on 2026-12-26: held by the foam,
 * slowed down less, and sped up by going up and down only.
 */
final class RideLineTest
{
    /** A beginner. */
    private static final Rider RIDER = new Rider(0.1, Board.FUNBOARD, 0.0);
    /** Time to come to the pocket after a take-off, in seconds. */
    private static final double SETTLED = 6.0;
    /** Nothing asked. */
    private static final Function<Ride, RideInput> REST = current -> RideInput.NONE;
    /** The pumping. */
    private static final Function<Ride, RideInput> PUMP = current -> up(RidePilot.pump(current));

    /** The sea. */
    private RideSea sea = RideSea.open(PeelSide.LEFT);
    /** The ride. */
    private Ride ride = sea.takeOff(RIDER);

    /**
     * Get an input that moves on the face only.
     * 
     * @param move The move up, from -1 to 1.
     * @return The input.
     */
    private static RideInput up(double move)
    {
        return new RideInput(0.0, move, false, false);
    }

    /**
     * Get an input that moves along the wave only.
     * 
     * @param move The move with the peel of a wave that opens to the left, from -1 to 1.
     * @return The input.
     */
    private static RideInput along(double move)
    {
        return new RideInput(move, 0.0, false, false);
    }

    /**
     * Start again.
     * 
     * @param side The side the wave opens to.
     */
    private void start(PeelSide side)
    {
        sea = RideSea.open(side);
        ride = sea.takeOff(RIDER);
    }

    /**
     * Ride for some time.
     * 
     * @param seconds The time, in seconds.
     * @param pilot What steers.
     * @return The mean speed along the wave, in meters per second.
     */
    private double play(double seconds, Function<Ride, RideInput> pilot)
    {
        final double x = ride.getX();
        final long steps = Math.round(seconds / RideSea.STEP);
        for (int step = 0; step < steps; step++)
        {
            sea.advance(RideSea.STEP);
            ride.update(RideSea.STEP, pilot.apply(ride));
            assertFalse(ride.isOver());
        }
        return Math.abs(ride.getX() - x) / seconds;
    }

    /**
     * Test the pocket: a surfer that asks nothing comes just ahead of the foam, as fast as it, and stays there.
     * 
     * @param side The side the wave opens to.
     */
    @ParameterizedTest
    @EnumSource(names =
    {
        "LEFT", "RIGHT"
    })
    void testPocket(PeelSide side)
    {
        start(side);
        final double before = ride.getBreakIn();
        play(SETTLED, REST);
        assertTrue(ride.getBreakIn() < before / 2.0, "from " + before + " to " + ride.getBreakIn());
        for (int second = 0; second < 4; second++)
        {
            play(1.0, REST);
            assertEquals(LineTuning.POCKET_SECONDS, ride.getBreakIn(), 0.15);
            assertTrue(RideSea.getFoamDistance(ride, 60.0) <= 4.0);
            assertTrue(ride.getFace().steepness() > 0.9, ride.getFace().toString());
        }
    }

    /**
     * Test that no board moves at once, whatever is asked: from the take-off on, the speeds along the wave and on the
     * face change little by little, the least on a longboard.
     */
    @Test
    void testSmooth()
    {
        final double[] turns = new double[2];
        final double[] climbs = new double[2];
        for (int i = 0; i < turns.length; i++)
        {
            final Rider rider = new Rider(0.1, i == 0 ? Board.SHORTBOARD : Board.LONGBOARD, 0.0);
            sea = RideSea.open(PeelSide.LEFT);
            ride = sea.takeOff(rider);
            double along = 0.0;
            double climb = 0.0;
            for (int step = 0; step < 5 * Game.RATE; step++)
            {
                final double x = ride.getX();
                sea.advance(RideSea.STEP);
                final double back = step / Game.RATE % 2 == 0 ? 0.0 : -1.0;
                ride.update(RideSea.STEP, new RideInput(back, RidePilot.stroke(ride, 1.3), false, false));
                final double now = (ride.getX() - x) / RideSea.STEP;
                turns[i] = Math.max(turns[i], step == 0 ? 0.0 : Math.abs(now - along) / RideSea.STEP);
                assertTrue(step > 0 || now < 4.0, "starts at " + now);
                // the lip and the bottom stop the board
                final double change = Math.abs(ride.getClimb() - climb) / RideSea.STEP;
                climbs[i] = ride.getHeight() <= 0.0 || ride.getHeight() >= 1.0 ? climbs[i] : Math.max(climbs[i], change);
                along = now;
                climb = ride.getClimb();
            }
        }
        final String told = turns[0] + " " + turns[1] + " m/s2, " + climbs[0] + " " + climbs[1] + " faces/s2";
        assertTrue(turns[0] < 20.0 && turns[1] < 0.7 * turns[0], told);
        assertTrue(climbs[0] < 5.0 && climbs[1] < 0.5 * climbs[0], told);
    }

    /**
     * Test the way back to the pocket: once the player lets go after a pump, the surfer comes back to it.
     */
    @Test
    void testComesBack()
    {
        play(2.0, REST);
        final double before = ride.getBreakIn();
        play(4.0, PUMP);
        final double far = ride.getBreakIn();
        assertTrue(far > before + 0.4, "from " + before + " to " + far);
        play(5.0, REST);
        assertTrue(ride.getBreakIn() < 1.0, "from " + far + " to " + ride.getBreakIn());
        assertEquals(0.0, ride.getPace().getRun());
    }

    /**
     * Test the move with the peel: it gives no speed, alone or with a pump.
     */
    @Test
    void testAlong()
    {
        for (final Function<Ride, RideInput> pilot : List.of(REST, PUMP))
        {
            start(PeelSide.LEFT);
            play(SETTLED, pilot);
            final double x = ride.getX();
            start(PeelSide.LEFT);
            play(SETTLED, one -> new RideInput(1.0, pilot.apply(one).moveY(), false, false));
            assertEquals(x, ride.getX());
            assertFalse(ride.getPace().isSlowing());
        }
    }

    /**
     * Test the brake: a full move back toward the foam takes 40 % of the speed along the wave, half a move half of it.
     */
    @Test
    void testBrake()
    {
        final double[] speeds = new double[3];
        for (int i = 0; i < speeds.length; i++)
        {
            final double move = -i / 2.0;
            start(PeelSide.LEFT);
            play(SETTLED, REST);
            // a board slows down little by little
            play(0.5, one -> along(move));
            speeds[i] = play(0.1, one -> along(move));
            assertEquals(i > 0, ride.getPace().isSlowing());
        }
        assertEquals(0.4, LineTuning.BRAKE);
        assertEquals(1.0 - LineTuning.BRAKE / 2.0, speeds[1] / speeds[0], 0.04);
        assertEquals(1.0 - LineTuning.BRAKE, speeds[2] / speeds[0], 0.04);
    }

    /**
     * Test the pumping: quick turns up and down the face take the surfer faster than the foam and ahead of it, on more
     * of the wave; slow ones do not.
     */
    @Test
    void testPump()
    {
        play(SETTLED, REST);
        final double pocket = play(1.0, REST);
        play(2.0, PUMP);
        assertTrue(ride.getPace().getRun() > 0.5, "run " + ride.getPace().getRun());
        final double pumped = play(1.5, PUMP);
        assertTrue(pumped > 1.4 * pocket, pumped + " against " + pocket);
        assertTrue(ride.getBreakIn() > 2.0 * LineTuning.POCKET_SECONDS, "to " + ride.getBreakIn());

        start(PeelSide.LEFT);
        play(SETTLED, REST);
        final double slow = play(4.0, one -> up(RidePilot.turn(one)));
        assertEquals(0.0, ride.getPace().getRun());
        assertTrue(slow < 1.1 * pocket, slow + " against " + pocket);
    }

    /**
     * Test the wide timing: a slower rhythm still makes a run.
     */
    @Test
    void testWide()
    {
        final double[] runs = new double[2];
        for (int i = 0; i < runs.length; i++)
        {
            final TimingAid aid = i == 0 ? TimingAid.NORMAL : TimingAid.WIDE;
            start(PeelSide.LEFT);
            for (int second = 0; second < 6; second++)
            {
                play(1.0, one -> new RideInput(0.0, RidePilot.stroke(one, 1.4) / 2.0, false, false, aid));
                runs[i] = Math.max(runs[i], ride.getPace().getRun());
            }
        }
        assertTrue(runs[0] < 0.1, "normal " + runs[0]);
        assertTrue(runs[1] > 0.4, "wide " + runs[1]);
    }

    /**
     * Test the burst of the pumping: a little for each push, taken once, and a surfer without any gets less of it.
     */
    @Test
    void testBurst()
    {
        final double[] ways = new double[2];
        for (int i = 0; i < ways.length; i++)
        {
            final double ready = i == 0 ? EnergyTuning.BURST_TANK : 0.0;
            start(PeelSide.LEFT);
            play(2.0, REST);
            assertEquals(0.0, ride.takeBurst());
            final double x = ride.getX();
            play(3.0, one -> new RideInput(0.0, RidePilot.pump(one), false, false, TimingAid.NORMAL, ready));
            ways[i] = ride.getX() - x;
            final double spent = ride.takeBurst();
            assertEquals(i == 0, spent > 3.0 * LineTuning.PUMP_BURST, "spent " + spent);
            assertTrue(spent <= 6.0 * LineTuning.PUMP_BURST, "spent " + spent);
            assertEquals(0.0, ride.takeBurst());
        }
        assertTrue(ways[1] < ways[0] - 2.0, ways[1] + " of " + ways[0]);
    }

    /**
     * Test that the same move up and down pumps nothing in the foam nor on a swell that does not break, which lead the
     * surfer: neither speed, nor burst.
     * 
     * @param kind The kind of the ride.
     */
    @ParameterizedTest
    @EnumSource(names = "FACE", mode = EnumSource.Mode.EXCLUDE)
    void testLed(RideKind kind)
    {
        final RideSea[] seas = {RideSea.open(PeelSide.LEFT), RideSea.open(PeelSide.LEFT)};
        final Ride[] rides = new Ride[2];
        for (int i = 0; i < rides.length; i++)
        {
            final Rider rider = new Rider(0.1, Board.LONGBOARD, 0.0);
            rides[i] = kind == RideKind.FOAM ? seas[i].takeFoam(rider, 30.0) : swell(seas[i], rider);
            for (int step = 0; step < 3.0 * Game.RATE; step++)
            {
                seas[i].advance(RideSea.STEP);
                final double up = i == 0 ? 0.0 : RidePilot.stroke(rides[i], RidePilot.STROKE);
                rides[i].update(RideSea.STEP, new RideInput(0.0, up, false, false));
            }
        }
        assertSame(kind, rides[1].getKind());
        assertEquals(0, rides[1].getPace().getPushes());
        assertEquals(0.0, rides[1].getPace().getRun());
        assertEquals(0.0, rides[1].takeBurst());
        assertEquals(rides[0].getSpeed(), rides[1].getSpeed());
        assertEquals(rides[0].getX(), rides[1].getX());
    }

    /**
     * Start a ride on a swell, far beyond its break.
     * 
     * @param sea The sea.
     * @param rider The surfer.
     * @return The ride.
     */
    private static Ride swell(RideSea sea, Rider rider)
    {
        final RideWave wave = sea.waitWave(sea.getShoal(), 300.0, RideSea.STEP).wave();
        return new Ride(wave, rider, new Ride.Start(sea.getShoal(), 300.0, 0.0, 1.0), RideKind.SWELL);
    }
}
