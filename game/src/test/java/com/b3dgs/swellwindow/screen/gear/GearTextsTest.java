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
package com.b3dgs.swellwindow.screen.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.Cover;
import com.b3dgs.swellwindow.gear.FinSetup;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.gear.GearItem;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearMaterial;
import com.b3dgs.swellwindow.gear.GearModel;
import com.b3dgs.swellwindow.gear.GearPiece;
import com.b3dgs.swellwindow.gear.Leash;
import com.b3dgs.swellwindow.gear.Wax;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.screen.ScreenRobot;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.ui.ScreenSheet;

/**
 * Test {@link GearTexts}, and that each piece sold has its pictures.
 */
final class GearTextsTest
{
    /** What is said in a water of 14 degrees. */
    private final GearTexts texts = new GearTexts(new ScreenTexts(Strings.load(Game.createResources(),
                                                                               Strings.REFERENCE),
                                                                  new Settings()),
                                                  14.0);

    /**
     * Test the names of pieces made in several materials and colors, in several colors, and in one.
     */
    @Test
    void testName()
    {
        assertEquals("Retro, wood, green",
                     texts.getName(new GearPiece(Board.RETRO, GearMaterial.WOOD, GearColor.GREEN)));
        assertEquals("Basic leash, black", texts.getName(GearPiece.of(Leash.BASIC)));
        assertEquals("Day bag", texts.getName(GearPiece.of(Cover.DAY_BAG)));
        assertEquals("No wax", texts.getNone(GearKind.WAX));
    }

    /**
     * Test what a new piece of each kind changes, with the numbers of the rules.
     */
    @Test
    void testWorth()
    {
        assertEquals("Paddling x1.18, turtle roll effort x1.50, turns x0.80, speed x1.00, damage x1.00",
                     texts.getWorth(GearPiece.of(Board.FUNBOARD)));
        assertTrue(texts.getWorth(GearPiece.of(Board.FISH)).contains(", duck dive effort x"));
        assertEquals("Turns x1.12, speed x1.03, hold x0.85, chance to lose one x0.60",
                     texts.getWorth(GearPiece.of(FinSetup.TWIN, GearMaterial.CARBON)));
        assertEquals("Holds in waves up to 3.5 m, paddling x0.98", texts.getWorth(GearPiece.of(Leash.BIG_WAVE)));
        assertEquals("For water from 13° to 18°, grip today 100%", texts.getWorth(GearPiece.of(Wax.COOL)));
        assertEquals("For water under 14°, grip today 100%", texts.getWorth(GearPiece.of(Wax.COLD)));
        assertEquals("For water from 20° up, grip today 40%", texts.getWorth(GearPiece.of(Wax.TROPICAL)));
        assertEquals("For water under 13°, warmth kept 100%", texts.getWorth(GearPiece.of(Wetsuit.SUIT_5_4)));
        assertEquals("Takes 75% of the damage of the way", texts.getWorth(GearPiece.of(Cover.DAY_BAG)));
    }

    /**
     * Test that the wear of a piece is told.
     */
    @Test
    void testWorn()
    {
        assertEquals("For water from 16° up, warmth kept 50%",
                     texts.getWorth(new GearItem(1, GearPiece.of(Wetsuit.SUIT_3_2), 0.5)));
        assertEquals(5, texts.getLines(new GearItem(1, GearPiece.of(Board.GUN), 0.5)).size());
        assertNotEquals(texts.getWorth(GearPiece.of(Board.GUN)),
                        texts.getWorth(new GearItem(1, GearPiece.of(Board.GUN), 0.5)));
    }

    /**
     * Test that each piece the surf shop can sell has its small picture, and each board its large one.
     */
    @Test
    void testPictures()
    {
        try (ScreenRobot robot = new ScreenRobot(Strings.REFERENCE))
        {
            int count = 0;
            for (final GearKind kind : GearKind.values())
            {
                for (final GearModel model : kind.getModels())
                {
                    count += model.getMaterials().size() * model.getColors().size();
                    model.getMaterials().forEach(material -> model.getColors().forEach(color ->
                    {
                        final String name = ScreenTexts.pieceId(new GearPiece(model, material, color));
                        assertTrue(robot.screens.getArt().getSheet(ScreenSheet.GEAR).hasAnimation(name), name);
                        assertEquals(kind == GearKind.BOARD,
                                     robot.screens.getArt().getSheet(ScreenSheet.BOARDS).hasAnimation(name),
                                     name);
                    }));
                }
            }
            assertEquals(count, robot.screens.getArt().getSheet(ScreenSheet.GEAR).getAnimationNames().size());
        }
    }
}
