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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.ObjIntConsumer;

import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.TextureStore;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.common.ViewWindow;

/**
 * The painted cells of a part of the beach in one texture, with all their frames, or only with those of a moment: the
 * first picture of a beach needs no other. Filled once, then only drawn.
 */
final class ShorePage
{
    /** Side of a cell, in pixels. */
    static final int CELL = 32;
    /** Pixels of a cell. */
    static final int PIXELS = CELL * CELL;
    /** Cells in a row of the texture. */
    private static final int COLUMNS = 16;
    /** The step of a page with all the frames. */
    private static final int ALL = -1;
    /** Steps of the sea a drawing for a moment lasts: the ripples of its limits wait for so long, 0.4 second. */
    private static final int MOMENT = 4;
    /** Steps of the sea in a surge of the splash. */
    private static final int SURGE = 3 * MOMENT;

    /** The beach painted. */
    private final Beach beach;
    /** The shore painted. */
    private final Shore shore;
    /** The step of the sea painted, or {@link #ALL}. */
    private final int step;
    /** The painted cells of the ground. */
    private final List<Piece> grounds = new ArrayList<>();
    /** The painted cells of the edge of the water. */
    private final List<Piece> laces = new ArrayList<>();
    /** The terrain of the tile under each cell, painted or not, none once they are laid. */
    private final List<Base> bases = new ArrayList<>();
    /** The colors, by rows of the texture, none once it is made. */
    private int[] texels = new int[COLUMNS * PIXELS];
    /** The number of cells of the texture taken. */
    private int taken;
    /** The texture, once made. */
    private int texture;

    /**
     * Create a page without a cell, for all the frames.
     * 
     * @param beach The beach to paint.
     * @param shore What the tide and the waves have done to it.
     */
    ShorePage(Beach beach, Shore shore)
    {
        this(beach, shore, ALL);
    }

    /**
     * Create a page without a cell, for a moment only: the edge of the water has all its frames, the sea one.
     * 
     * @param beach The beach to paint.
     * @param shore What the tide and the waves have done to it.
     * @param step The step of the loop of the sea.
     */
    ShorePage(Beach beach, Shore shore, int step)
    {
        super();
        this.beach = beach;
        this.shore = shore;
        this.step = step;
    }

    /**
     * Get the number of frames painted of a cell.
     * 
     * @param clock What moves its frames.
     * @return The number of frames.
     */
    int getFrames(Clock clock)
    {
        return isWhole(clock) ? clock.frames : 1;
    }

    /**
     * Get a frame painted of a cell.
     * 
     * @param clock What moves its frames.
     * @param index The rank among the ones painted.
     * @return The frame.
     */
    int getFrame(Clock clock, int index)
    {
        return isWhole(clock) ? index : clock.getFrame(step);
    }

    /**
     * Check if the page has all the frames of a cell.
     * 
     * @param clock What moves its frames.
     * @return <code>true</code> if so.
     */
    private boolean isWhole(Clock clock)
    {
        return step == ALL || clock == Clock.LACE;
    }

    /**
     * Check if the page is for a moment only.
     * 
     * @return <code>true</code> if it has not all the frames.
     */
    boolean isStill()
    {
        return step != ALL;
    }

    /**
     * Check if the page has the frames of a moment, or those of a moment so close that nobody sees the difference: the
     * time to paint the page with all the frames.
     * 
     * @param nextStep The step of the loop of the sea.
     * @return <code>true</code> if it can be drawn then.
     */
    boolean isShowing(int nextStep)
    {
        return step == ALL || step / MOMENT == nextStep / MOMENT;
    }

    /**
     * Get the shore painted.
     * 
     * @return The shore.
     */
    Shore getShore()
    {
        return shore;
    }

    /**
     * Take the cells of the texture for the frames of a cell of the beach.
     * 
     * @param x The first column of the cell, in pixels.
     * @param y The first row of the cell, in pixels.
     * @param clock What moves its frames.
     * @return The cell of the texture of the first frame.
     */
    int reserve(int x, int y, Clock clock)
    {
        final int first = taken;
        taken += getFrames(clock);
        final int size = Math.ceilDiv(taken, COLUMNS) * COLUMNS * PIXELS;
        if (size > texels.length)
        {
            texels = Arrays.copyOf(texels, Math.max(size, 2 * texels.length));
        }
        final Piece piece = new Piece(x, y, first, clock);
        if (clock == Clock.LACE)
        {
            laces.add(piece);
        }
        else
        {
            grounds.add(piece);
        }
        return first;
    }

    /**
     * Set the pixels of a cell.
     * 
     * @param cell The cell of the texture.
     * @param colors The colors, by rows.
     */
    void set(int cell, int[] colors)
    {
        final int left = cell % COLUMNS * CELL;
        final int top = cell / COLUMNS * CELL;
        for (int row = 0; row < CELL; row++)
        {
            System.arraycopy(colors, row * CELL, texels, (top + row) * COLUMNS * CELL + left, CELL);
        }
    }

    /**
     * Keep the terrain of the tile under a cell until the page shows: the tiles never change before it.
     * 
     * @param terrain The terrain.
     * @param cell The rank of the cell in the map.
     */
    void keep(Terrain terrain, int cell)
    {
        bases.add(new Base(terrain, cell));
    }

    /**
     * Lay the tiles under the page, that shows from now on.
     * 
     * @param ground What takes the terrain of each cell, with its rank in the map.
     */
    void lay(ObjIntConsumer<Terrain> ground)
    {
        for (final Base base : bases)
        {
            ground.accept(base.terrain, base.cell);
        }
        bases.clear();
    }

    /**
     * Make the texture. Nothing can be painted after.
     * 
     * @param textures The textures of the renderer.
     */
    void finish(TextureStore textures)
    {
        if (taken > 0)
        {
            final int rows = Math.ceilDiv(taken, COLUMNS) * CELL;
            texture = textures.create(COLUMNS * CELL, rows, Arrays.copyOf(texels, COLUMNS * CELL * rows));
        }
        texels = null;
    }

    /**
     * Check if the page still shows a shore.
     * 
     * @param nextBeach The beach.
     * @param nextShore The shore.
     * @return <code>true</code> if it was painted for it.
     */
    boolean isOf(Beach nextBeach, Shore nextShore)
    {
        return beach == nextBeach && shore.equals(nextShore);
    }

    /**
     * Check if the page shows a shore well enough to wait for its turn to be painted again.
     * 
     * @param nextBeach The beach.
     * @param nextShore The shore.
     * @return <code>true</code> if it is the same beach, and the tide a few steps away at most.
     */
    boolean isNear(Beach nextBeach, Shore nextShore)
    {
        return beach == nextBeach && shore.isNear(nextShore);
    }

    /**
     * Draw the ground.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     * @param step The step of the loop of the sea.
     */
    void renderGround(CommandBuffer commands, ViewWindow window, int step)
    {
        for (final Piece piece : grounds)
        {
            render(commands, window, piece, piece.clock.getFrame(step));
        }
    }

    /**
     * Draw the edge of the water.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     * @param frame Its frame.
     */
    void renderLace(CommandBuffer commands, ViewWindow window, int frame)
    {
        for (final Piece piece : laces)
        {
            render(commands, window, piece, frame);
        }
    }

    /**
     * Draw a cell, if it is in the view.
     * 
     * @param commands The frame to fill.
     * @param window The part of the beach in view.
     * @param piece The cell.
     * @param frame Its frame.
     */
    private void render(CommandBuffer commands, ViewWindow window, Piece piece, int frame)
    {
        final int x = piece.x - window.getLeft();
        final int y = piece.y - window.getTop();
        if (x > -CELL && y > -CELL && x < window.getWidth() && y < window.getHeight())
        {
            final int cell = isWhole(piece.clock) ? piece.first + frame : piece.first;
            commands.add(texture, cell % COLUMNS * CELL, cell / COLUMNS * CELL, CELL, CELL)
                    .position((float) x, (float) y);
        }
    }

    /**
     * Release the texture.
     * 
     * @param textures The textures of the renderer.
     */
    void release(TextureStore textures)
    {
        if (taken > 0)
        {
            textures.release(texture);
        }
    }

    /**
     * What moves the frames of a painted cell.
     */
    enum Clock
    {
        /** Nothing. */
        STILL(1, 1),
        /** The ripples of the deep water. */
        DEEP(32, 1),
        /** The surge of the splash. */
        SPLASH(8, SURGE),
        /** The edge of the water, on its own clock. */
        LACE(ShoreArt.LACE_FRAMES, 1);

        /** The number of frames. */
        private final int frames;
        /** The steps of the sea in a frame. */
        private final int steps;

        /**
         * Create a clock.
         * 
         * @param frames The number of frames.
         * @param steps The steps of the sea in a frame.
         */
        Clock(int frames, int steps)
        {
            this.frames = frames;
            this.steps = steps;
        }

        /**
         * Get the step of the sea a frame starts at.
         * 
         * @param frame The frame.
         * @return The step.
         */
        int getStep(int frame)
        {
            return frame * steps;
        }

        /**
         * Get the frame at a step of the sea.
         * 
         * @param step The step.
         * @return The frame.
         */
        private int getFrame(int step)
        {
            return step / steps % frames;
        }
    }

    /**
     * A painted cell.
     * 
     * @param x Its first column, in pixels of the beach.
     * @param y Its first row, in pixels of the beach.
     * @param first The cell of the texture of its first frame.
     * @param clock What moves its frames.
     */
    private record Piece(int x, int y, int first, Clock clock)
    {
        // Values only.
    }

    /**
     * The tile under a cell.
     * 
     * @param terrain Its terrain.
     * @param cell The rank of the cell in the map.
     */
    private record Base(Terrain terrain, int cell)
    {
        // Values only.
    }
}
