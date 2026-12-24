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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewWindow;

/**
 * The picture of a {@link BeachMap} seen without zoom, for the tests: what the commands of a frame show, pixel by pixel.
 */
final class BeachPicture
{
    /** Width of the pages of the painted cells, in pixels: the only textures as wide. */
    private static final int PAGE = 512;
    /** A frame of the edge of the water, in seconds. */
    private static final double BREATH = Tuning.VIEW_SHORE_SECONDS + 1.0E-6;
    /** Steps that are enough to paint all that is in the view with its frames. */
    private static final int STEPS = 48;

    /** The width, in pixels. */
    private final int width;
    /** The height, in pixels. */
    private final int height;
    /** The colors, by rows. */
    private final int[] pixels;

    /**
     * Create an empty picture.
     * 
     * @param width The width, in pixels.
     * @param height The height, in pixels.
     */
    private BeachPicture(int width, int height)
    {
        this.width = width;
        this.height = height;
        pixels = new int[width * height];
    }

    /**
     * Record the commands of a map.
     * 
     * @param backend The renderer.
     * @param map The map.
     * @param window The part of the beach in view.
     * @return The commands.
     */
    static List<RecordedCommand> capture(RecordingBackend backend, BeachMap map, ViewWindow window)
    {
        final CommandBuffer frame = new CommandBuffer(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, 1);
        map.render(frame, window);
        backend.present(frame);
        return backend.getLastFrame();
    }

    /**
     * Check if a command draws a painted cell.
     * 
     * @param backend The renderer.
     * @param command The command.
     * @return <code>true</code> if it draws from a page.
     */
    static boolean isPainted(RecordingBackend backend, RecordedCommand command)
    {
        return backend.getTextureWidth(command.getTexture()) == PAGE;
    }

    /**
     * Check if two commands draw the same frame.
     * 
     * @param one A command.
     * @param other The command of the same rank later.
     * @return <code>true</code> if so.
     */
    private static boolean isSame(RecordedCommand one, RecordedCommand other)
    {
        return one.getSourceX() == other.getSourceX() && one.getSourceY() == other.getSourceY();
    }

    /**
     * Draw the map without the edge of the water, which moves on its own: on the ground the limits are where the bed
     * says. The edge goes on by a whole loop.
     * 
     * @param backend The renderer.
     * @param map The map, its beach painted.
     * @param window The part of the beach in view.
     * @return The picture.
     */
    static BeachPicture ofGround(RecordingBackend backend, BeachMap map, ViewWindow window)
    {
        capture(backend, map, window);
        for (int step = 0; step < STEPS; step++)
        {
            // the work of a step, without any time
            map.update(0.0);
        }
        // the edge of the water moves at once, and is back after its loop: the tiles that move then show another frame
        final List<RecordedCommand> commands = capture(backend, map, window);
        map.update(BREATH);
        final List<RecordedCommand> second = capture(backend, map, window);
        map.update((ShoreArt.LACE_FRAMES - 1) * BREATH);
        final List<RecordedCommand> third = capture(backend, map, window);
        final BeachPicture picture = new BeachPicture(window.getWidth(), window.getHeight());
        final Map<Integer, int[]> textures = new HashMap<>();
        for (int rank = 0; rank < commands.size(); rank++)
        {
            final RecordedCommand command = commands.get(rank);
            final boolean edge = !isSame(command, second.get(rank)) && isSame(command, third.get(rank));
            if (!edge || !isPainted(backend, command))
            {
                picture.draw(command,
                             textures.computeIfAbsent(Integer.valueOf(command.getTexture()), backend::getPixels),
                             backend.getTextureWidth(command.getTexture()));
            }
        }
        return picture;
    }

    /**
     * Draw a whole frame.
     * 
     * @param backend The renderer.
     * @param map The map.
     * @param window The part of the beach in view.
     * @return The picture.
     */
    static BeachPicture of(RecordingBackend backend, BeachMap map, ViewWindow window)
    {
        final BeachPicture picture = new BeachPicture(window.getWidth(), window.getHeight());
        final Map<Integer, int[]> textures = new HashMap<>();
        for (final RecordedCommand command : capture(backend, map, window))
        {
            picture.draw(command,
                         textures.computeIfAbsent(Integer.valueOf(command.getTexture()), backend::getPixels),
                         backend.getTextureWidth(command.getTexture()));
        }
        return picture;
    }

    /**
     * Get a part of a color between two others.
     * 
     * @param under The color under.
     * @param over The color over it, with its opacity.
     * @return The color of both.
     */
    private static int blend(int under, int over)
    {
        final int alpha = over >>> 24;
        int color = 0xFF;
        for (int shift = 16; shift >= 0; shift -= 8)
        {
            final int mixed = (over >> shift & 0xFF) * alpha + (under >> shift & 0xFF) * (0xFF - alpha);
            color = color << 8 | mixed / 0xFF;
        }
        return color;
    }

    /**
     * Draw a command.
     * 
     * @param command The command.
     * @param texture The colors of its texture.
     * @param textureWidth The width of its texture, in pixels.
     */
    private void draw(RecordedCommand command, int[] texture, int textureWidth)
    {
        final int left = Math.round(command.getX());
        final int top = Math.round(command.getY());
        for (int y = Math.max(0, top); y < Math.min(height, top + command.getSourceHeight()); y++)
        {
            for (int x = Math.max(0, left); x < Math.min(width, left + command.getSourceWidth()); x++)
            {
                final int source = (command.getSourceY() + y - top) * textureWidth + command.getSourceX() + x - left;
                pixels[y * width + x] = blend(pixels[y * width + x], texture[source]);
            }
        }
    }

    /**
     * Get a pixel.
     * 
     * @param x The column, in pixels.
     * @param y The row, in pixels.
     * @return The color.
     */
    int get(int x, int y)
    {
        return pixels[y * width + x];
    }
}
