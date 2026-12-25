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
package com.b3dgs.swellwindow.lineup;

import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.ride.RideWave;
import com.b3dgs.swellwindow.ride.Rider;

/**
 * Where a surfer is for a wave that comes (REQ-14).
 * 
 * @param wave The wave.
 * @param peak Its peak on the shoal of the unit of the surfer.
 * @param along The way along the crest from the peak to the surfer, in meters, positive toward the left of the surfer,
 *            the positive {@code x}.
 * @param across The way from the line where the wave starts to break, in front of the surfer, to the surfer, in meters,
 *            positive toward the ocean.
 * @param seconds The time left before the crest comes to the surfer, in seconds.
 * @param moveX The way alongshore from the surfer to the right place to wait, in meters.
 * @param moveY The way across the shore from the surfer to the right place to wait, in meters, positive toward the
 *            ocean.
 */
public record LineupReading(RideWave wave,
                            LineupPeak peak,
                            double along,
                            double across,
                            double seconds,
                            double moveX,
                            double moveY)
{
    /**
     * Get how well placed the surfer is.
     * 
     * @return The alignment, from 0 too far to 1 at the right place.
     */
    public double getAlignment()
    {
        final double x = moveX / RideTuning.LINEUP_ALONG;
        final double y = moveY / RideTuning.LINEUP_ACROSS;
        return Math.max(0.0, 1.0 - Math.sqrt(x * x + y * y));
    }

    /**
     * Get the time left before the best moment to start to paddle, so that the wave lifts the surfer in time.
     * 
     * @param rider The surfer.
     * @return The time, in seconds, negative once it is late.
     */
    public double getStartIn(Rider rider)
    {
        final double speed = wave.getSpeed(peak.x() + along);
        final double paddle = speed * rider.getPaddle(Tuning.SPRINT_RATE);
        final double run = RideTuning.LINEUP_RUN / paddle + RideTuning.TAKEOFF_GATHER_SECONDS;
        return seconds - run + RideTuning.LINEUP_RUN / speed;
    }

    /**
     * Check if the surfer is beyond the broken water of this wave.
     * 
     * @return <code>true</code> if the wave does not break before the surfer.
     */
    public boolean isOutside()
    {
        return across > 0.0;
    }

    /**
     * Check if the surfer can start to paddle for this wave: it comes soon and is not broken there.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isNear()
    {
        return isOutside() && seconds <= RideTuning.TAKEOFF_LOOK_SECONDS;
    }

    /**
     * Check if it is the moment to start to paddle for this wave, for a surfer near enough to the right place.
     * 
     * @param rider The surfer.
     * @return <code>true</code> if so.
     */
    public boolean isTime(Rider rider)
    {
        return isNear() && getAlignment() > 0.0 && getStartIn(rider) <= RideTuning.LINEUP_CALL_SECONDS;
    }

    /**
     * Check if there is time left to gather some speed for this wave.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isInTime()
    {
        return seconds >= RideTuning.TAKEOFF_LEAST_SECONDS;
    }
}
