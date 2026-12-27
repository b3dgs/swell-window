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

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.body.Skill;
import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.common.TimedState;
import com.b3dgs.swellwindow.common.TimingAid;
import com.b3dgs.swellwindow.paddle.PaddleSprint;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideFall;
import com.b3dgs.swellwindow.ride.RideInput;
import com.b3dgs.swellwindow.ride.RideKind;
import com.b3dgs.swellwindow.ride.RideSwell;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.ride.RideWave;
import com.b3dgs.swellwindow.ride.Rider;
import com.b3dgs.swellwindow.ride.SwellTuning;

/**
 * The paddle for a wave and the take-off (REQ-14). The surfer paddles toward the shore, at a part of the speed of the
 * wave that grows with the presses, and the crest catches it up. The gauge starts so that its best moment is when the
 * crest lifts the board. A press in the window makes the ride if the surfer paddles fast enough and the wave is steep
 * enough there: a wave about to break asks less speed. A press missed when it breaks is a fall in the foam; else a miss
 * leaves the surfer behind.
 * 
 * <p>
 * A wave broken when it comes is ridden in its foam, straight to the shore, as a beginner does: the foam pushes the
 * surfer until it stands up, and asks less speed. Too big, it is a fall.
 * </p>
 * 
 * <p>
 * A wave too flat there to break soon is a swell: it lifts a board that floats enough, paddled fast enough, for a glide
 * without any foam. Another board stays behind it, and is told so.
 * </p>
 */
public final class TakeOff
{
    /** The move toward the ocean from which the surfer gives up. */
    private static final double GIVE_UP = 0.5;
    /** The height of the foam of a wave that has none. */
    private static final Double NO_FOAM = Double.valueOf(Double.POSITIVE_INFINITY);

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
    /** The pace of the surfer when the foam came, over the speed of the wave: from there the foam gives its own. */
    private double pace;
    /** If the press is there and waits for the wave, which only a surfer with an aid or a skill for it does. */
    private boolean waiting;
    /** If the foam pushes the surfer. */
    private boolean pushed;
    /** What the surfer rides once on its feet. */
    private RideKind kind = RideKind.FACE;
    /** How good the press and the place are, from 0 to 1. */
    private double quality;

    /**
     * Start to paddle for a wave, without any speed.
     * 
     * @param wave The wave, not at the surfer yet.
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
            else if (left <= 0.0 && wave.isBroken(x) && !wave.isFoam(x))
            {
                // its foam ended before it came: it goes on low in deeper water
                miss = TakeOffMiss.FLAT;
                state = TakeOffState.BEHIND;
            }
            else if (left <= 0.0 && wave.isBroken(x) && !isFoam())
            {
                miss = TakeOffMiss.BREAKING;
                state = TakeOffState.FALLEN;
            }
            else
            {
                pushed = left <= 0.0 && wave.isBroken(x);
                time(stepSeconds, left, input.aid());
                press(input.act(), input.aid());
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
        if (pushed)
        {
            speed = wave.getSpeed(x);
        }
        else
        {
            final double most = isFoam() ? RideTuning.FOAM_PACE : RideTuning.TAKEOFF_PADDLE_MAX;
            final double target = wave.getSpeed(x) * Math.min(most, rider.getPaddle(sprint.getRate()));
            speed += (target - speed) * Math.min(1.0, stepSeconds / RideTuning.TAKEOFF_GATHER_SECONDS);
            pace = speed / wave.getSpeed(x);
        }
        x += RideTuning.TAKEOFF_SIDE * input.moveX() * stepSeconds;
        y -= speed * stepSeconds;
    }

    /**
     * Go on with the gauge, started when the crest is as near as its best moment, and kept in time with it when the
     * surfer changes its speed.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param left The time the crest takes to the present place, in seconds, negative once it passed.
     * @param aid The help the player asks: its gauge starts earlier, with a slower cursor.
     */
    private void time(double stepSeconds, double left, TimingAid aid)
    {
        final double closing = 1.0 - Math.min(RideTuning.TAKEOFF_PADDLE_MAX, speed / wave.getSpeed(x));
        final double delay = left / closing;
        if (gauge == null)
        {
            final double difficulty = getDifficulty();
            if (delay <= TimedAction.lead(difficulty) * aid.getSlow())
            {
                gauge = TimedAction.of(difficulty, rider.getWindow(Skill.TAKE_OFF) * aid.getWindow(), aid.getSlow());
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
        final double difficulty;
        if (isFoam())
        {
            difficulty = rider.getStandDifficulty(RideTuning.FOAM_DIFFICULTY, wave, getFoamHeight());
        }
        else if (isSwell())
        {
            difficulty = rider.getStandDifficulty(SwellTuning.SWELL_DIFFICULTY, wave, wave.getPresentHeight(x));
        }
        else
        {
            final double steep = RideTuning.TAKEOFF_DIFFICULTY_STEEP * getSteepPart();
            difficulty = rider.getStandDifficulty(RideTuning.TAKEOFF_DIFFICULTY + steep, wave, wave.getHeight());
        }
        return difficulty;
    }

    /**
     * Check if the wave takes the surfer in its foam: broken when it comes there, and not too big.
     * 
     * @return <code>true</code> if so, <code>false</code> for a wave to take before it breaks or that cannot be taken.
     */
    public boolean isFoam()
    {
        return getFoamHeight() <= RideTuning.FOAM_HEIGHT_MAX;
    }

    /**
     * Get the height of the foam when it comes to the surfer.
     * 
     * @return The height, in meters, infinite for a wave that is not broken there.
     */
    private double getFoamHeight()
    {
        final double height;
        if (wave.getArrival(x, y) > 0.0)
        {
            height = wave.getBroken(x, y).map(foam -> Double.valueOf(foam.height())).orElse(NO_FOAM).doubleValue();
        }
        else
        {
            height = Ride.isFoam(wave, x) ? wave.getPresentHeight(x) : Double.POSITIVE_INFINITY;
        }
        return height;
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
     * Take the press of a step, and see if the moment is over. A press at the very start of the gauge does nothing.
     * 
     * @param act <code>true</code> if the press went down in this step.
     * @param aid The help the player asks: its press in the wider window waits for the wave to be able to take it.
     */
    private void press(boolean act, TimingAid aid)
    {
        if (gauge != null)
        {
            waiting = waiting || act && gauge.getCursor() >= gauge.getStart() && isPatient(aid);
            if (isPressed(act) && gauge.press() == TimedState.SUCCEEDED)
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
     * Check if a press in the window waits for the wave: with an aid, or with the skill for it.
     * 
     * @param aid The help the player asks.
     * @return <code>true</code> if so.
     */
    private boolean isPatient(TimingAid aid)
    {
        return aid != TimingAid.NORMAL || gauge.getLeft() < rider.skills().getPatience();
    }

    /**
     * Check if the gauge is pressed: a press that waits is, once the wave can take the surfer, or at the best moment.
     * 
     * @param act <code>true</code> if the press went down in this step.
     * @return <code>true</code> if so.
     */
    private boolean isPressed(boolean act)
    {
        final boolean pressed;
        if (waiting)
        {
            pressed = isTaken() || gauge.getLeft() <= 0.0;
        }
        else
        {
            pressed = act && gauge.getCursor() >= RideTuning.TAKEOFF_PRESS_FROM;
        }
        return pressed;
    }

    /**
     * Check if the wave would take the surfer now: neither too flat there nor too fast for it.
     * 
     * @return <code>true</code> if so.
     */
    private boolean isTaken()
    {
        return pace >= getAskedPace() && (Ride.isFoam(wave, x) || !isFlat() || isSwell());
    }

    /**
     * Stand up at the right moment: the place and the speed tell the rest.
     */
    private void stand()
    {
        final double breakIn = wave.getBreakIn(x);
        if (Ride.isFoam(wave, x))
        {
            standInFoam();
        }
        else if (pace < getAskedPace())
        {
            // first: the wave lifts a slow surfer farther out, where it is flat too
            miss = TakeOffMiss.SLOW;
            state = TakeOffState.BEHIND;
        }
        else if (isSwell())
        {
            kind = RideKind.SWELL;
            quality = gauge.getQuality();
            state = TakeOffState.RIDING;
        }
        else if (isFlat())
        {
            miss = !rider.isFloating() && RideSwell.isSwell(wave, x, y) ? TakeOffMiss.BOARD : TakeOffMiss.FLAT;
            state = TakeOffState.BEHIND;
        }
        else
        {
            final double place = 1.0 - Curve.smooth(breakIn / RideTuning.TAKEOFF_POCKET_SECONDS);
            quality = Values.lerp(place, gauge.getQuality(), RideTuning.TAKEOFF_PRESS_PART);
            state = TakeOffState.RIDING;
        }
    }

    /**
     * Stand up in a wave already broken: its foam takes the surfer unless it is too big, or the surfer too slow.
     */
    private void standInFoam()
    {
        if (!isFoam())
        {
            miss = TakeOffMiss.BREAKING;
            state = TakeOffState.FALLEN;
        }
        else if (pace < getAskedPace())
        {
            miss = TakeOffMiss.SLOW;
            state = TakeOffState.FALLEN;
        }
        else
        {
            kind = RideKind.FOAM;
            quality = gauge.getQuality();
            state = TakeOffState.RIDING;
        }
    }

    /**
     * Check if the wave takes the surfer as a swell that does not break: too flat for a take-off on its face, with a
     * board that floats enough for it.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isSwell()
    {
        return !Ride.isFoam(wave, x) && isFlat() && RideSwell.isCarrying(wave, rider, x, y);
    }

    /**
     * Check if the wave is not steep enough to push the surfer: too far out, or too far on the shoulder.
     * 
     * @return <code>true</code> if so.
     */
    private boolean isFlat()
    {
        return wave.getSteepness(x, y) < RideTuning.TAKEOFF_STEEP_MIN - rider.getGlide()
               || wave.getFace(x).steepness() < rider.getFlat();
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
            ride = Optional.of(new Ride(wave, rider, new Ride.Start(x, y, moveX, quality), kind));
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
        Optional<RideFall> fall = Optional.empty();
        if (state == TakeOffState.FALLEN)
        {
            // a foam small enough to be ridden only rolls over the surfer
            fall = Optional.of(isFoam() ? new RideFall(wave.toFoam(x, getFoamHeight()), true)
                                        : new RideFall(wave.toFoam(x), false));
        }
        return fall;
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
        return pace;
    }

    /**
     * Get the pace the wave asks to take the surfer, at the present place.
     * 
     * @return The part of the speed of the wave, lower for one about to break.
     */
    public double getAskedPace()
    {
        final double asked;
        if (isFoam())
        {
            asked = RideTuning.FOAM_SPEED;
        }
        else if (isSwell())
        {
            asked = SwellTuning.SWELL_SPEED;
        }
        else
        {
            asked = Values.lerp(RideTuning.TAKEOFF_SPEED_FLAT, RideTuning.TAKEOFF_SPEED_STEEP, getSteepPart());
        }
        return asked - rider.getGlide();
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
