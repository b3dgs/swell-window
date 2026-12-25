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

import java.util.List;

import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.gear.GearEvent;
import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * The sounds of what the player loses: the leash that snaps, the board that breaks or that is thrown away, and a tick
 * when the endurance is out.
 */
final class SoundGear
{
    /** The audio. */
    private final Audio audio;
    /** The sounds. */
    private final SoundBank bank;
    /** The number of events of the equipment already heard. */
    private int heard;
    /** The state at the last step. */
    private SurferState last = SurferState.STANDING;
    /** If the player was out of endurance at the last step. */
    private boolean exhausted;

    /**
     * Create the sounds of a player that lost nothing.
     * 
     * @param audio The audio.
     * @param bank The sounds.
     */
    SoundGear(Audio audio, SoundBank bank)
    {
        super();
        this.audio = audio;
        this.bank = bank;
    }

    /**
     * Follow the player for a step.
     * 
     * @param surfer The player.
     */
    void update(Surfer surfer)
    {
        final List<GearEvent> events = surfer.getGear().getEvents();
        events.subList(heard, events.size()).forEach(this::tell);
        heard = events.size();
        final SurferState state = surfer.getState();
        if (state == SurferState.BAILING && last != state)
        {
            play(SoundName.BOARD_THROWN);
        }
        last = state;
        final boolean out = surfer.getEnergy().isExhausted();
        if (out && !exhausted)
        {
            play(SoundName.TICK_MISS);
        }
        exhausted = out;
    }

    /**
     * Tell what happened to the equipment, if it has a sound.
     * 
     * @param event What happened.
     */
    private void tell(GearEvent event)
    {
        if (event == GearEvent.LEASH_SNAPPED)
        {
            play(SoundName.LEASH_SNAP);
        }
        else if (event == GearEvent.BOARD_BROKEN)
        {
            play(SoundName.BOARD_BREAK);
        }
    }

    /**
     * Play a sound at the place of the player.
     * 
     * @param name The sound.
     */
    private void play(SoundName name)
    {
        audio.play(bank.get(name));
    }
}
