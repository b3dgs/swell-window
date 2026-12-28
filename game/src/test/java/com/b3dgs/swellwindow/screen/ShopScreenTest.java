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
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.common.PackedSprites;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.FinSetup;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearMaterial;
import com.b3dgs.swellwindow.gear.GearPiece;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.input.TouchScreen;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.ui.ScreenArea;

/**
 * Test {@link ShopScreen}: the way to it, a purchase of each kind with the keys, the mouse and a finger, and what it
 * says.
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
        robot.click(GearScreen.getId(FlowScreen.SHOP));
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
            robot.goToTabs();
            robot.press(Key.RIGHT, Key.RIGHT, Key.ENTER);
            assertEquals(FlowScreen.EQUIPMENT, robot.flow.getScreen());
            robot.press(Key.UP, Key.RIGHT, Key.RIGHT, Key.ENTER);
            assertEquals(FlowScreen.SHOP, robot.flow.getScreen());
            assertEquals("board-shortboard", robot.getFocus());
            assertFalse(canBuy(robot));

            final Career career = robot.flow.getCareer().orElseThrow();
            robot.repeat(Key.RIGHT, Board.SOFT_TOP.ordinal());
            assertEquals("board-soft-top", robot.getFocus());
            assertTrue(robot.getTexts().contains("Soft top, plastic, red: 250"));
            assertTrue(robot.getTexts().contains("Choose it, then buy it."));
            robot.press(Key.ENTER);
            assertFalse(career.getGear().find(Board.SOFT_TOP).isPresent());
            assertTrue(robot.getTexts().contains("You will have 250 left."));
            assertTrue(canBuy(robot));
            robot.press(Key.DOWN, Key.DOWN, Key.DOWN);
            robot.repeat(Key.LEFT, 2);
            robot.press(Key.RIGHT);
            assertEquals(ShopScreen.BUY, robot.getFocus());
            robot.press(Key.ENTER);
            assertEquals(Board.SOFT_TOP, career.getGear().getSet().getBoard().orElseThrow());
            assertTrue(robot.getTexts().contains("250"));
            assertEquals("board-soft-top", robot.getFocus());
            assertTrue(robot.getTexts().contains("Choose it, then buy it."));
            assertFalse(canBuy(robot));

            robot.press(Key.ESCAPE);
            assertEquals(FlowScreen.EQUIPMENT, robot.flow.getScreen());
        }
    }

    /**
     * Test that a piece is bought in the material and the color chosen, that stay from a model to another.
     */
    @Test
    void testVariant()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            final Career career = open(robot);
            for (final String id : List.of(ShopScreen.id(GearKind.FINS),
                                           ShopScreen.id(GearMaterial.CARBON),
                                           ShopScreen.id(GearColor.YELLOW),
                                           "fins-quad"))
            {
                robot.click(id);
            }
            final GearPiece quad = new GearPiece(FinSetup.QUAD, GearMaterial.CARBON, GearColor.YELLOW);
            assertTrue(robot.getTexts().contains("Quad, carbon fiber, yellow: " + quad.getPrice()));
            robot.click(ShopScreen.BUY);
            assertEquals(quad, career.getGear().getSet().get(GearKind.FINS).orElseThrow().piece());
            assertEquals(Tuning.CAREER_MONEY - quad.getPrice(), career.getCharacter().money());
            // a soft board is only made of plastic
            robot.click(ShopScreen.id(GearKind.BOARD));
            robot.click(ShopScreen.id(GearMaterial.WOOD));
            robot.click(ShopScreen.id(GearColor.BLUE));
            robot.click("board-soft-top");
            assertEquals(new GearPiece(Board.SOFT_TOP, GearMaterial.PLASTIC, GearColor.BLUE),
                         robot.flow.getPiece().orElseThrow());
        }
    }

    /**
     * Test that a piece of each kind can be bought, several of the same being counted.
     */
    @Test
    void testKinds()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            final Career career = open(robot);
            for (final GearKind kind : List.of(GearKind.FINS, GearKind.LEASH, GearKind.WAX, GearKind.COVER))
            {
                robot.click(ShopScreen.id(kind));
                assertTrue(canBuy(robot), kind.name());
                final int before = career.getGear().getItems(kind).size();
                robot.click(ShopScreen.BUY);
                assertEquals(before + 1, career.getGear().getItems(kind).size());
            }
            robot.click(ShopScreen.id(GearKind.WAX));
            // two of the start and the one just bought, of the water of the day
            assertTrue(robot.getTexts().contains("x3"));
            assertFalse(robot.screens.getView().getPage().getEnabled().contains(ShopScreen.id(GearColor.RED)));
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
     * Test that each price over the money has a sign beside it, which does not take a color to be read.
     */
    @Test
    void testPriceSign()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            final Career career = open(robot);
            final long over = GearKind.BOARD.getModels()
                                            .stream()
                                            .map(GearPiece::of)
                                            .filter(piece -> career.buyRefusal(piece).isPresent())
                                            .count();
            assertTrue(over > 0 && over < GearKind.BOARD.getModels().size(), "models over the money: " + over);
            final List<RecordedCommand> signs = robot.draw()
                                                     .stream()
                                                     .filter(command -> PackedSprites.isFrom(robot.backend,
                                                                                             command,
                                                                                             "ui/icons-16.png"))
                                                     .toList();
            assertEquals(over, signs.size());
        }
    }

    /**
     * Test a purchase with a finger, from the shelves to the suit chosen in the inventory.
     */
    @Test
    void testFinger()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            final Career career = open(robot);
            final TouchScreen screen = new TouchScreen(robot.input);
            for (final String id : List.of(ShopScreen.id(GearKind.SUIT),
                                           "suit-5-4",
                                           ShopScreen.id(GearColor.GREEN),
                                           ShopScreen.BUY,
                                           GearScreen.getId(FlowScreen.INVENTORY)))
            {
                final ScreenArea area = robot.screens.getView().getPage().getArea(id).orElseThrow();
                screen.touch(0, area.x() + area.width() / 2.0, area.y() + area.height() / 2.0);
                robot.step();
                screen.lift(0);
                robot.step();
            }
            assertEquals(GearColor.GREEN, career.getGear().find(Wetsuit.SUIT_5_4).orElseThrow().piece().color());
            assertEquals(FlowScreen.INVENTORY, robot.flow.getScreen());
        }
    }

    /**
     * Test that every text of the shop is whole in each language, for each model, material and color, with its price or
     * its refusal.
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
            for (final GearKind kind : GearKind.values())
            {
                robot.click(ShopScreen.id(kind));
                for (final String id : robot.screens.getView().getPage().getEnabled())
                {
                    if (isPiece(id))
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

    /**
     * Check if a widget chooses a model, a material or a color.
     * 
     * @param id Its identifier.
     * @return <code>true</code> if so, <code>false</code> for a move.
     */
    private static boolean isPiece(String id)
    {
        return Stream.of("board-", "fins-", "leash-", "wax-", "suit-", "cover-", "material-", "color-")
                     .anyMatch(id::startsWith);
    }
}
