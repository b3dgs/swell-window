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
package com.b3dgs.swellwindow.paddle;

import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.waves.PaddleWave;

/**
 * How the surfer went through a broken wave.
 * 
 * @param state What it did: {@link SurferState#DIVING}, {@link SurferState#BAILING} or {@link SurferState#TUMBLING}.
 * @param quality The quality of the press, from over 0 to 1, 0 for a tumble.
 * @param wave The wave.
 */
public record PaddleResult(SurferState state, double quality, PaddleWave wave)
{
    /**
     * Check if the wave was passed.
     * 
     * @return <code>true</code> if passed, <code>false</code> if it took the surfer.
     */
    public boolean isPassed()
    {
        return state != SurferState.TUMBLING;
    }

    /**
     * Get the energy it cost.
     * 
     * @return The energy, in points.
     */
    public double energy()
    {
        final double part = switch (state)
        {
            case DIVING -> Curve.mix(EnergyTuning.ENERGY_DIVE_POOR, EnergyTuning.ENERGY_DIVE_BEST, quality);
            case BAILING -> EnergyTuning.ENERGY_BAIL;
            default -> 1.0;
        };
        return part * wave.tumbleEnergy();
    }

    /**
     * Get the time it lasts from the front on.
     * 
     * @return The time, in seconds.
     */
    public double seconds()
    {
        return switch (state)
        {
            case DIVING -> Tuning.PASS_DIVE_SECONDS;
            case BAILING -> Tuning.PASS_BAIL_SECONDS;
            default -> wave.tumbleSeconds();
        };
    }
}
