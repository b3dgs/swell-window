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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.lionengine.resources.MemoryProvider;
import com.b3dgs.lionengine.resources.SaveStore;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.career.CareerState;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.play.PlayRobot;
import com.b3dgs.swellwindow.save.SaveSlot;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.Strings;

/**
 * Test the whole game played, closed and started again over one storage (REQ-19).
 */
final class GameSaveTest
{
    /** The storage, the same for all the runs. */
    private final MemoryProvider storage = new MemoryProvider();
    /** What the storage refused. */
    private final List<String> told = new ArrayList<>();

    /**
     * Start the game.
     * 
     * @return The game, on its menu.
     */
    private PlayRobot start()
    {
        return new PlayRobot(Strings.REFERENCE,
                             new Flow(new Settings(),
                                      SaveSlot.open(new SaveStore(storage),
                                                    new Log((level, message, error) -> told.add(message.toString())))));
    }

    /**
     * Test that a game played goes on after a restart: the same day, its session done and its row there, then the beach
     * of the next day the same as without any restart.
     */
    @Test
    void testRestart()
    {
        final CareerState state;
        try (PlayRobot robot = start())
        {
            robot.surf(Slot.DAWN);
            robot.stay();
            robot.end();
            state = robot.flow.getCareer().orElseThrow().getState();
            assertTrue(state.log().getLast().orElseThrow().count().seconds() > 0.0);
        }
        final List<Double> beach = new ArrayList<>();
        try (PlayRobot robot = start())
        {
            assertEquals("continue", robot.play.getScreens().getView().getPage().getFocus().orElseThrow());
            robot.press(Key.ENTER);
            assertEquals(FlowScreen.CALENDAR, robot.flow.getScreen());
            assertEquals(state, robot.flow.getCareer().orElseThrow().getState());
            assertTrue(robot.play.getScreens().getView().getCanvas().getTexts().contains("Your session: Dawn"));
            robot.click("next-day");
            robot.surf(Slot.DAWN);
            beach.addAll(getBeach(robot.getScene().getBeach()));
        }
        // the session on its way when the game was closed starts again on the same beach
        try (PlayRobot robot = start())
        {
            robot.press(Key.ENTER);
            robot.surf(Slot.DAWN);
            assertEquals(state.day() + 1, robot.getScene().getDay());
            assertEquals(beach, getBeach(robot.getScene().getBeach()));
        }
        assertEquals(List.of(), told);
    }

    /**
     * Test that the new day is written as soon as it is asked, while the clock still shows the time that passes: a game
     * closed then loses nothing.
     */
    @Test
    void testSavedBeforeTheClock()
    {
        try (PlayRobot robot = start())
        {
            robot.click("new-game");
            final int day = robot.flow.getCareer().orElseThrow().getDay();
            robot.point("next-day");
            robot.input.press(PointerButton.LEFT);
            robot.step(1);
            robot.input.release(PointerButton.LEFT);
            robot.step(1);
            assertTrue(robot.play.getScreens().getClock().isPresent());
            try (PlayRobot other = start())
            {
                assertEquals(day + 1, other.flow.getCareer().orElseThrow().getDay());
            }
        }
        assertEquals(List.of(), told);
    }

    /**
     * Get the depths of the bars of a beach.
     * 
     * @param beach The beach.
     * @return The depths, each few meters.
     */
    private static List<Double> getBeach(Beach beach)
    {
        final List<Double> depths = new ArrayList<>();
        for (int x = 0; x < beach.getLength(); x += 25)
        {
            depths.add(Double.valueOf(beach.barDepth(x)));
        }
        return depths;
    }
}
