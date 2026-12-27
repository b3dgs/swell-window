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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.input.Action;
import com.b3dgs.lionengine.input.GamepadAxis;
import com.b3dgs.lionengine.input.GamepadButton;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.Utility;

/**
 * Test {@link Controls} and its bindings file.
 */
final class ControlsTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-9;

    /** The input. */
    private final InputState input = Controls.create(Game.createResources());

    /**
     * Assert that a button gives a value to an action while held, and nothing to the other one.
     * 
     * @param code The code of the button.
     * @param action The action.
     * @param value The value.
     */
    private void assertMove(int code, Action action, double value)
    {
        final Action other = action == Controls.MOVE_X ? Controls.MOVE_Y : Controls.MOVE_X;
        input.press(code);
        input.advance();
        assertEquals(value, input.getValue(action), PRECISION);
        assertEquals(0.0, input.getValue(other), PRECISION);
        input.release(code);
        input.advance();
        assertEquals(0.0, input.getValue(action), PRECISION);
    }

    /**
     * Test the constructor.
     * 
     * @throws ReflectiveOperationException If the constructor is not found.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        Utility.assertConstructorPrivate(Controls.class);
    }

    /**
     * Test that the file binds every action of the game.
     */
    @Test
    void testActions()
    {
        assertEquals(List.of("move_x", "move_y", "point", "quit", "act", "paddle", "view", "far", "near"),
                     Controls.ACTIONS.stream().map(Action::name).toList());
        for (final Action action : Controls.ACTIONS)
        {
            assertTrue(input.getBindings().contains(action), action.name());
            assertTrue(input.getBindings().getCodes(action).length > 0, action.name());
        }
    }

    /**
     * Test the moves of the keys and of the directional pad.
     */
    @Test
    void testMoveButtons()
    {
        assertMove(Key.LEFT, Controls.MOVE_X, -1.0);
        assertMove(Key.RIGHT, Controls.MOVE_X, 1.0);
        assertMove(Key.UP, Controls.MOVE_Y, 1.0);
        assertMove(Key.DOWN, Controls.MOVE_Y, -1.0);
        assertMove(Key.A, Controls.MOVE_X, -1.0);
        assertMove(Key.D, Controls.MOVE_X, 1.0);
        assertMove(Key.W, Controls.MOVE_Y, 1.0);
        assertMove(Key.S, Controls.MOVE_Y, -1.0);
        assertMove(GamepadButton.DPAD_LEFT, Controls.MOVE_X, -1.0);
        assertMove(GamepadButton.DPAD_RIGHT, Controls.MOVE_X, 1.0);
        assertMove(GamepadButton.DPAD_UP, Controls.MOVE_Y, 1.0);
        assertMove(GamepadButton.DPAD_DOWN, Controls.MOVE_Y, -1.0);
    }

    /**
     * Test the moves of the left stick, whose axis across goes down.
     */
    @Test
    void testMoveStick()
    {
        input.setAxis(GamepadAxis.LEFT_X, -1.0);
        input.advance();
        assertEquals(-1.0, input.getValue(Controls.MOVE_X), PRECISION);

        input.setAxis(GamepadAxis.LEFT_X, 0.0);
        input.setAxis(GamepadAxis.LEFT_Y, -1.0);
        input.advance();
        assertEquals(0.0, input.getValue(Controls.MOVE_X), PRECISION);
        assertEquals(1.0, input.getValue(Controls.MOVE_Y), PRECISION);
    }

    /**
     * Test what looks far out and what comes back: a key, a button of the gamepad and a way of the wheel for each. A
     * notch of the wheel is pressed for a step, and is not its button.
     */
    @Test
    void testFar()
    {
        for (final int code : new int[] {Key.C, GamepadButton.LEFT_SHOULDER, PointerButton.WHEEL_DOWN})
        {
            input.press(code);
            input.release(code);
            input.advance();
            assertTrue(input.wasPressed(Controls.FAR));
            assertFalse(input.wasPressed(Controls.NEAR));
            assertFalse(input.wasPressed(Controls.PADDLE) || input.wasPressed(Controls.VIEW));
            input.advance();
            assertFalse(input.wasPressed(Controls.FAR));
        }
        for (final int code : new int[] {Key.X, GamepadButton.RIGHT_SHOULDER, PointerButton.WHEEL_UP})
        {
            input.press(code);
            input.release(code);
            input.advance();
            assertTrue(input.wasPressed(Controls.NEAR));
            assertFalse(input.wasPressed(Controls.FAR));
        }
        input.press(PointerButton.MIDDLE);
        input.advance();
        assertTrue(input.wasPressed(Controls.PADDLE));
        assertFalse(input.wasPressed(Controls.FAR));
    }

    /**
     * Test the pointer, and the keys and the button that go back.
     */
    @Test
    void testPointAndQuit()
    {
        input.press(PointerButton.LEFT);
        input.advance();
        assertTrue(input.isDown(Controls.POINT));
        assertFalse(input.wasPressed(Controls.QUIT));

        input.press(Key.ESCAPE);
        input.advance();
        assertTrue(input.wasPressed(Controls.QUIT));
        assertFalse(input.wasPressed(Controls.ACT));
        input.release(Key.ESCAPE);
        input.advance();
        assertPresses(Controls.QUIT, List.of(Key.ESCAPE, Key.BACK, GamepadButton.B));
    }

    /**
     * Assert that each button presses an action, once while held.
     * 
     * @param action The action.
     * @param codes The codes of the buttons.
     */
    private void assertPresses(Action action, List<Integer> codes)
    {
        for (final Integer code : codes)
        {
            input.press(code.intValue());
            input.advance();
            assertTrue(input.wasPressed(action));
            input.advance();
            assertFalse(input.wasPressed(action));
            input.release(code.intValue());
            input.advance();
            assertFalse(input.isDown(action));
        }
    }

    /**
     * Test the keys and the button that confirm, those that paddle faster, near the arrows and near WASD, and those that
     * switch the view of a ride. The mouse alone has a button for each.
     */
    @Test
    void testPresses()
    {
        assertPresses(Controls.ACT, List.of(Key.ENTER, Key.SPACE, GamepadButton.A, PointerButton.RIGHT));
        assertPresses(Controls.PADDLE,
                      List.of(Key.F, Key.CONTROL_RIGHT, GamepadButton.X, PointerButton.MIDDLE));
        assertPresses(Controls.VIEW, List.of(Key.V, GamepadButton.Y, PointerButton.MIDDLE));
    }
}
