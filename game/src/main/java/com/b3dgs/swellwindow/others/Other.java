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

import java.util.List;
import java.util.Optional;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.crowd.Regular;
import com.b3dgs.swellwindow.solid.Solid;

/**
 * Another surfer in a session: one of the {@link Regular} of the coast, where it is and what it does.
 */
public final class Other
{
    /** Who it is. */
    private final Regular regular;
    /** Where it is. */
    private final OtherBody body;
    /** What it lets the others know. */
    private final OtherBubble bubble = new OtherBubble();
    /** What it does. */
    private OtherState state = OtherState.HEADING;
    /** The time since then, in seconds. */
    private double time;
    /** The time it stays, in seconds. */
    private double stay;
    /** Where it goes or waits, alongshore, in meters. */
    private double toX;
    /** Where it goes or waits, from the shoreline, in meters. */
    private double toY;
    /** The side of the peak it waits on: 1 to the positive x, -1 to the negative one. */
    private double way = 1.0;
    /** What it thinks of the wave that comes, <code>null</code> before any. */
    private OtherWish wish;
    /** The wave it takes, <code>null</code> without one. */
    private OtherRide ride;

    /**
     * Create a surfer.
     * 
     * @param regular Who it is.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @param stay The time it stays, in seconds.
     */
    Other(Regular regular, double x, double y, double stay)
    {
        super();
        this.regular = regular;
        this.stay = stay;
        body = new OtherBody(regular.skill(), x, y);
        toX = x;
        toY = y;
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param sea The sea.
     */
    void update(double stepSeconds, OtherSea sea)
    {
        body.capture();
        bubble.update(stepSeconds);
        time += stepSeconds;
        stay -= stepSeconds;
        switch (state)
        {
            case HEADING -> head(stepSeconds, sea);
            case WAITING -> waitFor();
            case CHASING, RIDING -> ride(stepSeconds, sea);
            default -> fall(stepSeconds);
        }
    }

    /**
     * Take its room among the surfers.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param surfers The room of the surfers, to add to.
     */
    void stand(double stepSeconds, List<Solid> surfers)
    {
        body.stand(stepSeconds, surfers, state != OtherState.CHASING && state != OtherState.RIDING);
    }

    /**
     * Go to its place.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param sea The sea.
     */
    private void head(double stepSeconds, OtherSea sea)
    {
        if (body.go(stepSeconds, sea, toX, toY) && !isLeaving())
        {
            enter(OtherState.WAITING);
        }
    }

    /**
     * Wait at its place, and go back to it once too far.
     */
    private void waitFor()
    {
        body.turn(Facing.UP);
        if (!body.isAt(toX, toY, OthersTuning.DRIFT))
        {
            enter(OtherState.HEADING);
        }
    }

    /**
     * Take a wave.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param sea The sea.
     */
    private void ride(double stepSeconds, OtherSea sea)
    {
        ride.update(stepSeconds);
        body.follow(ride);
        if (state == OtherState.CHASING && ride.getUp() > 0.0)
        {
            enter(OtherState.RIDING);
        }
        if (ride.isOver() || !sea.isFollowed(body.getX()))
        {
            enter(ride.getEnd() == OtherEnd.FALL ? OtherState.FALLEN : OtherState.HEADING);
            ride = null;
        }
    }

    /**
     * Be rolled by the foam.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    private void fall(double stepSeconds)
    {
        body.place(body.getX(), body.getY() - OthersTuning.FALL_SPEED * stepSeconds);
        if (time >= OthersTuning.FALL_SECONDS)
        {
            enter(OtherState.HEADING);
        }
    }

    /**
     * Change what it does.
     * 
     * @param next What it does now.
     */
    private void enter(OtherState next)
    {
        state = next;
        time = 0.0;
    }

    /**
     * Give it a place to go to.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     */
    void send(double x, double y)
    {
        toX = x;
        toY = y;
    }

    /**
     * Give it a side of the peak.
     * 
     * @param side The side: 1 to the positive x, -1 to the negative one.
     */
    void setWay(double side)
    {
        way = side;
    }

    /**
     * Get the side of the peak it waits on.
     * 
     * @return 1 to the positive x, -1 to the negative one.
     */
    double getWay()
    {
        return way;
    }

    /**
     * Take a wave.
     * 
     * @param drop Why it takes a wave that is not its own, <code>null</code> for its own.
     * @param random What draws its luck.
     */
    void take(DropReason drop, RandomSource random)
    {
        final OtherTake take = new OtherTake(wish.wave(), wish.way(), body.getX(), body.getX(), 0.0);
        ride = new OtherRide(take, body.getY(), drop, regular, random);
        enter(OtherState.CHASING);
    }

    /**
     * Make up its mind on a wave.
     * 
     * @param next What it thinks of it.
     */
    void setWish(OtherWish next)
    {
        wish = next;
    }

    /**
     * Get what it thinks of the wave that comes.
     * 
     * @return Its mind, empty before any wave.
     */
    Optional<OtherWish> getWish()
    {
        return Optional.ofNullable(wish);
    }

    /**
     * Send it home.
     */
    void leave()
    {
        stay = 0.0;
    }

    /**
     * Check if it goes home: it does so once it has no wave any more.
     * 
     * @return <code>true</code> if so.
     */
    boolean isLeaving()
    {
        return stay <= 0.0;
    }

    /**
     * Get the time it still stays.
     * 
     * @return The time, in seconds.
     */
    double getStay()
    {
        return stay;
    }

    /**
     * Check if it is back at the place it was sent to.
     * 
     * @return <code>true</code> if so.
     */
    boolean isThere()
    {
        return body.isAt(toX, toY, OthersTuning.THERE);
    }

    /**
     * Get the wave it is on as the others see it.
     * 
     * @return The wave, empty without one and once its ride has ended.
     */
    Optional<OtherTake> getTake()
    {
        return getRide().filter(OtherRide::isOn).map(OtherRide::getTake);
    }

    /**
     * Get who it is.
     * 
     * @return The surfer of the coast.
     */
    public Regular getRegular()
    {
        return regular;
    }

    /**
     * Get what it does.
     * 
     * @return The state.
     */
    public OtherState getState()
    {
        return state;
    }

    /**
     * Get the time since it does so.
     * 
     * @return The time, in seconds.
     */
    public double getTime()
    {
        return time;
    }

    /**
     * Get how it looks, in the words of the player: the same pictures draw both.
     * 
     * @return The state of a surfer that looks the same.
     */
    public SurferState getLook()
    {
        return switch (state)
        {
            case HEADING -> getMove();
            case WAITING -> SurferState.FLOATING;
            case CHASING -> SurferState.CHASING;
            case RIDING -> SurferState.RIDING;
            case FALLEN -> SurferState.TUMBLING;
        };
    }

    /**
     * Get how it looks on its way.
     * 
     * @return The state of a surfer that looks the same.
     */
    private SurferState getMove()
    {
        final SurferState move;
        if (body.isDry())
        {
            move = body.isMoving() ? SurferState.WALKING : SurferState.STANDING;
        }
        else
        {
            move = body.isDiving() ? SurferState.DIVING : SurferState.PADDLING;
        }
        return move;
    }

    /**
     * Get where it goes.
     * 
     * @return The direction.
     */
    public Facing getFacing()
    {
        return body.getFacing();
    }

    /**
     * Get the place alongshore.
     * 
     * @return The place, in meters.
     */
    public double getX()
    {
        return body.getX();
    }

    /**
     * Get the distance from the shoreline.
     * 
     * @return The distance, in meters.
     */
    public double getY()
    {
        return body.getY();
    }

    /**
     * Get the place alongshore between two steps.
     * 
     * @param alpha The position between the last two steps, from 0 to 1.
     * @return The place, in meters.
     */
    public double getX(double alpha)
    {
        return body.getX(alpha);
    }

    /**
     * Get the distance from the shoreline between two steps.
     * 
     * @param alpha The position between the last two steps, from 0 to 1.
     * @return The distance, in meters.
     */
    public double getY(double alpha)
    {
        return body.getY(alpha);
    }

    /**
     * Get the wave it takes.
     * 
     * @return The ride, from the first stroke, empty without one.
     */
    public Optional<OtherRide> getRide()
    {
        return Optional.ofNullable(ride);
    }

    /**
     * Get the bubble over it.
     * 
     * @return The bubble.
     */
    public OtherBubble getBubble()
    {
        return bubble;
    }
}
