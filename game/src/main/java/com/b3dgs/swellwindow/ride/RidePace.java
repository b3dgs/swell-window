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
 * What a surfer does to its speed along the wave, to show and to sound it: the pushes of its pumping, the run ahead
 * they give, and the brake that lets the foam come (REQ-15).
 */
public interface RidePace
{
    /**
     * Get the number of good pushes of the pumping, to show and sound each one.
     * 
     * @return The number since the start of the ride.
     */
    int getPushes();

    /**
     * Get how much the surfer runs ahead of the pocket by its pumping.
     * 
     * @return The part, from 0 held by the foam to 1.
     */
    double getRun();

    /**
     * Check if the surfer slows down to let the foam come.
     * 
     * @return <code>true</code> with a move back toward the foam, on a face.
     */
    boolean isSlowing();
}
