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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.lionengine.input.Key;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.career.QuickSession;
import com.b3dgs.swellwindow.career.QuickSetting;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.input.TouchScreen;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.ui.ScreenArea;

/**
 * Test {@link QuickScreen}: a session at once, each line with the keys, the mouse and a finger, and the buttons.
 */
final class QuickScreenTest
{
    /** What is said of waves out of reach. */
    private static final String FAR = "Too big for now: the waves break farther out than you can go.";

    /**
     * Test that two presses from the menu start the session as it always was, and that going back starts none.
     */
    @Test
    void testStart()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.press(Key.DOWN, Key.ENTER);
            assertEquals(FlowScreen.QUICK_SESSION, robot.flow.getScreen());
            assertEquals(QuickScreen.START, robot.getFocus());
            robot.press(Key.ESCAPE);
            assertEquals(FlowScreen.MENU, robot.flow.getScreen());
            robot.press(Key.DOWN, Key.ENTER, Key.ENTER);
            assertEquals(FlowScreen.SESSION, robot.flow.getScreen());
            assertEquals(CareerSession.quick(Difficulty.ARCADE), robot.flow.getSession().orElseThrow());
        }
    }

    /**
     * Test the first values shown, in the units of the player.
     */
    @Test
    void testValues()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.click("quick-session");
            for (final String text : new String[]
            {
                "Quick session", "Morning", "Clear", "Falling", "13°", "Funboard", "1.1 m", "10 s",
                "Slightly from the right", "8 kn", "From the land, right", "Wetsuit for this water: 4/3 mm"
            })
            {
                assertTrue(robot.getTexts().contains(text), text);
            }
            assertFalse(robot.getTexts().contains(FAR));
        }
    }

    /**
     * Test that up and down go through all the lines and that right goes to the next choice of each.
     */
    @Test
    void testKeys()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.click("quick-session");
            final QuickSession quick = robot.flow.getQuick();
            robot.repeat(Key.UP, QuickSetting.values().length);
            for (final QuickSetting setting : QuickSetting.values())
            {
                assertEquals(ScreenTexts.id(setting), robot.getFocus());
                final int rank = quick.getRank(setting);
                robot.press(Key.RIGHT);
                assertEquals((rank + 1) % setting.getCount(), quick.getRank(setting), setting.name());
                robot.press(Key.LEFT);
                assertEquals(rank, quick.getRank(setting), setting.name());
                robot.press(Key.DOWN);
            }
            assertTrue(quick.isNatural());
        }
    }

    /**
     * Test a line with a finger, on it for the next choice and on its arrow for the one before.
     */
    @Test
    void testFinger()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.click("quick-session");
            final QuickSession quick = robot.flow.getQuick();
            final TouchScreen screen = new TouchScreen(robot.input);
            final ScreenArea area = robot.screens.getView().getPage().getArea("slot").orElseThrow();
            assertTrue(area.height() >= ChoiceRow.HEIGHT);
            screen.touch(0, area.x() + area.width() - 20.0, area.y() + 30.0);
            robot.step();
            screen.lift(0);
            robot.step();
            assertEquals(Slot.AFTERNOON.ordinal(), quick.getRank(QuickSetting.SLOT));
            for (int time = 0; time < 2; time++)
            {
                screen.touch(0, area.x() + 270.0, area.y() + 30.0);
                robot.step();
                screen.lift(0);
                robot.step();
            }
            assertEquals(Slot.DAWN.ordinal(), quick.getRank(QuickSetting.SLOT));
            assertTrue(robot.getTexts().contains("Dawn"));
        }
    }

    /**
     * Test the buttons that draw the session at random and go back to the first choices, and that what was drawn is
     * what is played.
     */
    @Test
    void testRandom()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.click("quick-session");
            final QuickSession quick = robot.flow.getQuick();
            robot.click(QuickScreen.RANDOM);
            assertEquals(QuickScreen.RANDOM, robot.getFocus());
            assertFalse(quick.isNatural());
            robot.click(QuickScreen.DEFAULT);
            assertTrue(quick.isNatural());
            robot.click(QuickScreen.RANDOM);
            final CareerSession drawn = quick.create(Difficulty.ARCADE);
            robot.click(QuickScreen.START);
            assertEquals(drawn, robot.flow.getSession().orElseThrow());
            assertEquals(Tuning.VIEW_DAY, drawn.day());
        }
    }

    /**
     * Test that every choice of every line is whole in each language, and the warning of the waves out of reach.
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
            robot.click("quick-session");
            for (final QuickSetting setting : QuickSetting.values())
            {
                for (int rank = 0; rank < setting.getCount(); rank++)
                {
                    robot.click(ScreenTexts.id(setting));
                    robot.assertReadable("quick session " + setting + " " + rank);
                }
            }
            robot.flow.getQuick().choose(QuickSetting.SWELL_HEIGHT, QuickSetting.SWELL_HEIGHT.getCount() - 1);
            robot.flow.getQuick().choose(QuickSetting.SWELL_PERIOD, QuickSetting.SWELL_PERIOD.getCount() - 1);
            robot.flow.getQuick().choose(QuickSetting.WIND_SPEED, QuickSetting.WIND_SPEED.getCount() - 1);
            robot.flow.getQuick().choose(QuickSetting.WIND_DIRECTION, 0);
            robot.flow.getQuick().choose(QuickSetting.TIDE, 2);
            robot.click("board");
            robot.assertReadable("quick session out of reach");
            if (Strings.REFERENCE.equals(language))
            {
                assertTrue(robot.getTexts().contains(FAR));
            }
        }
    }
}
