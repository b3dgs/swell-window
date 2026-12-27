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

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.common.Check;

/**
 * The sky of a slot: what hangs over the sea and over the sand, and what falls. It is only seen and heard: no rule of
 * the session reads it.
 * 
 * @param fog How thick the fog over the sea is, from 0 to 1.
 * @param seaHaze How much the salt and the spray pale the sea toward the open water, from 0 to 1.
 * @param landHaze How much the warm air pales the sand and the dune, from 0 to 1.
 * @param rain How much it rains, from 0 to 1.
 */
public record Sky(double fog, double seaHaze, double landHaze, double rain)
{
    /** Nothing in the air. */
    public static final Sky CLEAR = new Sky(0.0, 0.0, 0.0, 0.0);

    /**
     * Create a sky.
     * 
     * @throws IllegalArgumentException If a strength is not from 0 to 1.
     */
    public Sky
    {
        Check.part(fog, "fog");
        Check.part(seaHaze, "seaHaze");
        Check.part(landHaze, "landHaze");
        Check.part(rain, "rain");
    }

    /**
     * Get the name of the sky.
     * 
     * @return What is seen first: the rain, then the fog, then the hazes.
     */
    public SkyKind kind()
    {
        final SkyKind kind;
        if (rain > 0.0)
        {
            kind = rain < AirTuning.RAIN_STEADY ? SkyKind.RAIN_LIGHT : SkyKind.RAIN_STEADY;
        }
        else if (fog > 0.0)
        {
            kind = SkyKind.FOG;
        }
        else if (landHaze > 0.0)
        {
            kind = seaHaze > 0.0 ? SkyKind.HAZE_BOTH : SkyKind.HAZE_LAND;
        }
        else
        {
            kind = seaHaze > 0.0 ? SkyKind.HAZE_SEA : SkyKind.CLEAR;
        }
        return kind;
    }

    /**
     * Go from this sky to another.
     * 
     * @param other The other sky.
     * @param part The part of the way, from 0 to 1.
     * @return The sky between both.
     */
    public Sky mix(Sky other, double part)
    {
        return new Sky(Values.lerp(fog, other.fog, part),
                       Values.lerp(seaHaze, other.seaHaze, part),
                       Values.lerp(landHaze, other.landHaze, part),
                       Values.lerp(rain, other.rain, part));
    }
}
