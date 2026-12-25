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
package com.b3dgs.swellwindow.common;

/**
 * The help a player asks for the timed actions (REQ-16), chosen in the options and read at the start of each action.
 */
public enum TimingAid
{
    /** None: the actions as they are. */
    NORMAL(1.0, 1.0),
    /** A wider window, and a slower cursor where nothing but the player waits for it. */
    WIDE(AidTuning.AID_WINDOW, AidTuning.AID_SLOW),
    /** The same, and the dive under a broken wave goes by itself. */
    AUTOMATIC(AidTuning.AID_WINDOW, AidTuning.AID_SLOW);

    /** The factor of the width of the window. */
    private final double window;
    /** The factor of the time of the cursor. */
    private final double slow;

    /**
     * Create an aid.
     * 
     * @param window The factor of the width of the window.
     * @param slow The factor of the time of the cursor.
     */
    TimingAid(double window, double slow)
    {
        this.window = window;
        this.slow = slow;
    }

    /**
     * Get the factor of the width of the window on the gauge.
     * 
     * @return The factor, 1 without help.
     */
    public double getWindow()
    {
        return window;
    }

    /**
     * Get the factor of the time of the cursor of a take-off and of a manoeuvre. The one of a dive is not slowed: from
     * its start, the surfer keeps its line.
     * 
     * @return The factor, 1 without help.
     */
    public double getSlow()
    {
        return slow;
    }

    /**
     * Check if a dive goes without any press.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isDiving()
    {
        return this == AUTOMATIC;
    }
}
