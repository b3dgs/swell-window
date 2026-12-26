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

import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.Tide;

/**
 * The conditions of the moment in a session, the numbers of the calendar: the player reads them in its units.
 * 
 * @param wind The speed of the wind, in knots.
 * @param height The height of the primary swell, in meters. A wave is often higher where it breaks.
 * @param tide The height of the tide over the lowest low water, in centimeters.
 * @param rising <code>true</code> if the tide rises, <code>false</code> if it falls.
 * @param period The period of the primary swell, in seconds.
 */
record HudConditions(double wind, double height, int tide, boolean rising, double period)
{
    /** Centimeters in a meter: the tide always moves, and nobody reads less. */
    private static final double CENTIMETERS = 100.0;

    /**
     * Get the conditions of a scene.
     * 
     * @param scene The scene.
     * @return The conditions, those of its wind and of its tide of the moment.
     */
    static HudConditions of(FirstScene scene)
    {
        final Swell swell = scene.getWaves().getConditions().primary();
        return new HudConditions(scene.getLight().getWind().speed(),
                                 swell.height(),
                                 (int) Math.round(Tide.height(scene.getTide()) * CENTIMETERS),
                                 Tide.isRising(scene.getWaves().getTideDate()),
                                 swell.period());
    }

    /**
     * Get the height of the tide.
     * 
     * @return The height over the lowest low water, in meters.
     */
    double getTide()
    {
        return tide / CENTIMETERS;
    }
}
