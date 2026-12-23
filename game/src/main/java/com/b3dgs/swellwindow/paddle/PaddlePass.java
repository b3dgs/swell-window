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

import com.b3dgs.swellwindow.body.Energy;
import com.b3dgs.swellwindow.body.SurferState;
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
    /** Time since a front passed under which it still carries the surfer, in seconds: under any period. */
    private static final double CARRY_SECONDS = 1.0;
    /** Largest speed of the surfer over the one of the front that carries it, to be in the foam again. */
    private static final double CARRY_CATCH = 2.0;

    /** The move kept until the front, alongshore. */
    private final double moveX;
    /** The move kept until the front, toward the ocean. */
    private final double moveY;
    /** The gauge, <code>null</code> for an exhausted surfer, that can do nothing. */
    private final TimedAction gauge;
    /** If the wave is too strong for a duck dive. */
    private final boolean strong;
    /** The wave where the surfer meets it. */
    private PaddleWave wave;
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
     */
    private PaddlePass(PaddleMeeting meeting, PaddleInput input, Energy energy)
    {
        wave = meeting.wave();
        delay = Math.max(Double.MIN_NORMAL, meeting.delay());
        moveX = input.moveX();
        moveY = input.moveY();
        strong = wave.isTooStrong(energy.getFatigue());
        if (energy.isExhausted())
        {
            gauge = null;
        }
        else
        {
            final double difficulty = wave.difficulty(energy.getFatigue(), input.factor());
            gauge = strong ? TimedAction.before(difficulty) : TimedAction.of(difficulty);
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
        moveX = 0.0;
        moveY = 0.0;
        strong = false;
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
     * @return The pass, <code>null</code> if it is too early.
     */
    public static PaddlePass start(PaddleMeeting meeting, double stepSeconds, PaddleInput input, Energy energy)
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
        return meeting.delay() <= lead ? new PaddlePass(meeting, input, energy) : null;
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
        if (act && gauge != null && gauge.getState() == TimedState.RUNNING && gauge.press() == TimedState.SUCCEEDED)
        {
            result = new PaddleResult(strong ? SurferState.BAILING : SurferState.DIVING, gauge.getQuality(), wave);
        }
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
     * Get the speed of the surfer toward the shore once the front came.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param waves The waves.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @param played The time at the end of the step, in seconds as played.
     * @return The speed, in meters per second: none in a duck dive.
     */
    public double getRetreat(double stepSeconds, PaddleWaves waves, double x, double y, double played)
    {
        double retreat = 0.0;
        if (result != null && result.state() == SurferState.BAILING)
        {
            retreat = Tuning.PASS_BAIL_DRIFT;
        }
        else if (result != null && result.state() == SurferState.TUMBLING)
        {
            // where the foam ends the wave leaves the surfer
            final Optional<PaddleWave> front = waves.next(x, y, played - CARRY_SECONDS)
                                                    .filter(next -> next.crossing() <= wave.crossing());
            if (front.isPresent())
            {
                final double late = (played - front.get().arrival()) / stepSeconds;
                retreat = front.get().speed() * Curve.clamp(late, 0.0, CARRY_CATCH);
            }
        }
        return retreat;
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
                               input.factor());
    }
}
