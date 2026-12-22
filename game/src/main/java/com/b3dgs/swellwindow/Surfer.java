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
package com.b3dgs.swellwindow;

/**
 * The player on the beach seen from above: on the feet on the sand and in shallow water, prone on the board in deeper
 * water, with a transition between both. The state changes only in {@link #update(double, double, double, SurferWater)}
 * and depends on nothing but the start and the steps, so the same steps give the same state again (REQ-16). The speeds
 * are those of the wide view, the {@code PLAYER_} numbers of {@link Tuning}, not human ones.
 */
public final class Surfer
{
    /** Lowest place across the shore, in meters. */
    private static final double MIN_Y = Tuning.PLAYER_MARGIN - Tuning.VIEW_LAND;
    /** Highest place across the shore, in meters. */
    private static final double MAX_Y = Tuning.VIEW_HEIGHT / (double) Tuning.VIEW_SCALE
                                        - Tuning.VIEW_LAND
                                        - Tuning.PLAYER_MARGIN;

    /** Highest place alongshore, in meters. */
    private final double maxX;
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
    /** Speed over the last step, in meters per second. */
    private double speed;

    /**
     * Create the player, standing and facing the ocean. A place out of the limits is brought back to the closest one.
     * 
     * @param beachLength The length of the beach, in meters, as {@link Beach#getLength()}.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters, positive toward the ocean.
     * @throws IllegalArgumentException If a value is not finite, or the beach not longer than its margins.
     */
    public Surfer(double beachLength, double x, double y)
    {
        if (Check.finite(beachLength, "beachLength") <= 2.0 * Tuning.PLAYER_MARGIN)
        {
            throw new IllegalArgumentException("beachLength is not over the margins: " + beachLength);
        }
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
    private static double limitAcross(double place)
    {
        return Curve.clamp(place, MIN_Y, MAX_Y);
    }

    /**
     * Get the speed the player gives, without the current.
     * 
     * @param state The state.
     * @param depth The depth of the water, in meters.
     * @return The speed of a full move, in meters per second.
     */
    private static double ownSpeed(SurferState state, double depth)
    {
        final double own;
        if (state.isAfloat())
        {
            own = Tuning.PLAYER_PADDLE_SPEED;
        }
        else if (state.isTransition() || depth >= Tuning.PLAYER_WADE_DEPTH)
        {
            own = Tuning.PLAYER_WADE_SPEED;
        }
        else
        {
            own = Tuning.PLAYER_WALK_SPEED;
        }
        return own;
    }

    /**
     * Advance the state by one fixed step: the depth at the present place gives the state, then the state gives the
     * move.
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
        Check.strictlyPositive(stepSeconds, "stepSeconds");
        final double askedX = Curve.clamp(Check.finite(moveX, "moveX"), -1.0, 1.0);
        final double askedY = Curve.clamp(Check.finite(moveY, "moveY"), -1.0, 1.0);
        final double depth = Check.finite(water.depth(x, y), "depth");
        final boolean still = Facing.isZero(askedX, askedY);

        final SurferState next = next(depth, still);
        final double own = ownSpeed(next, depth) / Math.max(1.0, Math.sqrt(askedX * askedX + askedY * askedY));
        double along = own * askedX;
        double out = own * askedY;
        if (next.isAfloat())
        {
            final Current current = water.current(x, y);
            along += Tuning.PLAYER_CURRENT_FACTOR * Check.finite(current.along(), "current along");
            out += Tuning.PLAYER_CURRENT_FACTOR * Check.finite(current.out(), "current out");
        }

        if (!still)
        {
            facing = Facing.of(askedX, askedY);
        }
        if (next != state)
        {
            state = next;
            stateTime = 0.0;
        }
        stateTime += stepSeconds;
        move(stepSeconds, along, out);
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
     * @param depth The depth of the water, in meters.
     * @param still <code>true</code> if no move is asked, <code>false</code> else.
     * @return The state.
     */
    private SurferState next(double depth, boolean still)
    {
        final SurferState next;
        if (state.isTransition() && stateTime < Tuning.PLAYER_TRANSITION_SECONDS)
        {
            next = state;
        }
        else if (state.isAfloat() || state == SurferState.ENTERING)
        {
            next = afloat(depth, still);
        }
        else
        {
            next = onFeet(depth, still);
        }
        return next;
    }

    /**
     * Get the state that follows one on the board.
     * 
     * @param depth The depth of the water, in meters.
     * @param still <code>true</code> if no move is asked, <code>false</code> else.
     * @return The state.
     */
    private static SurferState afloat(double depth, boolean still)
    {
        final SurferState next;
        if (depth <= Tuning.PLAYER_EXIT_DEPTH)
        {
            next = SurferState.EXITING;
        }
        else
        {
            next = still ? SurferState.FLOATING : SurferState.PADDLING;
        }
        return next;
    }

    /**
     * Get the state that follows one on the feet.
     * 
     * @param depth The depth of the water, in meters.
     * @param still <code>true</code> if no move is asked, <code>false</code> else.
     * @return The state.
     */
    private static SurferState onFeet(double depth, boolean still)
    {
        final SurferState next;
        if (depth >= Tuning.PLAYER_ENTRY_DEPTH)
        {
            next = SurferState.ENTERING;
        }
        else
        {
            next = still ? SurferState.STANDING : SurferState.WALKING;
        }
        return next;
    }

    /**
     * Keep a place alongshore within the beach.
     * 
     * @param place The place, in meters.
     * @return The closest place allowed.
     */
    private double limitAlong(double place)
    {
        return Curve.clamp(place, Tuning.PLAYER_MARGIN, maxX);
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
     * Get the speed over the last step, the current included and the limits applied.
     * 
     * @return The speed, in meters per second of the wide view.
     */
    public double getSpeed()
    {
        return speed;
    }
}
