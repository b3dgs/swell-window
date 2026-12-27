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

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.common.Curve;

/**
 * The glide on a swell that does not break (REQ-14, REQ-15): which board it lifts, how much it pushes it, and when it
 * lets it go. The push goes up on a steep swell and down on a weak one, sooner for a surfer that goes to a side.
 */
public final class RideSwell
{
    /** The push of the swell, from 0 where it leaves the board behind to 1. */
    private double push;

    /**
     * Start a glide.
     * 
     * @param quality The quality of the take-off, from 0 to 1.
     */
    RideSwell(double quality)
    {
        push = Values.lerp(SwellTuning.SWELL_PUSH_POOR, 1.0, quality);
    }

    /**
     * Check if a wave is a swell to ride at a place: not about to break there, steep and fast enough for the board that
     * floats the most.
     * 
     * @param wave The wave.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @return <code>true</code> if so.
     */
    public static boolean isSwell(RideWave wave, double x, double y)
    {
        return isSwell(wave, x, y, SwellTuning.SWELL_STEEP_LEAST);
    }

    /**
     * Check if a swell carries a surfer from a place.
     * 
     * @param wave The wave.
     * @param rider The surfer.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @return <code>true</code> if so.
     */
    public static boolean isCarrying(RideWave wave, Rider rider, double x, double y)
    {
        return rider.isFloating() && isSwell(wave, x, y, rider.getSwellSteep());
    }

    /**
     * Check if a wave is a swell to ride at a place.
     * 
     * @param wave The wave.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @param least The least steepness, from 0 to 1.
     * @return <code>true</code> if so.
     */
    private static boolean isSwell(RideWave wave, double x, double y, double least)
    {
        final double steep = wave.getSteepness(x, y);
        return steep >= least
               && steep <= SwellTuning.SWELL_STEEP_MOST
               && wave.getSpeed(x) >= SwellTuning.SWELL_FAST;
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param wave The wave.
     * @param rider The surfer.
     * @param x The place alongshore, in meters.
     * @param side The part of the largest speed to a side, from -1 to 1.
     * @return How the ride ends, <code>null</code> if it goes on.
     */
    RideEnd update(double stepSeconds, RideWave wave, Rider rider, double x, double side)
    {
        final double steep = wave.getSteepness(x, wave.getFront(x));
        final double lift = Curve.clamp((steep - rider.getSwellSteep()) / SwellTuning.SWELL_PUSH_STEEP, 0.0, 1.0);
        final double drag = SwellTuning.SWELL_DRAG + SwellTuning.SWELL_DRAG_SIDE * Math.abs(side);
        push = Curve.clamp(push + SwellTuning.SWELL_PUSH_RATE * (lift - drag) * stepSeconds, 0.0, 1.0);
        RideEnd end = null;
        if (steep >= SwellTuning.SWELL_STEEP_END || wave.getBreakIn(x) <= SwellTuning.SWELL_BREAK_SECONDS)
        {
            end = RideEnd.STEEP;
        }
        else if (wave.getSpeed(x) < SwellTuning.SWELL_SLOW)
        {
            end = RideEnd.SLOW;
        }
        else if (push <= 0.0)
        {
            end = RideEnd.WEAK;
        }
        return end;
    }

    /**
     * Get the push of the swell.
     * 
     * @return The push, from 0 where it leaves the board behind to 1.
     */
    double getPush()
    {
        return push;
    }
}
