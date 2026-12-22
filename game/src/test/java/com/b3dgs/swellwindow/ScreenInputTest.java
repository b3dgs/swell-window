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
package com.b3dgs.swellwindow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.input.GamepadAxis;
import com.b3dgs.lionengine.input.GamepadButton;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.input.PointerButton;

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
            robot.press(GamepadButton.A);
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
            assertEquals("slot-0", robot.getFocus());
            robot.point("day-3");
            robot.step();
            assertEquals("day-3", robot.getFocus());
        }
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
}
