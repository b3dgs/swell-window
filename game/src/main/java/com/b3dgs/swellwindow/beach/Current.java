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
package com.b3dgs.swellwindow.beach;

import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.sea.WaveMath;

/**
 * The velocity of the water at a point.
 * 
 * @param along The part alongshore, in meters per second, positive toward the positive {@code x}.
 * @param out The part across the shore, in meters per second, positive toward the ocean.
 */
public record Current(double along, double out)
{
    /** Still water, or dry sand. */
    public static final Current NONE = new Current(0.0, 0.0);

    /**
     * Get the strength of the rips at a time of the tide: whole in the last three hours of the falling tide and the
     * first three of the rising one ({@link Tuning#RIP_HOURS}), then smoothly down to nothing at high water.
     * 
     * @param time The time, in seconds.
     * @return The strength, from 0 to 1.
     * @throws IllegalArgumentException If the time is not a time of the {@link Calendar}.
     */
    public static double ripStrength(double time)
    {
        final double sinceLow = Tide.hoursSinceLow(time);
        final double fromLow = Math.min(sinceLow, Tuning.TIDE_PERIOD_HOURS - sinceLow);
        return 1.0 - Curve.smooth((fromLow - Tuning.RIP_HOURS) / (Tuning.TIDE_PERIOD_HOURS / 2.0 - Tuning.RIP_HOURS));
    }

    /**
     * Get the speed of the rip in the middle of the channel of a bank, at its strongest hours.
     * 
     * @param bank The bank.
     * @param breakingHeight The breaking height of the surf, in meters.
     * @return The speed, in meters per second, none on a straight bar.
     */
    static double rip(Bank bank, double breakingHeight)
    {
        final double speed = Tuning.RIP_SPEED * breakingHeight / Tuning.RIP_HEIGHT;
        return Math.min(Tuning.RIP_SPEED_MAX, speed) * bank.pull();
    }

    /**
     * Get the longshore drift of an oblique swell: {@code DRIFT_SWELL * sqrt(g * Hb) * sin(a) * cos(a)}, {@code a}
     * being the angle left at breaking. A swell from one side drives the water to the other.
     * 
     * @param direction The direction of the swell, in degrees from the normal to the beach.
     * @param breakingHeight The breaking height of the surf, in meters.
     * @return The drift, in meters per second, positive toward the positive {@code x}.
     */
    static double drift(double direction, double breakingHeight)
    {
        final double angle = StrictMath.toRadians(Tuning.PEEL_DIRECTION * direction);
        final double speed = Tuning.DRIFT_SWELL * WaveMath.shallowSpeed(breakingHeight);
        return -speed * StrictMath.sin(angle) * StrictMath.cos(angle);
    }
}
