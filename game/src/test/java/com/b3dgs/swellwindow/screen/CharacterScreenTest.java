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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.input.Key;
import com.b3dgs.swellwindow.body.Character;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.settings.HeightUnit;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.settings.TextFormat;
import com.b3dgs.swellwindow.settings.Units;

/**
 * Test {@link CharacterScreen}.
 */
final class CharacterScreenTest
{
    /**
     * Test that the screen shows the character, the money and the leave days once, and that nothing in it can change.
     */
    @Test
    void testCharacter()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.newGame();
            robot.click("tab-character");
            final Character character = robot.flow.getCareer().orElseThrow().getCharacter();
            final List<String> texts = robot.getTexts();
            for (final String value : List.of(TextFormat.fixed(character.height(), 2, ".") + " m",
                                              Math.round(character.weight()) + " kg",
                                              Math.round(character.level() * 100.0) + "%",
                                              Math.round(character.endurance() * 100.0) + "%",
                                              Math.round(character.form() * 100.0) + "%",
                                              Integer.toString(character.money()),
                                              Integer.toString(character.leaveDays()),
                                              "Free day."))
            {
                assertEquals(1L, texts.stream().filter(value::equals).count(), value);
            }
            assertEquals(List.of("tab-character",
                                 "tab-calendar",
                                 "tab-equipment",
                                 "tab-log",
                                 "menu",
                                 "go-surfing",
                                 "next-day"),
                         robot.screens.getView().getPage().getEnabled());
        }
    }

    /**
     * Test the height of the character in feet and inches.
     */
    @Test
    void testFeet()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.flow.getSettings().setUnits(Units.DEFAULT.with(HeightUnit.FEET));
            robot.newGame();
            robot.click("tab-character");
            final double height = robot.flow.getCareer().orElseThrow().getCharacter().height();
            final long inches = Math.round(height / 0.0254);
            assertTrue(robot.getTexts().contains(inches / 12 + "'" + inches % 12 + "\""));
            robot.assertReadable("character");
        }
    }

    /**
     * Test the focus and the buttons of the preparation from this screen.
     */
    @Test
    void testButtons()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.newGame();
            robot.goToTabs();
            robot.press(Key.ENTER);
            assertEquals(FlowScreen.CHARACTER, robot.flow.getScreen());
            assertEquals("tab-character", robot.getFocus());
            robot.press(Key.DOWN);
            assertEquals("menu", robot.getFocus());
            robot.press(Key.RIGHT, Key.RIGHT);
            assertEquals("next-day", robot.getFocus());
            final int day = robot.flow.getCareer().orElseThrow().getDay();
            robot.press(Key.ENTER);
            assertEquals(day + 1, robot.flow.getCareer().orElseThrow().getDay());
            assertEquals(FlowScreen.CALENDAR, robot.flow.getScreen());
            assertTrue(robot.screens.isShown());
        }
    }
}
