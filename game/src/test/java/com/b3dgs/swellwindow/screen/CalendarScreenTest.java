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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.StringTable;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.career.AgendaEvent;
import com.b3dgs.swellwindow.career.Availability;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.career.CareerCost;
import com.b3dgs.swellwindow.career.CareerDay;
import com.b3dgs.swellwindow.career.CareerSlot;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.forecast.Forecast;
import com.b3dgs.swellwindow.log.LogScript;
import com.b3dgs.swellwindow.screen.calendar.CalendarScreenColumn;
import com.b3dgs.swellwindow.screen.calendar.CalendarScreenSlots;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.settings.TextFormat;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenPage;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * Test {@link CalendarScreen} and what it shows of the slots and of the days.
 */
final class CalendarScreenTest
{
    /** Texts of a day of the row of days: the day of the week, that of the month and the height of the swell. */
    private static final int DAY_TEXTS = 3;
    /** Top of the icons over the columns. */
    private static final int HEADER_TOP = 118;

    /**
     * Get the texts expected for the slots of a day.
     * 
     * @param day The day.
     * @return The name and the numbers of each slot, and nothing else.
     */
    private static List<String> getSlotTexts(CareerDay day)
    {
        final ScreenTexts texts = new ScreenTexts(Strings.load(Game.createResources(), Strings.REFERENCE),
                                                  new Settings());
        final List<String> expected = new ArrayList<>();
        for (final CareerSlot slot : day.slots())
        {
            final Forecast forecast = slot.forecast();
            final double middle = Calendar.time(day.day(), slot.slot()) + slot.slot().getDuration() / 2.0;
            expected.addAll(List.of(texts.get("slot", slot.slot()),
                                    texts.number(forecast.swell().height(), 1) + " m",
                                    Math.round(forecast.swell().period()) + " s",
                                    Math.round(forecast.wind().speed()) + " kn",
                                    Math.round(forecast.air()) + "°",
                                    Math.round(forecast.water()) + "°",
                                    texts.number(Tide.height(Tide.level(middle)), 1) + " m"));
        }
        return expected;
    }

    /**
     * Get the texts shown between two others.
     * 
     * @param robot The robot.
     * @param first The text before.
     * @param last The text after.
     * @return The texts.
     */
    private static List<String> getBetween(ScreenRobot robot, String first, String last)
    {
        final List<String> texts = robot.getTexts();
        // the word of the header comes after the text of the tab
        return texts.subList(texts.lastIndexOf(first) + 1, texts.indexOf(last));
    }

    /**
     * Test that each day shows the numbers of the calendar of the game, and only them: nothing tells the sandbanks.
     */
    @Test
    void testNumbers()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.newGame();
            final String days = "Today and the next ten days";
            final List<CareerDay> calendar = robot.flow.getCareer().orElseThrow().calendar();
            assertEquals(getSlotTexts(calendar.get(0)), getBetween(robot, "Today", days));
            robot.goToDays();
            for (int rank = 0; rank < calendar.size(); rank++)
            {
                assertEquals("day-" + rank, robot.getFocus());
                final CareerDay day = calendar.get(rank);
                assertEquals(getSlotTexts(day), getBetween(robot, rank == 0 ? "Today" : "Forecast", days));
                assertDay(robot, day, days, rank);
                robot.press(Key.RIGHT);
            }
            assertEquals("day-" + (calendar.size() - 1), robot.getFocus());
        }
    }

    /**
     * Assert the title, the cell and the line of a day.
     * 
     * @param robot The robot.
     * @param day The day.
     * @param title The text before the cells.
     * @param rank The rank of the day.
     */
    private static void assertDay(ScreenRobot robot, CareerDay day, String title, int rank)
    {
        final List<String> texts = robot.getTexts();
        assertTrue(texts.contains("Coef. " + Math.round(day.slots().get(0).forecast().coefficient())));
        for (final Tide.Water water : day.tides())
        {
            final String time = TextFormat.clock(Calendar.timeOfDay(water.time()));
            assertTrue(texts.stream().anyMatch(text -> text.contains(time)), time);
        }
        final int cell = texts.indexOf(title) + 1 + rank * DAY_TEXTS;
        assertEquals(Integer.toString(day.dayOfMonth()), texts.get(cell + 1));
        assertEquals(TextFormat.fixed(day.best().forecast().swell().height(), 1, "."), texts.get(cell + 2));
        // after the availability of the day, or its event
        final boolean ahead = texts.stream().anyMatch(text -> text.indexOf(". Forecast ") > 0);
        assertEquals(rank > 0, ahead);
    }

    /**
     * Test that every column has an icon of its own over it.
     */
    @Test
    void testColumnIcons()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.newGame();
            final Map<CalendarScreenColumn, String> icons = new EnumMap<>(CalendarScreenColumn.class);
            for (final RecordedCommand command : robot.draw())
            {
                if (command.getY() == HEADER_TOP && command.getSourceWidth() == ScreenLayout.ICON)
                {
                    final CalendarScreenColumn column = CalendarScreenColumn.at(command.getX()).orElseThrow();
                    final String cell = command.getSourceX() + " " + command.getSourceY();
                    assertNull(icons.put(column, cell), column.toString());
                }
            }
            assertEquals(CalendarScreenColumn.values().length, icons.size());
            assertEquals(icons.size(), new HashSet<>(icons.values()).size());
        }
    }

    /**
     * Test that the pointer over the icons of the columns gives their name, each of its own, in every language, and
     * that the line comes back after it.
     */
    @Test
    void testColumns()
    {
        for (final String language : List.of("en", "fr", "es", "de", "pt", "it"))
        {
            try (ScreenRobot robot = new ScreenRobot(language))
            {
                robot.newGame();
                robot.input.setPointer(0, 1.0, 1.0, true);
                robot.step();
                final List<String> before = robot.getTexts();
                final ScreenTexts texts = new ScreenTexts(Strings.load(Game.createResources(), language),
                                                          new Settings());
                for (final CalendarScreenColumn column : CalendarScreenColumn.values())
                {
                    robot.input.setPointer(0, column.getLeft() + 1.0, 130.0, true);
                    robot.step();
                    assertTrue(robot.getTexts().contains(texts.get("column", column)));
                    robot.assertReadable(language + " " + column);
                }
                robot.input.setPointer(0, CalendarScreenColumn.SWELL_HEIGHT.getLeft() - 1.0, 130.0, true);
                robot.step();
                assertEquals(before, robot.getTexts());
                robot.input.setPointer(0, 400.0, 130.0, false);
                robot.step();
                assertEquals(before, robot.getTexts());
            }
        }
    }

    /**
     * Test that a refused session says why and changes nothing, with the keys and with the pointer, and that a leave
     * day allows it.
     */
    @Test
    void testRefused()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.newGame();
            assertFalse(robot.screens.getView().getPage().getEnabled().contains("take-leave"));
            robot.reach(Availability.WORK);
            final Career career = robot.flow.getCareer().orElseThrow();
            final int day = career.getDay();
            assertTrue(robot.getTexts().contains("You work today. Take leave to surf."));
            robot.click("go-surfing");
            assertEquals(FlowScreen.CALENDAR, robot.flow.getScreen());
            assertEquals(day, career.getDay());
            assertEquals("next-day", robot.getFocus());

            robot.press(Key.LEFT);
            assertEquals("take-leave", robot.getFocus());
            robot.press(Key.ENTER);
            robot.goToTabs();
            final String slot = Strings.load(Game.createResources(), Strings.REFERENCE)
                                       .get("slot." + ScreenTexts.id(robot.flow.getSlot()));
            assertTrue(robot.getTexts().contains("Slot chosen: " + slot + ". Gear: Funboard, 4/3 mm."));
            assertTrue(robot.screens.getView().getPage().getEnabled().contains("go-surfing"));
        }
    }

    /**
     * Test the reason once no leave day is left.
     */
    @Test
    void testNoLeaveLeft()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.newGame();
            final Career career = robot.flow.getCareer().orElseThrow();
            while (career.getCharacter().leaveDays() > 0)
            {
                robot.reach(Availability.WORK);
                robot.click("take-leave");
            }
            robot.reach(Availability.WORK);
            assertTrue(robot.getTexts().contains("You work today. No leave left this year."));
            robot.click("take-leave");
            assertEquals(Availability.WORK, career.availability(career.getDay()));
        }
    }

    /**
     * Test that the session of the day takes the place of the slots once it is done, but for the days ahead: its
     * numbers and the records it set, without any slot to choose.
     */
    @Test
    void testDone()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.newGame();
            robot.click("slot-1");
            robot.click("go-surfing");
            robot.flow.endSession(new CareerCost(3600.0, 0.5), LogScript.count(750.0, LogScript.ride(2.0, 80.0, 0)));
            robot.step();
            final ScreenPage page = robot.screens.getView().getPage();
            for (final Slot slot : Slot.values())
            {
                assertFalse(page.getArea("slot-" + slot.ordinal()).isPresent());
            }
            assertTrue(robot.getTexts().containsAll(List.of("Your session: Morning",
                                                            "5 new records!",
                                                            "12 min",
                                                            "80 m",
                                                            "Paddling +1.3%, Endurance +0.9%",
                                                            "You have already surfed today.")));
            // a press too many of the last timed action does not let the day pass
            assertEquals("tab-calendar", robot.getFocus());
            final int day = robot.flow.getCareer().orElseThrow().getDay();
            robot.press(Key.SPACE, Key.SPACE);
            assertEquals("tab-calendar", robot.getFocus());
            assertEquals(day, robot.flow.getCareer().orElseThrow().getDay());
            assertTrue(robot.getTexts().contains("Your session: Morning"));
            robot.press(Key.DOWN);
            assertTrue(robot.getTexts().contains("Forecast"));
            assertFalse(robot.getTexts().contains("Your session: Morning"));
            robot.repeat(Key.LEFT, Tuning.FORECAST_HORIZON);
            assertEquals("day-0", robot.getFocus());
            assertTrue(robot.getTexts().contains("Your session: Morning"));
        }
    }

    /**
     * Test that a day blocked by an event says which one, on the calendar and with the character.
     */
    @Test
    void testEvent()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.newGame();
            robot.reach(Availability.BLOCKED);
            final Career career = robot.flow.getCareer().orElseThrow();
            final AgendaEvent event = career.getEvent(career.getDay()).orElseThrow();
            assertTrue(event.isBlocking());
            final String text = robot.screens.getArt().getTexts().get("event", event);
            assertTrue(robot.getTexts().contains(text), text);
            robot.click("tab-character");
            assertTrue(robot.getTexts().contains(text), text);
        }
    }

    /**
     * Test the order of the focus: along the rows, from row to row, and not beyond the edges.
     */
    @Test
    void testFocusOrder()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.newGame();
            assertEquals("slot-2", robot.getFocus());
            robot.press(Key.UP, Key.UP);
            assertEquals("slot-0", robot.getFocus());
            robot.press(Key.LEFT);
            assertEquals("slot-0", robot.getFocus());
            robot.press(Key.UP);
            assertEquals("tab-character", robot.getFocus());
            robot.press(Key.UP, Key.LEFT);
            assertEquals("tab-character", robot.getFocus());
            robot.press(Key.RIGHT);
            assertEquals("tab-calendar", robot.getFocus());
            robot.press(Key.DOWN);
            robot.goToDays();
            robot.repeat(Key.RIGHT, 5);
            assertEquals("day-5", robot.getFocus());
            robot.press(Key.DOWN);
            assertEquals("go-surfing", robot.getFocus());
            robot.press(Key.DOWN, Key.LEFT);
            assertEquals("menu", robot.getFocus());
            robot.press(Key.UP);
            assertEquals("day-0", robot.getFocus());
            robot.press(Key.ENTER);
            assertEquals("day-0", robot.getFocus());
        }
    }

    /**
     * Test the arrows: each points to where the swell or the wind goes, the ocean being at the top.
     */
    @Test
    void testArrows()
    {
        assertEquals("arrow-south", CalendarScreenSlots.arrow(0.0));
        assertEquals("arrow-south", CalendarScreenSlots.arrow(-20.0));
        assertEquals("arrow-south-west", CalendarScreenSlots.arrow(45.0));
        assertEquals("arrow-west", CalendarScreenSlots.arrow(90.0));
        assertEquals("arrow-north", CalendarScreenSlots.arrow(180.0));
        assertEquals("arrow-north", CalendarScreenSlots.arrow(-180.0));
        assertEquals("arrow-east", CalendarScreenSlots.arrow(-90.0));
        assertEquals("arrow-south-east", CalendarScreenSlots.arrow(-45.0));
    }

    /**
     * Test that a slot whose waves break out of reach has a sign in place of its pips, that its line and the one of its
     * day say it in every language, and that the player can go there all the same.
     */
    @Test
    void testTooBig()
    {
        for (final String language : Strings.LANGUAGES)
        {
            try (ScreenRobot robot = new ScreenRobot(language))
            {
                robot.newGame();
                final Career career = robot.flow.getCareer().orElseThrow();
                final String told = Strings.load(Game.createResources(), language).get("calendar.too-big");
                assertFalse(robot.getTexts().contains(told));
                while (!career.calendar().get(0).best().tooBig() || !career.availability(career.getDay()).isOpen())
                {
                    career.nextDay();
                }
                robot.click("tab-calendar");
                robot.press(Key.DOWN);
                assertTrue(robot.getFocus().startsWith("slot-"));
                assertTrue(robot.getTexts().contains(told));
                robot.assertReadable(language + " too big");
                robot.goToDays();
                assertTrue(robot.getTexts().stream().anyMatch(text -> text.endsWith(" " + told)));
                robot.assertReadable(language + " too big day");
                assertTrue(robot.screens.getView().getPage().getEnabled().contains("go-surfing"));
            }
        }
    }

    /**
     * Test that the hours the sea breeze starts between are told for the day shown, as they are forecast, in every
     * language, and that a day without breeze tells nothing.
     */
    @Test
    void testBreeze()
    {
        for (final String language : Strings.LANGUAGES)
        {
            try (ScreenRobot robot = new ScreenRobot(language))
            {
                robot.newGame();
                final Career career = robot.flow.getCareer().orElseThrow();
                final StringTable strings = Strings.load(Game.createResources(), language);
                final String told = strings.get("calendar.breeze");
                final String start = told.substring(0, told.indexOf('{'));
                robot.goToDays();
                int breezes = 0;
                for (final CareerDay day : career.calendar())
                {
                    final Optional<String> shown = robot.getTexts()
                                                        .stream()
                                                        .filter(text -> text.startsWith(start))
                                                        .findFirst();
                    assertEquals(Boolean.valueOf(day.breeze() != null), Boolean.valueOf(shown.isPresent()));
                    if (day.breeze() != null)
                    {
                        breezes++;
                        final double hour = Calendar.timeOfDay(day.breeze().earliest()) / Calendar.SECONDS_PER_HOUR;
                        assertTrue(shown.get().contains(" " + (int) hour + " "), shown.get());
                        robot.assertReadable(language + " breeze");
                    }
                    robot.press(Key.RIGHT);
                }
                assertTrue(breezes > 0 && breezes < career.calendar().size(), "breezes " + breezes);
            }
        }
    }

    /**
     * Test that a new player on the keys is told the name of every column in turn, after the line itself, which comes
     * back at once with a press, and that a game with some sessions tells them no more.
     */
    @Test
    void testNames()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.newGame();
            final ScreenTexts texts = new ScreenTexts(Strings.load(Game.createResources(), Strings.REFERENCE),
                                                      new Settings());
            final List<String> before = robot.getTexts();
            run(robot, ScreenTuning.SCREEN_NAMES_WAIT - 1.0);
            assertEquals(before, robot.getTexts());
            run(robot, 1.0);
            for (final CalendarScreenColumn column : CalendarScreenColumn.values())
            {
                run(robot, ScreenTuning.SCREEN_NAMES_SECONDS / 2.0);
                assertTrue(robot.getTexts().contains(texts.get("column", column)), column.toString());
                run(robot, ScreenTuning.SCREEN_NAMES_SECONDS / 2.0);
            }
            run(robot, 1.0);
            assertEquals(before, robot.getTexts());

            run(robot, ScreenTuning.SCREEN_NAMES_WAIT);
            assertNotEquals(before, robot.getTexts());
            robot.press(Key.UP, Key.DOWN);
            assertEquals(before, robot.getTexts());

            final Career career = robot.flow.getCareer().orElseThrow();
            for (int session = 0; session < ScreenTuning.SCREEN_NAMES_SESSIONS; session++)
            {
                robot.reach(Availability.FREE);
                LogScript.surf(career, Slot.DAWN, LogScript.count(600.0));
                career.nextDay();
            }
            robot.click("tab-calendar");
            robot.press(Key.DOWN);
            final List<String> later = robot.getTexts();
            run(robot, ScreenTuning.SCREEN_NAMES_WAIT + 1.0);
            assertEquals(later, robot.getTexts());
        }
    }

    /**
     * Wait before the screen.
     * 
     * @param robot The robot.
     * @param seconds The time, in seconds.
     */
    private static void run(ScreenRobot robot, double seconds)
    {
        for (int step = 0; step < seconds * Game.RATE; step++)
        {
            robot.step();
        }
    }
}
