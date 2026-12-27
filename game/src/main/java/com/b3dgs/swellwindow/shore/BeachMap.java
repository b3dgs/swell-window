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
package com.b3dgs.swellwindow.shore;

import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.TextureStore;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.tilemap.TileMap;
import com.b3dgs.lionengine.tilemap.TileMapChunks;
import com.b3dgs.lionengine.tilemap.TilesetLoader;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewWindow;

/**
 * The beach seen from above, as a map of tiles: the shore at the bottom, the ocean at the top. The map covers the beach
 * from end to end, as high as the sea goes, and a cell around it, then the open sea of the far view over it: plain deep
 * water, laid once. The cell {@code (0, 0)} is at the bottom left. The tileset animates the tiles of the water.
 * 
 * <p>
 * The tiles are plain ones: the limits between the terrains are curves, painted over the cells they go through by the
 * {@link ShorePages}, with the same frames. To use on the thread that runs the game only.
 * </p>
 */
public final class BeachMap implements AutoCloseable
{
    /** The tileset. */
    private static final ResourceKey TILESET = new ResourceKey("tiles/beach.json");
    /** Cells around the beach on each side. */
    private static final int MARGIN = 1;
    /** Length of the beach, in pixels. */
    private static final int LENGTH = (int) Math.ceil(Tuning.BEACH_UNITS
                                                      * Tuning.BEACH_UNIT_WIDTH
                                                      * Tuning.VIEW_SCALE);
    /** Side of a chunk drawn at once, in cells. */
    private static final int CHUNK = 8;
    /** Columns of cells whose limits are painted at once: few, so that a frame that paints stays cheap. */
    private static final int PART = 4;

    /** The height of the beach, from the land to the farthest water, in pixels. */
    private final int beachHeight;
    /** The tiles. */
    private final TileMap map;
    /** The chunks of the map, drawn at once. */
    private final TileMapChunks chunks;
    /** The tiles by terrain. */
    private final BeachTiles tiles;
    /** The painted limits. */
    private final ShorePages pages;

    /**
     * Create a map without a beach yet: nothing to draw.
     * 
     * @param resources The resources of the game.
     * @param textures The textures of the renderer.
     * @param images The images of the game.
     * @param viewWidth The width of the view without zoom, in pixels.
     * @param viewHeight The height of the view without zoom, in pixels.
     * @param seed The seed of the game, for the foot of the dune and the variants of the tiles.
     */
    public BeachMap(Resources resources,
                    TextureStore textures,
                    ImageCache images,
                    int viewWidth,
                    int viewHeight,
                    long seed)
    {
        super();
        beachHeight = viewHeight;

        final SheetGroup group = new SheetGroup(images);
        final var tileset = new TilesetLoader(resources).load(group, TILESET);
        final int tile = tileset.getGrid().cellWidth();
        final int farHeight = viewHeight + SeaTuning.SEA_FAR_ROWS;
        map = new TileMap(group, TILESET, cells(LENGTH, tile), cells(farHeight, tile));
        group.release();
        tileset.apply(map.getTileset());
        // the chunks of a view between two chunks, and one more to come
        chunks = TileMapChunks.create(map,
                                      textures,
                                      CHUNK,
                                      (chunks(cells(viewWidth, tile)) + 2) * chunks(map.getHeight()));

        tiles = new BeachTiles(map.getTileset(), seed, map.getWidth() * map.getHeight());
        pages = new ShorePages(images,
                               textures,
                               tiles,
                               new ShorePages.Area(PART, map.getWidth(), cells(viewHeight, tile), viewHeight),
                               this::lay,
                               seed);
        for (int cell = cells(viewHeight, tile) * map.getWidth(); cell < map.getWidth() * map.getHeight(); cell++)
        {
            lay(Terrain.DEEP_WATER, cell);
        }
    }

    /**
     * Get the number of cells that cover a length, the margin included.
     * 
     * @param pixels The length, in pixels.
     * @param tile The side of a cell, in pixels.
     * @return The number of cells.
     */
    private static int cells(int pixels, int tile)
    {
        return (pixels + tile - 1) / tile + 2 * MARGIN;
    }

    /**
     * Get the number of chunks that hold a line of cells.
     * 
     * @param cells The number of cells.
     * @return The number of chunks.
     */
    private static int chunks(int cells)
    {
        return (cells + CHUNK - 1) / CHUNK;
    }

    /**
     * Show a beach. What is in the view is painted when it is drawn.
     * 
     * @param beach The beach.
     * @param shore What the tide and the waves have done to it.
     */
    public void show(Beach beach, Shore shore)
    {
        pages.show(beach, shore);
    }

    /**
     * Move the water and the splash: their tiles go through their frames.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    public void update(double stepSeconds)
    {
        map.update(stepSeconds);
        tiles.update(stepSeconds);
        pages.update(stepSeconds);
    }

    /**
     * Draw the beach in the view: the tiles, then the painted cells over them.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     */
    public void render(CommandBuffer commands, ViewWindow window)
    {
        pages.prepare(window);
        chunks.render(commands,
                      window.getLeft() + MARGIN * map.getTileWidth(),
                      beachHeight - window.getTop() - window.getHeight() + MARGIN * map.getTileHeight(),
                      window.getWidth(),
                      window.getHeight());
        pages.render(commands, window);
    }

    /**
     * Give a cell the plain tile of a terrain.
     * 
     * @param terrain The terrain.
     * @param cell The rank of the cell, by rows from the bottom.
     */
    private void lay(Terrain terrain, int cell)
    {
        final int tx = cell % getWidth();
        final int ty = cell / getWidth();
        final int tile = tiles.getPlain(terrain, cell);
        if (map.get(tx, ty) != tile)
        {
            map.set(tx, ty, tile);
        }
    }

    /**
     * Get the number of columns.
     * 
     * @return The number of cells in a row.
     */
    int getWidth()
    {
        return map.getWidth();
    }

    /**
     * Get the number of rows.
     * 
     * @return The number of cells in a column.
     */
    int getHeight()
    {
        return map.getHeight();
    }

    /**
     * Get the tile of a cell.
     * 
     * @param tx The column, from the left.
     * @param ty The row, from the bottom.
     * @return The tile, {@link TileMap#EMPTY} before its part of the beach has been in the view.
     */
    int getTile(int tx, int ty)
    {
        return map.get(tx, ty);
    }

    /**
     * Release the textures and the tiles.
     */
    @Override
    public void close()
    {
        pages.close();
        map.close();
    }
}
