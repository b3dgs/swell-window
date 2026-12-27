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
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * What the wind does to the face of the waves. A glassy sea or a light offshore wind keeps it clean, the offshore wind
 * holding it up. An onshore wind crumbles it: earlier and softer break, bumps, smaller timing windows. A strong
 * offshore wind makes the take-off late. A cross-shore wind adds drift and bumps.
 * 
 * @param quality The quality of the face, from 0 for a wind that spoils any wave to 1 for a clean face.
 * @param bumps The bumps, from 0 to 1.
 * @param depthFactor The factor of the breaking depth: over 1 the wave breaks earlier, under 1 it holds up and breaks
 *            later.
 * @param windowFactor The factor of the timing windows of the actions, 1 at most.
 * @param drift The drift of the surface alongshore, in meters per second, positive toward the positive {@code x}.
 */
public record WaveFace(double quality, double bumps, double depthFactor, double windowFactor, double drift)
{
    /** Meters per second in a knot. */
    private static final double KNOT = 1852.0 / Calendar.SECONDS_PER_HOUR;

    /**
     * Get the face of the waves with a wind.
     * 
     * @param wind The local wind.
     * @return The face.
     */
    public static WaveFace of(Wind wind)
    {
        final double onshore = Math.max(0.0, wind.onshore());
        final double offshore = Math.max(0.0, -wind.onshore());
        final double harm = onshore + Tuning.FACE_CROSS * Math.abs(wind.along());
        final double spoiled = Curve.smooth((harm - Tuning.WIND_LIGHT) / (Tuning.WIND_MODERATE - Tuning.WIND_LIGHT));
        final double late = Curve.smooth((offshore - Tuning.WIND_MODERATE)
                                         / (Tuning.FACE_OFFSHORE_MAX - Tuning.WIND_MODERATE));
        final double quality = (1.0 - spoiled) * (1.0 - Tuning.FACE_OFFSHORE_LOSS * late);
        final double early = Tuning.FACE_EARLY * strength(onshore) - Tuning.FACE_LATE * strength(offshore);
        return new WaveFace(quality,
                            strength(harm),
                            1.0 + early,
                            Values.lerp(Tuning.FACE_WINDOW_MIN, 1.0, quality),
                            -Tuning.FACE_DRIFT * KNOT * wind.along());
    }

    /**
     * Get a wind as a part of a strong one.
     * 
     * @param speed The speed, in knots.
     * @return The part, 1 at most.
     */
    private static double strength(double speed)
    {
        return Math.min(1.0, speed / Tuning.WIND_STRONG);
    }
}
