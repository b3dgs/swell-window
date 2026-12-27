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

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.WaveMath.PeriodClass;

/**
 * The swell of a distant storm at the coast. The waves leave the storm together and travel at their group speed, so the
 * longest come first: until the peak, the period at a time is the one whose waves cover the distance in the time since
 * the storm. After the peak the period keeps falling, slower as the storm lasted. The height builds from the arrival to
 * the peak, then fades to the end.
 * 
 * @param id The identity, unique in a game and growing with the arrival.
 * @param distance The distance of the storm, in meters.
 * @param direction The direction it comes from, in degrees from the normal to the beach, positive on the side of the
 *            positive {@code x}.
 * @param height The deep-water significant height at the peak, in meters.
 * @param period The period at the peak, in seconds.
 * @param arrival The time of the first waves, in seconds; before 0 for an event older than the game.
 * @param peak The time of the peak, in seconds.
 * @param end The time of the last waves, in seconds.
 */
public record SwellEvent(long id,
                         double distance,
                         double direction,
                         double height,
                         double period,
                         double arrival,
                         double peak,
                         double end)
{
    /**
     * Create the event of a storm.
     * 
     * @param id The identity.
     * @param distance The distance of the storm, in meters.
     * @param swell The swell at the peak.
     * @param arrival The time of the first waves, in seconds.
     * @param storm The duration of the storm, in seconds.
     * @return The event.
     */
    public static SwellEvent of(long id, double distance, Swell swell, double arrival, double storm)
    {
        final double travel = distance / WaveMath.groupSpeed(swell.period());
        final double peak = arrival + travel - distance / WaveMath.groupSpeed(swell.period() * Tuning.SWELL_FORERUNNER);
        final double end = peak + distance / WaveMath.groupSpeed(swell.period() * Tuning.SWELL_TAIL) - travel + storm;
        return new SwellEvent(id, distance, swell.direction(), swell.height(), swell.period(), arrival, peak, end);
    }

    /**
     * Check if the event is a ground swell, by its period at the peak.
     * 
     * @return <code>true</code> if a ground swell, <code>false</code> if shorter.
     */
    public boolean isGround()
    {
        return PeriodClass.of(period) == PeriodClass.GROUND_SWELL;
    }

    /**
     * Check if waves of the event reach the coast at a time.
     * 
     * @param time The time, in seconds.
     * @return <code>true</code> from the arrival, included, to the end, excluded.
     */
    public boolean isActive(double time)
    {
        return time >= arrival && time < end;
    }

    /**
     * Get the swell of the event at a time.
     * 
     * @param time The time, in seconds.
     * @return The swell, of height 0 when the event is not active.
     * @throws IllegalArgumentException If the time is not a number.
     */
    public Swell at(double time)
    {
        final double envelope;
        final double slowness;
        if (time < peak)
        {
            final double part = Curve.clamp((time - arrival) / (peak - arrival), 0.0, 1.0);
            envelope = Curve.smooth(part);
            slowness = Values.lerp(1.0 / Tuning.SWELL_FORERUNNER, 1.0, part);
        }
        else
        {
            final double part = Curve.clamp((time - peak) / (end - peak), 0.0, 1.0);
            envelope = 1.0 - Curve.smooth(part);
            slowness = Values.lerp(1.0, 1.0 / Tuning.SWELL_TAIL, part);
        }
        return new Swell(height * envelope, period / slowness, direction);
    }
}
