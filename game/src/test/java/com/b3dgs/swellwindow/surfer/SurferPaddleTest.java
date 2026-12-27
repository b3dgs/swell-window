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

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Current;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.body.BreathTuning;
import com.b3dgs.swellwindow.body.Comfort;
import com.b3dgs.swellwindow.body.Energy;
import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.body.PaceTuning;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.common.TimedState;
import com.b3dgs.swellwindow.common.TimingAid;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.paddle.PaddleInput;
import com.b3dgs.swellwindow.paddle.PaddleMeetingTest.Front;
import com.b3dgs.swellwindow.paddle.PaddleMeetingTest.Fronts;
import com.b3dgs.swellwindow.paddle.PaddleResult;
import com.b3dgs.swellwindow.paddle.PaddleSession;
import com.b3dgs.swellwindow.paddle.PaddleWaves;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.waves.PaddleWave;
import com.b3dgs.swellwindow.waves.WaveSets;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Test the paddle-out of {@link Surfer}: the waves, the sprint and the energy.
 */
final class SurferPaddleTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-6;
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;
    /** Length of the beach, in meters. */
    private static final double LENGTH = 1000.0;
    /** Middle of the beach, in meters. */
    private static final double MIDDLE = LENGTH / 2.0;
    /** Place of the surfer at the start, in meters from the shoreline. */
    private static final double PLACE = 100.0;
    /** Time the wave of a test reaches this place, in seconds. */
    private static final double ARRIVAL = 5.0;
    /** Height of a wave that can be dived, in meters. */
    private static final double SMALL = 1.0;
    /** Height of a wave too strong for a duck dive, in meters. */
    private static final double BIG = Tuning.PASS_DIVE_HEIGHT + 0.5;
    /** Mean speed without the board over the one at its start. */
    private static final double MEAN = 1.0 - (1.0 - Tuning.PASS_SLOW) / 3.0;
    /** Still and deep water. */
    private static final SurferWater DEEP = new Sea(2.0, Current.NONE);

    /** The surfer. */
    private Surfer surfer = new Surfer(LENGTH, MIDDLE, PLACE, new Energy());
    /** The water. */
    private SurferWater water = DEEP;
    /** The waves. */
    private PaddleWaves waves = PaddleWaves.NONE;
    /** The time as played, in seconds. */
    private double played;
    /** The help for the timed actions. */
    private TimingAid aid = TimingAid.NORMAL;

    /**
     * Water of the same depth everywhere.
     * 
     * @param level The depth, in meters.
     * @param flow The current.
     */
    private record Sea(double level, Current flow) implements SurferWater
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
     * The state of the surfer after a step of a replay.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @param state The state.
     * @param energy The level of energy.
     * @param last The last wave met, <code>null</code> before.
     */
    private record Trace(double x, double y, SurferState state, double energy, PaddleResult last)
    {
        // Values only
    }

    /**
     * Go on for a step.
     * 
     * @param out The move asked toward the ocean.
     * @param act If the action went down.
     * @param paddle If the paddling action went down.
     */
    private void step(double out, boolean act, boolean paddle)
    {
        played += STEP;
        surfer.update(STEP, new PaddleInput(0.0, out, act, paddle, waves, played, 1.0, aid), water);
    }

    /**
     * Go on without any press until a time.
     * 
     * @param out The move asked toward the ocean.
     * @param time The time, in seconds as played.
     */
    private void runTo(double out, double time)
    {
        while (played < time - STEP / 2.0)
        {
            step(out, false, false);
        }
    }

    /**
     * Go on without any press until the gauge of a wave starts.
     * 
     * @param out The move asked toward the ocean.
     * @return The gauge.
     */
    private TimedAction runToGauge(double out)
    {
        for (int i = 0; i < 30 * Game.RATE && surfer.getGauge().isEmpty(); i++)
        {
            step(out, false, false);
        }
        return surfer.getGauge().orElseThrow();
    }

    /**
     * Press once the cursor of the gauge is at a place.
     * 
     * @param out The move asked toward the ocean.
     * @param cursor The place.
     */
    private void press(double out, double cursor)
    {
        final TimedAction gauge = runToGauge(out);
        for (int i = 0; i < 5 * Game.RATE && gauge.getCursor() < cursor; i++)
        {
            step(out, false, false);
        }
        step(out, true, false);
    }

    /**
     * Go on without any press until the wave is passed.
     * 
     * @return The states met.
     */
    private Set<SurferState> finish()
    {
        final Set<SurferState> met = EnumSet.noneOf(SurferState.class);
        for (int i = 0; i < 30 * Game.RATE && surfer.getWave().isPresent(); i++)
        {
            step(0.0, false, false);
            met.add(surfer.getState());
        }
        assertTrue(surfer.getWave().isEmpty());
        return met;
    }

    /**
     * Start again, afloat at the same place, with a wave of a height that comes to it.
     * 
     * @param height The height, in meters.
     */
    private void meet(double height)
    {
        surfer = new Surfer(LENGTH, MIDDLE, PLACE, new Energy());
        played = 0.0;
        waves = Fronts.of(Front.at(ARRIVAL, PLACE, height));
        runTo(0.0, 1.0);
        assertSame(SurferState.FLOATING, surfer.getState());
    }

    /**
     * Dive a wave with the press at a place of the gauge.
     * 
     * @param away The place from the best moment, over the half width of the window.
     * @return The energy it cost.
     */
    private double dive(double away)
    {
        meet(SMALL);
        final TimedAction gauge = runToGauge(0.0);
        final double before = surfer.getEnergy().getEndurance().getLevel();
        press(0.0, gauge.getBest() + away * (gauge.getEnd() - gauge.getBest()));
        final PaddleResult result = surfer.getLastPass().orElseThrow();
        assertSame(SurferState.DIVING, surfer.getState());
        assertTrue(result.isPassed());
        assertEquals(gauge.getQuality(), result.quality());
        assertTrue(result.energy() < result.wave().tumbleEnergy());
        assertEquals(EnumSet.of(SurferState.DIVING, SurferState.FLOATING), withFloating(finish()));
        assertEquals(PLACE, surfer.getY(), PRECISION);
        assertEquals(before, surfer.getEnergy().getEndurance().getLevel() + result.energy(), 1.0);
        return result.energy();
    }

    /**
     * Go on for a step after a pass, and add the state met.
     * 
     * @param met The states met.
     * @return The same states, with the new one.
     */
    private Set<SurferState> withFloating(Set<SurferState> met)
    {
        step(0.0, false, false);
        met.add(surfer.getState());
        return met;
    }

    /**
     * Let a wave take the surfer without any press.
     * 
     * @param height The height, in meters.
     * @return The distance it lost, in meters.
     */
    private double tumble(double height)
    {
        meet(height);
        assertEquals(EnumSet.of(SurferState.FLOATING, SurferState.TUMBLING), finishFrom(runToGauge(0.0)));
        final PaddleResult result = surfer.getLastPass().orElseThrow();
        assertFalse(result.isPassed());
        assertEquals(0.0, result.quality());
        return PLACE - surfer.getY();
    }

    /**
     * Go on without any press from the start of a gauge.
     * 
     * @param gauge The gauge, whose cursor must run.
     * @return The states met.
     */
    private Set<SurferState> finishFrom(TimedAction gauge)
    {
        assertSame(TimedState.RUNNING, gauge.getState());
        return withFloating(finish());
    }

    /**
     * Test the numbers of the passes: the gauge of any wave within the time looked ahead, the drift slower than a wave.
     */
    @Test
    void testTuning()
    {
        assertTrue(Tuning.PASS_LOOK_SECONDS > TimedAction.lead(0.0));
        assertTrue(PaddleSession.AHEAD_SECONDS > Tuning.PASS_LOOK_SECONDS);
        assertTrue(Tuning.PASS_DIVE_SECONDS > Tuning.TIMED_WINDOW_EASY / 2.0);
        assertTrue(Tuning.PASS_BAIL_DRIFT > 0.0);
        assertTrue(Tuning.PASS_SLOW > 0.0 && Tuning.PASS_SLOW < Tuning.PASS_AHEAD);
        assertTrue(Tuning.PASS_AHEAD < 1.0 && Tuning.PASS_FAST > 1.0);
        assertTrue(Tuning.PASS_LEFT_PACE > 1.0);
        assertTrue(Tuning.PASS_TUMBLE_SECONDS_MAX > Tuning.PASS_TUMBLE_SECONDS_MIN);
    }

    /**
     * Test the gauge of a wave: it starts one lead before the front, which comes at the best moment.
     */
    @Test
    void testGauge()
    {
        meet(SMALL);
        assertFalse(surfer.isWaveTooStrong());
        final TimedAction gauge = runToGauge(0.0);
        final PaddleWave wave = surfer.getWave().orElseThrow();
        final double lead = TimedAction.lead(wave.difficulty(surfer.getEnergy().getFatigue(), 1.0));
        assertEquals(ARRIVAL - lead, played, 2.0 * STEP);
        assertFalse(surfer.isWaveTooStrong());
        runTo(0.0, ARRIVAL);
        assertEquals(gauge.getBest(), gauge.getCursor(), 0.02);
        assertSame(TimedState.RUNNING, gauge.getState());
        assertSame(SurferState.FLOATING, surfer.getState());
    }

    /**
     * Test that a surfer that paddles meets the front at the best moment too, on the line it had whatever it asks.
     */
    @Test
    void testGaugePaddling()
    {
        meet(SMALL);
        final TimedAction gauge = runToGauge(1.0);
        final double start = played;
        final double place = surfer.getY();
        final double front = surfer.getWave().orElseThrow().arrival();
        while (played < front)
        {
            step(-1.0, false, false);
            assertSame(SurferState.PADDLING, surfer.getState());
            assertSame(Facing.UP, surfer.getFacing());
        }
        assertEquals(gauge.getBest(), gauge.getCursor(), 0.03);
        assertEquals(place + Tuning.PLAYER_PADDLE_SPEED * (played - start), surfer.getY(), 1.0);
        // under the wave the surfer waits for the press
        step(1.0, false, false);
        final double met = surfer.getY();
        step(1.0, false, false);
        assertEquals(met, surfer.getY());
        step(1.0, true, false);
        assertSame(SurferState.DIVING, surfer.getState());
    }

    /**
     * Test that the best moment stays the arrival of the front when the surfer sprints toward it.
     */
    @Test
    void testGaugeSprint()
    {
        meet(SMALL);
        final TimedAction gauge = runToGauge(1.0);
        final double usual = surfer.getWave().orElseThrow().arrival();
        for (int i = 0; surfer.getWave().orElseThrow().arrival() > played; i++)
        {
            step(1.0, false, i % 6 == 0);
        }
        assertTrue(played < usual);
        assertEquals(gauge.getBest(), gauge.getCursor(), 0.05);
    }

    /**
     * Test the duck dive: no ground lost, and the worse the timing the more energy.
     */
    @Test
    void testDive()
    {
        final double best = dive(0.0);
        final double early = dive(-0.5);
        final double edge = dive(-0.95);
        final double late = dive(0.5);
        assertTrue(best < early && early < edge);
        assertTrue(best < late && late < edge);
    }

    /**
     * Test that a press too early lets the wave take the surfer when it comes, not before, and that a press again does
     * nothing.
     */
    @Test
    void testPressEarly()
    {
        meet(SMALL);
        press(0.0, 0.1);
        final TimedAction gauge = surfer.getGauge().orElseThrow();
        assertSame(TimedState.FAILED, gauge.getState());
        assertTrue(surfer.getLastPass().isEmpty());
        while (played < ARRIVAL - 2.0 * STEP)
        {
            step(0.0, true, false);
            assertSame(SurferState.FLOATING, surfer.getState());
        }
        runTo(0.0, ARRIVAL + 2.0 * STEP);
        assertSame(SurferState.TUMBLING, surfer.getState());
        assertTrue(surfer.getGauge().isEmpty());
        finish();
        assertTrue(surfer.getY() < PLACE);
    }

    /**
     * Get the breath left right after a wave.
     * 
     * @return The breath, in points.
     */
    private double finishBreath()
    {
        finish();
        return surfer.getEnergy().getBreath().getLevel();
    }

    /**
     * Test the breath in a broken wave: a good duck dive keeps it, a poor one takes a little, the time held in the foam
     * takes much more, the more in a larger wave, and it comes back at the surface.
     */
    @Test
    void testBreath()
    {
        meet(SMALL);
        press(0.0, runToGauge(0.0).getBest());
        final double best = finishBreath();
        assertEquals(BreathTuning.BREATH_TANK, best, 1.0);
        meet(SMALL);
        final TimedAction gauge = runToGauge(0.0);
        press(0.0, gauge.getBest() - 0.95 * (gauge.getEnd() - gauge.getBest()));
        final double poor = finishBreath();
        assertTrue(poor < best && poor > best - BreathTuning.BREATH_DIVE);
        meet(BIG);
        runToGauge(0.0);
        step(0.0, true, false);
        assertSame(SurferState.BAILING, surfer.getState());
        final double bail = finishBreath();
        tumble(SMALL);
        // it is back at the surface for a few steps
        final double small = surfer.getEnergy().getBreath().getLevel();
        assertTrue(bail < poor && small < bail, small + " under " + bail);
        assertTrue(surfer.getEnergy().getBreath().isShort());
        runTo(0.0, played + 5.0);
        assertEquals(small + 5.0 * BreathTuning.BREATH_REST, surfer.getEnergy().getBreath().getLevel(), 0.2);
        tumble(BIG);
        assertTrue(surfer.getEnergy().getBreath().getLevel() < small);
    }

    /**
     * Test that two large waves that take the surfer one after the other leave it in the danger zone of its breath, and
     * that its endurance falls faster than any paddling there.
     */
    @Test
    void testBreathDanger()
    {
        surfer = new Surfer(LENGTH, MIDDLE, PLACE, new Energy());
        waves = Fronts.of(Front.at(ARRIVAL, PLACE, SMALL), Front.at(ARRIVAL + 10.0, PLACE, SMALL));
        runTo(0.0, ARRIVAL + 2.0);
        assertSame(SurferState.TUMBLING, surfer.getState());
        finish();
        assertTrue(surfer.getEnergy().getBreath().isShort());
        assertFalse(surfer.getEnergy().getBreath().isDanger());
        for (int i = 0; i < 20 * Game.RATE && !surfer.getEnergy().getBreath().isDanger(); i++)
        {
            step(1.0, false, false);
        }
        assertTrue(surfer.getEnergy().getBreath().isDanger());
        final double before = surfer.getEnergy().getEndurance().getLevel();
        final double mark = surfer.getEnergy().getEndurance().getMark();
        step(1.0, false, false);
        assertTrue(before - surfer.getEnergy().getEndurance().getLevel() > 5.0 * STEP * EnergyTuning.ENERGY_PADDLE);
        assertTrue(surfer.getEnergy().getEndurance().getMark() < mark);
    }

    /**
     * Test that a press after the window is too late: the wave has the surfer.
     */
    @Test
    void testPressLate()
    {
        meet(SMALL);
        runTo(0.0, ARRIVAL + Tuning.TIMED_WINDOW_EASY / 2.0 + STEP);
        step(0.0, true, false);
        assertSame(SurferState.TUMBLING, surfer.getState());
    }

    /**
     * Test the tumble: with the foam toward the shore, for longer and farther in a larger wave, then afloat again.
     */
    @Test
    void testTumble()
    {
        double previous = 0.0;
        for (final double height : new double[] {0.3, SMALL, 1.8, Tuning.PASS_HEIGHT_FULL})
        {
            final double lost = tumble(height);
            assertTrue(lost > previous);
            previous = lost;
            final PaddleResult result = surfer.getLastPass().orElseThrow();
            // on the front, then behind it
            final double foam = result.wave().speed() * result.seconds();
            assertTrue(lost > 0.7 * foam && lost < foam, lost + " of " + foam);
        }
    }

    /**
     * Go on until the foam lets the surfer go: it goes toward the shore at every step, slower and slower.
     * 
     * @param state The state in the foam, the present one.
     * @return The time in the foam, in seconds.
     */
    private double assertCarried(SurferState state)
    {
        final double start = played;
        double y = surfer.getY();
        double last = Double.POSITIVE_INFINITY;
        final double first = surfer.getSpeed();
        while (surfer.getState() == state)
        {
            step(1.0, true, true);
            if (surfer.getState() == state)
            {
                final double lost = (y - surfer.getY()) / STEP;
                y = surfer.getY();
                if (lost <= 0.5 || lost > last + 0.1)
                {
                    throw new AssertionError("speed " + lost + " after " + last + " at " + (played - start));
                }
                last = lost;
            }
        }
        assertTrue(first > 2.5, "first " + first);
        assertTrue(last < first / 2.0, "from " + first + " to " + last);
        return played - start;
    }

    /**
     * Test a missed duck dive: the surfer goes with the front of the wave at first, then slower than it.
     */
    @Test
    void testTumbleSlower()
    {
        meet(1.8);
        final Front front = Front.at(ARRIVAL, PLACE, 1.8);
        runTo(0.0, ARRIVAL + 0.5);
        assertSame(SurferState.TUMBLING, surfer.getState());
        assertTrue(surfer.getSpeed() > 0.95 * front.speed(), "speed " + surfer.getSpeed());
        assertEquals(PLACE - 0.5 * front.speed(), surfer.getY(), 1.5);
        final double seconds = assertCarried(SurferState.TUMBLING);
        assertEquals(surfer.getLastPass().orElseThrow().seconds(), seconds, 0.6);
    }

    /**
     * Test a surfer without its board: it goes back too, slower and slower.
     */
    @Test
    void testBailSlower()
    {
        meet(BIG);
        press(0.0, 0.4);
        runTo(0.0, ARRIVAL + 2.0 * STEP);
        assertSame(SurferState.BAILING, surfer.getState());
        assertCarried(SurferState.BAILING);
    }

    /**
     * Test a wave whose foam ends behind the bar: the surfer never stays in place there, and does not tumble for as
     * long as in foam that goes on. The shallow water puts it on its feet.
     */
    @Test
    void testTumbleEnds()
    {
        meet(1.8);
        final Front front = Front.at(ARRIVAL, PLACE, 1.8);
        waves = Fronts.of(new Front(front.crossing(), 1.8, front.speed(), 200.0, PLACE - 3.0));
        runTo(0.0, ARRIVAL + 0.5);
        final double seconds = assertCarried(SurferState.TUMBLING);
        assertTrue(surfer.getY() < PLACE - 6.0);
        assertTrue(seconds < 0.7 * surfer.getLastPass().orElseThrow().seconds(), "after " + seconds);

        meet(1.8);
        runTo(0.0, ARRIVAL + 1.0);
        assertSame(SurferState.TUMBLING, surfer.getState());
        water = new Sea(Tuning.PLAYER_EXIT_DEPTH, Current.NONE);
        step(0.0, false, false);
        assertSame(SurferState.EXITING, surfer.getState());
        assertTrue(surfer.getWave().isEmpty());
    }

    /**
     * Test a wave too strong: any press before the front throws the board away, which costs time, ground and energy,
     * but less than the tumble.
     */
    @Test
    void testBail()
    {
        final double lost = tumble(BIG);
        final double cost = surfer.getLastPass().orElseThrow().energy();
        for (final double cursor : new double[] {0.0, 0.4, Tuning.TIMED_BEST - 0.05})
        {
            meet(BIG);
            press(0.0, cursor);
            assertSame(SurferState.BAILING, surfer.getState());
            assertTrue(surfer.isWaveTooStrong());
            final PaddleResult result = surfer.getLastPass().orElseThrow();
            assertTrue(result.isPassed());
            assertTrue(result.energy() > 0.0 && result.energy() < cost);
            assertEquals(EnumSet.of(SurferState.BAILING, SurferState.FLOATING), withFloating(finish()));
            assertEquals(ARRIVAL + Tuning.PASS_BAIL_SECONDS, played, 5.0 * STEP);
            assertEquals(MEAN * Tuning.PASS_BAIL_SECONDS * Tuning.PASS_BAIL_DRIFT, PLACE - surfer.getY(), 0.2);
            assertTrue(PLACE - surfer.getY() < lost);
        }
    }

    /**
     * Test that a wave too strong is never dived: once its front is there a press does nothing.
     */
    @Test
    void testBailLate()
    {
        meet(BIG);
        runTo(0.0, ARRIVAL + STEP);
        step(0.0, true, false);
        assertSame(SurferState.TUMBLING, surfer.getState());
    }

    /**
     * Test that a wave that is not broken does nothing, nor any wave to a surfer on its feet.
     */
    @Test
    void testNothing()
    {
        final Front front = Front.at(ARRIVAL, PLACE, BIG);
        waves = Fronts.of(new Front(front.crossing(), BIG, front.speed(), PLACE - 1.0, 0.0));
        runTo(0.0, 2.0 * ARRIVAL);
        assertSame(SurferState.FLOATING, surfer.getState());
        assertEquals(PLACE, surfer.getY());

        meet(BIG);
        surfer = new Surfer(LENGTH, MIDDLE, PLACE);
        water = new Sea(Tuning.PLAYER_EXIT_DEPTH, Current.NONE);
        runTo(0.0, 2.0 * ARRIVAL);
        assertSame(SurferState.STANDING, surfer.getState());
        assertTrue(surfer.getLastPass().isEmpty());
    }

    /**
     * Test that the gauge is let go soon when the wave will not be broken where the surfer meets it.
     */
    @Test
    void testGaugeGone()
    {
        meet(SMALL);
        runToGauge(0.0);
        waves = PaddleWaves.NONE;
        runTo(0.0, played + 0.3);
        assertTrue(surfer.getGauge().isEmpty());
        assertTrue(surfer.getLastPass().isEmpty());
    }

    /**
     * Test that a wave that is not found for an instant keeps its gauge, that goes on.
     */
    @Test
    void testGaugeKept()
    {
        meet(SMALL);
        final TimedAction gauge = runToGauge(0.0);
        final PaddleWaves found = waves;
        while (played < ARRIVAL - 0.2)
        {
            waves = waves == found ? PaddleWaves.NONE : found;
            final double cursor = gauge.getCursor();
            runTo(0.0, played + 0.1);
            assertSame(gauge, surfer.getGauge().orElseThrow());
            assertTrue(gauge.getCursor() > cursor);
        }
        waves = found;
        press(0.0, Tuning.TIMED_BEST);
        assertSame(SurferState.DIVING, surfer.getState());
        assertTrue(surfer.getLastPass().orElseThrow().quality() > 0.9);
    }

    /**
     * Test a dive whose front is no more found: it comes when expected.
     */
    @Test
    void testDiveGone()
    {
        meet(SMALL);
        press(0.0, Tuning.TIMED_BEST - 0.1);
        waves = PaddleWaves.NONE;
        finish();
        assertEquals(ARRIVAL + Tuning.PASS_DIVE_SECONDS, played, 5.0 * STEP);
    }

    /**
     * Test two waves close to each other: the gauge of the second starts, late, when the first is passed, and its best
     * moment is still its front.
     */
    @Test
    void testTwoWaves()
    {
        meet(SMALL);
        final double second = ARRIVAL + Tuning.PASS_DIVE_SECONDS + 0.8;
        waves = Fronts.of(Front.at(ARRIVAL, PLACE, SMALL), Front.at(second, PLACE, SMALL));
        press(0.0, Tuning.TIMED_BEST);
        final PaddleResult first = surfer.getLastPass().orElseThrow();
        while (surfer.getState() == SurferState.DIVING)
        {
            assertTrue(surfer.getGauge().isEmpty());
            step(0.0, false, false);
        }
        final TimedAction gauge = surfer.getGauge().orElseThrow();
        assertTrue(gauge.getCursor() > 0.0);
        runTo(0.0, second);
        assertEquals(gauge.getBest(), gauge.getCursor(), 0.03);
        step(0.0, true, false);
        final PaddleResult last = surfer.getLastPass().orElseThrow();
        assertSame(SurferState.DIVING, last.state());
        assertTrue(last.wave().crossing() > first.wave().crossing());
        finish();
        runTo(0.0, played + 3.0);
        assertSame(last, surfer.getLastPass().orElseThrow());
    }

    /**
     * Test that a new session, whose time starts again, brings new waves and ends the pass of the last one.
     */
    @Test
    void testNewSession()
    {
        meet(SMALL);
        runTo(0.0, ARRIVAL + 1.0);
        assertSame(SurferState.TUMBLING, surfer.getState());
        played = 0.0;
        waves = Fronts.of(Front.at(2.0, surfer.getY(), SMALL));
        step(0.0, false, false);
        assertSame(SurferState.FLOATING, surfer.getState());
        runToGauge(0.0);
    }

    /**
     * Test the speed of the sprint: the normal one without a press or with the action held, faster and faster with the
     * presses, each costing some burst and no endurance more than the paddling.
     */
    @Test
    void testSprint()
    {
        runTo(1.0, 1.0);
        assertEquals(Tuning.PLAYER_PADDLE_SPEED, surfer.getSpeed(), PRECISION);
        final double burst = surfer.getEnergy().getBurst().getLevel();
        final double before = surfer.getEnergy().getEndurance().getLevel();
        step(1.0, false, true);
        assertEquals(burst - EnergyTuning.BURST_PRESS,
                     surfer.getEnergy().getBurst().getLevel(),
                     PRECISION);
        assertEquals(before - EnergyTuning.ENERGY_PADDLE * STEP,
                     surfer.getEnergy().getEndurance().getLevel(),
                     PRECISION);
        // held, the scene gives no other press
        runTo(1.0, played + 0.5);
        final double once = surfer.getSpeed();
        assertTrue(once < Tuning.PLAYER_PADDLE_SPEED * Tuning.SPRINT_FACTOR);
        runTo(1.0, played + Tuning.SPRINT_MEMORY_SECONDS);
        assertEquals(Tuning.PLAYER_PADDLE_SPEED, surfer.getSpeed(), PRECISION);
        assertEquals(0.0, surfer.getSprintRate());

        final int every = (int) (Game.RATE / Tuning.SPRINT_RATE);
        for (int i = 0; i < 2 * Game.RATE; i++)
        {
            step(1.0, false, i % every == 0);
        }
        assertEquals(Tuning.SPRINT_RATE, surfer.getSprintRate(), PRECISION);
        assertEquals(Tuning.PLAYER_PADDLE_SPEED * Tuning.SPRINT_FACTOR, surfer.getSpeed(), PRECISION);
        assertTrue(once < surfer.getSpeed());
    }

    /**
     * Test that the board changes the speed of the paddling and of the sprint, and its pace never the one of the board.
     */
    @Test
    void testBoard()
    {
        surfer = new Surfer(LENGTH, MIDDLE, PLACE, new Energy(), Board.LONGBOARD, new Comfort());
        final double speed = Tuning.PLAYER_PADDLE_SPEED * Board.LONGBOARD.getPaddle();
        assertEquals(speed, surfer.getPaddleSpeed());
        runTo(1.0, 1.0);
        assertEquals(speed, surfer.getSpeed(), PRECISION);
        assertEquals(1.0, surfer.getPace());
        final int every = (int) (Game.RATE / Tuning.SPRINT_RATE);
        for (int i = 0; i < 2 * Game.RATE; i++)
        {
            step(1.0, false, i % every == 0);
        }
        assertEquals(speed * Tuning.SPRINT_FACTOR, surfer.getSpeed(), PRECISION);
        assertEquals(Tuning.SPRINT_FACTOR, surfer.getPace());
    }

    /**
     * Test that a wave whose front comes just as the surfer gets on its board goes by, with no gauge and no effect, and
     * that one that comes a little later has its gauge.
     */
    @Test
    void testNotice()
    {
        final double board = Tuning.PLAYER_TRANSITION_SECONDS;
        waves = Fronts.of(Front.at(board + 0.5 * PaceTuning.PASS_NOTICE_SECONDS, PLACE, BIG));
        while (played < ARRIVAL)
        {
            step(0.0, false, false);
            assertTrue(surfer.getWave().isEmpty());
        }
        assertTrue(surfer.getLastPass().isEmpty());
        assertEquals(PLACE, surfer.getY());

        surfer = new Surfer(LENGTH, MIDDLE, PLACE, new Energy());
        played = 0.0;
        waves = Fronts.of(Front.at(board + 1.5 * PaceTuning.PASS_NOTICE_SECONDS, PLACE, BIG));
        runToGauge(0.0);
        assertTrue(surfer.getWave().orElseThrow().arrival() - played > PaceTuning.PASS_NOTICE_SECONDS);
        finish();
        assertFalse(surfer.getLastPass().orElseThrow().isPassed());
    }

    /**
     * Test that a press without a move is not one of the sprint.
     */
    @Test
    void testSprintStill()
    {
        runTo(0.0, 1.0);
        step(0.0, false, true);
        assertEquals(0.0, surfer.getSprintRate());
        assertEquals(PLACE, surfer.getY());
    }

    /**
     * Get the energy spent in a second of paddling toward the ocean.
     * 
     * @param out The move.
     * @param flow The current toward the ocean, in meters per second.
     * @return The energy, in points.
     */
    private double spend(double out, double flow)
    {
        surfer = new Surfer(LENGTH, MIDDLE, PLACE);
        water = DEEP;
        runTo(out, played + 1.0);
        water = new Sea(2.0, new Current(0.0, flow));
        final double before = surfer.getEnergy().getEndurance().getLevel();
        runTo(out, played + 1.0);
        return before - surfer.getEnergy().getEndurance().getLevel();
    }

    /**
     * Test the energy of the paddling: more against a current, no less with it, less for half a move.
     */
    @Test
    void testEnergyPaddling()
    {
        final double still = spend(1.0, 0.0);
        assertEquals(EnergyTuning.ENERGY_PADDLE, still, PRECISION);
        assertEquals(still, spend(1.0, 1.0), PRECISION);
        assertEquals(still / 2.0, spend(0.5, 0.0), PRECISION);
        final double part = Tuning.PLAYER_CURRENT_FACTOR / Tuning.PLAYER_PADDLE_SPEED;
        assertEquals(still * (1.0 + EnergyTuning.ENERGY_CURRENT * part), spend(1.0, -1.0), PRECISION);
    }

    /**
     * Test the energy at rest: slowly back while floating, faster on the feet, half as much when walking.
     */
    @Test
    void testEnergyRest()
    {
        surfer = new Surfer(LENGTH, MIDDLE, PLACE, new Energy(100.0, 1.0));
        surfer.getEnergy().spend(50.0);
        runTo(0.0, 1.0);
        final double afloat = surfer.getEnergy().getEndurance().getLevel();
        runTo(0.0, 2.0);
        assertEquals(EnergyTuning.ENERGY_FLOAT, surfer.getEnergy().getEndurance().getLevel() - afloat, PRECISION);
        water = new Sea(-1.0, Current.NONE);
        runTo(0.0, 3.0);
        final double feet = surfer.getEnergy().getEndurance().getLevel();
        runTo(0.0, 4.0);
        assertEquals(EnergyTuning.ENERGY_STAND, surfer.getEnergy().getEndurance().getLevel() - feet, PRECISION);
        final double walking = surfer.getEnergy().getEndurance().getLevel();
        runTo(1.0, 5.0);
        assertEquals(EnergyTuning.ENERGY_WALK, surfer.getEnergy().getEndurance().getLevel() - walking, PRECISION);
        assertEquals(EnergyTuning.ENERGY_WALK, EnergyTuning.ENERGY_STAND / 2.0);
    }

    /**
     * Test the exhausted surfer: slower, without sprint nor gauge, taken by every wave whatever it presses, until it
     * rested enough.
     */
    @Test
    void testExhausted()
    {
        surfer = new Surfer(LENGTH, MIDDLE, PLACE, new Energy(100.0, 1.0));
        surfer.getEnergy().spend(99.8);
        runTo(1.0, 2.0);
        assertTrue(surfer.getEnergy().isExhausted());
        assertEquals(Tuning.PLAYER_PADDLE_SPEED * EnergyTuning.ENERGY_EXHAUSTED_SPEED, surfer.getSpeed(), PRECISION);
        step(1.0, false, true);
        assertEquals(0.0, surfer.getSprintRate());

        final double place = surfer.getY();
        waves = Fronts.of(Front.at(played + 3.0, place, 1.5));
        while (surfer.getState() != SurferState.TUMBLING)
        {
            step(0.0, true, false);
            assertTrue(surfer.getGauge().isEmpty());
            assertTrue(played < 10.0);
        }
        assertEquals(0.0, surfer.getEnergy().getEndurance().getLevel());
        finish();
        assertTrue(surfer.getY() < place);

        waves = PaddleWaves.NONE;
        runTo(0.0, played + EnergyTuning.ENERGY_BACK * 100.0 / EnergyTuning.ENERGY_FLOAT + 1.0);
        assertFalse(surfer.getEnergy().isExhausted());
        runTo(1.0, played + 1.0);
        assertEquals(Tuning.PLAYER_PADDLE_SPEED, surfer.getSpeed(), PRECISION);
    }

    /**
     * Test that a move alone neither spends energy nor gives some back, and goes as an input without a wave.
     */
    @Test
    void testMoveAlone()
    {
        final Surfer alone = new Surfer(LENGTH, MIDDLE, PLACE, new Energy(100.0, 1.0));
        alone.getEnergy().spend(50.0);
        for (int i = 0; i < 5 * Game.RATE; i++)
        {
            final double out = i % 100 < 50 ? 0.5 : 0.0;
            alone.update(STEP, 0.0, out, DEEP);
            step(out, false, false);
            assertEquals(surfer.getY(), alone.getY());
            assertSame(surfer.getState(), alone.getState());
        }
        assertEquals(50.0, alone.getEnergy().getEndurance().getLevel());
    }

    /**
     * Play recorded moves and presses from the sand, on a session and a beach of a game, all made again from the seed.
     * 
     * @return The state after each step.
     */
    private static List<Trace> replay()
    {
        final Weather weather = new Weather(Tuning.VIEW_SEED);
        final Beach beach = new Sandbanks(weather,
                                          Tuning.VIEW_SEED,
                                          Tuning.BEACH_UNITS,
                                          Tuning.BEACH_FACE_SLOPE).at(Tuning.VIEW_DAY);
        final Conditions conditions = weather.at(Tuning.VIEW_DAY, Tuning.VIEW_SLOT);
        final WaveSets sets = WaveSets.of(Tuning.VIEW_SEED, weather, Tuning.VIEW_DAY, Tuning.VIEW_SLOT);
        final double start = Calendar.time(Tuning.VIEW_DAY, Tuning.VIEW_SLOT);
        final double x = beach.shoal(2);
        final Surfer player = new Surfer(beach.getLength(), x, beach.waterline(x, Tide.level(start)));
        final RandomSource random = new RandomSource(7L);
        final List<Trace> traces = new ArrayList<>();
        double moveX = 0.0;
        double moveY = 1.0;
        for (int i = 1; i <= 90 * Game.RATE; i++)
        {
            if (i % 90 == 0)
            {
                final boolean still = random.nextInt(4) == 0;
                moveX = still ? 0.0 : random.nextDouble() - 0.5;
                moveY = still ? 0.0 : (i / 900 % 2 == 0 ? 1.0 : -1.0) * random.nextDouble();
            }
            final double played = i * STEP;
            final double time = start + sets.sessionTime(played);
            final PaddleWaves waves = PaddleSession.of(beach, sets, conditions, Tide.level(time), 1.0);
            player.update(STEP,
                          new PaddleInput(moveX,
                                          moveY,
                                          random.nextInt(60) == 0,
                                          random.nextInt(12) == 0,
                                          waves,
                                          played,
                                          1.0),
                          new SurferSea(beach, time, conditions));
            traces.add(new Trace(player.getX(),
                                 player.getY(),
                                 player.getState(),
                                 player.getEnergy().getEndurance().getLevel(),
                                 player.getLastPass().orElse(null)));
        }
        return traces;
    }

    /**
     * Test that a recorded sequence of moves and presses gives the same states, places and energy again.
     */
    @Test
    void testReplay()
    {
        final List<Trace> traces = replay();
        final Set<SurferState> met = EnumSet.noneOf(SurferState.class);
        traces.forEach(trace -> met.add(trace.state()));
        assertTrue(met.containsAll(EnumSet.of(SurferState.PADDLING, SurferState.FLOATING, SurferState.TUMBLING)));
        assertEquals(traces, replay());
    }

    /**
     * Test the values refused by a step, which leave the surfer as it was.
     */
    @Test
    void testInvalid()
    {
        runTo(1.0, 1.0);
        final double place = surfer.getY();
        final double level = surfer.getEnergy().getEndurance().getLevel();
        final PaddleInput input = PaddleInput.move(0.0, 1.0);
        final SurferWater wrong = new Sea(2.0, new Current(0.0, Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> surfer.update(0.0, input, DEEP));
        assertThrows(IllegalArgumentException.class, () -> surfer.update(STEP, input, wrong));
        assertEquals(place, surfer.getY());
        assertEquals(level, surfer.getEnergy().getEndurance().getLevel());
        assertSame(SurferState.PADDLING, surfer.getState());
    }

    /**
     * Test the aids of the dive: a press that is too late without them passes the wave, then the surfer dives without
     * any press, not as well as at the best moment, and one of the player that comes too early is no fault.
     */
    @Test
    void testAid()
    {
        for (final TimingAid each : TimingAid.values())
        {
            aid = each;
            meet(SMALL);
            final TimedAction gauge = runToGauge(0.0);
            assertEquals(each == TimingAid.NORMAL ? 1.0 : 0.0, gauge.getEnd() < 1.0 ? 1.0 : 0.0);
            press(0.0, 0.97);
            assertEquals(Boolean.valueOf(each != TimingAid.NORMAL),
                         Boolean.valueOf(surfer.getLastPass().orElseThrow().isPassed()),
                         each.name());
        }

        meet(SMALL);
        runToGauge(0.0);
        step(0.0, true, false);
        assertTrue(withFloating(finish()).contains(SurferState.DIVING));
        final PaddleResult result = surfer.getLastPass().orElseThrow();
        assertTrue(result.isPassed());
        assertTrue(result.quality() > Tuning.TIMED_QUALITY_EDGE && result.quality() < 0.7);

        // a board is never thrown away by itself
        meet(BIG);
        runToGauge(0.0);
        finish();
        assertFalse(surfer.getLastPass().orElseThrow().isPassed());
    }
}
