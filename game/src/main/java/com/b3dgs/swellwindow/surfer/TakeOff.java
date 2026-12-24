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

import java.util.Optional;

import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.common.TimedState;
import com.b3dgs.swellwindow.paddle.PaddleSprint;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideFall;
import com.b3dgs.swellwindow.ride.RideInput;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.ride.RideWave;
import com.b3dgs.swellwindow.ride.Rider;

/**
 * The paddle for a wave and the take-off (REQ-14). The surfer paddles toward the shore, at a part of the speed of the
 * wave that grows with the presses, and the crest catches it up. The gauge starts so that its best moment is when the
 * crest lifts the board. A press in the window makes the ride if the surfer paddles fast enough and the wave is steep
 * enough there: a wave about to break asks less speed. A wave broken when it comes, or a press missed when it breaks,
 * is a fall in the foam; else a miss leaves the surfer behind.
 */
public final class TakeOff
{
    /** The move toward the ocean from which the surfer gives up. */
    private static final double GIVE_UP = 0.5;

    /** The wave. */
    private final RideWave wave;
    /** The surfer. */
    private final Rider rider;
    /** The presses. */
    private final PaddleSprint sprint = new PaddleSprint();
    /** The gauge, <code>null</code> before its start. */
    private TimedAction gauge;
    /** The state. */
    private TakeOffState state = TakeOffState.PADDLING;
    /** What was wrong with the wave or the pace, <code>null</code> if nothing was. */
    private TakeOffMiss miss;
    /** The place alongshore, in meters. */
    private double x;
    /** The distance from the shoreline, in meters. */
    private double y;
    /** The speed toward the shore, in meters per second. */
    private double speed;
    /** The endurance spent since it was taken, in points. */
    private double energy;
    /** How good the press and the place are, from 0 to 1. */
    private double quality;

    /**
     * Start to paddle for a wave, without any speed.
     * 
     * @param wave The wave, not broken in front of the surfer.
     * @param rider The surfer.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @throws IllegalArgumentException If the place is not finite.
     */
    public TakeOff(RideWave wave, Rider rider, double x, double y)
    {
        this.wave = wave;
        this.rider = rider;
        this.x = Check.finite(x, "x");
        this.y = Check.finite(y, "y");
    }

    /**
     * Go on for a step, once the waves have.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param input The input of the step.
     * @throws IllegalArgumentException If the step is not over zero.
     */
    public void update(double stepSeconds, RideInput input)
    {
        Check.strictlyPositive(stepSeconds, "stepSeconds");
        if (state == TakeOffState.PADDLING)
        {
            paddle(stepSeconds, input);
            final double left = wave.getArrival(x, y);
            if (input.moveY() > GIVE_UP)
            {
                state = TakeOffState.ABANDONED;
            }
            else if (left <= 0.0 && wave.isBroken(x))
            {
                miss = TakeOffMiss.BREAKING;
                state = TakeOffState.FALLEN;
            }
            else
            {
                time(stepSeconds, left);
                press(input.act());
            }
        }
    }

    /**
     * Paddle for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param input The input of the step.
     */
    private void paddle(double stepSeconds, RideInput input)
    {
        sprint.update(stepSeconds);
        if (input.paddle())
        {
            sprint.press();
        }
        energy += stepSeconds * EnergyTuning.ENERGY_PADDLE;
        final double target = wave.getSpeed(x) * rider.getPaddle(sprint.getRate());
        speed += (target - speed) * Math.min(1.0, stepSeconds / RideTuning.TAKEOFF_GATHER_SECONDS);
        x += RideTuning.TAKEOFF_SIDE * input.moveX() * stepSeconds;
        y -= speed * stepSeconds;
    }

    /**
     * Go on with the gauge, started when the crest is as near as its best moment, and kept in time with it when the
     * surfer changes its speed.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param left The time the crest takes to the present place, in seconds, negative once it passed.
     */
    private void time(double stepSeconds, double left)
    {
        final double closing = 1.0 - Math.min(RideTuning.TAKEOFF_PADDLE_MAX, speed / wave.getSpeed(x));
        final double delay = left / closing;
        if (gauge == null)
        {
            final double difficulty = getDifficulty();
            if (delay <= TimedAction.lead(difficulty))
            {
                gauge = TimedAction.of(difficulty, rider.getWindow());
                // a wave that comes at once starts its gauge on the way
                gauge.update(Math.max(0.0, gauge.getLeft() - Math.max(0.0, delay)));
            }
        }
        else if (delay > stepSeconds && gauge.getLeft() > 0.0)
        {
            gauge.update(gauge.getLeft() * stepSeconds / delay);
        }
        else
        {
            gauge.update(stepSeconds);
        }
    }

    /**
     * Get the difficulty of the take-off at the present place.
     * 
     * @return The difficulty, from 0 to 1.
     */
    private double getDifficulty()
    {
        final double steep = RideTuning.TAKEOFF_DIFFICULTY_STEEP * getSteepPart();
        return rider.getDifficulty(RideTuning.TAKEOFF_DIFFICULTY + steep, wave);
    }

    /**
     * Get how near of its break the wave is when it lifts the surfer.
     * 
     * @return The part, from 0 for a wave barely steep enough to 1.
     */
    private double getSteepPart()
    {
        final double over = wave.getSteepness(x, y) - RideTuning.TAKEOFF_STEEP_MIN;
        return Curve.clamp(over / (1.0 - RideTuning.TAKEOFF_STEEP_MIN), 0.0, 1.0);
    }

    /**
     * Take the press of a step, and see if the moment is over.
     * 
     * @param act <code>true</code> if the press went down in this step.
     */
    private void press(boolean act)
    {
        if (gauge != null)
        {
            if (act && gauge.press() == TimedState.SUCCEEDED)
            {
                stand();
            }
            else if (gauge.isLost())
            {
                state = miss();
            }
        }
    }

    /**
     * Stand up at the right moment: the place and the speed tell the rest.
     */
    private void stand()
    {
        final double breakIn = wave.getBreakIn(x);
        if (breakIn < RideTuning.TAKEOFF_INSIDE_SECONDS)
        {
            miss = TakeOffMiss.BREAKING;
            state = TakeOffState.FALLEN;
        }
        else if (speed < getAskedPace() * wave.getSpeed(x))
        {
            // first: the wave lifts a slow surfer farther out, where it is flat too
            miss = TakeOffMiss.SLOW;
            state = TakeOffState.BEHIND;
        }
        else if (isFlat())
        {
            miss = TakeOffMiss.FLAT;
            state = TakeOffState.BEHIND;
        }
        else
        {
            final double place = 1.0 - Curve.smooth(breakIn / RideTuning.TAKEOFF_POCKET_SECONDS);
            quality = Curve.mix(place, gauge.getQuality(), RideTuning.TAKEOFF_PRESS_PART);
            state = TakeOffState.RIDING;
        }
    }

    /**
     * Check if the wave is not steep enough to push the surfer: too far out, or too far on the shoulder.
     * 
     * @return <code>true</code> if so.
     */
    private boolean isFlat()
    {
        return wave.getSteepness(x, y) < RideTuning.TAKEOFF_STEEP_MIN
               || wave.getFace(x).steepness() < RideTuning.RIDE_FLAT;
    }

    /**
     * Miss the moment.
     * 
     * @return The state: in the foam if the wave breaks there now, or else behind.
     */
    private TakeOffState miss()
    {
        final boolean late = wave.getBreakIn(x) < RideTuning.TAKEOFF_LATE_SECONDS;
        return late ? TakeOffState.FALLEN : TakeOffState.BEHIND;
    }

    /**
     * Get the ride the take-off starts.
     * 
     * @param moveX The move asked alongshore, whose side is the one of the ride, or 0 for the side the wave opens to.
     * @return The ride, empty if the surfer is not on the feet.
     */
    public Optional<Ride> getRide(double moveX)
    {
        Optional<Ride> ride = Optional.empty();
        if (state == TakeOffState.RIDING)
        {
            ride = Optional.of(new Ride(wave, rider, new Ride.Start(x, y, moveX, quality)));
        }
        return ride;
    }

    /**
     * Get the fall, for what a failed pass already does.
     * 
     * @return The fall, empty if the surfer did not fall.
     */
    public Optional<RideFall> getFall()
    {
        return state == TakeOffState.FALLEN ? Optional.of(new RideFall(wave.toFoam(x), false)) : Optional.empty();
    }

    /**
     * Take the endurance spent since the last call, without the one of a fall. The presses and the jump on the feet
     * spend the burst, before they get here.
     * 
     * @return The energy, in points.
     */
    double takeEnergy()
    {
        final double spent = energy;
        energy = 0.0;
        return spent;
    }

    /**
     * Get the state.
     * 
     * @return The state.
     */
    public TakeOffState getState()
    {
        return state;
    }

    /**
     * Get why the wave did not take the surfer, whatever its press: a press at the best moment fails for it too.
     * 
     * @return The reason, empty if there is none but the moment of the press, and once on the feet.
     */
    public Optional<TakeOffMiss> getMiss()
    {
        return Optional.ofNullable(miss);
    }

    /**
     * Get the wave.
     * 
     * @return The wave.
     */
    public RideWave getWave()
    {
        return wave;
    }

    /**
     * Get the gauge.
     * 
     * @return The gauge, empty before its start.
     */
    public Optional<TimedAction> getGauge()
    {
        return Optional.ofNullable(gauge);
    }

    /**
     * Get the place alongshore.
     * 
     * @return The place, in meters.
     */
    public double getX()
    {
        return x;
    }

    /**
     * Get the distance from the shoreline.
     * 
     * @return The distance, in meters.
     */
    public double getY()
    {
        return y;
    }

    /**
     * Get the speed toward the shore.
     * 
     * @return The speed, in meters per second.
     */
    public double getSpeed()
    {
        return speed;
    }

    /**
     * Get the speed over the one of the wave, which tells the player if it paddles enough.
     * 
     * @return The part, from 0 to {@link RideTuning#TAKEOFF_PADDLE_MAX}.
     */
    public double getPace()
    {
        return speed / wave.getSpeed(x);
    }

    /**
     * Get the pace the wave asks to take the surfer, at the present place.
     * 
     * @return The part of the speed of the wave, lower for one about to break.
     */
    public double getAskedPace()
    {
        return Curve.mix(RideTuning.TAKEOFF_SPEED_FLAT, RideTuning.TAKEOFF_SPEED_STEEP, getSteepPart());
    }

    /**
     * Get how good the take-off is.
     * 
     * @return The quality of the press and of the place, from 0 to 1, 0 before the take-off.
     */
    public double getQuality()
    {
        return quality;
    }
}
