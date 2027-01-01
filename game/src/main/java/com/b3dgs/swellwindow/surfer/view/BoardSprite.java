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

import java.util.Map;

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.ColorTransform;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetDefinition;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.TrimmedSheet;

/**
 * The board of the surfer seen from above, apart from it: its shape, its length, its color and its material, in the
 * pose that goes with each cell of the surfer. A sheet for each shape, all with the same cells; only the one of the
 * board taken is loaded.
 */
final class BoardSprite implements AutoCloseable
{
    /** The start of the paths of the images. */
    private static final String PATH = "sprites/board";
    /** The cells of the boards, the same for all. */
    private static final ResourceKey SHEET = new ResourceKey(PATH + ".json");

    /** The images of the game. */
    private final ImageCache images;
    /** The grid of the sheets and their pivot. */
    private final SheetDefinition definition;
    /** The cell of the board for each cell of the surfer. */
    private final int[] cells;
    /** The cells of the shape shown in the colors of the board, <code>null</code> before the first one. */
    private TrimmedSheet trimmed;
    /** What it shows, <code>null</code> before the first one. */
    private BoardLook look;
    /** The cell shown. */
    private int cell;

    /**
     * Create without a board yet.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     * @param surfer The sheet of the surfer, with its animations.
     */
    BoardSprite(Resources resources, ImageCache images, SpriteSheet surfer)
    {
        super();
        this.images = images;
        definition = new SheetLoader(resources).read(SHEET);
        cells = find(surfer, definition.getAnimations());
    }

    /**
     * Find the cell of the board that goes with each cell of the surfer: both sheets have the same animations.
     * 
     * @param surfer The sheet of the surfer.
     * @param boards The animations of the boards.
     * @return The cells of the board.
     */
    private static int[] find(SpriteSheet surfer, Map<String, Animation> boards)
    {
        final int[] found = new int[surfer.getCellCount()];
        for (final String name : surfer.getAnimationNames())
        {
            final Animation animation = surfer.getAnimation(name);
            final Animation board = boards.get(name);
            for (int index = 0; index < animation.getFrameCount(); index++)
            {
                found[animation.getFrame(index)] = board.getFrame(index);
            }
        }
        return found;
    }

    /**
     * Get the image of a board.
     * 
     * @param look What it shows.
     * @return The image of its shape.
     */
    static ResourceKey getKey(BoardLook look)
    {
        return new ResourceKey(PATH + '-' + look.getName() + ".png");
    }

    /**
     * Take a board: its sheet is loaded and painted in its colors, unless it is the one shown.
     * 
     * @param next What the board shows.
     */
    void setLook(BoardLook next)
    {
        if (!next.equals(look))
        {
            show(next,
                 new TrimmedSheet(images,
                                  getKey(next),
                                  definition.getGrid(),
                                  ColorTransform.NONE.withMapping(BoardPalette.of(next))));
        }
    }

    /**
     * Take the board of the same surfer in another pose, whose cells are shared.
     * 
     * @param other Its sprite, that has a board.
     */
    void setLook(BoardSprite other)
    {
        if (!other.look.equals(look))
        {
            show(other.look, other.trimmed.share());
        }
    }

    /**
     * Show a board in place of the last one.
     * 
     * @param board What it shows.
     * @param next Its cells, owned.
     */
    private void show(BoardLook board, TrimmedSheet next)
    {
        final TrimmedSheet last = trimmed;
        trimmed = next;
        look = board;
        if (last != null)
        {
            last.close();
        }
    }

    /**
     * Follow the surfer.
     * 
     * @param surferCell The cell of the surfer.
     */
    void setFrame(int surferCell)
    {
        cell = cells[surferCell];
    }

    /**
     * Check if the board is drawn over the surfer: half hidden in white water, its cell has only what shows of it.
     * 
     * @return <code>true</code> to draw it after the surfer, <code>false</code> before.
     */
    boolean isOver()
    {
        return cell >= definition.getGrid().columns() * Facing.values().length;
    }

    /**
     * Draw the board, nothing before the first one.
     * 
     * @param commands The frame to fill.
     * @param x The horizontal place of the surfer, in pixels.
     * @param y The vertical place of the surfer, in pixels.
     */
    void render(CommandBuffer commands, double x, double y)
    {
        if (trimmed != null && trimmed.getWidth(cell) > 0)
        {
            trimmed.getImage()
                 .draw(commands, trimmed.getX(cell), trimmed.getY(cell),
                       trimmed.getWidth(cell), trimmed.getHeight(cell))
                 .pivot((float) (definition.getPivotX() - trimmed.getLeft(cell)),
                        (float) (definition.getPivotY() - trimmed.getTop(cell)))
                 .position((float) x, (float) y);
        }
    }

    /**
     * Release the images.
     */
    @Override
    public void close()
    {
        if (trimmed != null)
        {
            trimmed.close();
            trimmed = null;
            look = null;
        }
    }
}
