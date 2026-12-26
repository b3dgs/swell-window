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
package com.b3dgs.swellwindow.beach;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Randomness.Use;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * A small irregularity along a beach, never changed: a smooth line around zero through turns drawn at random, that
 * repeats with the row of units. From a day to the next each turn moves a little.
 */
final class Wander
{
    /** No irregularity. */
    static final Wander NONE = new Wander(new double[1]);
    /** Weight of the middle turn of a smooth line. */
    private static final double MIDDLE = 4.0;
    /** Sum of the weights of a smooth line. */
    private static final double WEIGHTS = 6.0;

    /** The turns, each from -1 to 1. */
    private final double[] turns;

    /**
     * Create an irregularity.
     * 
     * @param turns The turns, each from -1 to 1, owned.
     */
    private Wander(double[] turns)
    {
        this.turns = turns;
    }

    /**
     * Draw the irregularity of day 0.
     * 
     * @param seed The seed of the beach.
     * @param line The rank of the line: the lines of a beach are drawn apart.
     * @param count The number of turns in the row of units, one at least.
     * @return The irregularity.
     */
    static Wander first(long seed, int line, int count)
    {
        final RandomSource random = Randomness.stream(seed, Use.SHORE, line);
        final double[] turns = new double[count];
        for (int turn = 0; turn < count; turn++)
        {
            turns[Coast.getTurn(count, turn)] = Randomness.even(random);
        }
        return new Wander(turns);
    }

    /**
     * Get the irregularity after a day: it forgets itself little by little, and stays as wide.
     * 
     * @param random The stream of the day.
     * @param added The stream of the day of the turns added to the first beach.
     * @param kept The number of turns drawn before them, as they were without them.
     * @return The irregularity of the next day.
     */
    Wander next(RandomSource random, RandomSource added, int kept)
    {
        final double left = Tuning.SHORE_WANDER_LEFT;
        // so that the spread of the turns, the one of an even number, stays the same
        final double move = Math.sqrt((1.0 - left * left) / 3.0);
        final double[] moved = new double[turns.length];
        for (int turn = 0; turn < moved.length; turn++)
        {
            final double draw = Randomness.normal(turn < kept ? random : added);
            final int place = Coast.getTurn(moved.length, turn);
            moved[place] = Curve.clamp(left * turns[place] + move * draw, -1.0, 1.0);
        }
        return new Wander(moved);
    }

    /**
     * Get the irregularity at a place: a curve without any angle, from turn to turn.
     * 
     * @param part The place, as a part of the row of units, from 0 to 1.
     * @return The irregularity, from -1 to 1.
     */
    double at(double part)
    {
        final double place = part * turns.length;
        final double turn = Math.floor(place);
        final double after = place - turn;
        final double before = 1.0 - after;
        final int index = (int) turn;
        final double middle = MIDDLE - 3.0 * after * after * (1.0 + before);
        final double next = MIDDLE - 3.0 * before * before * (1.0 + after);
        return (before * before * before * get(index - 1)
                + middle * get(index)
                + next * get(index + 1)
                + after * after * after * get(index + 2))
               / WEIGHTS;
    }

    /**
     * Get a turn.
     * 
     * @param turn The number of the turn, which can be out of the row on both sides.
     * @return The turn, from -1 to 1.
     */
    private double get(int turn)
    {
        return turns[Math.floorMod(turn, turns.length)];
    }
}
