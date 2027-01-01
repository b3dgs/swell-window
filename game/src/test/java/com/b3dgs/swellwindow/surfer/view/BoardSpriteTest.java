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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.graphics.ColorMapping;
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
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearMaterial;
import com.b3dgs.swellwindow.gear.GearSet;
import com.b3dgs.swellwindow.gear.Wetsuit;

/**
 * Test {@link BoardSprite}, {@link BoardLook} and {@link BoardPalette}.
 */
final class BoardSpriteTest
{
    /** Side of a cell, in pixels. */
    private static final int CELL = 64;
    /** Lengths of the boards in meters, in the order of {@link Board}. */
    private static final List<Double> LENGTHS = List.of(BoardTuning.SHORTBOARD_LENGTH,
                                                        BoardTuning.FISH_LENGTH,
                                                        BoardTuning.HYBRID_LENGTH,
                                                        BoardTuning.FUNBOARD_LENGTH,
                                                        BoardTuning.EGG_LENGTH,
                                                        BoardTuning.LONGBOARD_LENGTH,
                                                        BoardTuning.GUN_LENGTH,
                                                        BoardTuning.SOFT_TOP_LENGTH,
                                                        BoardTuning.RETRO_LENGTH);

    /** The resources. */
    private final Resources resources = Game.createResources();
    /** The renderer. */
    private final RecordingBackend backend = new RecordingBackend();
    /** The images. */
    private final ImageCache images = new ImageCache(resources, backend);
    /** The sheets. */
    private final SheetGroup group = new SheetGroup(images);
    /** The frame. */
    private final CommandBuffer frame = new CommandBuffer(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, 1);

    /**
     * Release the sheets.
     */
    @AfterEach
    void close()
    {
        group.release();
    }

    /**
     * Load a sheet of the surfer.
     * 
     * @param name The name of the file.
     * @return The sheet.
     */
    private SpriteSheet load(String name)
    {
        return new SheetLoader(resources).load(group, new ResourceKey(name));
    }

    /**
     * Draw a board.
     * 
     * @param sprite The board.
     * @return The command.
     */
    private RecordedCommand draw(BoardSprite sprite)
    {
        frame.clear();
        sprite.render(frame, 0.0, 0.0);
        backend.present(frame);
        return backend.getLastFrame().get(0);
    }

    /**
     * Get the rows of the cell drawn that show something, from the pivot.
     * 
     * @param command The command.
     * @return The first row then the last one, positive down the screen.
     */
    private int[] getRows(RecordedCommand command)
    {
        final int[] pixels = backend.getPixels(command.getTexture());
        final int width = backend.getTextureWidth(command.getTexture());
        final int pivot = (int) command.getPivotY();
        final int[] rows = {CELL, -CELL};
        for (int pixel = 0; pixel < command.getSourceWidth() * command.getSourceHeight(); pixel++)
        {
            final int row = pixel / command.getSourceWidth();
            final int column = command.getSourceX() + pixel % command.getSourceWidth();
            if (pixels[(command.getSourceY() + row) * width + column] >>> 24 == 0xFF)
            {
                rows[0] = Math.min(rows[0], row - pivot);
                rows[1] = Math.max(rows[1], row - pivot);
            }
        }
        return rows;
    }

    /**
     * Test that each board has its own length under a surfer that paddles, to the scale of the tuning, with its tail at
     * the same place, at the feet; and that a longboard is far longer than a shortboard.
     */
    @Test
    void testLengths()
    {
        final SpriteSheet sheet = load("sprites/surfer.json");
        final Map<Board, Integer> lengths = new EnumMap<>(Board.class);
        try (BoardSprite sprite = new BoardSprite(resources, images, sheet))
        {
            sprite.setFrame(sheet.getAnimation("paddle_up").getFrame(0));
            for (final Board shape : Board.values())
            {
                sprite.setLook(new BoardLook(shape, GearMaterial.FIBERGLASS, GearColor.WHITE));
                final int[] rows = getRows(draw(sprite));
                assertEquals(16, rows[1], shape.name());
                final int length = rows[1] - rows[0] + 1;
                assertEquals(Math.round(LENGTHS.get(shape.ordinal()).doubleValue() * BoardTuning.BOARD_SCALE),
                             length,
                             shape.name());
                lengths.put(shape, Integer.valueOf(length));
                assertFalse(sprite.isOver());
            }
        }
        assertTrue(lengths.get(Board.LONGBOARD).intValue() >= 1.5 * lengths.get(Board.SHORTBOARD).intValue());
        assertEquals(lengths.values().stream().mapToInt(Integer::intValue).max().orElseThrow(),
                     lengths.get(Board.LONGBOARD).intValue());
    }

    /**
     * Test that the boards follow the surfer on a wave as on the way out, and that the sheet left behind is released.
     */
    @Test
    void testChange()
    {
        final SpriteSheet sheet = load("sprites/rider.json");
        final RecordedCommand last;
        try (BoardSprite sprite = new BoardSprite(resources, images, sheet))
        {
            sprite.setLook(BoardLook.DRAWN);
            final RecordedCommand first = draw(sprite);
            sprite.setLook(new BoardLook(Board.SHORTBOARD, GearMaterial.FIBERGLASS, GearColor.RED));
            assertEquals(first.getTexture(), draw(sprite).getTexture());
            sprite.setLook(new BoardLook(Board.GUN, GearMaterial.CARBON, GearColor.RED));
            sprite.setFrame(sheet.getAnimation("ride_right").getFrame(1));
            last = draw(sprite);
            assertNotEquals(first.getTexture(), last.getTexture());
            assertFalse(backend.isAlive(first.getTexture()));
            assertTrue(backend.isAlive(last.getTexture()));
            assertFalse(sprite.isOver());
            sprite.setFrame(sheet.getAnimation("fall_right").getFrame(2));
            assertTrue(sprite.isOver());
        }
        assertFalse(backend.isAlive(last.getTexture()));
    }

    /**
     * Test that the parts of the sheets are the keys of the colors: all of them are changed but the rim, the pad and
     * the two tones of the foam around a board that dives.
     */
    @Test
    void testKeys()
    {
        final Set<Integer> found = new HashSet<>();
        for (final Board shape : Board.values())
        {
            final var image = images.load(BoardSprite.getKey(new BoardLook(shape, GearMaterial.PLASTIC, GearColor.RED)));
            for (final int pixel : image.copyToBuffer().copyPixels())
            {
                if (pixel >>> 24 == 0xFF)
                {
                    found.add(Integer.valueOf(pixel));
                }
            }
            image.release();
        }
        final ColorMapping colors = BoardPalette.of(new BoardLook(Board.FISH, GearMaterial.WOOD, GearColor.BLUE));
        assertEquals(9, colors.size());
        for (int index = 0; index < colors.size(); index++)
        {
            assertTrue(found.remove(Integer.valueOf(colors.getKey(index))), Integer.toHexString(colors.getKey(index)));
        }
        assertEquals(4, found.size(), found.toString());
    }

    /**
     * Test the colors of a board: its own on its edge whatever the material, another one on its bands, that shows, and
     * a ground that tells wood and carbon from the rest.
     */
    @Test
    void testColors()
    {
        for (final GearColor color : GearColor.values())
        {
            final Set<Integer> grounds = new HashSet<>();
            for (final GearMaterial material : GearMaterial.values())
            {
                final ColorMapping colors = BoardPalette.of(new BoardLook(Board.EGG, material, color));
                assertEquals(color.getArgb(), colors.apply(BoardPalette.EDGE));
                assertNotEquals(colors.apply(BoardPalette.GROUND), colors.apply(BoardPalette.BAND));
                grounds.add(Integer.valueOf(colors.apply(BoardPalette.GROUND)));
            }
            assertEquals(3, grounds.size());
        }
        final ColorMapping drawn = BoardPalette.of(BoardLook.DRAWN);
        // the stringer of the shop, thin and tan on the ground of the board
        assertEquals(BoardPalette.WOOD_STRINGER, drawn.apply(BoardPalette.STRINGER));
        assertEquals(GearColor.RED.getArgb(), drawn.apply(BoardPalette.WEAVE));
    }

    /**
     * Test that the look is the one of the board of the equipment, and stays without any.
     */
    @Test
    void testLook()
    {
        final GearSet set = GearSet.complete(Board.LONGBOARD, Wetsuit.SUIT_4_3, 15.0);
        final BoardLook look = BoardLook.of(set, BoardLook.DRAWN);
        assertSame(Board.LONGBOARD, look.shape());
        assertSame(look, BoardLook.of(set.without(GearKind.BOARD), look));
    }
}
