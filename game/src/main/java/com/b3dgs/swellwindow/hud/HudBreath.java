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

import com.b3dgs.swellwindow.body.Breath;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * The breath the interface shows, that flashes for {@link ScreenTuning#HUD_FLASH_SECONDS} when it gets short, then as
 * long as it is in its danger zone.
 */
final class HudBreath
{
    /** The part left, from 0 to 1. */
    private double level = 1.0;
    /** If it is short. */
    private boolean low;
    /** If it is in the danger zone. */
    private boolean danger;
    /** Time left to flash, in seconds. */
    private double left;

    /**
     * Create with a full breath.
     */
    HudBreath()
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
        final Breath breath = surfer.getEnergy().getBreath();
        final boolean before = low;
        level = breath.getLevel() / breath.getSize();
        low = breath.isShort();
        danger = breath.isDanger();
        left = Math.max(0.0, left - stepSeconds);
        if (low && !before || danger && left <= 0.0)
        {
            left = ScreenTuning.HUD_FLASH_SECONDS;
        }
    }

    /**
     * Get the part left.
     * 
     * @return The part, from 0 to 1.
     */
    double getLevel()
    {
        return level;
    }

    /**
     * Check if the breath is short.
     * 
     * @return <code>true</code> if short, in the danger zone too.
     */
    boolean isLow()
    {
        return low;
    }

    /**
     * Check if the breath is in its danger zone.
     * 
     * @return <code>true</code> if so.
     */
    boolean isDanger()
    {
        return danger;
    }

    /**
     * Check if the bar is lit.
     * 
     * @return <code>true</code> if lit, <code>false</code> between two flashes or without any.
     */
    boolean isLit()
    {
        return left % ScreenTuning.HUD_BLINK_SECONDS >= ScreenTuning.HUD_BLINK_SECONDS / 2.0;
    }
}
