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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.lionengine.input.Key;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.career.CareerCost;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.Cover;
import com.b3dgs.swellwindow.gear.FinSetup;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearMaterial;
import com.b3dgs.swellwindow.gear.GearPiece;
import com.b3dgs.swellwindow.gear.GearSet;
import com.b3dgs.swellwindow.gear.GearWarning;
import com.b3dgs.swellwindow.gear.Leash;
import com.b3dgs.swellwindow.gear.Wax;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.input.TouchScreen;
import com.b3dgs.swellwindow.log.LogScript;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.ui.ScreenArea;

/**
 * Test {@link EquipmentScreen}: a choice of each kind, with what it changes and what is wrong with it.
 */
final class EquipmentScreenTest
{
    /**
     * Go to the equipment of a new game, with more pieces.
     * 
     * @param robot The robot, on the menu.
     * @param bought The pieces to buy, some money being given for them.
     * @return The game.
     */
    static Career open(ScreenRobot robot, GearPiece... bought)
    {
        robot.newGame();
        final Career career = robot.flow.getCareer().orElseThrow();
        for (final GearPiece piece : bought)
        {
            assertTrue(career.buy(piece).isEmpty(), piece.toString());
        }
        robot.click("tab-equipment");
        assertEquals(FlowScreen.EQUIPMENT, robot.flow.getScreen());
        return career;
    }

    /**
     * Get what is taken to the next session.
     * 
     * @param career The game.
     * @return The equipment.
     */
    private static GearSet getSet(Career career)
    {
        return career.getGear().getSet();
    }

    /**
     * Test the choice of the fins and of the leash with the keys, and that they are those of the session then of the
     * day after.
     */
    @Test
    void testKeys()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            final GearPiece twin = new GearPiece(FinSetup.TWIN, GearMaterial.CARBON, GearColor.BLUE);
            final Career career = open(robot, twin);
            assertEquals("take-board", robot.getFocus());
            assertTrue(robot.getTexts().contains("Funboard, fiber glass, red"));
            assertTrue(String.join("|", robot.getTexts()).contains("State: 100%\nPaddling x1.18\nTurtle roll effort x1.50"));
            robot.press(Key.DOWN);
            assertEquals("take-fins", robot.getFocus());
            assertTrue(robot.getTexts().contains("Twin fins, carbon fiber, blue"));
            robot.press(Key.RIGHT);
            assertEquals(FinSetup.THRUSTER, getSet(career).get(GearKind.FINS).orElseThrow().getModel());
            robot.press(Key.LEFT, Key.DOWN, Key.RIGHT);
            assertEquals(twin, getSet(career).get(GearKind.FINS).orElseThrow().piece());
            assertFalse(getSet(career).has(GearKind.LEASH));
            assertTrue(robot.getTexts().contains("No leash"));
            assertTrue(robot.getTexts().contains("No leash: each fall sends your board to the shore."));
            assertTrue(robot.getTexts().contains("Slot chosen: Afternoon. Check your equipment."));

            final GearSet taken = getSet(career);
            robot.click("go-surfing");
            assertEquals(taken, robot.flow.getSession().orElseThrow().gear());
            robot.flow.endSession(new CareerCost(60.0, 0.1), LogScript.count(600.0));
            assertEquals(taken, getSet(career));
        }
    }

    /**
     * Test that an equipment with nothing wrong says so, and that the suit is told from the water.
     */
    @Test
    void testWarnings()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            final Career career = open(robot);
            assertEquals(List.of(), GearWarning.of(getSet(career), career.getWater()));
            assertTrue(robot.getTexts().contains("Everything suits this water."));
            assertTrue(robot.getTexts().contains("Water 14°: 4/3 mm advised"));
            assertTrue(robot.getTexts().contains("Slot chosen: Afternoon. Gear: Funboard, 4/3 mm."));
            career.choose(Wetsuit.SUIT_3_2);
            for (final GearKind kind : List.of(GearKind.FINS, GearKind.LEASH, GearKind.WAX))
            {
                career.leave(kind);
            }
            robot.click("tab-equipment");
            assertFalse(robot.getTexts().contains("Everything suits this water."));
            // the three worst ones, that of the line first
            assertFalse(robot.getTexts().contains("Suit too thin: the cold will drain your endurance."));
            robot.point(EquipmentScreen.id(GearKind.SUIT));
            robot.step();
            assertTrue(robot.getTexts().contains("Suit too thin: the cold will drain your endurance."));
            assertTrue(robot.getTexts().contains("No fins: your board will barely hold its line."));
        }
    }

    /**
     * Test a choice with a finger, on both arrows of a line, one piece alone always staying.
     */
    @Test
    void testFinger()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            final Career career = open(robot, GearPiece.of(Board.SOFT_TOP));
            assertEquals(Board.SOFT_TOP, getSet(career).getBoard().orElseThrow());
            final TouchScreen screen = new TouchScreen(robot.input);
            final ScreenArea area = robot.screens.getView().getPage().getArea("take-board").orElseThrow();
            for (final double x : new double[]
            {
                area.x() + area.width() - 20.0, area.x() + 88.0, area.x() + 88.0
            })
            {
                final Board before = getSet(career).getBoard().orElseThrow();
                screen.touch(0, x, area.y() + area.height() / 2.0);
                robot.step();
                screen.lift(0);
                robot.step();
                assertEquals(before == Board.SOFT_TOP ? Board.FUNBOARD : Board.SOFT_TOP,
                             getSet(career).getBoard().orElseThrow());
            }
        }
    }

    /**
     * Test that every text of the equipment is whole in each language, for a piece of each model, the one of its line.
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
            final Career career = open(robot,
                                       new GearPiece(FinSetup.QUAD, GearMaterial.CARBON, GearColor.YELLOW),
                                       new GearPiece(Leash.BIG_WAVE, GearMaterial.PLAIN, GearColor.YELLOW),
                                       GearPiece.of(Cover.SOCK),
                                       GearPiece.of(Cover.DAY_BAG),
                                       GearPiece.of(Wax.COLD),
                                       GearPiece.of(Wax.WARM),
                                       GearPiece.of(Wax.TROPICAL));
            for (final GearKind kind : GearKind.values())
            {
                robot.point(EquipmentScreen.id(kind));
                robot.step();
                for (int choice = 0; choice <= career.getGear().getStacks(kind).size(); choice++)
                {
                    robot.press(Key.RIGHT);
                    assertEquals(EquipmentScreen.id(kind), robot.getFocus());
                    robot.assertReadable("equipment, " + kind + " " + choice);
                }
                if (!kind.isNeeded())
                {
                    career.leave(kind);
                }
            }
        }
    }
}
