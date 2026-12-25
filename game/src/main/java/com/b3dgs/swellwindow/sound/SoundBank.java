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

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.b3dgs.lionengine.audio.MixerGroup;
import com.b3dgs.lionengine.audio.ShortSound;
import com.b3dgs.lionengine.audio.ShortSoundCache;
import com.b3dgs.lionengine.audio.VariantSet;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * Sounds of the game, those of the beach or those of the interface, all loaded at once and ready to play, at their
 * volume and in their group.
 */
final class SoundBank implements AutoCloseable
{
    /** The files decoded. */
    private final ShortSoundCache cache;
    /** The sounds by name. */
    private final Map<SoundName, ShortSound> sounds = new EnumMap<>(SoundName.class);
    /** Everything to release. */
    private final List<ShortSound> loaded = new ArrayList<>();

    /**
     * Load the sounds.
     * 
     * @param resources The resources of the game.
     * @param names The sounds to load.
     */
    SoundBank(Resources resources, Set<SoundName> names)
    {
        super();
        cache = new ShortSoundCache(resources);
        for (final SoundName name : names)
        {
            sounds.put(name, load(name));
        }
    }

    /**
     * Get a sound.
     * 
     * @param name The name.
     * @return The sound, the same one at each call.
     */
    ShortSound get(SoundName name)
    {
        return sounds.get(name);
    }

    /**
     * Load a sound once more, with a volume of its own. Its samples are shared.
     * 
     * @param name The name.
     * @return The sound, released with the others.
     */
    ShortSound load(SoundName name)
    {
        final ShortSound sound = cache.load(name.getKey());
        sound.setGain(name.getGain());
        sound.setLooping(name.isLooping());
        if (SoundName.INTERFACE.contains(name))
        {
            sound.setGroup(MixerGroup.UI);
        }
        loaded.add(sound);
        return sound;
    }

    /**
     * Get two sounds to play in turn.
     * 
     * @param first The name of the one.
     * @param second The name of the other one.
     * @return The pair, which never plays the same one twice in a row.
     */
    VariantSet pair(SoundName first, SoundName second)
    {
        return VariantSet.random(Tuning.VIEW_SEED, get(first), get(second));
    }

    /**
     * Release the sounds, which must not be played any more.
     */
    @Override
    public void close()
    {
        loaded.forEach(ShortSound::release);
    }
}
