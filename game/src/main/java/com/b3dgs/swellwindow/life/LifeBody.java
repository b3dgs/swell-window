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
package com.b3dgs.swellwindow.life;

import com.b3dgs.lionengine.Values;
import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.Animator;
import com.b3dgs.lionengine.graphics.AnimatorState;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Facing;

/**
 * An animal on its way over the beach: its place at the last step and at the one before, the way it goes, the direction
 * it is drawn in and its animation. Created once and used again by one animal after another.
 */
public final class LifeBody
{
    /** A full turn, in degrees. */
    private static final double TURN = 360.0;
    /** A quarter of a turn, in degrees. */
    private static final double QUARTER = 90.0;
    /** Quarters in a turn. */
    private static final int QUARTERS = 4;
    /** Quarter turns in half a turn. */
    private static final int HALF_TURN = 2;
    /** Angle from the direction drawn over which the next one is taken, in degrees: over half of the way to it. */
    private static final double HOLD = 28.0;

    /** Angle from the way it goes under which a place is ahead, in degrees. */
    private static final double AHEAD = 0.5;

    /** The animation played. */
    private final Animator animator = new Animator();
    /** The animation of each direction, by rank of {@link Facing}. */
    private Animation[] animations;
    /** The direction drawn. */
    private Facing facing = Facing.RIGHT;
    /** The way it goes, in degrees counter-clockwise from the right. */
    private double heading;
    /** The way of the two parts of a move below, in degrees. */
    private double headed;
    /** The part of a move that goes alongshore, from -1 to 1. */
    private double along = 1.0;
    /** The part of a move that goes toward the ocean, from -1 to 1. */
    private double up;
    /** The place alongshore, in meters. */
    private double x;
    /** The distance from the shoreline, in meters. */
    private double y;
    /** The place alongshore at the step before, in meters. */
    private double lastX;
    /** The distance from the shoreline at the step before, in meters. */
    private double lastY;

    /**
     * Create a body, to place.
     */
    LifeBody()
    {
        super();
    }

    /**
     * Get the angle from a way to another one, by the shorter side.
     * 
     * @param from The way, in degrees.
     * @param to The other way, in degrees.
     * @return The angle, from -180 to 180 degrees, positive counter-clockwise.
     */
    static double angle(double from, double to)
    {
        return Math.IEEEremainder(to - from, TURN);
    }

    /**
     * Go to a place at once, as if it had always been there.
     * 
     * @param placeX The place alongshore, in meters.
     * @param placeY The distance from the shoreline, in meters.
     */
    void place(double placeX, double placeY)
    {
        x = placeX;
        y = placeY;
        capture();
    }

    /**
     * Keep the place of the last step, to draw between both. To call first in a step.
     */
    void capture()
    {
        lastX = x;
        lastY = y;
    }

    /**
     * Go to a place in the step.
     * 
     * @param placeX The place alongshore, in meters.
     * @param placeY The distance from the shoreline, in meters.
     */
    void moveTo(double placeX, double placeY)
    {
        x = placeX;
        y = placeY;
    }

    /**
     * Go ahead.
     * 
     * @param distance The distance, in meters.
     */
    void move(double distance)
    {
        x += distance * along;
        y += distance * up;
    }

    /**
     * Go away from another body, which goes away as much.
     * 
     * @param other The other body.
     * @param distance The way of each, in meters.
     */
    void leave(LifeBody other, double distance)
    {
        final double alongshore = x - other.x;
        final double across = y - other.y;
        final double between = Math.sqrt(alongshore * alongshore + across * across);
        // one on the other: any side
        final double right = between > 0.0 ? distance * alongshore / between : distance;
        final double over = between > 0.0 ? distance * across / between : 0.0;
        x += right;
        y += over;
        other.x -= right;
        other.y -= over;
    }

    /**
     * Look at a way at once.
     * 
     * @param way The way, in degrees.
     */
    void face(double way)
    {
        head(way);
        facing = Facing.of(along, up);
    }

    /**
     * Take a way. A sine is asked only when it changes. The angle is brought within an eighth of a turn first, so that
     * the way along the shore is exact.
     * 
     * @param way The way, in degrees.
     */
    private void head(double way)
    {
        heading = way;
        if (Double.compare(way, headed) == 0)
        {
            return;
        }
        headed = way;
        final double quarter = Math.rint(way / QUARTER);
        final double rest = StrictMath.toRadians(way - quarter * QUARTER);
        final double cos = StrictMath.cos(rest);
        final double sin = StrictMath.sin(rest);
        final int turns = Math.floorMod((int) quarter, QUARTERS);
        final boolean across = turns % 2 == 1;
        final double sign = turns < HALF_TURN ? 1.0 : -1.0;
        along = sign * (across ? -sin : cos);
        up = sign * (across ? cos : sin);
    }

    /**
     * Turn toward a way.
     * 
     * @param way The way, in degrees.
     * @param most The largest turn, in degrees.
     */
    void turn(double way, double most)
    {
        head(heading + Curve.clamp(angle(heading, way), -most, most));
        // a way between two directions does not go from one to the other
        if (Math.abs(angle(facing.getAngle(), heading)) > HOLD)
        {
            facing = Facing.of(along, up);
        }
    }

    /**
     * Turn at once toward a place, when it is not already ahead: the way there changes by nothing at each step.
     * 
     * @param toX The place alongshore, in meters.
     * @param toY The distance from the shoreline, in meters.
     */
    void aim(double toX, double toY)
    {
        final double way = getWay(toX, toY);
        if (Math.abs(angle(heading, way)) > AHEAD)
        {
            turn(way, TURN);
        }
    }

    /**
     * Start an animation.
     * 
     * @param directions The animation of each direction.
     */
    void play(Animation[] directions)
    {
        animations = directions;
        animator.play(directions[facing.ordinal()]);
    }

    /**
     * Go on with the animation, in the direction drawn.
     * 
     * @param seconds The time, in seconds.
     */
    void animate(double seconds)
    {
        final Animation current = animations[facing.ordinal()];
        if (animator.getAnimation() != current)
        {
            animator.replace(current);
        }
        animator.update(seconds);
    }

    /**
     * Check if the animation has shown its last frame.
     * 
     * @return <code>true</code> once over, never for one that loops.
     */
    boolean isOver()
    {
        return animator.getState() == AnimatorState.FINISHED;
    }

    /**
     * Get the rank of the frame in the animation.
     * 
     * @return The rank, from 0.
     */
    int getIndex()
    {
        return animator.getFrameIndex();
    }

    /**
     * Get the cell to draw.
     * 
     * @return The cell of the sheet.
     */
    int getCell()
    {
        return animator.getFrame();
    }

    /**
     * Get the way from here to a place.
     * 
     * @param toX The place alongshore, in meters.
     * @param toY The distance from the shoreline, in meters.
     * @return The way, in degrees.
     */
    double getWay(double toX, double toY)
    {
        return StrictMath.toDegrees(StrictMath.atan2(toY - y, toX - x));
    }

    /**
     * Get the distance to a place.
     * 
     * @param toX The place alongshore, in meters.
     * @param toY The distance from the shoreline, in meters.
     * @return The distance, in meters.
     */
    public double getDistance(double toX, double toY)
    {
        final double alongshore = toX - x;
        final double across = toY - y;
        return Math.sqrt(alongshore * alongshore + across * across);
    }

    /**
     * Get the direction drawn.
     * 
     * @return The direction.
     */
    Facing getFacing()
    {
        return facing;
    }

    /**
     * Get the way it goes.
     * 
     * @return The way, in degrees.
     */
    double getHeading()
    {
        return heading;
    }

    /**
     * Get how much it goes toward the ocean.
     * 
     * @return The part of a move, from -1 toward the land to 1 toward the ocean.
     */
    double getUp()
    {
        return up;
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
     * Get the place alongshore to draw.
     * 
     * @param alpha The part of the last step to draw, from 0 to 1.
     * @return The place, in meters.
     */
    double getX(double alpha)
    {
        return Values.lerp(lastX, x, alpha);
    }

    /**
     * Get the distance from the shoreline to draw.
     * 
     * @param alpha The part of the last step to draw, from 0 to 1.
     * @return The distance, in meters.
     */
    double getY(double alpha)
    {
        return Values.lerp(lastY, y, alpha);
    }
}
