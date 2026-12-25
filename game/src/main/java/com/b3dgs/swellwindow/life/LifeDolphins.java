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
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * The dolphins of a slot: none in most slots, or a small pod that goes along the shore beyond the break, out of the way
 * of the player, and comes again much later. When the waves break too far for the pod to be seen beyond them, it waits.
 */
public final class LifeDolphins
{
    /** Half of the wide view alongshore, in meters. */
    private static final double HALF = Tuning.VIEW_WIDTH / 2.0 / Tuning.VIEW_SCALE;
    /** Distance from the edge of the view where the pod starts, in meters. */
    private static final double START = 30.0;
    /** Distance from the edge of the view where the pod ends, in meters. */
    private static final double END = 110.0;
    /** Distance between two dolphins along the shore, in meters. */
    private static final double ROOM = 26.0;
    /** Part of that distance they may be away from their places. */
    private static final double LOOSE = 0.25;
    /** Largest distance of a dolphin beyond the lane of the pod, in meters. */
    private static final double ACROSS = 12.0;
    /** Distance alongshore from which the pod makes room for the player, as a part of the one it keeps. */
    private static final double WIDE = 3.0;
    /** Farthest lane from the shoreline, in meters. */
    private static final double OUTER = SeaTuning.SEA_OUT - 2.0 * ACROSS;
    /** Time before the sea is looked at again when the waves break too far, in seconds. */
    private static final double AGAIN = 15.0;

    /** The dolphins, those of the pod first. */
    private final LifeDolphin[] dolphins = new LifeDolphin[LifeTuning.DOLPHIN_MAX];
    /** The number of dolphins that swim along the shore. */
    private int count;
    /** Time before the next passage, in seconds. */
    private double wait;
    /** If there are dolphins in the slot. */
    private boolean there;
    /** The stream of the slot. */
    private RandomSource random;

    /**
     * Create without dolphins.
     * 
     * @param sheets The animations.
     */
    LifeDolphins(LifeSheets sheets)
    {
        super();
        for (int dolphin = 0; dolphin < dolphins.length; dolphin++)
        {
            dolphins[dolphin] = new LifeDolphin(sheets);
        }
    }

    /**
     * Take the dolphins of a slot.
     * 
     * @param seed The seed of the game.
     * @param slot The rank of the slot since day 0.
     */
    void enter(long seed, long slot)
    {
        random = Randomness.stream(seed, Use.LIFE_DOLPHINS, slot);
        there = random.nextDouble() < LifeTuning.DOLPHIN_CHANCE;
        count = 0;
        wait = LifeTuning.DOLPHIN_FIRST * random.nextDouble();
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param shoreline The break of the waves.
     * @param viewX The place alongshore of the middle of the view, in meters.
     * @param playerX The place alongshore of the player, in meters.
     * @param playerY The distance from the shoreline of the player, in meters.
     */
    void update(double stepSeconds, LifeShoreline shoreline, double viewX, double playerX, double playerY)
    {
        if (count > 0)
        {
            swim(stepSeconds, shoreline, viewX, playerX, playerY);
        }
        else if (there)
        {
            wait -= stepSeconds;
            if (wait <= 0.0)
            {
                come(shoreline, viewX);
            }
        }
    }

    /**
     * Get the distance from the shoreline where the pod swims, at least.
     * 
     * @param shoreline The break of the waves.
     * @param x The place alongshore, in meters.
     * @return The distance, in meters.
     */
    private static double getLane(LifeShoreline shoreline, double x)
    {
        return Math.max(LifeTuning.DOLPHIN_NEAR, shoreline.getBreak(x) + LifeTuning.DOLPHIN_GAP);
    }

    /**
     * Come from a side of the view, if the waves leave some room in it.
     * 
     * @param shoreline The break of the waves.
     * @param viewX The place alongshore of the middle of the view, in meters.
     */
    private void come(LifeShoreline shoreline, double viewX)
    {
        final double way = random.nextBoolean() ? 1.0 : -1.0;
        if (getLane(shoreline, viewX) > LifeTuning.DOLPHIN_FAR)
        {
            wait = AGAIN;
        }
        else
        {
            arrive(shoreline, viewX, way);
        }
    }

    /**
     * Enter the view from a side.
     * 
     * @param shoreline The break of the waves.
     * @param viewX The place alongshore of the middle of the view, in meters.
     * @param way The way along the shore, 1 toward the positive places or -1.
     */
    private void arrive(LifeShoreline shoreline, double viewX, double way)
    {
        final double x = viewX - way * (HALF + START);
        final double y = getLane(shoreline, x);
        count = 1 + random.nextInt(dolphins.length);
        for (int dolphin = 0; dolphin < count; dolphin++)
        {
            dolphins[dolphin].enter(random,
                                    x - way * dolphin * ROOM * (1.0 + LOOSE * Randomness.even(random)),
                                    y,
                                    way,
                                    ACROSS * random.nextDouble());
        }
        wait = Curve.mix(LifeTuning.DOLPHIN_PAUSE_MIN, LifeTuning.DOLPHIN_PAUSE_MAX, random.nextDouble());
    }

    /**
     * Go along the shore for a step, until the view is behind.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param shoreline The break of the waves.
     * @param viewX The place alongshore of the middle of the view, in meters.
     * @param playerX The place alongshore of the player, in meters.
     * @param playerY The distance from the shoreline of the player, in meters.
     */
    private void swim(double stepSeconds, LifeShoreline shoreline, double viewX, double playerX, double playerY)
    {
        boolean out = true;
        for (int rank = 0; rank < count; rank++)
        {
            final LifeDolphin dolphin = dolphins[rank];
            final double x = dolphin.getBody().getX();
            double lane = getLane(shoreline, x);
            if (Math.abs(x - playerX) < WIDE * LifeTuning.DOLPHIN_AWAY)
            {
                // never out of the sea drawn, however far the player goes
                final double away = Math.min(OUTER, playerY + 2.0 * LifeTuning.DOLPHIN_AWAY);
                lane = Math.max(lane, away);
            }
            dolphin.update(stepSeconds, random, lane, dolphin.getBody().getDistance(playerX, playerY));
            out = out && Math.abs(x - viewX) > HALF + END;
        }
        if (out)
        {
            count = 0;
        }
    }

    /**
     * Get the number of dolphins that swim along the shore.
     * 
     * @return The number, those under water included, 0 between two passages.
     */
    int getCount()
    {
        return count;
    }

    /**
     * Get a dolphin.
     * 
     * @param rank The rank, from 0.
     * @return The dolphin, to read only.
     */
    public LifeDolphin getDolphin(int rank)
    {
        return dolphins[rank];
    }

    /**
     * Check if some dolphins come in the slot.
     * 
     * @return <code>true</code> if so.
     */
    boolean isThere()
    {
        return there;
    }
}
