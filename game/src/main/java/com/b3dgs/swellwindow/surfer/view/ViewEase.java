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
package com.b3dgs.swellwindow.surfer.view;

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.common.Curve;

/**
 * A value that goes to another one on a curve, slow at both ends. Sent elsewhere on its way, it turns with the speed it
 * has: nothing of the view starts, stops nor turns back at once.
 */
final class ViewEase
{
    /** Precision of a time, in seconds. */
    private static final double EDGE = 1.0E-9;
    /** Factor of the way in the slope of what is left of the first speed. */
    private static final double SLOPE = 3.0;

    /** The value at the start of the way. */
    private double from;
    /** Its speed there, by second. */
    private double push;
    /** The value to come to. */
    private double target;
    /** The time of the way, in seconds. */
    private double seconds;
    /** The time since its start, in seconds. */
    private double time;
    /** The value. */
    private double value;
    /** Its speed, by second. */
    private double speed;

    /**
     * Create a value at rest.
     * 
     * @param value The value.
     */
    ViewEase(double value)
    {
        super();
        this.value = value;
        target = value;
    }

    /**
     * Go to another value. Nothing changes if it is already on its way there.
     * 
     * @param next The value.
     * @param duration The time to come to it, in seconds.
     */
    void go(double next, double duration)
    {
        if (Double.compare(next, target) != 0)
        {
            from = value;
            push = speed;
            target = next;
            seconds = duration;
            time = 0.0;
        }
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        time += stepSeconds;
        if (time < seconds - EDGE)
        {
            final double part = time / seconds;
            final double left = 1.0 - part;
            value = Values.lerp(from, target, Curve.smooth(part)) + push * seconds * part * left * left;
            speed = (target - from) * Curve.smoothSlope(part) / seconds + push * left * (1.0 - SLOPE * part);
        }
        else
        {
            value = target;
            speed = 0.0;
        }
    }

    /**
     * Get the value.
     * 
     * @return The value.
     */
    double getValue()
    {
        return value;
    }

    /**
     * Get the value it goes to.
     * 
     * @return The value, the current one at rest.
     */
    double getTarget()
    {
        return target;
    }
}
