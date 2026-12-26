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
package com.b3dgs.swellwindow.others;

import java.util.Optional;

import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.waves.PaddleWave;

/**
 * The place of another surfer and how it moves by itself: on its feet on the sand, on its board in the water, under the
 * foam it meets on its way out.
 */
final class OtherBody
{
    /** The speed of its arms, over the one of a mean surfer. */
    private final double paddle;
    /** The place alongshore, in meters. */
    private double x;
    /** The distance from the shoreline, in meters. */
    private double y;
    /** The place at the last step, in meters. */
    private double lastX;
    /** The distance at the last step, in meters. */
    private double lastY;
    /** Where it goes. */
    private Facing facing = Facing.UP;
    /** If it moved in the step. */
    private boolean moving;
    /** If it is on its feet. */
    private boolean dry;
    /** Time left before the next look at the depth and at the foam, in seconds. */
    private double look;
    /** Time left of a dive, in seconds. */
    private double dive;

    /**
     * Create a body.
     * 
     * @param skill The skill of the surfer, from 0 to 1.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     */
    OtherBody(double skill, double x, double y)
    {
        super();
        paddle = Curve.mix(1.0 - OthersTuning.PADDLE_SKILL, 1.0 + OthersTuning.PADDLE_SKILL, skill);
        this.x = x;
        this.y = y;
        lastX = x;
        lastY = y;
    }

    /**
     * Start a step.
     */
    void capture()
    {
        lastX = x;
        lastY = y;
        moving = false;
    }

    /**
     * Go toward a place for a step, the shortest way.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param sea The sea.
     * @param toX The place alongshore, in meters.
     * @param toY The distance from the shoreline, in meters.
     * @return <code>true</code> once there.
     */
    boolean go(double stepSeconds, OtherSea sea, double toX, double toY)
    {
        look(stepSeconds, sea, toY);
        final double wayX = toX - x;
        final double wayY = toY - y;
        final double way = StrictMath.hypot(wayX, wayY);
        final boolean there = way <= OthersTuning.THERE;
        dive = Math.max(0.0, dive - stepSeconds);
        if (!there && dive <= 0.0)
        {
            final double speed = dry ? OthersTuning.WALK_SPEED : OthersTuning.PADDLE_SPEED * paddle;
            final double part = Math.min(1.0, speed * stepSeconds / way);
            place(x + wayX * part, y + wayY * part);
            facing = Facing.of(wayX, wayY);
            moving = true;
        }
        return there;
    }

    /**
     * Look at the depth, and at the foam that comes on the way out.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param sea The sea.
     * @param toY The distance from the shoreline of the place it goes to, in meters.
     */
    private void look(double stepSeconds, OtherSea sea, double toY)
    {
        look -= stepSeconds;
        if (look <= 0.0)
        {
            look = OthersTuning.DEPTH_SECONDS;
            final double depth = sea.getDepth(x, y);
            dry = depth < (dry ? Tuning.PLAYER_ENTRY_DEPTH : Tuning.PLAYER_EXIT_DEPTH);
            if (!dry && toY > y && isFoamNear(sea))
            {
                dive = OthersTuning.DIVE_SECONDS;
            }
        }
    }

    /**
     * Check if a foam is about to hit.
     * 
     * @param sea The sea.
     * @return <code>true</code> if so.
     */
    private boolean isFoamNear(OtherSea sea)
    {
        final double played = sea.waves().getPlayed();
        final Optional<PaddleWave> next = sea.isFollowed(x) ? sea.waves().getBroken().next(x, y, played)
                                                            : Optional.empty();
        return next.filter(wave -> wave.arrival() - played < OthersTuning.DIVE_BEFORE).isPresent();
    }

    /**
     * Put the body at a place.
     * 
     * @param newX The place alongshore, in meters.
     * @param newY The distance from the shoreline, in meters.
     */
    void place(double newX, double newY)
    {
        x = newX;
        y = newY;
    }

    /**
     * Follow the ride of a step.
     * 
     * @param ride The ride.
     */
    void follow(OtherRide ride)
    {
        place(ride.getX(), ride.getY());
        final double alongshore = x - lastX;
        final double out = y - lastY;
        facing = ride.getUp() <= 0.0 || Facing.isZero(alongshore, out) ? Facing.DOWN : Facing.of(alongshore, out);
        moving = true;
        dry = false;
    }

    /**
     * Turn to a side.
     * 
     * @param side The side.
     */
    void turn(Facing side)
    {
        facing = side;
    }

    /**
     * Get the place alongshore.
     * 
     * @return The place, in meters.
     */
    double getX()
    {
        return x;
    }

    /**
     * Get the distance from the shoreline.
     * 
     * @return The distance, in meters.
     */
    double getY()
    {
        return y;
    }

    /**
     * Get the place alongshore between two steps.
     * 
     * @param alpha The position between the last two steps, from 0 to 1.
     * @return The place, in meters.
     */
    double getX(double alpha)
    {
        return Curve.mix(lastX, x, alpha);
    }

    /**
     * Get the distance from the shoreline between two steps.
     * 
     * @param alpha The position between the last two steps, from 0 to 1.
     * @return The distance, in meters.
     */
    double getY(double alpha)
    {
        return Curve.mix(lastY, y, alpha);
    }

    /**
     * Get where it goes.
     * 
     * @return The direction.
     */
    Facing getFacing()
    {
        return facing;
    }

    /**
     * Check if it moved in the step.
     * 
     * @return <code>true</code> if so.
     */
    boolean isMoving()
    {
        return moving;
    }

    /**
     * Check if it is on its feet.
     * 
     * @return <code>true</code> on the sand, <code>false</code> in the water.
     */
    boolean isDry()
    {
        return dry;
    }

    /**
     * Check if it is under a foam.
     * 
     * @return <code>true</code> if so.
     */
    boolean isDiving()
    {
        return dive > 0.0;
    }
}
