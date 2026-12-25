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
package com.b3dgs.swellwindow.ride;

import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.TimingAid;

/**
 * What the player asks in a step while paddling for a wave or riding it (REQ-16). A move out of its range is brought
 * back to it.
 * 
 * @param moveX The move asked alongshore, from -1 to 1, as on the beach: positive toward the positive {@code x}.
 * @param moveY The move asked across the shore, from -1 to 1, positive toward the ocean, which is up the face.
 * @param act <code>true</code> if the timed press went down in this step.
 * @param paddle <code>true</code> if the repeated press went down in this step.
 * @param aid The help the player asks for its timed actions.
 * @param burst The burst left for a manoeuvre, in points of the real difficulty.
 */
public record RideInput(double moveX, double moveY, boolean act, boolean paddle, TimingAid aid, double burst)
{
    /** Nothing asked. */
    public static final RideInput NONE = new RideInput(0.0, 0.0, false, false);

    /**
     * Create an input.
     * 
     * @throws IllegalArgumentException If a move or the burst is not finite, or the burst negative.
     */
    public RideInput
    {
        Check.positive(burst, "burst");
        moveX = Curve.clamp(Check.finite(moveX, "moveX"), -1.0, 1.0);
        moveY = Curve.clamp(Check.finite(moveY, "moveY"), -1.0, 1.0);
    }

    /**
     * Create an input of a surfer whose burst is full.
     * 
     * @param moveX The move asked alongshore, from -1 to 1.
     * @param moveY The move asked across the shore, from -1 to 1, positive toward the ocean.
     * @param act <code>true</code> if the timed press went down in this step.
     * @param paddle <code>true</code> if the repeated press went down in this step.
     * @param aid The help the player asks for its timed actions.
     * @throws IllegalArgumentException If a move is not finite.
     */
    public RideInput(double moveX, double moveY, boolean act, boolean paddle, TimingAid aid)
    {
        this(moveX, moveY, act, paddle, aid, EnergyTuning.BURST_TANK);
    }

    /**
     * Create an input without any help for the timed actions, of a surfer whose burst is full.
     * 
     * @param moveX The move asked alongshore, from -1 to 1.
     * @param moveY The move asked across the shore, from -1 to 1, positive toward the ocean.
     * @param act <code>true</code> if the timed press went down in this step.
     * @param paddle <code>true</code> if the repeated press went down in this step.
     * @throws IllegalArgumentException If a move is not finite.
     */
    public RideInput(double moveX, double moveY, boolean act, boolean paddle)
    {
        this(moveX, moveY, act, paddle, TimingAid.NORMAL);
    }
}
