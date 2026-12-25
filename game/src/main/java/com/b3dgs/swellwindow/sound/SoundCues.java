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
import java.util.function.Consumer;

import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.lionengine.audio.MixerGroup;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.ui.ScreenCue;

/**
 * The sounds of the interface, a short one for each {@link ScreenCue}. They play in the group {@link MixerGroup#UI}:
 * the beach behind the screens is lowered, they are not, and all of them follow the volume the player chose.
 */
public final class SoundCues implements Consumer<ScreenCue>, AutoCloseable
{
    /** The sounds, in the order of the cues. */
    private static final List<SoundName> NAMES = List.of(SoundName.UI_MOVE,
                                                         SoundName.UI_CHOOSE,
                                                         SoundName.UI_REFUSE,
                                                         SoundName.UI_BUY);

    /** The audio. */
    private final Audio audio;
    /** The sounds. */
    private final SoundBank bank;

    /**
     * Load the sounds.
     * 
     * @param audio The audio.
     * @param resources The resources of the game.
     */
    public SoundCues(Audio audio, Resources resources)
    {
        super();
        this.audio = audio;
        bank = new SoundBank(resources, SoundName.INTERFACE);
    }

    /**
     * Get the sound of a cue.
     * 
     * @param cue The cue.
     * @return The sound.
     */
    static SoundName getName(ScreenCue cue)
    {
        return NAMES.get(cue.ordinal());
    }

    @Override
    public void accept(ScreenCue cue)
    {
        audio.play(bank.get(getName(cue)));
    }

    /**
     * Release the sounds. The audio stays open.
     */
    @Override
    public void close()
    {
        bank.close();
    }
}
