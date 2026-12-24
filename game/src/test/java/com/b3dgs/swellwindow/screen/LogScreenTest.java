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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.flow.FlowMove;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.log.LogConditions;
import com.b3dgs.swellwindow.log.LogCount;
import com.b3dgs.swellwindow.log.LogEnd;
import com.b3dgs.swellwindow.log.LogEntry;
import com.b3dgs.swellwindow.log.LogRecord;
import com.b3dgs.swellwindow.log.LogScript;
import com.b3dgs.swellwindow.log.LogWaves;
import com.b3dgs.swellwindow.screen.log.LogColumn;
import com.b3dgs.swellwindow.screen.log.LogTexts;
import com.b3dgs.swellwindow.settings.HeightUnit;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.settings.TemperatureUnit;
import com.b3dgs.swellwindow.settings.Units;
import com.b3dgs.swellwindow.settings.WindUnit;
import com.b3dgs.swellwindow.ui.ScreenArea;

/**
 * Test {@link LogScreen}, {@link LogSummary} and {@link ConfirmScreen}.
 */
final class LogScreenTest
{
    /** The tab of the log. */
    private static final String TAB = "tab-log";
    /** Middle of the table, across the frame. */
    private static final double MIDDLE = 300.0;

    /**
     * Create a robot on the log of a career.
     * 
     * @param language The language.
     * @param sessions The number of sessions.
     * @return The robot.
     */
    private static ScreenRobot open(String language, int sessions)
    {
        final ScreenRobot robot = new ScreenRobot(language);
        robot.newGame();
        LogScript.play(robot.flow.getCareer().orElseThrow(), 7L, sessions);
        robot.click(TAB);
        assertEquals(FlowScreen.LOG, robot.flow.getScreen());
        return robot;
    }

    /**
     * Get the dates of the rows shown.
     * 
     * @param robot The robot.
     * @return The dates, from the top.
     */
    private static List<String> getDates(ScreenRobot robot)
    {
        return robot.getTexts().stream().filter(text -> text.matches("\\d+ [A-Z][a-z]+")).toList();
    }

    /**
     * Get the date of a session.
     * 
     * @param robot The robot.
     * @param last The rank of the session, from the last one.
     * @return The date.
     */
    private static String getDate(ScreenRobot robot, int last)
    {
        final List<LogEntry> entries = robot.flow.getCareer().orElseThrow().getLog().entries();
        return robot.screens.getArt().getTexts().day(entries.get(entries.size() - 1 - last).day());
    }

    /**
     * Test the log of a new game: a line says that there is no session, and no record is set.
     */
    @Test
    void testEmpty()
    {
        try (ScreenRobot robot = open(Strings.REFERENCE, 0))
        {
            assertTrue(robot.getTexts().contains("No session yet. Go surfing to fill your log."));
            assertEquals(LogRecord.values().length, robot.getTexts().stream().filter("-"::equals).count());
            assertFalse(robot.screens.getView().getPage().getEnabled().contains(LogScreen.ROWS));
            robot.press(Key.ESCAPE);
            assertEquals(FlowScreen.MENU, robot.flow.getScreen());
        }
    }

    /**
     * Test the rows of a career, and its totals and records in the units of the player.
     */
    @Test
    void testRows()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.newGame();
            final Career career = robot.flow.getCareer().orElseThrow();
            LogScript.surf(career, Slot.DAWN, LogScript.count(725.0, LogScript.ride(2.0, 80.0, 3)));
            LogScript.surf(career, Slot.EVENING, LogScript.count(3900.0, LogScript.ride(1.0, 45.0, 0)));
            robot.click(TAB);
            assertEquals(LogScreen.ROWS, robot.getFocus());
            assertEquals(List.of(getDate(robot, 0), getDate(robot, 1)), getDates(robot));
            assertTrue(robot.getTexts()
                            .containsAll(List.of("Spring, year 1",
                                                 "All seasons",
                                                 "2 sessions",
                                                 "1 h 17",
                                                 "12 min",
                                                 "1 h 05",
                                                 "1.5 m",
                                                 "2.0 m",
                                                 "80 m",
                                                 "45 m",
                                                 "8 s")));
            robot.press(Key.ESCAPE);
            robot.flow.getSettings().setUnits(Units.DEFAULT.with(HeightUnit.FEET));
            robot.press(Key.ENTER);
            robot.click(TAB);
            assertTrue(robot.getTexts().containsAll(List.of("7 ft", "262 ft", "148 ft")));
        }
    }

    /**
     * Test the scroll with the keys: the last session first, down to the first one, then to the buttons, and left and
     * right that leave the rows at once.
     */
    @Test
    void testKeys()
    {
        try (ScreenRobot robot = open(Strings.REFERENCE, 12))
        {
            assertEquals(LogScreen.VISIBLE, getDates(robot).size());
            assertEquals(getDate(robot, 0), getDates(robot).get(0));
            robot.repeat(Key.DOWN, LogScreen.VISIBLE - 1);
            assertEquals(getDate(robot, 0), getDates(robot).get(0));
            robot.press(Key.DOWN);
            assertEquals(getDate(robot, 1), getDates(robot).get(0));
            robot.repeat(Key.DOWN, 12);
            assertEquals("menu", robot.getFocus());
            assertEquals(getDate(robot, 11), getDates(robot).get(LogScreen.VISIBLE - 1));
            robot.press(Key.UP, Key.UP);
            assertEquals(LogScreen.ROWS, robot.getFocus());
            robot.press(Key.RIGHT);
            assertEquals("next-day", robot.getFocus());
            robot.press(Key.UP, Key.LEFT);
            assertEquals("menu", robot.getFocus());
            robot.press(Key.UP, Key.ENTER);
            assertEquals(FlowScreen.LOG, robot.flow.getScreen());
            robot.repeat(Key.UP, 12);
            assertEquals("tab-character", robot.getFocus());
        }
    }

    /**
     * Test the pointer: a press selects a row, whose details show, a drag scrolls the rows, and the icon of a column
     * gives its name.
     */
    @Test
    void testPointer()
    {
        try (ScreenRobot robot = open(Strings.REFERENCE, 12))
        {
            final ScreenArea area = robot.screens.getView().getPage().getArea(LogScreen.ROWS).orElseThrow();
            final double row = area.height() / (double) LogScreen.VISIBLE;
            final List<String> first = robot.getTexts();
            robot.input.setPointer(0, MIDDLE, area.y() + 3.5 * row, true);
            robot.input.press(PointerButton.LEFT);
            robot.step();
            robot.input.release(PointerButton.LEFT);
            robot.step();
            assertNotEquals(first, robot.getTexts());
            assertEquals(getDate(robot, 0), getDates(robot).get(0));

            robot.input.press(PointerButton.LEFT);
            robot.step();
            robot.input.setPointer(0, MIDDLE, area.y() + 0.5 * row, true);
            robot.step();
            assertEquals(getDate(robot, 3), getDates(robot).get(0));
            robot.input.release(PointerButton.LEFT);
            robot.step();
            assertEquals(getDate(robot, 3), getDates(robot).get(0));
            assertEquals(FlowScreen.LOG, robot.flow.getScreen());

            for (final LogColumn column : LogColumn.values())
            {
                robot.input.setPointer(0, column.getLeft() + column.getWidth() / 2.0, area.y() - 100.0, true);
                robot.step();
                assertTrue(robot.getTexts()
                                .contains(robot.screens.getArt().getTexts().get("log-column", column)),
                           column.name());
            }
        }
    }

    /**
     * Test that the log, the calendar after a session and the question of a new game are readable in a language: no text
     * is cut, and none is over another.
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
        try (ScreenRobot robot = open(language, 0))
        {
            robot.assertReadable("empty log");
            final Career career = robot.flow.getCareer().orElseThrow();
            // the longest numbers: a session of many waves, exhausted or without board, after hours in the water
            final LogWaves most = new LogWaves(188, 1200.0, 9.9, 304.0, 104.0, 12.0, 88);
            final LogEnd[] ends = {LogEnd.EXHAUSTED, LogEnd.BROKEN};
            for (int session = 0; session < 50; session++)
            {
                final LogEnd end = ends[session % ends.length];
                LogScript.surf(career,
                               Slot.values()[session % 4],
                               new LogCount(8.0 * 3600.0, most, 88, 88, 1.0, end));
                robot.flow.ask(FlowMove.CALENDAR);
                robot.step();
                robot.assertReadable("summary");
                robot.flow.ask(FlowMove.LOG);
                robot.step();
                robot.assertReadable("log");
            }
            robot.flow.getSettings()
                      .setUnits(new Units(WindUnit.BEAUFORT, HeightUnit.FEET, TemperatureUnit.FAHRENHEIT));
            robot.click(TAB);
            robot.assertReadable("log in feet");
            for (final LogColumn column : LogColumn.values())
            {
                robot.input.setPointer(0, column.getLeft() + 1.0, 230.0, true);
                robot.step();
                robot.assertReadable("column " + column);
            }
            robot.click("menu");
            robot.click("new-game");
            assertEquals(FlowScreen.CONFIRM, robot.flow.getScreen());
            robot.assertReadable("question");
        }
    }

    /**
     * Test the question of a new game: the focus is on the way back, which keeps the game, and so does going back.
     */
    @Test
    void testConfirm()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.newGame();
            final Career career = robot.flow.getCareer().orElseThrow();
            robot.click("menu");
            for (final int key : new int[] {Key.ENTER, Key.ESCAPE})
            {
                robot.click("new-game");
                assertEquals(FlowScreen.CONFIRM, robot.flow.getScreen());
                assertEquals(ConfirmScreen.CANCEL, robot.getFocus());
                assertTrue(robot.getTexts().contains("The game in progress will be lost."));
                robot.press(key);
                assertEquals(FlowScreen.MENU, robot.flow.getScreen());
                assertFalse(robot.screens.isQuitAsked());
                assertEquals(career, robot.flow.getCareer().orElseThrow());
            }
            robot.click("new-game");
            robot.click(ConfirmScreen.START);
            assertEquals(FlowScreen.CALENDAR, robot.flow.getScreen());
            assertNotEquals(career, robot.flow.getCareer().orElseThrow());
        }
    }

    /**
     * Test the summary of a session without a record: its conditions take the place of the records.
     */
    @Test
    void testSummary()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.newGame();
            final Career career = robot.flow.getCareer().orElseThrow();
            LogScript.surf(career, Slot.DAWN, LogScript.count(600.0));
            robot.click("tab-calendar");
            assertTrue(robot.getTexts().contains("New record!"));
            career.nextDay();
            career.nextDay();
            LogScript.surf(career, Slot.MORNING, LogScript.count(300.0));
            assertEquals(1, career.getLog().getDays(1));
            robot.click("tab-calendar");
            final LogConditions conditions = career.getLog().getLast().orElseThrow().conditions();
            assertTrue(robot.getTexts()
                            .containsAll(List.of("Your session: Morning",
                                                 new LogTexts(robot.screens.getArt().getTexts()).getConditions(conditions))));
            assertFalse(robot.getTexts().contains("New record!"));
        }
    }
}
