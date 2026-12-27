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
import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * A dolphin of a pod: most of the time under water, where nothing shows it, then its fin for a moment, or its back that
 * arcs over the water. It never shows close to the player.
 */
public final class LifeDolphin
{
    /** Frame of the surface where the tail comes down. */
    static final int SPLASH = 5;
    /** Half of the way it goes inside its cells when it surfaces, in meters. */
    private static final double INSIDE = 28.0 / 2.0 / Tuning.VIEW_SCALE;
    /** Shortest time under water, in seconds. */
    private static final double DOWN_MIN = 1.2;
    /** Longest time under water, in seconds. */
    private static final double DOWN_MAX = 4.5;
    /** Shortest time of the fin, in seconds. */
    private static final double FIN_MIN = 1.8;
    /** Longest time of the fin, in seconds. */
    private static final double FIN_MAX = 3.6;
    /** Chance to show the fin rather than the back. */
    private static final double FIN_CHANCE = 0.5;
    /** Time for the fin to come out or to go down, in seconds. */
    private static final double FADE = 0.4;
    /** Distance over the one kept from the player from which it goes down, in meters. */
    private static final double EARLY = 35.0;
    /** Largest move away from the shore or toward it, in meters per second. */
    private static final double DRIFT = 9.0;

    /** The body. */
    private final LifeBody body = new LifeBody();
    /** The animation at the surface. */
    private final Animation[] surface;
    /** The animation of the fin. */
    private final Animation[] fin;
    /** What it does. */
    private Dive dive = Dive.DOWN;
    /** Time left to what it does, in seconds. */
    private double left;
    /** Time since it does it, in seconds. */
    private double since;
    /** The way along the shore: 1 to the right, -1 to the left. */
    private double side = 1.0;
    /** Its place in the pod across the shore, in meters. */
    private double across;
    /** The number of times its tail has come down. */
    private int splashes;

    /**
     * Create a dolphin under water.
     * 
     * @param sheets The animations.
     */
    LifeDolphin(LifeSheets sheets)
    {
        super();
        surface = sheets.findSurface();
        fin = sheets.findFin();
    }

    /**
     * Come with a pod, under water.
     * 
     * @param random The stream of the pod.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline of the pod, in meters.
     * @param way The way along the shore: 1 to the right, -1 to the left.
     * @param beside Its place in the pod across the shore, in meters.
     */
    void enter(RandomSource random, double x, double y, double way, double beside)
    {
        side = way;
        across = beside;
        body.place(x, y + across);
        body.face(side > 0.0 ? 0.0 : Facing.LEFT.getAngle());
        sink(random);
    }

    /**
     * Go under water for a while.
     * 
     * @param random The stream of the pod.
     */
    private void sink(RandomSource random)
    {
        dive = Dive.DOWN;
        since = 0.0;
        left = Values.lerp(DOWN_MIN, DOWN_MAX, random.nextDouble());
    }

    /**
     * Show the fin, or come up to breathe.
     * 
     * @param random The stream of the pod.
     */
    private void rise(RandomSource random)
    {
        since = 0.0;
        if (random.nextDouble() < FIN_CHANCE)
        {
            dive = Dive.FIN;
            left = Values.lerp(FIN_MIN, FIN_MAX, random.nextDouble());
            body.play(fin);
        }
        else
        {
            // the body goes on inside the cells, the sprite stays
            dive = Dive.SURFACE;
            body.place(body.getX() + side * INSIDE, body.getY());
            body.play(surface);
        }
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param random The stream of the pod.
     * @param lane The distance from the shoreline of the pod there, in meters.
     * @param away The distance to the player, in meters.
     */
    void update(double stepSeconds, RandomSource random, double lane, double away)
    {
        body.capture();
        since += stepSeconds;
        left -= stepSeconds;
        if (dive == Dive.SURFACE)
        {
            breathe(stepSeconds, random);
        }
        else
        {
            final double drift = Curve.clamp(lane + across - body.getY(), -DRIFT * stepSeconds, DRIFT * stepSeconds);
            body.moveTo(body.getX() + side * LifeTuning.DOLPHIN_SPEED * stepSeconds, body.getY() + drift);
            swim(stepSeconds, random, away < LifeTuning.DOLPHIN_AWAY + EARLY);
        }
    }

    /**
     * Go on under water, or with the fin out of it, for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param random The stream of the pod.
     * @param close <code>true</code> if the player is close, to go down and stay there.
     */
    private void swim(double stepSeconds, RandomSource random, boolean close)
    {
        if (dive == Dive.FIN)
        {
            body.animate(stepSeconds);
            left = close ? Math.min(left, FADE) : left;
            if (left <= 0.0)
            {
                sink(random);
            }
        }
        else if (left <= 0.0 && !close)
        {
            rise(random);
        }
    }

    /**
     * Go on at the surface for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param random The stream of the pod.
     */
    private void breathe(double stepSeconds, RandomSource random)
    {
        final int before = body.getIndex();
        body.animate(stepSeconds);
        if (before < SPLASH && body.getIndex() >= SPLASH)
        {
            splashes++;
        }
        if (body.isOver())
        {
            body.place(body.getX() + side * INSIDE, body.getY());
            sink(random);
        }
    }

    /**
     * Get how much of it shows.
     * 
     * @return The part, from 0 under water to 1.
     */
    double getShown()
    {
        return switch (dive)
        {
            case DOWN -> 0.0;
            case FIN -> Curve.clamp(Math.min(since, left) / FADE, 0.0, 1.0);
            case SURFACE -> 1.0;
        };
    }

    /**
     * Get the number of times its tail has come down on the water.
     * 
     * @return The number, only growing.
     */
    public int getSplashes()
    {
        return splashes;
    }

    /**
     * Get its body.
     * 
     * @return The place and the frame, to read only.
     */
    public LifeBody getBody()
    {
        return body;
    }

    /**
     * What a dolphin does.
     */
    private enum Dive
    {
        /** Under water. */
        DOWN,
        /** Its fin out of the water. */
        FIN,
        /** Up to breathe. */
        SURFACE;
    }
}
