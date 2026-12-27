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

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.common.Randomness;

/**
 * A gull. On the wet sand it stands, walks a few steps, pecks, and keeps near the edge of the water as the tide moves
 * it, never in the water. Scared, it takes off after a moment of its own, climbs along the way of its group, its shadow
 * farther and farther from it, and comes down on the sand, or leaves the beach.
 */
public final class LifeGull
{
    /** Chance to walk after a rest. */
    private static final double WALKS = 0.45;
    /** Chance to walk or to peck after a rest. */
    private static final double MOVES = 0.75;
    /** Chance to peck again. */
    private static final double AGAIN = 0.55;
    /** Shortest rest, in seconds. */
    private static final double REST_MIN = 0.8;
    /** Longest rest, in seconds. */
    private static final double REST_MAX = 4.5;
    /** Shortest time with the wings beating or still, in seconds. */
    private static final double BEAT_MIN = 0.7;
    /** Longest time with the wings beating or still, in seconds. */
    private static final double BEAT_MAX = 2.0;
    /** Largest step alongshore from its place, in meters. */
    private static final double STEP = 2.0;
    /** Largest distance of its place in the air from the way of the group, in meters. */
    private static final double SPREAD = 14.0;
    /** Room kept in the range of the distances from the edge of the water, in meters. */
    private static final double ROOM = 2.0;
    /** Largest turn on the sand, in degrees. */
    private static final double LOOK = 100.0;
    /** Not scared. */
    private static final double CALM = -1.0;
    /** Distance of a place over the sea at which the next one is taken, in meters. */
    private static final double REACH = 30.0;
    /** Turn in the air, in degrees per second. */
    private static final double TURN = 170.0;
    /** Turn near the ground, in degrees per second. */
    private static final double TURN_LOW = 420.0;
    /** Distance of the end of the flight from which the wings are still, in meters. */
    private static final double DOWN = 45.0;
    /** Distance of the end of the flight from which the gull goes straight to it, in meters. */
    private static final double STRAIGHT = 14.0;
    /** Way toward the end of the flight for a height of one shadow, in meters. */
    private static final double SLOPE = 14.0;
    /** Gain of speed after the take-off, in meters per second each second. */
    private static final double PUSH = 70.0;

    /** The body. */
    private final LifeBody body = new LifeBody();
    /** The animations. */
    private final LifeSheets sheets;
    /** The stream of the group. */
    private RandomSource random;
    /** What it does. */
    private LifeMove move = LifeMove.GONE;
    /** Its place in the group, alongshore, in meters. */
    private double offset;
    /** Its place in the group across the shore when it flies, in meters. */
    private double across;
    /** Its place on the sand alongshore, in meters. */
    private double home;
    /** If it stays in the half of the range of distances from the water that is closer to it. */
    private boolean near;
    /** The distance from the edge of the water where it lands, in meters. */
    private double edge;
    /** Time left to what it does, in seconds. */
    private double left;
    /** Way left to walk, in meters. */
    private double way;
    /** Time left before it takes off, in seconds, {@link #CALM} if not scared. */
    private double scare = CALM;
    /** The rank of the place it flies to. */
    private int leg;
    /** Its speed in the air, in meters per second. */
    private double speed;
    /** Its height, in times the distance of its shadow just off the sand. */
    private double height;

    /**
     * Create a gull out of the beach.
     * 
     * @param sheets The animations.
     */
    LifeGull(LifeSheets sheets)
    {
        super();
        this.sheets = sheets;
        start(LifeMove.GONE);
    }

    /**
     * Come on the sand, already there for a while.
     * 
     * @param stream The stream of the group.
     * @param center The place alongshore of the group, in meters.
     * @param away The place in the group, alongshore, in meters.
     * @param close <code>true</code> to live closer to the water, <code>false</code> farther from it.
     * @param shoreline The edge of the water.
     */
    void enter(RandomSource stream, double center, double away, boolean close, LifeShoreline shoreline)
    {
        near = close;
        random = stream;
        offset = away;
        home = center + away;
        // two neighbors on each side of the way, so that they stay apart in the air too
        across = (near ? SPREAD : -SPREAD) * (1.0 + Randomness.even(random)) / 2.0 + (near ? ROOM : -ROOM);
        edge = drawEdge();
        scare = CALM;
        body.place(home, shoreline.getWater(home) - edge);
        body.face(LOOK * 2.0 * Randomness.even(random));
        rest();
        body.animate(left);
    }

    /**
     * Leave the beach at once.
     */
    void leave()
    {
        scare = CALM;
        start(LifeMove.GONE);
    }

    /**
     * Draw a distance from the edge of the water, in its half of the range.
     * 
     * @return The distance, in meters.
     */
    private double drawEdge()
    {
        final double middle = (LifeTuning.GULL_EDGE_MIN + LifeTuning.GULL_EDGE_MAX) / 2.0;
        final double low = near ? LifeTuning.GULL_EDGE_MIN : middle;
        final double high = near ? middle : LifeTuning.GULL_EDGE_MAX;
        return Values.lerp(low + ROOM, high - ROOM, random.nextDouble());
    }

    /**
     * Start to do something.
     * 
     * @param next The move.
     */
    private void start(LifeMove next)
    {
        move = next;
        body.play(sheets.getMove(next));
    }

    /**
     * Stand for a while.
     */
    private void rest()
    {
        left = Values.lerp(REST_MIN, REST_MAX, random.nextDouble());
        start(LifeMove.STAND);
    }

    /**
     * Take off a little later. Nothing if it is not on its feet or already scared.
     * 
     * @param delay The time to it, in seconds.
     */
    void scare(double delay)
    {
        if (isCalm())
        {
            scare = delay;
        }
    }

    /**
     * Take the new way of the group in the air.
     */
    void turnAway()
    {
        leg = Math.min(leg, 1);
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param shoreline The edge of the water.
     * @param route The way of the group.
     */
    void update(double stepSeconds, LifeShoreline shoreline, LifeRoute route)
    {
        body.capture();
        switch (move)
        {
            case STAND, WALK, PECK -> stay(stepSeconds, shoreline);
            case TAKE_OFF -> takeOff(stepSeconds, route);
            case FLY, GLIDE -> fly(stepSeconds, shoreline, route);
            case LAND -> land();
            default ->
            {
                // out of the beach
            }
        }
        body.animate(stepSeconds);
    }

    /**
     * Live on the sand for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param shoreline The edge of the water.
     */
    private void stay(double stepSeconds, LifeShoreline shoreline)
    {
        left -= stepSeconds;
        final double gap = shoreline.getWater(body.getX()) - body.getY();
        if (scare >= 0.0)
        {
            scare -= stepSeconds;
            if (scare < 0.0)
            {
                scare = CALM;
                leg = 0;
                speed = 0.0;
                height = 1.0;
                start(LifeMove.TAKE_OFF);
            }
        }
        else if (move == LifeMove.WALK)
        {
            walk(stepSeconds, gap);
        }
        else if (gap < LifeTuning.GULL_EDGE_MIN || gap > LifeTuning.GULL_EDGE_MAX)
        {
            // the tide has moved the edge of the water
            startWalk(shoreline, drawEdge());
        }
        else if (move == LifeMove.PECK)
        {
            peck();
        }
        else if (left <= 0.0)
        {
            choose(shoreline);
        }
    }

    /**
     * Peck again or stop, once the last one is over.
     */
    private void peck()
    {
        if (body.isOver())
        {
            if (random.nextDouble() < AGAIN)
            {
                start(LifeMove.PECK);
            }
            else
            {
                rest();
            }
        }
    }

    /**
     * Find something else to do.
     * 
     * @param shoreline The edge of the water.
     */
    private void choose(LifeShoreline shoreline)
    {
        final double part = random.nextDouble();
        if (part < WALKS)
        {
            startWalk(shoreline, drawEdge());
        }
        else if (part < MOVES)
        {
            start(LifeMove.PECK);
        }
        else
        {
            body.face(body.getHeading() + LOOK * Randomness.even(random));
            rest();
        }
    }

    /**
     * Walk to a place near its own.
     * 
     * @param shoreline The edge of the water.
     * @param gap The distance from it to go to, in meters.
     */
    private void startWalk(LifeShoreline shoreline, double gap)
    {
        final double toX = home + STEP * Randomness.even(random);
        final double toY = shoreline.getWater(toX) - gap;
        way = body.getDistance(toX, toY);
        body.face(body.getWay(toX, toY));
        start(LifeMove.WALK);
    }

    /**
     * Walk for a step, never into the water.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param gap The distance to the edge of the water, in meters.
     */
    private void walk(double stepSeconds, double gap)
    {
        final double distance = Math.min(way, LifeTuning.GULL_WALK * stepSeconds);
        final boolean down = body.getUp() > 0.0;
        if (way <= 0.0 || down && gap < LifeTuning.GULL_EDGE_MIN + distance)
        {
            rest();
        }
        else
        {
            body.move(distance);
            way -= distance;
        }
    }

    /**
     * Leave the sand for a step, toward the first place of the way.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param route The way.
     */
    private void takeOff(double stepSeconds, LifeRoute route)
    {
        speed += PUSH * stepSeconds;
        body.turn(body.getWay(route.getX(0) + offset, route.getY(0) + across), TURN_LOW * stepSeconds);
        body.move(speed * stepSeconds);
        if (body.isOver())
        {
            left = Values.lerp(BEAT_MIN, BEAT_MAX, random.nextDouble());
            start(LifeMove.FLY);
        }
    }

    /**
     * Fly for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param shoreline The edge of the water.
     * @param route The way.
     */
    private void fly(double stepSeconds, LifeShoreline shoreline, LifeRoute route)
    {
        final boolean landing = leg == LifeRoute.LEGS - 1 && !route.isLeaving();
        final double toX = route.getX(leg) + offset;
        final double toY = landing ? shoreline.getWater(toX) - edge : route.getY(leg) + across;
        final double distance = body.getDistance(toX, toY);
        if (landing)
        {
            descend(stepSeconds, toX, toY);
        }
        else
        {
            speed = Math.min(LifeTuning.GULL_SPEED, speed + PUSH * stepSeconds);
            height = Math.min(LifeTuning.GULL_HIGH, height + LifeTuning.GULL_CLIMB * stepSeconds);
            body.turn(body.getWay(toX, toY), TURN * stepSeconds);
            body.move(speed * stepSeconds);
            beat(stepSeconds, height < LifeTuning.GULL_HIGH);
            if (leg < LifeRoute.LEGS - 1 && distance < REACH)
            {
                leg++;
            }
            if (isOut(shoreline.getLength()))
            {
                start(LifeMove.GONE);
            }
        }
    }

    /**
     * Check if it is out of any view of the beach.
     * 
     * @param length The length of the beach, in meters.
     * @return <code>true</code> if so.
     */
    private boolean isOut(double length)
    {
        return body.getY() > LifeRoute.BEYOND
               || body.getX() < -LifeRoute.OUT
               || body.getX() > length + LifeRoute.OUT;
    }

    /**
     * Come down on the sand for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param toX The place alongshore where it lands, in meters.
     * @param toY The distance from the shoreline where it lands, in meters.
     */
    private void descend(double stepSeconds, double toX, double toY)
    {
        final double distance = body.getDistance(toX, toY);
        final double aim = Math.min(LifeTuning.GULL_SPEED, LifeTuning.GULL_LANDING + distance);
        speed = Math.min(aim, speed + PUSH * stepSeconds);
        height = Math.min(Math.min(LifeTuning.GULL_HIGH, height + LifeTuning.GULL_CLIMB * stepSeconds),
                          1.0 + distance / SLOPE);
        final double turn = distance < DOWN ? TURN_LOW : TURN;
        // close to the end no circle around it
        body.turn(body.getWay(toX, toY), distance < STRAIGHT ? TURN_LOW : turn * stepSeconds);
        final double step = speed * stepSeconds;
        if (step >= distance)
        {
            body.moveTo(toX, toY);
            home = toX;
            start(LifeMove.LAND);
        }
        else
        {
            body.move(step);
            if (distance < DOWN)
            {
                glide();
            }
            else
            {
                beat(stepSeconds, false);
            }
        }
    }

    /**
     * Hold the wings still.
     */
    private void glide()
    {
        if (move != LifeMove.GLIDE)
        {
            start(LifeMove.GLIDE);
        }
    }

    /**
     * Beat the wings, then hold them still, in turn.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param climbing <code>true</code> to beat them all the time.
     */
    private void beat(double stepSeconds, boolean climbing)
    {
        left -= stepSeconds;
        if (left <= 0.0)
        {
            left = Values.lerp(BEAT_MIN, BEAT_MAX, random.nextDouble());
            if (move == LifeMove.GLIDE)
            {
                start(LifeMove.FLY);
            }
            else if (!climbing)
            {
                start(LifeMove.GLIDE);
            }
        }
    }

    /**
     * Be on its feet once the landing is over.
     */
    private void land()
    {
        if (body.isOver())
        {
            edge = drawEdge();
            rest();
        }
    }

    /**
     * Check if it is on the sand and nothing has scared it.
     * 
     * @return <code>true</code> if so.
     */
    boolean isCalm()
    {
        return move.isOnFeet() && scare < 0.0;
    }

    /**
     * Check if it is on the beach, on the sand or in the air.
     * 
     * @return <code>true</code> if so, <code>false</code> once it has left.
     */
    public boolean isThere()
    {
        return move != LifeMove.GONE;
    }

    /**
     * Get what it does.
     * 
     * @return The move.
     */
    LifeMove getMove()
    {
        return move;
    }

    /**
     * Get its height.
     * 
     * @return The height, in times the distance of its shadow just off the sand: 1 from a take-off to a landing at
     *         least.
     */
    double getHeight()
    {
        return height;
    }

    /**
     * Get its body.
     * 
     * @return The place, the direction and the frame, to read only.
     */
    public LifeBody getBody()
    {
        return body;
    }
}
