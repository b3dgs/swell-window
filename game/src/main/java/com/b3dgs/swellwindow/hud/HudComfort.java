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

import com.b3dgs.swellwindow.body.Comfort;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * The comfort the interface shows, that flashes for {@link ScreenTuning#HUD_FLASH_SECONDS} when it leaves its band.
 */
final class HudComfort
{
    /** The value, from -1 for the coldest to 1 for the hottest. */
    private double value;
    /** If the value is out of the band. */
    private boolean out;
    /** Time left to flash, in seconds. */
    private double left;

    /**
     * Create at the best value.
     */
    HudComfort()
    {
        super();
    }

    /**
     * Follow the player for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param surfer The player.
     */
    void update(double stepSeconds, Surfer surfer)
    {
        final Comfort comfort = surfer.getComfort();
        final boolean before = out;
        value = comfort.getValue();
        out = comfort.isCold() || comfort.isHot();
        left = Math.max(0.0, left - stepSeconds);
        if (out && !before)
        {
            left = ScreenTuning.HUD_FLASH_SECONDS;
        }
    }

    /**
     * Get the value.
     * 
     * @return The value, from -1 for the coldest to 1 for the hottest.
     */
    double getValue()
    {
        return value;
    }

    /**
     * Check if the end of the bar the value is in is lit.
     * 
     * @return <code>true</code> if lit, <code>false</code> between two flashes or without any.
     */
    boolean isLit()
    {
        return left % ScreenTuning.HUD_BLINK_SECONDS >= ScreenTuning.HUD_BLINK_SECONDS / 2.0;
    }
}
