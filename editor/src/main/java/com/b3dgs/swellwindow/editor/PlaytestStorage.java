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
package com.b3dgs.swellwindow.editor;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

import com.b3dgs.lionengine.resources.ResourceProvider;
import com.b3dgs.lionengine.resources.file.FileStorageProvider;

/**
 * The storage of a run that starts the game again: a folder of its own, that is never the one of the user, removed with
 * the run.
 */
final class PlaytestStorage implements AutoCloseable
{
    /** The folder. */
    private final Path folder;

    /**
     * Create an empty storage.
     * 
     * @throws UncheckedIOException If the folder cannot be created.
     */
    PlaytestStorage()
    {
        super();
        try
        {
            folder = Files.createTempDirectory("swell-window-playtest");
        }
        catch (final IOException exception)
        {
            throw new UncheckedIOException(exception);
        }
    }

    /**
     * Open the storage, as a launcher does.
     * 
     * @return The storage.
     */
    ResourceProvider open()
    {
        return new FileStorageProvider(folder.toFile());
    }

    /**
     * Remove the folder.
     * 
     * @throws UncheckedIOException If it cannot be read or removed.
     */
    @Override
    public void close()
    {
        try (Stream<Path> found = Files.walk(folder))
        {
            // what a folder holds goes before it
            for (final Path path : found.sorted(Comparator.reverseOrder()).toList())
            {
                Files.delete(path);
            }
        }
        catch (final IOException exception)
        {
            throw new UncheckedIOException(exception);
        }
    }
}
