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

import com.b3dgs.lionengine.input.InputCodes;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * Tells if the player plays with a mouse: one of its buttons is held, or was pressed a moment ago. A mouse that only
 * moves, pushed by the hand that plays on the keys, tells nothing.
 */
public final class MouseWatch
{
    /** The input of the player. */
    private final InputState input;
    /** Time left before the mouse is forgotten, in seconds. */
    private double left;

    /**
     * Create without any mouse yet.
     * 
     * @param input The input of the player, advanced at each step before {@link #update(double, boolean)}.
     */
    public MouseWatch(InputState input)
    {
        super();
        this.input = input;
    }

    /**
     * Follow the mouse for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param touch <code>true</code> if the pointer is a finger.
     */
    public void update(double stepSeconds, boolean touch)
    {
        final boolean used = input.isDown(Controls.POINT) || isPressed(input);
        left = used && !touch ? ScreenTuning.MOUSE_SECONDS : Math.max(0.0, left - stepSeconds);
    }

    /**
     * Check if a button of the mouse went down in the step. The engine gives a turn of the wheel as a press too: it is
     * none here.
     * 
     * @param input The input of the player.
     * @return <code>true</code> if so.
     */
    static boolean isPressed(InputState input)
    {
        final int code = input.getPressedCode();
        return InputCodes.isPointer(code) && code != PointerButton.WHEEL_UP && code != PointerButton.WHEEL_DOWN;
    }

    /**
     * Check if the player plays with a mouse.
     * 
     * @return <code>true</code> for a moment after its last press.
     */
    public boolean isUsed()
    {
        return left > 0.0;
    }
}
