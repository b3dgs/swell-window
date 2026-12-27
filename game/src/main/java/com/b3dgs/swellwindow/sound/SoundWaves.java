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

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.lionengine.audio.SoundEmitter;
import com.b3dgs.lionengine.audio.VariantSet;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.waves.WaveField;

/**
 * The sounds of the waves, as the {@link SoundEar} of the surfer hears them: when they break, from where they do, and
 * again when a section breaks clearly closer; the foam that rolls ahead and the one that rolls behind; and when they
 * reach the edge of the water in front of the player. A wave that broke before it could be heard, as those in the water
 * when a slot starts, only has its foam.
 */
final class SoundWaves
{
    /** Priority of the swash, under the steps of the player. */
    private static final int SWASH_PRIORITY = 40;

    /** The audio. */
    private final Audio audio;
    /** The ears of the surfer. */
    private final SoundEar ear = new SoundEar();
    /** The foam between the surfer and the ocean. */
    private final SoundRoll ahead;
    /** The foam between the surfer and the shore. */
    private final SoundRoll behind;
    /** The breaking waves heard at once. */
    private final SoundBreak[] voices = new SoundBreak[SoundTuning.SOUND_WAVE_VOICES];
    /** The runs up the sand. */
    private final VariantSet swash;
    /** The changes of the pitch. */
    private final RandomSource random = new RandomSource(Tuning.VIEW_SEED);
    /** The waves on their way that were heard breaking. */
    private final Map<Breaker, Crash> broken = new HashMap<>();
    /** The waves on their way that reached the edge of the water. */
    private final Set<Breaker> landed = new HashSet<>();

    /**
     * Create the sounds.
     * 
     * @param audio The audio.
     * @param bank The sounds.
     */
    SoundWaves(Audio audio, SoundBank bank)
    {
        super();
        this.audio = audio;
        for (int voice = 0; voice < voices.length; voice++)
        {
            voices[voice] = new SoundBreak(audio, bank, ear);
        }
        ahead = new SoundRoll(audio, bank, false);
        behind = new SoundRoll(audio, bank, true);
        swash = bank.pair(SoundName.SWASH_1, SoundName.SWASH_2);
    }

    /**
     * Get a pitch a little away from the normal one, so that a sound played again is not the same.
     * 
     * @return The pitch.
     */
    private double nextPitch()
    {
        return 1.0 + SoundTuning.SOUND_PITCH * Randomness.even(random);
    }

    /**
     * Follow the waves for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param scene The scene.
     */
    void update(double stepSeconds, FirstScene scene)
    {
        final Surfer surfer = scene.getSurfer();
        final WaveField field = scene.getField();
        final List<Breaker> waves = field.getBreakers();
        ear.go(surfer.getX(), surfer.getY());
        broken.keySet().retainAll(waves);
        landed.retainAll(waves);
        for (final SoundBreak voice : voices)
        {
            voice.follow(field);
        }
        final double part = surfer.getState().isPassing() ? SoundTuning.SOUND_FOAM_UNDER : 1.0;
        final SoundFoam foam = new SoundFoam(field, ear);
        for (final Breaker wave : waves)
        {
            if (foam.find(wave))
            {
                roll(foam, part);
                if (foam.isBreaking())
                {
                    crash(wave, foam.getBreak(), scene.getTime());
                }
            }
            land(scene, wave);
        }
        ahead.update(stepSeconds);
        behind.update(stepSeconds);
    }

    /**
     * Let the foam go silent, until the next step.
     */
    void pause()
    {
        ahead.pause();
        behind.pause();
    }

    /**
     * Offer the foam of a wave to the loop of its side.
     * 
     * @param foam The foam.
     * @param part The part of its volume heard, from 0 to 1.
     */
    private void roll(SoundFoam foam, double part)
    {
        final SoundFoam.Place place = foam.getFoam();
        final double full = SoundRoll.getGain(place.height(), foam.getWidth());
        final double gain = part * full * ear.getFoamGain(place.x(), place.y());
        (ear.isBehind(place.x(), place.y()) ? behind : ahead).offer(gain, ear.getPan(place.x(), place.y()));
    }

    /**
     * Play a wave that breaks, the first time it can be heard, then each time a section of it breaks clearly closer.
     * 
     * @param wave The wave.
     * @param place Where it breaks.
     * @param time The time of the scene, in seconds.
     */
    private void crash(Breaker wave, SoundFoam.Place place, double time)
    {
        final double gain = ear.getGain(place.x(), place.y());
        final Crash last = broken.getOrDefault(wave, Crash.NONE);
        if (gain >= last.next() && time >= last.time() + SoundTuning.SOUND_BREAK_SECONDS && play(wave, place))
        {
            broken.put(wave, new Crash(gain * SoundTuning.SOUND_BREAK_AGAIN, time));
        }
    }

    /**
     * Play a wave that breaks. When all the voices are taken, the least of the waves gives its own to one clearly
     * louder.
     * 
     * @param wave The wave.
     * @param place Where it breaks.
     * @return <code>true</code> if it plays, <code>false</code> if louder ones keep the voices.
     */
    private boolean play(Breaker wave, SoundFoam.Place place)
    {
        SoundBreak least = voices[0];
        for (final SoundBreak voice : voices)
        {
            if (voice.getWeight() < least.getWeight())
            {
                least = voice;
            }
        }
        final double weight = least.weigh(wave, place.x(), place.y());
        final boolean louder = weight > least.getWeight() * SoundTuning.SOUND_BREAK_OVER;
        if (louder)
        {
            least.play(wave, place, nextPitch());
        }
        return louder;
    }

    /**
     * Play the swash of a wave when it reaches the edge of the water in front of the player, if that is close enough.
     * 
     * @param scene The scene.
     * @param wave The wave.
     */
    private void land(FirstScene scene, Breaker wave)
    {
        final WaveField field = scene.getField();
        final Surfer surfer = scene.getSurfer();
        final int column = SoundFoam.toColumn(field, surfer.getX());
        final double time = field.getSince(wave, column) - wave.getEdgeAt(column);
        if (time >= 0.0 && landed.add(wave) && time < SoundTuning.SOUND_WAVE_START)
        {
            final double edge = field.getPlace(column, wave.getEdgeAt(column));
            final double reach = surfer.getState().isInWater() ? SoundTuning.SOUND_SWASH_REACH : SoundTuning.SOUND_FAR;
            if (Math.abs(edge - surfer.getY()) <= reach)
            {
                final SoundEmitter emitter = new SoundEmitter();
                emitter.setPosition(surfer.getX(), edge);
                emitter.setPitch(nextPitch());
                audio.play(swash, SWASH_PRIORITY, emitter);
            }
        }
    }

    /**
     * The last time a wave was heard breaking.
     * 
     * @param next The part of its volume from which it is heard again, from 0.
     * @param time The time of the scene, in seconds.
     */
    private record Crash(double next, double time)
    {
        /** A wave not heard yet. */
        private static final Crash NONE = new Crash(SoundTuning.SOUND_BREAK_LEAST, Double.NEGATIVE_INFINITY);
    }
}
