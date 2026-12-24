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

import java.util.Optional;

import com.b3dgs.swellwindow.body.EnergyTank;
import com.b3dgs.swellwindow.paddle.PaddleResult;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * The two energies the interface shows, with their marks, and what the last wave cost of the endurance, that flashes
 * for {@link ScreenTuning#HUD_FLASH_SECONDS}.
 */
final class HudEnergy
{
    /** The endurance, <code>null</code> before the first step. */
    private EnergyTank endurance;
    /** The burst, <code>null</code> before the first step. */
    private EnergyTank burst;
    /** The part of the endurance left, from 0 to 1. */
    private double level = 1.0;
    /** The part of the endurance the last wave cost, from 0 to 1. */
    private double cost;
    /** Time left to show it, in seconds. */
    private double left;
    /** The last wave met. */
    private Optional<PaddleResult> last = Optional.empty();

    /**
     * Create with full tanks.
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
        endurance = surfer.getEnergy().getEndurance();
        burst = surfer.getEnergy().getBurst();
        final Optional<PaddleResult> pass = surfer.getLastPass();
        final double before = level;
        level = endurance.getLevel() / endurance.getSize();
        left = Math.max(0.0, left - stepSeconds);
        if (!pass.equals(last))
        {
            last = pass;
            // no more than what was left
            cost = Math.max(0.0, before - level);
            left = ScreenTuning.HUD_FLASH_SECONDS;
        }
    }

    /**
     * Get the endurance.
     * 
     * @return The endurance, once followed.
     */
    EnergyTank getEndurance()
    {
        return endurance;
    }

    /**
     * Get the burst.
     * 
     * @return The burst, once followed.
     */
    EnergyTank getBurst()
    {
        return burst;
    }

    /**
     * Get what flashes.
     * 
     * @return The part of the endurance the last wave cost, from 0 to 1, 0 once shown.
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
        return left % ScreenTuning.HUD_BLINK_SECONDS >= ScreenTuning.HUD_BLINK_SECONDS / 2.0;
    }
}
