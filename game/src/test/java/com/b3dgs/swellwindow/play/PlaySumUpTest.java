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
package com.b3dgs.swellwindow.play;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.input.TouchScreen;
import com.b3dgs.swellwindow.log.LogScript;
import com.b3dgs.swellwindow.screen.report.SumUp;

/**
 * Test the sum-up of a session in the whole game (REQ-18): after each kind of session, for each input.
 */
final class PlaySumUpTest
{
    /** Longest time until all is there, in seconds. */
    private static final double LONGEST = 4.0;

    /**
     * Get the sum-up shown.
     * 
     * @param robot The game.
     * @return The sum-up.
     */
    private static SumUp get(PlayRobot robot)
    {
        return robot.play.getScreens().getSumUp().orElseThrow();
    }

    /**
     * Test that a session of a game tells what it gave before the calendar, already saved: complete within seconds, it
     * waits for the player, whose press goes on and does nothing else.
     * 
     * @param key The key or the button.
     */
    @ParameterizedTest
    @ValueSource(ints = {Key.SPACE, Key.ENTER, Key.ESCAPE, PointerButton.LEFT})
    void testCareer(int key)
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.surf(Slot.DAWN);
            robot.stay();
            robot.getSession().getTally().add(LogScript.ride(1.8, 60.0, 2));
            robot.ask();
            robot.arrive();
            assertEquals(FlowScreen.CALENDAR, robot.flow.getScreen());
            assertTrue(robot.flow.getCareer().orElseThrow().isSessionDone());
            robot.step((int) (LONGEST * Game.RATE));
            assertTrue(get(robot).isReady());
            assertTrue(get(robot).getScore() > 0);
            assertTrue(get(robot).getCanvas().getTexts().contains("A session to remember!"));
            robot.press(key);
            assertFalse(robot.play.getScreens().getSumUp().isPresent());
            robot.step(Game.RATE);
            assertEquals(FlowScreen.CALENDAR, robot.flow.getScreen());
        }
    }

    /**
     * Test that a quick session tells its numbers before the menu, without any experience, and that a finger shows all
     * at once, then goes on.
     */
    @Test
    void testQuick()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.quick();
            robot.stay();
            robot.ask();
            robot.arrive();
            assertEquals(FlowScreen.MENU, robot.flow.getScreen());
            assertFalse(get(robot).isReady());
            final TouchScreen screen = new TouchScreen(robot.input);
            screen.touch(0, 100.0, 100.0);
            robot.step(1);
            screen.lift(0);
            robot.step(1);
            assertTrue(get(robot).isReady());
            assertEquals(0, get(robot).getScore());
            screen.touch(0, 100.0, 100.0);
            robot.step(1);
            screen.lift(0);
            robot.step(1);
            assertFalse(robot.play.getScreens().getSumUp().isPresent());
            assertEquals(FlowScreen.MENU, robot.flow.getScreen());
        }
    }
}
