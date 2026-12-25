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
import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Randomness.Use;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * The birds high over the sea in a slot: none in some slots, or now and then a bird or a loose group that crosses the
 * view from side to side, straight or in a slow curve, and never stops. They start and end out of the wide view, so
 * that nothing appears in it.
 */
final class LifeBirds
{
    /** Half of the wide view alongshore, in meters. */
    private static final double HALF = Tuning.VIEW_WIDTH / 2.0 / Tuning.VIEW_SCALE;
    /** Distance from the edge of the view where the first bird of a group starts, in meters. */
    private static final double START = 20.0;
    /** Distance from the edge of the view where a bird is let go, in meters. */
    private static final double END = 90.0;
    /** Distance between two birds along their way, in meters. */
    private static final double ROOM = 11.0;
    /** Distance of a bird on the side of the one before, in meters. */
    private static final double SIDE = 9.0;
    /** Least distance from the edge of the water where they come from, in meters. */
    private static final double SEA_MIN = 70.0;
    /** Largest distance from the shoreline where they come from, in meters. */
    private static final double SEA_MAX = 225.0;
    /** Way beyond a player far out where they still come from, in meters: it sees them there too. */
    private static final double OVER = 40.0;
    /** Largest angle of the way with the shore at the start, in degrees. */
    private static final double SLANT = 18.0;

    /** The bodies. */
    private final LifeBody[] bodies = new LifeBody[LifeTuning.BIRD_MAX];
    /** The flight of each kind: the clear one, then the dark one. */
    private final Animation[][] flights;
    /** The number of birds that cross. */
    private int count;
    /** If they are of the dark kind. */
    private boolean dark;
    /** The turn of their way, in degrees per second. */
    private double turn;
    /** Time before the next ones, in seconds. */
    private double wait;
    /** If there are birds in the slot. */
    private boolean there;
    /** The stream of the slot. */
    private RandomSource random;

    /**
     * Create without birds.
     * 
     * @param sheets The animations.
     */
    LifeBirds(LifeSheets sheets)
    {
        super();
        flights = new Animation[][] {sheets.findFlight(false), sheets.findFlight(true)};
        for (int bird = 0; bird < bodies.length; bird++)
        {
            bodies[bird] = new LifeBody();
        }
    }

    /**
     * Take the birds of a slot.
     * 
     * @param seed The seed of the game.
     * @param slot The rank of the slot since day 0.
     */
    void enter(long seed, long slot)
    {
        random = Randomness.stream(seed, Use.LIFE_BIRDS, slot);
        there = random.nextDouble() < LifeTuning.BIRD_CHANCE;
        count = 0;
        wait = LifeTuning.BIRD_PAUSE_MIN * random.nextDouble();
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param shoreline The edge of the water.
     * @param viewX The place alongshore of the middle of the view, in meters.
     * @param playerY The distance of the player from the shoreline, in meters.
     */
    void update(double stepSeconds, LifeShoreline shoreline, double viewX, double playerY)
    {
        if (count > 0)
        {
            fly(stepSeconds, viewX);
        }
        else if (there)
        {
            wait -= stepSeconds;
            if (wait <= 0.0)
            {
                launch(shoreline, viewX, playerY);
                wait = Curve.mix(LifeTuning.BIRD_PAUSE_MIN, LifeTuning.BIRD_PAUSE_MAX, random.nextDouble());
            }
        }
    }

    /**
     * Send a bird or a group.
     * 
     * @param shoreline The edge of the water.
     * @param viewX The place alongshore of the middle of the view, in meters.
     * @param playerY The distance of the player from the shoreline, in meters.
     */
    private void launch(LifeShoreline shoreline, double viewX, double playerY)
    {
        final double way = random.nextBoolean() ? 1.0 : -1.0;
        dark = random.nextBoolean();
        final boolean alone = random.nextDouble() < LifeTuning.BIRD_ALONE;
        count = alone ? 1 : 2 + random.nextInt(bodies.length - 1);
        final double fromX = viewX - way * (HALF + START);
        final double low = shoreline.getWater(fromX) + SEA_MIN;
        final double place = random.nextDouble();
        final double fromY = Curve.mix(low, Math.max(low, Math.max(SEA_MAX, playerY + OVER)), place);
        // toward the middle of the sea
        final double slant = SLANT * random.nextDouble() * (place > 1.0 / 2.0 ? -way : way);
        final double heading = (way > 0.0 ? 0.0 : Facing.LEFT.getAngle()) + slant;
        turn = random.nextBoolean() ? LifeTuning.BIRD_TURN * Randomness.even(random) : 0.0;
        final Animation[] flight = flights[dark ? 1 : 0];
        for (int bird = 0; bird < count; bird++)
        {
            final double behind = bird * ROOM * (1.0 + Randomness.even(random) / 2.0);
            final double aside = SIDE * Randomness.even(random) + (bird % 2 == 0 ? bird : -bird) * SIDE / 2.0;
            final LifeBody body = bodies[bird];
            body.place(fromX - way * behind, fromY + aside);
            body.face(heading);
            body.play(flight);
            body.animate(random.nextDouble());
        }
    }

    /**
     * Go ahead for a step, and let the birds go once they all are out of the view.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param viewX The place alongshore of the middle of the view, in meters.
     */
    private void fly(double stepSeconds, double viewX)
    {
        boolean out = true;
        for (int bird = 0; bird < count; bird++)
        {
            final LifeBody body = bodies[bird];
            body.capture();
            body.turn(body.getHeading() + turn * stepSeconds, Math.abs(turn));
            body.move(LifeTuning.BIRD_SPEED * stepSeconds);
            body.animate(stepSeconds);
            out = out && Math.abs(body.getX() - viewX) > HALF + END;
        }
        if (out)
        {
            count = 0;
        }
    }

    /**
     * Get the number of birds that cross.
     * 
     * @return The number, 0 between two passages.
     */
    int getCount()
    {
        return count;
    }

    /**
     * Get a bird.
     * 
     * @param rank The rank, from 0.
     * @return The bird, to read only.
     */
    LifeBody getBird(int rank)
    {
        return bodies[rank];
    }

    /**
     * Check if the birds are of the dark kind.
     * 
     * @return <code>true</code> for cormorants, <code>false</code> for terns.
     */
    boolean isDark()
    {
        return dark;
    }

    /**
     * Check if some birds cross the sea in the slot.
     * 
     * @return <code>true</code> if so.
     */
    boolean isThere()
    {
        return there;
    }
}
