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

import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.lionengine.audio.AudioBackend;
import com.b3dgs.lionengine.audio.ShortSound;
import com.b3dgs.lionengine.audio.SoundEmitter;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.sea.Breaker;

/**
 * A voice for the waves that break: one of the three sizes, louder for a higher wave of the size, that stays with the
 * middle of the broken part while it plays.
 */
final class SoundBreak
{
    /** Priority over the steps of the player, under the sea. */
    private static final int PRIORITY = 60;

    /** The audio. */
    private final Audio audio;
    /** The smallest size. */
    private final ShortSound small;
    /** The middle size. */
    private final ShortSound medium;
    /** The largest size. */
    private final ShortSound large;
    /** The place of the wave. */
    private final SoundEmitter emitter = new SoundEmitter();
    /** The wave played, <code>null</code> before the first one. */
    private Breaker wave;
    /** The voice. */
    private int voice = AudioBackend.NO_VOICE;

    /**
     * Create a voice that plays nothing, with volumes of its own.
     * 
     * @param audio The audio.
     * @param bank The sounds.
     */
    SoundBreak(Audio audio, SoundBank bank)
    {
        super();
        this.audio = audio;
        small = bank.load(SoundName.WAVE_SMALL);
        medium = bank.load(SoundName.WAVE_MEDIUM);
        large = bank.load(SoundName.WAVE_LARGE);
    }

    /**
     * Get the volume of a wave in its size: the largest wave of a size is as loud as the smallest one of the next.
     * 
     * @param height The breaking height, in meters.
     * @param from The lowest height of the size, in meters.
     * @param to The highest one, in meters.
     * @return The volume, from 0 to 1.
     */
    private static double getGain(double height, double from, double to)
    {
        final double way = Curve.clamp((height - from) / (to - from), 0.0, 1.0);
        return SoundTuning.SOUND_WAVES * Curve.mix(SoundTuning.SOUND_WAVE_LOW, 1.0, way);
    }

    /**
     * Get the sound of a wave, at its volume.
     * 
     * @param height The breaking height, in meters.
     * @return The sound.
     */
    private ShortSound getSound(double height)
    {
        final ShortSound sound;
        if (height < SoundTuning.SOUND_WAVE_MEDIUM)
        {
            sound = small;
            sound.setGain(getGain(height, 0.0, SoundTuning.SOUND_WAVE_MEDIUM));
        }
        else if (height < SoundTuning.SOUND_WAVE_LARGE)
        {
            sound = medium;
            sound.setGain(getGain(height, SoundTuning.SOUND_WAVE_MEDIUM, SoundTuning.SOUND_WAVE_LARGE));
        }
        else
        {
            sound = large;
            sound.setGain(getGain(height, SoundTuning.SOUND_WAVE_LARGE, SoundTuning.SOUND_WAVE_FULL));
        }
        return sound;
    }

    /**
     * Get what makes a wave win over another one: its height, and how close it is to the listener.
     * 
     * @param other The wave.
     * @param placeX The place alongshore, in meters.
     * @param placeY The distance from the shoreline, in meters.
     * @return The weight, 0 when too far to be heard.
     */
    private double weigh(Breaker other, double placeX, double placeY)
    {
        final double away = StrictMath.hypot(placeX - audio.getListenerX(), placeY - audio.getListenerY());
        return other.getWave().height() * Math.max(0.0, 1.0 - away / SoundTuning.SOUND_FAR);
    }

    /**
     * Get the weight of a wave that breaks.
     * 
     * @param other The wave.
     * @param foam Its broken part.
     * @return The weight, 0 when too far to be heard.
     */
    double weigh(Breaker other, SoundFoam foam)
    {
        return weigh(other, foam.getX(), foam.getY());
    }

    /**
     * Get the weight of the wave played.
     * 
     * @return The weight, less than 0 when nothing plays.
     */
    double getWeight()
    {
        return audio.isPlaying(voice) ? weigh(wave, emitter.getX(), emitter.getY()) : -1.0;
    }

    /**
     * Play a wave, instead of the one played if any.
     * 
     * @param next The wave.
     * @param foam Its broken part.
     * @param pitch The pitch.
     */
    void play(Breaker next, SoundFoam foam, double pitch)
    {
        audio.stop(voice);
        wave = next;
        emitter.setPosition(foam.getX(), foam.getY());
        emitter.setPitch(pitch);
        voice = audio.play(getSound(next.getWave().height()), PRIORITY, emitter);
    }

    /**
     * Stay with the wave played. It keeps its last place once its foam is gone.
     * 
     * @param foam Finds its broken part.
     */
    void follow(SoundFoam foam)
    {
        if (audio.isPlaying(voice) && foam.find(wave))
        {
            emitter.setPosition(foam.getX(), foam.getY());
        }
    }
}
