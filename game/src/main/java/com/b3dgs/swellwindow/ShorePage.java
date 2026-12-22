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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.TextureStore;

/**
 * The painted cells of a part of the beach, with all their frames, in one texture. Filled once, then only drawn.
 */
final class ShorePage
{
    /** Side of a cell, in pixels. */
    static final int CELL = 32;
    /** Pixels of a cell. */
    static final int PIXELS = CELL * CELL;
    /** Cells in a row of the texture. */
    private static final int COLUMNS = 16;

    /** The beach painted. */
    private final Beach beach;
    /** The shore painted. */
    private final Shore shore;
    /** The painted cells of the ground. */
    private final List<Piece> grounds = new ArrayList<>();
    /** The painted cells of the edge of the water. */
    private final List<Piece> laces = new ArrayList<>();
    /** The colors, by rows of the texture, none once it is made. */
    private int[] texels = new int[COLUMNS * PIXELS];
    /** The number of cells of the texture taken. */
    private int taken;
    /** The texture, once made. */
    private int texture;

    /**
     * Create a page without a cell.
     * 
     * @param beach The beach to paint.
     * @param shore What the tide and the waves have done to it.
     */
    ShorePage(Beach beach, Shore shore)
    {
        super();
        this.beach = beach;
        this.shore = shore;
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
        taken += clock.frames;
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
            final int cell = piece.first + frame;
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
        DEEP(8, 1),
        /** The surge of the splash. */
        SPLASH(8, 3),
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
         * Get the number of frames.
         * 
         * @return The number of frames.
         */
        int getFrames()
        {
            return frames;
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
}
