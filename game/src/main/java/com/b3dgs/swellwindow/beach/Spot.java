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

import java.util.Optional;

import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.CoastTuning;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * A surf spot of the coast, a stretch of the beach with its own banks, by growing {@code x}: the one of the town in the
 * middle, and quieter ones around it. A {@link Landmark} is between two of them. All are on the same beach, so a surfer
 * walks or paddles from one to the next.
 */
public enum Spot
{
    /** The far spot before the stream. */
    STREAM("stream", 0, 2, CoastTuning.FAME_FAR),
    /** The spot under the pines, beside the town. */
    PINES("pines", 3, 2, CoastTuning.FAME_NEAR),
    /** The spot of the town. */
    TOWN("town", 6, 5, CoastTuning.FAME_TOWN),
    /** The spot under the dunes, beside the town. */
    DUNES("dunes", 12, 2, CoastTuning.FAME_NEAR),
    /** The far spot after the bunkers. */
    BUNKERS("bunkers", 15, 2, CoastTuning.FAME_FAR);

    /** Start of the keys of the names in the strings. */
    private static final String KEY_START = "spot.";

    /** The key of the name. */
    private final String key;
    /** The first bank unit. */
    private final int first;
    /** The number of banks. */
    private final int banks;
    /** The part of the surfers of the town that come. */
    private final double fame;

    /**
     * Create a spot.
     * 
     * @param key The key of the name, without its start.
     * @param first The first bank unit, from 0.
     * @param banks The number of banks.
     * @param fame The part of the surfers of the town that come, from 0 to 1.
     */
    Spot(String key, int first, int banks, double fame)
    {
        this.key = KEY_START + key;
        this.first = first;
        this.banks = banks;
        this.fame = fame;
    }

    /**
     * Get the spot of a place.
     * 
     * @param x The place alongshore, in meters.
     * @return The spot, empty between two spots and out of the coast.
     * @throws IllegalArgumentException If the place is not finite.
     */
    public static Optional<Spot> at(double x)
    {
        Check.finite(x, "x");
        Optional<Spot> found = Optional.empty();
        for (final Spot spot : values())
        {
            if (x >= spot.getLeft() && x < spot.getRight())
            {
                found = Optional.of(spot);
            }
        }
        return found;
    }

    /**
     * Get the closest spot to a place.
     * 
     * @param x The place alongshore, in meters.
     * @return The spot: the one of the place if it has one.
     */
    public static Spot nearest(double x)
    {
        Spot nearest = TOWN;
        for (final Spot spot : values())
        {
            if (spot.getWay(x) < nearest.getWay(x))
            {
                nearest = spot;
            }
        }
        return nearest;
    }

    /**
     * Get the way from a place to the spot.
     * 
     * @param x The place alongshore, in meters.
     * @return The distance, in meters, 0 in the spot.
     */
    private double getWay(double x)
    {
        return Math.max(0.0, Math.max(getLeft() - x, x - getRight()));
    }

    /**
     * Get the key of the name in the strings.
     * 
     * @return The key.
     */
    public String getKey()
    {
        return key;
    }

    /**
     * Get the first bank unit.
     * 
     * @return The index of the unit, from 0.
     */
    public int getFirst()
    {
        return first;
    }

    /**
     * Get the number of banks, each of a unit, one after the other.
     * 
     * @return The number of banks.
     */
    public int getBanks()
    {
        return banks;
    }

    /**
     * Get the start of the stretch.
     * 
     * @return The place alongshore, in meters.
     */
    public double getLeft()
    {
        return first * Tuning.BEACH_UNIT_WIDTH;
    }

    /**
     * Get the end of the stretch.
     * 
     * @return The place alongshore, in meters.
     */
    public double getRight()
    {
        return (first + banks) * Tuning.BEACH_UNIT_WIDTH;
    }

    /**
     * Get where a session starts when this spot is chosen: its middle.
     * 
     * @return The place alongshore, in meters.
     */
    public double getStart()
    {
        return (getLeft() + getRight()) / 2.0;
    }

    /**
     * Check if the spot is the one of the town.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isTown()
    {
        return this == TOWN;
    }

    /**
     * Get how known the spot is.
     * 
     * @return The part of the surfers of the town that come, from 0 to 1.
     */
    public double getFame()
    {
        return fame;
    }
}
