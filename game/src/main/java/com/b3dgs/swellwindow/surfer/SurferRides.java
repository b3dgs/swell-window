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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import com.b3dgs.swellwindow.body.Skill;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.body.Training;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.gear.GearUse;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideFall;
import com.b3dgs.swellwindow.ride.RideInput;
import com.b3dgs.swellwindow.ride.RideRecord;
import com.b3dgs.swellwindow.ride.RideWave;
import com.b3dgs.swellwindow.ride.Rider;

/**
 * The surfer on the waves of the lineup (REQ-14, REQ-15): the paddle for a wave with its take-off, then the ride, one
 * at a time, and the record of each ride of the session, in order. It leads the {@link Surfer} from the first stroke
 * for a wave until the wave leaves it.
 */
public final class SurferRides
{
    /** Move alongshore from which the take-off goes to the side asked: less is the hand that is not steady. */
    private static final double SIDE = 0.3;

    /** The skills, that the tries train. */
    private final Training training;
    /** The board. */
    private final GearUse gear;
    /** The rides over, in order. */
    private final List<RideRecord> records = new ArrayList<>();
    /** The take-off that is on, <code>null</code> without one. */
    private TakeOff takeOff;
    /** The ride that is on, <code>null</code> without one. */
    private Ride ride;
    /** How the last paddle for a wave ended, <code>null</code> before the first one. */
    private TakeOffState lastTakeOff;
    /** If the last paddle for a wave was for its foam. */
    private boolean lastInFoam;
    /** What was wrong with the last wave paddled for or with the pace, <code>null</code> if nothing was. */
    private TakeOffMiss lastMiss;
    /** How the surfer fell in the last step, <code>null</code> if it did not. */
    private RideFall fall;
    /** The energy spent since it was taken, in points. */
    private double energy;

    /**
     * Create without any ride.
     * 
     * @param training The skills of the surfer.
     * @param gear The equipment.
     */
    SurferRides(Training training, GearUse gear)
    {
        super();
        this.training = training;
        this.gear = gear;
    }

    /**
     * Get the surfer as the rules of the waves see it.
     * 
     * @param fatigue How tired it is, from 0 to 1.
     * @return The surfer.
     */
    Rider getRider(double fatigue)
    {
        return new Rider(training.getSkills(), gear.getEffect(), fatigue);
    }

    /**
     * Start to paddle for a wave.
     * 
     * @param wave The wave.
     * @param fatigue How tired the surfer is, from 0 to 1.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     */
    void start(RideWave wave, double fatigue, double x, double y)
    {
        takeOff = new TakeOff(wave, getRider(fatigue), x, y);
    }

    /**
     * Go on for a step with the wave.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param input The input of the step.
     */
    void update(double stepSeconds, RideInput input)
    {
        fall = null;
        if (ride != null)
        {
            ride.update(stepSeconds, input);
            energy += ride.takeEnergy();
            training.practice(Skill.RIDING, stepSeconds);
            ride.takeTry().ifPresent(tried -> training.attempt(tried.manoeuvre().getSkill(), tried.done()));
        }
        else
        {
            takeOff.update(stepSeconds, input);
            energy += takeOff.takeEnergy();
            if (takeOff.getState() == TakeOffState.RIDING)
            {
                lastTakeOff = TakeOffState.RIDING;
                lastMiss = null;
                training.attempt(Skill.TAKE_OFF, true);
                lastInFoam = takeOff.isFoam();
                ride = takeOff.getRide(Math.abs(input.moveX()) < SIDE ? 0.0 : input.moveX()).orElseThrow();
            }
        }
    }

    /**
     * Leave the wave if it is over for the surfer.
     * 
     * @return The number of the wave that left it, not to be met again; negative infinity if the surfer turned back
     *         before it came; empty as long as the wave leads.
     */
    Optional<Double> leave()
    {
        final boolean over = ride == null ? takeOff.getState() != TakeOffState.PADDLING : ride.isOver();
        Optional<Double> left = Optional.empty();
        if (over)
        {
            left = Optional.of(Double.valueOf(getNumber()));
            if (ride == null)
            {
                lastTakeOff = takeOff.getState();
                lastMiss = takeOff.getMiss().orElse(null);
                lastInFoam = takeOff.isFoam();
                fall = takeOff.getFall().orElse(null);
                miss();
            }
            else
            {
                ride.getRecord().ifPresent(records::add);
                fall = ride.getFall().orElse(null);
            }
            clear();
        }
        return left;
    }

    /**
     * Learn from a wave that did not take the surfer: one it gave up is no try.
     */
    private void miss()
    {
        if (lastTakeOff != TakeOffState.ABANDONED)
        {
            training.attempt(Skill.TAKE_OFF, false);
        }
    }

    /**
     * Get the number of the wave that leaves the surfer.
     * 
     * @return The time as played it crossed the outer line at, negative infinity if it is still to come.
     */
    private double getNumber()
    {
        return takeOff.getState() == TakeOffState.ABANDONED ? Double.NEGATIVE_INFINITY
                                                             : takeOff.getWave().getBreaker().getWave().played();
    }

    /**
     * Stop at once: the wave is no more there, with the end of the beach or of the slot. A ride counts as it is.
     */
    void stop()
    {
        if (ride != null)
        {
            ride.stop();
            ride.getRecord().ifPresent(records::add);
        }
        clear();
    }

    /**
     * Forget the wave.
     */
    private void clear()
    {
        takeOff = null;
        ride = null;
    }

    /**
     * Take the energy spent since the last call, without the one of a fall.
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
     * Take the burst spent by the manoeuvres since the last call.
     * 
     * @return The energy in the real difficulty, in points.
     */
    double takeBurst()
    {
        return ride == null ? 0.0 : ride.takeBurst();
    }

    /**
     * Get the fall of the last step.
     * 
     * @return The fall, empty if the surfer did not fall in it.
     */
    Optional<RideFall> getFall()
    {
        return Optional.ofNullable(fall);
    }

    /**
     * Check if a wave leads the surfer.
     * 
     * @return <code>true</code> from the first stroke for a wave until it leaves the surfer.
     */
    public boolean isOn()
    {
        return takeOff != null;
    }

    /**
     * Get the place alongshore, on a wave only.
     * 
     * @return The place, in meters.
     */
    double getX()
    {
        return ride == null ? takeOff.getX() : ride.getX();
    }

    /**
     * Get the distance from the shoreline, on a wave only.
     * 
     * @return The distance, in meters.
     */
    double getY()
    {
        return ride == null ? takeOff.getY() : ride.getY();
    }

    /**
     * Get the direction faced, on a wave only.
     * 
     * @return The direction.
     */
    Facing getFacing()
    {
        return ride == null ? Facing.DOWN : ride.getFacing();
    }

    /**
     * Get the state, on a wave only.
     * 
     * @return The state.
     */
    SurferState getState()
    {
        return ride == null ? SurferState.CHASING : SurferState.RIDING;
    }

    /**
     * Get the paddle for a wave that is on.
     * 
     * @return The take-off, empty without one and once on the feet.
     */
    public Optional<TakeOff> getTakeOff()
    {
        return ride == null ? Optional.ofNullable(takeOff) : Optional.empty();
    }

    /**
     * Get the ride that is on.
     * 
     * @return The ride, empty without one.
     */
    public Optional<Ride> getRide()
    {
        return Optional.ofNullable(ride);
    }

    /**
     * Get how the last paddle for a wave ended.
     * 
     * @return The end, empty before the first one.
     */
    public Optional<TakeOffState> getLastTakeOff()
    {
        return Optional.ofNullable(lastTakeOff);
    }

    /**
     * Check if the last paddle for a wave was for its foam, once broken.
     * 
     * @return <code>true</code> if so, <code>false</code> before the first one.
     */
    public boolean isLastInFoam()
    {
        return lastInFoam;
    }

    /**
     * Get why the last wave paddled for did not take the surfer.
     * 
     * @return The reason, empty before the first wave, after a take-off and for a press out of its window.
     */
    public Optional<TakeOffMiss> getLastMiss()
    {
        return Optional.ofNullable(lastMiss);
    }

    /**
     * Get the rides of the session that are over.
     * 
     * @return The records, in order, to read only.
     */
    public List<RideRecord> getRecords()
    {
        return Collections.unmodifiableList(records);
    }
}
