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

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * Test {@link MouseWatch}.
 */
final class MouseWatchTest
{
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;

    /** The input. */
    private final InputState input = Controls.create(Game.createResources());
    /** The watch. */
    private final MouseWatch mouse = new MouseWatch(input);

    /**
     * Run steps.
     * 
     * @param seconds The time, in seconds.
     * @param touch If the pointer is a finger.
     */
    private void run(double seconds, boolean touch)
    {
        for (int step = 0; step < seconds * Game.RATE; step++)
        {
            input.advance();
            mouse.update(STEP, touch);
        }
    }

    /**
     * Test that a mouse moved or a key tells nothing, and that each button of the mouse does for a moment, as long as
     * the one that leads is held.
     */
    @Test
    void testMouse()
    {
        run(STEP, false);
        assertFalse(mouse.isUsed());
        input.setPointer(0, 300.0, 200.0, true);
        input.press(Key.SPACE);
        run(STEP, false);
        assertFalse(mouse.isUsed());
        input.release(Key.SPACE);
        for (final int button : new int[] {PointerButton.LEFT, PointerButton.RIGHT, PointerButton.MIDDLE})
        {
            input.press(button);
            run(STEP, false);
            assertTrue(mouse.isUsed());
            input.release(button);
            run(ScreenTuning.MOUSE_SECONDS - 0.1, false);
            assertTrue(mouse.isUsed());
            run(0.2, false);
            assertFalse(mouse.isUsed());
        }
        input.press(PointerButton.LEFT);
        run(2.0 * ScreenTuning.MOUSE_SECONDS, false);
        assertTrue(mouse.isUsed());
    }

    /**
     * Test that a turn of the wheel is no press of a button.
     */
    @Test
    void testWheel()
    {
        for (final int notch : new int[] {PointerButton.WHEEL_DOWN, PointerButton.WHEEL_UP})
        {
            input.press(notch);
            input.release(notch);
            run(STEP, false);
            assertFalse(MouseWatch.isPressed(input));
            assertFalse(mouse.isUsed());
        }
    }

    /**
     * Test that a finger is no mouse.
     */
    @Test
    void testFinger()
    {
        input.setPointer(0, 300.0, 200.0, true);
        input.press(PointerButton.LEFT);
        run(1.0, true);
        assertFalse(mouse.isUsed());
    }
}
