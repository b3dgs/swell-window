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

import java.util.function.ObjIntConsumer;

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.AnimationLoop;
import com.b3dgs.lionengine.graphics.Animator;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.TextureStore;

/**
 * The painted cells of the {@link BeachMap}, where the limits between its terrains go. The {@link ShorePainter} paints
 * a part of the beach, some columns of cells, when it comes in the view, and again as the tide moves, one part a step
 * at most: a frame stays cheap. The parts far from the view are forgotten.
 */
final class ShorePages implements AutoCloseable
{
    /** Side of a cell, in pixels. */
    private static final int CELL = ShorePage.CELL;

    /** The textures of the renderer. */
    private final TextureStore textures;
    /** The tiles by terrain. */
    private final BeachTiles tiles;
    /** The cells of the map. */
    private final Area area;
    /** What takes the terrain of the tile under each cell, with the rank of the cell. */
    private final ObjIntConsumer<Terrain> ground;
    /** The bed of the beach. */
    private final BeachBed bed;
    /** The lines of the sand in the part painted. */
    private final ShoreLines lines;
    /** What paints the cells. */
    private final ShorePainter painter;
    /** The painted cells of each part, <code>null</code> far from the view. */
    private final ShorePage[] pages;
    /** The frames of the edge of the water. */
    private final Animator breath = new Animator();
    /** The beach to show, <code>null</code> before the first one. */
    private Beach beach;
    /** What the tide and the waves have done to it. */
    private Shore shore;
    /** The first part in the view. */
    private int first;
    /** The last part in the view. */
    private int last;

    /**
     * Create the pages without a beach yet: nothing to draw.
     * 
     * @param images The images of the game.
     * @param textures The textures of the renderer.
     * @param tiles The tiles by terrain.
     * @param area The cells of the map.
     * @param ground What takes the terrain of the tile under each cell, with the rank of the cell.
     * @param seed The seed of the game, for the foot of the dune.
     */
    ShorePages(ImageCache images,
               TextureStore textures,
               BeachTiles tiles,
               Area area,
               ObjIntConsumer<Terrain> ground,
               long seed)
    {
        super();
        this.textures = textures;
        this.tiles = tiles;
        this.area = area;
        this.ground = ground;
        bed = new BeachBed(-CELL, area.getTop(area.height() - 1), area.width() * CELL, area.height() * CELL);
        lines = new ShoreLines(area.part() * CELL, area.beachHeight(), seed);
        painter = new ShorePainter(new ShoreArt(images), tiles, bed, lines);
        pages = new ShorePage[Math.ceilDiv(area.width(), area.part())];
        final int[] frames = new int[ShoreArt.LACE_FRAMES];
        for (int frame = 0; frame < frames.length; frame++)
        {
            frames[frame] = frame;
        }
        breath.play(new Animation(frames, Tuning.VIEW_SHORE_SECONDS, AnimationLoop.LOOP));
    }

    /**
     * Show a beach. What is in the view is painted when it is drawn.
     * 
     * @param nextBeach The beach.
     * @param nextShore What the tide and the waves have done to it.
     */
    void show(Beach nextBeach, Shore nextShore)
    {
        if (nextBeach != beach)
        {
            bed.take(nextBeach, area.beachHeight());
        }
        beach = nextBeach;
        shore = nextShore;
    }

    /**
     * Go on with the edge of the water, and with the tide: the first part in the view it has moved is painted again.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        breath.update(stepSeconds);
        for (int part = first; part <= last; part++)
        {
            if (pages[part] != null && !pages[part].isOf(beach, shore))
            {
                paint(part);
                break;
            }
        }
    }

    /**
     * Paint the parts of the beach in the view that are not yet, or that show another beach or a tide too far.
     * 
     * @param window The part of the beach in view.
     */
    void prepare(ViewWindow window)
    {
        if (beach != null)
        {
            first = toPart(window.getLeft());
            last = toPart(window.getLeft() + window.getWidth() - 1);
            forget();
            for (int part = first; part <= last; part++)
            {
                if (pages[part] == null || !pages[part].isNear(beach, shore))
                {
                    paint(part);
                }
            }
        }
    }

    /**
     * Get the part of the beach of a column.
     * 
     * @param x The column, in pixels.
     * @return The part, one of the beach.
     */
    private int toPart(int x)
    {
        return Curve.clamp((x + CELL) / (area.part() * CELL), 0, pages.length - 1);
    }

    /**
     * Forget the parts far from the view.
     */
    private void forget()
    {
        for (int part = 0; part < pages.length; part++)
        {
            if (part < first - 1 || part > last + 1)
            {
                release(part);
            }
        }
    }

    /**
     * Paint a part of the beach.
     * 
     * @param part The part.
     */
    private void paint(int part)
    {
        release(part);
        final ShorePage page = new ShorePage(beach, shore);
        final int firstColumn = part * area.part();
        final int width = Math.min(area.part(), area.width() - firstColumn);
        painter.setLevel(shore.level());
        lines.take(beach, shore, Area.getLeft(firstColumn));
        for (int cell = 0; cell < width * area.height(); cell++)
        {
            final int tx = firstColumn + cell % width;
            final int ty = cell / width;
            final int rank = ty * area.width() + tx;
            ground.accept(painter.paint(page, rank, Area.getLeft(tx), area.getTop(ty)), rank);
        }
        page.finish(textures);
        pages[part] = page;
    }

    /**
     * Forget a part of the beach.
     * 
     * @param part The part.
     */
    private void release(int part)
    {
        if (pages[part] != null)
        {
            pages[part].release(textures);
            pages[part] = null;
        }
    }

    /**
     * Draw the parts of the last {@link #prepare(ViewWindow)}, over the tiles.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view, the same.
     */
    void render(CommandBuffer commands, ViewWindow window)
    {
        if (beach != null)
        {
            for (int part = first; part <= last; part++)
            {
                pages[part].renderGround(commands, window, tiles.getStep());
            }
            for (int part = first; part <= last; part++)
            {
                pages[part].renderLace(commands, window, breath.getFrame());
            }
        }
    }

    /**
     * Release the textures.
     */
    @Override
    public void close()
    {
        for (int part = 0; part < pages.length; part++)
        {
            release(part);
        }
    }

    /**
     * The cells of a map, one more than the beach on each side.
     * 
     * @param part The columns of cells of a part painted at once.
     * @param width The number of columns.
     * @param height The number of rows.
     * @param beachHeight The rows from the outer limit to the lowest place in view, in pixels.
     */
    record Area(int part, int width, int height, int beachHeight)
    {
        /**
         * Get the first column of the beach in a column of cells.
         * 
         * @param tx The column of cells.
         * @return The column, in pixels from the start of the beach.
         */
        static int getLeft(int tx)
        {
            return (tx - 1) * CELL;
        }

        /**
         * Get the first row of the beach in a row of cells.
         * 
         * @param ty The row of cells, from the bottom.
         * @return The row, in pixels from the outer limit.
         */
        int getTop(int ty)
        {
            return beachHeight - ty * CELL;
        }
    }
}
