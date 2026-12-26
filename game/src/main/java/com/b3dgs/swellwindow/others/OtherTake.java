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
package com.b3dgs.swellwindow.others;

import com.b3dgs.swellwindow.others.Priority.Claim;
import com.b3dgs.swellwindow.ride.RideWave;

/**
 * A surfer on a wave, the player or another one, as the others see it: it paddles for the wave or rides it.
 * 
 * @param wave The wave.
 * @param way The side it goes to: 1 to the positive x, -1 to the negative one.
 * @param start The place where it took the wave, alongshore, in meters.
 * @param x Its place now, alongshore, in meters.
 * @param up The time since it is on its feet, in seconds, 0 as long as it paddles.
 */
record OtherTake(RideWave wave, double way, double start, double x, double up)
{
    /**
     * Check if both waves are the same.
     * 
     * @param one A wave.
     * @param other Another one.
     * @return <code>true</code> if so.
     */
    static boolean isSame(RideWave one, RideWave other)
    {
        return Double.compare(getNumber(one), getNumber(other)) == 0;
    }

    /**
     * Get what tells a wave from the others.
     * 
     * @param wave The wave.
     * @return The number.
     */
    static double getNumber(RideWave wave)
    {
        return wave.getBreaker().getWave().played();
    }

    /**
     * Check if another surfer shares the wave, on the same side.
     * 
     * @param other The other surfer.
     * @return <code>true</code> if so.
     */
    boolean isWith(OtherTake other)
    {
        return isOn(other.wave, other.way);
    }

    /**
     * Check if the surfer goes for a side of a wave.
     * 
     * @param same The wave.
     * @param side The side.
     * @return <code>true</code> if so.
     */
    boolean isOn(RideWave same, double side)
    {
        return way * side > 0.0 && isSame(wave, same);
    }

    /**
     * Check if the surfer is on its feet.
     * 
     * @return <code>true</code> if so.
     */
    boolean isUp()
    {
        return up > 0.0;
    }

    /**
     * Check if the wave belongs to this surfer rather than to another one on it.
     * 
     * @param other The other surfer.
     * @return <code>true</code> if so.
     */
    boolean isFirst(OtherTake other)
    {
        return Priority.isFirst(new Claim(way * start, up), new Claim(way * other.start, other.up));
    }

    /**
     * Get how far ahead another surfer is on the wave.
     * 
     * @param other The other surfer.
     * @return The way, negative for one behind, in meters.
     */
    double getAhead(OtherTake other)
    {
        return way * (other.x - x);
    }
}
