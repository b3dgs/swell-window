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
package com.b3dgs.swellwindow.sound;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

import com.b3dgs.lionengine.Inbox;
import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.LogLevel;
import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.lionengine.audio.AudioBackend;
import com.b3dgs.lionengine.audio.MixerGroup;

/**
 * Where the sounds of the game go: the audio backend of a launcher, opened when the game starts, or nothing on a
 * machine without a sound device, where the game plays the same in silence. The launcher that creates it closes it once
 * the scenes are cleared.
 */
public final class SoundOutput implements AutoCloseable
{
    /** Opens the backend of the platform. */
    private final Function<Inbox, AudioBackend> opener;
    /** Told once the audio is there. */
    private final Consumer<Audio> ready;
    /** The backend, <code>null</code> when closed or without a device. */
    private AudioBackend backend;
    /** The audio, <code>null</code> when closed or without a device. */
    private Audio audio;
    /** The volume of the beach shown, 1 for the one of a session. */
    private double scene = 1.0;
    /** The volume the player chose, from 0 to 1. */
    private double volume = 1.0;

    /**
     * Create an output, closed until the game starts.
     * 
     * @param opener Opens the backend of the platform on the inbox of the loop, with an {@link IllegalStateException}
     *            without a device.
     */
    public SoundOutput(Function<Inbox, AudioBackend> opener)
    {
        this(opener, opened ->
        {
            // Nothing more to set.
        });
    }

    /**
     * Create an output, closed until the game starts.
     * 
     * @param opener Opens the backend of the platform on the inbox of the loop, with an {@link IllegalStateException}
     *            without a device.
     * @param ready Told once the audio is open, before the loop starts. Not called without a device.
     */
    public SoundOutput(Function<Inbox, AudioBackend> opener, Consumer<Audio> ready)
    {
        super();
        this.opener = opener;
        this.ready = ready;
    }

    /**
     * Open the backend. Without a device the game has no sound, which is no fault: it is only told as an information.
     * 
     * @param inbox The inbox of the loop.
     * @param log The log.
     */
    public void open(Inbox inbox, Log log)
    {
        try
        {
            backend = opener.apply(inbox);
        }
        catch (final IllegalStateException exception)
        {
            log.log(LogLevel.INFO, "No sound device, the game is silent: " + exception.getMessage());
            return;
        }
        audio = new Audio(backend);
        apply();
        ready.accept(audio);
    }

    /**
     * Set the volume of the beach shown. The interface keeps its own.
     * 
     * @param scene The volume, 1 for the one of a session, from 0 to 1.
     */
    public void setScene(double scene)
    {
        this.scene = scene;
        apply();
    }

    /**
     * Set the volume the player chose, heard at once.
     * 
     * @param volume The volume, from 0 for silence to 1.
     */
    public void setVolume(double volume)
    {
        if (Double.compare(volume, this.volume) != 0)
        {
            this.volume = volume;
            apply();
        }
    }

    /**
     * Give the volume to the audio.
     */
    private void apply()
    {
        if (audio != null)
        {
            audio.setMasterGain(SoundTuning.SOUND_MASTER * volume);
            audio.getGroup(MixerGroup.EFFECTS).setGain(scene);
            SoundEar.getBehind(audio).setGain(scene);
        }
    }

    /**
     * Get the audio to play the sounds with.
     * 
     * @return The audio, empty when closed or without a device.
     */
    public Optional<Audio> getAudio()
    {
        return Optional.ofNullable(audio);
    }

    /**
     * Stop all the sounds and let the device go. Nothing if already closed.
     */
    @Override
    public void close()
    {
        audio = null;
        if (backend != null)
        {
            backend.close();
            backend = null;
        }
    }
}
