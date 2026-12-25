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
package com.b3dgs.swellwindow.wind;

import java.util.Locale;

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.ViewWindow;

/**
 * The pieces of the wind on the sea, drawn for each way they need: the one place that knows their names.
 */
public final class WindSheets implements AutoCloseable
{
    /** Sizes of the streaks. */
    static final int STREAK_SIZES = 3;
    /** Drawings of each size of the streaks but the smallest, that has one. */
    static final int STREAK_DRAWINGS = 3;
    /** Pieces of the streaks: the smallest one, then the other sizes for each drawing. */
    private static final int STREAK_PIECES = 1 + (STREAK_SIZES - 1) * STREAK_DRAWINGS;
    /** Kinds of white caps. */
    static final int CAP_KINDS = 2;
    /** Sizes of the spray. */
    static final int SPRAY_SIZES = 2;

    /** The images. */
    private final SheetGroup group;
    /** The streaks. */
    private final SpriteSheet streaks;
    /** The white caps. */
    private final SpriteSheet caps;
    /** The spray. */
    private final SpriteSheet spray;
    /** The streaks, by piece then by turn. */
    private final Animation[] streakCells = new Animation[STREAK_PIECES * WindBreeze.TURNS];
    /** The white caps, by kind then by rank of {@link Facing}. */
    private final Animation[] capCells = new Animation[CAP_KINDS * Facing.values().length];
    /** The spray, by size then by lean. */
    private final Animation[] sprayCells = new Animation[SPRAY_SIZES * WindBreeze.LEANS];

    /**
     * Load the sheets.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     */
    public WindSheets(Resources resources, ImageCache images)
    {
        super();
        group = new SheetGroup(images);
        final SheetLoader loader = new SheetLoader(resources);
        streaks = loader.load(group, new ResourceKey("sprites/wind-streaks.json"));
        caps = loader.load(group, new ResourceKey("sprites/wind-caps.json"));
        spray = loader.load(group, new ResourceKey("sprites/wind-spray.json"));
        find(streaks, "streak-", streakCells, WindBreeze.TURNS);
        find(spray, "spray-", sprayCells, WindBreeze.LEANS);
        final Facing[] facings = Facing.values();
        for (int index = 0; index < capCells.length; index++)
        {
            final int kind = index / facings.length + 1;
            final Facing facing = facings[index % facings.length];
            capCells[index] = caps.getAnimation("cap-" + kind + '_' + facing.name().toLowerCase(Locale.ROOT));
        }
    }

    /**
     * Find the pieces of each size in each way.
     * 
     * @param sheet The sheet.
     * @param name The start of their names.
     * @param cells The pieces to fill, by size then by way.
     * @param ways The number of ways.
     */
    public static void find(SpriteSheet sheet, String name, Animation[] cells, int ways)
    {
        for (int index = 0; index < cells.length; index++)
        {
            final int size = index / ways + 1;
            cells[index] = sheet.getAnimation(name + size + '_' + index % ways);
        }
    }

    /**
     * Draw a piece on whole pixels of the beach, its middle at a place, if a part of it is in the view.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     * @param sheet The sheet.
     * @param piece The cells of the piece.
     * @param way The part of its life, from 0 included to 1 excluded.
     * @param column The column, in pixels of the beach.
     * @param row The row, in pixels of the beach.
     */
    public static void draw(CommandBuffer commands,
                            ViewWindow window,
                            SpriteSheet sheet,
                            Animation piece,
                            double way,
                            double column,
                            double row)
    {
        final int width = sheet.getCellWidth();
        final int height = sheet.getCellHeight();
        final int half = width / 2;
        final long x = Math.round(column) - window.getLeft() - half;
        final long y = Math.round(row) - window.getTop() - half;
        if (x > -width && y > -height && x < window.getWidth() && y < window.getHeight())
        {
            final Image image = sheet.getImage();
            final int cell = piece.getFrame((int) (way * piece.getFrameCount()));
            commands.add(image.getTexture(),
                         image.getTextureX() + sheet.getCellX(cell),
                         image.getTextureY() + sheet.getCellY(cell),
                         width,
                         height)
                    .position((float) x, (float) y);
        }
    }

    /**
     * Get the piece of a streak.
     * 
     * @param size The size, from 0.
     * @param drawing The drawing, from 0, that the smallest size does not have.
     * @return The rank of the piece in the sheet, from 0.
     */
    static int getStreak(int size, int drawing)
    {
        return size == 0 ? 0 : size + (STREAK_SIZES - 1) * drawing;
    }

    /**
     * Draw a streak.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     * @param grid Its place.
     * @param size The size, from 0.
     * @param turn The turn, as {@link WindBreeze#getTurn()}.
     */
    void drawStreak(CommandBuffer commands, ViewWindow window, WindGrid grid, int size, int turn)
    {
        draw(commands,
             window,
             streaks,
             streakCells[getStreak(size, grid.getDrawing(STREAK_DRAWINGS)) * WindBreeze.TURNS + turn],
             grid.getWay(),
             grid.getX(),
             grid.getY());
    }

    /**
     * Draw a white cap.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     * @param piece The kind, from 0, times the number of directions, more the rank of the one the wind goes to.
     * @param way The part of its life, from 0 included to 1 excluded.
     * @param column The column of its middle, in pixels of the beach.
     * @param row The row of its middle, in pixels of the beach.
     */
    void drawCap(CommandBuffer commands, ViewWindow window, int piece, double way, double column, double row)
    {
        draw(commands, window, caps, capCells[piece], way, column, row);
    }

    /**
     * Draw a plume of spray.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     * @param piece The size, from 0, times {@link WindBreeze#LEANS}, more the lean.
     * @param way The part of its life, from 0 included to 1 excluded.
     * @param column The column of the top of the wave, in pixels of the beach.
     * @param row The row of the top of the wave, in pixels of the beach.
     */
    void drawSpray(CommandBuffer commands, ViewWindow window, int piece, double way, double column, double row)
    {
        draw(commands, window, spray, sprayCells[piece], way, column, row);
    }

    /**
     * Release the images.
     */
    @Override
    public void close()
    {
        group.release();
    }
}
