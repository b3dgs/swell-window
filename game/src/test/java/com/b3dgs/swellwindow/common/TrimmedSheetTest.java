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
package com.b3dgs.swellwindow.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.b3dgs.lionengine.graphics.ColorMapping;
import com.b3dgs.lionengine.graphics.ColorTransform;
import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.PixelBuffer;
import com.b3dgs.lionengine.graphics.SheetGrid;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;

/**
 * Test {@link TrimmedSheet} with the boards, the sheets it is made for.
 */
final class TrimmedSheetTest
{
    /** Bytes of a pixel. */
    private static final int BYTES = 4;
    /** Part of the memory of a whole sheet that its visible parts take at most. */
    private static final double SMALLER = 1.0 / 3.0;

    /** The resources. */
    private final Resources resources = Game.createResources();
    /** The images. */
    private final ImageCache images = new ImageCache(resources, new RecordingBackend());

    /**
     * Get the pixel of a cell, as drawn from its visible part.
     * 
     * @param sheet The cells.
     * @param pixels The pixels of their image.
     * @param cell The cell.
     * @param x The column in the whole cell.
     * @param y The row in the whole cell.
     * @return Its color, clear out of the visible part.
     */
    private static int getPixel(TrimmedSheet sheet, PixelBuffer pixels, int cell, int x, int y)
    {
        final int column = x - sheet.getLeft(cell);
        final int row = y - sheet.getTop(cell);
        final boolean inside = column >= 0
                               && column < sheet.getWidth(cell)
                               && row >= 0
                               && row < sheet.getHeight(cell);
        return inside ? pixels.getPixel(sheet.getX(cell) + column, sheet.getY(cell) + row) : 0;
    }

    /**
     * Test that the cells have the same pixels at the same place, in their new colors, in an image far smaller than the
     * one of the file, which is not kept; and that two sheets of the same colors share it.
     * 
     * @param definition The definition of the cells.
     * @param path The image.
     */
    @ParameterizedTest
    @CsvSource(
    {
        "sprites/board.json, sprites/board-shortboard.png", "sprites/board.json, sprites/board-longboard.png",
        "ride/front-board.json, ride/front-board-gun.png", "ride/front-board.json, ride/front-board-longboard.png"
    })
    void testCells(String definition, String path)
    {
        final ResourceKey key = new ResourceKey(path);
        final SheetGrid grid = new SheetLoader(resources).read(new ResourceKey(definition)).getGrid();
        final Image file = images.load(key);
        final PixelBuffer whole = file.copyToBuffer();
        file.release();
        int edge = 0;
        for (int pixel = 0; edge == 0; pixel++)
        {
            edge = whole.getPixel(pixel % whole.getWidth(), pixel / whole.getWidth());
        }
        final ColorMapping colors = ColorMapping.NONE.with(edge, 0xFF123456);
        final ColorTransform painted = ColorTransform.NONE.withMapping(colors);

        try (TrimmedSheet sheet = new TrimmedSheet(images, key, grid, painted))
        {
            final PixelBuffer pixels = sheet.getImage().copyToBuffer();
            for (int y = 0; y < whole.getHeight(); y++)
            {
                for (int x = 0; x < whole.getWidth(); x++)
                {
                    final int cell = y / grid.cellHeight() * grid.columns() + x / grid.cellWidth();
                    final int drawn = getPixel(sheet, pixels, cell, x % grid.cellWidth(), y % grid.cellHeight());
                    assertEquals(colors.apply(whole.getPixel(x, y)), drawn);
                }
            }
            final long memory = images.getUsedBytes();
            assertEquals((long) BYTES * pixels.getWidth() * pixels.getHeight(), memory);
            assertTrue(memory < SMALLER * BYTES * whole.getWidth() * whole.getHeight(), Long.toString(memory));
            assertFalse(images.has(key, ImageCache.DECODED));

            new TrimmedSheet(images, key, grid, painted).close();
            assertEquals(memory, images.getUsedBytes());
            assertFalse(sheet.getImage().isReleased());
        }
        assertEquals(0L, images.getUsedBytes());
    }
}
