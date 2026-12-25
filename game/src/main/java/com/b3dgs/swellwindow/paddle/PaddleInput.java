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

import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.TimingAid;

/**
 * What the player asks in a step, and the waves around it.
 * 
 * @param moveX The move asked alongshore, brought back from -1 to 1.
 * @param moveY The move asked across the shore, positive toward the ocean, brought back from -1 to 1.
 * @param act <code>true</code> if the action {@code act} went down in this step. Held, it is not a press.
 * @param paddle <code>true</code> if the action {@code paddle} went down in this step. Held, it is not a press.
 * @param waves The broken waves of the session.
 * @param played The time at the end of the step, in seconds as played since the start of the session. A time before the
 *            one of the last step tells another session, whose waves are all new.
 * @param factor The factor of the difficulty of a wave, 1 for none: what the board, the gear and the level will change.
 * @param aid The help the player asks for its timed actions.
 */
public record PaddleInput(double moveX,
                          double moveY,
                          boolean act,
                          boolean paddle,
                          PaddleWaves waves,
                          double played,
                          double factor,
                          TimingAid aid)
{
    /**
     * Create an input.
     * 
     * @throws IllegalArgumentException If a value is not finite, or the factor negative.
     */
    public PaddleInput
    {
        moveX = Curve.clamp(Check.finite(moveX, "moveX"), -1.0, 1.0);
        moveY = Curve.clamp(Check.finite(moveY, "moveY"), -1.0, 1.0);
        Check.finite(played, "played");
        Check.positive(factor, "factor");
    }

    /**
     * Create an input without any help for the timed actions.
     * 
     * @param moveX The move asked alongshore.
     * @param moveY The move asked across the shore, positive toward the ocean.
     * @param act <code>true</code> if the action {@code act} went down in this step.
     * @param paddle <code>true</code> if the action {@code paddle} went down in this step.
     * @param waves The broken waves of the session.
     * @param played The time at the end of the step, in seconds as played since the start of the session.
     * @param factor The factor of the difficulty of a wave, 1 for none.
     * @throws IllegalArgumentException If a value is not finite, or the factor negative.
     */
    public PaddleInput(double moveX,
                       double moveY,
                       boolean act,
                       boolean paddle,
                       PaddleWaves waves,
                       double played,
                       double factor)
    {
        this(moveX, moveY, act, paddle, waves, played, factor, TimingAid.NORMAL);
    }

    /**
     * Get a move without any press nor wave.
     * 
     * @param moveX The move asked alongshore.
     * @param moveY The move asked across the shore, positive toward the ocean.
     * @return The input.
     * @throws IllegalArgumentException If a value is not finite.
     */
    public static PaddleInput move(double moveX, double moveY)
    {
        return new PaddleInput(moveX, moveY, false, false, PaddleWaves.NONE, 0.0, 1.0);
    }
}
