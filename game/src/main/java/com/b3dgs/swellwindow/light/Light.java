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
package com.b3dgs.swellwindow.light;

import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Curve;

/**
 * The light of the beach, by the time of the session. It follows the hour inside a slot; when the time goes at once to
 * another slot, it takes {@link LightTuning#LIGHT_SECONDS} to get there, so the colors never jump. Moved in the update
 * step only.
 */
public final class Light
{
    /** The light that is left behind. */
    private LightTone last;
    /** The light shown. */
    private LightTone tone;
    /** The hour of the last step. */
    private double hour;
    /** The part of the way from the light left behind, from 0 to 1. */
    private double way = 1.0;

    /**
     * Create the light of a time.
     * 
     * @param date The time of the {@link Calendar}, in seconds.
     */
    public Light(double date)
    {
        super();
        hour = getHour(date);
        tone = LightKey.at(hour);
        last = tone;
    }

    /**
     * Get the hour of a time.
     * 
     * @param date The time, in seconds.
     * @return The hour, from midnight.
     */
    private static double getHour(double date)
    {
        return Calendar.timeOfDay(date) / Calendar.SECONDS_PER_HOUR;
    }

    /**
     * Follow the time.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param date The time of the {@link Calendar}, in seconds.
     */
    public void update(double stepSeconds, double date)
    {
        final double current = getHour(date);
        if (Math.abs(current - hour) > LightTuning.LIGHT_JUMP)
        {
            last = tone;
            way = 0.0;
        }
        hour = current;
        way = Math.min(1.0, way + stepSeconds / LightTuning.LIGHT_SECONDS);
        final LightTone target = LightKey.at(hour);
        tone = way < 1.0 ? last.mix(target, Curve.smooth(way)) : target;
    }

    /**
     * Get the light shown.
     * 
     * @return The light.
     */
    public LightTone getTone()
    {
        return tone;
    }
}
