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
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.body.Skill;
import com.b3dgs.swellwindow.body.Skills;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.TimingAid;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearEffect;

/**
 * Test {@link Ride}.
 */
final class RideTest
{
    /** A beginner. */
    private static final Rider RIDER = new Rider(0.1, Board.FUNBOARD, 0.0);
    /** Way inside of the break where the foam of a wave of 1.7 meters is small enough, in meters. */
    private static final double FOAM = 30.0;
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
     * Stay in the pocket.
     * 
     * @param ride The ride.
     * @return Nothing: the wave holds the surfer there.
     */
    private static RideInput hold(Ride ride)
    {
        return RideInput.NONE;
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
        final RideSea other = RideSea.open(PeelSide.LEFT);
        final double speed = play(other, other.takeOff(RIDER), RideTest::hold).topSpeed();
        assertEquals(speed, play(sea, ride, RideTest::hold).topSpeed(), 1.0);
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
            final Ride start = sea.takeOff(RIDER);
            final RideLine line = new RideLine(start.getWave(), RIDER, start.getX(), 1.0, 1.0);
            final double height = line.getHeight();
            final double move = i == 0 ? -1.0 : 1.0;
            for (int step = 0; step < Game.RATE / 3; step++)
            {
                sea.advance(RideSea.STEP);
                line.steer(RideSea.STEP, new RideInput(0.0, move, false, false));
            }
            assertEquals(move, Math.signum(line.getHeight() - height));
            assertEquals(move, Math.signum(line.getClimb()));
            speeds[i] = line.getSpeed();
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
        assertTrue(RideSea.getFoamDistance(ride, 60.0) > 0.0);
        assertTrue(RideSea.getFoamDistance(ride, 60.0) <= 60.0);
        assertEquals(1.0, ride.getFacing().getAngle() >= 180.0 ? 1.0 : 0.0);
    }

    /**
     * Test another surfer in the way: the line goes no faster than it for the time it is there, and a fall on its board
     * ends the ride once.
     */
    @Test
    void testCut()
    {
        final double[] ways = new double[2];
        for (int i = 0; i < ways.length; i++)
        {
            final RideSea sea = RideSea.open(PeelSide.LEFT);
            final Ride ride = sea.takeOff(RIDER);
            final double start = ride.getX();
            assertEquals(start, ride.getStartX());
            for (int step = 0; step < Game.RATE / 2; step++)
            {
                sea.advance(RideSea.STEP);
                if (i == 1)
                {
                    ride.block(0.3);
                }
                ride.update(RideSea.STEP, hold(ride));
            }
            ways[i] = ride.getX() - start;
            assertEquals(start, ride.getStartX());
            ride.hit();
            assertTrue(ride.isOver());
            assertEquals(RideEnd.CUT, ride.getRecord().orElseThrow().end());
            ride.hit();
            assertEquals(RideEnd.CUT, ride.getRecord().orElseThrow().end());
        }
        assertTrue(ways[1] < 0.5 && ways[0] > 4.0 * ways[1], ways[0] + " " + ways[1]);
    }

    /**
     * Test two surfers in the way at the same step: the ride is the one behind the slower alone, whichever is told first.
     */
    @Test
    void testCutTwice()
    {
        final double alone = getHeld(0.0);
        assertTrue(alone < 0.5, "alone " + alone);
        assertEquals(alone, getHeld(0.0, 17.6));
        assertEquals(alone, getHeld(17.6, 0.0));
        assertTrue(getHeld(17.6) > 4.0 * alone, "the faster one holds");
    }

    /**
     * Get the way ridden in half a second behind other surfers.
     * 
     * @param speeds The largest speed each leaves, in the order they are told at each step, in meters per second.
     * @return The way alongshore, in meters.
     */
    private static double getHeld(double... speeds)
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final Ride ride = sea.takeOff(RIDER);
        final double start = ride.getX();
        for (int step = 0; step < Game.RATE / 2; step++)
        {
            sea.advance(RideSea.STEP);
            for (final double speed : speeds)
            {
                ride.block(speed);
            }
            ride.update(RideSea.STEP, hold(ride));
        }
        return ride.getX() - start;
    }

    /**
     * Test that a move back toward the foam never takes the surfer backward along the wave, on both sides: it slows
     * down, and the foam comes to it.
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
            assertTrue(lowest > 0.0, "lowest " + lowest);
            assertEquals(RideEnd.CAUGHT, ride.getRecord().orElseThrow().end());
        }
    }

    /**
     * Pump to the shoulder, do the first cutback offered at its best moment, then slow down for good.
     * 
     * @param rider The surfer.
     * @return What the cutback did.
     */
    private static Turn cut(Rider rider)
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final Ride ride = sea.takeOff(rider);
        double far = 0.0;
        double back = 0.0;
        double heading = 1.0;
        double steered = 1.0;
        double low = 1.0;
        double high = 0.0;
        double after = 0.0;
        double started = 0.0;
        double seconds = 0.0;
        while (!ride.isOver())
        {
            final boolean offered = ride.getOffer().filter(Manoeuvre.CUTBACK::equals).isPresent();
            final boolean act = offered && ride.getGauge().filter(gauge -> gauge.getLeft() <= RideSea.STEP).isPresent();
            sea.advance(RideSea.STEP);
            final boolean before = started <= 0.0;
            final double up = ride.getBreakIn() < 2.5 ? RidePilot.pump(ride) : RidePilot.reach(ride, 0.5);
            ride.update(RideSea.STEP, new RideInput(before ? 0.0 : -1.0, before ? up : 0.0, act, false));
            if (ride.getManoeuvre().filter(Manoeuvre.CUTBACK::equals).isPresent())
            {
                started = started > 0.0 ? started : ride.getTime();
                seconds = ride.getTime() - started;
                far = Math.max(far, ride.getX());
                back = Math.max(back, far - ride.getX());
                heading = Math.min(heading, ride.getHeading());
                low = Math.min(low, ride.getHeight());
                high = Math.max(high, ride.getHeight());
                after = ride.getBreakIn();
            }
            else if (started > 0.0)
            {
                steered = Math.min(steered, ride.getHeading());
            }
        }
        assertTrue(started > 0.0, "no cutback");
        return new Turn(back, heading, steered, high - low, after, seconds);
    }

    /**
     * Test that a cutback is a way back: it turns the surfer back toward the foam for some meters, over most of the
     * face, then with the peel again before the foam, and the move back held after it only slows it down.
     */
    @Test
    void testCutback()
    {
        final Turn turn = cut(EXPERT);
        final String told = turn.toString();
        assertTrue(turn.back() > 7.0, told);
        assertTrue(turn.heading() < -0.6, told);
        assertTrue(turn.face() > 0.8, told);
        assertTrue(turn.seconds() > Manoeuvre.CUTBACK.getSeconds() - 0.05, told);
        assertTrue(turn.seconds() < 1.5 * Manoeuvre.CUTBACK.getSeconds(), told);
        assertTrue(turn.after() > RideTuning.MANOEUVRE_LEFT / 2.0, told);
        assertTrue(turn.steered() >= 0.0, told);
    }

    /**
     * Test that a longer board does the same cutback narrower.
     */
    @Test
    void testCutbackLongboard()
    {
        final Turn narrow = cut(new Rider(1.0, Board.LONGBOARD, 0.0));
        final Turn wide = cut(EXPERT);
        assertTrue(narrow.back() < wide.back() - 1.0, narrow + " " + wide);
        assertTrue(narrow.back() > 2.0, narrow.toString());
        assertTrue(narrow.face() < wide.face(), narrow + " " + wide);
    }

    /**
     * Test a ride in the foam: straight to the shore, to both sides as asked, without any manoeuvre however the surfer
     * presses, up to the shallows; its record has the height of the foam.
     */
    @Test
    void testFoam()
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final Ride ride = sea.takeFoam(RIDER, FOAM);
        assertTrue(ride.isInFoam());
        final double x = ride.getX();
        final double y = ride.getY();
        final RideRecord ridden = play(sea, ride, one ->
        {
            assertTrue(one.getOffer().isEmpty());
            assertTrue(one.getManoeuvre().isEmpty());
            assertFalse(one.isClosing());
            assertTrue(one.getHeight() < 0.2);
            return new RideInput(0.0, one.getTime() % 2.0 < 1.0 ? 1.0 : -1.0, true, true);
        });
        assertEquals(x, ride.getX(), 1.0E-9);
        assertTrue(ride.getY() < y - 10.0, "to " + ride.getY());
        assertEquals(Facing.DOWN, ride.getFacing());
        assertTrue(ridden.manoeuvres().isEmpty());
        assertTrue(ridden.height() <= RideTuning.FOAM_HEIGHT_MAX);
        assertTrue(ridden.height() < ride.getWave().getHeight());
        assertTrue(EnumSet.of(RideEnd.SHORE, RideEnd.FADED).contains(ridden.end()), ridden.toString());
        assertTrue(ride.getFall().isEmpty());
    }

    /**
     * Test the move in the foam: to the side asked, whatever the one the wave opens to, and a longer board slower.
     */
    @Test
    void testFoamSides()
    {
        final double[] ways = new double[3];
        for (int i = 0; i < ways.length; i++)
        {
            final RideSea sea = RideSea.open(PeelSide.LEFT);
            final Ride ride = sea.takeFoam(new Rider(0.1, i < 2 ? Board.FUNBOARD : Board.LONGBOARD, 0.0), FOAM);
            final double x = ride.getX();
            final double move = i == 0 ? 1.0 : -1.0;
            for (int step = 0; step < 2 * Game.RATE; step++)
            {
                sea.advance(RideSea.STEP);
                ride.update(RideSea.STEP, new RideInput(move, 0.0, false, false));
            }
            assertEquals(move, Math.signum(ride.getSideSpeed()));
            ways[i] = ride.getX() - x;
        }
        assertTrue(ways[0] > 3.0, "to " + ways[0]);
        assertEquals(-ways[0], ways[1], 1.0E-6);
        assertTrue(ways[2] > ways[1] + 0.3, ways[2] + " " + ways[1]);
    }

    /**
     * Test the foam: a surfer that slows down lets it come, falls, and is handed to the pass.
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
        assertEquals(0.0, RideSea.getFoamDistance(ride, 60.0));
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
     * Test that a surfer that pumps as fast as it can on the shoulder, without any turn back, is left behind.
     */
    @Test
    void testBehind()
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final Ride ride = sea.takeOff(EXPERT);
        final RideRecord ridden = play(sea, ride, one -> new RideInput(0.0, RidePilot.pump(one), false, false));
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
            return new RideInput(0.0, 0.0, act, false);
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
     * A manoeuvre done with some burst.
     * 
     * @param ride The ride, stopped at its end.
     * @param move The manoeuvre.
     * @param face The part of the face it went over.
     */
    private record Effort(Ride ride, RideMove move, double face)
    {
        // Values only.
    }

    /**
     * Ride until the first manoeuvre is over, or the ride.
     * 
     * @param burst The burst left at each step, in points.
     * @return The manoeuvre.
     */
    private static Effort turn(double burst)
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final Ride ride = sea.takeOff(EXPERT);
        double low = Double.POSITIVE_INFINITY;
        double high = Double.NEGATIVE_INFINITY;
        while (!ride.isOver() && (high < low || ride.getManoeuvre().isPresent()))
        {
            sea.advance(RideSea.STEP);
            final boolean act = ride.getGauge().filter(gauge -> gauge.getLeft() <= RideSea.STEP).isPresent();
            ride.update(RideSea.STEP, new RideInput(0.0, 0.0, act, false, TimingAid.NORMAL, burst));
            if (ride.getManoeuvre().isPresent())
            {
                low = Math.min(low, ride.getHeight());
                high = Math.max(high, ride.getHeight());
            }
        }
        ride.stop();
        return new Effort(ride, ride.getRecord().orElseThrow().manoeuvres().get(0), high - low);
    }

    /**
     * Test the burst of a manoeuvre: what its kind costs, taken once, and with less it is still done, takes all there
     * is, goes less far on the face and leaves the surfer slower.
     */
    @Test
    void testBurst()
    {
        final Effort full = turn(EnergyTuning.BURST_TANK);
        final double cost = full.ride().getBurst(full.move().manoeuvre());
        assertTrue(cost < full.move().manoeuvre().getBurst(), "an expert pays less");
        assertFalse(full.ride().isWeak());
        assertEquals(cost, full.ride().takeBurst(), 1.0E-6);
        assertEquals(0.0, full.ride().takeBurst());

        final Effort just = turn(cost);
        assertFalse(just.ride().isWeak());
        assertEquals(full.ride().getSpeed(), just.ride().getSpeed(), 1.0E-6);

        final Effort poor = turn(cost / 2.0);
        assertTrue(poor.ride().isWeak());
        assertEquals(full.move(), poor.move());
        assertEquals(cost / 2.0, poor.ride().takeBurst(), 1.0E-6);
        assertTrue(poor.ride().getSpeed() < full.ride().getSpeed());
        assertTrue(poor.face() < full.face(), poor.face() + " of " + full.face());

        final Effort none = turn(0.0);
        assertTrue(none.ride().isWeak());
        assertEquals(full.move(), none.move());
        assertEquals(0.0, none.ride().takeBurst());
        assertTrue(none.ride().getSpeed() < poor.ride().getSpeed());
        assertTrue(none.face() < poor.face(), none.face() + " of " + poor.face());
        assertThrows(IllegalArgumentException.class, () -> new RideInput(0.0, 0.0, false, false, TimingAid.NORMAL, -1.0));
    }

    /**
     * Test what the skill of a manoeuvre changes in it, on the same wave with the same board: a wider turn, over more of
     * the face, that never goes back in the foam.
     */
    @Test
    void testMastered()
    {
        final Skills beginner = Skills.of(1.0).with(Skill.CUTBACK, Skill.CUTBACK.getStart());
        final Turn narrow = cut(new Rider(beginner, GearEffect.of(Board.SHORTBOARD), 0.0));
        final Turn wide = cut(EXPERT);
        final String told = narrow + " " + wide;
        assertTrue(wide.face() > 1.15 * narrow.face(), told);
        // the foam behind limits the way back of both
        assertTrue(wide.back() > 0.85 * narrow.back(), told);
        assertTrue(wide.heading() >= -1.0, told);
        assertTrue(wide.after() > RideTuning.MANOEUVRE_LEFT / 2.0, told);
    }

    /**
     * Test the tries of a ride, that train the skills: one for each press, done, missed or fallen, told once; none for
     * an offer let go.
     */
    @Test
    void testTries()
    {
        for (final double early : new double[] {0.0, 0.5, 5.0, -1.0})
        {
            final RideSea sea = RideSea.open(PeelSide.LEFT);
            final Ride ride = sea.takeOff(RIDER);
            final List<RideTry> tries = new ArrayList<>();
            while (!ride.isOver() && tries.isEmpty())
            {
                sea.advance(RideSea.STEP);
                final boolean act = ride.getGauge().filter(gauge -> gauge.getLeft() <= early).isPresent();
                ride.update(RideSea.STEP, new RideInput(0.0, 0.0, act, false));
                ride.takeTry().ifPresent(tries::add);
                assertEquals(Optional.empty(), ride.takeTry());
            }
            assertEquals(early < 0.0 ? 0 : 1, tries.size());
            tries.forEach(tried -> assertEquals(Boolean.valueOf(early < 0.1), Boolean.valueOf(tried.done())));
        }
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
            inputs.add(new RideInput(2.0 * random.nextDouble() - 1.0,
                                     2.0 * random.nextDouble() - 1.0,
                                     random.nextDouble() < 0.002,
                                     false));
        }
        assertEquals(replay(inputs), replay(inputs));
    }

    /**
     * What a cutback did.
     * 
     * @param back The way back toward the foam, in meters.
     * @param heading The lowest part of the speed along the wave during it.
     * @param steered The lowest one after it.
     * @param face The part of the face it went over.
     * @param after The time left before the wave breaks at its end, in seconds.
     * @param seconds The time it lasted, in seconds.
     */
    private record Turn(double back, double heading, double steered, double face, double after, double seconds)
    {
        // Values only.
    }
}
