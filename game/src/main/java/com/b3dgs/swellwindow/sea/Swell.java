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
package com.b3dgs.swellwindow.sea;

import com.b3dgs.swellwindow.common.Check;

/**
 * A train of waves in deep water at a time.
 * 
 * @param height The significant height, in meters.
 * @param period The peak period, in seconds.
 * @param direction The direction it comes from, in degrees from the normal to the beach, positive on the side of the
 *            positive {@code x}.
 */
public record Swell(double height, double period, double direction)
{
    /**
     * Create a swell.
     * 
     * @throws IllegalArgumentException If the height is negative, the period not over zero, or a value not finite.
     */
    public Swell
    {
        Check.positive(height, "height");
        Check.strictlyPositive(period, "period");
        Check.finite(direction, "direction");
    }

    /**
     * Get the power per meter of crest.
     * 
     * @return The power, in kilowatts per meter.
     */
    public double power()
    {
        return WaveMath.power(height, period);
    }
}
