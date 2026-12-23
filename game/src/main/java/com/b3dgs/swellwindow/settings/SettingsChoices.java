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
package com.b3dgs.swellwindow.settings;

import com.b3dgs.swellwindow.body.Difficulty;

/**
 * What the player chose in the options.
 * 
 * @param units The units the measures are shown in.
 * @param rideView How a ride is seen.
 * @param difficulty The difficulty of the next session.
 */
public record SettingsChoices(Units units, FrontOption rideView, Difficulty difficulty)
{
    /** What is chosen before the player chooses. */
    public static final SettingsChoices DEFAULT = new SettingsChoices(Units.DEFAULT,
                                                                      FrontOption.ABOVE,
                                                                      Difficulty.ARCADE);

    /**
     * Change the units.
     * 
     * @param chosen The new units.
     * @return The choices, the other ones unchanged.
     */
    SettingsChoices with(Units chosen)
    {
        return new SettingsChoices(chosen, rideView, difficulty);
    }

    /**
     * Change the view of the ride.
     * 
     * @param chosen The new view.
     * @return The choices, the other ones unchanged.
     */
    SettingsChoices with(FrontOption chosen)
    {
        return new SettingsChoices(units, chosen, difficulty);
    }

    /**
     * Change the difficulty.
     * 
     * @param chosen The new difficulty.
     * @return The choices, the other ones unchanged.
     */
    SettingsChoices with(Difficulty chosen)
    {
        return new SettingsChoices(units, rideView, chosen);
    }
}
