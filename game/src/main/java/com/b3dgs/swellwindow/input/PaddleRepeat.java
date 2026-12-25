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
package com.b3dgs.swellwindow.input;

import com.b3dgs.swellwindow.common.AidTuning;

/**
 * The repeated press of the paddle (REQ-16): each press of the player, and for one that chose to hold instead, as many
 * a second as {@link AidTuning#AID_PADDLE_RATE} while it is held.
 */
public final class PaddleRepeat
{
    /** Time from a press that counts to the next one, in seconds. */
    private static final double PERIOD = 1.0 / AidTuning.AID_PADDLE_RATE;
    /** Precision of this time. */
    private static final double EDGE = 1.0E-9;

    /** Time held since the last press that counted, in seconds. */
    private double since;

    /**
     * Create without any press.
     */
    public PaddleRepeat()
    {
        super();
    }

    /**
     * Read a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param pressed <code>true</code> if the paddle went down in the step.
     * @param held <code>true</code> if the paddle is down and counts again and again, <code>false</code> for a player
     *            that taps.
     * @return <code>true</code> if a press counts in the step.
     */
    public boolean update(double stepSeconds, boolean pressed, boolean held)
    {
        since = pressed || !held ? 0.0 : since + stepSeconds;
        final boolean again = since >= PERIOD - EDGE;
        if (again)
        {
            since -= PERIOD;
        }
        return pressed || again;
    }
}
