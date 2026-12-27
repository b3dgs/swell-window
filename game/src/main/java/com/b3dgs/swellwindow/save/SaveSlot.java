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

import java.util.Optional;

import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.composition.SavedDocument;
import com.b3dgs.lionengine.resources.MemoryProvider;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.SaveCodec;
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
    /** The largest file the storage of the game has to take, in bytes: the log of a game grows with its sessions. */
    public static final int READ_LIMIT = SaveStore.MAX_READ_LIMIT;
    /** The file, in the storage of the game. */
    static final ResourceKey KEY = new ResourceKey("career.json");
    /** The copy of the last file that could not be read. */
    static final ResourceKey UNREAD_KEY = new ResourceKey("career-unread.json");

    /**
     * Open the slot of a storage, and read its game. When its file is damaged, or of a later version, the one written
     * before it is taken; if it cannot be read either there is no game, and {@link #isUnread()} tells it. The file
     * refused is copied beside, for the next save not to lose it.
     * 
     * @param store The storage of the game, that takes files up to {@link #READ_LIMIT}.
     * @param log Where to tell what the storage refuses.
     * @return The slot.
     */
    public static SaveSlot open(SaveStore store, Log log)
    {
        return new SaveSlot(store, log);
    }

    /** The game and its file. */
    private final SavedDocument<Optional<CareerState>> document;

    /**
     * Create a slot without storage.
     */
    public SaveSlot()
    {
        this(new SaveStore(new MemoryProvider(), READ_LIMIT), new Log((level, message, error) ->
        {
            // Without storage there is nothing to tell.
        }));
    }

    /**
     * Create a slot, its game read.
     * 
     * @param store The storage.
     * @param log Where to tell what the storage refuses.
     */
    private SaveSlot(SaveStore store, Log log)
    {
        super();
        document = new SavedDocument<>(store,
                                       KEY,
                                       new Codec(),
                                       Optional.empty(),
                                       log,
                                       UNREAD_KEY,
                                       SavedDocument.Keep.LATEST);
    }

    /**
     * Get the saved game, as it was read or written last.
     * 
     * @return The game, or empty without one that can be read.
     */
    public Optional<Career> load()
    {
        return document.get().map(Career::new);
    }

    /**
     * Write a game if it changed since it was read or written. One that fails is told, and tried again the next time.
     * 
     * @param career The game.
     */
    public void write(Career career)
    {
        document.set(Optional.of(career.getState()));
        document.save();
    }

    /**
     * Check if there was a saved game that could not be read when the slot was opened.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isUnread()
    {
        return switch (document.getLoad())
        {
            case READ, MISSING -> false;
            case REFUSED, UNREADABLE -> true;
        };
    }

    /**
     * Check if a first game would lose the saved one that could not be read, as no copy of it was kept aside.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isAtRisk()
    {
        return switch (document.getLoad())
        {
            case READ, MISSING -> false;
            case REFUSED -> !document.isRefusedKept();
            // the file may be whole: only its reading failed
            case UNREADABLE -> true;
        };
    }

    /**
     * The file of the game in progress. No game has no content, and is never written.
     */
    private static final class Codec implements SaveCodec<Optional<CareerState>>
    {
        /**
         * Create the format.
         */
        Codec()
        {
            super();
        }

        @Override
        public byte[] encode(Optional<CareerState> game)
        {
            return game.map(SaveFile::encode).orElseGet(() -> new byte[0]);
        }

        @Override
        public Optional<CareerState> decode(ResourceKey key, byte[] data)
        {
            return Optional.of(SaveFile.decode(key, data));
        }
    }
}
