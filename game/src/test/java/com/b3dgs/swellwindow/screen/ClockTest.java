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
package com.b3dgs.swellwindow.screen;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.input.TouchScreen;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.ui.DayClock;
import com.b3dgs.swellwindow.ui.ScreenLayout;

/**
 * Test the {@link DayClock} the {@link Screens} show while a day passes: it comes with the next day only, ends by itself
 * or on a press, and never holds the new day back.
 */
final class ClockTest
{
    /** Longest clock, in seconds: the owner asked for a day in seconds. */
    private static final double LONGEST = 3.0;
    /** Side of the dial of the clock, in pixels of its image. */
    private static final int DIAL = 160;

    /**
     * Press and release a widget with the mouse, and let the clock be.
     * 
     * @param robot The robot.
     * @param id The identifier of the widget.
     */
    private static void press(ScreenRobot robot, String id)
    {
        robot.point(id);
        robot.press(PointerButton.LEFT);
    }

    /**
     * Let the day pass, from the calendar of a new game.
     * 
     * @param robot The robot, on the menu.
     * @return The game, its clock on.
     */
    private static Career pass(ScreenRobot robot)
    {
        robot.newGame();
        final Career career = robot.flow.getCareer().orElseThrow();
        final int day = career.getDay();
        press(robot, "next-day");
        assertEquals(day + 1, career.getDay());
        assertEquals(FlowScreen.CALENDAR, robot.flow.getScreen());
        assertTrue(robot.screens.getClock().isPresent());
        return career;
    }

    /**
     * Test that the clock ends by itself within seconds, once its hour went through a whole day without going back, and
     * that its date changes at midnight.
     */
    @Test
    void testEndsAlone()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            pass(robot);
            final DayClock clock = robot.screens.getClock().orElseThrow();
            assertEquals(6.0, clock.getHour(), 0.2);
            double hour = clock.getHour();
            int steps = 0;
            while (robot.screens.getClock().isPresent())
            {
                assertEquals(List.of(hour < 24.0 ? "Saturday 4 May" : "Sunday 5 May"), clock.getCanvas().getTexts());
                robot.step();
                assertTrue(clock.getHour() >= hour);
                hour = clock.getHour();
                steps++;
                assertTrue(steps <= LONGEST * Game.RATE, "too long");
            }
            assertTrue(steps >= Game.RATE, "too short");
            assertEquals(30.0, hour, 1.0E-9);
            assertTrue(clock.isOver());
            assertTrue(robot.getTexts().contains("Sunday 5 May"));
        }
    }

    /**
     * Test that a press ends the clock at once and does nothing else, whatever it is under the pointer.
     */
    @Test
    void testSkipped()
    {
        for (final int key : new int[]
        {
            Key.SPACE, Key.ENTER, Key.ESCAPE, PointerButton.LEFT
        })
        {
            try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
            {
                final Career career = pass(robot);
                final int day = career.getDay();
                robot.step();
                robot.press(key);
                assertFalse(robot.screens.getClock().isPresent());
                assertEquals(FlowScreen.CALENDAR, robot.flow.getScreen());
                assertEquals(day, career.getDay());
                robot.press(Key.ESCAPE);
                assertEquals(FlowScreen.MENU, robot.flow.getScreen());
            }
        }
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            pass(robot);
            final TouchScreen screen = new TouchScreen(robot.input);
            screen.touch(0, 10.0, 10.0);
            robot.step();
            screen.lift(0);
            robot.step();
            assertFalse(robot.screens.getClock().isPresent());
        }
    }

    /**
     * Test that no other move shows the clock: a new game, the tabs, a leave day and the way back.
     */
    @Test
    void testOnlyNextDay()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.newGame();
            for (final String id : new String[]
            {
                "tab-log", "tab-equipment", "sheet-inventory", "sheet-shop", "tab-calendar", "menu", "continue"
            })
            {
                press(robot, id);
                assertFalse(robot.screens.getClock().isPresent(), id);
            }
        }
    }

    /**
     * Test that the date is whole in each language, for the longest names of a year.
     * 
     * @param language The language.
     */
    @ParameterizedTest
    @ValueSource(strings =
    {
        "en", "fr", "es", "de", "pt", "it"
    })
    void testReadable(String language)
    {
        try (ScreenRobot robot = new ScreenRobot(language))
        {
            pass(robot);
            final double left = Tuning.VIEW_WIDTH / 2.0 - DIAL * ScreenLayout.SCALE / 2.0;
            assertTrue(robot.draw().stream().map(RecordedCommand::getX).anyMatch(x -> x.doubleValue() == left));
            for (int day = 1; day <= 360; day++)
            {
                final DayClock clock = new DayClock(robot.screens.getArt(), day);
                assertEquals(List.of(), clock.getCanvas().getCut());
            }
        }
    }
}
