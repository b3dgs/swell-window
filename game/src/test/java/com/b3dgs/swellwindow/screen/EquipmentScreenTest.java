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

import com.b3dgs.lionengine.input.Key;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearPiece;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.settings.Strings;

/**
 * Test {@link EquipmentScreen}.
 */
final class EquipmentScreenTest
{
    /**
     * Go to the equipment of a new game, with the four suits.
     * 
     * @param robot The robot, on the menu.
     * @return The game.
     */
    private static Career open(ScreenRobot robot)
    {
        robot.newGame();
        final Career career = robot.flow.getCareer().orElseThrow();
        for (final Wetsuit suit : Wetsuit.values())
        {
            if (career.getGear().find(suit).isEmpty())
            {
                career.buy(GearPiece.of(suit));
            }
        }
        assertEquals(Wetsuit.values().length, career.getGear().getItems(GearKind.SUIT).size());
        robot.click("tab-equipment");
        return career;
    }

    /**
     * Test that the gear owned, and only it, can have the focus, from the board chosen.
     */
    @Test
    void testOwned()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            final Career career = open(robot);
            assertEquals("board-" + ScreenTexts.id(career.getGear().getSet().getBoard().orElseThrow()), robot.getFocus());
            final List<String> enabled = robot.screens.getView().getPage().getEnabled();
            for (final Board board : Board.values())
            {
                assertEquals(career.getGear().find(board).isPresent(),
                             enabled.contains("board-" + ScreenTexts.id(board)),
                             board.name());
            }
            final Board board = career.getGear().getSet().getBoard().orElseThrow();
            robot.click("board-shortboard");
            assertEquals(board, career.getGear().getSet().getBoard().orElseThrow());
            assertTrue(robot.getTexts().contains("Funboard: paddling x1.18, duck dive effort x1.50"));
        }
    }

    /**
     * Test the choice of a suit with the keys, what each is worth in the water of the day, and that it is the one of
     * the session.
     */
    @Test
    void testChoose()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            final Career career = open(robot);
            final Wetsuit advised = Wetsuit.forWater(career.getWater());
            assertTrue(robot.getTexts()
                            .contains("Water "
                                      + Math.round(career.getWater())
                                      + "º: "
                                      + advised.getBody()
                                      + "/"
                                      + advised.getLimbs()
                                      + " mm advised"));
            robot.press(Key.DOWN);
            robot.repeat(Key.LEFT, Wetsuit.values().length);
            assertEquals("wetsuit-2-2", robot.getFocus());
            assertFit(robot, career);
            for (final Wetsuit suit : Wetsuit.values())
            {
                robot.press(Key.ENTER);
                assertEquals(suit, career.getGear().getSet().getSuit().orElseThrow());
                assertFit(robot, career);
                robot.press(Key.RIGHT);
            }
            robot.click("board-funboard");
            assertEquals(Board.FUNBOARD, career.getGear().getSet().getBoard().orElseThrow());
            robot.click("go-surfing");
            assertEquals(Wetsuit.SUIT_5_4, robot.flow.getSession().orElseThrow().gear().getSuit().orElseThrow());
        }
    }

    /**
     * Test the warning of a suit too thick, in the warm water of the summer.
     */
    @Test
    void testThick()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            final Career career = open(robot);
            while (Wetsuit.forWater(career.getWater()) == Wetsuit.SUIT_5_4)
            {
                robot.click("next-day");
            }
            robot.click("tab-equipment");
            robot.click("wetsuit-5-4");
            assertTrue(career.getGear().getSet().getSuit().orElseThrow().stepsTo(career.getWater()) < 0);
            assertFit(robot, career);
        }
    }

    /**
     * Assert that the screen says what the suit chosen is worth.
     * 
     * @param robot The robot.
     * @param career The game.
     */
    private static void assertFit(ScreenRobot robot, Career career)
    {
        final int steps = career.getGear().getSet().getSuit().orElseThrow().stepsTo(career.getWater());
        final String texts = String.join("|", robot.getTexts());
        assertEquals(steps == 0, texts.contains("The right suit for this water."));
        assertEquals(steps > 0, texts.contains("too thin"));
        assertEquals(steps < 0, texts.contains("too thick"));
        assertFalse(texts.contains("Gear:"));
    }
}
