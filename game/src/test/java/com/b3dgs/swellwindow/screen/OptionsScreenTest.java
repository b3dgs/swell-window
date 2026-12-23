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

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.play.PlayRobot;
import com.b3dgs.swellwindow.settings.FrontOption;
import com.b3dgs.swellwindow.settings.HeightUnit;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.settings.TemperatureUnit;
import com.b3dgs.swellwindow.settings.Units;
import com.b3dgs.swellwindow.settings.WindUnit;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenPage;

/**
 * Test {@link OptionsScreen}.
 */
final class OptionsScreenTest
{
    /** The identifier of the line of the wind. */
    private static final String WIND = "wind";
    /** The identifier of the line of the heights. */
    private static final String HEIGHT = "height";
    /** The identifier of the line of the temperatures. */
    private static final String TEMPERATURE = "temperature";
    /** The identifier of the line of the view of the ride. */
    private static final String RIDE_VIEW = "ride-view";
    /** The identifier of the line of the difficulty. */
    private static final String DIFFICULTY = "difficulty";
    /** Middle of the arrow to the choice before, across the frame. */
    private static final double PREVIOUS = 656.0;
    /** Middle of the arrow to the choice after, across the frame. */
    private static final double NEXT = 968.0;

    /**
     * Create a robot on the options.
     * 
     * @param language The language.
     * @return The robot.
     */
    private static ScreenRobot open(String language)
    {
        final ScreenRobot robot = new ScreenRobot(language);
        robot.click("options");
        assertEquals(FlowScreen.OPTIONS, robot.flow.getScreen());
        return robot;
    }

    /**
     * Press and release a place of a line with the pointer.
     * 
     * @param robot The robot.
     * @param id The identifier of the line.
     * @param x The place across the frame.
     */
    private static void click(ScreenRobot robot, String id, double x)
    {
        final ScreenArea area = robot.screens.getView().getPage().getArea(id).orElseThrow();
        robot.input.setPointer(0, x, area.y() + area.height() / 2.0, true);
        robot.input.press(PointerButton.LEFT);
        robot.step();
        robot.input.release(PointerButton.LEFT);
        robot.step();
    }

    /**
     * Get the units chosen.
     * 
     * @param robot The robot.
     * @return The units.
     */
    private static Units getUnits(ScreenRobot robot)
    {
        return robot.flow.getSettings().getUnits();
    }

    /**
     * Test the order of the focus, from line to line, and that the button and the way back go to the menu.
     */
    @Test
    void testFocus()
    {
        try (ScreenRobot robot = open(Strings.REFERENCE))
        {
            assertEquals(List.of(WIND, HEIGHT, TEMPERATURE, RIDE_VIEW, DIFFICULTY, OptionsScreen.MENU),
                         robot.screens.getView().getPage().getEnabled());
            assertEquals(WIND, robot.getFocus());
            for (final String id : List.of(HEIGHT,
                                           TEMPERATURE,
                                           RIDE_VIEW,
                                           DIFFICULTY,
                                           OptionsScreen.MENU,
                                           OptionsScreen.MENU))
            {
                robot.press(Key.DOWN);
                assertEquals(id, robot.getFocus());
            }
            for (final String id : List.of(DIFFICULTY, RIDE_VIEW, TEMPERATURE, HEIGHT, WIND, WIND))
            {
                robot.press(Key.UP);
                assertEquals(id, robot.getFocus());
            }
            assertEquals(Units.DEFAULT, getUnits(robot));
            robot.press(Key.ESCAPE);
            assertEquals(FlowScreen.MENU, robot.flow.getScreen());
            assertFalse(robot.screens.isQuitAsked());
            robot.click("options");
            robot.click(OptionsScreen.MENU);
            assertEquals(FlowScreen.MENU, robot.flow.getScreen());
        }
    }

    /**
     * Test each choice with the keys: right and the act go to the next one, left to the one before, around both ends,
     * once for a press held for a short time.
     */
    @Test
    void testKeys()
    {
        try (ScreenRobot robot = open(Strings.REFERENCE))
        {
            for (final WindUnit unit : List.of(WindUnit.KILOMETERS, WindUnit.BEAUFORT, WindUnit.KNOTS))
            {
                robot.press(Key.RIGHT);
                assertEquals(Units.DEFAULT.with(unit), getUnits(robot));
                assertEquals(WIND, robot.getFocus());
            }
            for (final WindUnit unit : List.of(WindUnit.BEAUFORT, WindUnit.KILOMETERS))
            {
                robot.press(Key.LEFT);
                assertEquals(Units.DEFAULT.with(unit), getUnits(robot));
            }
            robot.press(Key.ENTER);
            assertEquals(Units.DEFAULT.with(WindUnit.BEAUFORT), getUnits(robot));
            robot.input.press(Key.RIGHT);
            for (int step = 0; step < 6; step++)
            {
                robot.step();
            }
            robot.input.release(Key.RIGHT);
            robot.step();
            assertEquals(Units.DEFAULT, getUnits(robot));

            robot.press(Key.DOWN, Key.LEFT, Key.DOWN, Key.SPACE);
            assertEquals(Units.DEFAULT.with(HeightUnit.FEET).with(TemperatureUnit.FAHRENHEIT), getUnits(robot));
            robot.press(Key.LEFT, Key.UP, Key.ENTER);
            assertEquals(Units.DEFAULT, getUnits(robot));
        }
    }

    /**
     * Test each choice with a finger, then with a mouse: the left arrow goes to the one before, the rest of the line to
     * the next one.
     */
    @Test
    void testPointer()
    {
        try (ScreenRobot robot = open(Strings.REFERENCE))
        {
            click(robot, WIND, PREVIOUS);
            assertEquals(Units.DEFAULT.with(WindUnit.BEAUFORT), getUnits(robot));
            assertEquals(WIND, robot.getFocus());
            click(robot, WIND, PREVIOUS);
            assertEquals(Units.DEFAULT.with(WindUnit.KILOMETERS), getUnits(robot));
            click(robot, WIND, NEXT);
            click(robot, WIND, NEXT);
            assertEquals(Units.DEFAULT, getUnits(robot));
            click(robot, HEIGHT, PREVIOUS);
            click(robot, TEMPERATURE, 400.0);
            assertEquals(Units.DEFAULT.with(HeightUnit.FEET).with(TemperatureUnit.FAHRENHEIT), getUnits(robot));

            // a mouse gives the focus without a press, and changes nothing
            robot.point(WIND);
            robot.step();
            assertEquals(WIND, robot.getFocus());
            assertEquals(WindUnit.KNOTS, getUnits(robot).wind());
            robot.press(Key.RIGHT);
            assertEquals(WindUnit.KILOMETERS, getUnits(robot).wind());
        }
    }

    /**
     * Test the view of the ride: from above at first, from the front with a key or a click, and back.
     */
    @Test
    void testRideView()
    {
        try (ScreenRobot robot = open(Strings.REFERENCE))
        {
            final Settings settings = robot.flow.getSettings();
            assertEquals(FrontOption.ABOVE, settings.getRideView());
            assertTrue(robot.getTexts().containsAll(List.of("Ride view", "From above")));
            robot.press(Key.DOWN, Key.DOWN, Key.DOWN, Key.RIGHT);
            assertEquals(FrontOption.FRONT, settings.getRideView());
            assertTrue(robot.getTexts().contains("From the front"));
            assertEquals(Units.DEFAULT, getUnits(robot));
            click(robot, RIDE_VIEW, PREVIOUS);
            assertEquals(FrontOption.ABOVE, settings.getRideView());
            click(robot, RIDE_VIEW, NEXT);
            assertEquals(FrontOption.FRONT, settings.getRideView());
        }
    }

    /**
     * Test the difficulty: arcade at first, real with a key or a click, and back.
     */
    @Test
    void testDifficulty()
    {
        try (ScreenRobot robot = open(Strings.REFERENCE))
        {
            final Settings settings = robot.flow.getSettings();
            assertEquals(Difficulty.ARCADE, settings.getDifficulty());
            assertTrue(robot.getTexts().containsAll(List.of("Difficulty", "Arcade")));
            robot.press(Key.DOWN, Key.DOWN, Key.DOWN, Key.DOWN, Key.RIGHT);
            assertEquals(Difficulty.REAL, settings.getDifficulty());
            assertTrue(robot.getTexts().contains("Real"));
            assertEquals(FrontOption.ABOVE, settings.getRideView());
            click(robot, DIFFICULTY, PREVIOUS);
            assertEquals(Difficulty.ARCADE, settings.getDifficulty());
            click(robot, DIFFICULTY, NEXT);
            assertEquals(Difficulty.REAL, settings.getDifficulty());
        }
    }

    /**
     * Test that a key goes to the next choice even when the pointer rests on the left arrow.
     */
    @Test
    void testKeysOverArrow()
    {
        try (ScreenRobot robot = open(Strings.REFERENCE))
        {
            click(robot, WIND, PREVIOUS);
            robot.press(Key.RIGHT);
            assertEquals(Units.DEFAULT, getUnits(robot));
        }
    }

    /**
     * Test that the choices and the example show at once.
     */
    @Test
    void testExample()
    {
        try (ScreenRobot robot = open(Strings.REFERENCE))
        {
            assertTrue(robot.getTexts().containsAll(List.of("Knots",
                                                            "Meters",
                                                            "Celsius",
                                                            "Example: 2.2 m, 15 s, 9 kn, 12º")));
            robot.press(Key.RIGHT);
            assertTrue(robot.getTexts().contains("Example: 2.2 m, 15 s, 17 km/h, 12º"));
            robot.press(Key.RIGHT, Key.DOWN, Key.RIGHT, Key.DOWN, Key.RIGHT);
            assertTrue(robot.getTexts().containsAll(List.of("Beaufort",
                                                            "Feet",
                                                            "Fahrenheit",
                                                            "Example: 7 ft, 15 s, F3, 54º")));
        }
    }

    /**
     * Test that every choice is readable in every language, in the frame, with a name of its own.
     */
    @Test
    void testReadable()
    {
        for (final String language : Strings.LANGUAGES)
        {
            try (ScreenRobot robot = open(language))
            {
                robot.assertReadable(language);
                for (final String id : List.of(WIND, HEIGHT, TEMPERATURE, RIDE_VIEW, DIFFICULTY))
                {
                    final Set<List<String>> shown = new HashSet<>();
                    final int choices = WIND.equals(id) ? WindUnit.values().length : HeightUnit.values().length;
                    for (int choice = 0; choice < choices; choice++)
                    {
                        click(robot, id, NEXT);
                        robot.assertReadable(language + " " + id);
                        shown.add(robot.getTexts());
                    }
                    assertEquals(choices, shown.size());
                }
            }
        }
    }

    /**
     * Test that no widget is over another, all of them in the frame.
     */
    @Test
    void testPlaces()
    {
        try (ScreenRobot robot = open(Strings.REFERENCE))
        {
            int bottom = 0;
            final ScreenPage page = robot.screens.getView().getPage();
            for (final String id : page.getEnabled())
            {
                final ScreenArea area = page.getArea(id).orElseThrow().inset(-ScreenLayout.FOCUS_MARGIN);
                assertTrue(area.y() >= bottom, id);
                bottom = area.y() + area.height();
            }
            assertTrue(bottom < Tuning.VIEW_HEIGHT);
        }
    }

    /**
     * Test that the choice lasts from screen to screen, through a session and a new game.
     */
    @Test
    void testKept()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.click("options");
            robot.press(Key.RIGHT, Key.DOWN, Key.RIGHT, Key.ESCAPE);
            final Units chosen = Units.DEFAULT.with(WindUnit.KILOMETERS).with(HeightUnit.FEET);
            assertEquals(chosen, robot.flow.getSettings().getUnits());
            robot.surf(Slot.DAWN);
            robot.end();
            robot.click("next-day");
            assertEquals(FlowScreen.CALENDAR, robot.flow.getScreen());
            final List<String> texts = robot.play.getScreens().getView().getCanvas().getTexts();
            assertTrue(texts.stream().anyMatch(text -> text.endsWith(" km/h")));
            assertTrue(texts.stream().anyMatch(text -> text.endsWith(" ft")));
            assertTrue(texts.stream().noneMatch(text -> text.endsWith(" kn") || text.endsWith(" m")));
            robot.click("menu");
            robot.click("new-game");
            robot.click(ConfirmScreen.START);
            assertEquals(chosen, robot.flow.getSettings().getUnits());
        }
    }
}
