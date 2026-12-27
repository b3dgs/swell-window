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

import java.util.Arrays;
import java.util.Optional;
import java.util.function.Supplier;

import com.b3dgs.lionengine.DefinitionException;
import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.LogLevel;
import com.b3dgs.lionengine.resources.ResourceException;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.ResourceProvider;
import com.b3dgs.lionengine.resources.SaveStore;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.career.CareerState;

/**
 * Where the game in progress is saved (REQ-19): one game, that a new one replaces. It is written as soon as something
 * to keep changes, never during a session, so that nothing that ends the application loses more than the session being
 * played. Without storage the game lasts as long as the application. To use on the thread that runs the game.
 */
public final class SaveSlot
{
    /** The file, in the storage of the game. */
    static final ResourceKey KEY = new ResourceKey("career.json");
    /** The copy of the last file that could not be read. */
    static final ResourceKey UNREAD_KEY = new ResourceKey("career-unread.json");

    /** The storage, <code>null</code> without any. */
    private final SaveStore store;
    /** Where to tell what the storage refuses, <code>null</code> without storage. */
    private final Log log;
    /** The game as the storage has it, <code>null</code> for none. */
    private CareerState saved;
    /** The content of the file refused by the last reading, <code>null</code> for none. */
    private byte[] refused;
    /** If the file is there but could not be read. */
    private boolean unread;
    /** If the file that could not be read is nowhere else. */
    private boolean risk;

    /**
     * Create a slot without storage.
     */
    public SaveSlot()
    {
        this(null, null);
    }

    /**
     * Create a slot.
     * 
     * @param store The storage, <code>null</code> without any.
     * @param log Where to tell what the storage refuses.
     */
    private SaveSlot(SaveStore store, Log log)
    {
        super();
        this.store = store;
        this.log = log;
    }

    /**
     * Open the slot of a storage. The game always starts: a storage that cannot be opened keeps nothing.
     * 
     * @param storage Opens the storage of the game, with an {@link IllegalArgumentException} if it cannot.
     * @param log Where to tell what the storage refuses.
     * @return The slot.
     */
    public static SaveSlot open(Supplier<? extends ResourceProvider> storage, Log log)
    {
        SaveStore opened = null;
        try
        {
            opened = new SaveStore(storage.get(), SaveStore.MAX_READ_LIMIT);
        }
        catch (final IllegalArgumentException exception)
        {
            log.log(LogLevel.WARNING, "No storage, the game is not saved", exception);
        }
        return new SaveSlot(opened, log);
    }

    /**
     * Read the saved game. When its file is damaged, or of a later version, the one written before it is taken; if it
     * cannot be read either there is no game, and {@link #isUnread()} tells it. The file refused is copied beside, for
     * the next save not to lose it.
     * 
     * @return The game, or empty without one that can be read.
     */
    public Optional<Career> load()
    {
        saved = null;
        refused = null;
        unread = false;
        risk = false;
        if (store != null)
        {
            try
            {
                saved = store.read(KEY, this::decode);
            }
            catch (final ResourceException exception)
            {
                // before the first game there is no file
                if (exception.getReason() != ResourceException.Reason.MISSING)
                {
                    refuse(exception);
                    // the file may be whole: only its reading failed
                    risk = true;
                }
            }
            catch (final DefinitionException | IllegalArgumentException exception)
            {
                refuse(exception);
            }
            if (refused != null)
            {
                keepRefused();
            }
        }
        return Optional.ofNullable(saved).map(Career::new);
    }

    /**
     * Read a file, and remember the content of the first one refused.
     * 
     * @param key The file.
     * @param data Its content.
     * @return The game.
     */
    private CareerState decode(ResourceKey key, byte[] data)
    {
        try
        {
            return SaveFile.decode(key, data);
        }
        catch (final DefinitionException | IllegalArgumentException exception)
        {
            if (refused == null)
            {
                refused = data.clone();
            }
            throw exception;
        }
    }

    /**
     * Tell that the saved game cannot be read.
     * 
     * @param exception The reason.
     */
    private void refuse(RuntimeException exception)
    {
        unread = true;
        warn("Saved game not read", exception);
    }

    /**
     * Copy the file refused beside, once. One that cannot be is at risk if there is no game.
     */
    private void keepRefused()
    {
        try
        {
            if (!Arrays.equals(refused, readUnread()))
            {
                store.write(UNREAD_KEY, refused);
            }
        }
        catch (final ResourceException exception)
        {
            risk = unread;
            warn("Saved game refused, not kept aside", exception);
        }
    }

    /**
     * Read the copy of the last file refused.
     * 
     * @return Its content, empty without any.
     */
    private byte[] readUnread()
    {
        byte[] content = new byte[0];
        try
        {
            content = store.read(UNREAD_KEY, (key, data) -> data);
        }
        catch (final ResourceException exception)
        {
            if (exception.getReason() != ResourceException.Reason.MISSING)
            {
                throw exception;
            }
        }
        return content;
    }

    /**
     * Write a game if it changed since it was read or written. One that fails is told, and tried again the next time.
     * 
     * @param career The game.
     */
    public void write(Career career)
    {
        final CareerState state = career.getState();
        if (store != null && !state.equals(saved))
        {
            try
            {
                store.write(KEY, SaveFile.encode(state));
                saved = state;
                unread = false;
                risk = false;
            }
            catch (final ResourceException exception)
            {
                warn("Game not saved", exception);
            }
        }
    }

    /**
     * Check if the last reading found a saved game that it could not read.
     * 
     * @return <code>true</code> if so, until a game is written.
     */
    public boolean isUnread()
    {
        return unread;
    }

    /**
     * Check if a new game would lose the saved one that could not be read, as no copy of it was kept aside.
     * 
     * @return <code>true</code> if so, until a game is written.
     */
    public boolean isAtRisk()
    {
        return risk;
    }

    /**
     * Tell what the storage refuses.
     * 
     * @param message The message.
     * @param exception The reason.
     */
    private void warn(String message, RuntimeException exception)
    {
        log.log(LogLevel.WARNING, message, exception);
    }
}
