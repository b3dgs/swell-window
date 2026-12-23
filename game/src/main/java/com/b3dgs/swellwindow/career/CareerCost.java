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
package com.b3dgs.swellwindow.career;

import com.b3dgs.swellwindow.body.Character;
import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * What a session cost to the character.
 * 
 * @param seconds The time played, in seconds.
 * @param energy The endurance spent, less what came back, as a part of the tank, from 0 to 1.
 */
public record CareerCost(double seconds, double energy)
{
    /** Seconds in a minute. */
    private static final double SECONDS_PER_MINUTE = 60.0;

    /**
     * Create a cost.
     * 
     * @throws IllegalArgumentException If the time is negative or not finite, or the energy out of its bounds.
     */
    public CareerCost
    {
        Check.positive(seconds, "seconds");
        Character.checkPart(energy, 0.0, "energy");
    }

    /**
     * Get the fatigue of the session.
     * 
     * @return The form lost the next day, as a part of the best.
     */
    public double fatigue()
    {
        return Tuning.CAREER_FATIGUE_ENERGY * energy
               + Tuning.CAREER_FATIGUE_MINUTE * seconds / SECONDS_PER_MINUTE;
    }
}
