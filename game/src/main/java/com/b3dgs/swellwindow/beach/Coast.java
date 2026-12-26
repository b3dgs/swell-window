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

import java.util.stream.IntStream;

import com.b3dgs.swellwindow.common.Tuning;

/**
 * How the bank units of the whole coast are drawn: each {@link Spot} has its own, a {@link Landmark} one with a
 * straight bar. The draws of a day go through the town first, then through the two banks of {@link Spot#DUNES}, then
 * through the others: the beach was these seven alone before the coast grew, so a game in progress keeps the banks it
 * knows.
 */
final class Coast
{
    /** Number of bank units of the coast. */
    static final int UNITS = Tuning.BEACH_UNITS;
    /** The unit of each draw. */
    private static final int[] ORDER = order();

    /**
     * Put the units in the order of their draws.
     * 
     * @return The units.
     */
    private static int[] order()
    {
        final IntStream others = IntStream.range(0, UNITS)
                                          .filter(unit -> !isIn(Spot.TOWN, unit) && !isIn(Spot.DUNES, unit));
        return IntStream.concat(IntStream.concat(units(Spot.TOWN), units(Spot.DUNES)), others).toArray();
    }

    /**
     * Get the units of a spot.
     * 
     * @param spot The spot.
     * @return The units.
     */
    private static IntStream units(Spot spot)
    {
        return IntStream.range(spot.getFirst(), spot.getFirst() + spot.getBanks());
    }

    /**
     * Check if a unit is one of a spot.
     * 
     * @param spot The spot.
     * @param unit The unit.
     * @return <code>true</code> if so.
     */
    private static boolean isIn(Spot spot, int unit)
    {
        return unit >= spot.getFirst() && unit < spot.getFirst() + spot.getBanks();
    }

    /**
     * Check if a row of units is the coast.
     * 
     * @param units The number of units.
     * @return <code>true</code> if so, <code>false</code> for another beach, that has no spot.
     */
    static boolean isWhole(int units)
    {
        return units == UNITS;
    }

    /**
     * Get the unit of a draw.
     * 
     * @param units The number of units of the row.
     * @param rank The rank of the draw, from 0.
     * @return The unit, the one of the same rank on a beach that is not the coast.
     */
    static int getUnit(int units, int rank)
    {
        return isWhole(units) ? ORDER[rank] : rank;
    }

    /**
     * Get the turn of an irregularity of a draw: those of a unit go with it.
     * 
     * @param turns The number of turns of the row of units.
     * @param rank The rank of the draw, from 0.
     * @return The turn.
     */
    static int getTurn(int turns, int rank)
    {
        final int each = Tuning.SHORE_WANDER_TURNS;
        return turns == UNITS * each ? ORDER[rank / each] * each + rank % each : rank;
    }

    /**
     * Get the bank of a unit as the coast keeps it: one between two spots is straight, so its waves close out.
     * 
     * @param units The number of units of the row.
     * @param unit The unit.
     * @param bank The bank.
     * @return The bank.
     */
    static Bank keep(int units, int unit, Bank bank)
    {
        return isWhole(units) && Landmark.isAt(unit) ? bank.straight() : bank;
    }

    /**
     * Private constructor.
     */
    private Coast()
    {
        throw new UnsupportedOperationException();
    }
}
