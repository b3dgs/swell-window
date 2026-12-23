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

import java.util.HashSet;
import java.util.Set;

import com.b3dgs.lionengine.render.TextureStore;
import com.b3dgs.lionengine.testsupport.RecordingBackend;

/**
 * A store that counts the textures of the painted cells.
 */
final class PageCounter implements TextureStore
{
    /** Width of these textures, in pixels: the only ones as wide that are made after the start. */
    private static final int PAGE = 512;

    /** The store. */
    private final RecordingBackend store;
    /** The textures not released. */
    private final Set<Integer> alive = new HashSet<>();
    /** The textures made. */
    private int pages;
    /** Their pixels. */
    private long pixels;

    /**
     * Create a counter.
     * 
     * @param store The store.
     */
    PageCounter(RecordingBackend store)
    {
        this.store = store;
    }

    /**
     * Count again from zero.
     */
    void reset()
    {
        pages = 0;
        pixels = 0L;
    }

    /**
     * Get the number of textures made since the last reset.
     * 
     * @return The number of textures.
     */
    int getPages()
    {
        return pages;
    }

    /**
     * Get their pixels.
     * 
     * @return The number of pixels.
     */
    long getPixels()
    {
        return pixels;
    }

    /**
     * Get the number of textures of painted cells not released.
     * 
     * @return The number of textures.
     */
    int getAlive()
    {
        return alive.size();
    }

    @Override
    public int create(int width, int height, int[] argb)
    {
        final int texture = store.create(width, height, argb);
        if (width == PAGE)
        {
            pages++;
            pixels += argb.length;
            alive.add(Integer.valueOf(texture));
        }
        return texture;
    }

    @Override
    public void prepare(int texture)
    {
        store.prepare(texture);
    }

    @Override
    public void release(int texture)
    {
        store.release(texture);
        alive.remove(Integer.valueOf(texture));
    }
}
