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
package com.b3dgs.swellwindow.surfer.view;

import java.util.Optional;

import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.ride.Manoeuvre;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * Chooses how the surfer is shown from the lineup to the fall: sitting while it waits beyond the break, turning before
 * it paddles, getting to its feet, then the stance of its line and of its manoeuvres on the wave, and thrown off its
 * board. Everywhere else the surfer is shown by {@link SurferFrames}.
 */
final class RidePose
{
    /** Time to turn on the board, in seconds: the one of its animation. */
    static final double TURN_SECONDS = 0.4;
    /** Time to get to the feet, in seconds: the one of its animation. */
    static final double POPUP_SECONDS = 0.4;
    /** Time of the fall before the tumble, in seconds: the one of its animation. */
    static final double FALL_SECONDS = 0.36;
    /** Part of a manoeuvre in the middle of it. */
    private static final double HALF = 0.5;
    /** Part of a turn from which the surfer comes out of its lowest place. */
    private static final double RISE = 0.4;
    /** Part of a manoeuvre at the lip that goes up to it. */
    private static final double UP = 0.25;
    /** Part of a manoeuvre at the lip from which it comes down. */
    private static final double DOWN = 0.8;

    /** The stance, <code>null</code> when the surfer is shown without any. */
    private RideStance stance;
    /** The time in the stance, in seconds. */
    private double time;
    /** If the surfer was on a wave in the last step. */
    private boolean onWave;

    /**
     * Create without any stance.
     */
    RidePose()
    {
        super();
    }

    /**
     * Follow the surfer for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param surfer The surfer.
     * @param outside <code>true</code> if it is beyond the break.
     */
    void update(double stepSeconds, Surfer surfer, boolean outside)
    {
        time += stepSeconds;
        final Optional<Ride> ride = surfer.getRides().getRide();
        final RideStance next = switch (surfer.getState())
        {
            case FLOATING -> getWaiting(surfer, outside);
            case PADDLING, CHASING -> isTurning() ? RideStance.TURN : null;
            case RIDING -> ride.map(this::getRiding).orElse(stance);
            case TUMBLING -> isFalling() ? RideStance.FALL : null;
            default -> null;
        };
        onWave = surfer.getState().isOnWave();
        if (next != stance)
        {
            stance = next;
            time = 0.0;
        }
    }

    /**
     * Get the stance of a surfer that does not move.
     * 
     * @param surfer The surfer.
     * @param outside <code>true</code> if it is beyond the break.
     * @return The stance, <code>null</code> for none.
     */
    private RideStance getWaiting(Surfer surfer, boolean outside)
    {
        final boolean sits = stance == RideStance.SIT
                             || outside && surfer.getStateTime() >= RideTuning.VIEW_SIT_SECONDS;
        return sits ? RideStance.SIT : null;
    }

    /**
     * Check if the surfer turns on its board before it paddles.
     * 
     * @return <code>true</code> for a time after it sat.
     */
    private boolean isTurning()
    {
        return stance == RideStance.SIT || stance == RideStance.TURN && time < TURN_SECONDS;
    }

    /**
     * Check if the surfer is thrown off its board.
     * 
     * @return <code>true</code> for a time after a wave it was on.
     */
    private boolean isFalling()
    {
        return onWave || stance == RideStance.FALL && time < FALL_SECONDS;
    }

    /**
     * Get the stance of a ride. One lasts for a time, except before the lip and the air.
     * 
     * @param ride The ride.
     * @return The stance.
     */
    private RideStance getRiding(Ride ride)
    {
        final RideStance next;
        if (ride.getTime() < POPUP_SECONDS)
        {
            next = RideStance.POPUP;
        }
        else
        {
            next = ride.getManoeuvre()
                       .map(manoeuvre -> getStance(manoeuvre, ride.getSide(), ride.getProgress()))
                       .orElseGet(() -> getStance(ride));
        }
        final boolean sudden = next == RideStance.TOP || next == RideStance.AIR || stance == null;
        return sudden || time >= RideTuning.VIEW_STANCE_SECONDS ? next : stance;
    }

    /**
     * Get the stance of a manoeuvre.
     * 
     * @param manoeuvre The manoeuvre.
     * @param side The side ridden.
     * @param part The part of it done, from 0 to 1.
     * @return The stance.
     */
    static RideStance getStance(Manoeuvre manoeuvre, PeelSide side, double part)
    {
        final RideStance crest = RideStance.lean(side, true);
        return switch (manoeuvre)
        {
            case BOTTOM_TURN -> part < RISE ? RideStance.LOW : crest;
            case CUTBACK, CARVE -> RideStance.lean(side, part >= HALF);
            case SNAP -> getLip(crest, RideStance.TOP, part);
            case FLOATER -> getLip(crest, RideStance.RIDE, part);
            case TUBE -> RideStance.LOW;
            case AERIAL -> getLip(crest, RideStance.AIR, part);
        };
    }

    /**
     * Get the stance of a manoeuvre at the lip: up to it, there, then down.
     * 
     * @param crest The stance that leans to the crest.
     * @param there The stance at the lip.
     * @param part The part of the manoeuvre done, from 0 to 1.
     * @return The stance.
     */
    private static RideStance getLip(RideStance crest, RideStance there, double part)
    {
        final RideStance after = part < DOWN ? there : RideStance.LOW;
        return part < UP ? crest : after;
    }

    /**
     * Get the stance of the line the player holds.
     * 
     * @param ride The ride.
     * @return The stance: low down the face, leaning to the crest up it, to the shore when it slows down for the foam.
     */
    private static RideStance getStance(Ride ride)
    {
        final RideStance found;
        if (ride.getClimb() <= -RideTuning.VIEW_LEAN_CLIMB)
        {
            found = RideStance.LOW;
        }
        else if (ride.getClimb() >= RideTuning.VIEW_LEAN_CLIMB)
        {
            found = RideStance.lean(ride.getSide(), true);
        }
        else if (ride.getHeading() < RideTuning.RIDE_TRIM - RideTuning.VIEW_LEAN_BACK)
        {
            found = RideStance.lean(ride.getSide(), false);
        }
        else
        {
            found = RideStance.RIDE;
        }
        return found;
    }

    /**
     * Get the stance.
     * 
     * @return The stance, empty when the surfer is shown without any.
     */
    Optional<RideStance> getStance()
    {
        return Optional.ofNullable(stance);
    }

    /**
     * Get the time in the stance.
     * 
     * @return The time, in seconds, 0 on its first step.
     */
    double getTime()
    {
        return time;
    }
}
