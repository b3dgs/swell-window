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

import java.util.Arrays;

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

    /** The width of the view, in pixels. */
    private final int viewWidth;
    /** The height of the view, in pixels. */
    private final int viewHeight;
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
    /** The tiles that may stand for each tile of a rule, itself included. */
    private final int[][] variants;
    /** The rank of the variant of each cell, any number from 0. */
    private final int[] picks;

    /**
     * Create a map without a beach yet: nothing to draw.
     * 
     * @param resources The resources of the game.
     * @param textures The textures of the renderer.
     * @param images The images of the game.
     * @param viewWidth The width of the view, in pixels.
     * @param viewHeight The height of the view, in pixels.
     * @param seed The seed of the game, for the foot of the dune and the variants of the tiles.
     */
    BeachMap(Resources resources, TextureStore textures, ImageCache images, int viewWidth, int viewHeight, long seed)
    {
        super();
        this.viewWidth = viewWidth;
        this.viewHeight = viewHeight;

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
        variants = variants(map.getTileset().getAutoTileRules(), map.getTileset().getTileCount());
        picks = new int[terrains.length];
        for (int index = 0; index < picks.length; index++)
        {
            picks[index] = Randomness.stream(seed, Randomness.Use.TILE, index).nextInt(Integer.MAX_VALUE);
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
     * Get the tiles that stand for each tile.
     * 
     * @param rules The rules of the tiles.
     * @param count The number of tiles.
     * @return The tiles by the tile they stand for, itself included, none for a tile that stands for another.
     */
    private static int[][] variants(AutoTileRules rules, int count)
    {
        final int[][] variants = new int[count][0];
        for (int tile = 0; tile < count; tile++)
        {
            final int base = rules.getBaseTile(tile);
            variants[base] = Arrays.copyOf(variants[base], variants[base].length + 1);
            variants[base][variants[base].length - 1] = tile;
        }
        return variants;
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
        final AutoTileRules rules = map.getTileset().getAutoTileRules();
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
            shape(rules,
                  Math.max(0, left - 1),
                  Math.max(0, bottom - 1),
                  Math.min(getWidth() - 1, right + 1),
                  Math.min(getHeight() - 1, top + 1));
        }
        return changed;
    }

    /**
     * Give the cells of an area the tile of their borders, and its variant.
     * 
     * @param rules The rules of the tiles.
     * @param left The first column.
     * @param bottom The first row.
     * @param right The last column.
     * @param top The last row.
     */
    private void shape(AutoTileRules rules, int left, int bottom, int right, int top)
    {
        map.autoTile(left, bottom, right - left + 1, top - bottom + 1);
        for (int ty = bottom; ty <= top; ty++)
        {
            for (int tx = left; tx <= right; tx++)
            {
                final int[] tiles = variants[rules.getBaseTile(map.get(tx, ty))];
                map.set(tx, ty, tiles[picks[index(tx, ty)] % tiles.length]);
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
    }

    /**
     * Draw the beach in the view.
     * 
     * @param commands The frame to fill.
     * @param left The column at the left of the view, in pixels from the start of the beach.
     */
    void render(CommandBuffer commands, int left)
    {
        chunks.render(commands,
                      left + MARGIN * map.getTileWidth(),
                      MARGIN * map.getTileHeight(),
                      viewWidth,
                      viewHeight);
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
    private int index(int tx, int ty)
    {
        return ty * getWidth() + tx;
    }
}
