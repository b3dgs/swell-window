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
import com.b3dgs.swellwindow.common.Randomness;

/**
 * A group of gulls on the wet sand. When the player comes close to one of them they all fly, one after another, on the
 * same way.
 */
public final class LifeFlock
{
    /** Part of the room of a gull it may be away from its place in the row. */
    private static final double LOOSE = 0.15;
    /** Distance under which two gulls in the air go away from each other, in meters. */
    private static final double CLOSE = 14.0;
    /** Speed at which they do, in meters per second. */
    private static final double PUSH = 7.0;

    /** The gulls, those of the group first. */
    private final LifeGull[] gulls = new LifeGull[LifeTuning.GULL_MAX];
    /** The way it flies. */
    private final LifeRoute route = new LifeRoute();
    /** The stream of the group. */
    private RandomSource random;
    /** The number of gulls. */
    private int size;
    /** The place alongshore of the group on the sand, in meters. */
    private double center;
    /** The number of times it has flown away. */
    private int flights;

    /**
     * Create a group without gulls.
     * 
     * @param sheets The animations.
     */
    LifeFlock(LifeSheets sheets)
    {
        super();
        for (int gull = 0; gull < gulls.length; gull++)
        {
            gulls[gull] = new LifeGull(sheets);
        }
    }

    /**
     * Come on the sand.
     * 
     * @param stream The stream, kept.
     * @param place The place alongshore, in meters.
     * @param count The number of gulls.
     * @param shoreline The edge of the water.
     */
    void enter(RandomSource stream, double place, int count, LifeShoreline shoreline)
    {
        random = stream;
        center = place;
        size = count;
        for (int gull = 0; gull < size; gull++)
        {
            final double row = gull - (size - 1) / 2.0 + LOOSE * Randomness.even(random);
            // one closer to the water, the next one farther, so that none is on another one
            gulls[gull].enter(random, center, row * LifeTuning.GULL_ROOM, gull % 2 == 0, shoreline);
        }
    }

    /**
     * Leave the beach at once.
     */
    void leave()
    {
        size = 0;
        for (final LifeGull gull : gulls)
        {
            gull.leave();
        }
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param shoreline The edge of the water.
     * @param playerX The place alongshore of the player, in meters.
     * @param playerY The distance from the shoreline of the player, in meters.
     */
    void update(double stepSeconds, LifeShoreline shoreline, double playerX, double playerY)
    {
        scare(shoreline, playerX, playerY, LifeTuning.GULL_FLEE);
        for (int gull = 0; gull < size; gull++)
        {
            gulls[gull].update(stepSeconds, shoreline, route);
        }
        for (int gull = 1; gull < size; gull++)
        {
            keepApart(gull, PUSH * stepSeconds);
        }
    }

    /**
     * Move a gull in the air away from those before it, so that none is drawn on another one.
     * 
     * @param rank The rank of the gull.
     * @param push The way of each of the two, in meters.
     */
    private void keepApart(int rank, double push)
    {
        final LifeGull gull = gulls[rank];
        for (int other = 0; other < rank; other++)
        {
            if (gull.getMove().isInAir()
                && gulls[other].getMove().isInAir()
                && gull.getBody().getDistance(gulls[other].getBody().getX(), gulls[other].getBody().getY()) < CLOSE)
            {
                gull.getBody().leave(gulls[other].getBody(), push);
            }
        }
    }

    /**
     * Fly away from somebody that is too close.
     * 
     * @param shoreline The edge of the water.
     * @param x The place alongshore of who it is, in meters.
     * @param y The distance from the shoreline of who it is, in meters.
     * @param way The way under which one is too close, in meters.
     */
    void scare(LifeShoreline shoreline, double x, double y, double way)
    {
        if (isDisturbed(x, y, way))
        {
            flyAway(shoreline, x);
        }
    }

    /**
     * Check if somebody is too close to a gull that has not seen it.
     * 
     * @param playerX The place alongshore of who it is, in meters.
     * @param playerY The distance from the shoreline of who it is, in meters.
     * @param way The way under which one is too close, in meters.
     * @return <code>true</code> if so.
     */
    boolean isDisturbed(double playerX, double playerY, double way)
    {
        boolean disturbed = false;
        for (int gull = 0; gull < size && !disturbed; gull++)
        {
            disturbed = gulls[gull].isCalm()
                        && gulls[gull].getBody().getDistance(playerX, playerY) < way;
        }
        return disturbed;
    }

    /**
     * Fly away from the player, along the beach.
     * 
     * @param shoreline The edge of the water.
     * @param playerX The place alongshore of the player, in meters.
     */
    private void flyAway(LifeShoreline shoreline, double playerX)
    {
        flights++;
        route.draw(random, center, center < playerX ? -1.0 : 1.0, shoreline);
        center = route.getEnd();
        for (int gull = 0; gull < size; gull++)
        {
            gulls[gull].turnAway();
            gulls[gull].scare(LifeTuning.GULL_DELAY * random.nextDouble());
        }
    }

    /**
     * Get the number of times it has flown away.
     * 
     * @return The number, only growing.
     */
    public int getFlights()
    {
        return flights;
    }

    /**
     * Get the number of gulls.
     * 
     * @return The number, those that have left the beach included.
     */
    public int getSize()
    {
        return size;
    }

    /**
     * Get a gull.
     * 
     * @param rank The rank, from 0.
     * @return The gull, to read only.
     */
    public LifeGull getGull(int rank)
    {
        return gulls[rank];
    }
}
