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

/**
 * Who a wave belongs to, as surfers know it: to the one the closest to the peak, on the inside of the part that breaks.
 * Two that get up at the same time are told apart by their place; one that was up long before the other keeps the wave,
 * wherever the other one comes from. Only surfers that go to the same side share a wave: a peak that opens to both has
 * one for each.
 */
public final class Priority
{
    /**
     * Tell which of two surfers on the same side of a wave has it.
     * 
     * @param one The claim of a surfer.
     * @param other The claim of the other one.
     * @return <code>true</code> if the wave belongs to the first one.
     */
    public static boolean isFirst(Claim one, Claim other)
    {
        final double lead = one.up() - other.up();
        return Math.abs(lead) > OthersTuning.PRIORITY_SECONDS ? lead > 0.0 : one.depth() < other.depth();
    }

    /**
     * Check if a place gives a right to the waves of a peak.
     * 
     * @param depth The way from the peak toward the shoulder, in meters.
     * @return <code>true</code> if so, <code>false</code> for one behind the peak, where the wave breaks on the surfer,
     *         and for one too far on the shoulder.
     */
    public static boolean isPlaced(double depth)
    {
        return depth >= OthersTuning.SEAT_TOO_DEEP && depth <= OthersTuning.SEAT_LAST;
    }

    /**
     * Private constructor.
     */
    private Priority()
    {
        throw new UnsupportedOperationException();
    }

    /**
     * What a surfer has a wave by.
     * 
     * @param depth Its place where it takes the wave: the way from the peak toward the shoulder, in meters.
     * @param up The time since it is on its feet, in seconds, 0 as long as it paddles.
     */
    public record Claim(double depth, double up)
    {
        // Values only.
    }
}
