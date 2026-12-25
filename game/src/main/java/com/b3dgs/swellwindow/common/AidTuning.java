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
 * The numbers of the aids of the options, beside those of {@link Tuning}, whose file is full. The design states none of
 * them: all are added by the review run, {@code PROPOSED}.
 */
public final class AidTuning
{
    /** Width of the window of a timed action with the aid, over the one of the player without it (REQ-16). */
    public static final double AID_WINDOW = 2.0;
    /** Time of the cursor of a take-off and of a manoeuvre with the aid, over the one without it (REQ-16). */
    public static final double AID_SLOW = 1.5;
    /**
     * Part of the way from the start of the window to the best moment at which a dive goes by itself, from 0 to 1
     * (REQ-13, REQ-16). In the middle it is a fair dive, that a good press of the player still beats.
     */
    public static final double AID_DIVE = 0.5;
    /** Presses that count for a second of the paddle held (REQ-16). The full sprint is {@link Tuning#SPRINT_RATE}. */
    public static final double AID_PADDLE_RATE = 4.0;

    /**
     * Private constructor.
     */
    private AidTuning()
    {
        throw new UnsupportedOperationException();
    }
}
