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
package com.b3dgs.swellwindow.surfer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.IntFunction;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Current;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Test {@link Surfer}, with its {@link SurferState} and its {@link SurferSea}.
 */
final class SurferTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-6;
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;
    /** Length of the beach, in meters. */
    private static final double LENGTH = 1000.0;
    /** Middle of the beach, in meters. */
    private static final double MIDDLE = LENGTH / 2.0;
    /** Slope of the bed of the test, without unit. */
    private static final double SLOPE = 0.02;
    /** Highest place across the shore, in meters. */
    private static final double TOP = SeaTuning.SEA_OUT - Tuning.PLAYER_MARGIN;
    /** Lowest place across the shore, in meters. */
    private static final double BOTTOM = Tuning.PLAYER_MARGIN - Tuning.VIEW_LAND;
    /** Depth where the player neither enters the water nor leaves it, in meters. */
    private static final double BETWEEN = (Tuning.PLAYER_ENTRY_DEPTH + Tuning.PLAYER_EXIT_DEPTH) / 2.0;
    /** Dry sand everywhere. */
    private static final SurferWater SAND = new Flat(-1.0, Current.NONE);
    /** Still and deep water everywhere. */
    private static final SurferWater DEEP = new Flat(2.0, Current.NONE);

    /**
     * Water of the same depth everywhere.
     * 
     * @param level The depth, in meters.
     * @param flow The current.
     */
    private record Flat(double level, Current flow) implements SurferWater
    {
        @Override
        public double depth(double x, double y)
        {
            return level;
        }

        @Override
        public Current current(double x, double y)
        {
            return flow;
        }
    }

    /**
     * Water over an even slope.
     * 
     * @param level The level of the water, in meters.
     * @param flow The current.
     */
    private record Slope(double level, Current flow) implements SurferWater
    {
        @Override
        public double depth(double x, double y)
        {
            return SLOPE * y + level;
        }

        @Override
        public Current current(double x, double y)
        {
            return flow;
        }
    }

    /**
     * The whole state of a player after a step.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @param facing The direction faced.
     * @param state The state.
     * @param stateTime The time in the state, in seconds.
     * @param speed The speed, in meters per second.
     */
    private record Snapshot(double x, double y, Facing facing, SurferState state, double stateTime, double speed)
    {
        /**
         * Take the state of a player.
         * 
         * @param surfer The player.
         * @return The state.
         */
        private static Snapshot of(Surfer surfer)
        {
            return new Snapshot(surfer.getX(),
                                surfer.getY(),
                                surfer.getFacing(),
                                surfer.getState(),
                                surfer.getStateTime(),
                                surfer.getSpeed());
        }
    }

    /**
     * Create a player in the middle of the beach.
     * 
     * @return The player.
     */
    private static Surfer create()
    {
        return new Surfer(LENGTH, MIDDLE, 0.0);
    }

    /**
     * Create a player on the board in the middle of the beach, in deep water.
     * 
     * @return The player.
     */
    private static Surfer createAfloat()
    {
        final Surfer surfer = create();
        run(surfer, 2.0 * Tuning.PLAYER_TRANSITION_SECONDS, 0.0, 0.0, DEEP);
        assertSame(SurferState.FLOATING, surfer.getState());
        return surfer;
    }

    /**
     * Ask the same move for some time.
     * 
     * @param surfer The player.
     * @param seconds The time, in seconds.
     * @param moveX The move alongshore.
     * @param moveY The move toward the ocean.
     * @param water The water.
     * @return The states met, each once in a row.
     */
    private static List<SurferState> run(Surfer surfer, double seconds, double moveX, double moveY, SurferWater water)
    {
        final List<SurferState> states = new ArrayList<>();
        final long steps = Math.round(seconds / STEP);
        for (long i = 0; i < steps; i++)
        {
            surfer.update(STEP, moveX, moveY, water);
            if (states.isEmpty() || states.get(states.size() - 1) != surfer.getState())
            {
                states.add(surfer.getState());
            }
        }
        return states;
    }

    /**
     * Assert that the player goes through a whole transition from its first step, its progress always growing.
     * 
     * @param surfer The player, whose next step begins the transition.
     * @param transition The transition.
     * @param moveY The move toward the ocean at the first step, none after.
     * @param water The water.
     */
    private static void assertTransition(Surfer surfer, SurferState transition, double moveY, SurferWater water)
    {
        surfer.update(STEP, 0.0, moveY, water);
        assertSame(transition, surfer.getState());
        assertEquals(STEP, surfer.getStateTime(), PRECISION);

        double time = 0.0;
        double progress = 0.0;
        while (surfer.getState() == transition)
        {
            assertTrue(surfer.getProgress() > progress && surfer.getProgress() <= 1.0);
            progress = surfer.getProgress();
            time += STEP;
            surfer.update(STEP, 0.0, 0.0, water);
        }
        assertEquals(1.0, progress, PRECISION);
        assertEquals(Tuning.PLAYER_TRANSITION_SECONDS, time, STEP + PRECISION);
        assertEquals(0.0, surfer.getProgress());
    }

    /**
     * Play a recorded sequence of moves, each held for a while.
     * 
     * @param surfer The player.
     * @param waters The water of each step.
     * @return The state after each step.
     */
    private static List<Snapshot> replay(Surfer surfer, IntFunction<SurferWater> waters)
    {
        final int hold = 120;
        final RandomSource random = new RandomSource(3L);
        final List<Snapshot> states = new ArrayList<>();
        double moveX = 0.0;
        double moveY = 0.0;
        for (int i = 0; i < 12_000; i++)
        {
            if (i % hold == 0)
            {
                final boolean still = random.nextInt(4) == 0;
                final double way = i / hold % 10 < 4 ? 1.0 : -1.0;
                moveX = still ? 0.0 : 2.0 * random.nextDouble() - 1.0;
                moveY = still ? 0.0 : way * random.nextDouble();
            }
            surfer.update(STEP, moveX, moveY, waters.apply(i));
            states.add(Snapshot.of(surfer));
        }
        return states;
    }

    /**
     * Play the recorded moves on the beach of the first scene, from its waterline.
     * 
     * @return The state after each step.
     */
    private static List<Snapshot> replayBeach()
    {
        final Weather weather = new Weather(Tuning.VIEW_SEED);
        final Beach beach = new Sandbanks(weather,
                                          Tuning.VIEW_SEED,
                                          Tuning.BEACH_UNITS,
                                          Tuning.BEACH_FACE_SLOPE).at(Tuning.VIEW_DAY);
        final Conditions conditions = weather.at(Tuning.VIEW_DAY, Tuning.VIEW_SLOT);
        final double start = Calendar.time(Tuning.VIEW_DAY, Tuning.VIEW_SLOT);
        final double x = beach.getLength() / 2.0;
        return replay(new Surfer(beach.getLength(), x, beach.waterline(x, Tide.level(start))),
                      step -> new SurferSea(beach, start + step * STEP, conditions));
    }

    /**
     * Assert that a replay without waves met every state but those of a pass and of a ride.
     * 
     * @param states The state after each step.
     */
    private static void assertEveryState(List<Snapshot> states)
    {
        final Set<SurferState> met = EnumSet.noneOf(SurferState.class);
        states.forEach(state -> met.add(state.state()));
        final Set<SurferState> all = EnumSet.allOf(SurferState.class);
        all.removeIf(SurferState::isPassing);
        all.removeIf(SurferState::isOnWave);
        assertEquals(all, met);
    }

    /**
     * Test the rules the numbers must keep: the depths in order, wading slower than walking, and the player able to
     * come back against the strongest rip.
     */
    @Test
    void testTuning()
    {
        assertTrue(Tuning.PLAYER_WADE_DEPTH > 0.0);
        assertTrue(Tuning.PLAYER_EXIT_DEPTH > Tuning.PLAYER_WADE_DEPTH);
        assertTrue(Tuning.PLAYER_ENTRY_DEPTH > Tuning.PLAYER_EXIT_DEPTH);
        assertTrue(Tuning.PLAYER_WALK_SPEED > Tuning.PLAYER_WADE_SPEED);
        assertTrue(Tuning.PLAYER_PADDLE_SPEED > Tuning.PLAYER_CURRENT_FACTOR * Tuning.RIP_SPEED_MAX);
    }

    /**
     * Test the start: standing at its place, facing the ocean, brought back within the limits.
     */
    @Test
    void testStart()
    {
        final Surfer surfer = create();
        assertEquals(new Snapshot(MIDDLE, 0.0, Facing.UP, SurferState.STANDING, 0.0, 0.0), Snapshot.of(surfer));
        assertEquals(0.0, surfer.getProgress());
        assertFalse(surfer.isMoving());

        final Surfer low = new Surfer(LENGTH, -1.0, -LENGTH);
        assertEquals(Tuning.PLAYER_MARGIN, low.getX());
        assertEquals(BOTTOM, low.getY());
        final Surfer high = new Surfer(LENGTH, 2.0 * LENGTH, LENGTH);
        assertEquals(LENGTH - Tuning.PLAYER_MARGIN, high.getX());
        assertEquals(TOP, high.getY());
    }

    /**
     * Test the way from the dry sand to the ocean: walking, wading slower, entering at the entry depth, then paddling.
     */
    @Test
    void testWalkIntoWater()
    {
        final SurferWater water = new Slope(0.0, Current.NONE);
        final Surfer surfer = new Surfer(LENGTH, MIDDLE, -20.0);
        final List<SurferState> states = new ArrayList<>();
        final List<Double> speeds = new ArrayList<>();
        double entry = 0.0;
        while (surfer.getState() != SurferState.PADDLING)
        {
            final double depth = water.depth(surfer.getX(), surfer.getY());
            surfer.update(STEP, 0.0, 1.0, water);
            final double speed = Math.round(10.0 * surfer.getSpeed()) / 10.0;
            if (states.isEmpty() || states.get(states.size() - 1) != surfer.getState())
            {
                states.add(surfer.getState());
                entry = surfer.getState() == SurferState.ENTERING ? depth : entry;
            }
            if (speeds.isEmpty() || speeds.get(speeds.size() - 1).doubleValue() != speed)
            {
                speeds.add(Double.valueOf(speed));
            }
        }
        assertEquals(List.of(SurferState.WALKING, SurferState.ENTERING, SurferState.PADDLING), states);
        assertEquals(List.of(Double.valueOf(Tuning.PLAYER_WALK_SPEED),
                             Double.valueOf(Tuning.PLAYER_WADE_SPEED),
                             Double.valueOf(Tuning.PLAYER_PADDLE_SPEED)),
                     speeds);
        assertEquals(Tuning.PLAYER_ENTRY_DEPTH, entry, SLOPE * Tuning.PLAYER_WADE_SPEED * STEP + PRECISION);
        assertEquals(MIDDLE, surfer.getX());
    }

    /**
     * Test the way back: paddling, exiting at the exit depth, then walking on the sand.
     */
    @Test
    void testPaddleBack()
    {
        final SurferWater water = new Slope(0.0, Current.NONE);
        final Surfer surfer = createAfloat();
        run(surfer, 15.0, 0.0, 1.0, DEEP);
        double exit = 0.0;
        final List<SurferState> states = new ArrayList<>();
        for (int i = 0; i < 16 * Game.RATE; i++)
        {
            final double depth = water.depth(surfer.getX(), surfer.getY());
            surfer.update(STEP, 0.0, -1.0, water);
            if (states.isEmpty() || states.get(states.size() - 1) != surfer.getState())
            {
                states.add(surfer.getState());
                exit = surfer.getState() == SurferState.EXITING ? depth : exit;
            }
        }
        assertEquals(List.of(SurferState.PADDLING, SurferState.EXITING, SurferState.WALKING), states);
        assertEquals(Tuning.PLAYER_EXIT_DEPTH, exit, SLOPE * Tuning.PLAYER_PADDLE_SPEED * STEP + PRECISION);
        assertTrue(surfer.getY() < 0.0);
        assertSame(Facing.DOWN, surfer.getFacing());
    }

    /**
     * Test that both transitions last their time and go to their end when the move stops.
     */
    @Test
    void testTransitionCompletes()
    {
        final Surfer surfer = create();
        run(surfer, 1.0, 0.0, 1.0, SAND);
        assertTransition(surfer, SurferState.ENTERING, 1.0, DEEP);
        assertSame(SurferState.FLOATING, surfer.getState());
        assertTransition(surfer, SurferState.EXITING, -1.0, SAND);
        assertSame(SurferState.STANDING, surfer.getState());
    }

    /**
     * Test that a transition goes to its end when the depth changes back, then gives way to the other one.
     */
    @Test
    void testTransitionReversed()
    {
        final Surfer surfer = create();
        final double seconds = Tuning.PLAYER_TRANSITION_SECONDS;
        surfer.update(STEP, 0.0, 0.0, DEEP);
        assertEquals(List.of(SurferState.ENTERING, SurferState.EXITING),
                     run(surfer, 1.5 * seconds, 0.0, 0.0, SAND));
        assertEquals(List.of(SurferState.EXITING, SurferState.ENTERING), run(surfer, seconds, 0.0, 0.0, DEEP));
    }

    /**
     * Test that the player moves at the wading speed during a transition, not carried by the current.
     */
    @Test
    void testTransitionSpeed()
    {
        final Surfer surfer = create();
        surfer.update(STEP, 1.0, 0.0, new Flat(2.0, new Current(1.0, 1.0)));
        assertSame(SurferState.ENTERING, surfer.getState());
        assertEquals(Tuning.PLAYER_WADE_SPEED, surfer.getSpeed(), PRECISION);
        assertEquals(0.0, surfer.getY());
    }

    /**
     * Test that a level which swings between both depths changes nothing, on the feet and on the board.
     */
    @Test
    void testNoFlicker()
    {
        final Surfer standing = create();
        final Surfer floating = createAfloat();
        final double swing = 0.9 * (Tuning.PLAYER_ENTRY_DEPTH - BETWEEN);
        for (int i = 0; i < 10 * Game.RATE; i++)
        {
            final SurferWater water = new Flat(BETWEEN + swing * StrictMath.sin(i), Current.NONE);
            standing.update(STEP, 0.0, 0.0, water);
            floating.update(STEP, 0.0, 0.0, water);
            assertSame(SurferState.STANDING, standing.getState());
            assertSame(SurferState.FLOATING, floating.getState());
        }
    }

    /**
     * Test that a rising tide makes a standing player enter the water, and a falling one makes a floating player leave
     * it, without any move.
     */
    @Test
    void testTide()
    {
        final Surfer surfer = create();
        final Set<SurferState> met = EnumSet.noneOf(SurferState.class);
        for (int i = 0; i < 10 * Game.RATE; i++)
        {
            surfer.update(STEP, 0.0, 0.0, new Slope(0.1 * i * STEP, Current.NONE));
            met.add(surfer.getState());
        }
        assertEquals(EnumSet.of(SurferState.STANDING, SurferState.ENTERING, SurferState.FLOATING), met);
        assertSame(SurferState.FLOATING, surfer.getState());

        final SurferWater dried = new Slope(Tuning.PLAYER_EXIT_DEPTH, Current.NONE);
        assertEquals(List.of(SurferState.EXITING, SurferState.STANDING), run(surfer, 1.0, 0.0, 0.0, dried));
        assertEquals(0.0, surfer.getY());
    }

    /**
     * Test the speeds on the sand, wading and paddling, for a straight move, a diagonal one and half a move.
     */
    @Test
    void testSpeeds()
    {
        final SurferWater shallow = new Flat(Tuning.PLAYER_WADE_DEPTH, Current.NONE);
        for (final double[] move : new double[][] {{1.0, 0.0, 1.0}, {1.0, -1.0, 1.0}, {3.0, 0.0, 1.0}, {0.0, 0.5, 0.5}})
        {
            final Surfer surfer = create();
            surfer.update(STEP, move[0], move[1], SAND);
            assertEquals(move[2] * Tuning.PLAYER_WALK_SPEED, surfer.getSpeed(), PRECISION);
            assertTrue(surfer.isMoving());

            surfer.update(STEP, move[0], move[1], shallow);
            assertSame(SurferState.WALKING, surfer.getState());
            assertEquals(move[2] * Tuning.PLAYER_WADE_SPEED, surfer.getSpeed(), PRECISION);

            final Surfer afloat = createAfloat();
            afloat.update(STEP, move[0], move[1], DEEP);
            assertSame(SurferState.PADDLING, afloat.getState());
            assertEquals(move[2] * Tuning.PLAYER_PADDLE_SPEED, afloat.getSpeed(), PRECISION);
        }
    }

    /**
     * Test that a player on the board is carried by the current, and adds its own speed when paddling.
     */
    @Test
    void testCurrent()
    {
        final SurferWater water = new Flat(2.0, new Current(-0.5, 1.0));
        final double along = -0.5 * Tuning.PLAYER_CURRENT_FACTOR;
        final double out = Tuning.PLAYER_CURRENT_FACTOR;

        final Surfer floating = createAfloat();
        run(floating, 1.0, 0.0, 0.0, water);
        assertSame(SurferState.FLOATING, floating.getState());
        assertTrue(floating.isMoving());
        assertEquals(StrictMath.hypot(along, out), floating.getSpeed(), PRECISION);
        assertEquals(MIDDLE + along, floating.getX(), PRECISION);
        assertEquals(out, floating.getY(), PRECISION);
        assertSame(Facing.UP, floating.getFacing());

        final Surfer paddling = createAfloat();
        run(paddling, 1.0, 1.0, 0.0, water);
        assertEquals(MIDDLE + along + Tuning.PLAYER_PADDLE_SPEED, paddling.getX(), PRECISION);
        assertEquals(out, paddling.getY(), PRECISION);
    }

    /**
     * Test the ends of the beach and of the view, with the slide along them, and against a corner.
     */
    @Test
    void testLimits()
    {
        final double right = LENGTH - Tuning.PLAYER_MARGIN;
        for (final double side : new double[] {-1.0, 1.0})
        {
            final double endX = side < 0.0 ? Tuning.PLAYER_MARGIN : right;
            final double endY = side < 0.0 ? BOTTOM : TOP;
            final double slide = Tuning.PLAYER_WALK_SPEED / Math.sqrt(2.0);

            final Surfer along = new Surfer(LENGTH, endX, 0.0);
            run(along, 1.0, side, 1.0, SAND);
            assertEquals(endX, along.getX());
            assertEquals(slide, along.getY(), PRECISION);
            assertEquals(slide, along.getSpeed(), PRECISION);

            final Surfer across = new Surfer(LENGTH, MIDDLE, endY);
            run(across, 1.0, 1.0, side, SAND);
            assertEquals(endY, across.getY());
            assertEquals(MIDDLE + slide, across.getX(), PRECISION);

            final Surfer corner = new Surfer(LENGTH, endX, endY);
            run(corner, 1.0, side, side, SAND);
            assertSame(SurferState.WALKING, corner.getState());
            assertFalse(corner.isMoving());
            assertEquals(0.0, corner.getSpeed());
        }
    }

    /**
     * Test that a current does not carry the player far over the limit of the sea, that holds it there.
     */
    @Test
    void testLimitCurrent()
    {
        final Surfer surfer = createAfloat();
        run(surfer, 300.0, 0.0, 0.0, new Flat(2.0, new Current(0.0, 1.0)));
        assertTrue(surfer.getY() > SeaTuning.SEA_LIMIT);
        assertTrue(surfer.getY() < SeaTuning.SEA_LIMIT + SeaTuning.SEA_LIMIT_WAY / 2.0);
        assertEquals(0.0, surfer.getSpeed(), 1.0E-3);
    }

    /**
     * Test that the player faces its move in the eight directions, and still does when the move stops.
     */
    @Test
    void testFacing()
    {
        final Surfer surfer = create();
        for (final Facing facing : Facing.values())
        {
            final double angle = StrictMath.toRadians(facing.getAngle());
            surfer.update(STEP, StrictMath.cos(angle), StrictMath.sin(angle), SAND);
            assertSame(facing, surfer.getFacing());
            surfer.update(STEP, 0.0, 0.0, SAND);
            assertSame(SurferState.STANDING, surfer.getState());
            assertSame(facing, surfer.getFacing());
        }
    }

    /**
     * Test that the time spent in a state starts again with each state.
     */
    @Test
    void testStateTime()
    {
        final Surfer surfer = create();
        run(surfer, 1.0, 1.0, 0.0, SAND);
        assertEquals(1.0, surfer.getStateTime(), PRECISION);
        surfer.update(STEP, 0.0, 0.0, SAND);
        assertEquals(STEP, surfer.getStateTime(), PRECISION);
    }

    /**
     * Test that the same recorded moves give the same states again on an even slope.
     */
    @Test
    void testReplay()
    {
        final SurferWater water = new Slope(0.0, new Current(0.1, 0.2));
        final List<Snapshot> states = replay(create(), step -> water);
        assertEveryState(states);
        assertEquals(states, replay(create(), step -> water));
    }

    /**
     * Test that the same recorded moves give the same states again on a beach of a game, with its tide and its
     * currents, all made again from the seed.
     */
    @Test
    void testReplayBeach()
    {
        final List<Snapshot> states = replayBeach();
        assertEveryState(states);
        assertEquals(states, replayBeach());
    }

    /**
     * Test that the water of a beach is the one of its bed, its tide and its current.
     */
    @Test
    void testSea()
    {
        final Weather weather = new Weather(Tuning.VIEW_SEED);
        final Beach beach = Beach.first(Tuning.VIEW_SEED, Tuning.BEACH_UNITS, Tuning.BEACH_FACE_SLOPE);
        final double time = Calendar.time(Tuning.VIEW_DAY, Slot.MORNING);
        final Conditions conditions = weather.at(time);
        final SurferWater sea = new SurferSea(beach, time, conditions);
        assertEquals(beach.depth(MIDDLE, 90.0) + Tide.level(time), sea.depth(MIDDLE, 90.0));
        assertEquals(beach.current(MIDDLE, 90.0, time, conditions), sea.current(MIDDLE, 90.0));
    }

    /**
     * Test the values refused at the creation.
     */
    @Test
    void testInvalidStart()
    {
        final double margins = 2.0 * Tuning.PLAYER_MARGIN;
        assertThrows(IllegalArgumentException.class, () -> new Surfer(Double.NaN, 0.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new Surfer(margins, 0.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new Surfer(LENGTH, Double.NaN, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new Surfer(LENGTH, 0.0, Double.NEGATIVE_INFINITY));
    }

    /**
     * Test the values refused by a step, which leave the state as it was.
     */
    @Test
    void testInvalidStep()
    {
        final Surfer surfer = createAfloat();
        final Snapshot before = Snapshot.of(surfer);
        final SurferWater noDepth = new Flat(Double.NaN, Current.NONE);
        final SurferWater noAlong = new Flat(2.0, new Current(Double.NaN, 0.0));
        final SurferWater noOut = new Flat(2.0, new Current(0.0, Double.POSITIVE_INFINITY));
        final Class<IllegalArgumentException> refused = IllegalArgumentException.class;

        assertThrows(refused, () -> surfer.update(0.0, 1.0, 0.0, DEEP));
        assertThrows(refused, () -> surfer.update(-STEP, 1.0, 0.0, DEEP));
        assertThrows(refused, () -> surfer.update(Double.NaN, 1.0, 0.0, DEEP));
        assertThrows(refused, () -> surfer.update(STEP, Double.NaN, 0.0, DEEP));
        assertThrows(refused, () -> surfer.update(STEP, 0.0, Double.POSITIVE_INFINITY, DEEP));
        assertThrows(refused, () -> surfer.update(STEP, 1.0, 0.0, noDepth));
        assertThrows(refused, () -> surfer.update(STEP, 1.0, 0.0, noAlong));
        assertThrows(refused, () -> surfer.update(STEP, 1.0, 0.0, noOut));
        assertEquals(before, Snapshot.of(surfer));
    }
}
