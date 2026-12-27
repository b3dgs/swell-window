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

import com.b3dgs.swellwindow.common.Curve;

/**
 * How the players of the tests steer on a face: they hold a height, or pump to run ahead of the foam.
 */
public final class RidePilot
{
    /** Time of a stroke of the pumping, in seconds. */
    public static final double STROKE = 0.55;
    /** Time left before the wave breaks under which a good surfer pumps, in seconds. */
    private static final double CLOSE = 1.2;
    /** Time from a line on the face to the next one, in seconds. */
    private static final double LINE_SECONDS = 2.5;
    /** Way on the face of each line and of each stroke from its middle. */
    private static final double WIDE = 0.3;
    /** Middle of the lines. */
    private static final double MIDDLE = 0.5;
    /** Middle of the strokes: the wave gives more over the middle of its face. */
    private static final double HIGH = 0.6;
    /** How hard the surfer goes to its height. */
    private static final double HARD = 4.0;
    /** How hard it does when it pumps: with full moves. */
    private static final double HARDEST = 20.0;

    /**
     * Private constructor.
     */
    private RidePilot()
    {
        throw new AssertionError();
    }

    /**
     * Go to a height.
     * 
     * @param ride The ride.
     * @param height The height on the face, from 0 to 1.
     * @return The move up the face, from -1 to 1.
     */
    public static double reach(Ride ride, double height)
    {
        return go(ride, height, HARD);
    }

    /**
     * Go to a height more or less hard.
     * 
     * @param ride The ride.
     * @param height The height on the face, from 0 to 1.
     * @param hard The move for the whole face.
     * @return The move up the face, from -1 to 1.
     */
    private static double go(Ride ride, double height, double hard)
    {
        return Curve.clamp(hard * (height - ride.getHeight()), -1.0, 1.0);
    }

    /**
     * Go down and up the face in turn.
     * 
     * @param ride The ride.
     * @param seconds The time of a stroke, in seconds.
     * @return The move up the face, from -1 to 1.
     */
    public static double stroke(Ride ride, double seconds)
    {
        return (int) (ride.getTime() / seconds) % 2 == 0 ? -1.0 : 1.0;
    }

    /**
     * Pump.
     * 
     * @param ride The ride.
     * @return The move up the face, from -1 to 1: down then up in a good rhythm.
     */
    public static double pump(Ride ride)
    {
        return go(ride, HIGH + WIDE * stroke(ride, STROKE), HARDEST);
    }

    /**
     * Surf as a player that rides well: the long turns of its line, and the pumping when the foam is near.
     * 
     * @param ride The ride.
     * @return The move up the face, from -1 to 1.
     */
    public static double surf(Ride ride)
    {
        return ride.getBreakIn() < CLOSE ? pump(ride) : turn(ride);
    }

    /**
     * Go down then up the face in long turns, too slow to give any speed.
     * 
     * @param ride The ride.
     * @return The move up the face, from -1 to 1.
     */
    public static double turn(Ride ride)
    {
        return reach(ride, MIDDLE + WIDE * stroke(ride, LINE_SECONDS));
    }
}
