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

import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * The buttons of the touch screen, side by side in the lower right of the frame, under a thumb. The one pressed again
 * and again is in the corner.
 */
public enum TouchButton
{
    /** The timed press. */
    ACT(2),
    /** The repeated press. */
    PADDLE(1);

    /** How far over the buttons, and beside them, a finger presses them, in pixels. */
    static final double REACH = 64.0;

    /** The place in the frame, in pixels. */
    private final ScreenArea area;

    /**
     * Create a button.
     * 
     * @param rank The number of the button from the right of the frame, from 1.
     */
    TouchButton(int rank)
    {
        final int pitch = ScreenTuning.HUD_BUTTON + ScreenTuning.HUD_BUTTON_GAP;
        area = new ScreenArea(Tuning.VIEW_WIDTH - rank * pitch,
                              Tuning.VIEW_HEIGHT - pitch,
                              ScreenTuning.HUD_BUTTON,
                              ScreenTuning.HUD_BUTTON);
    }

    /**
     * Get the place of the button.
     * 
     * @return The place in the frame, in pixels.
     */
    public ScreenArea getArea()
    {
        return area;
    }

    /**
     * Check if a finger that lands at a place presses the button: on it, around it
     * closer to it than to the other one, or beside the picture from it.
     * 
     * @param x The column of the frame, in pixels.
     * @param y The row of the frame, in pixels.
     * @return <code>true</code> if pressed.
     */
    boolean isAt(double x, double y)
    {
        final double half = ScreenTuning.HUD_BUTTON_GAP / 2.0;
        final boolean last = this == PADDLE;
        final double left = area.x() - (last ? half : REACH);
        final double right = last ? Double.POSITIVE_INFINITY : area.x() + area.width() + half;
        return x >= left && x < right && y >= area.y() - REACH;
    }
}
