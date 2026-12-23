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

import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * The sea breeze of a day.
 * 
 * @param start The time it starts, in seconds.
 * @param direction The direction it comes from, in degrees from the normal to the beach.
 * @param speed The strength once built, in knots.
 */
public record SeaBreeze(double start, double direction, double speed)
{
    /**
     * Get the breeze at a time of its day: it builds from its start, holds, then fades in the evening.
     * 
     * @param time The time, in seconds.
     * @return The breeze alone, without the synoptic wind.
     */
    Wind wind(double time)
    {
        final double hour = Calendar.timeOfDay(time) / Calendar.SECONDS_PER_HOUR;
        final double built = Curve.smooth((time - start) / (Tuning.BREEZE_SEA_RISE_HOURS * Calendar.SECONDS_PER_HOUR));
        final double faded = Curve.smooth((hour - Tuning.BREEZE_SEA_FADE_HOUR)
                                          / (Tuning.BREEZE_SEA_END_HOUR - Tuning.BREEZE_SEA_FADE_HOUR));
        return new Wind(direction, speed * built * (1.0 - faded));
    }
}
