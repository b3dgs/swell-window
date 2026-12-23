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
package com.b3dgs.swellwindow.front;

import com.b3dgs.swellwindow.common.Curve;

/**
 * A value of the picture that changes in the update steps, read between the last two of them by the rendering.
 */
public final class FrontValue
{
    /** The value before the last step. */
    private double last;
    /** The value. */
    private double now;

    /**
     * Create at 0.
     */
    public FrontValue()
    {
        super();
    }

    /**
     * Go to a value at once.
     * 
     * @param value The value.
     */
    public void set(double value)
    {
        last = value;
        now = value;
    }

    /**
     * Go to a value in a step.
     * 
     * @param value The value at the end of the step.
     */
    public void move(double value)
    {
        last = now;
        now = value;
    }

    /**
     * Go toward a value in a step.
     * 
     * @param target The value to go to.
     * @param most The largest change in the step.
     */
    public void approach(double target, double most)
    {
        move(now + Curve.clamp(target - now, -most, most));
    }

    /**
     * Get the value at the end of the last step.
     * 
     * @return The value.
     */
    public double get()
    {
        return now;
    }

    /**
     * Get the value inside the last step.
     * 
     * @param alpha The part of the step, from 0 to 1.
     * @return The value.
     */
    public double get(double alpha)
    {
        return Curve.mix(last, now, alpha);
    }
}
