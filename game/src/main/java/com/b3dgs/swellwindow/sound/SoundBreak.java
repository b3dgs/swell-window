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

import com.b3dgs.lionengine.Values;
import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.lionengine.audio.AudioBackend;
import com.b3dgs.lionengine.audio.MixerGroup;
import com.b3dgs.lionengine.audio.ShortSound;
import com.b3dgs.lionengine.audio.SoundEmitter;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.waves.WaveField;

/**
 * A voice for the waves that break: one of the three sizes, louder for a higher wave of the size, that stays with the
 * part that broke while it plays, as loud and on the side the surfer hears it.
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
    /** The surfer. */
    private final SoundEar ear;
    /** The side and the pitch of the wave. */
    private final SoundEmitter emitter = new SoundEmitter();
    /** The wave played, <code>null</code> before the first one. */
    private Breaker wave;
    /** The sound played, one of the three. */
    private ShortSound sound;
    /** Its volume at the place of the surfer. */
    private double full;
    /** The place alongshore where the wave broke, in meters. */
    private double placeX;
    /** The distance from the shoreline of what broke there, in meters. */
    private double placeY;
    /** The voice. */
    private int voice = AudioBackend.NO_VOICE;

    /**
     * Create a voice that plays nothing, with volumes of its own.
     * 
     * @param audio The audio.
     * @param bank The sounds.
     * @param ear The surfer.
     */
    SoundBreak(Audio audio, SoundBank bank, SoundEar ear)
    {
        super();
        this.audio = audio;
        this.ear = ear;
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
        return SoundTuning.SOUND_WAVES * Values.lerp(SoundTuning.SOUND_WAVE_LOW, 1.0, way);
    }

    /**
     * Get the volume of a wave at the place of the surfer.
     * 
     * @param height The breaking height, in meters.
     * @return The volume, from 0 to 1.
     */
    static double getGain(double height)
    {
        final double gain;
        if (height < SoundTuning.SOUND_WAVE_MEDIUM)
        {
            gain = getGain(height, 0.0, SoundTuning.SOUND_WAVE_MEDIUM);
        }
        else if (height < SoundTuning.SOUND_WAVE_LARGE)
        {
            gain = getGain(height, SoundTuning.SOUND_WAVE_MEDIUM, SoundTuning.SOUND_WAVE_LARGE);
        }
        else
        {
            gain = getGain(height, SoundTuning.SOUND_WAVE_LARGE, SoundTuning.SOUND_WAVE_FULL);
        }
        return gain;
    }

    /**
     * Get the sound of a wave.
     * 
     * @param height The breaking height, in meters.
     * @return The sound.
     */
    private ShortSound getSound(double height)
    {
        final ShortSound higher = height < SoundTuning.SOUND_WAVE_LARGE ? medium : large;
        return height < SoundTuning.SOUND_WAVE_MEDIUM ? small : higher;
    }

    /**
     * Get what makes a wave win over another one: its height, and how loud it is at the surfer.
     * 
     * @param other The wave.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @return The weight, 0 when too far to be heard.
     */
    double weigh(Breaker other, double x, double y)
    {
        return other.getWave().height() * ear.getGain(x, y);
    }

    /**
     * Get the weight of the wave played.
     * 
     * @return The weight, less than 0 when nothing plays.
     */
    double getWeight()
    {
        return audio.isPlaying(voice) ? weigh(wave, placeX, placeY) : -1.0;
    }

    /**
     * Play a wave, instead of the one played if any.
     * 
     * @param next The wave.
     * @param place Where it breaks.
     * @param pitch The pitch.
     */
    void play(Breaker next, SoundFoam.Place place, double pitch)
    {
        audio.stop(voice);
        wave = next;
        placeX = place.x();
        placeY = place.y();
        final boolean behind = ear.isBehind(placeX, placeY);
        final double height = next.getWave().height();
        sound = getSound(height);
        full = getGain(height);
        sound.setGroup(behind ? SoundEar.getBehind(audio).getId() : MixerGroup.EFFECTS);
        emitter.setPitch(behind ? pitch * SoundTuning.SOUND_BEHIND_PITCH : pitch);
        hear();
        voice = audio.play(sound, PRIORITY, emitter);
    }

    /**
     * Stay with the part of the wave that broke, that goes to the shore while it plays. It keeps its last place once
     * its foam is gone.
     * 
     * @param field The waves.
     */
    void follow(WaveField field)
    {
        if (audio.isPlaying(voice))
        {
            final int column = SoundFoam.toColumn(field, placeX);
            final double since = field.getSince(wave, column);
            if (wave.isBroken(column, since))
            {
                placeY = field.getPlace(column, since);
            }
            hear();
        }
    }

    /**
     * Set the volume and the side of the wave for the surfer.
     */
    private void hear()
    {
        sound.setGain(full * ear.getGain(placeX, placeY));
        emitter.setPan(ear.getPan(placeX, placeY));
    }
}
