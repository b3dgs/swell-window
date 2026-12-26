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
 * The pumping of a surfer on a face (REQ-15): each quick change of side, up after down or down after up, gives a push,
 * larger with the way of the stroke before it. A stroke too short or too slow gives nothing. The pushes make a run,
 * that fades.
 */
final class RidePump
{
    /** The way of the stroke: 1 up, -1 down, 0 before the first one. */
    private double side;
    /** The farthest height of the stroke. */
    private double far;
    /** The height where it started. */
    private double from;
    /** The time since then, in seconds. */
    private double time;
    /** The run, from 0 in the pocket to 1. */
    private double run;
    /** The number of good pushes. */
    private int pushes;

    /**
     * Create at the start of a ride.
     * 
     * @param height The height on the face, from 0 to 1.
     */
    RidePump(double height)
    {
        super();
        start(0.0, height, height);
    }

    /**
     * Start a stroke.
     * 
     * @param way Its way, 1 up or -1 down.
     * @param origin The height where it starts.
     * @param height The present height.
     */
    private void start(double way, double origin, double height)
    {
        side = way;
        from = origin;
        far = height;
        time = 0.0;
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param height The height on the face after it, from 0 to 1.
     * @param wide The factor of the time a stroke may take, 1 without help.
     * @return The push of the step, from 0 to 1.
     */
    double update(double stepSeconds, double height, double wide)
    {
        time += stepSeconds;
        run = Math.max(0.0, run - stepSeconds / LineTuning.PUMP_SECONDS);
        final double way = height - far;
        double push = 0.0;
        if (way * side <= -LineTuning.PUMP_TURN)
        {
            push = getPush(Math.abs(far - from), time / wide);
            start(-side, far, height);
        }
        else if (Math.abs(way) > 0.0 && way * side >= 0.0)
        {
            side = Math.signum(way);
            far = height;
        }
        return push;
    }

    /**
     * Get the push of a stroke.
     * 
     * @param way Its way on the face, from 0 to 1.
     * @param seconds The time it took, in seconds.
     * @return The push, from 0 to 1.
     */
    static double getPush(double way, double seconds)
    {
        final double wide = (way - LineTuning.PUMP_LEAST) / (LineTuning.PUMP_FULL - LineTuning.PUMP_LEAST);
        final double slow = (seconds - LineTuning.PUMP_QUICK) / (LineTuning.PUMP_SLOW - LineTuning.PUMP_QUICK);
        return Curve.smooth(wide) * (1.0 - Curve.smooth(slow));
    }

    /**
     * Run ahead with a push.
     * 
     * @param push The push, from 0 to 1.
     */
    void add(double push)
    {
        run = Math.min(1.0, run + LineTuning.PUMP_RUN * push);
        pushes += push >= LineTuning.PUMP_SEEN ? 1 : 0;
    }

    /**
     * Start again at a height, without any run: a manoeuvre led the surfer there.
     * 
     * @param height The height, from 0 to 1.
     */
    void reset(double height)
    {
        run = 0.0;
        start(0.0, height, height);
    }

    /**
     * Get the number of pushes good enough to be seen and heard.
     * 
     * @return The number since the start of the ride.
     */
    int getPushes()
    {
        return pushes;
    }

    /**
     * Get the run.
     * 
     * @return The run, from 0 for a surfer held in the pocket to 1 for one that goes with all its speed.
     */
    double getRun()
    {
        return run;
    }
}
