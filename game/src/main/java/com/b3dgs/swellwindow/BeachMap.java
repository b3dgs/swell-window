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

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.TextureStore;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.tilemap.AutoTileRules;
import com.b3dgs.lionengine.tilemap.TileMap;
import com.b3dgs.lionengine.tilemap.TileMapChunks;
import com.b3dgs.lionengine.tilemap.TilesetLoader;

/**
 * The beach seen from above, as a map of tiles: the shore at the bottom, the ocean at the top. The map covers the beach
 * from end to end, as high as the view, and a cell around it, so that no border of a terrain ends at the edge of the
 * frame. The cell {@code (0, 0)} is at the bottom left. The tileset animates the tiles of the water and of the splash.
 * To use on the thread that runs the game only.
 */
final class BeachMap implements AutoCloseable
{
    /** The tileset. */
    private static final ResourceKey TILESET = new ResourceKey("tiles/beach.json");
    /** Cells around the beach on each side. */
    private static final int MARGIN = 1;
    /** Length of the beach, in pixels. */
    private static final int LENGTH = (int) Math.ceil(Tuning.BEACH_UNITS
                                                      * Tuning.BEACH_UNIT_WIDTH
                                                      * Tuning.VIEW_SCALE);
    /** Middle of a cell, in cells. */
    private static final double HALF = 0.5;
    /** Side of a chunk drawn at once, in cells. */
    private static final int CHUNK = 8;

    /** The height of the beach, as high as the view without zoom, in pixels. */
    private final int beachHeight;
    /** The tiles. */
    private final TileMap map;
    /** The chunks of the map, drawn at once. */
    private final TileMapChunks chunks;
    /** The size of a cell, in meters. */
    private final double cellSize;
    /** The distance of the foot of the dune from the shoreline in each column, in meters. */
    private final double[] dune;
    /** The terrain of each cell, by rows from the bottom. */
    private final Terrain[] terrains;
    /** The terrains to come, reused at each change. */
    private final Terrain[] next;
    /** The tiles by terrain. */
    private final BeachTiles tiles;
    /** The row of the cell the waterline crosses in each column. */
    private final int[] shoreRows;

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
    BeachMap(Resources resources, TextureStore textures, ImageCache images, int viewWidth, int viewHeight, long seed)
    {
        super();
        beachHeight = viewHeight;

        final SheetGroup group = new SheetGroup(images);
        final var tileset = new TilesetLoader(resources).load(group, TILESET);
        final int tile = tileset.getGrid().cellWidth();
        map = new TileMap(group, TILESET, cells(LENGTH, tile), cells(viewHeight, tile));
        group.release();
        tileset.apply(map.getTileset());
        // the chunks of a view between two chunks, and one more to come
        chunks = TileMapChunks.create(map,
                                      textures,
                                      CHUNK,
                                      (chunks(cells(viewWidth, tile)) + 2) * chunks(map.getHeight()));

        cellSize = tile / (double) Tuning.VIEW_SCALE;
        dune = new double[map.getWidth()];
        for (int tx = 0; tx < dune.length; tx++)
        {
            dune[tx] = Tuning.VIEW_DUNE_FOOT + Tuning.VIEW_DUNE_WANDER * wander(seed, getX(tx) / Tuning.VIEW_DUNE_TURN);
        }
        terrains = new Terrain[map.getWidth() * map.getHeight()];
        next = new Terrain[terrains.length];
        tiles = new BeachTiles(map.getTileset(), seed, terrains.length);
        shoreRows = new int[map.getWidth()];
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
     * Get the place of a line that wanders smoothly between random turns.
     * 
     * @param seed The seed of the game.
     * @param place The place along the line, a turn being at each whole number.
     * @return The distance from the mean line, from -1 to 1.
     */
    private static double wander(long seed, double place)
    {
        final double turn = Math.floor(place);
        final RandomSource from = Randomness.stream(seed, Randomness.Use.DUNE, (long) turn);
        final RandomSource to = Randomness.stream(seed, Randomness.Use.DUNE, (long) turn + 1L);
        return Curve.mix(Randomness.even(from), Randomness.even(to), Curve.smooth(place - turn));
    }

    /**
     * Show a beach. Only the areas of the cells whose terrain changes are tiled again, each in the columns of a chunk.
     * 
     * @param beach The beach.
     * @param shore What the tide and the waves have done to it.
     * @return <code>true</code> if a terrain changed.
     */
    boolean show(Beach beach, Shore shore)
    {
        for (int tx = 0; tx < getWidth(); tx++)
        {
            final double x = getX(tx);
            final Terrain.Lines lines = shore.lines(beach, x, dune[tx]);
            shoreRows[tx] = Math.max(0, Math.min(getHeight() - 1, toCellRow((int) toRow(lines.waterline()))));
            for (int ty = 0; ty < getHeight(); ty++)
            {
                final double y = getY(ty);
                next[index(tx, ty)] = Terrain.of(new Terrain.Cell(y, cellSize),
                                                 beach.depth(x, y) + shore.level(),
                                                 lines);
            }
        }
        Terrain.step(next, getWidth());
        Terrain.thin(next, getWidth());
        // all the tiles first, since the borders look at the cells of the next columns
        place();
        boolean changed = false;
        for (int first = 0; first < getWidth(); first += CHUNK)
        {
            changed |= change(first, Math.min(first + CHUNK, getWidth()));
        }
        return changed;
    }

    /**
     * Give the cells whose terrain changes a tile of the next one, without its borders yet.
     */
    private void place()
    {
        final AutoTileRules rules = map.getTileset().getAutoTileRules();
        for (int index = 0; index < next.length; index++)
        {
            if (next[index] != terrains[index])
            {
                map.set(index % getWidth(),
                        index / getWidth(),
                        rules.match(next[index].ordinal(), AutoTileRules.ALL));
            }
        }
    }

    /**
     * Give the cells of some columns their next terrain, and the tiles of its borders.
     * 
     * @param first The first column.
     * @param end The column after the last one.
     * @return <code>true</code> if a terrain changed.
     */
    private boolean change(int first, int end)
    {
        int left = getWidth();
        int right = -1;
        int bottom = getHeight();
        int top = -1;
        for (int cell = 0; cell < (end - first) * getHeight(); cell++)
        {
            final int tx = first + cell % (end - first);
            final int ty = cell / (end - first);
            final int index = index(tx, ty);
            if (next[index] != terrains[index])
            {
                terrains[index] = next[index];
                left = Math.min(left, tx);
                right = Math.max(right, tx);
                bottom = Math.min(bottom, ty);
                top = Math.max(top, ty);
            }
        }
        final boolean changed = right >= 0;
        if (changed)
        {
            // the cells around the changed ones have borders to change too
            shape(Math.max(0, left - 1),
                  Math.max(0, bottom - 1),
                  Math.min(getWidth() - 1, right + 1),
                  Math.min(getHeight() - 1, top + 1));
        }
        return changed;
    }

    /**
     * Give the cells of an area the tile of their borders, and its variant.
     * 
     * @param left The first column.
     * @param bottom The first row.
     * @param right The last column.
     * @param top The last row.
     */
    private void shape(int left, int bottom, int right, int top)
    {
        map.autoTile(left, bottom, right - left + 1, top - bottom + 1);
        for (int ty = bottom; ty <= top; ty++)
        {
            for (int tx = left; tx <= right; tx++)
            {
                map.set(tx, ty, tiles.vary(map.get(tx, ty), index(tx, ty)));
            }
        }
    }

    /**
     * Move the water and the splash: their tiles go through their frames.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        map.update(stepSeconds);
        tiles.update(stepSeconds);
    }

    /**
     * Draw the beach in the view.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     */
    void render(CommandBuffer commands, ViewWindow window)
    {
        chunks.render(commands,
                      window.getLeft() + MARGIN * map.getTileWidth(),
                      beachHeight - window.getTop() - window.getHeight() + MARGIN * map.getTileHeight(),
                      window.getWidth(),
                      window.getHeight());
    }

    /**
     * Get the tiles.
     * 
     * @return The tiles by terrain, at the frame the map shows.
     */
    BeachTiles getTiles()
    {
        return tiles;
    }

    /**
     * Get the row of the beach at a distance from the shoreline.
     * 
     * @param place The distance, in meters.
     * @return The row, in pixels from the outer limit.
     */
    double toRow(double place)
    {
        return beachHeight - (place + Tuning.VIEW_LAND) * Tuning.VIEW_SCALE;
    }

    /**
     * Get the column of cells of a place alongshore.
     * 
     * @param x The place, in pixels from the start of the beach.
     * @return The column.
     */
    int toColumn(int x)
    {
        return Math.floorDiv(x, map.getTileWidth()) + MARGIN;
    }

    /**
     * Get the row of cells of a row of the beach.
     * 
     * @param y The row, in pixels from the outer limit.
     * @return The row of cells, from the bottom.
     */
    int toCellRow(int y)
    {
        return Math.floorDiv(beachHeight - y - 1, map.getTileHeight()) + MARGIN;
    }

    /**
     * Get the first row of the beach in a row of cells.
     * 
     * @param ty The row of cells, from the bottom.
     * @return The row, in pixels from the outer limit.
     */
    int getTop(int ty)
    {
        return beachHeight - (ty - MARGIN + 1) * map.getTileHeight();
    }

    /**
     * Get the cell the waterline crosses in a column.
     * 
     * @param tx The column.
     * @return Its row, from the bottom.
     */
    int getShoreRow(int tx)
    {
        return shoreRows[tx];
    }

    /**
     * Check if the edge of the water can be moved inside its cell, which only shows sand under it.
     * 
     * @param tx The column.
     * @return <code>true</code> if the cell and the ones on its sides are the edge of the water or near it.
     */
    boolean isShoreCell(int tx)
    {
        final int ty = shoreRows[tx];
        final int before = shoreRows[Math.max(0, tx - 1)];
        final int after = shoreRows[Math.min(getWidth() - 1, tx + 1)];
        return Math.max(Math.abs(before - ty), Math.abs(after - ty)) <= 1 && isShore(tx, ty);
    }

    /**
     * Check if the edge of the water is straight around a column, with nothing but water in front of it, so that the
     * start of the water can be moved too.
     * 
     * @param tx The column.
     * @return <code>true</code> if the column and the ones on its sides are the same.
     */
    boolean isShoreEven(int tx)
    {
        final int ty = shoreRows[tx];
        boolean even = tx > 0 && tx < getWidth() - 1 && ty + 2 < getHeight();
        for (int x = tx - 1; x <= tx + 1 && even; x++)
        {
            even = shoreRows[x] == ty
                   && isShore(x, ty)
                   && getTerrain(x, ty + 1) == Terrain.WATER
                   && getTerrain(x, ty + 2).compareTo(Terrain.WATER) >= 0;
        }
        return even;
    }

    /**
     * Check if a cell is the edge of the water, over wet sand.
     * 
     * @param tx The column.
     * @param ty The row, from the bottom.
     * @return <code>true</code> if so.
     */
    private boolean isShore(int tx, int ty)
    {
        return ty > 0 && getTerrain(tx, ty) == Terrain.SPLASH && getTerrain(tx, ty - 1) == Terrain.WET_SAND;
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
     * Get the place alongshore of the middle of a column.
     * 
     * @param tx The column, from the left.
     * @return The place, in meters.
     */
    double getX(int tx)
    {
        return (tx - MARGIN + HALF) * cellSize;
    }

    /**
     * Get the distance from the shoreline of the middle of a row.
     * 
     * @param ty The row, from the bottom.
     * @return The distance, in meters, positive toward the ocean.
     */
    double getY(int ty)
    {
        return (ty - MARGIN + HALF) * cellSize - Tuning.VIEW_LAND;
    }

    /**
     * Get the terrain of a cell.
     * 
     * @param tx The column, from the left.
     * @param ty The row, from the bottom.
     * @return The terrain, <code>null</code> before the first beach.
     */
    Terrain getTerrain(int tx, int ty)
    {
        return terrains[index(tx, ty)];
    }

    /**
     * Get the tile of a cell.
     * 
     * @param tx The column, from the left.
     * @param ty The row, from the bottom.
     * @return The tile, {@link TileMap#EMPTY} before the first beach.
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
        map.close();
    }

    /**
     * Get the rank of a cell, by rows from the bottom.
     * 
     * @param tx The column.
     * @param ty The row.
     * @return The rank.
     */
    int index(int tx, int ty)
    {
        return ty * getWidth() + tx;
    }
}
