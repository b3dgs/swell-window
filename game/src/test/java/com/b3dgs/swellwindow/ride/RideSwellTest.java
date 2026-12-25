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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.sea.Swell;

/**
 * Test {@link RideSwell}, and the {@link Ride} on a swell that does not break.
 */
final class RideSwellTest
{
    /** The boards that float enough. */
    private static final Set<Board> BIG = EnumSet.of(Board.LONGBOARD, Board.SOFT_TOP);
    /** A beginner on a longboard. */
    private static final Rider LONG = new Rider(0.1, Board.LONGBOARD, 0.0);
    /** Longest ride looked at, in seconds. */
    private static final double LONGEST = 90.0;

    /**
     * Start a ride on a swell, far beyond its break.
     * 
     * @param sea The sea.
     * @param rider The surfer.
     * @param y The distance from the shoreline, in meters.
     * @param quality The quality of the take-off, from 0 to 1.
     * @return The ride.
     */
    private static Ride start(RideSea sea, Rider rider, double y, double quality)
    {
        final RideWave wave = sea.waitWave(sea.getShoal(), y, RideSea.STEP).wave();
        return new Ride(wave, rider, new Ride.Start(sea.getShoal(), y, 0.0, quality), RideKind.SWELL);
    }

    /**
     * Ride to the end, with everything a manoeuvre would ask.
     * 
     * @param sea The sea.
     * @param ride The ride.
     * @param moveX The move alongshore.
     * @return How it ended.
     */
    private static RideEnd play(RideSea sea, Ride ride, double moveX)
    {
        while (!ride.isOver())
        {
            sea.advance(RideSea.STEP);
            ride.update(RideSea.STEP, new RideInput(moveX, 1.0, true, true));
            assertTrue(ride.getOffer().isEmpty() && ride.getGauge().isEmpty(), "a manoeuvre");
            assertFalse(ride.isClosing());
            assertFalse(ride.isInFoam());
            assertTrue(ride.isOver() || !ride.getWave().isBroken(ride.getX()), "broken");
            assertTrue(ride.getTime() < LONGEST, "never ends");
        }
        return ride.getRecord().orElseThrow().end();
    }

    /**
     * Test which boards float enough: the longest ones, a longer one on a weaker swell.
     * 
     * @param board The board.
     */
    @ParameterizedTest
    @EnumSource
    void testBoards(Board board)
    {
        final Rider rider = new Rider(0.1, board, 0.0);
        assertEquals(Boolean.valueOf(BIG.contains(board)), Boolean.valueOf(rider.isFloating()));
        assertTrue(rider.getSwellSteep() >= SwellTuning.SWELL_STEEP_LEAST);
        assertTrue(board == Board.LONGBOARD || rider.getSwellSteep() > LONG.getSwellSteep());
    }

    /**
     * Test where a wave is a swell to ride: neither too far out for its size, nor about to break; and only with a board
     * that floats.
     */
    @Test
    void testPlaces()
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final double x = sea.getShoal();
        final RideWave wave = sea.waitWave(x, 300.0, RideSea.STEP).wave();
        assertTrue(RideSwell.isSwell(wave, x, 260.0));
        assertTrue(RideSwell.isCarrying(wave, LONG, x, 260.0));
        assertFalse(RideSwell.isCarrying(wave, new Rider(1.0, Board.SHORTBOARD, 0.0), x, 260.0));
        assertFalse(RideSwell.isSwell(wave, x, wave.getBreakPlace(x, 1.0)));

        final RideSea small = new RideSea(0.9, PeelSide.LEFT, new Swell(0.4, 8.0, 0.0));
        final RideWave weak = small.waitWave(x, 340.0, RideSea.STEP).wave();
        assertFalse(RideSwell.isSwell(weak, x, 340.0));
    }

    /**
     * Test the glide: with the swell to the shore, no manoeuvre, no foam, and an end before the wave breaks, without a
     * fall, that counts.
     */
    @Test
    void testGlide()
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final Ride ride = start(sea, LONG, 260.0, 1.0);
        assertTrue(ride.isOnSwell());
        assertSame(RideKind.SWELL, ride.getKind());
        final RideEnd end = play(sea, ride, 0.0);
        assertSame(RideEnd.STEEP, end);
        assertTrue(end.isOnSwell() && !end.isFall() && !end.isInFoam());
        assertTrue(ride.getFall().isEmpty());
        final RideRecord kept = ride.getRecord().orElseThrow();
        assertTrue(kept.length() > 30.0 && kept.duration() > 4.0, kept.toString());
        assertTrue(kept.manoeuvres().isEmpty());
        assertTrue(kept.height() < ride.getWave().getHeight() && kept.height() > 0.5, kept.toString());
        assertEquals(sea.getShoal(), ride.getX());
        assertTrue(ride.getY() < 260.0);
        // it does not change any more
        ride.update(RideSea.STEP, new RideInput(1.0, 0.0, false, false));
        assertEquals(sea.getShoal(), ride.getX());
    }

    /**
     * Test that the move takes the surfer to both sides, a little, and that it costs some of the push.
     */
    @Test
    void testSides()
    {
        final Map<PeelSide, Double> ways = new EnumMap<>(PeelSide.class);
        for (final PeelSide side : new PeelSide[] {PeelSide.LEFT, PeelSide.RIGHT})
        {
            final RideSea sea = RideSea.open(PeelSide.LEFT);
            final Ride ride = start(sea, LONG, 300.0, 0.5);
            for (double time = 0.0; time < 3.0; time += RideSea.STEP)
            {
                sea.advance(RideSea.STEP);
                ride.update(RideSea.STEP, new RideInput(side == PeelSide.LEFT ? 1.0 : -1.0, 0.0, false, false));
            }
            ways.put(side, Double.valueOf(ride.getX() - sea.getShoal()));
            assertTrue(Math.abs(ride.getSideSpeed()) <= SwellTuning.SWELL_SIDE);
        }
        assertTrue(ways.get(PeelSide.LEFT).doubleValue() > 2.0, ways.toString());
        assertEquals(ways.get(PeelSide.LEFT).doubleValue(), -ways.get(PeelSide.RIGHT).doubleValue(), 1.0E-6);

        final double[] pushes = new double[2];
        for (int turn = 0; turn < 2; turn++)
        {
            final RideSea sea = new RideSea(0.9, PeelSide.LEFT, new Swell(0.7, 9.0, 0.0));
            final Ride ride = start(sea, LONG, 330.0, 1.0);
            for (double time = 0.0; time < 2.0; time += RideSea.STEP)
            {
                sea.advance(RideSea.STEP);
                ride.update(RideSea.STEP, new RideInput(turn, 0.0, false, false));
            }
            pushes[turn] = ride.getPush();
        }
        assertTrue(pushes[1] < pushes[0], pushes[1] + " " + pushes[0]);
    }

    /**
     * Test that a swell too weak for the board leaves it behind, sooner after a poor take-off, and that the board goes
     * up to its crest meanwhile.
     */
    @Test
    void testWeak()
    {
        final double[] times = new double[2];
        for (int rank = 0; rank < 2; rank++)
        {
            final RideSea sea = new RideSea(0.9, PeelSide.LEFT, new Swell(0.5, 9.0, 0.0));
            final Ride ride = start(sea, LONG, 330.0, rank);
            final double height = ride.getHeight();
            assertSame(RideEnd.WEAK, play(sea, ride, 0.0));
            assertTrue(ride.getHeight() > height);
            assertEquals(0.0, ride.getPush());
            times[rank] = ride.getTime();
        }
        assertTrue(times[0] < times[1], times[0] + " " + times[1]);
        assertTrue(times[0] > 1.0);
    }

    /**
     * Test that a small swell gets too slow in the shallow water before it breaks.
     */
    @Test
    void testSlow()
    {
        final RideSea sea = new RideSea(0.9, PeelSide.LEFT, new Swell(0.6, 9.0, 0.0));
        final Ride ride = start(sea, LONG, 240.0, 1.0);
        final RideEnd end = play(sea, ride, 0.0);
        assertSame(RideEnd.SLOW, end);
        assertTrue(ride.getWave().getSpeed(ride.getX()) < SwellTuning.SWELL_SLOW);
        assertNotEquals(0.0, ride.getPush());
    }

    /**
     * Test that the speed asked by a swell is within reach of the boards that float, sprinting, and of none at rest.
     */
    @Test
    void testPace()
    {
        for (final Board board : BIG)
        {
            final Rider rider = new Rider(0.0, board, 0.5);
            final double asked = SwellTuning.SWELL_SPEED - rider.getGlide();
            assertTrue(rider.getPaddle(Tuning.SPRINT_RATE) > asked, board.toString());
            assertTrue(rider.getPaddle(0.0) < asked, board.toString());
        }
    }
}
