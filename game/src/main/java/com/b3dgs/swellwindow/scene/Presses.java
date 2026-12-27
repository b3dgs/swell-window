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
import com.b3dgs.swellwindow.common.TimingAid;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.input.MouseWatch;
import com.b3dgs.swellwindow.input.PaddleRepeat;
import com.b3dgs.swellwindow.input.TouchButton;
import com.b3dgs.swellwindow.input.TouchButtons;
import com.b3dgs.swellwindow.settings.PaddleOption;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.surfer.view.BeachView;

/**
 * The presses of the player (REQ-16), with its keys, its mouse or its fingers, and with the aids it chose.
 */
final class Presses
{
    /** The input of the player. */
    private final InputState input;
    /** The fingers on the screen. */
    private final TouchButtons buttons;
    /** The mouse. */
    private final MouseWatch mouse;
    /** The repeated press. */
    private final PaddleRepeat repeat = new PaddleRepeat();
    /** The help for the timed actions. */
    private TimingAid timing = TimingAid.NORMAL;
    /** If the paddle is held instead of tapped. */
    private boolean held;
    /** If the timed press went down in the step. */
    private boolean act;
    /** If a repeated press counts in the step. */
    private boolean paddle;

    /**
     * Create without any press nor aid.
     * 
     * @param input The input of the player, advanced at each step before {@link #update(double, boolean, boolean)}.
     */
    Presses(InputState input)
    {
        super();
        this.input = input;
        buttons = new TouchButtons(input);
        mouse = new MouseWatch(input);
    }

    /**
     * Take the aids the player chose in the options, from the next step on.
     * 
     * @param settings The choices.
     */
    void follow(Settings settings)
    {
        timing = settings.getTiming();
        held = settings.getPaddle() == PaddleOption.HOLD;
    }

    /**
     * Read a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param inWater <code>true</code> if the player is in the water.
     * @param still <code>true</code> if the player looks at the sea from the sand: its presses are for the lookout.
     */
    void update(double stepSeconds, boolean inWater, boolean still)
    {
        mouse.update(stepSeconds, buttons.isTouch());
        buttons.setMouse(mouse.isUsed());
        buttons.update(inWater);
        act = !still && (input.wasPressed(Controls.ACT) || buttons.wasPressed(TouchButton.ACT));
        final boolean pressed = input.wasPressed(Controls.PADDLE) || buttons.wasPressed(TouchButton.PADDLE);
        final boolean down = input.isDown(Controls.PADDLE) || buttons.isHeld(TouchButton.PADDLE);
        paddle = repeat.update(stepSeconds, pressed && !still, held && down && !still);
    }

    /**
     * Look far out, or come back, as the wheel, the keys or two fingers ask in the step.
     * 
     * @param view The view.
     */
    void look(BeachView view)
    {
        if (input.wasPressed(Controls.FAR) || buttons.wasFarAsked())
        {
            view.lookFar();
        }
        if (input.wasPressed(Controls.NEAR) || buttons.wasNearAsked())
        {
            view.lookNear();
        }
    }

    /**
     * Check if the timed press went down in the step.
     * 
     * @return <code>true</code> if so.
     */
    boolean isAct()
    {
        return act;
    }

    /**
     * Check if a repeated press counts in the step.
     * 
     * @return <code>true</code> if so.
     */
    boolean isPaddle()
    {
        return paddle;
    }

    /**
     * Get the fingers on the screen, read at each step here.
     * 
     * @return The fingers and the buttons.
     */
    TouchButtons getButtons()
    {
        return buttons;
    }

    /**
     * Get the help for the timed actions.
     * 
     * @return The aid.
     */
    TimingAid getTiming()
    {
        return timing;
    }

    /**
     * Check if the player plays with a mouse.
     * 
     * @return <code>true</code> for a moment after a press of its buttons.
     */
    boolean isMouse()
    {
        return mouse.isUsed();
    }
}
