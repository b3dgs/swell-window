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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.input.GamepadAxis;
import com.b3dgs.lionengine.input.GamepadButton;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.lionengine.ui.Direction;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.career.CareerCost;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.log.LogScript;
import com.b3dgs.swellwindow.screen.ScreenRobot;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.ui.ScreenArea;

/**
 * Test {@link ScreenInput} on the screens: a held direction, a gamepad, a mouse and a finger.
 */
final class ScreenInputTest
{
    /**
     * Test that a held direction moves once, then repeats.
     */
    @Test
    void testRepeat()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.newGame();
            robot.goToDays();
            robot.input.press(Key.RIGHT);
            robot.step();
            robot.step();
            assertEquals("day-1", robot.getFocus());
            for (int step = 0; step < Game.RATE; step++)
            {
                robot.step();
            }
            assertNotEquals("day-1", robot.getFocus());
            robot.input.release(Key.RIGHT);
            robot.step();
            final String focus = robot.getFocus();
            robot.step();
            assertEquals(focus, robot.getFocus());
        }
    }

    /**
     * Test that a direction held is ignored after a reset until it is let go, and that the others are not.
     */
    @Test
    void testReset()
    {
        final InputState state = Controls.create(Game.createResources());
        final ScreenInput input = new ScreenInput(state);
        state.press(Key.RIGHT);
        state.advance();
        assertTrue(input.read().isHeld(Direction.RIGHT));
        input.reset();
        for (int step = 0; step < Game.RATE; step++)
        {
            state.advance();
            assertFalse(input.read().isHeld(Direction.RIGHT));
        }
        state.press(Key.UP);
        state.advance();
        assertTrue(input.read().isHeld(Direction.UP));
        state.release(Key.UP);
        state.release(Key.RIGHT);
        state.advance();
        assertFalse(input.read().isHeld(Direction.RIGHT));
        state.press(Key.RIGHT);
        state.advance();
        assertTrue(input.read().isHeld(Direction.RIGHT));

        state.release(Key.RIGHT);
        state.setAxis(GamepadAxis.LEFT_X, 1.0);
        state.advance();
        final ScreenInput next = new ScreenInput(state);
        assertFalse(next.read().isHeld(Direction.RIGHT));
        state.setAxis(GamepadAxis.LEFT_X, -1.0);
        state.advance();
        assertTrue(next.read().isHeld(Direction.LEFT));
    }

    /**
     * Test the stick and the button of a gamepad.
     */
    @Test
    void testGamepad()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.input.setAxis(GamepadAxis.LEFT_Y, 0.3);
            robot.step();
            assertEquals("new-game", robot.getFocus());
            robot.input.setAxis(GamepadAxis.LEFT_Y, 1.0);
            robot.step();
            assertEquals("quick-session", robot.getFocus());
            robot.input.setAxis(GamepadAxis.LEFT_Y, 0.0);
            robot.step();
            robot.press(GamepadButton.A, GamepadButton.A);
            assertEquals(FlowScreen.SESSION, robot.flow.getScreen());
        }
    }

    /**
     * Test that a mouse gives the focus to what it goes over, and not at rest to a new screen under it.
     */
    @Test
    void testMouse()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.input.setPointer(0, 1.0, 1.0, true);
            robot.step();
            robot.point("quick-session");
            robot.step();
            assertEquals("quick-session", robot.getFocus());
            robot.press(Key.UP, Key.ENTER);
            assertEquals(FlowScreen.CALENDAR, robot.flow.getScreen());
            robot.step();
            assertEquals("slot-2", robot.getFocus());
            robot.point("day-3");
            robot.step();
            assertEquals("day-3", robot.getFocus());
        }
    }

    /**
     * Test that a mouse used during a session does not take the focus of the calendar once back over it.
     */
    @Test
    void testMouseAfterSession()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.input.setPointer(0, 1.0, 1.0, true);
            robot.step();
            robot.newGame();
            robot.click("slot-0");
            robot.point("day-3");
            final double x = robot.input.getPointerX(0);
            final double y = robot.input.getPointerY(0);
            robot.click("go-surfing");
            robot.input.setPointer(0, x, y, true);
            robot.input.advance();
            robot.flow.endSession(new CareerCost(1.0, 0.0), LogScript.count(600.0));
            robot.step();
            assertEquals("tab-calendar", robot.getFocus());
            robot.point("day-5");
            robot.step();
            assertEquals("day-5", robot.getFocus());
        }
    }

    /**
     * Test the taps of a touch screen, whose finger is out of it once lifted: in several steps, then within one.
     */
    @Test
    void testTap()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            final TouchScreen screen = new TouchScreen(robot.input);
            touch(robot, screen, "new-game");
            robot.step();
            robot.step();
            screen.lift(0);
            robot.step();
            assertEquals(FlowScreen.CALENDAR, robot.flow.getScreen());

            touch(robot, screen, "tab-equipment");
            screen.lift(0);
            robot.step();
            assertEquals(FlowScreen.EQUIPMENT, robot.flow.getScreen());
        }
    }

    /**
     * Put a finger on a widget.
     * 
     * @param robot The robot.
     * @param screen The touch screen.
     * @param id The identifier of the widget.
     */
    private static void touch(ScreenRobot robot, TouchScreen screen, String id)
    {
        final ScreenArea area = robot.screens.getView().getPage().getArea(id).orElseThrow();
        screen.touch(0, area.x() + area.width() / 2.0, area.y() + area.height() / 2.0);
    }

    /**
     * Test that a finger moves the focus by its press only, and that a press released elsewhere does nothing.
     */
    @Test
    void testFinger()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.point("quick-session");
            robot.input.press(PointerButton.LEFT);
            robot.step();
            assertEquals("quick-session", robot.getFocus());
            robot.assertReadable("pressed");
            robot.input.setPointer(0, 1.0, 1.0, true);
            robot.step();
            robot.input.release(PointerButton.LEFT);
            robot.step();
            assertEquals(FlowScreen.MENU, robot.flow.getScreen());
            assertEquals("quick-session", robot.getFocus());
        }
    }

    /**
     * Test that the right button of the mouse, an act on the waves, presses nothing on a screen.
     */
    @Test
    void testRightButton()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.point("options");
            robot.press(PointerButton.RIGHT);
            assertEquals("options", robot.getFocus());
            assertEquals(FlowScreen.MENU, robot.flow.getScreen());
            robot.press(Key.ENTER);
            assertEquals(FlowScreen.OPTIONS, robot.flow.getScreen());
        }
    }
}
