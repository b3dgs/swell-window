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

import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.Sprite;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.gear.GearLook;

/**
 * The surfer of a sheet in the colors of its equipment: its cell, then over it the part of the board and the one of the
 * wetsuit, each a layer of the same cells that takes the color of its piece. The sheet itself shows a red board and a
 * black wetsuit, that need no layer.
 */
final class SurferLayers implements AutoCloseable
{
    /** The color of the board in the sheets. */
    private static final GearColor DRAWN_BOARD = GearColor.RED;
    /** The color of the wetsuit in the sheets. */
    private static final GearColor DRAWN_SUIT = GearColor.BLACK;

    /** The images of the layers. */
    private final Image[] images;
    /** The surfer. */
    private final Sprite surfer;
    /** The color of the board. */
    private final Sprite board;
    /** The color of the wetsuit. */
    private final Sprite suit;
    /** If the color of the board is to be drawn. */
    private boolean boardShown;
    /** If the color of the wetsuit is to be drawn. */
    private boolean suitShown;

    /**
     * Load the layers of a sheet.
     * 
     * @param sheet The sheet, not owned.
     * @param cache The images of the game.
     * @param path The path of the image of the sheet, without its extension: the start of those of its layers.
     */
    private SurferLayers(SpriteSheet sheet, ImageCache cache, String path)
    {
        super();
        images = new Image[]
        {
            cache.load(new ResourceKey(path + "-board.png")), cache.load(new ResourceKey(path + "-suit.png"))
        };
        surfer = new Sprite(sheet);
        board = new Sprite(sheet, images[0]);
        suit = new Sprite(sheet, images[1]);
    }

    /**
     * Load the layers of a sheet.
     * 
     * @param sheet The sheet, not owned.
     * @param cache The images of the game.
     * @param path The path of the image of the sheet, without its extension.
     * @return The layers, to close.
     */
    static SurferLayers of(SpriteSheet sheet, ImageCache cache, String path)
    {
        return new SurferLayers(sheet, cache, path);
    }

    /**
     * Take the colors of an equipment.
     * 
     * @param look What the equipment shows.
     */
    void setLook(GearLook look)
    {
        boardShown = look.board() != DRAWN_BOARD;
        suitShown = look.suit() != DRAWN_SUIT;
        board.setTint(look.board().getArgb());
        suit.setTint(look.suit().getArgb());
    }

    /**
     * Set the cell shown.
     * 
     * @param cell The cell of the sheet.
     */
    void setFrame(int cell)
    {
        surfer.setFrame(cell);
        board.setFrame(cell);
        suit.setFrame(cell);
    }

    /**
     * Draw the surfer with its board.
     * 
     * @param commands The frame to fill.
     * @param x The horizontal place, in pixels.
     * @param y The vertical place, in pixels.
     */
    void render(CommandBuffer commands, double x, double y)
    {
        surfer.render(commands, x, y);
        if (boardShown)
        {
            board.render(commands, x, y);
        }
        renderSuit(commands, x, y);
    }

    /**
     * Draw the color of the wetsuit alone, over a surfer without its board.
     * 
     * @param commands The frame to fill.
     * @param x The horizontal place, in pixels.
     * @param y The vertical place, in pixels.
     */
    void renderSuit(CommandBuffer commands, double x, double y)
    {
        if (suitShown)
        {
            suit.render(commands, x, y);
        }
    }

    /**
     * Release the images of the layers.
     */
    @Override
    public void close()
    {
        for (final Image image : images)
        {
            image.release();
        }
    }
}
