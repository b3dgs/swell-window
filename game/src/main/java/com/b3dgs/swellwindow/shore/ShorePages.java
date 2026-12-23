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

import java.util.function.ObjIntConsumer;

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.AnimationLoop;
import com.b3dgs.lionengine.graphics.Animator;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.TextureStore;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewWindow;

/**
 * The painted cells of the {@link BeachMap}, where the limits between its terrains go. The {@link ShorePainter} paints
 * them by parts of the beach, some columns of cells each. The first picture only paints what it shows; each step then
 * paints a few columns with all their frames, first in the view, then the part on each side of it, so that the view
 * never gets to a part that is not ready. As the tide moves they are painted again in the same order, one a step. The
 * parts far from the view are forgotten.
 */
final class ShorePages implements AutoCloseable
{
    /** Side of a cell, in pixels. */
    private static final int CELL = ShorePage.CELL;
    /** Columns of cells painted together, and in a step after the first picture: few, the game has just started. */
    private static final int SLICE = 2;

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
    /** The painted cells of each part, <code>null</code> far from the view, or until their turn. */
    private final ShorePage[] pages;
    /**
     * The first drawing of each part, for the moment it was painted at only, <code>null</code> when there was none. It
     * is small, so it stays as long as it shows the same as the page.
     */
    private final ShorePage[] stills;
    /** The frames of the edge of the water. */
    private final Animator breath = new Animator();
    /** The page being painted, <code>null</code> if there is none. */
    private ShorePage next;
    /** Its part of the beach. */
    private int nextPart;
    /** Its first column of cells not painted yet. */
    private int nextColumn;
    /** The beach to show, <code>null</code> before the first one. */
    private Beach beach;
    /** What the tide and the waves have done to it. */
    private Shore shore;
    /** The first part in the view. */
    private int first;
    /** The last part in the view, before the first one until something has been in view. */
    private int last = -1;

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
        lines = new ShoreLines(SLICE * CELL, area.beachHeight(), seed);
        painter = new ShorePainter(new ShoreArt(images), tiles, bed, lines);
        pages = new ShorePage[Math.ceilDiv(area.width(), area.part())];
        stills = new ShorePage[pages.length];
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
            bed.show(nextBeach, area.beachHeight());
        }
        beach = nextBeach;
        shore = nextShore;
    }

    /**
     * Go on with the edge of the water, and with the work left: a few columns of cells at most are painted.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        breath.update(stepSeconds);
        paintNext();
    }

    /**
     * Find the part to paint next: the first one in the view that is not whole, or that the tide has moved, then the
     * ones beside the view, which are so ready long before the view gets there.
     * 
     * @return The part, negative when all is painted.
     */
    private int findNext()
    {
        int found = -1;
        for (int part = first; part <= last && found < 0; part++)
        {
            found = isDone(part) ? found : part;
        }
        if (found < 0 && last >= first)
        {
            final int before = Math.max(0, first - 1);
            final int after = Math.min(pages.length - 1, last + 1);
            found = isDone(before) ? found : before;
            found = isDone(after) ? found : after;
        }
        return found;
    }

    /**
     * Check if a part is painted with all its frames, for the current shore.
     * 
     * @param part The part.
     * @return <code>true</code> if so.
     */
    private boolean isDone(int part)
    {
        return pages[part] != null && pages[part].isOf(beach, shore);
    }

    /**
     * Paint the parts of the beach in the view that are not yet, or that show another beach or a tide too far. They
     * are only painted as they are at this moment, which is a lot faster: {@link #update(double)} does the rest.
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
                    paintNow(part);
                }
                if (pages[part] != null)
                {
                    // it may have been painted before it came in the view
                    pages[part].lay(ground);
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
     * Paint a part of the beach that has to show at once.
     * 
     * @param part The part.
     */
    private void paintNow(int part)
    {
        ShorePage page = null;
        if (stills[part] == null || !stills[part].isNear(beach, shore))
        {
            page = new ShorePage(beach, shore, tiles.getStep());
        }
        else if (!stills[part].isShowing(tiles.getStep()))
        {
            // its turn has not come before the sea moves
            page = new ShorePage(beach, shore);
        }
        if (page != null)
        {
            next = null;
            for (int column = 0; column < getColumns(part); column += SLICE)
            {
                fill(page, part, column);
            }
            place(page, part);
        }
    }

    /**
     * Go on with the page being painted, or start the next one: a few columns of cells of a new part, a whole one that
     * the tide has moved.
     */
    private void paintNext()
    {
        if (next == null || !next.isNear(beach, shore) || nextPart < first - 1 || nextPart > last + 1)
        {
            nextPart = findNext();
            nextColumn = 0;
            next = nextPart < 0 ? null : new ShorePage(beach, shore);
        }
        if (next != null)
        {
            // what the tide has moved goes on in one step, before it moves again
            final int end = pages[nextPart] == null ? nextColumn + SLICE : getColumns(nextPart);
            while (nextColumn < end)
            {
                fill(next, nextPart, nextColumn);
                nextColumn += SLICE;
            }
            if (nextColumn >= getColumns(nextPart))
            {
                place(next, nextPart);
                next = null;
            }
        }
    }

    /**
     * Get the number of columns of cells of a part of the beach.
     * 
     * @param part The part.
     * @return The number of columns, less in the last part.
     */
    private int getColumns(int part)
    {
        return Math.min(area.part(), area.width() - part * area.part());
    }

    /**
     * Paint a few columns of cells of a part of the beach.
     * 
     * @param page The page.
     * @param part The part.
     * @param column The first column of cells in the part.
     */
    private void fill(ShorePage page, int part, int column)
    {
        final int firstColumn = part * area.part() + column;
        final int width = Math.min(SLICE, getColumns(part) - column);
        bed.prepare(Area.getLeft(firstColumn), width * CELL);
        painter.setLevel(page.getShore().level());
        lines.take(beach, page.getShore(), Area.getLeft(firstColumn));
        for (int cell = 0; cell < width * area.height(); cell++)
        {
            final int tx = firstColumn + cell % width;
            final int ty = cell / width;
            final int rank = ty * area.width() + tx;
            page.keep(painter.paint(page, rank, Area.getLeft(tx), area.getTop(ty)), rank);
        }
    }

    /**
     * Show a painted part of the beach, in place of what was there.
     * 
     * @param page The page.
     * @param part The part.
     */
    private void place(ShorePage page, int part)
    {
        if (page.isStill() || pages[part] != null || stills[part] != null && !stills[part].isOf(beach, page.getShore()))
        {
            release(part);
        }
        page.finish(textures);
        final ShorePage[] shown = page.isStill() ? stills : pages;
        shown[part] = page;
        if (part >= first && part <= last)
        {
            page.lay(ground);
        }
    }

    /**
     * Forget a part of the beach.
     * 
     * @param part The part.
     */
    private void release(int part)
    {
        release(pages, part);
        release(stills, part);
    }

    /**
     * Forget a page.
     * 
     * @param from The pages by part.
     * @param part The part of the beach.
     */
    private void release(ShorePage[] from, int part)
    {
        if (from[part] != null)
        {
            from[part].release(textures);
            from[part] = null;
        }
    }

    /**
     * Get the page that shows a part of the view at this moment.
     * 
     * @param part The part.
     * @return The first drawing while it does, or else the page with all the frames.
     */
    private ShorePage getShown(int part)
    {
        final ShorePage still = stills[part];
        final boolean now = still != null && still.isShowing(tiles.getStep());
        return now ? still : pages[part];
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
                getShown(part).renderGround(commands, window, tiles.getStep());
            }
            for (int part = first; part <= last; part++)
            {
                getShown(part).renderLace(commands, window, breath.getFrame());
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
