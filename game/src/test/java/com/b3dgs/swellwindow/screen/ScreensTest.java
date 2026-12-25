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
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.swellwindow.career.Availability;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.career.CareerCost;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.gear.GearPiece;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.input.TouchScreen;
import com.b3dgs.swellwindow.log.LogScript;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenLayout;

/**
 * Test {@link Screens}: the walk through the screens, and each screen in each language.
 */
final class ScreensTest
{
    /** Textures looked at, more than the screens create. */
    private static final int TEXTURES = 200;
    /** Width of the image of the name of the game. */
    private static final int NAME_WIDTH = 520;
    /** Middle of the words in this image: the wave goes further to the right. */
    private static final int NAME_CENTER = 248;

    /**
     * Test that every text of every screen is whole and that none is over another.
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
            robot.assertReadable("menu");
            robot.newGame();
            robot.assertReadable("calendar");
            for (int day = 0; day <= Tuning.FORECAST_HORIZON; day++)
            {
                robot.click("day-" + day);
                robot.assertReadable("forecast " + day);
            }
            robot.click("tab-character");
            robot.assertReadable("character");
            final Career career = robot.flow.getCareer().orElseThrow();
            career.buy(GearPiece.of(Wetsuit.SUIT_2_2));
            career.buy(GearPiece.of(Wetsuit.SUIT_5_4));
            robot.click("tab-equipment");
            for (final Wetsuit suit : Wetsuit.values())
            {
                career.choose(suit);
                robot.click("tab-equipment");
                robot.assertReadable("equipment " + suit);
            }
            robot.click("tab-calendar");
            for (final Availability availability : List.of(Availability.WORK, Availability.BLOCKED))
            {
                robot.reach(availability);
                robot.assertReadable("calendar " + availability);
            }
            robot.reach(Availability.FREE);
            robot.click("slot-1");
            robot.click("go-surfing");
            robot.flow.endSession(new CareerCost(3600.0, 0.5), LogScript.count(600.0));
            robot.step();
            robot.assertReadable("calendar after a session");
        }
    }

    /**
     * Test the walk of the design: the menu, a new game, the calendar, a leave day, a session, back to the calendar,
     * the next day, the tabs and back to the menu.
     */
    @Test
    void testWalk()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            assertEquals("new-game", robot.getFocus());
            robot.press(Key.ENTER);
            assertEquals(FlowScreen.CALENDAR, robot.flow.getScreen());
            final Career career = robot.flow.getCareer().orElseThrow();
            robot.reach(Availability.WORK);
            final int leave = career.getCharacter().leaveDays();

            robot.click("take-leave");
            assertEquals(Availability.LEAVE, career.availability(career.getDay()));
            assertEquals(leave - 1, career.getCharacter().leaveDays());
            assertTrue(robot.getTexts().contains(Integer.toString(leave - 1)));
            assertEquals("slot-" + robot.flow.getSlot().ordinal(), robot.getFocus());

            robot.click("slot-0");
            robot.press(Key.DOWN, Key.DOWN, Key.SPACE);
            assertEquals(Slot.AFTERNOON, robot.flow.getSlot());
            assertEquals("slot-2", robot.getFocus());
            robot.click("go-surfing");
            assertEquals(FlowScreen.SESSION, robot.flow.getScreen());
            assertFalse(robot.screens.isShown());
            // the last screen is drawn until it is hidden
            assertFalse(robot.draw().isEmpty());
            robot.screens.hide();
            assertEquals(List.of(), robot.draw());
            final CareerSession session = robot.flow.getSession().orElseThrow();
            assertEquals(career.getDay(), session.day());
            assertEquals(Slot.AFTERNOON, session.slot());
            robot.press(Key.ENTER);
            assertFalse(robot.screens.isShown());

            final int day = career.getDay();
            robot.flow.endSession(new CareerCost(3600.0, 0.5), LogScript.count(600.0));
            robot.step();
            assertTrue(robot.screens.isShown());
            assertEquals("tab-calendar", robot.getFocus());
            robot.press(Key.DOWN, Key.DOWN, Key.RIGHT, Key.RIGHT);
            assertEquals("next-day", robot.getFocus());
            robot.press(Key.ENTER);
            assertEquals(day + 1, career.getDay());
            robot.skipClock();
            assertEquals("next-day", robot.getFocus());

            robot.click("tab-character");
            assertEquals(FlowScreen.CHARACTER, robot.flow.getScreen());
            robot.press(Key.RIGHT, Key.RIGHT, Key.ENTER);
            assertEquals(FlowScreen.EQUIPMENT, robot.flow.getScreen());
            robot.press(Key.ESCAPE);
            assertEquals(FlowScreen.MENU, robot.flow.getScreen());
            assertFalse(robot.screens.isQuitAsked());
        }
    }

    /**
     * Test that going back from the menu asks to leave the game, once.
     */
    @Test
    void testQuit()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            assertFalse(robot.screens.isQuitAsked());
            robot.input.press(Key.ESCAPE);
            robot.step();
            assertTrue(robot.screens.isQuitAsked());
            assertEquals(FlowScreen.MENU, robot.flow.getScreen());
            robot.step();
            assertFalse(robot.screens.isQuitAsked());
        }
    }

    /**
     * Test the button that leaves the game, as the way back of the menu does: with the keyboard, a mouse and a finger.
     */
    @Test
    void testExit()
    {
        final String exit = "exit";
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            assertTrue(robot.getTexts().contains("Exit"));
            robot.press(Key.DOWN, Key.DOWN, Key.DOWN);
            assertEquals(exit, robot.getFocus());
            assertFalse(robot.screens.isQuitAsked());
            robot.input.press(Key.ENTER);
            robot.step();
            assertQuit(robot);
        }
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.point(exit);
            robot.input.press(PointerButton.LEFT);
            robot.step();
            assertFalse(robot.screens.isQuitAsked());
            robot.input.release(PointerButton.LEFT);
            robot.step();
            assertQuit(robot);
        }
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            final ScreenArea area = robot.screens.getView().getPage().getArea(exit).orElseThrow();
            final TouchScreen screen = new TouchScreen(robot.input);
            screen.touch(0, area.x() + area.width() / 2.0, area.y() + area.height() / 2.0);
            robot.step();
            screen.lift(0);
            robot.step();
            assertQuit(robot);
        }
    }

    /**
     * Check that the player asked to leave the game in the last step, from the menu that stays there, and only then.
     * 
     * @param robot The robot.
     */
    private static void assertQuit(ScreenRobot robot)
    {
        assertTrue(robot.screens.isQuitAsked());
        assertEquals(FlowScreen.MENU, robot.flow.getScreen());
        robot.input.release(Key.ENTER);
        robot.step();
        assertFalse(robot.screens.isQuitAsked());
    }

    /**
     * Test the buttons of the menu, with the reason why the first one is refused.
     */
    @Test
    void testMenu()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            assertEquals(List.of("new-game", "quick-session", "options", "exit"),
                         robot.screens.getView().getPage().getEnabled());
            assertTrue(robot.getTexts().contains("No saved game to continue."));
            robot.click("continue");
            assertEquals(FlowScreen.MENU, robot.flow.getScreen());
            robot.press(Key.UP);
            assertEquals("new-game", robot.getFocus());

            robot.press(Key.DOWN, Key.DOWN);
            assertEquals("options", robot.getFocus());
            robot.press(Key.DOWN, Key.DOWN);
            assertEquals("exit", robot.getFocus());
            robot.press(Key.UP, Key.UP, Key.ENTER, Key.ENTER);
            assertEquals(FlowScreen.SESSION, robot.flow.getScreen());
            assertEquals(Optional.empty(), robot.flow.getCareer());
            robot.flow.endSession(new CareerCost(0.0, 0.0), LogScript.count(600.0));
            robot.step();
            assertEquals("new-game", robot.getFocus());

            robot.newGame();
            robot.click("menu");
            assertEquals("continue", robot.getFocus());
            assertFalse(robot.getTexts().contains("No saved game to continue."));
            robot.press(Key.ENTER);
            assertEquals(FlowScreen.CALENDAR, robot.flow.getScreen());
        }
    }

    /**
     * Test that the name of the game has its words in the middle of the menu, and that it is whole over the buttons.
     */
    @Test
    void testName()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            final List<RecordedCommand> names = robot.draw()
                                                     .stream()
                                                     .filter(command -> command.getSourceWidth() == NAME_WIDTH)
                                                     .toList();
            assertEquals(1, names.size());
            final RecordedCommand name = names.get(0);
            assertEquals(1.0F, name.getScaleX());
            assertEquals(Tuning.VIEW_WIDTH / 2.0F, name.getX() + NAME_CENTER);
            assertTrue(name.getY() > 0.0F);
            final ScreenArea first = robot.screens.getView().getPage().getArea("continue").orElseThrow();
            assertTrue(name.getY() + name.getSourceHeight() < first.y() - ScreenLayout.TITLE_HEIGHT);
        }
    }

    /**
     * Test that the same input gives the same screens.
     */
    @Test
    void testSame()
    {
        try (ScreenRobot robot = new ScreenRobot("fr");
             ScreenRobot other = new ScreenRobot("fr"))
        {
            for (final int key : new int[]
            {
                Key.ENTER, Key.DOWN, Key.ENTER, Key.DOWN, Key.DOWN, Key.DOWN, Key.RIGHT, Key.RIGHT, Key.DOWN,
                Key.RIGHT, Key.RIGHT, Key.ENTER, Key.UP, Key.UP, Key.UP, Key.ENTER, Key.ENTER
            })
            {
                robot.press(key);
                other.press(key);
                assertEquals(robot.describe(), other.describe());
            }
            assertEquals(robot.flow.getScreen(), other.flow.getScreen());
        }
    }

    /**
     * Test that a screen left keeps no image, and that the screens release all of theirs.
     */
    @Test
    void testClose()
    {
        final ScreenRobot robot = new ScreenRobot(Strings.REFERENCE);
        robot.newGame();
        final long alive = count(robot);
        robot.click("tab-equipment");
        robot.click("tab-calendar");
        assertEquals(alive, count(robot));
        assertTrue(alive > 0);
        robot.close();
        assertEquals(0L, count(robot));
    }

    /**
     * Count the textures held.
     * 
     * @param robot The robot.
     * @return The number of textures.
     */
    private static long count(ScreenRobot robot)
    {
        long alive = 0;
        for (int texture = 0; texture < TEXTURES; texture++)
        {
            if (robot.backend.isAlive(texture))
            {
                alive++;
            }
        }
        return alive;
    }
}
