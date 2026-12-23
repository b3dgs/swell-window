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
package com.b3dgs.swellwindow.surfer;

import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * The steps of the surfer that depend only on the water under it: the speed on its feet and the state that follows.
 */
final class SurferSteps
{
    /**
     * Get the speed the player gives on its feet or in a transition.
     * 
     * @param state The state.
     * @param depth The depth of the water, in meters.
     * @return The speed of a full move, in meters per second.
     */
    static double feetSpeed(SurferState state, double depth)
    {
        final double own;
        if (state.isTransition() || depth >= Tuning.PLAYER_WADE_DEPTH)
        {
            own = Tuning.PLAYER_WADE_SPEED;
        }
        else
        {
            own = Tuning.PLAYER_WALK_SPEED;
        }
        return own;
    }

    /**
     * Get the state that follows one on the board.
     * 
     * @param depth The depth of the water, in meters.
     * @param still <code>true</code> if no move is asked, <code>false</code> else.
     * @return The state.
     */
    static SurferState afloat(double depth, boolean still)
    {
        final SurferState next;
        if (depth <= Tuning.PLAYER_EXIT_DEPTH)
        {
            next = SurferState.EXITING;
        }
        else
        {
            next = still ? SurferState.FLOATING : SurferState.PADDLING;
        }
        return next;
    }

    /**
     * Get the state that follows one on the feet.
     * 
     * @param depth The depth of the water, in meters.
     * @param still <code>true</code> if no move is asked, <code>false</code> else.
     * @return The state.
     */
    static SurferState onFeet(double depth, boolean still)
    {
        final SurferState next;
        if (depth >= Tuning.PLAYER_ENTRY_DEPTH)
        {
            next = SurferState.ENTERING;
        }
        else
        {
            next = still ? SurferState.STANDING : SurferState.WALKING;
        }
        return next;
    }

    /**
     * Private constructor.
     */
    private SurferSteps()
    {
        throw new UnsupportedOperationException();
    }
}
