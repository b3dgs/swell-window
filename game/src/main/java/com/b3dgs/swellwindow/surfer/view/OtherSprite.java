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

import com.b3dgs.lionengine.graphics.Animator;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.crowd.Regular;
import com.b3dgs.swellwindow.others.Other;
import com.b3dgs.swellwindow.others.OtherRide;
import com.b3dgs.swellwindow.others.OtherState;
import com.b3dgs.swellwindow.paddle.PaddleWaves;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.waves.Ripple;
import com.b3dgs.swellwindow.waves.RippleTuning;

/**
 * Draws another surfer from above, with the pictures of the player in its own colors.
 */
final class OtherSprite implements AutoCloseable
{
    /** Height on the face from which the surfer turns at the lip. */
    private static final double LIP = 0.93;

    /** The surfer. */
    private final Other other;
    /** The cells of a surfer that rides or sits. */
    private final SpriteSheet stances;
    /** The surfer that rides or sits. */
    private final SurferLayers riding;
    /** The surfer that walks, paddles or dives. */
    private final SurferLayers moving;
    /** The cell of it. */
    private final SurferFrames frames;
    /** What plays the stances. */
    private final Animator animator = new Animator();
    /** What it leaves on the water. */
    private final RideWake wake = new RideWake();
    /** The water under it. */
    private final Ripple ripple = new Ripple();
    /** How high the water lifts it, in meters. */
    private double lift;
    /** The same before the last step, in meters. */
    private double lastLift;
    /** How far the water holds it from its place toward the ocean, in meters. */
    private double sway;
    /** The same before the last step, in meters. */
    private double lastSway;
    /** The stance shown, <code>null</code> for a surfer that walks, paddles or dives. */
    private RideStance stance;
    /** The time since then, in seconds. */
    private double stanceTime;
    /** The direction shown. */
    private Facing facing;
    /** Time left before the next turn of it, in seconds. */
    private double turning;

    /**
     * Create a sprite.
     * 
     * @param resources The game resources.
     * @param images The images of the game.
     * @param surfers The cells of a surfer that walks, paddles or dives.
     * @param stances The cells of a surfer that rides or sits.
     * @param other The surfer.
     */
    OtherSprite(Resources resources, ImageCache images, SpriteSheet surfers, SpriteSheet stances, Other other)
    {
        super();
        this.other = other;
        this.stances = stances;
        facing = other.getFacing();
        frames = new SurferFrames(surfers, facing);
        moving = SurferLayers.of(resources, surfers, images, SurferSprite.PATH);
        riding = SurferLayers.of(resources, stances, images, RidePainter.PATH);
        final BoardLook board = getBoard(other.getRegular());
        moving.setLook(board, other.getRegular().suit());
        riding.setLook(board, other.getRegular().suit());
    }

    /**
     * Get the look of the board of a surfer.
     * 
     * @param regular The surfer.
     * @return The look.
     */
    static BoardLook getBoard(Regular regular)
    {
        return new BoardLook(regular.board(), regular.material(), regular.color());
    }

    /**
     * Follow the surfer for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        turn(stepSeconds);
        stanceTime += stepSeconds;
        final SurferState look = other.getLook();
        frames.update(stepSeconds, look, facing, 0.0, 1.0, true);
        moving.setFrame(frames.getCell());
        final RideStance next = getStance();
        if (next != null)
        {
            if (next == stance)
            {
                animator.replace(stances.getAnimation(next.getName(facing)));
                animator.update(stepSeconds);
            }
            else
            {
                animator.play(stances.getAnimation(next.getName(facing)));
            }
            riding.setFrame(animator.getFrame());
        }
        stanceTime = next == stance ? stanceTime : 0.0;
        stance = next;
        final double speed = other.getRide()
                                  .map(ride -> Double.valueOf(ride.getGroundSpeed()))
                                  .orElse(0.0)
                                  .doubleValue();
        wake.update(stepSeconds,
                    new RideWake.Foot(other.getX(), other.getY(), speed),
                    facing,
                    look == SurferState.RIDING ? stance : null);
    }

    /**
     * Follow the water under the board: an unbroken wave lifts it and moves it a little, as it does with the player.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param waves The waves.
     */
    void lift(double stepSeconds, PaddleWaves waves)
    {
        lastLift = lift;
        lastSway = sway;
        if (other.getLook().isAfloat())
        {
            waves.look(ripple, other.getX(), other.getY());
        }
        else
        {
            ripple.rest();
        }
        final double most = RippleTuning.SPEED * stepSeconds;
        lift += Curve.clamp(ripple.getLift() - lift, -most, most);
        sway += Curve.clamp(ripple.getSway() - sway, -most, most);
    }

    /**
     * Get how high the water lifts it.
     * 
     * @param alpha The position between the last two steps, from 0 to 1.
     * @return The height, in meters.
     */
    double getLift(double alpha)
    {
        return Curve.mix(lastLift, lift, alpha);
    }

    /**
     * Get how far the water holds it from its place.
     * 
     * @param alpha The position between the last two steps, from 0 to 1.
     * @return The way toward the ocean, in meters.
     */
    double getSway(double alpha)
    {
        return Curve.mix(lastSway, sway, alpha);
    }

    /**
     * Turn toward the direction of the surfer, by the directions between both.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    private void turn(double stepSeconds)
    {
        turning = Math.max(0.0, turning - stepSeconds);
        if (facing != other.getFacing() && turning <= 0.0)
        {
            facing = facing.turn(other.getFacing());
            turning = Tuning.VIEW_TURN_SECONDS;
        }
    }

    /**
     * Get the stance to show.
     * 
     * @return The stance, <code>null</code> for a surfer that walks, paddles or dives.
     */
    private RideStance getStance()
    {
        final Optional<OtherRide> ride = other.getRide();
        return switch (other.getState())
        {
            case WAITING -> RideStance.SIT;
            case RIDING -> ride.map(this::getStance).orElse(null);
            case FALLEN -> other.getTime() < RidePose.FALL_SECONDS ? RideStance.FALL : null;
            default -> null;
        };
    }

    /**
     * Get the stance of a ride: a stance lasts some time, so that it is seen.
     * 
     * @param ride The ride.
     * @return The stance.
     */
    private RideStance getStance(OtherRide ride)
    {
        final PeelSide side = ride.getWay() > 0.0 ? PeelSide.LEFT : PeelSide.RIGHT;
        final RideStance next;
        if (ride.getUp() < RidePose.POPUP_SECONDS)
        {
            next = RideStance.POPUP;
        }
        else if (ride.getHeight() > LIP)
        {
            next = RideStance.TOP;
        }
        else if (Math.abs(ride.getClimb()) < RideTuning.VIEW_LEAN_CLIMB)
        {
            next = RideStance.RIDE;
        }
        else
        {
            next = ride.getClimb() < 0.0 ? RideStance.LOW : RideStance.lean(side, true);
        }
        return stance == null || stanceTime >= RideTuning.VIEW_STANCE_SECONDS ? next : stance;
    }

    /**
     * Check if the surfer is under the waves.
     * 
     * @return <code>true</code> if so.
     */
    boolean isUnder()
    {
        return other.getLook() == SurferState.DIVING && frames.isUnder();
    }

    /**
     * Get the surfer.
     * 
     * @return The surfer.
     */
    Other getOther()
    {
        return other;
    }

    /**
     * Get what it leaves on the water.
     * 
     * @return The wake.
     */
    RideWake getWake()
    {
        return wake;
    }

    /**
     * Check if the surfer stands or sits on its board, or is thrown off it.
     * 
     * @return <code>true</code> if so, <code>false</code> for one that walks, paddles, dives or is rolled.
     */
    boolean isUpright()
    {
        return stance != null;
    }

    /**
     * Draw the surfer.
     * 
     * @param commands The buffer of the frame.
     * @param x The column, in pixels of the world.
     * @param y The row, in pixels of the world.
     */
    void render(CommandBuffer commands, double x, double y)
    {
        final SurferLayers shown = isUpright() ? riding : moving;
        if (other.getState() == OtherState.FALLEN && !isUpright())
        {
            shown.renderAlone(commands, x, y);
        }
        else
        {
            shown.render(commands, x, y);
        }
    }

    @Override
    public void close()
    {
        riding.close();
        moving.close();
    }
}
