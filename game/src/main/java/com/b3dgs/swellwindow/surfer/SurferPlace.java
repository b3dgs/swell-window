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

import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.paddle.PaddleWaves;
import com.b3dgs.swellwindow.solid.Solid;
import com.b3dgs.swellwindow.solid.SolidKind;
import com.b3dgs.swellwindow.solid.SolidTuning;
import com.b3dgs.swellwindow.solid.SolidWalk;
import com.b3dgs.swellwindow.solid.Solids;
import com.b3dgs.swellwindow.waves.Ripple;
import com.b3dgs.swellwindow.waves.RippleTuning;

/**
 * What changes the place of the player beside its own moves: what stands in its way, who pushes it a little, and the
 * water of the unbroken waves that pass under its board. The last two bring it back where it was.
 */
public final class SurferPlace
{
    /** The room it takes. */
    private final Solid room = Solid.disc(SolidKind.PERSON, 0.0, 0.0, SolidTuning.SURFER);
    /** Its way among what stands there. */
    private final SolidWalk walk = new SolidWalk(SolidTuning.SURFER);
    /** The water of the unbroken waves. */
    private final Ripple ripple = new Ripple();
    /** What stands in its way. */
    private Solids solids = new Solids();
    /** How far it was already pushed alongshore, in meters. */
    private double pushedX;
    /** How far it was already pushed across the shore, in meters. */
    private double pushedY;
    /** Way alongshore to the free place it starts from, in meters. */
    private double startX;
    /** Way across the shore to the free place it starts from, in meters. */
    private double startY;
    /** Where a step starts from alongshore, in meters. */
    private double fromX;
    /** Where a step starts from across the shore, in meters. */
    private double fromY;
    /** How far the water holds it from its place toward the ocean, in meters. */
    private double sway;
    /** How high the water lifts it, in meters. */
    private double lift;

    /**
     * Create the place of a player with nothing around it.
     */
    SurferPlace()
    {
        super();
    }

    /**
     * Take what stands on the coast. A player that would start in one of the things starts beside it.
     * 
     * @param newSolids What stands there, followed as it changes.
     * @param x The place alongshore of the player, in meters.
     * @param y Its distance from the shoreline, in meters.
     */
    public void enter(Solids newSolids, double x, double y)
    {
        solids = newSolids;
        walk.start(solids, x, y);
        startX = walk.getX() - x;
        startY = walk.getY() - y;
    }

    /**
     * Start a step from where it is once pushed.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param x The place alongshore at the end of the last step, in meters.
     * @param y The distance from the shoreline then, in meters.
     */
    private void push(double stepSeconds, double x, double y)
    {
        room.update(stepSeconds);
        fromX = x + startX + (room.getGiveX(1.0) - pushedX);
        fromY = y + startY + (room.getGiveY(1.0) - pushedY);
        startX = 0.0;
        startY = 0.0;
        pushedX = room.getGiveX(1.0);
        pushedY = room.getGiveY(1.0);
    }

    /**
     * Go for a step as it asks, along what it touches and round it.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @param along The speed alongshore, in meters per second.
     * @param out The speed toward the ocean, in meters per second.
     */
    void go(double stepSeconds, double x, double y, double along, double out)
    {
        push(stepSeconds, x, y);
        walk.go(stepSeconds,
                solids,
                room,
                new SolidWalk.Move(fromX, fromY, fromX + along * stepSeconds, fromY + out * stepSeconds));
        stay();
    }

    /**
     * Go for a step as a wave leads it: only the things stop it.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @param along The speed alongshore, in meters per second.
     * @param out The speed toward the ocean, in meters per second.
     */
    void follow(double stepSeconds, double x, double y, double along, double out)
    {
        room.settle();
        pushedX = 0.0;
        pushedY = 0.0;
        fromX = x;
        fromY = y;
        walk.follow(solids,
                    new SolidWalk.Move(fromX, fromY, fromX + along * stepSeconds, fromY + out * stepSeconds));
        stay();
    }

    /**
     * Take the place of the end of a step. Who moves does not come back to where it was pushed from.
     */
    private void stay()
    {
        if (Double.compare(walk.getX(), fromX) != 0 || Double.compare(walk.getY(), fromY) != 0)
        {
            room.settle();
            pushedX = 0.0;
            pushedY = 0.0;
        }
        room.place(walk.getX() - pushedX, walk.getY() - pushedY);
    }

    /**
     * Follow the water under the board for a step: it is lifted by an unbroken wave and moved a little by it, then is
     * back at its place. A broken wave does nothing here, it has its own rules. The place itself is the one of the
     * water at rest, that the moves, the lineup and the timed presses read: a swell never moves the spot held.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param waves The waves.
     * @param state What the player does.
     */
    void drift(double stepSeconds, PaddleWaves waves, SurferState state)
    {
        final boolean afloat = state.isAfloat();
        if (afloat || state == SurferState.CHASING)
        {
            waves.look(ripple, walk.getX(), walk.getY());
        }
        else
        {
            ripple.rest();
        }
        final double most = RippleTuning.SPEED * stepSeconds;
        lift += Curve.clamp(ripple.getLift() - lift, -most, most);
        // the wave paddled for leads the board to its own place
        sway += Curve.clamp((afloat ? ripple.getSway() : 0.0) - sway, -most, most);
        room.take(afloat ? SolidTuning.AFLOAT : SolidTuning.SURFER);
    }

    /**
     * Check if it walks straight into the wall of the sea front, that ends the beach there as the dune does elsewhere.
     * 
     * @return <code>true</code> if so in the last step.
     */
    public boolean isAtWall()
    {
        return walk.isStoppedBy(SolidKind.WALL);
    }

    /**
     * Check if a place is taken by what it touches: it cannot come closer to it.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @return <code>true</code> if so.
     */
    public boolean isTaken(double x, double y)
    {
        return walk.isTaken(x, y);
    }

    /**
     * Get where the step started from alongshore, once pushed.
     * 
     * @return The place, in meters.
     */
    double getFromX()
    {
        return fromX;
    }

    /**
     * Get where the step started from across the shore, once pushed.
     * 
     * @return The distance from the shoreline, in meters.
     */
    double getFromY()
    {
        return fromY;
    }

    /**
     * Get the place alongshore at the end of the step.
     * 
     * @return The place, in meters.
     */
    double getX()
    {
        return walk.getX();
    }

    /**
     * Get the distance from the shoreline at the end of the step.
     * 
     * @return The distance, in meters.
     */
    double getY()
    {
        return walk.getY();
    }

    /**
     * Get how high the water lifts the board.
     * 
     * @return The height, in meters, under 0 in a trough.
     */
    public double getLift()
    {
        return lift;
    }

    /**
     * Get how far the water holds the board from its place.
     * 
     * @return The way toward the ocean, in meters, under 0 toward the shore.
     */
    public double getSway()
    {
        return sway;
    }

    /**
     * Get the room the player takes, for those who go round it.
     * 
     * @return The room.
     */
    public Solid getRoom()
    {
        return room;
    }
}
