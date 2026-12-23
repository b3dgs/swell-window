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

import java.util.Arrays;

import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * The sprint (REQ-16): the rate of the presses over the last {@link Tuning#SPRINT_MEMORY_SECONDS}, which gives the
 * speed of the paddling.
 */
public final class PaddleSprint
{
    /** The age of the last presses, enough of them for the full sprint, in seconds. */
    private final double[] ages = new double[(int) Math.round(Tuning.SPRINT_RATE * Tuning.SPRINT_MEMORY_SECONDS)];
    /** The place of the oldest press. */
    private int oldest;

    /**
     * Create the sprint, without any press.
     */
    public PaddleSprint()
    {
        super();
        Arrays.fill(ages, Tuning.SPRINT_MEMORY_SECONDS);
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param pressed <code>true</code> if the action went down in this step. An action held is not a press.
     */
    public void update(double stepSeconds, boolean pressed)
    {
        for (int i = 0; i < ages.length; i++)
        {
            ages[i] += stepSeconds;
        }
        if (pressed)
        {
            ages[oldest] = 0.0;
            oldest = (oldest + 1) % ages.length;
        }
    }

    /**
     * Get the rate of the presses.
     * 
     * @return The rate, in presses per second, {@link Tuning#SPRINT_RATE} at most.
     */
    public double getRate()
    {
        int count = 0;
        for (final double age : ages)
        {
            if (age < Tuning.SPRINT_MEMORY_SECONDS)
            {
                count++;
            }
        }
        return count / Tuning.SPRINT_MEMORY_SECONDS;
    }

    /**
     * Get the factor of the paddling speed.
     * 
     * @return The factor, from 1 without a press to {@link Tuning#SPRINT_FACTOR}.
     */
    public double getFactor()
    {
        return Curve.mix(1.0, Tuning.SPRINT_FACTOR, Math.min(1.0, getRate() / Tuning.SPRINT_RATE));
    }
}
