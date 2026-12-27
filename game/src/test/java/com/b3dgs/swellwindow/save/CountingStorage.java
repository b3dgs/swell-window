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
package com.b3dgs.swellwindow.save;

import java.io.InputStream;
import java.io.OutputStream;

import com.b3dgs.lionengine.resources.MemoryProvider;
import com.b3dgs.lionengine.resources.ResourceException;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.ResourceProvider;

/**
 * A storage in memory that counts the writes of the file of the game, and refuses all while it is closed.
 */
final class CountingStorage implements ResourceProvider
{
    /** What it holds. */
    private final MemoryProvider memory = new MemoryProvider();
    /** The writes of the file of the game. */
    int writes;
    /** <code>true</code> to refuse. */
    boolean closed;
    /** <code>true</code> to refuse to write only. */
    boolean full;

    @Override
    public boolean has(ResourceKey key)
    {
        return closed || memory.has(key);
    }

    @Override
    public InputStream open(ResourceKey key)
    {
        check(key);
        return memory.open(key);
    }

    @Override
    public boolean isWritable()
    {
        return true;
    }

    @Override
    public OutputStream openWrite(ResourceKey key)
    {
        check(key);
        if (full)
        {
            throw new ResourceException(key, ResourceException.Reason.INACCESSIBLE, null);
        }
        if (SaveSlot.KEY.equals(key))
        {
            writes++;
        }
        return memory.openWrite(key);
    }

    /**
     * Refuse what is asked while closed.
     * 
     * @param key The file.
     */
    private void check(ResourceKey key)
    {
        if (closed)
        {
            throw new ResourceException(key, ResourceException.Reason.INACCESSIBLE, null);
        }
    }
}
