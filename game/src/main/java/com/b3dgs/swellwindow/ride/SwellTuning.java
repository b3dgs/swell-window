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
package com.b3dgs.swellwindow.ride;

/**
 * The numbers of the ride of a swell that does not break, asked by the owner on 2026-12-25 (REQ-14, REQ-15). All are
 * {@code PROPOSED}. The steepness is the one of {@link RideWave#getSteepness(double, double)}: how shallow the water is
 * for the wave, 1 where it breaks.
 */
public final class SwellTuning
{
    /**
     * Volume from which a board floats enough, as the effort of a duck dive over the one of a shortboard: the soft top
     * (2.3) and the longboard (2.8), not the funboard (1.5).
     */
    public static final double SWELL_FLOAT = 2.0;
    /** Steepness that lifts a board without any glide, from 0 to 1. A longer board takes its glide from it. */
    public static final double SWELL_STEEP = 0.42;
    /** Steepness under which no board is lifted, from 0 to 1: the one of the longboard. */
    public static final double SWELL_STEEP_LEAST = 0.26;
    /** Steepness from which the wave is no longer a swell to take, from 0 to 1: it breaks too soon. */
    public static final double SWELL_STEEP_MOST = 0.62;
    /** Steepness at which the surfer lets the swell go before it breaks, from 0 to 1. */
    public static final double SWELL_STEEP_END = 0.85;
    /** Time left before the swell breaks at which the surfer lets it go, in seconds. */
    public static final double SWELL_BREAK_SECONDS = 1.0;
    /** Paddling speed a swell asks from a board without any glide, over its own speed. */
    public static final double SWELL_SPEED = 0.56;
    /** Speed of the swell under which it carries nobody, in meters per second. */
    public static final double SWELL_SLOW = 4.2;
    /** Speed of the swell from which it is taken, in meters per second. */
    public static final double SWELL_FAST = 5.0;
    /** Difficulty of the take-off, from 0 to 1, before the size, the wind and the board. */
    public static final double SWELL_DIFFICULTY = 0.05;
    /** Push of the board left after the worst take-off, from 0 to 1. */
    public static final double SWELL_PUSH_POOR = 0.5;
    /** Steepness over the least one from which the swell pushes the most, from 0 to 1. */
    public static final double SWELL_PUSH_STEEP = 0.24;
    /** Part of the push the water takes back, from 0 to 1. */
    public static final double SWELL_DRAG = 0.3;
    /** Part of it that going the fastest to a side takes more, from 0 to 1. */
    public static final double SWELL_DRAG_SIDE = 0.25;
    /** Change of the push in a second for the whole of the swell. */
    public static final double SWELL_PUSH_RATE = 0.6;
    /** Largest speed to a side with the board that turns the most, in meters per second. */
    public static final double SWELL_SIDE = 3.5;
    /** Time to gather it, in seconds. */
    public static final double SWELL_SIDE_SECONDS = 1.2;
    /** Height on the swell of a board that it pushes the most, from 0 at its foot to 1 at its crest. */
    public static final double SWELL_LOW = 0.45;
    /** Height on the swell of a board that it leaves behind, from 0 to 1. */
    public static final double SWELL_HIGH = 0.95;

    /**
     * Private constructor.
     */
    private SwellTuning()
    {
        throw new UnsupportedOperationException();
    }
}
