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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.resources.MemoryProvider;
import com.b3dgs.lionengine.resources.SaveStore;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.flow.FlowMove;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.Gear;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.gear.GearItem;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearMaterial;
import com.b3dgs.swellwindow.gear.GearModel;
import com.b3dgs.swellwindow.gear.GearPiece;
import com.b3dgs.swellwindow.gear.Leash;
import com.b3dgs.swellwindow.gear.Wax;
import com.b3dgs.swellwindow.input.TouchScreen;
import com.b3dgs.swellwindow.save.SaveSlot;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.ui.ScreenArea;

/**
 * Test {@link InventoryScreen}: a box for each piece, the way to take one, and the pages.
 */
final class InventoryScreenTest
{
    /**
     * Go to the inventory of a new game, with more pieces.
     * 
     * @param robot The robot, on the menu.
     * @param bought The pieces to buy.
     * @return The game.
     */
    private static Career open(ScreenRobot robot, GearPiece... bought)
    {
        final Career career = EquipmentScreenTest.open(robot, bought);
        robot.click(GearScreen.getId(FlowScreen.INVENTORY));
        assertEquals(FlowScreen.INVENTORY, robot.flow.getScreen());
        return career;
    }

    /**
     * Get the boxes with a piece in them.
     * 
     * @param robot The robot.
     * @return Their identifiers, in order.
     */
    private static List<String> getBoxes(ScreenRobot robot)
    {
        final List<String> boxes = new ArrayList<>(robot.screens.getView().getPage().getEnabled());
        boxes.removeIf(id -> !id.startsWith("item-"));
        return boxes;
    }

    /**
     * Get the identifier of the box of a model.
     * 
     * @param career The game.
     * @param model The model.
     * @return The identifier.
     */
    private static String box(Career career, GearModel model)
    {
        return InventoryScreen.id(career.getGear().find(model).orElseThrow());
    }

    /**
     * Save a game in memory.
     * 
     * @param career The game.
     * @return Where it is saved, to load.
     */
    private static SaveSlot save(Career career)
    {
        final MemoryProvider memory = new MemoryProvider();
        SaveSlot.open(new SaveStore(memory), new Log()).write(career);
        return SaveSlot.open(new SaveStore(memory), new Log());
    }

    /**
     * Test the boxes of a new game, the same bars of wax in one, and what is said of the one that has the focus.
     */
    @Test
    void testBoxes()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            final Career career = open(robot, GearPiece.of(Wax.WARM), GearPiece.of(Wax.WARM), GearPiece.of(Wax.WARM));
            // a board, fins, a leash, two waxes, two suits
            assertEquals(7, getBoxes(robot).size());
            assertEquals(box(career, Board.FUNBOARD), robot.getFocus());
            assertTrue(robot.getTexts().contains("Funboard, fiber glass, red"));
            assertTrue(robot.getTexts().contains("State: 100%. Owned: 1"));
            assertTrue(robot.getTexts().contains("Taken to the next session."));
            assertTrue(robot.getTexts().containsAll(List.of("x2", "x3")));
            robot.repeat(Key.RIGHT, 4);
            assertEquals(box(career, Wax.WARM), robot.getFocus());
            assertTrue(robot.getTexts().contains("Warm water wax"));
            assertTrue(robot.getTexts().contains("State: 100%. Owned: 3"));
            assertTrue(robot.getTexts().contains("Stays at home."));
        }
    }

    /**
     * Test that a piece is taken with the button and left with it, by the keys, and that a board cannot be left.
     */
    @Test
    void testTake()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            final Career career = open(robot, GearPiece.of(Board.SOFT_TOP));
            assertFalse(robot.screens.getView().getPage().getEnabled().contains(InventoryScreen.TAKE));
            robot.press(Key.LEFT);
            assertEquals(box(career, Board.FUNBOARD), robot.getFocus());
            robot.press(Key.ENTER);
            assertEquals(Board.SOFT_TOP, career.getGear().getSet().getBoard().orElseThrow());
            // the boards are as new, so that only their sale is on the way down
            robot.press(Key.DOWN);
            assertEquals(InventoryScreen.SELL, robot.getFocus());
            robot.press(Key.DOWN, Key.RIGHT);
            assertEquals(InventoryScreen.TAKE, robot.getFocus());
            robot.press(Key.ENTER);
            assertEquals(Board.FUNBOARD, career.getGear().getSet().getBoard().orElseThrow());

            robot.click(box(career, Leash.STANDARD));
            assertTrue(career.getGear().getSet().has(GearKind.LEASH));
            assertTrue(robot.getTexts().contains("Leave it"));
            robot.click(InventoryScreen.TAKE);
            assertFalse(career.getGear().getSet().has(GearKind.LEASH));
            assertTrue(robot.getTexts().contains("Take it"));
            // a second press on the box does as the button
            robot.click(box(career, Leash.STANDARD));
            assertTrue(career.getGear().getSet().has(GearKind.LEASH));
            robot.press(Key.ESCAPE);
            assertEquals(FlowScreen.EQUIPMENT, robot.flow.getScreen());
        }
    }

    /**
     * Test the choice of a box with a finger.
     */
    @Test
    void testFinger()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            final Career career = open(robot, GearPiece.of(Wax.WARM));
            final TouchScreen screen = new TouchScreen(robot.input);
            for (final String id : List.of(box(career, Wax.WARM), InventoryScreen.TAKE))
            {
                final ScreenArea area = robot.screens.getView().getPage().getArea(id).orElseThrow();
                screen.touch(0, area.x() + area.width() / 2.0, area.y() + area.height() / 2.0);
                robot.step();
                screen.lift(0);
                robot.step();
            }
            assertEquals(Wax.WARM, career.getGear().getSet().get(GearKind.WAX).orElseThrow().getModel());
        }
    }

    /**
     * Test the repair of a worn board: its price is told, it is paid once, the board comes back at its state and is
     * still the one of the next session. The only board is not for sale.
     */
    @Test
    void testRepair()
    {
        final List<GearItem> items = new ArrayList<>(new Career(Tuning.CAREER_SEED).getGear().items());
        items.set(0, new GearItem(1, GearPiece.of(Board.FUNBOARD), 0.35));
        final Career worn = new Career(Tuning.CAREER_SEED,
                                       123,
                                       new Gear(items, new Career(Tuning.CAREER_SEED).getGear().chosen()));
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE, save(worn)))
        {
            robot.flow.ask(FlowMove.CONTINUE);
            robot.flow.ask(FlowMove.INVENTORY);
            robot.step();
            final Career career = robot.flow.getCareer().orElseThrow();
            assertTrue(robot.getTexts().containsAll(List.of("Repair: 125", "Sell: 63", "You need it to surf.")));
            assertFalse(robot.screens.getView().getPage().getEnabled().contains(InventoryScreen.SELL));
            robot.press(Key.DOWN);
            assertEquals(InventoryScreen.REPAIR, robot.getFocus());
            robot.press(Key.ENTER, Key.ENTER);
            assertEquals(Tuning.CAREER_MONEY - 125, career.getCharacter().money());
            assertEquals(0.9, career.getGear().getSet().get(GearKind.BOARD).orElseThrow().state());
            assertTrue(robot.getTexts().containsAll(List.of("Repair", "State: 90%. Owned: 1")));
            assertFalse(robot.screens.getView().getPage().getEnabled().contains(InventoryScreen.REPAIR));
        }
    }

    /**
     * Test the sale of a board: a question first, whose answer in focus keeps it, then the money, the board gone and
     * another one taken; the last one is not to be sold.
     */
    @Test
    void testSell()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            final Career career = open(robot, GearPiece.of(Board.SOFT_TOP));
            final int money = career.getCharacter().money();
            robot.click(box(career, Board.SOFT_TOP));
            robot.click(InventoryScreen.SELL);
            assertTrue(robot.getTexts().contains("Sell it to the surf shop?"));
            assertEquals(InventoryScreen.KEEP, robot.getFocus());
            robot.press(Key.ENTER);
            assertEquals(money, career.getCharacter().money());
            assertFalse(robot.getTexts().contains("Sell it to the surf shop?"));

            robot.click(InventoryScreen.SELL);
            robot.click(box(career, Leash.STANDARD));
            assertFalse(robot.flow.isSelling());
            robot.click(box(career, Board.SOFT_TOP));
            robot.click(InventoryScreen.SELL);
            robot.click(InventoryScreen.SOLD);
            assertEquals(money + 100, career.getCharacter().money());
            assertEquals(Board.FUNBOARD, career.getGear().getSet().getBoard().orElseThrow());
            assertEquals(1, career.getGear().getItems(GearKind.BOARD).size());
            assertFalse(robot.screens.getView().getPage().getEnabled().contains(InventoryScreen.SELL));
        }
    }

    /**
     * Create a game with leashes of all the qualities and colors, twice in another state, so that no two are the same.
     * 
     * @return The game, with 48 leashes over the equipment of a new game.
     */
    private static Career createRich()
    {
        final Gear start = new Career(Tuning.CAREER_SEED).getGear();
        final List<GearItem> items = new ArrayList<>(start.items());
        for (final Leash leash : Leash.values())
        {
            for (final GearColor color : leash.getColors())
            {
                items.add(new GearItem(items.size() + 1, new GearPiece(leash, GearMaterial.PLAIN, color), 0.9));
                items.add(new GearItem(items.size() + 1, new GearPiece(leash, GearMaterial.PLAIN, color), 0.4));
            }
        }
        return new Career(Tuning.CAREER_SEED, 123, new Gear(items, start.chosen()));
    }

    /**
     * Test that a box goes from a page to the next one when there are many pieces, each being in one page.
     */
    @Test
    void testPages()
    {
        final Career career = createRich();
        final SaveSlot saves = save(career);
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE, saves))
        {
            robot.flow.ask(FlowMove.CONTINUE);
            robot.flow.ask(FlowMove.INVENTORY);
            robot.step();
            final Set<String> seen = new HashSet<>(getBoxes(robot));
            assertEquals(InventoryScreen.BOXES - 1, seen.size());
            assertTrue(robot.getTexts().contains("1/2"));
            robot.click(InventoryScreen.MORE);
            assertTrue(robot.getTexts().contains("2/2"));
            seen.addAll(getBoxes(robot));
            int stacks = 0;
            for (final GearKind kind : GearKind.values())
            {
                stacks += robot.flow.getCareer().orElseThrow().getGear().getStacks(kind).size();
            }
            assertEquals(stacks, seen.size());
            robot.assertReadable("second page");
            robot.click(InventoryScreen.MORE);
            assertTrue(robot.getTexts().contains("1/2"));
        }
    }

    /**
     * Test that every text of the inventory is whole in each language, for a piece of each model.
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
        final List<GearItem> items = new ArrayList<>();
        for (final GearKind kind : GearKind.values())
        {
            for (final GearModel model : kind.getModels())
            {
                final List<GearMaterial> materials = model.getMaterials();
                items.add(new GearItem(items.size() + 1,
                                       new GearPiece(model,
                                                     materials.get(materials.size() - 1),
                                                     model.getColors().contains(GearColor.YELLOW) ? GearColor.YELLOW
                                                                                                  : GearColor.PLAIN),
                                       0.5));
            }
        }
        final Career career = new Career(Tuning.CAREER_SEED, 123, new Gear(items, Set.of(1, 24)));
        final SaveSlot saves = save(career);
        try (ScreenRobot robot = new ScreenRobot(language, saves))
        {
            robot.flow.ask(FlowMove.CONTINUE);
            robot.flow.ask(FlowMove.INVENTORY);
            robot.step();
            assertEquals(items.size(), getBoxes(robot).size());
            for (final String id : getBoxes(robot))
            {
                robot.point(id);
                robot.step();
                robot.assertReadable("inventory, " + id);
                robot.click(id);
                robot.assertReadable("shop, " + id);
                robot.click(InventoryScreen.SELL);
                robot.assertReadable("sale, " + id);
                robot.click(InventoryScreen.KEEP);
            }
        }
    }
}
