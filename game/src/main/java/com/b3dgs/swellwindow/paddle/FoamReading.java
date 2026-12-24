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
package com.b3dgs.swellwindow.paddle;

import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.ride.RideWave;
import com.b3dgs.swellwindow.waves.PaddleWave;

/**
 * What a surfer reads of a broken wave that comes to it, to ride its foam to the shore (REQ-14).
 * 
 * @param wave The wave.
 * @param foam Its foam as it comes to the place of the surfer.
 * @param seconds The time left before it is there, in seconds.
 * @param lasting The time it can be ridden from there, in seconds: it ends in deeper water, or at the shore.
 */
public record FoamReading(RideWave wave, PaddleWave foam, double seconds, double lasting)
{
    /**
     * Check if the foam is too big to be ridden there. Nearer to the shore it has lost some of its height.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isTooBig()
    {
        return foam.height() > RideTuning.FOAM_HEIGHT_MAX;
    }

    /**
     * Check if the surfer can paddle for it now: it comes soon, not at once, and goes on for some way from there.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isNear()
    {
        final boolean soon = seconds >= RideTuning.TAKEOFF_LEAST_SECONDS && seconds <= RideTuning.TAKEOFF_LOOK_SECONDS;
        return soon && lasting >= RideTuning.FOAM_LASTING;
    }

    /**
     * Check if it is the moment to start to paddle for it.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isTime()
    {
        return isNear() && seconds <= RideTuning.FOAM_CALL_SECONDS;
    }
}
