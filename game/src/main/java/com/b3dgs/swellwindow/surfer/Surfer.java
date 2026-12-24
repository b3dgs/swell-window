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

import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Current;
import com.b3dgs.swellwindow.body.Comfort;
import com.b3dgs.swellwindow.body.Energy;
import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.body.PaceTuning;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearUse;
import com.b3dgs.swellwindow.lineup.LineupReading;
import com.b3dgs.swellwindow.paddle.FoamReading;
import com.b3dgs.swellwindow.paddle.PaddleInput;
import com.b3dgs.swellwindow.paddle.PaddleMeeting;
import com.b3dgs.swellwindow.paddle.PaddlePass;
import com.b3dgs.swellwindow.paddle.PaddleResult;
import com.b3dgs.swellwindow.paddle.PaddleSprint;
import com.b3dgs.swellwindow.ride.RideFall;
import com.b3dgs.swellwindow.ride.RideInput;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.ride.Rider;
import com.b3dgs.swellwindow.waves.PaddleWave;

/**
 * The player on the beach seen from above: on the feet on the sand and in shallow water, prone on the board in deeper
 * water, with a transition between both. The state changes only in its updates and depends on nothing but the start and
 * the steps, so the same steps give the same state again (REQ-16). The speeds are those of the wide view, the
 * {@code PLAYER_} numbers of {@link Tuning}, not human ones.
 * 
 * <p>
 * Afloat, each broken wave has to be passed (REQ-13). Its gauge starts before its front reaches the surfer, that keeps
 * from there the move it had, so that the front comes at the best moment: in the window, a press is a duck dive; before
 * the front of a wave too strong, any press throws the board away; else the wave takes the surfer toward the shore. The
 * moves asked are ignored until the wave is passed. One that comes meanwhile passes over it, and so does one that comes
 * just as the surfer gets on its board: it could not be seen in time. A wave does nothing to a surfer on its feet, nor
 * one that is not broken.
 * </p>
 */
public final class Surfer
{
    /** Lowest place across the shore, in meters. */
    private static final double MIN_Y = Tuning.PLAYER_MARGIN - Tuning.VIEW_LAND;
    /** Highest place across the shore, in meters. */
    private static final double MAX_Y = Tuning.VIEW_HEIGHT / (double) Tuning.VIEW_SCALE
                                        - Tuning.VIEW_LAND
                                        - Tuning.PLAYER_MARGIN;

    /** Way from the place of a ride over which the end of the beach holds the player, in meters: over the rounding. */
    private static final double LIMITED = 1.0E-3;
    /** Normal pace. */
    private static final Double NORMAL = Double.valueOf(1.0);

    /** Highest place alongshore, in meters. */
    private final double maxX;
    /** The equipment. */
    private final GearUse gear;
    /** How warm the surfer is. */
    private final Comfort comfort;
    /** Place alongshore, in meters. */
    private double x;
    /** Distance from the shoreline, in meters. */
    private double y;
    /** Direction faced. */
    private Facing facing = Facing.UP;
    /** Present state. */
    private SurferState state = SurferState.STANDING;
    /** Time spent in the present state, in seconds. */
    private double stateTime;
    /** Depth of the water at the place of the player at the start of the step, in meters. */
    private double depth;
    /** Speed over the last step, in meters per second. */
    private double speed;
    /** The burst and the endurance. */
    private final Energy energy;
    /** Sprint. */
    private final PaddleSprint sprint = new PaddleSprint();
    /** The waves paddled for and ridden. */
    private final SurferRides rides;
    /** Pass of a broken wave, <code>null</code> without one. */
    private PaddlePass pass;
    /** Result of the last wave, <code>null</code> before the first one. */
    private PaddleResult lastPass;
    /** Crossing of the last wave met in the session, which is met once. */
    private double met = Double.NEGATIVE_INFINITY;
    /** Time of the last step, in seconds as played. */
    private double played = Double.NEGATIVE_INFINITY;
    /** If the player goes to the shore, or waits turned to it. */
    private boolean shoreward;
    /** Time the player was last refused a foam too big, in seconds as played. */
    private double refused = Double.NEGATIVE_INFINITY;
    /** If the surfer was already on its board in the last step, out of any wave: it can see the next one come. */
    private boolean ready;

    /**
     * Create the player with the default energy, standing and facing the ocean. A place out of the limits is brought
     * back to the closest one.
     * 
     * @param beachLength The length of the beach, in meters, as {@link Beach#getLength()}.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters, positive toward the ocean.
     * @throws IllegalArgumentException If a value is not finite, or the beach not longer than its margins.
     */
    public Surfer(double beachLength, double x, double y)
    {
        this(beachLength, x, y, new Energy());
    }

    /**
     * Create the player on the reference board, always comfortable, standing and facing the ocean. A place out of the
     * limits is brought back to the closest one.
     * 
     * @param beachLength The length of the beach, in meters, as {@link Beach#getLength()}.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters, positive toward the ocean.
     * @param energy The energy, for this player only.
     * @throws IllegalArgumentException If a value is not finite, or the beach not longer than its margins.
     */
    public Surfer(double beachLength, double x, double y, Energy energy)
    {
        this(beachLength, x, y, energy, Board.SHORTBOARD, new Comfort());
    }

    /**
     * Create the player with a complete equipment that never wears and the technical level of a new game.
     * 
     * @param beachLength The length of the beach, in meters, as {@link Beach#getLength()}.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters, positive toward the ocean.
     * @param energy The energy, for this player only.
     * @param board The board, for the speed of the paddling.
     * @param comfort How warm the player is with its suit, for this player only.
     * @throws IllegalArgumentException If a value is not finite, or the beach not longer than its margins.
     */
    public Surfer(double beachLength, double x, double y, Energy energy, Board board, Comfort comfort)
    {
        this(beachLength, x, y, energy, GearUse.of(board), comfort, Tuning.CAREER_LEVEL);
    }

    /**
     * Create the player with its equipment, standing and facing the ocean. A place out of the limits is brought back to
     * the closest one.
     * 
     * @param beachLength The length of the beach, in meters, as {@link Beach#getLength()}.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters, positive toward the ocean.
     * @param energy The energy, for this player only.
     * @param gear The equipment, for this player only.
     * @param comfort How warm the player is with its suit, for this player only.
     * @param level The technical level, from 0 to 1, for the waves it rides.
     * @throws IllegalArgumentException If a value is not finite, or the beach not longer than its margins.
     */
    public Surfer(double beachLength,
                  double x,
                  double y,
                  Energy energy,
                  GearUse gear,
                  Comfort comfort,
                  double level)
    {
        if (Check.finite(beachLength, "beachLength") <= 2.0 * Tuning.PLAYER_MARGIN)
        {
            throw new IllegalArgumentException("beachLength is not over the margins: " + beachLength);
        }
        this.energy = energy;
        this.gear = gear;
        this.comfort = comfort;
        rides = new SurferRides(level, gear);
        maxX = beachLength - Tuning.PLAYER_MARGIN;
        this.x = limitAlong(Check.finite(x, "x"));
        this.y = limitAcross(Check.finite(y, "y"));
    }

    /**
     * Keep a distance from the shoreline within the view.
     * 
     * @param place The distance, in meters.
     * @return The closest distance allowed.
     */
    public static double limitAcross(double place)
    {
        return Curve.clamp(place, MIN_Y, MAX_Y);
    }

    /**
     * Get the current that carries the player at its place, at the speed of the wide view.
     * 
     * @param water The water.
     * @return The current.
     * @throws IllegalArgumentException If it is not finite.
     */
    private Current flow(SurferWater water)
    {
        final Current current = water.current(x, y);
        return new Current(Tuning.PLAYER_CURRENT_FACTOR * Check.finite(current.along(), "current along"),
                           Tuning.PLAYER_CURRENT_FACTOR * Check.finite(current.out(), "current out"));
    }

    /**
     * Advance the state by one fixed step with a move alone: no wave, no press, and no energy spent nor given back.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param moveX The move asked alongshore, from -1 to 1, brought back to this range.
     * @param moveY The move asked across the shore, from -1 to 1, positive toward the ocean, brought back to this
     *            range. A move longer than 1 is shortened to 1, in the same direction.
     * @param water The water at the time of the step.
     * @throws IllegalArgumentException If the step is not over zero, or a value not finite.
     */
    public void update(double stepSeconds, double moveX, double moveY, SurferWater water)
    {
        update(stepSeconds, PaddleInput.move(moveX, moveY), water, false);
    }

    /**
     * Advance the state by one fixed step: the depth at the present place gives the state, then the state and the
     * broken waves give the move.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param input The moves and the presses asked, and the waves. A move longer than 1 is shortened to 1, in the same
     *            direction.
     * @param water The water at the time of the step.
     * @throws IllegalArgumentException If the step is not over zero, or a value not finite.
     */
    public void update(double stepSeconds, PaddleInput input, SurferWater water)
    {
        update(stepSeconds, input, water, true);
    }

    /**
     * Advance the state by one fixed step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param input The moves and the presses asked, and the waves.
     * @param water The water at the time of the step.
     * @param tiring <code>true</code> if the effort and the rest change the energy.
     */
    private void update(double stepSeconds, PaddleInput input, SurferWater water, boolean tiring)
    {
        Check.strictlyPositive(stepSeconds, "stepSeconds");
        depth = Check.finite(water.depth(x, y), "depth");
        shoreward = isShoreward(input);
        chase(input);
        if (rides.isOn())
        {
            surf(stepSeconds, input, water);
        }
        else
        {
            go(stepSeconds, input, water, tiring);
        }
    }

    /**
     * Start to paddle for the wave that comes, on a press of the sprint: afloat turned to the shore, beyond its break,
     * or inside of it for its foam.
     * The wave is left if it is no more there, as when the slot changes.
     * 
     * @param input The moves and the presses asked, and the waves.
     */
    private void chase(PaddleInput input)
    {
        if (input.played() < played)
        {
            if (rides.isOn())
            {
                rides.stop();
                enter(0.0, SurferState.FLOATING);
            }
        }
        else if (input.paddle() && isFree() && shoreward)
        {
            final Optional<LineupReading> next = input.waves()
                                                      .lineup(x, y)
                                                      .filter(LineupReading::isNear)
                                                      .filter(LineupReading::isInTime);
            final Optional<FoamReading> foam = input.waves()
                                                    .foam(x, y, input.played())
                                                    .filter(FoamReading::isNear)
                                                    .filter(near -> next.isEmpty()
                                                                    || near.seconds() < next.get().seconds());
            if (foam.isPresent())
            {
                chaseFoam(foam.get());
            }
            else
            {
                next.ifPresent(reading -> rides.start(reading.wave(), energy.getFatigue(), x, y));
            }
        }
    }

    /**
     * Start to paddle for the foam of a broken wave, or refuse it: too big, it would throw the surfer.
     * 
     * @param foam The foam that comes.
     */
    private void chaseFoam(FoamReading foam)
    {
        if (foam.isTooBig())
        {
            refused = played;
        }
        else
        {
            pass = null;
            rides.start(foam.wave(), energy.getFatigue(), x, y);
        }
    }

    /**
     * Check if the player can paddle for a wave: on its board, no broken wave on it nor passed yet, some energy left.
     * 
     * @return <code>true</code> if so.
     */
    private boolean isFree()
    {
        final boolean alone = pass == null || pass.isComing() && pass.getResult() == null;
        return state.isAfloat() && alone && !energy.isExhausted() && gear.hasBoard();
    }

    /**
     * Check if the player goes to the shore, or waits turned to it.
     * 
     * @param input The input.
     * @return <code>true</code> if so.
     */
    private boolean isShoreward(PaddleInput input)
    {
        final Facing turned = Facing.isZero(input.moveX(), input.moveY()) ? facing
                                                                          : Facing.of(input.moveX(), input.moveY());
        return turned == Facing.DOWN || turned == Facing.DOWN_LEFT || turned == Facing.DOWN_RIGHT;
    }

    /**
     * Check if the player asks to go to the shore, or waits turned to it, as it has to be to paddle for a wave. The
     * line of a surfer that a broken wave comes to does not change, but it can still turn to its foam.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isTurnedToShore()
    {
        return shoreward;
    }

    /**
     * Go on for a step with the wave paddled for or ridden, which leads the player until it leaves it: in its foam,
     * afloat behind it, or on the feet where it is shallow.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param input The moves and the presses asked.
     * @param water The water at the time of the step.
     */
    private void surf(double stepSeconds, PaddleInput input, SurferWater water)
    {
        played = input.played();
        pass = null;
        ready = false;
        sprint.update(stepSeconds);
        final boolean chasing = rides.getTakeOff().isPresent();
        final boolean pressed = chasing && input.paddle() && energy.press(EnergyTuning.BURST_CHASE);
        rides.update(stepSeconds, new RideInput(input.moveX(), input.moveY(), input.act(), pressed));
        if (chasing && rides.getRide().isPresent())
        {
            energy.press(EnergyTuning.BURST_STAND);
        }
        final double stroke = rides.getRide().isPresent() ? 1.0 : comfort.getStroke();
        energy.spend(stroke * rides.takeEnergy());
        move(stepSeconds, (rides.getX() - x) / stepSeconds, (rides.getY() - y) / stepSeconds);
        facing = rides.getFacing();
        enter(stepSeconds, rides.getState());
        warm(stepSeconds, input);
        rides.leave().ifPresentOrElse(wave -> land(wave.doubleValue(), water), () -> keepIn(water));
    }

    /**
     * Leave a wave at the end of the beach, that it follows without the player.
     * 
     * @param water The water at the time of the step.
     */
    private void keepIn(SurferWater water)
    {
        if (Math.abs(rides.getX() - x) > LIMITED)
        {
            rides.stop();
            land(met, water);
        }
    }

    /**
     * Go on without the wave that left the player.
     * 
     * @param wave The crossing of the wave, that is not met again.
     * @param water The water at the time of the step.
     */
    private void land(double wave, SurferWater water)
    {
        met = Math.max(met, wave);
        final Optional<RideFall> fall = rides.getFall();
        if (fall.isPresent())
        {
            pass = PaddlePass.fall(fall.get());
            lastPass = pass.getResult();
            energy.tumble(fall.get().energy());
            gear.tumble(fall.get().foam().strength(), water.depth(x, y));
            enter(0.0, SurferState.TUMBLING);
        }
        else
        {
            final boolean shallow = water.depth(x, y) <= Tuning.PLAYER_EXIT_DEPTH;
            enter(0.0, shallow ? SurferState.STANDING : SurferState.FLOATING);
        }
    }

    /**
     * Go on for a step without any wave that leads: the depth gives the state, then the state and the broken waves give
     * the move.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param input The moves and the presses asked, and the waves.
     * @param water The water at the time of the step.
     * @param tiring <code>true</code> if the effort and the rest change the energy.
     */
    private void go(double stepSeconds, PaddleInput input, SurferWater water, boolean tiring)
    {
        final PaddlePass running = input.played() < played ? null : pass;
        final PaddleInput asked = running == null ? input : running.keep(input);
        final boolean still = Facing.isZero(asked.moveX(), asked.moveY());
        final SurferState next = next(still);
        final Current flow = next.isAfloat() ? flow(water) : Current.NONE;

        // nothing is refused from here: the state can change
        met = input.played() < played ? Double.NEGATIVE_INFINITY : met;
        played = input.played();
        facing = still ? facing : Facing.of(asked.moveX(), asked.moveY());
        if (next.isAfloat())
        {
            pass = running;
            paddle(stepSeconds, asked, next, flow);
        }
        else
        {
            pass = null;
            ready = false;
            sprint.update(stepSeconds);
            enter(stepSeconds, next);
            final double own = SurferSteps.feetSpeed(next, depth) / length(asked);
            move(stepSeconds, own * asked.moveX(), own * asked.moveY());
        }
        if (tiring)
        {
            tire(stepSeconds, asked, flow);
            warm(stepSeconds, asked);
        }
    }

    /**
     * Get what a move is divided by so that it is not longer than 1.
     * 
     * @param input The input.
     * @return The length of the move, 1 at least.
     */
    private static double length(PaddleInput input)
    {
        return Math.max(1.0, Math.sqrt(input.moveX() * input.moveX() + input.moveY() * input.moveY()));
    }

    /**
     * Go on for a step on the board: along the line asked until the front of a broken wave, then as the wave does.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param input The input, with the move followed.
     * @param next The state without any wave.
     * @param flow The current that carries the player.
     */
    private void paddle(double stepSeconds, PaddleInput input, SurferState next, Current flow)
    {
        sprint(stepSeconds, input.paddle() && next == SurferState.PADDLING);
        final double weak = energy.isExhausted() ? EnergyTuning.ENERGY_EXHAUSTED_SPEED : 1.0;
        final double own = getPaddleSpeed() * sprint.getFactor() * weak / length(input);
        double along = own * input.moveX() + flow.along();
        double out = own * input.moveY() + flow.out();

        final boolean free = pass == null || pass.isComing();
        final SurferState action = meet(stepSeconds, input, new PaddleMeeting.Line(x, y, along, out), next);
        if (!free)
        {
            along = 0.0;
            out = -pass.carry(stepSeconds, input.waves(), x, y, played);
        }
        enter(stepSeconds, action);
        move(stepSeconds, along, out);
        endPass();
    }

    /**
     * Start the pass of a wave when its time has come, and go on with it.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param input The input, with the move followed.
     * @param line The line of the player without any wave.
     * @param next The state without any wave.
     * @return The state.
     */
    private SurferState meet(double stepSeconds, PaddleInput input, PaddleMeeting.Line line, SurferState next)
    {
        Optional<PaddleMeeting> meeting = Optional.empty();
        if (pass == null || pass.isComing())
        {
            meeting = PaddleMeeting.find(input.waves(), line, played - stepSeconds, met);
        }
        if (!ready && meeting.filter(near -> near.delay() < PaceTuning.PASS_NOTICE_SECONDS).isPresent())
        {
            // on its board just before the front: the wave goes by as it does for a surfer on its feet
            met = meeting.get().wave().crossing();
            meeting = Optional.empty();
        }
        ready = true;
        if (pass == null && meeting.isPresent())
        {
            pass = PaddlePass.start(meeting.get(), stepSeconds, input, energy);
        }
        SurferState action = next;
        if (pass != null)
        {
            if (pass.update(stepSeconds, input.act(), meeting))
            {
                lastPass = pass.getResult();
                pay(lastPass);
            }
            action = pass.getResult() == null ? next : pass.getResult().state();
        }
        return action;
    }

    /**
     * Spend the endurance of a broken wave, and let it hit the equipment.
     * 
     * @param result What the wave did.
     */
    private void pay(PaddleResult result)
    {
        if (result.isPassed())
        {
            energy.spend(result.energy());
        }
        else
        {
            energy.tumble(result.energy());
            gear.tumble(result.wave().strength(), depth);
        }
        if (result.state() == SurferState.BAILING)
        {
            gear.bail(result.wave().strength(), depth);
        }
    }

    /**
     * Go on for a step of the sprint. A press counts while paddling with some burst left, until the surfer dives or
     * loses its board.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param pressed <code>true</code> if the action went down in this step, with a move asked.
     */
    private void sprint(double stepSeconds, boolean pressed)
    {
        final boolean free = pass == null || pass.isComing() && pass.getResult() == null;
        sprint.update(stepSeconds);
        if (pressed && free && energy.press(EnergyTuning.BURST_PRESS))
        {
            sprint.press();
        }
    }

    /**
     * Forget the pass of a wave when it is over. A wave that did something is not met again.
     */
    private void endPass()
    {
        if (pass != null && pass.isOver())
        {
            if (pass.getResult() != null)
            {
                met = pass.getWave().crossing();
                ready = false;
            }
            pass = null;
        }
    }

    /**
     * Spend the endurance of the effort.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param input The input, with the move followed.
     * @param flow The current that carries the player.
     */
    private void tire(double stepSeconds, PaddleInput input, Current flow)
    {
        if (state == SurferState.PADDLING)
        {
            final double size = length(input);
            final double moveX = input.moveX() / size;
            final double moveY = input.moveY() / size;
            final double against = Math.max(0.0, -(moveX * flow.along() + moveY * flow.out()));
            final double effort = Math.sqrt(moveX * moveX + moveY * moveY)
                                  + EnergyTuning.ENERGY_CURRENT * against / getPaddleSpeed();
            energy.spend(stepSeconds * EnergyTuning.ENERGY_PADDLE * comfort.getStroke() * effort);
        }
    }

    /**
     * Follow how warm the surfer is and spend the endurance the cold takes, then get back what the state gives.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param input The input, with the move followed.
     */
    private void warm(double stepSeconds, PaddleInput input)
    {
        if (state == SurferState.PADDLING)
        {
            final double move = Math.min(1.0, StrictMath.hypot(input.moveX(), input.moveY()));
            comfort.soak(stepSeconds, move + sprint.getRate() / Tuning.SPRINT_RATE);
        }
        else if (state.isOnWave())
        {
            comfort.soak(stepSeconds, RideTuning.RIDE_EFFORT);
        }
        else if (state.isAfloat() || state.isPassing())
        {
            comfort.soak(stepSeconds, 0.0);
        }
        else
        {
            comfort.dry(stepSeconds);
        }
        if (state.isInWater())
        {
            gear.soak(stepSeconds);
        }
        else if (state.isOnFeet())
        {
            gear.land();
        }
        energy.spend(stepSeconds * comfort.getDrain());
        energy.update(stepSeconds, state, comfort.isCold());
    }

    /**
     * Take the state of the step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param next The state.
     */
    private void enter(double stepSeconds, SurferState next)
    {
        if (next != state)
        {
            state = next;
            stateTime = 0.0;
        }
        stateTime += stepSeconds;
    }

    /**
     * Move within the limits, each part on its own so the player slides along a limit.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param along The speed alongshore, in meters per second.
     * @param out The speed toward the ocean, in meters per second.
     */
    private void move(double stepSeconds, double along, double out)
    {
        final double oldX = x;
        final double oldY = y;
        x = limitAlong(oldX + along * stepSeconds);
        y = limitAcross(oldY + out * stepSeconds);
        speed = StrictMath.hypot(x - oldX, y - oldY) / stepSeconds;
    }

    /**
     * Get the state of the step. The depth to leave the water is under the one to enter it, so the state never flickers
     * between both.
     * 
     * @param still <code>true</code> if no move is asked, <code>false</code> else.
     * @return The state.
     */
    private SurferState next(boolean still)
    {
        final SurferState next;
        if (state.isTransition() && stateTime < Tuning.PLAYER_TRANSITION_SECONDS)
        {
            next = state;
        }
        else if (state.isAfloat() || state.isPassing() || state == SurferState.ENTERING)
        {
            next = SurferSteps.afloat(depth, still);
        }
        else
        {
            next = SurferSteps.onFeet(depth, still);
        }
        return next;
    }

    /**
     * Keep a place alongshore within the beach.
     * 
     * @param place The place, in meters.
     * @return The closest place allowed.
     */
    public double limitAlong(double place)
    {
        return Curve.clamp(place, Tuning.PLAYER_MARGIN, maxX);
    }

    /**
     * Get the length of the beach.
     * 
     * @return The length, in meters.
     */
    public double getBeachLength()
    {
        return maxX + Tuning.PLAYER_MARGIN;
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
     * @return The distance, in meters, positive toward the ocean.
     */
    public double getY()
    {
        return y;
    }

    /**
     * Get the direction faced: the one of the last move asked, toward the ocean at the start.
     * 
     * @return The direction.
     */
    public Facing getFacing()
    {
        return facing;
    }

    /**
     * Get the present state.
     * 
     * @return The state.
     */
    public SurferState getState()
    {
        return state;
    }

    /**
     * Get the time spent in the present state, the last step included.
     * 
     * @return The time, in seconds, 0 before the first step.
     */
    public double getStateTime()
    {
        return stateTime;
    }

    /**
     * Get the part done of the transition, growing when entering and when exiting too.
     * 
     * @return The part, from 0 to 1, 0 out of a transition.
     */
    public double getProgress()
    {
        double progress = 0.0;
        if (state.isTransition())
        {
            progress = Math.min(1.0, stateTime / Tuning.PLAYER_TRANSITION_SECONDS);
        }
        return progress;
    }

    /**
     * Check if the last step changed the place, by a move or by the current. A move against a limit does not.
     * 
     * @return <code>true</code> if the place changed, <code>false</code> else.
     */
    public boolean isMoving()
    {
        return speed > 0.0;
    }

    /**
     * Get the speed of the paddling with the board in the difficulty, rested and without any press nor current.
     * 
     * @return The speed, in meters per second of the wide view.
     */
    public double getPaddleSpeed()
    {
        return Tuning.PLAYER_PADDLE_SPEED * gear.getEffect().paddle() * energy.getDifficulty().getSpeed();
    }

    /**
     * Get the speed over the last step, the current included and the limits applied.
     * 
     * @return The speed, in meters per second of the wide view.
     */
    public double getSpeed()
    {
        return speed;
    }

    /**
     * Get the pace of the strokes for a wave, that follow the presses.
     * 
     * @param takeOff The take-off.
     * @return The pace, from 1 to {@link Tuning#SPRINT_FACTOR}.
     */
    private static Double getStrokes(TakeOff takeOff)
    {
        final double part = Math.min(1.0, takeOff.getPace() / RideTuning.TAKEOFF_PADDLE_FAST);
        return Double.valueOf(Curve.mix(1.0, Tuning.SPRINT_FACTOR, part));
    }

    /**
     * Get the pace of the animation and of the sounds. The steps follow the sand, so the feet do not slide; the strokes
     * follow the sprint and the speed of the difficulty; a move against a limit makes none of them.
     * 
     * @return The part of the time to play, 1 for the normal one, up to {@link Tuning#SPRINT_FACTOR} by the speed of
     *             the difficulty.
     */
    public double getPace()
    {
        return switch (state)
        {
            case WALKING -> Math.min(1.0, speed / Tuning.PLAYER_WALK_SPEED);
            case PADDLING -> isMoving() ? sprint.getFactor() * energy.getDifficulty().getSpeed() : 0.0;
            case CHASING -> rides.getTakeOff().map(Surfer::getStrokes).orElse(NORMAL).doubleValue();
            default -> 1.0;
        };
    }

    /**
     * Get the gauge of the wave that comes: the running action, or the one failed by a press too early until the front
     * is there. {@link #isWaveTooStrong()} tells what a press does.
     * 
     * @return The gauge to show, empty without one.
     */
    public Optional<TimedAction> getGauge()
    {
        return pass == null ? Optional.empty() : pass.getGauge();
    }

    /**
     * Check if the wave that comes, or that is passed, is too strong for a duck dive: a press throws the board away.
     * 
     * @return <code>true</code> if too strong, <code>false</code> if it can be dived or without a wave.
     */
    public boolean isWaveTooStrong()
    {
        return pass != null && pass.isStrong();
    }

    /**
     * Get the wave that comes, from the start of its gauge, or that is passed.
     * 
     * @return The wave where the player meets it, empty without one.
     */
    public Optional<PaddleWave> getWave()
    {
        return Optional.ofNullable(pass).map(PaddlePass::getWave);
    }

    /**
     * Check if the player has just been refused a foam too big to be ridden.
     * 
     * @return <code>true</code> for {@link RideTuning#FOAM_REFUSED_SECONDS} from the last press for it.
     */
    public boolean isFoamRefused()
    {
        return played >= refused && played - refused < RideTuning.FOAM_REFUSED_SECONDS;
    }

    /**
     * Get the result of the last wave met. It changes on the step the player dives, throws its board or is taken.
     * 
     * @return The result, empty before the first one.
     */
    public Optional<PaddleResult> getLastPass()
    {
        return Optional.ofNullable(lastPass);
    }

    /**
     * Get the waves the player paddles for and rides.
     * 
     * @return The rides, to read only.
     */
    public SurferRides getRides()
    {
        return rides;
    }

    /**
     * Get the player as the rules of the waves see it now.
     * 
     * @return The rider.
     */
    Rider getRider()
    {
        return rides.getRider(energy.getFatigue());
    }

    /**
     * Get the energies.
     * 
     * @return The burst and the endurance, to read only.
     */
    public Energy getEnergy()
    {
        return energy;
    }

    /**
     * Get how warm the surfer is.
     * 
     * @return The comfort, to read only.
     */
    public Comfort getComfort()
    {
        return comfort;
    }

    /**
     * Get the equipment of this player.
     * 
     * @return The equipment.
     */
    public GearUse getGear()
    {
        return gear;
    }

    /**
     * Get the rate of the presses of the sprint.
     * 
     * @return The rate, in presses per second, from 0 to {@link Tuning#SPRINT_RATE}.
     */
    public double getSprintRate()
    {
        return sprint.getRate();
    }
}
