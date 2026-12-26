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
 * How a ride ends (REQ-15).
 */
public enum RideEnd
{
    /** The foam caught the surfer: a fall. */
    CAUGHT,
    /** A manoeuvre pressed far out of its window: a fall. */
    MISSED,
    /** The board of another surfer that dropped in ahead was hit: a fall. */
    CUT,
    /** The wave closed out ahead: straight in the foam, without a fall. */
    CLOSED,
    /** Too slow, or too far on a flat shoulder: the wave left the surfer behind. */
    BEHIND,
    /** The wave found deep water again, or the shore. */
    FADED,
    /** The surfer left it over the shoulder. */
    LEFT,
    /** The foam took the surfer up to the shore. */
    SHORE,
    /** The swell that did not break got too weak to push the board: it passed under. */
    WEAK,
    /** The swell that did not break got too slow. */
    SLOW,
    /** The swell was about to break: the surfer let it go before. */
    STEEP;

    /**
     * Check if the surfer fell.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isFall()
    {
        return this == CAUGHT || this == MISSED || this == CUT;
    }

    /**
     * Check if the ride of a swell ended by itself: the surfer sits back on its board, behind it.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isOnSwell()
    {
        return this == WEAK || this == SLOW || this == STEEP;
    }

    /**
     * Check if the surfer is left in the foam.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isInFoam()
    {
        return isFall() || this == CLOSED;
    }
}
