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
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Randomness.Use;

/**
 * The gulls of a slot: none in some slots, or a few groups along the beach, one of them never far from its middle,
 * where a session starts.
 */
public final class LifeGulls
{
    /** Part of the distance between two groups they may be away from their places. */
    private static final double LOOSE = 0.2;

    /** The groups, those on the beach first. */
    private final LifeFlock[] flocks = new LifeFlock[LifeTuning.GULL_GROUPS];

    /**
     * Create without gulls.
     * 
     * @param sheets The animations.
     */
    LifeGulls(LifeSheets sheets)
    {
        super();
        for (int flock = 0; flock < flocks.length; flock++)
        {
            flocks[flock] = new LifeFlock(sheets);
        }
    }

    /**
     * Check if there are gulls in a slot.
     * 
     * @param random The stream of the slot, at its start.
     * @return <code>true</code> if so.
     */
    private static boolean isDrawn(RandomSource random)
    {
        return random.nextDouble() < LifeTuning.GULL_CHANCE;
    }

    /**
     * Take the gulls of a slot.
     * 
     * @param seed The seed of the game.
     * @param slot The rank of the slot since day 0.
     * @param shoreline The edge of the water.
     */
    void enter(long seed, long slot, LifeShoreline shoreline)
    {
        for (final LifeFlock flock : flocks)
        {
            flock.leave();
        }
        final RandomSource random = Randomness.stream(seed, Use.LIFE_GULLS, slot);
        if (isDrawn(random))
        {
            settle(random, shoreline);
        }
    }

    /**
     * Put the groups along the beach.
     * 
     * @param random The stream of the slot.
     * @param shoreline The edge of the water.
     */
    private void settle(RandomSource random, LifeShoreline shoreline)
    {
        final double side = random.nextBoolean() ? 1.0 : -1.0;
        final double first = shoreline.getLength() / 2.0
                             + side * Curve.mix(LifeTuning.GULL_NEAR, LifeTuning.GULL_FAR, random.nextDouble());
        final int count = 1 + random.nextInt(flocks.length);
        for (int flock = 0; flock < count; flock++)
        {
            // on one side then on the other, away from the first one
            final int away = (flock + 1) / 2;
            final double turn = flock % 2 == 0 ? side : -side;
            final double loose = flock == 0 ? 0.0 : LOOSE * Randomness.even(random);
            final int more = LifeTuning.GULL_MAX - LifeTuning.GULL_MIN;
            flocks[flock].enter(new RandomSource(random.nextLong()),
                                first + (turn * away + loose) * LifeTuning.GULL_APART,
                                LifeTuning.GULL_MIN + random.nextInt(more + 1),
                                shoreline);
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
        for (final LifeFlock flock : flocks)
        {
            flock.update(stepSeconds, shoreline, playerX, playerY);
        }
    }

    /**
     * Get the number of groups that can be there.
     * 
     * @return The number, those without gulls included.
     */
    public int getCount()
    {
        return flocks.length;
    }

    /**
     * Get a group.
     * 
     * @param rank The rank, from 0.
     * @return The group, to read only.
     */
    public LifeFlock getFlock(int rank)
    {
        return flocks[rank];
    }
}
