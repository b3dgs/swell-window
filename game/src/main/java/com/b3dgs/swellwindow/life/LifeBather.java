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

import java.util.List;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.Values;
import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.solid.Solid;
import com.b3dgs.swellwindow.solid.SolidKind;
import com.b3dgs.swellwindow.solid.SolidTuning;

/**
 * A bather: it comes by the planks to its place on the sand, lies there, sits or reads, goes to the water and back, and
 * leaves the same way. It stays on its side of the start of a session, and in the water close to the edge. It steps
 * aside for a surfer that comes, and nobody goes through it.
 */
final class LifeBather
{
    /** Way from the start of a session to the planks of the bathers, in meters. */
    static final double PLANKS = 240.0;
    /** Where one comes on the beach, in meters from the shoreline: the foot of the planks. */
    static final double ENTRY_Y = -60.0;
    /** Way from there in which one is seen little by little, in meters. */
    private static final double ENTRY_WAY = 6.0;
    /** Way alongshore from its place where one has the feet in the water, in meters. */
    private static final double EDGE_SIDE = 26.0;
    /** Way alongshore from a place of the water to the next one, in meters. */
    private static final double NEXT_SIDE = 12.0;
    /** A full turn, in degrees. */
    private static final double TURN = 360.0;

    /** Its place, its way and its animation. */
    private final LifeBody body = new LifeBody();
    /** The room it takes. */
    private final Solid room = Solid.disc(SolidKind.PERSON, 0.0, 0.0, SolidTuning.PERSON);
    /** Its group. */
    private final LifeFamily family;
    /** What it is and where its place is, never changed. */
    private final Kind kind;
    /** Its animations, by rank of {@link LifePose}. */
    private final Animation[][] poses;
    /** What it is about. */
    private LifeBatherState state = LifeBatherState.AWAY;
    /** What it is seen doing. */
    private LifePose pose = LifePose.WALK;
    /** If its place on the sand is taken, be it there, in the water or on its way back. */
    private boolean settled;
    /** The time left of what it is about, in seconds. */
    private double timer;
    /** The time left at its place in the water, in seconds. */
    private double still;
    /** The time left before it comes or leaves, in seconds, under 0 when it has not to. */
    private double wait = -1.0;
    /** Where it goes in the water, alongshore, in meters. */
    private double bathX;
    /** The way there from the edge of the water, in meters. */
    private double bathWay;
    /** The place of its towel, in meters from the shoreline. */
    private double towelY;
    /** How much of its towel is shown, from 0 to 1. */
    private double towel;

    /**
     * Create a bather that is away.
     * 
     * @param family Its group.
     * @param kind What it is.
     * @param poses Its animations, by rank of {@link LifePose}.
     */
    LifeBather(LifeFamily family, Kind kind, Animation[][] poses)
    {
        super();
        this.family = family;
        this.kind = kind;
        this.poses = poses;
        body.play(poses[pose.ordinal()]);
    }

    /**
     * Start a slot out of the beach.
     */
    void enterAway()
    {
        state = LifeBatherState.AWAY;
        settled = false;
        wait = -1.0;
        towel = 0.0;
        towelY = getSeatY();
    }

    /**
     * Start a slot on the beach, as if it had been there for a while.
     * 
     * @param random The stream of the slot.
     * @param tide The water.
     */
    void enterThere(RandomSource random, LifeTide tide)
    {
        enterAway();
        towel = 1.0;
        family.lay();
        body.place(getSeatX(), getSeatY());
        rest(random);
        if (random.nextDouble() < (kind.child() ? LifePeopleTuning.START_CHILD : LifePeopleTuning.START_ADULT))
        {
            bathe(random, tide);
            body.place(bathX, tide.getWater(bathX) + bathWay);
            body.face(TURN * random.nextDouble());
            show(getWaterPose(true));
        }
        timer *= random.nextDouble();
        body.animate(random.nextDouble());
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param asked If the hour has it on the beach.
     * @param random The stream of the slot.
     * @param tide The water.
     */
    void update(double stepSeconds, boolean asked, RandomSource random, LifeTide tide)
    {
        body.capture();
        decide(stepSeconds, asked && family.isOpen(), random);
        switch (state)
        {
            case RETURNING -> goHome(stepSeconds, random, tide);
            case RESTING -> stay(stepSeconds, random, tide);
            case BATHING -> swim(stepSeconds, random, tide);
            case LEAVING -> goOut(stepSeconds, tide);
            default -> towelY = getSeatY();
        }
        if (Double.compare(towelY, getSeatY()) != 0)
        {
            settled = false;
        }
        towel = LifeFamily.follow(towel, settled, stepSeconds);
        if (towel <= 0.0)
        {
            towelY = getSeatY();
        }
        if (isThere())
        {
            body.animate(stepSeconds);
        }
        if (settled)
        {
            family.count();
        }
        room.update(stepSeconds);
    }

    /**
     * Take its room on the beach: one that lies on its towel is in the room of its group.
     * 
     * @param people The room of the people, to add to.
     */
    void stand(List<Solid> people)
    {
        if (state == LifeBatherState.RESTING && !kind.child())
        {
            room.settle();
            family.lie();
        }
        else if (isThere())
        {
            room.place(body.getX(), body.getY());
            people.add(room);
        }
    }

    /**
     * Get the room it takes, pushed a little out of the way of a surfer.
     * 
     * @return The room.
     */
    Solid getRoom()
    {
        return room;
    }

    /**
     * Come or leave, some time after the hour asks for it, so that the bathers do not all move at once.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param asked If it has to be on the beach.
     * @param random The stream.
     */
    private void decide(double stepSeconds, boolean asked, RandomSource random)
    {
        final boolean stays = isThere() && state != LifeBatherState.LEAVING;
        if (stays == asked)
        {
            wait = -1.0;
        }
        else if (wait < 0.0)
        {
            wait = LifePeopleTuning.COME_DELAY * random.nextDouble();
        }
        else
        {
            wait = Math.max(0.0, wait - stepSeconds);
            if (wait <= 0.0)
            {
                wait = -1.0;
                turnRound();
            }
        }
    }

    /**
     * Come if it was away or on its way out, leave else.
     */
    private void turnRound()
    {
        switch (state)
        {
            case AWAY ->
            {
                body.place(getEntryX(), ENTRY_Y);
                state = LifeBatherState.RETURNING;
            }
            case LEAVING -> state = LifeBatherState.RETURNING;
            default ->
            {
                state = LifeBatherState.LEAVING;
                settled = false;
            }
        }
    }

    /**
     * Go to its place on the sand.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param random The stream.
     * @param tide The water.
     */
    private void goHome(double stepSeconds, RandomSource random, LifeTide tide)
    {
        if (move(getSeatX(), getSeatY(), stepSeconds, tide))
        {
            rest(random);
        }
    }

    /**
     * Go out of the beach.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param tide The water.
     */
    private void goOut(double stepSeconds, LifeTide tide)
    {
        if (move(getEntryX(), ENTRY_Y, stepSeconds, tide))
        {
            state = LifeBatherState.AWAY;
        }
    }

    /**
     * Stay on the sand until something else, or until the water comes.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param random The stream.
     * @param tide The water.
     */
    private void stay(double stepSeconds, RandomSource random, LifeTide tide)
    {
        timer -= stepSeconds;
        if (Double.compare(body.getY(), getSeatY()) != 0)
        {
            state = LifeBatherState.RETURNING;
        }
        else if (timer <= 0.0)
        {
            if (random.nextDouble() < (kind.child() ? LifePeopleTuning.BATHE_CHILD : LifePeopleTuning.BATHE_ADULT))
            {
                bathe(random, tide);
            }
            else
            {
                rest(random);
            }
        }
    }

    /**
     * Go from a place of the water to another one, then back.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param random The stream.
     * @param tide The water.
     */
    private void swim(double stepSeconds, RandomSource random, LifeTide tide)
    {
        timer -= stepSeconds;
        if (timer <= 0.0)
        {
            state = LifeBatherState.RETURNING;
        }
        else if (move(bathX, tide.getWater(bathX) + bathWay, stepSeconds, tide))
        {
            still -= stepSeconds;
            if (still <= 0.0)
            {
                drawPlace(random, bathX, NEXT_SIDE, tide);
            }
        }
        if (bathWay > tide.getFarthest())
        {
            drawPlace(random, bathX, NEXT_SIDE, tide);
        }
    }

    /**
     * Rest at its place, one way or another.
     * 
     * @param random The stream.
     */
    private void rest(RandomSource random)
    {
        state = LifeBatherState.RESTING;
        settled = true;
        timer = Values.lerp(LifePeopleTuning.REST_MIN, LifePeopleTuning.REST_MAX, random.nextDouble());
        show(kind.child() ? LifePose.DIG : LifePose.getTowel(random.nextInt(LifePose.countTowel())));
    }

    /**
     * Choose to go to the water.
     * 
     * @param random The stream.
     * @param tide The water.
     */
    private void bathe(RandomSource random, LifeTide tide)
    {
        state = LifeBatherState.BATHING;
        timer = Values.lerp(LifePeopleTuning.BATHE_MIN, LifePeopleTuning.BATHE_MAX, random.nextDouble());
        if (isSwimmer())
        {
            drawPlace(random, tide.getFlag(), LifePeopleTuning.SWIM_SIDE, tide);
        }
        else
        {
            drawPlace(random, getSeatX(), EDGE_SIDE, tide);
        }
    }

    /**
     * Draw a place in the water: between the edge and the farthest one for who swims, along the edge for the others.
     * 
     * @param random The stream.
     * @param around The place alongshore around which it is, in meters.
     * @param side The way on both sides of it, in meters.
     * @param tide The water.
     */
    private void drawPlace(RandomSource random, double around, double side, LifeTide tide)
    {
        still = LifePeopleTuning.STILL_MAX * random.nextDouble();
        final double x = around + side * Randomness.even(random);
        if (isSwimmer())
        {
            bathX = Curve.clamp(x,
                                tide.getFlag() - LifePeopleTuning.SWIM_SIDE,
                                tide.getFlag() + LifePeopleTuning.SWIM_SIDE);
            bathWay = Values.lerp(LifePeopleTuning.EDGE_MIN, tide.getFarthest(), random.nextDouble());
        }
        else
        {
            final double way = kind.side() * (x - kind.start());
            bathX = kind.start() + kind.side() * Math.max(LifePeopleTuning.START_CLEAR, way);
            bathWay = Values.lerp(LifePeopleTuning.EDGE_MIN, LifePeopleTuning.EDGE_MAX, random.nextDouble());
        }
    }

    /**
     * Go toward a place, as fast as where it is lets it.
     * 
     * @param toX The place alongshore, in meters.
     * @param toY The distance from the shoreline, in meters.
     * @param stepSeconds The duration of the step, in seconds.
     * @param tide The water.
     * @return <code>true</code> once there.
     */
    private boolean move(double toX, double toY, double stepSeconds, LifeTide tide)
    {
        final double way = body.getY() - tide.getWater(body.getX());
        final double most = getSpeed(way) * stepSeconds;
        final boolean there = body.getDistance(toX, toY) <= most;
        if (there)
        {
            body.moveTo(toX, toY);
        }
        else
        {
            body.aim(toX, toY);
            body.move(most);
        }
        if (way < 0.0)
        {
            show(LifePose.WALK);
        }
        else
        {
            show(getWaterPose(there || way < LifePeopleTuning.SWIM_MIN));
        }
        return there;
    }

    /**
     * Get how it is seen in the water.
     * 
     * @param standing If it stands there.
     * @return The pose.
     */
    private static LifePose getWaterPose(boolean standing)
    {
        return standing ? LifePose.WADE : LifePose.SWIM;
    }

    /**
     * Get how fast it goes.
     * 
     * @param way The way from the edge of the water to it, in meters, under 0 on the sand.
     * @return The speed, in meters per second.
     */
    private double getSpeed(double way)
    {
        final double speed;
        if (way < 0.0)
        {
            speed = kind.child() ? LifePeopleTuning.RUN : LifePeopleTuning.WALK;
        }
        else
        {
            speed = way < LifePeopleTuning.SWIM_MIN ? LifePeopleTuning.WADE : LifePeopleTuning.SWIM;
        }
        return speed;
    }

    /**
     * Be seen doing something.
     * 
     * @param now What.
     */
    private void show(LifePose now)
    {
        if (pose != now)
        {
            pose = now;
            body.play(poses[now.ordinal()]);
        }
    }

    /**
     * Get the place alongshore of its seat.
     * 
     * @return The place, in meters.
     */
    private double getSeatX()
    {
        return family.getX() + kind.right();
    }

    /**
     * Get the distance of its seat from the shoreline.
     * 
     * @return The distance, in meters.
     */
    private double getSeatY()
    {
        return family.getY() + kind.ahead();
    }

    /**
     * Get where it comes on the beach.
     * 
     * @return The place alongshore, in meters.
     */
    private double getEntryX()
    {
        return kind.start() + kind.side() * PLANKS;
    }

    /**
     * Check if it goes farther than the edge of the water: an adult on the side of the lifeguards.
     * 
     * @return <code>true</code> if so.
     */
    boolean isSwimmer()
    {
        return !kind.child() && kind.side() < 0.0;
    }

    /**
     * Check if it is on the beach or in the water.
     * 
     * @return <code>true</code> if so.
     */
    boolean isThere()
    {
        return state != LifeBatherState.AWAY;
    }

    /**
     * Get how much of it is seen.
     * 
     * @return The part, from 0 where one comes on the beach to 1.
     */
    double getShown()
    {
        return settled ? 1.0
                       : Curve.clamp(body.getDistance(getEntryX(), ENTRY_Y) / ENTRY_WAY, 0.0, 1.0);
    }

    /**
     * Get what it is about.
     * 
     * @return The state.
     */
    LifeBatherState getState()
    {
        return state;
    }

    /**
     * Get what it is seen doing.
     * 
     * @return The pose.
     */
    LifePose getPose()
    {
        return pose;
    }

    /**
     * Get its place and its animation.
     * 
     * @return The body, to read only.
     */
    LifeBody getBody()
    {
        return body;
    }

    /**
     * Get what it is.
     * 
     * @return The kind.
     */
    Kind getKind()
    {
        return kind;
    }

    /**
     * Get its group.
     * 
     * @return The group, to read only.
     */
    LifeFamily getFamily()
    {
        return family;
    }

    /**
     * Get the place alongshore of its towel.
     * 
     * @return The place, in meters.
     */
    double getTowelX()
    {
        return getSeatX();
    }

    /**
     * Get the distance of its towel from the shoreline.
     * 
     * @return The distance, in meters.
     */
    double getTowelY()
    {
        return towelY;
    }

    /**
     * Get how much of its towel is shown.
     * 
     * @return The part, from 0 to 1, 0 for a child.
     */
    double getTowelShown()
    {
        return kind.child() ? 0.0 : towel;
    }

    /**
     * What a bather is, and where its place is in its group.
     * 
     * @param child If it is a child.
     * @param right The way from the middle of the group to its place alongshore, in meters.
     * @param ahead The way from the middle of the group to its place toward the ocean, in meters.
     * @param start The place alongshore where a session starts, in meters.
     * @param side The side of that place it stays on, -1 or 1.
     * @param towel The cell of its towel.
     */
    record Kind(boolean child, double right, double ahead, double start, double side, int towel)
    {
        // Values only.
    }
}
