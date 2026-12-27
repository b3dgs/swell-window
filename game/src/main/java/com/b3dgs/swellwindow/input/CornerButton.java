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

import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * A small button beside the compass, for a finger or for the mouse: it pauses the session, or looks from the sand.
 */
final class CornerButton
{
    /** Where a finger presses it: a little around it too. */
    private final ScreenArea near;
    /** If it is there. */
    private boolean shown;
    /** If it was pressed in the step. */
    private boolean pressed;
    /** The finger on it. */
    private int finger = TouchButtons.NONE;

    /**
     * Create a button that is not there.
     * 
     * @param area Its place on the screen.
     */
    CornerButton(ScreenArea area)
    {
        super();
        near = area.inset(-ScreenTuning.HUD_BUTTON_GAP / 2);
    }

    /**
     * Start a step.
     * 
     * @param allowed <code>true</code> if the session has it.
     * @param there <code>true</code> if it has its place on the screen now.
     */
    void start(boolean allowed, boolean there)
    {
        shown = allowed && there;
        pressed = false;
    }

    /**
     * Take a finger off it.
     * 
     * @param pointer The finger.
     */
    void forget(int pointer)
    {
        if (finger == pointer)
        {
            finger = TouchButtons.NONE;
        }
    }

    /**
     * Press it, if it is under a finger that landed.
     * 
     * @param pointer The finger.
     * @param x The column of the finger, in pixels.
     * @param y The row of the finger, in pixels.
     * @param stays <code>true</code> if the finger is still on the screen.
     */
    void press(int pointer, double x, double y, boolean stays)
    {
        if (shown && near.contains(x, y))
        {
            pressed = true;
            finger = stays ? pointer : TouchButtons.NONE;
        }
    }

    /**
     * Check if it is there.
     * 
     * @return <code>true</code> if it can be pressed, and has to be drawn.
     */
    boolean isShown()
    {
        return shown;
    }

    /**
     * Check if it went down in the step.
     * 
     * @return <code>true</code> if a finger or the mouse landed on it.
     */
    boolean wasPressed()
    {
        return pressed;
    }

    /**
     * Check if a finger is on it.
     * 
     * @param pointer The finger.
     * @return <code>true</code> if so.
     */
    boolean isUnder(int pointer)
    {
        return finger == pointer;
    }
}
