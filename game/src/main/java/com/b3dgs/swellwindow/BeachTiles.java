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

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.Animator;
import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.tilemap.AutoTileRules;
import com.b3dgs.lionengine.tilemap.Tileset;

/**
 * The tiles of the beach by terrain: which one stands for a cell, and the drawing of a part of one at any row, for what
 * the cells of the map cannot follow. The animated tiles share one clock, the one of the map when both go on together.
 */
final class BeachTiles
{
    /** The tiles. */
    private final Tileset tileset;
    /** The rules of the tiles. */
    private final AutoTileRules rules;
    /** The tiles that may stand for each tile of a rule, itself included. */
    private final int[][] variants;
    /** The rank of the variant of each cell, any number from 0. */
    private final int[] picks;
    /** The clock of the animated tiles. */
    private final Animator clock = new Animator();
    /** The side of a tile, in pixels. */
    private final int size;
    /** The first column drawn, in pixels from the start of the beach. */
    private int left;
    /** The column after the last one drawn, in pixels from the start of the beach. */
    private int right;

    /**
     * Create the tiles.
     * 
     * @param tileset The tiles, with their rules and their animations.
     * @param seed The seed of the game, for the variants.
     * @param cells The number of cells to pick a variant for.
     */
    BeachTiles(Tileset tileset, long seed, int cells)
    {
        super();
        this.tileset = tileset;
        rules = tileset.getAutoTileRules();
        size = tileset.getSheet().getCellWidth();
        variants = variants(rules, tileset.getTileCount());
        picks = new int[cells];
        for (int index = 0; index < cells; index++)
        {
            picks[index] = Randomness.stream(seed, Randomness.Use.TILE, index).nextInt(Integer.MAX_VALUE);
        }
        clock.play(tileset.getAnimation(rules.match(Terrain.SPLASH.ordinal(), AutoTileRules.ALL)));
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
     * Get the size of a tile.
     * 
     * @return The side, in pixels.
     */
    int getSize()
    {
        return size;
    }

    /**
     * Get the variant of a tile in a cell.
     * 
     * @param tile The tile of a rule, or one that stands for it.
     * @param cell The rank of the cell.
     * @return The tile to show, always the same in a cell.
     */
    int vary(int tile, int cell)
    {
        final int[] tiles = variants[rules.getBaseTile(tile)];
        return tiles[picks[cell] % tiles.length];
    }

    /**
     * Get the tile of a terrain in a cell.
     * 
     * @param terrain The terrain.
     * @param neighbors The cells around that have it, as the masks of {@link AutoTileRules}.
     * @param cell The rank of the cell.
     * @return The tile to show.
     */
    int find(Terrain terrain, int neighbors, int cell)
    {
        return vary(rules.match(terrain.ordinal(), neighbors), cell);
    }

    /**
     * Go on with the clock.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        clock.update(stepSeconds);
    }

    /**
     * Set the columns of the parts to draw, all in one column of cells.
     * 
     * @param from The first column, in pixels from the start of the beach.
     * @param to The column after the last one, in pixels from the start of the beach.
     */
    void span(int from, int to)
    {
        left = from;
        right = to;
    }

    /**
     * Draw a tile from one of its rows to its end, in the columns of {@link #span(int, int)}.
     * 
     * @param commands The frame to fill.
     * @param tile The tile, its present frame being drawn.
     * @param firstRow The first row of the tile, its height to draw nothing.
     * @param x The place of the first column in the view, in pixels.
     * @param y The place of the first row in the view, in pixels.
     */
    void render(CommandBuffer commands, int tile, int firstRow, double x, double y)
    {
        if (firstRow < size)
        {
            final Animation animation = tileset.getAnimation(tile);
            final int cell = animation == null ? tile : animation.getFrame(clock.getFrameIndex());
            final SpriteSheet sheet = tileset.getSheet();
            final Image image = sheet.getImage();
            commands.add(image.getTexture(),
                         image.getTextureX() + sheet.getCellX(cell) + Math.floorMod(left, size),
                         image.getTextureY() + sheet.getCellY(cell) + firstRow,
                         right - left,
                         size - firstRow)
                    .position((float) x, (float) y);
        }
    }
}
