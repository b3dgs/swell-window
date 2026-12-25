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

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.TimingAid;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.play.PlayRobot;
import com.b3dgs.swellwindow.settings.FrontOption;
import com.b3dgs.swellwindow.settings.HeightUnit;
import com.b3dgs.swellwindow.settings.Language;
import com.b3dgs.swellwindow.settings.PaddleOption;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.SoundVolume;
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
    /** The identifier of the line of the sounds. */
    private static final String SOUND = "sound";
    /** The identifier of the line of the language. */
    private static final String LANGUAGE = "language";
    /** The identifier of the line of the help for the timed actions. */
    private static final String TIMING = "timing";
    /** The identifier of the line of the paddle. */
    private static final String PADDLE = "paddle";
    /** The lines, in the order of the focus. */
    private static final List<String> LINES = List.of(SOUND,
                                                      LANGUAGE,
                                                      RIDE_VIEW,
                                                      TIMING,
                                                      PADDLE,
                                                      DIFFICULTY,
                                                      WIND,
                                                      HEIGHT,
                                                      TEMPERATURE);
    /** The number of choices of each line, but the language: it would change what is read. */
    private static final Map<String, Integer> CHOICES = Map.of(SOUND,
                                                               Integer.valueOf(5),
                                                               RIDE_VIEW,
                                                               Integer.valueOf(2),
                                                               TIMING,
                                                               Integer.valueOf(3),
                                                               PADDLE,
                                                               Integer.valueOf(2),
                                                               DIFFICULTY,
                                                               Integer.valueOf(2),
                                                               WIND,
                                                               Integer.valueOf(3),
                                                               HEIGHT,
                                                               Integer.valueOf(2),
                                                               TEMPERATURE,
                                                               Integer.valueOf(2));
    /** Middle of the arrow to the choice before, from the left of its line. */
    private static final double PREVIOUS = 272.0;
    /** Middle of the arrow to the choice after, from the left of its line. */
    private static final double NEXT = 560.0;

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
     * @param x The place from the left of the line.
     */
    private static void click(ScreenRobot robot, String id, double x)
    {
        final ScreenArea area = robot.screens.getView().getPage().getArea(id).orElseThrow();
        robot.input.setPointer(0, area.x() + x, area.y() + area.height() / 2.0, true);
        robot.input.press(PointerButton.LEFT);
        robot.step();
        robot.input.release(PointerButton.LEFT);
        robot.step();
    }

    /**
     * Go down to a line with the keys.
     * 
     * @param robot The robot, on the first line.
     * @param id The identifier of the line.
     */
    private static void goTo(ScreenRobot robot, String id)
    {
        for (int line = 0; line < LINES.indexOf(id); line++)
        {
            robot.press(Key.DOWN);
        }
        assertEquals(id, robot.getFocus());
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
            final List<String> all = new ArrayList<>(LINES);
            all.add(OptionsScreen.MENU);
            assertEquals(all, robot.screens.getView().getPage().getEnabled());
            for (final String id : all)
            {
                assertEquals(id, robot.getFocus());
                robot.press(Key.DOWN);
            }
            Collections.reverse(all);
            for (final String id : all)
            {
                assertEquals(id, robot.getFocus());
                robot.press(Key.UP);
            }
            assertEquals(SOUND, robot.getFocus());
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
            goTo(robot, WIND);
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
            click(robot, TEMPERATURE, 116.0);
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
            goTo(robot, RIDE_VIEW);
            robot.press(Key.RIGHT);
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
            goTo(robot, DIFFICULTY);
            robot.press(Key.RIGHT);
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
     * Test the aids: none at first, as the design asks, then each in turn, kept at once.
     */
    @Test
    void testAids()
    {
        try (ScreenRobot robot = open(Strings.REFERENCE))
        {
            final Settings settings = robot.flow.getSettings();
            assertEquals(TimingAid.NORMAL, settings.getTiming());
            assertEquals(PaddleOption.TAP, settings.getPaddle());
            assertTrue(robot.getTexts().containsAll(List.of("Timing", "Normal", "Paddling", "Tap")));
            goTo(robot, TIMING);
            robot.press(Key.RIGHT);
            assertEquals(TimingAid.WIDE, settings.getTiming());
            robot.press(Key.RIGHT);
            assertEquals(TimingAid.AUTOMATIC, settings.getTiming());
            robot.press(Key.DOWN, Key.RIGHT);
            assertEquals(PaddleOption.HOLD, settings.getPaddle());
            assertTrue(robot.getTexts().containsAll(List.of("Wide, dives by itself", "Hold")));
        }
    }

    /**
     * Test the volume: whole at first, then a quarter less at each press, down to none.
     */
    @Test
    void testSound()
    {
        try (ScreenRobot robot = open(Strings.REFERENCE))
        {
            final Settings settings = robot.flow.getSettings();
            for (final String name : List.of("100%", "75%", "50%", "25%", "Off", "100%"))
            {
                assertTrue(robot.getTexts().contains(name), name);
                assertEquals(name.equals("Off"), settings.getVolume() == SoundVolume.OFF);
                robot.press(Key.RIGHT);
            }
        }
    }

    /**
     * Test the language: the one of the system at first, then each of the game, applied at once with the focus where it
     * was, there on the other screens, and that of the system again.
     */
    @Test
    void testLanguage()
    {
        try (ScreenRobot robot = open("de"))
        {
            assertTrue(robot.getTexts().containsAll(List.of("Sprache", "Wie das System")));
            goTo(robot, LANGUAGE);
            for (final String word : List.of("Language", "Langue", "Idioma", "Sprache", "Língua", "Lingua"))
            {
                robot.press(Key.RIGHT);
                assertTrue(robot.getTexts().contains(word), word);
                assertEquals(LANGUAGE, robot.getFocus());
            }
            assertEquals(Language.IT, robot.flow.getSettings().getLanguage());
            robot.press(Key.ESCAPE);
            assertTrue(robot.getTexts().contains("Opzioni"));
            robot.click("options");
            click(robot, LANGUAGE, NEXT);
            assertEquals(Language.SYSTEM, robot.flow.getSettings().getLanguage());
            assertTrue(robot.getTexts().contains("Sprache"));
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
                                                            "Example: 2.2 m, 15 s, 9 kn, 12°")));
            goTo(robot, WIND);
            robot.press(Key.RIGHT);
            assertTrue(robot.getTexts().contains("Example: 2.2 m, 15 s, 17 km/h, 12°"));
            robot.press(Key.RIGHT, Key.DOWN, Key.RIGHT, Key.DOWN, Key.RIGHT);
            assertTrue(robot.getTexts().containsAll(List.of("Beaufort",
                                                            "Feet",
                                                            "Fahrenheit",
                                                            "Example: 7 ft, 15 s, F3, 54°")));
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
                for (final Map.Entry<String, Integer> line : CHOICES.entrySet())
                {
                    final String id = line.getKey();
                    final Set<List<String>> shown = new HashSet<>();
                    final int choices = line.getValue().intValue();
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
            final List<ScreenArea> places = new ArrayList<>();
            final ScreenPage page = robot.screens.getView().getPage();
            for (final String id : page.getEnabled())
            {
                final ScreenArea area = page.getArea(id).orElseThrow().inset(-ScreenLayout.FOCUS_MARGIN);
                assertTrue(area.x() > 0 && area.x() + area.width() < Tuning.VIEW_WIDTH, id);
                assertTrue(area.y() > 0 && area.y() + area.height() < Tuning.VIEW_HEIGHT, id);
                for (final ScreenArea other : places)
                {
                    assertTrue(area.x() >= other.x() + other.width()
                               || area.y() >= other.y() + other.height()
                               || other.y() >= area.y() + area.height(),
                               id);
                }
                places.add(area);
            }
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
            robot.click(WIND);
            robot.click(WIND);
            robot.click(HEIGHT);
            robot.press(Key.ESCAPE);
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
