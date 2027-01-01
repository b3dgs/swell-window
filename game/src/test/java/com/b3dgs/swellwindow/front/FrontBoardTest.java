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
package com.b3dgs.swellwindow.front;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.ColorMapping;
import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetDefinition;
import com.b3dgs.lionengine.graphics.SheetGrid;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.gear.GearLook;
import com.b3dgs.swellwindow.gear.GearMaterial;
import com.b3dgs.swellwindow.surfer.view.BoardLook;
import com.b3dgs.swellwindow.surfer.view.BoardPalette;

/**
 * Test {@link FrontBoard}: the board seen from the front is the one seen from above.
 */
final class FrontBoardTest
{
    /** The scale of the front for the one from above. */
    private static final int SCALE = 2;
    /** The column of the tail in a cell, from the pivot: at the toes of the surfer that lies, for all the boards. */
    private static final int TAIL = -30;
    /** The colors of the skin in the sheet of the surfer. */
    private static final Set<Integer> SKIN = Set.of(Integer.valueOf(0xFFF0B88A), Integer.valueOf(0xFFCC8E68));
    /** The colors of the wetsuit in the sheet of the surfer, but its lines. */
    private static final Set<Integer> SUIT = Set.of(Integer.valueOf(0xFF526C9E), Integer.valueOf(0xFF2E3E68));
    /** The frames of the take-off in which the surfer paddles, its hands in the water. */
    private static final int STROKES = 12;
    /** The colors of the foam around a board that dives, only seen from above. */
    private static final Set<Integer> FOAM = Set.of(Integer.valueOf(0xFFFAFDFC), Integer.valueOf(0xFFBCDFE0));
    /** An equipment without fins. */
    private static final GearLook BARE = new GearLook(GearColor.BLACK, GearColor.BLACK, 0);

    /** The resources. */
    private final Resources resources = Game.createResources();
    /** The renderer. */
    private final RecordingBackend backend = new RecordingBackend();
    /** The images. */
    private final ImageCache images = new ImageCache(resources, backend);
    /** What reads the sheets. */
    private final SheetLoader loader = new SheetLoader(resources);
    /** The sheets. */
    private final SheetGroup group = new SheetGroup(images);
    /** The surfer. */
    private final SpriteSheet surfer = loader.load(group, FrontSheet.SURFER.getKey());
    /** The frame. */
    private final CommandBuffer frame = new CommandBuffer(FrontTuning.WIDTH, FrontTuning.HEIGHT, 1);
    /** What lays the board. */
    private final FrontPen pen = new FrontPen();

    /**
     * Release the sheets.
     */
    @AfterEach
    void close()
    {
        group.release();
    }

    /**
     * Get the look of a red board of fiber glass.
     * 
     * @param shape The shape.
     * @return Its look, the one of its sheet.
     */
    private static BoardLook look(Board shape)
    {
        return new BoardLook(shape, GearMaterial.FIBERGLASS, GearColor.RED);
    }

    /**
     * Draw a board.
     * 
     * @param board The board.
     * @param name The animation of the surfer.
     * @param rank The rank of its cell.
     * @return The command.
     */
    private RecordedCommand draw(FrontBoard board, String name, int rank)
    {
        board.load(surfer);
        frame.clear();
        pen.start(frame, name.endsWith("_left"), 0);
        board.render(pen, surfer.getAnimation(name).getFrame(rank), FrontTuning.TROUGH);
        backend.present(frame);
        return backend.getLastFrame().get(0);
    }

    /**
     * Get the pixel of a piece at a place of the picture.
     * 
     * @param command The piece.
     * @param x The column.
     * @param y The row.
     * @return Its color, clear out of the piece.
     */
    private int getPixel(RecordedCommand command, int x, int y)
    {
        final int column = x - (int) command.getX();
        final int row = y - (int) command.getY();
        final boolean across = column >= 0 && column < command.getSourceWidth();
        if (across && row >= 0 && row < command.getSourceHeight())
        {
            final int width = backend.getTextureWidth(command.getTexture());
            return backend.getPixels(command.getTexture())[(command.getSourceY() + row) * width
                                                           + command.getSourceX()
                                                           + column];
        }
        return 0;
    }

    /**
     * Check if a color hides what is under it.
     * 
     * @param color The color.
     * @return <code>true</code> if it is opaque.
     */
    private static boolean isOpaque(int color)
    {
        return color >>> 24 == 0xFF;
    }

    /**
     * Get the columns a piece shows something opaque in, from the column of the surfer.
     * 
     * @param command The piece.
     * @return The first and the last column.
     */
    private int[] getColumns(RecordedCommand command)
    {
        final int[] columns = IntStream.range(0, FrontTuning.WIDTH)
                                       .filter(x -> IntStream.range(0, FrontTuning.HEIGHT)
                                                             .anyMatch(y -> isOpaque(getPixel(command, x, y))))
                                       .map(x -> x - FrontTuning.SURFER)
                                       .toArray();
        return new int[]
        {
            columns[0], columns[columns.length - 1]
        };
    }

    /**
     * Get the opaque colors of an image.
     * 
     * @param key The image.
     * @return The colors.
     */
    private Set<Integer> getColors(ResourceKey key)
    {
        final Image image = images.load(key);
        final Set<Integer> colors = new HashSet<>();
        for (final int pixel : image.copyToBuffer().copyPixels())
        {
            if (isOpaque(pixel))
            {
                colors.add(Integer.valueOf(pixel));
            }
        }
        image.release();
        return colors;
    }

    /**
     * Get the length of a board seen from above, under a surfer that paddles.
     * 
     * @param shape The shape.
     * @return The rows it shows, in pixels.
     */
    private int getLength(Board shape)
    {
        final SheetDefinition above = loader.read(new ResourceKey("sprites/board.json"));
        final SheetGrid grid = above.getGrid();
        final int cell = above.getAnimations().get("paddle_up").getFrame(0);
        final Image image = images.load(new ResourceKey("sprites/board-" + look(shape).getName() + ".png"));
        final int[] pixels = image.copyToBuffer().copyPixels();
        final int first = cell / grid.columns() * grid.cellHeight() * image.getWidth()
                          + cell % grid.columns() * grid.cellWidth();
        final int length = (int) IntStream.range(0, grid.cellHeight())
                                          .filter(y -> IntStream.range(0, grid.cellWidth())
                                                                .anyMatch(x -> isOpaque(pixels[first
                                                                                               + y * image.getWidth()
                                                                                               + x])))
                                          .count();
        image.release();
        return length;
    }

    /**
     * Test the length of each board: twice the one from above, as the scale of both views, its tail at the same place
     * whatever the length, to both sides; and a longboard far longer than a shortboard.
     */
    @Test
    void testLengths()
    {
        final int[] noses = new int[Board.values().length];
        try (FrontBoard board = new FrontBoard(loader, images))
        {
            for (final Board shape : Board.values())
            {
                board.setLook(look(shape), BARE);
                final int length = SCALE * getLength(shape);
                final int nose = getColumns(draw(board, "trim_right", 0))[1];
                assertEquals(TAIL + length, nose, 2.0, shape.name());
                assertEquals(TAIL, getColumns(draw(board, "floater_right", 0))[0], 2.0, shape.name());
                noses[shape.ordinal()] = nose;
            }
            board.setLook(look(Board.LONGBOARD), BARE);
            final int longest = noses[Board.LONGBOARD.ordinal()];
            // the surfer that goes to the left has its column from the other side
            final int left = FrontTuning.WIDTH - 2 * FrontTuning.SURFER - 1;
            assertEquals(left - longest, getColumns(draw(board, "trim_left", 0))[0], 1.0);
            assertTrue(longest - TAIL >= 1.5 * (noses[Board.SHORTBOARD.ordinal()] - TAIL) - 1.0);
            assertEquals(IntStream.of(noses).max().orElseThrow(), longest);
        }
    }

    /**
     * Test that the sheet of a shape has the parts of the one seen from above, its bands, its stringer and its pad, and
     * nothing more but the fins.
     * 
     * @param shape The shape.
     */
    @ParameterizedTest
    @EnumSource
    void testParts(Board shape)
    {
        final Set<Integer> above = getColors(new ResourceKey("sprites/board-" + look(shape).getName() + ".png"));
        above.removeAll(FOAM);
        final Set<Integer> front = getColors(FrontBoard.getKey(look(shape)));
        assertTrue(front.remove(Integer.valueOf(FrontBoard.FIN)));
        assertEquals(above, front);
    }

    /**
     * Test the colors of each board: for each color and each material, those of the palette of the view from above.
     */
    @Test
    void testColors()
    {
        final Set<Integer> drawn = getColors(FrontBoard.getKey(look(Board.LONGBOARD)));
        try (FrontBoard board = new FrontBoard(loader, images))
        {
            for (final GearColor color : GearColor.values())
            {
                for (final GearMaterial material : GearMaterial.values())
                {
                    final BoardLook look = new BoardLook(Board.LONGBOARD, material, color);
                    board.setLook(look, new GearLook(GearColor.BLACK, GearColor.GREEN, 1));
                    final ColorMapping colors = BoardPalette.of(look)
                                                            .with(FrontBoard.FIN, GearColor.GREEN.getArgb());
                    final int texture = draw(board, "trim_right", 0).getTexture();
                    assertEquals(drawn.stream()
                                      .map(each -> Integer.valueOf(colors.apply(each.intValue())))
                                      .collect(Collectors.toSet()),
                                 IntStream.of(backend.getPixels(texture))
                                          .filter(FrontBoardTest::isOpaque)
                                          .boxed()
                                          .collect(Collectors.toSet()),
                                 color + " " + material);
                }
            }
        }
    }

    /**
     * Test that the surfer stands or lies on each board in each stance: the lowest part of its skin that shows, a foot or
     * a hand, is on the board, unless the surfer has left it. While it paddles, its hands are in the water: its body is
     * on the board.
     * 
     * @param shape The shape.
     */
    @ParameterizedTest
    @EnumSource
    void testFeet(Board shape)
    {
        try (FrontBoard board = new FrontBoard(loader, images))
        {
            board.setLook(look(shape), BARE);
            for (final FrontPose pose : FrontPose.values())
            {
                for (final String name : List.of(pose.getName(false), pose.getName(true)))
                {
                    final int ranks = pose == FrontPose.FALL ? 1 : surfer.getAnimation(name).getFrameCount();
                    for (int rank = 0; rank < ranks; rank++)
                    {
                        final boolean paddles = pose == FrontPose.POPUP && rank < STROKES;
                        assertTrue(paddles ? isLying(board, name, rank) : isOnBoard(board, name, rank),
                                   shape + " " + name + " " + rank);
                    }
                }
            }
        }
    }

    /**
     * Draw a surfer without its board.
     * 
     * @param name The animation.
     * @param rank The rank of its cell.
     * @return The command.
     */
    private RecordedCommand drawBody(String name, int rank)
    {
        frame.clear();
        pen.start(frame, name.endsWith("_left"), 0);
        pen.take(surfer, surfer.getAnimation(name).getFrame(rank));
        pen.lay(FrontTuning.SURFER - (int) surfer.getPivotX(), FrontTuning.TROUGH - surfer.getPivotY());
        backend.present(frame);
        return backend.getLastFrame().get(0);
    }

    /**
     * Check if a surfer lies on its board.
     * 
     * @param board The board.
     * @param name The animation.
     * @param rank The rank of its cell.
     * @return <code>true</code> if its wetsuit is right over the board on some length.
     */
    private boolean isLying(FrontBoard board, String name, int rank)
    {
        final RecordedCommand deck = draw(board, name, rank);
        final RecordedCommand body = drawBody(name, rank);
        return IntStream.range(0, FrontTuning.WIDTH)
                        .filter(x -> IntStream.range(0, FrontTuning.HEIGHT)
                                              .anyMatch(y -> SUIT.contains(Integer.valueOf(getPixel(body, x, y)))
                                                             && IntStream.rangeClosed(1, 2)
                                                                         .anyMatch(down -> isOpaque(getPixel(deck,
                                                                                                             x,
                                                                                                             y + down)))))
                        .count() >= 8L;
    }

    /**
     * Check if the lowest skin of a surfer that shows is on its board.
     * 
     * @param board The board.
     * @param name The animation.
     * @param rank The rank of its cell.
     * @return <code>true</code> if the board is at most two rows under it.
     */
    private boolean isOnBoard(FrontBoard board, String name, int rank)
    {
        final RecordedCommand deck = draw(board, name, rank);
        final RecordedCommand body = drawBody(name, rank);
        for (int pixel = FrontTuning.WIDTH * FrontTuning.HEIGHT - 1; pixel >= 0; pixel--)
        {
            final int x = pixel % FrontTuning.WIDTH;
            final int y = pixel / FrontTuning.WIDTH;
            if (SKIN.contains(Integer.valueOf(getPixel(body, x, y))) && !isOpaque(getPixel(deck, x, y)))
            {
                return IntStream.range(0, 9).anyMatch(at -> isOpaque(getPixel(deck, x + at % 3 - 1, y + at / 3)));
            }
        }
        return false;
    }

    /**
     * Test the fins: more of them show with a larger set, in their color, where the bottom of the board is seen, and none
     * in trim or without any.
     */
    @Test
    void testFins()
    {
        final int[] shown = new int[5];
        try (FrontBoard board = new FrontBoard(loader, images))
        {
            for (int count = 0; count < shown.length; count++)
            {
                board.setLook(look(Board.EGG), new GearLook(GearColor.BLACK, GearColor.GREEN, count));
                for (int rank = 0; rank < surfer.getAnimation("bottom-turn_right").getFrameCount(); rank++)
                {
                    shown[count] += countFins(draw(board, "bottom-turn_right", rank));
                }
                assertEquals(0, countFins(draw(board, "trim_right", 0)));
            }
        }
        assertEquals(0, shown[0]);
        assertTrue(shown[1] > 5, "fins " + shown[1]);
        for (int count = 1; count < shown.length; count++)
        {
            assertTrue(shown[count] > shown[count - 1], count + " fins " + shown[count]);
        }
    }

    /**
     * Count the pixels of green fins.
     * 
     * @param command The board.
     * @return The number of pixels.
     */
    private int countFins(RecordedCommand command)
    {
        return (int) IntStream.range(0, FrontTuning.WIDTH * FrontTuning.HEIGHT)
                              .filter(pixel -> getPixel(command,
                                                        pixel % FrontTuning.WIDTH,
                                                        pixel / FrontTuning.WIDTH) == GearColor.GREEN.getArgb())
                              .count();
    }

    /**
     * Test that the boards have the cells of each animation of the surfer, with its times.
     */
    @Test
    void testAnimations()
    {
        final SheetDefinition boards = loader.read(new ResourceKey("ride/front-board.json"));
        for (final String name : surfer.getAnimationNames())
        {
            final Animation expected = surfer.getAnimation(name);
            final Animation animation = boards.getAnimations().get(name);
            assertEquals(expected.getFrameCount(), animation.getFrameCount(), name);
            assertEquals(expected.getFrameDuration(0), animation.getFrameDuration(0), name);
            assertEquals(expected.getLoop(), animation.getLoop(), name);
        }
        assertEquals("bottom-turn-fins-3_left", FrontBoard.getFinned("bottom-turn_left", 3));
        assertTrue(boards.getAnimations().containsKey("bottom-turn-fins-3_left"));
    }

    /**
     * Test that a board is loaded once, that a fin lost loads nothing, and that one texture only is kept: the sheet as it
     * is drawn and the last board are released.
     */
    @Test
    void testChange()
    {
        final RecordedCommand last;
        final int before = images.size();
        try (FrontBoard board = new FrontBoard(loader, images))
        {
            assertFalse(board.isLoaded());
            assertTrue(board.load(surfer));
            assertFalse(board.load(surfer));
            assertTrue(board.isLoaded());
            final RecordedCommand first = draw(board, "trim_right", 0);
            board.setLook(BoardLook.DRAWN, new GearLook(GearColor.YELLOW, GearColor.BLACK, 3));
            assertFalse(board.load(surfer));
            board.setLook(BoardLook.DRAWN, BARE);
            assertFalse(board.load(surfer));
            board.setLook(new BoardLook(Board.GUN, GearMaterial.CARBON, GearColor.RED), BARE);
            assertFalse(board.isLoaded());
            last = draw(board, "trim_right", 0);
            assertNotEquals(first.getTexture(), last.getTexture());
            assertFalse(backend.isAlive(first.getTexture()));
            assertTrue(backend.isAlive(last.getTexture()));
            assertEquals(before + 1, images.size());
        }
        assertFalse(backend.isAlive(last.getTexture()));
        assertEquals(before, images.size());
    }
}
