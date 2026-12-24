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
import com.b3dgs.swellwindow.sea.Swell;

/**
 * A weather chosen by the player instead of drawn from the seed: it stays the same as long as the session lasts,
 * whatever the time.
 * 
 * @param swell The only swell.
 * @param wind The local wind, which raises its wind sea as any other.
 * @param sky The sky.
 * @param water The water temperature, in degrees Celsius.
 * @param tideShift How much later than the date the tide is taken, in seconds, negative for earlier.
 */
public record ChosenWeather(Swell swell, Wind wind, Sky sky, double water, double tideShift)
{
    /**
     * Create a weather.
     * 
     * @throws IllegalArgumentException If a number is not finite.
     */
    public ChosenWeather
    {
        Check.finite(water, "water");
        Check.finite(tideShift, "tideShift");
    }
}
