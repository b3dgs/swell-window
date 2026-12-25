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
package com.b3dgs.swellwindow.hud;

import java.util.List;
import java.util.Optional;

import com.b3dgs.swellwindow.ride.RideRecord;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.surfer.SurferRides;

/**
 * The summary of the last ride, shown for {@link RideTuning#HUD_RIDE_SECONDS} once it is over.
 */
final class HudSummary
{
    /** The number of rides told. */
    private int told;
    /** The ride shown, <code>null</code> before the first one. */
    private RideRecord ride;
    /** The time left to show it, in seconds. */
    private double left;

    /**
     * Create without any ride.
     */
    HudSummary()
    {
        super();
    }

    /**
     * Follow the rides for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param rides The waves the player paddles for and rides.
     * @param hidden <code>true</code> if a hint more urgent takes its place: its time does not pass.
     */
    void update(double stepSeconds, SurferRides rides, boolean hidden)
    {
        left -= hidden ? 0.0 : stepSeconds;
        final List<RideRecord> records = rides.getRecords();
        if (records.size() > told)
        {
            told = records.size();
            ride = records.get(told - 1);
            left = RideTuning.HUD_RIDE_SECONDS;
        }
        else if (rides.isOn())
        {
            // the next wave asks for the whole view
            left = 0.0;
        }
    }

    /**
     * Get the ride to show.
     * 
     * @return The record, empty for none.
     */
    Optional<RideRecord> getRide()
    {
        return Optional.ofNullable(ride).filter(last -> left > 0.0);
    }
}
