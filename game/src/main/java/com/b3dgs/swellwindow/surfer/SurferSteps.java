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

import com.b3dgs.swellwindow.body.Energy;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.GearUse;
import com.b3dgs.swellwindow.paddle.PaddleInput;
import com.b3dgs.swellwindow.paddle.PaddlePass;
import com.b3dgs.swellwindow.ride.RideTuning;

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

    /**
     * Check if the player goes to the shore, or waits turned to it.
     * 
     * @param input The input.
     * @param facing The side the player is turned to.
     * @return <code>true</code> if so.
     */
    static boolean isShoreward(PaddleInput input, Facing facing)
    {
        final Facing turned = Facing.isZero(input.moveX(), input.moveY()) ? facing
                                                                          : Facing.of(input.moveX(), input.moveY());
        return turned == Facing.DOWN || turned == Facing.DOWN_LEFT || turned == Facing.DOWN_RIGHT;
    }

    /**
     * Check if the player can start to paddle for what comes from the ocean: it does not go elsewhere.
     * 
     * @param input The input.
     * @param facing The side the player is turned to.
     * @return <code>true</code> if it goes to the shore, or waits.
     */
    static boolean isReady(PaddleInput input, Facing facing)
    {
        return Facing.isZero(input.moveX(), input.moveY()) || isShoreward(input, facing);
    }

    /**
     * Get what a move is divided by so that it is not longer than 1.
     * 
     * @param input The input.
     * @return The length of the move, 1 at least.
     */
    static double length(PaddleInput input)
    {
        return Math.max(1.0, Math.sqrt(input.moveX() * input.moveX() + input.moveY() * input.moveY()));
    }

    /**
     * Get the pace of the strokes for a wave, that follow the presses.
     * 
     * @param takeOff The take-off.
     * @return The pace, from 1 to {@link Tuning#SPRINT_FACTOR}.
     */
    static Double getStrokes(TakeOff takeOff)
    {
        final double part = Math.min(1.0, takeOff.getPace() / RideTuning.TAKEOFF_PADDLE_FAST);
        return Double.valueOf(Curve.mix(1.0, Tuning.SPRINT_FACTOR, part));
    }

    /**
     * Check if the player can paddle for a wave: on its board, no broken wave on it nor passed yet, some energy left.
     * 
     * @param state The state of the player.
     * @param pass The broken wave met, <code>null</code> for none.
     * @param energy The energy of the player.
     * @param gear The equipment in use.
     * @return <code>true</code> if so.
     */
    static boolean isFree(SurferState state, PaddlePass pass, Energy energy, GearUse gear)
    {
        final boolean alone = pass == null || pass.isComing() && pass.getResult() == null;
        return state.isAfloat() && alone && !energy.isExhausted() && gear.hasBoard();
    }
}
