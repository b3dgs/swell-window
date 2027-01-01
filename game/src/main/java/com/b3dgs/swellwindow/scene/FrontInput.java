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
package com.b3dgs.swellwindow.scene;

import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.front.FrontTuning;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.input.TouchButton;
import com.b3dgs.swellwindow.input.TouchButtons;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideInput;

/**
 * What the player asks while it sees its ride from the front (REQ-16). The keys and the stick ask the same as from
 * above: right is the right of both pictures, and up is the ocean from above, the lip from the front. So does the stick
 * under a thumb. The mouse differs, as no place of the beach is under it: the surfer goes to the height of the pointer
 * on the face, so that a pointer that goes up and down makes it pump, and slows down with the pointer behind it.
 */
final class FrontInput
{
    /** The input. */
    private final InputState input;
    /** The fingers and the mouse. */
    private final TouchButtons buttons;

    /**
     * Create the reading of the input.
     * 
     * @param input The input of the player, advanced at each step before {@link #read(FrontView)}.
     * @param buttons The fingers and the mouse, read at each step before {@link #read(FrontView)}.
     */
    FrontInput(InputState input, TouchButtons buttons)
    {
        super();
        this.input = input;
        this.buttons = buttons;
    }

    /**
     * Read the move of a step. The presses are the same in both views, so they are not read here.
     * 
     * @param view The view, started.
     * @return The move the player asks along the wave and up the face, without any press.
     */
    RideInput read(FrontView view)
    {
        double moveX = input.getValue(Controls.MOVE_X);
        double moveY = input.getValue(Controls.MOVE_Y);
        if (Facing.isZero(moveX, moveY))
        {
            moveX = buttons.getStick().getMoveX();
            moveY = buttons.getStick().getMoveY();
        }
        final int pointer = buttons.isTouch() ? TouchButtons.NONE : buttons.getLeader();
        if (Facing.isZero(moveX, moveY) && pointer != TouchButtons.NONE)
        {
            moveX = getMove(input.getPointerX(pointer) - view.getColumn(), FrontTuning.POINT_ALONG);
            moveY = getMove(view.getRow() - input.getPointerY(pointer), FrontTuning.POINT_UP);
        }
        return new RideInput(moveX, moveY, false, false);
    }

    /**
     * Check if the player switches the view of its ride. The button of the touch screen and the one of the wheel of the
     * mouse are those of the paddle, which has nothing to do in a ride: not at its start, where the last taps of the
     * paddle still come.
     * 
     * @param ride The ride.
     * @return <code>true</code> if the action went down in the step.
     */
    boolean isSwitching(Ride ride)
    {
        final boolean button = buttons.wasPressed(TouchButton.PADDLE);
        final boolean paddle = button || input.wasPressed(Controls.PADDLE);
        final boolean late = ride.getTime() > FrontTuning.SWITCH_SECONDS;
        return (button || input.wasPressed(Controls.VIEW)) && (late || !paddle);
    }

    /**
     * Get the move asked by the way from the surfer to a pointer.
     * 
     * @param away The way, in pixels of the frame.
     * @param full The way that asks a full move, in pixels of the frame.
     * @return The move, from -1 to 1, 0 close to the surfer.
     */
    private static double getMove(double away, double full)
    {
        return Math.abs(away) < FrontTuning.POINT_REST ? 0.0 : Curve.clamp(away / full, -1.0, 1.0);
    }
}
