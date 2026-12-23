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

import java.util.List;

import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Swell;

/**
 * The conditions off the beach at a time.
 * 
 * @param primary The swell of greatest power.
 * @param others The other swells present, from the greatest power to the least. The residual swell is one of them,
 *            unless it is the primary.
 * @param windSea The waves raised by the local wind, short and from its direction.
 * @param wind The local wind.
 * @param air The air temperature, in degrees Celsius.
 * @param water The water temperature, in degrees Celsius.
 */
public record Conditions(Swell primary, List<Swell> others, Swell windSea, Wind wind, double air, double water)
{
    /**
     * Create conditions.
     * 
     * @throws IllegalArgumentException If a temperature is not finite.
     */
    public Conditions
    {
        others = List.copyOf(others);
        Check.finite(air, "air");
        Check.finite(water, "water");
    }

    /**
     * Get the combined height of the swells, without the wind sea: the root of the sum of the squares.
     * 
     * @return The significant height, in meters.
     */
    public double height()
    {
        double squares = primary.height() * primary.height();
        for (final Swell swell : others)
        {
            squares += swell.height() * swell.height();
        }
        return StrictMath.sqrt(squares);
    }

    /**
     * Get the power of all the waves, the wind sea included.
     * 
     * @return The power per meter of crest, in kilowatts per meter.
     */
    public double power()
    {
        double power = primary.power() + windSea.power();
        for (final Swell swell : others)
        {
            power += swell.power();
        }
        return power;
    }

    /**
     * Check if the sea is flat: the combined height of the swells is under {@link Tuning#SWELL_FLAT_HEIGHT}.
     * 
     * @return <code>true</code> if flat.
     */
    public boolean isFlat()
    {
        return height() < Tuning.SWELL_FLAT_HEIGHT;
    }
}
