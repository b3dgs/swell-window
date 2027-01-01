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
package com.b3dgs.swellwindow.surfer.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.body.Comfort;
import com.b3dgs.swellwindow.body.Energy;
import com.b3dgs.swellwindow.common.PackedSprites;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearMaterial;
import com.b3dgs.swellwindow.gear.GearSet;
import com.b3dgs.swellwindow.gear.GearUse;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * Test {@link SurferLayers}, and the {@link SurferSprite} without its board.
 */
final class SurferLayersTest
{
    /** Water temperature, in degrees Celsius. */
    private static final double WATER = 15.0;
    /** The columns of a cell of a board, in pixels. */
    private static final int CELL = 64;
    /** The path of the images. */
    private static final String PATH = "sprites/surfer";

    /** The resources. */
    private final Resources resources = Game.createResources();
    /** The renderer. */
    private final RecordingBackend backend = new RecordingBackend();
    /** The images. */
    private final ImageCache images = new ImageCache(resources, backend);
    /** The sheets. */
    private final SheetGroup group = new SheetGroup(images);
    /** The frame. */
    private final CommandBuffer frame = new CommandBuffer(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, 8);

    /**
     * Release the sheet.
     */
    @AfterEach
    void close()
    {
        group.release();
    }

    /**
     * Present the frame, and clear it for the next one.
     * 
     * @return Its commands.
     */
    private List<RecordedCommand> present()
    {
        backend.present(frame);
        frame.clear();
        return backend.getLastFrame();
    }

    /**
     * Check if a piece is a board.
     * 
     * @param command The piece.
     * @return <code>true</code> if so.
     */
    private boolean isBoard(RecordedCommand command)
    {
        return PackedSprites.getImage(backend, command).startsWith("sprites/board-");
    }

    /**
     * Get the pivot of a board in its whole cell.
     * 
     * @param command The board.
     * @return The column, in pixels.
     */
    private float getPivotX(RecordedCommand command)
    {
        return command.getPivotX() + PackedSprites.getSourceX(backend, command) % CELL;
    }

    /**
     * Test that the board is under the surfer, on the same pivot in its larger cell, and that only a color of wetsuit that
     * is not the one of the sheet takes a layer over it, at the same cell and place.
     */
    @Test
    void testLayers()
    {
        final SpriteSheet sheet = new SheetLoader(resources).load(group, new ResourceKey(PATH + ".json"));
        final int texture;
        try (SurferLayers layers = SurferLayers.of(resources, sheet, images, PATH))
        {
            layers.setFrame(sheet.getColumns() + 1);
            layers.render(frame, 40.0, 60.0);
            assertEquals(1, present().size());

            layers.setLook(BoardLook.DRAWN, GearColor.BLACK);
            layers.render(frame, 40.0, 60.0);
            assertEquals(2, present().size());

            layers.setLook(BoardLook.DRAWN, GearColor.YELLOW);
            layers.render(frame, 40.0, 60.0);
            final List<RecordedCommand> drawn = present();
            assertEquals(3, drawn.size());
            assertTrue(isBoard(drawn.get(0)));
            assertEquals(32.0F, getPivotX(drawn.get(0)));
            assertEquals(GearColor.YELLOW.getArgb(), drawn.get(2).getTint());
            for (final RecordedCommand command : drawn)
            {
                assertEquals(40.0F, command.getX());
                assertEquals(60.0F, command.getY());
            }
            for (final RecordedCommand command : drawn.subList(1, 3))
            {
                assertEquals(sheet.getCellX(1), command.getSourceX());
                assertEquals(sheet.getCellHeight(), command.getSourceY());
            }
            layers.renderAlone(frame, 40.0, 60.0);
            assertEquals(2, present().size());
            texture = drawn.get(2).getTexture();
            assertTrue(backend.isAlive(texture));
        }
        assertFalse(backend.isAlive(texture));
    }

    /**
     * Test that a board in the white water is drawn over the surfer, that has the foam in its own cell.
     */
    @Test
    void testOver()
    {
        final SpriteSheet sheet = new SheetLoader(resources).load(group, new ResourceKey(PATH + ".json"));
        try (SurferLayers layers = SurferLayers.of(resources, sheet, images, PATH))
        {
            layers.setLook(BoardLook.DRAWN, GearColor.BLACK);
            layers.setFrame(sheet.getAnimation("paddle_up").getFrame(0));
            layers.render(frame, 40.0, 60.0);
            assertEquals(List.of(true, false), present().stream().map(this::isBoard).toList());
            layers.setFrame(sheet.getAnimation("tumble").getFrame(0));
            layers.render(frame, 40.0, 60.0);
            assertEquals(List.of(false, true), present().stream().map(this::isBoard).toList());
        }
    }

    /**
     * Test that a board gone to the shore is not drawn any more under the surfer, whose suit keeps its color.
     */
    @Test
    void testSwim()
    {
        final GearSet set = GearSet.complete(Board.FUNBOARD, Wetsuit.SUIT_4_3, WATER).without(GearKind.LEASH);
        final GearUse gear = new GearUse(set, WATER, 1.0, new RandomSource(4L));
        final Surfer surfer = new Surfer(1000.0, 500.0, 60.0, new Energy(), gear, new Comfort());
        final BeachView view = new BeachView(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, 1000.0, surfer);
        try (SurferSprite sprite = new SurferSprite(resources, images, surfer))
        {
            sprite.setLook(new BoardLook(Board.LONGBOARD, GearMaterial.WOOD, GearColor.BLUE), GearColor.GREEN);
            sprite.render(frame, view, 1.0, 0.0);
            final List<RecordedCommand> with = present();
            assertEquals(3, with.size());

            gear.tumble(0.5, 2.0);
            assertFalse(gear.hasBoard());
            sprite.render(frame, view, 1.0, 0.0);
            final List<RecordedCommand> without = present();
            assertEquals(2, without.size());
            assertEquals(with.get(1).getTexture(), without.get(0).getTexture());
            assertEquals(with.get(1).getSourceX(), without.get(0).getSourceX());
            assertEquals(GearColor.GREEN.getArgb(), without.get(1).getTint());

            gear.land();
            sprite.render(frame, view, 1.0, 0.0);
            assertEquals(3, present().size());
        }
    }
}
