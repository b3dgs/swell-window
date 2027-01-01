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

import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.Sprite;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.gear.GearColor;

/**
 * The surfer of a sheet with its equipment: its board, then its cell over it, then the part of the wetsuit, a layer of
 * the same cells that takes its color. The sheet itself shows a black wetsuit, that needs no layer.
 */
final class SurferLayers implements AutoCloseable
{
    /** The color of the wetsuit in the sheets. */
    private static final GearColor DRAWN_SUIT = GearColor.BLACK;

    /** The sheet of the wetsuit. */
    private final SheetGroup group;
    /** The board. */
    private final BoardSprite board;
    /** The surfer. */
    private final Sprite surfer;
    /** The color of the wetsuit. */
    private final Sprite suit;
    /** If the color of the wetsuit is to be drawn. */
    private boolean suitShown;

    /**
     * Load the layers of a sheet, without a board yet.
     * 
     * @param resources The resources of the game.
     * @param sheet The sheet, not owned.
     * @param cache The images of the game.
     * @param path The path of the image of the sheet, without its extension: the start of the one of its wetsuit.
     */
    private SurferLayers(Resources resources, SpriteSheet sheet, ImageCache cache, String path)
    {
        super();
        group = new SheetGroup(cache);
        board = new BoardSprite(resources, cache, sheet);
        surfer = new Sprite(sheet);
        suit = new Sprite(new SheetLoader(resources).load(group, new ResourceKey(path + "-suit.json")));
    }

    /**
     * Load the layers of a sheet, without a board yet.
     * 
     * @param resources The resources of the game.
     * @param sheet The sheet, not owned.
     * @param cache The images of the game.
     * @param path The path of the image of the sheet, without its extension.
     * @return The layers, to close.
     */
    static SurferLayers of(Resources resources, SpriteSheet sheet, ImageCache cache, String path)
    {
        return new SurferLayers(resources, sheet, cache, path);
    }

    /**
     * Take the look of an equipment.
     * 
     * @param boardLook What the board shows.
     * @param suitColor The color of the wetsuit.
     */
    void setLook(BoardLook boardLook, GearColor suitColor)
    {
        board.setLook(boardLook);
        suitShown = suitColor != DRAWN_SUIT;
        suit.setTint(suitColor.getArgb());
    }

    /**
     * Take the look of the same surfer in other layers.
     * 
     * @param other The layers.
     */
    void setLook(SurferLayers other)
    {
        board.setLook(other.board);
        suitShown = other.suitShown;
        suit.setTint(other.suit.getTint());
    }

    /**
     * Set the cell shown.
     * 
     * @param cell The cell of the sheet.
     */
    void setFrame(int cell)
    {
        board.setFrame(cell);
        surfer.setFrame(cell);
        suit.setFrame(cell);
    }

    /**
     * Draw the surfer with its board, under it, or over it in white water.
     * 
     * @param commands The frame to fill.
     * @param x The horizontal place, in pixels.
     * @param y The vertical place, in pixels.
     */
    void render(CommandBuffer commands, double x, double y)
    {
        final boolean over = board.isOver();
        if (!over)
        {
            board.render(commands, x, y);
        }
        renderAlone(commands, x, y);
        if (over)
        {
            board.render(commands, x, y);
        }
    }

    /**
     * Draw the surfer without its board.
     * 
     * @param commands The frame to fill.
     * @param x The horizontal place, in pixels.
     * @param y The vertical place, in pixels.
     */
    void renderAlone(CommandBuffer commands, double x, double y)
    {
        surfer.render(commands, x, y);
        if (suitShown)
        {
            suit.render(commands, x, y);
        }
    }

    /**
     * Release the images.
     */
    @Override
    public void close()
    {
        board.close();
        group.release();
    }
}
