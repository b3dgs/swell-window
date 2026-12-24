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
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.input.TouchScreen;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.ui.ScreenArea;

/**
 * Test {@link ShopScreen}: the way to it, a purchase with the keys, the mouse and a finger, and what it says.
 */
final class ShopScreenTest
{
    /**
     * Go to the surf shop of a new game.
     * 
     * @param robot The robot, on the menu.
     * @return The game.
     */
    private static Career open(ScreenRobot robot)
    {
        robot.newGame();
        robot.click("tab-equipment");
        robot.click("shop");
        assertEquals(FlowScreen.SHOP, robot.flow.getScreen());
        return robot.flow.getCareer().orElseThrow();
    }

    /**
     * Check if the button that buys can be used.
     * 
     * @param robot The robot.
     * @return <code>true</code> if it can.
     */
    private static boolean canBuy(ScreenRobot robot)
    {
        return robot.screens.getView().getPage().getEnabled().contains(ShopScreen.BUY);
    }

    /**
     * Test the way there and back with the keys, and that a single press buys nothing.
     */
    @Test
    void testKeys()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            robot.newGame();
            robot.press(Key.UP, Key.RIGHT, Key.RIGHT, Key.ENTER);
            assertEquals(FlowScreen.EQUIPMENT, robot.flow.getScreen());
            robot.press(Key.DOWN, Key.DOWN, Key.LEFT, Key.LEFT, Key.RIGHT);
            assertEquals("shop", robot.getFocus());
            robot.press(Key.ENTER);
            assertEquals(FlowScreen.SHOP, robot.flow.getScreen());
            assertEquals("board-shortboard", robot.getFocus());
            assertFalse(canBuy(robot));

            final Career career = robot.flow.getCareer().orElseThrow();
            robot.repeat(Key.RIGHT, Board.SOFT_TOP.ordinal());
            assertEquals("board-soft-top", robot.getFocus());
            assertTrue(robot.getTexts().contains("Soft top: 250"));
            assertTrue(robot.getTexts().contains("Choose it, then buy it."));
            robot.press(Key.ENTER);
            assertFalse(career.getGear().find(Board.SOFT_TOP).isPresent());
            assertTrue(robot.getTexts().contains("You will have 250 left."));
            assertTrue(canBuy(robot));
            robot.press(Key.DOWN, Key.DOWN);
            robot.repeat(Key.LEFT, 2);
            robot.press(Key.RIGHT);
            assertEquals(ShopScreen.BUY, robot.getFocus());
            robot.press(Key.ENTER);
            assertTrue(career.getGear().find(Board.SOFT_TOP).isPresent());
            assertEquals(Board.SOFT_TOP, career.getGear().getSet().getBoard().orElseThrow());
            assertTrue(robot.getTexts().contains("250"));
            assertEquals("board-soft-top", robot.getFocus());
            assertTrue(robot.getTexts().contains("Choose it, then buy it."));
            assertFalse(canBuy(robot));

            robot.press(Key.ESCAPE);
            assertEquals(FlowScreen.EQUIPMENT, robot.flow.getScreen());
            assertEquals("board-soft-top", robot.getFocus());
        }
    }

    /**
     * Test that what is over the money says so and cannot be bought, chosen or not.
     */
    @Test
    void testNotAffordable()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            final Career career = open(robot);
            robot.click("board-longboard");
            final String refusal = "You do not have enough money. A work day pays " + Tuning.CAREER_PAY + ".";
            assertTrue(robot.getTexts().contains(refusal));
            assertFalse(canBuy(robot));
            robot.click(ShopScreen.BUY);
            assertFalse(career.getGear().find(Board.LONGBOARD).isPresent());
            assertEquals(Tuning.CAREER_MONEY, career.getCharacter().money());
        }
    }

    /**
     * Test a purchase with a finger, from the menu to the suit worn again in the equipment.
     */
    @Test
    void testFinger()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            final Career career = open(robot);
            final TouchScreen screen = new TouchScreen(robot.input);
            for (final String id : new String[]
            {
                "wetsuit-5-4", ShopScreen.BUY, "tab-equipment", "wetsuit-5-4"
            })
            {
                final ScreenArea area = robot.screens.getView().getPage().getArea(id).orElseThrow();
                screen.touch(0, area.x() + area.width() / 2.0, area.y() + area.height() / 2.0);
                robot.step();
                screen.lift(0);
                robot.step();
            }
            assertTrue(career.getGear().find(Wetsuit.SUIT_5_4).isPresent());
            assertEquals(FlowScreen.EQUIPMENT, robot.flow.getScreen());
            assertEquals(Wetsuit.SUIT_5_4, career.getGear().getSet().getSuit().orElseThrow());
        }
    }

    /**
     * Test that every text of the shop is whole in each language, for each piece, with its price or its refusal.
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
            open(robot);
            robot.assertReadable("shop");
            for (final String id : robot.screens.getView().getPage().getEnabled())
            {
                if (id.startsWith("board-") || id.startsWith("wetsuit-"))
                {
                    robot.point(id);
                    robot.step();
                    robot.assertReadable("shop at " + id);
                    robot.click(id);
                    robot.assertReadable("shop on " + id);
                }
            }
        }
    }
}
