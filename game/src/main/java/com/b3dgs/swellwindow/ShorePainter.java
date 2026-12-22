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
package com.b3dgs.swellwindow;

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.AnimationLoop;
import com.b3dgs.lionengine.graphics.Animator;
import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.tilemap.AutoTileRules;

/**
 * Draws the edge of the water where the tide puts it, over the tiles of the {@link BeachMap}, which only follow it by
 * cells. In each column of the waves, the wet sand ends at the waterline and the splash starts there, with the tiles of
 * the map; along a waterline that is even from a cell to the next one, the start of the water moves with it too. A
 * strip of thin water and foam, that breathes, goes over the waterline.
 */
final class ShorePainter implements AutoCloseable
{
    /** Rows of a frame of the strip. */
    static final int ROWS = 16;
    /** Row of the waterline in the strip. */
    static final int LINE = 10;

    /** The sheet of the strip: its frames under each other. */
    private static final ResourceKey SHEET = new ResourceKey("sprites/shore.png");
    /** Width of a column, in pixels. */
    private static final int COLUMN = Tuning.VIEW_WAVE_COLUMN;
    /** The cells around a cell of water along the splash. */
    private static final int OVER_SPLASH = AutoTileRules.ALL
                                           & ~(AutoTileRules.SOUTH
                                               | AutoTileRules.SOUTH_EAST
                                               | AutoTileRules.SOUTH_WEST);

    /** The beach under the edge of the water. */
    private final BeachMap map;
    /** The tiles of the beach. */
    private final BeachTiles tiles;
    /** The side of a tile, in pixels. */
    private final int size;
    /** The image of the strip. */
    private final Image image;
    /** The frames of the strip. */
    private final Animator breath = new Animator();
    /** The waterline in each column, in pixels from the outer limit. */
    private final double[] waterline;
    /** The beach of the waterline, <code>null</code> before the first one. */
    private Beach beach;
    /** The level of the tide of the waterline, in meters. */
    private double level;
    /** The first column in the view, in pixels. */
    private int viewLeft;
    /** The first row in the view, in pixels. */
    private int viewTop;
    /** The column after the last one in the view. */
    private int end;
    /** The first of the columns drawn at once, in pixels. */
    private int left;

    /**
     * Create a painter.
     * 
     * @param images The images of the game.
     * @param map The beach.
     * @param length The length of the beach, in meters.
     */
    private ShorePainter(ImageCache images, BeachMap map, double length)
    {
        super();
        this.map = map;
        tiles = map.getTiles();
        size = tiles.getSize();
        image = images.load(SHEET);
        waterline = new double[(int) Math.ceil(length * Tuning.VIEW_SCALE / COLUMN)];
        final int[] frames = new int[image.getHeight() / ROWS];
        for (int frame = 0; frame < frames.length; frame++)
        {
            frames[frame] = frame;
        }
        breath.play(new Animation(frames, Tuning.VIEW_SHORE_SECONDS, AnimationLoop.LOOP));
    }

    /**
     * Create a painter without a waterline yet: nothing to draw.
     * 
     * @param images The images of the game.
     * @param map The beach to draw it over.
     * @param length The length of the beach, in meters.
     * @return The painter.
     */
    static ShorePainter over(ImageCache images, BeachMap map, double length)
    {
        return new ShorePainter(images, map, length);
    }

    /**
     * Follow the tide. A change too small to be seen is left for later.
     * 
     * @param nextBeach The beach.
     * @param nextLevel The level of the tide, in meters.
     */
    void settle(Beach nextBeach, double nextLevel)
    {
        if (nextBeach != beach || Math.abs(nextLevel - level) >= Tuning.VIEW_SHORE_TIDE_STEP)
        {
            beach = nextBeach;
            level = nextLevel;
            for (int column = 0; column < waterline.length; column++)
            {
                final double x = (column + 1.0 / 2.0) * COLUMN / Tuning.VIEW_SCALE;
                // on a pixel of the closest view
                waterline[column] = Math.round(map.toRow(beach.waterline(x, level)) * Tuning.VIEW_WATER_ZOOM)
                               / Tuning.VIEW_WATER_ZOOM;
            }
        }
    }

    /**
     * Get the waterline drawn in a column.
     * 
     * @param column The column, of {@link Tuning#VIEW_WAVE_COLUMN} pixels, from the start of the beach.
     * @return The row, in pixels from the outer limit.
     */
    double getRow(int column)
    {
        return waterline[column];
    }

    /**
     * Go on with the breath of the strip.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        breath.update(stepSeconds);
    }

    /**
     * Draw the edge of the water.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     */
    void render(CommandBuffer commands, ViewWindow window)
    {
        if (beach != null)
        {
            viewLeft = window.getLeft();
            viewTop = window.getTop();
            end = Math.min(waterline.length, (viewLeft + window.getWidth() - 1) / COLUMN + 1);
            final int bottom = viewTop + window.getHeight();
            // the strip over all the ground, so a cell never covers the one of its neighbor
            renderGrounds(commands, bottom);
            renderStrips(commands, bottom);
        }
    }

    /**
     * Get the end of the columns to draw at once: the waterline is on the same row in all of them.
     * 
     * @param start The first column.
     * @param period The pixels between two places where columns are never drawn at once.
     * @return The column after the last one.
     */
    private int findEnd(int start, int period)
    {
        int column = start + 1;
        while (column < end
               && column * COLUMN % period != 0
               && Double.compare(waterline[column], waterline[start]) == 0)
        {
            column++;
        }
        return column;
    }

    /**
     * Draw the ground on both sides of the waterline in all the columns in view.
     * 
     * @param commands The frame to fill.
     * @param bottom The row after the last one in view, in pixels from the outer limit.
     */
    private void renderGrounds(CommandBuffer commands, int bottom)
    {
        int start = viewLeft / COLUMN;
        while (start < end)
        {
            final int next = findEnd(start, size);
            final double row = waterline[start];
            if (row - 2.0 * size < bottom && row + 2.0 * size > viewTop)
            {
                left = start * COLUMN;
                tiles.span(left, next * COLUMN);
                renderGround(commands, row);
            }
            start = next;
        }
    }

    /**
     * Draw the strip in all the columns in view.
     * 
     * @param commands The frame to fill.
     * @param bottom The row after the last one in view, in pixels from the outer limit.
     */
    private void renderStrips(CommandBuffer commands, int bottom)
    {
        final int frame = breath.getFrame() * ROWS;
        int start = viewLeft / COLUMN;
        while (start < end)
        {
            final int next = findEnd(start, image.getWidth());
            final double top = waterline[start] - LINE;
            if (top < bottom && top + ROWS > viewTop)
            {
                final int x = start * COLUMN;
                final int width = next * COLUMN - x;
                final int sheetX = image.getTextureX() + x % image.getWidth();
                final int screenX = x - viewLeft;
                commands.add(image.getTexture(), sheetX, image.getTextureY() + frame, width, ROWS)
                        .position((float) screenX, (float) (top - viewTop));
            }
            start = next;
        }
    }

    /**
     * Draw the ground on both sides of the waterline, in columns of a cell.
     * 
     * @param commands The frame to fill.
     * @param row The waterline, in pixels from the outer limit.
     */
    private void renderGround(CommandBuffer commands, double row)
    {
        final int tx = map.toColumn(left);
        final int top = map.getTop(map.getShoreRow(tx));
        if (map.isShoreEven(tx))
        {
            renderSand(commands, tx, row, top + size);
            renderPart(commands, tiles.find(Terrain.WATER, OVER_SPLASH, tx), 0, row - 2.0 * size);
            renderPart(commands, tiles.find(Terrain.SPLASH, AutoTileRules.ALL, tx), 0, row - size);
        }
        else if (map.isShoreCell(tx))
        {
            // the cells around keep their borders: only inside this one
            renderSand(commands, tx, row, top + size);
            final int above = Curve.clamp(top + size - (int) Math.floor(row), 0, size);
            renderPart(commands, tiles.find(Terrain.SPLASH, AutoTileRules.ALL, tx), above, row - size + above);
        }
    }

    /**
     * Draw the wet sand from the waterline to the bottom of the cell the map has it in, with the tiles the map has
     * there once the water is lower.
     * 
     * @param commands The frame to fill.
     * @param tx The column of the cell.
     * @param row The waterline, in pixels from the outer limit.
     * @param bottom The row after the last one of the cell, in pixels from the outer limit.
     */
    private void renderSand(CommandBuffer commands, int tx, double row, int bottom)
    {
        int y = (int) Math.floor(row);
        while (y < bottom)
        {
            final int ty = map.toCellRow(y);
            final int tile = tiles.find(Terrain.WET_SAND, AutoTileRules.ALL, map.index(tx, ty));
            renderPart(commands, tile, y - map.getTop(ty), y);
            y = map.getTop(ty) + size;
        }
    }

    /**
     * Draw a tile from one of its rows to its end.
     * 
     * @param commands The frame to fill.
     * @param tile The tile.
     * @param firstRow The first row of the tile.
     * @param y The place of that row, in pixels from the outer limit.
     */
    private void renderPart(CommandBuffer commands, int tile, int firstRow, double y)
    {
        final int screenX = left - viewLeft;
        tiles.render(commands, tile, firstRow, screenX, y - viewTop);
    }

    /**
     * Release the image.
     */
    @Override
    public void close()
    {
        image.release();
    }
}
