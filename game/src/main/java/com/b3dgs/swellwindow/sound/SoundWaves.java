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

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.lionengine.audio.SoundEmitter;
import com.b3dgs.lionengine.audio.VariantSet;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.waves.WaveField;

/**
 * The sounds of the waves, each heard once: when it starts to break in the wide view or near it, from the middle of its
 * broken part, and when it reaches the edge of the water in front of the player, in the view. A wave that did so before
 * it could be heard, as those in the water when a slot starts, stays silent.
 */
final class SoundWaves
{
    /** Priority of the swash, under the steps of the player. */
    private static final int SWASH_PRIORITY = 40;
    /** Half of a length. */
    private static final double HALF = 0.5;
    /** The width of a column, in meters. */
    private static final double COLUMN = Tuning.VIEW_WAVE_COLUMN / (double) Tuning.VIEW_SCALE;
    /** Distance alongshore from the middle of the view where a wave is heard, in meters. */
    private static final double REACH = Tuning.VIEW_WIDTH * HALF / Tuning.VIEW_SCALE + SoundTuning.SOUND_WAVE_MARGIN;

    /** The audio. */
    private final Audio audio;
    /** The breaking waves heard at once. */
    private final SoundBreak[] voices = new SoundBreak[SoundTuning.SOUND_WAVE_VOICES];
    /** The runs up the sand. */
    private final VariantSet swash;
    /** The changes of the pitch. */
    private final RandomSource random = new RandomSource(Tuning.VIEW_SEED);
    /** The waves on their way that broke. */
    private final Set<Breaker> broken = new HashSet<>();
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
            voices[voice] = new SoundBreak(audio, bank);
        }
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
     * Get the column at a place alongshore.
     * 
     * @param field The waves.
     * @param x The place, in meters.
     * @return The closest column.
     */
    private static int toColumn(WaveField field, double x)
    {
        return (int) Curve.clamp(x / COLUMN, 0.0, field.getColumns() - 1.0);
    }

    /**
     * Follow the waves for a step.
     * 
     * @param scene The scene.
     */
    void update(FirstScene scene)
    {
        final WaveField field = scene.getField();
        final List<Breaker> waves = field.getBreakers();
        broken.retainAll(waves);
        landed.retainAll(waves);
        final SoundFoam foam = new SoundFoam(field,
                                             toColumn(field, scene.getViewX() - REACH),
                                             toColumn(field, scene.getViewX() + REACH));
        for (final SoundBreak voice : voices)
        {
            voice.follow(foam);
        }
        for (final Breaker wave : waves)
        {
            if (!broken.contains(wave) && foam.find(wave) && foam.isWide())
            {
                broken.add(wave);
                if (foam.isFresh())
                {
                    play(wave, foam);
                }
            }
            land(scene, wave);
        }
    }

    /**
     * Play a wave that breaks. When all the voices are taken, the least of the waves gives its own, or is the new one.
     * 
     * @param wave The wave.
     * @param foam Its broken part.
     */
    private void play(Breaker wave, SoundFoam foam)
    {
        SoundBreak least = voices[0];
        for (final SoundBreak voice : voices)
        {
            if (voice.getWeight() < least.getWeight())
            {
                least = voice;
            }
        }
        if (least.getWeight() < least.weigh(wave, foam))
        {
            least.play(wave, foam, nextPitch());
        }
    }

    /**
     * Play the swash of a wave when it reaches the edge of the water in front of the player, if that is in the view.
     * 
     * @param scene The scene.
     * @param wave The wave.
     */
    private void land(FirstScene scene, Breaker wave)
    {
        final WaveField field = scene.getField();
        final double x = scene.getSurfer().getX();
        final int column = toColumn(field, x);
        final double time = field.getSince(wave, column) - wave.getEdgeAt(column);
        if (time >= 0.0 && landed.add(wave) && time < SoundTuning.SOUND_WAVE_START)
        {
            final double edge = field.getPlace(column, wave.getEdgeAt(column));
            final double half = Tuning.VIEW_HEIGHT * HALF / (Tuning.VIEW_SCALE * scene.getZoom());
            if (Math.abs(edge - scene.getViewY()) <= half)
            {
                final SoundEmitter emitter = new SoundEmitter();
                emitter.setPosition(x, edge);
                emitter.setPitch(nextPitch());
                audio.play(swash, SWASH_PRIORITY, emitter);
            }
        }
    }
}
