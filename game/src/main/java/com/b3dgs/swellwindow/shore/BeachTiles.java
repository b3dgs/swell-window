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

import java.util.Arrays;

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.Animator;
import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.tilemap.AutoTileRules;
import com.b3dgs.lionengine.tilemap.Tileset;
import com.b3dgs.swellwindow.common.Randomness;

/**
 * The plain tiles of the beach by terrain: which one stands for a cell, and the pixels of its frames for what is
 * painted over the map. The animated tiles share one clock, the one of the map when both go on together.
 */
final class BeachTiles
{
    /** A variant not drawn yet. */
    private static final int UNKNOWN = -1;

    /** The tiles. */
    private final Tileset tileset;
    /** The plain tiles of each terrain. */
    private final int[][] variants;
    /** The colors of the frames already asked for. */
    private final int[][] pixels;
    /** The seed of the game, for the variants. */
    private final long seed;
    /** The rank of the variant of each cell, any number from 0, {@link #UNKNOWN} until it is asked for. */
    private final int[] picks;
    /** The clock of the animated tiles. */
    private final Animator clock = new Animator();
    /** The side of a tile, in pixels. */
    private final int size;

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
        this.seed = seed;
        size = tileset.getSheet().getCellWidth();
        variants = variants(tileset);
        pixels = new int[tileset.getTileCount()][];
        picks = new int[cells];
        Arrays.fill(picks, UNKNOWN);
        clock.play(tileset.getAnimation(variants[Terrain.SPLASH.ordinal()][0]));
    }

    /**
     * Get the plain tiles of each terrain.
     * 
     * @param tileset The tiles, with their rules.
     * @return The tiles that may stand for the one of a cell in the middle of its terrain, by terrain.
     */
    private static int[][] variants(Tileset tileset)
    {
        final AutoTileRules rules = tileset.getAutoTileRules();
        final int[][] variants = new int[Terrain.values().length][0];
        final int[] bases = new int[variants.length];
        for (int terrain = 0; terrain < bases.length; terrain++)
        {
            bases[terrain] = rules.match(terrain, AutoTileRules.ALL);
        }
        for (int tile = 0; tile < tileset.getTileCount(); tile++)
        {
            final int base = rules.getBaseTile(tile);
            for (int terrain = 0; terrain < bases.length; terrain++)
            {
                if (bases[terrain] == base)
                {
                    variants[terrain] = Arrays.copyOf(variants[terrain], variants[terrain].length + 1);
                    variants[terrain][variants[terrain].length - 1] = tile;
                }
            }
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
     * Get the plain tile of a terrain in a cell, one of its variants.
     * 
     * @param terrain The terrain.
     * @param cell The rank of the cell.
     * @return The tile, always the same in a cell.
     */
    int getPlain(Terrain terrain, int cell)
    {
        if (picks[cell] == UNKNOWN)
        {
            picks[cell] = Randomness.stream(seed, Randomness.Use.TILE, cell).nextInt(Integer.MAX_VALUE);
        }
        final int[] plain = variants[terrain.ordinal()];
        return plain[picks[cell] % plain.length];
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
     * Get the step the animated tiles are at.
     * 
     * @return The step of their loop, from 0.
     */
    int getStep()
    {
        return clock.getFrameIndex();
    }

    /**
     * Get the pixels of the plain tile of a terrain in a cell, to paint a part of it.
     * 
     * @param terrain The terrain.
     * @param cell The rank of the cell.
     * @param step The step of the loop of the animated tiles.
     * @return The colors, by rows, to read only.
     */
    int[] getPixels(Terrain terrain, int cell, int step)
    {
        final int tile = getPlain(terrain, cell);
        final Animation animation = tileset.getAnimation(tile);
        final int frame = animation == null ? tile : animation.getFrame(step % animation.getFrameCount());
        if (pixels[frame] == null)
        {
            pixels[frame] = copy(frame);
        }
        return pixels[frame];
    }

    /**
     * Copy the pixels of a frame.
     * 
     * @param frame The frame.
     * @return The colors, by rows.
     */
    private int[] copy(int frame)
    {
        final SpriteSheet sheet = tileset.getSheet();
        final Image image = sheet.getImage();
        final int left = sheet.getCellX(frame);
        final int top = sheet.getCellY(frame);
        final int[] colors = new int[size * size];
        for (int pixel = 0; pixel < colors.length; pixel++)
        {
            colors[pixel] = image.getPixel(left + pixel % size, top + pixel / size);
        }
        return colors;
    }
}
