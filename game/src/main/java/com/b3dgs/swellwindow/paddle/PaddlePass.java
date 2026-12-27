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
package com.b3dgs.swellwindow.paddle;

import java.util.Optional;

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.body.Energy;
import com.b3dgs.swellwindow.body.Skill;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.AidTuning;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.common.TimedState;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.ride.RideFall;
import com.b3dgs.swellwindow.waves.PaddleWave;

/**
 * The pass of a broken wave (REQ-13), from the start of its gauge to the end of what the wave does. The surfer keeps
 * its line until the front, which comes at the best moment of the gauge; under the wave the pass gives the move.
 */
public final class PaddlePass
{
    /** Time left under which a front no more found ahead has come, in seconds. */
    private static final double NEAR = 0.1;
    /**
     * Time a front has to be missing ahead before it is said gone, in seconds. Met just at an edge of its foam, a wave
     * may be broken there from the place of a step and not from the next one: its gauge must not start again each time.
     */
    private static final double MISSING = 0.25;
    /** Time before the surfer was taken from which a front is still the one that took it, in seconds. */
    private static final double TRAIL_SECONDS = 0.5;
    /** Time left before the front from which a surfer that fell is well ahead of the foam, in seconds. */
    private static final double AHEAD_SECONDS = 0.25;

    /** The move kept until the front, alongshore. */
    private final double moveX;
    /** The move kept until the front, toward the ocean. */
    private final double moveY;
    /** The gauge, <code>null</code> for an exhausted surfer, that can do nothing. */
    private final TimedAction gauge;
    /** If the wave is too strong for a duck dive. */
    private final boolean strong;
    /** If the surfer dives by itself. A board is never thrown away without a press. */
    private final boolean diving;
    /** The wave where the surfer meets it. */
    private PaddleWave wave;
    /** The wave where it last carried the surfer. */
    private PaddleWave front;
    /** The time until the front, in seconds, 0 once it came. */
    private double delay;
    /** The time since the front is no more found ahead, in seconds. */
    private double unseen;
    /** What the surfer does, <code>null</code> until decided. */
    private PaddleResult result;
    /** The time since the front came and the result was known, in seconds. */
    private double time;
    /** If the wave will not be broken where the surfer meets it, after all. */
    private boolean gone;

    /**
     * Create the pass of a wave.
     * 
     * @param meeting The meeting with its front.
     * @param input The input of the step, whose move is kept.
     * @param energy The energy of the surfer. Exhausted, it has no gauge.
     * @param board <code>true</code> if the surfer has its board: without one there is nothing to throw away.
     */
    private PaddlePass(PaddleMeeting meeting, PaddleInput input, Energy energy, boolean board)
    {
        wave = meeting.wave();
        front = wave;
        delay = Math.max(Double.MIN_NORMAL, meeting.delay());
        moveX = input.moveX();
        moveY = input.moveY();
        strong = board && wave.isTooStrong(energy.getFatigue(), input.factor());
        diving = !strong && input.aid().isDiving();
        if (energy.isExhausted())
        {
            gauge = null;
        }
        else
        {
            final double difficulty = wave.difficulty(energy.getFatigue(), input.factor());
            final double skill = energy.getTraining().getSkills().getWindow(Skill.DUCK_DIVE);
            gauge = strong ? TimedAction.before(difficulty)
                           : TimedAction.of(difficulty, input.aid().getWindow() * skill);
            // a wave found late starts its gauge on the way
            gauge.update(Math.max(0.0, gauge.getLeft() - delay));
        }
    }

    /**
     * Create the tumble of a surfer already in the foam, for the end of a ride or of a take-off.
     * 
     * @param foam The broken wave, its front on the surfer.
     */
    private PaddlePass(PaddleWave foam)
    {
        wave = foam;
        front = foam;
        moveX = 0.0;
        moveY = 0.0;
        strong = false;
        diving = false;
        gauge = null;
        result = new PaddleResult(SurferState.TUMBLING, 0.0, foam);
    }

    /**
     * Get what a wave does to a surfer that fell from it: the same as a pass failed, its front already there.
     * 
     * @param fall The fall.
     * @return The pass, its result known.
     */
    public static PaddlePass fall(RideFall fall)
    {
        return new PaddlePass(fall.foam());
    }

    /**
     * Start the pass of a wave if its time has come: the front is as near as the best moment of its gauge.
     * 
     * @param meeting The meeting with its front.
     * @param stepSeconds The duration of the step, in seconds.
     * @param input The input of the step.
     * @param energy The energy of the surfer.
     * @param board <code>true</code> if the surfer has its board, <code>false</code> if it swims: it dives under any
     *            wave.
     * @return The pass, <code>null</code> if it is too early.
     */
    public static PaddlePass start(PaddleMeeting meeting,
                                   double stepSeconds,
                                   PaddleInput input,
                                   Energy energy,
                                   boolean board)
    {
        final double lead;
        if (energy.isExhausted())
        {
            lead = stepSeconds;
        }
        else
        {
            lead = TimedAction.lead(meeting.wave().difficulty(energy.getFatigue(), input.factor()));
        }
        return meeting.delay() <= lead ? new PaddlePass(meeting, input, energy, board) : null;
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param act <code>true</code> if the action went down in this step.
     * @param meeting The next meeting on the line of the surfer, from the start of the step.
     * @return <code>true</code> if the result is known from this step on, <code>false</code> else.
     */
    public boolean update(double stepSeconds, boolean act, Optional<PaddleMeeting> meeting)
    {
        final boolean known = result != null;
        if (!isComing())
        {
            if (result == null)
            {
                gauge.update(stepSeconds);
                press(act);
            }
            else
            {
                time += stepSeconds;
            }
        }
        else if (follow(stepSeconds, meeting))
        {
            if (gauge != null)
            {
                // the best moment stays the arrival of the front when the surfer changes its speed
                gauge.update(gauge.getLeft() * Math.min(1.0, stepSeconds / delay));
            }
            press(act);
            delay = delay > stepSeconds ? delay - stepSeconds : 0.0;
        }
        else
        {
            gone = true;
        }
        if (!isComing() && result == null && isLost())
        {
            result = new PaddleResult(SurferState.TUMBLING, 0.0, wave);
        }
        return !known && result != null;
    }

    /**
     * Follow the front of the wave.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param meeting The next meeting on the line of the surfer.
     * @return <code>false</code> if the wave does not come broken any more and nothing was done yet.
     */
    private boolean follow(double stepSeconds, Optional<PaddleMeeting> meeting)
    {
        final boolean same = meeting.map(PaddleMeeting::wave).filter(wave::isSame).isPresent();
        unseen = same ? 0.0 : unseen + stepSeconds;
        if (same)
        {
            wave = meeting.get().wave();
            front = wave;
            delay = Math.max(Double.MIN_NORMAL, meeting.get().delay());
        }
        return unseen <= MISSING || result != null || delay <= NEAR;
    }

    /**
     * Take a press.
     * 
     * @param act <code>true</code> if the action went down in this step.
     */
    private void press(boolean act)
    {
        if (isPressed(act) && gauge.press() == TimedState.SUCCEEDED)
        {
            result = new PaddleResult(strong ? SurferState.BAILING : SurferState.DIVING, gauge.getQuality(), wave);
        }
    }

    /**
     * Check if the gauge is pressed: by the player, or by itself for one that asked it, whose own press never comes too
     * early.
     * 
     * @param act <code>true</code> if the action went down in this step.
     * @return <code>true</code> if so.
     */
    private boolean isPressed(boolean act)
    {
        final boolean running = gauge != null && gauge.getState() == TimedState.RUNNING;
        final boolean pressed;
        if (running && diving)
        {
            final double part = act ? 0.0 : AidTuning.AID_DIVE;
            pressed = gauge.getCursor() >= Values.lerp(gauge.getStart(), gauge.getBest(), part);
        }
        else
        {
            pressed = running && act;
        }
        return pressed;
    }

    /**
     * Check if the wave takes the surfer, its front being there: no press can pass it any more.
     * 
     * @return <code>true</code> if lost.
     */
    private boolean isLost()
    {
        return gauge == null || strong || gauge.isLost();
    }

    /**
     * Carry the surfer for a step, once the front came: always toward the shore, fast at first, then slower and slower.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param waves The waves.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @param played The time at the end of the step, in seconds as played.
     * @return The speed toward the shore, in meters per second: none in a duck dive.
     */
    public double carry(double stepSeconds, PaddleWaves waves, double x, double y, double played)
    {
        double retreat = 0.0;
        if (result != null && result.state() == SurferState.BAILING)
        {
            retreat = Tuning.PASS_BAIL_DRIFT * slow(1.0);
        }
        else if (result != null && result.state() == SurferState.TUMBLING)
        {
            final Optional<PaddleWave> foam = waves.next(x, y, played - result.seconds() - TRAIL_SECONDS)
                                                   .filter(next -> next.crossing() <= wave.crossing());
            double most = Tuning.PASS_FAST;
            if (foam.isPresent())
            {
                front = foam.get();
                // low on the face it fell from, the surfer lets the foam come; it never runs ahead of it
                final double ahead = Curve.clamp((front.arrival() - played) / AHEAD_SECONDS, 0.0, 1.0);
                most = ahead > 0.0 ? Values.lerp(1.0, Tuning.PASS_AHEAD, ahead) : most;
            }
            else
            {
                // where the foam ends the wave leaves the surfer: the rest goes by faster
                time += (Tuning.PASS_LEFT_PACE - 1.0) * stepSeconds;
            }
            retreat = front.speed() * Math.min(most, slow(Tuning.PASS_FAST));
        }
        return retreat;
    }

    /**
     * Get how fast the foam still carries the surfer.
     * 
     * @param fast The part of the speed at the start.
     * @return The part of the speed now, down to {@link Tuning#PASS_SLOW}.
     */
    private double slow(double fast)
    {
        final double part = Math.min(1.0, time / result.seconds());
        return Values.lerp(fast, Tuning.PASS_SLOW, part * part);
    }

    /**
     * Check if the front is still to come: the surfer keeps its line.
     * 
     * @return <code>true</code> if to come, <code>false</code> once it is there.
     */
    public boolean isComing()
    {
        return delay > 0.0;
    }

    /**
     * Check if the pass is over: the wave left the surfer, or does not come broken.
     * 
     * @return <code>true</code> if over.
     */
    public boolean isOver()
    {
        return gone || !isComing() && result != null && time >= result.seconds();
    }

    /**
     * Get the result.
     * 
     * @return The result, <code>null</code> until decided.
     */
    public PaddleResult getResult()
    {
        return result;
    }

    /**
     * Get the gauge, until the result is known.
     * 
     * @return The gauge, empty without one.
     */
    public Optional<TimedAction> getGauge()
    {
        return result == null ? Optional.ofNullable(gauge) : Optional.empty();
    }

    /**
     * Check if the wave is too strong for a duck dive.
     * 
     * @return <code>true</code> if the board has to be thrown away.
     */
    public boolean isStrong()
    {
        return strong;
    }

    /**
     * Get the wave.
     * 
     * @return The wave, where the surfer meets it.
     */
    public PaddleWave getWave()
    {
        return wave;
    }

    /**
     * Keep the move of the line of the surfer.
     * 
     * @param input The input of a step.
     * @return The same input, with the move of the start of the pass.
     */
    public PaddleInput keep(PaddleInput input)
    {
        return new PaddleInput(moveX,
                               moveY,
                               input.act(),
                               input.paddle(),
                               input.waves(),
                               input.played(),
                               input.factor(),
                               input.aid());
    }
}
