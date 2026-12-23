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
package com.b3dgs.swellwindow.weather;

import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.sea.WaveMath.WindSide;
import com.b3dgs.swellwindow.sea.WaveMath.WindStrength;

/**
 * A wind at a time.
 * 
 * @param direction The direction it comes from, in degrees from the normal to the beach: 0 from the ocean, 180 from the
 *            land, positive on the side of the positive {@code x}.
 * @param speed The strength, in knots.
 */
public record Wind(double direction, double speed)
{
    /**
     * Create a wind.
     * 
     * @throws IllegalArgumentException If the speed is negative or a value not finite.
     */
    public Wind
    {
        Check.finite(direction, "direction");
        Check.positive(speed, "speed");
    }

    /**
     * Create a wind from its components.
     * 
     * @param along The part that comes from the positive {@code x}, in knots.
     * @param onshore The part that comes from the ocean, in knots.
     * @return The wind, its direction from -180 to 180.
     * @throws IllegalArgumentException If a part is not finite.
     */
    public static Wind of(double along, double onshore)
    {
        return new Wind(StrictMath.toDegrees(StrictMath.atan2(along, onshore)),
                        StrictMath.sqrt(along * along + onshore * onshore));
    }

    /**
     * Get the part of the wind that comes from the positive {@code x}.
     * 
     * @return The part, in knots, negative from the other side.
     */
    public double along()
    {
        return speed * StrictMath.sin(StrictMath.toRadians(direction));
    }

    /**
     * Get the part of the wind that comes from the ocean.
     * 
     * @return The part, in knots, negative from the land.
     */
    public double onshore()
    {
        return speed * StrictMath.cos(StrictMath.toRadians(direction));
    }

    /**
     * Get the side of the wind.
     * 
     * @return The side.
     */
    public WindSide side()
    {
        return WindSide.of(direction);
    }

    /**
     * Get the class of strength of the wind.
     * 
     * @return The class.
     */
    public WindStrength strength()
    {
        return WindStrength.of(speed);
    }

    /**
     * Add a wind.
     * 
     * @param other The other wind.
     * @return The sum of both.
     */
    Wind plus(Wind other)
    {
        return of(along() + other.along(), onshore() + other.onshore());
    }

    /**
     * Go from this wind to another.
     * 
     * @param other The other wind.
     * @param part The part of the way, from 0 to 1.
     * @return The wind between both.
     */
    Wind mix(Wind other, double part)
    {
        return of(Curve.mix(along(), other.along(), part), Curve.mix(onshore(), other.onshore(), part));
    }
}
