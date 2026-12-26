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

import java.util.Optional;

/**
 * Why a surfer drops in on the wave of another one, which tells how long it stays in its way.
 */
public enum DropReason
{
    /** It did not see the other one: it leaves the wave as soon as it does, and is sorry. */
    BLIND(0.9, 1.9, 0.75, 0.15, OtherCry.SORRY),
    /** It does not care. */
    RUDE(2.8, 5.5, 0.85, 0.15, null),
    /** It takes its revenge: it goes slowly, right in the way. */
    SPITE(4.0, 6.5, 0.55, 0.3, OtherCry.GRUMBLE);

    /** Shortest time it stays, in seconds. */
    private final double least;
    /** Longest time it stays, in seconds. */
    private final double most;
    /** Part of its speed it goes at. */
    private final double pace;
    /** Chance of a fall for the one behind once the boards may touch. */
    private final double hit;
    /** What it lets the other one know, <code>null</code> for nothing. */
    private final OtherCry cry;

    /**
     * Create a reason.
     * 
     * @param least The shortest time it stays, in seconds.
     * @param most The longest time it stays, in seconds.
     * @param pace The part of its speed it goes at.
     * @param hit The chance of a fall for the one behind.
     * @param cry What it lets the other one know, <code>null</code> for nothing.
     */
    DropReason(double least, double most, double pace, double hit, OtherCry cry)
    {
        this.least = least;
        this.most = most;
        this.pace = pace;
        this.hit = hit;
        this.cry = cry;
    }

    /**
     * Get the shortest time the surfer stays in the way.
     * 
     * @return The time, in seconds.
     */
    double getLeast()
    {
        return least;
    }

    /**
     * Get the longest time the surfer stays in the way.
     * 
     * @return The time, in seconds.
     */
    double getMost()
    {
        return most;
    }

    /**
     * Get the speed of the surfer in the way.
     * 
     * @return The part of its own speed.
     */
    double getPace()
    {
        return pace;
    }

    /**
     * Get the risk for the surfer behind.
     * 
     * @return The chance of a fall, once, when the boards may touch.
     */
    double getHit()
    {
        return hit;
    }

    /**
     * Get what the surfer lets the other one know.
     * 
     * @return The cry, empty for one that does not care.
     */
    Optional<OtherCry> getCry()
    {
        return Optional.ofNullable(cry);
    }
}
