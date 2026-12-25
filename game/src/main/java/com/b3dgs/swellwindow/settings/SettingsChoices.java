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
import com.b3dgs.swellwindow.common.TimingAid;

/**
 * What the player chose in the options.
 * 
 * @param units The units the measures are shown in.
 * @param rideView How a ride is seen.
 * @param difficulty The difficulty of the next session.
 * @param timing The help for the timed actions.
 * @param paddle How the player paddles.
 * @param volume How loud the game is.
 * @param language The language of the texts.
 */
public record SettingsChoices(Units units,
                              FrontOption rideView,
                              Difficulty difficulty,
                              TimingAid timing,
                              PaddleOption paddle,
                              SoundVolume volume,
                              Language language)
{
    /** What is chosen before the player chooses. */
    public static final SettingsChoices DEFAULT = new SettingsChoices(Units.DEFAULT,
                                                                      FrontOption.ABOVE,
                                                                      Difficulty.ARCADE,
                                                                      TimingAid.NORMAL,
                                                                      PaddleOption.TAP,
                                                                      SoundVolume.FULL,
                                                                      Language.SYSTEM);

    /**
     * Change the units.
     * 
     * @param chosen The new units.
     * @return The choices, the other ones unchanged.
     */
    SettingsChoices with(Units chosen)
    {
        return new SettingsChoices(chosen, rideView, difficulty, timing, paddle, volume, language);
    }

    /**
     * Change the view of the ride.
     * 
     * @param chosen The new view.
     * @return The choices, the other ones unchanged.
     */
    SettingsChoices with(FrontOption chosen)
    {
        return new SettingsChoices(units, chosen, difficulty, timing, paddle, volume, language);
    }

    /**
     * Change the difficulty.
     * 
     * @param chosen The new difficulty.
     * @return The choices, the other ones unchanged.
     */
    SettingsChoices with(Difficulty chosen)
    {
        return new SettingsChoices(units, rideView, chosen, timing, paddle, volume, language);
    }

    /**
     * Change the help for the timed actions.
     * 
     * @param chosen The new help.
     * @return The choices, the other ones unchanged.
     */
    SettingsChoices with(TimingAid chosen)
    {
        return new SettingsChoices(units, rideView, difficulty, chosen, paddle, volume, language);
    }

    /**
     * Change how the player paddles.
     * 
     * @param chosen The new way.
     * @return The choices, the other ones unchanged.
     */
    SettingsChoices with(PaddleOption chosen)
    {
        return new SettingsChoices(units, rideView, difficulty, timing, chosen, volume, language);
    }

    /**
     * Change how loud the game is.
     * 
     * @param chosen The new volume.
     * @return The choices, the other ones unchanged.
     */
    SettingsChoices with(SoundVolume chosen)
    {
        return new SettingsChoices(units, rideView, difficulty, timing, paddle, chosen, language);
    }

    /**
     * Change the language.
     * 
     * @param chosen The new language.
     * @return The choices, the other ones unchanged.
     */
    SettingsChoices with(Language chosen)
    {
        return new SettingsChoices(units, rideView, difficulty, timing, paddle, volume, chosen);
    }
}
