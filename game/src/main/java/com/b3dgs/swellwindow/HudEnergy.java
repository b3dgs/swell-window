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
package com.b3dgs.swellwindow;

import java.util.Optional;

/**
 * The energy the interface shows, and what the last wave cost, that flashes for {@link Tuning#HUD_FLASH_SECONDS}.
 */
final class HudEnergy
{
    /** The part of the tank left, from 0 to 1. */
    private double level = 1.0;
    /** The part of the tank the last wave cost, from 0 to 1. */
    private double cost;
    /** Time left to show it, in seconds. */
    private double left;
    /** The last wave met. */
    private Optional<PaddleResult> last = Optional.empty();

    /**
     * Create with a full tank.
     */
    HudEnergy()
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
        final Energy energy = surfer.getEnergy();
        final Optional<PaddleResult> pass = surfer.getLastPass();
        final double before = level;
        level = energy.getLevel() / energy.getSize();
        left = Math.max(0.0, left - stepSeconds);
        if (!pass.equals(last))
        {
            last = pass;
            // no more than what was left
            cost = Math.max(0.0, before - level);
            left = Tuning.HUD_FLASH_SECONDS;
        }
    }

    /**
     * Get the level.
     * 
     * @return The part of the tank left, from 0 to 1.
     */
    double getLevel()
    {
        return level;
    }

    /**
     * Get what flashes.
     * 
     * @return The part of the tank the last wave cost, from 0 to 1, 0 once shown.
     */
    double getCost()
    {
        return left > 0.0 ? cost : 0.0;
    }

    /**
     * Check if what flashes is lit.
     * 
     * @return <code>true</code> if lit, <code>false</code> between two flashes or without any.
     */
    boolean isLit()
    {
        return left % Tuning.HUD_BLINK_SECONDS >= Tuning.HUD_BLINK_SECONDS / 2.0;
    }
}
