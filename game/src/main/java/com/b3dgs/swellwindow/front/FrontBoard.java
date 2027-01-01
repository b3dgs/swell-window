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

import java.util.Map;

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.ColorMapping;
import com.b3dgs.lionengine.graphics.ColorTransform;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetDefinition;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.swellwindow.common.TrimmedSheet;
import com.b3dgs.swellwindow.gear.GearColor;
import com.b3dgs.swellwindow.gear.GearLook;
import com.b3dgs.swellwindow.surfer.view.BoardLook;
import com.b3dgs.swellwindow.surfer.view.BoardPalette;

/**
 * The board of the surfer seen from the front: the one seen from above, with its shape, its length, its color, its
 * material and its fins, in the pose that goes with each cell of the surfer. There is a sheet for each shape, all with
 * the same cells, and only the one of the board taken is loaded, then painted once in the colors of
 * {@link BoardPalette}. A cell has what shows of the board and no more, so it goes over the surfer.
 */
final class FrontBoard implements AutoCloseable
{
    /** The color of the fins in the sheets, that takes the one of the fins of the equipment. */
    static final int FIN = 0xFF5E3C8E;
    /** The start of the paths of the images. */
    private static final String PATH = FrontSheet.PATH + "board";
    /** The cells of the boards, the same for all. */
    private static final ResourceKey SHEET = new ResourceKey(PATH + ".json");

    /** What reads the cells. */
    private final SheetLoader loader;
    /** The images of the game. */
    private final ImageCache images;
    /** The grid of the sheets, their pivot and their animations, <code>null</code> before the first board. */
    private SheetDefinition definition;
    /** The cell of the board for each cell of the surfer. */
    private int[] cells = {};
    /** The number of fins these cells show. */
    private int finned = -1;
    /** The cells of the board in its colors, <code>null</code> before the first one. */
    private TrimmedSheet trimmed;
    /** What the board shows. */
    private BoardLook look = BoardLook.DRAWN;
    /** The color of the fins. */
    private GearColor fins = GearColor.BLACK;
    /** The number of fins. */
    private int count;
    /** If the image is the one of the look and of the fins. */
    private boolean painted;

    /**
     * Create a board, not loaded yet.
     * 
     * @param loader What reads the cells.
     * @param images The images of the game.
     */
    FrontBoard(SheetLoader loader, ImageCache images)
    {
        super();
        this.loader = loader;
        this.images = images;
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
     * Get the name of an animation that shows some fins.
     * 
     * @param name The name of the animation of the surfer, with its side.
     * @param count The number of fins.
     * @return The name of the one of the board, for the poses where the fins are seen.
     */
    static String getFinned(String name, int count)
    {
        final int side = name.lastIndexOf('_');
        return name.substring(0, side) + "-fins-" + count + name.substring(side);
    }

    /**
     * Take a board, to load the next time it is asked for.
     * 
     * @param next What the board shows.
     * @param gear Its fins.
     */
    void setLook(BoardLook next, GearLook gear)
    {
        // without any fin their color does not matter
        final GearColor color = gear.count() > 0 ? gear.fins() : fins;
        painted = painted && next.equals(look) && color == fins;
        look = next;
        fins = color;
        count = gear.count();
    }

    /**
     * Load the board taken, unless it is.
     * 
     * @param surfer The sheet of the surfer, with its animations.
     * @return <code>true</code> if it has been loaded, <code>false</code> if it was.
     */
    boolean load(SpriteSheet surfer)
    {
        if (definition == null)
        {
            definition = loader.read(SHEET);
        }
        if (finned != count)
        {
            cells = find(surfer);
            finned = count;
        }
        final boolean missing = !painted;
        if (missing)
        {
            final TrimmedSheet last = trimmed;
            final ColorMapping colors = BoardPalette.of(look).with(FIN, fins.getArgb());
            trimmed = new TrimmedSheet(images,
                                     getKey(look),
                                     definition.getGrid(),
                                     ColorTransform.NONE.withMapping(colors));
            release(last);
            painted = true;
        }
        return missing;
    }

    /**
     * Find the cell of the board that goes with each cell of the surfer: both sheets have the same animations, and the
     * boards have more for the poses that show the fins.
     * 
     * @param surfer The sheet of the surfer.
     * @return The cells of the board.
     */
    private int[] find(SpriteSheet surfer)
    {
        final Map<String, Animation> boards = definition.getAnimations();
        final int[] found = new int[surfer.getCellCount()];
        for (final String name : surfer.getAnimationNames())
        {
            final Animation animation = surfer.getAnimation(name);
            final Animation board = boards.getOrDefault(getFinned(name, count), boards.get(name));
            for (int index = 0; index < animation.getFrameCount(); index++)
            {
                found[animation.getFrame(index)] = board.getFrame(index);
            }
        }
        return found;
    }

    /**
     * Check if the board taken is loaded.
     * 
     * @return <code>true</code> if so.
     */
    boolean isLoaded()
    {
        return painted;
    }

    /**
     * Draw the board, loaded.
     * 
     * @param pen What lays the pieces.
     * @param cell The cell of the surfer.
     * @param row The row of the middle of the deck under the surfer, in pixels.
     */
    void render(FrontPen pen, int cell, double row)
    {
        render(pen, cell, FrontTuning.SURFER, row);
    }

    /**
     * Draw the board of a surfer anywhere on the wave.
     * 
     * @param pen What draws it.
     * @param cell The cell of the surfer.
     * @param column The column of the surfer.
     * @param row The row of the deck.
     */
    void render(FrontPen pen, int cell, int column, double row)
    {
        pen.take(definition.getGrid(), trimmed, cells[cell]);
        pen.lay(column - (int) definition.getPivotX(), row - definition.getPivotY());
    }

    /**
     * Release the cells of a board.
     * 
     * @param shown The cells, <code>null</code> for none.
     */
    private static void release(TrimmedSheet shown)
    {
        if (shown != null)
        {
            shown.close();
        }
    }

    /**
     * Release the image.
     */
    @Override
    public void close()
    {
        release(trimmed);
        trimmed = null;
        painted = false;
    }
}
