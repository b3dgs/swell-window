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
import com.b3dgs.lionengine.audio.ShortSound;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.SoundObserver;
import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * The sounds of the beach, heard from the place of the player: the sea all the time, the rain and
 * the wind ({@link SoundAir}), the waves ({@link SoundWaves}),
 * what the player does ({@link SoundSurfer}, {@link SoundRide}), what it loses ({@link SoundGear}) and the animals
 * ({@link LifeSounds}).
 */
public final class SoundScene implements SoundObserver
{
    /** The audio. */
    private final Audio audio;
    /** The sounds. */
    private final SoundBank bank;
    /** The sea. */
    private final ShortSound sea;
    /** The rain and the wind. */
    private final SoundAir air;
    /** The waves. */
    private final SoundWaves waves;
    /** The player. */
    private final SoundSurfer steps;
    /** The waves the player rides. */
    private final SoundRide ride;
    /** What the player loses. */
    private final SoundGear losses;
    /** The gulls and the dolphins. */
    private final LifeSounds life;
    /** If the sea plays. */
    private boolean started;

    /**
     * Load the sounds. Nothing plays before the first step.
     * 
     * @param audio The audio to play them with, its volume set by the {@link SoundOutput}.
     * @param resources The resources of the game.
     */
    public SoundScene(Audio audio, Resources resources)
    {
        super();
        this.audio = audio;
        audio.setSpatialRange(SoundTuning.SOUND_NEAR, SoundTuning.SOUND_FAR);
        bank = new SoundBank(resources, SoundName.BEACH);
        sea = bank.get(SoundName.SEA);
        air = new SoundAir(audio, bank);
        waves = new SoundWaves(audio, bank);
        steps = new SoundSurfer(audio, bank);
        ride = new SoundRide(audio, bank);
        losses = new SoundGear(audio, bank);
        life = new LifeSounds(audio, bank);
    }

    /**
     * Get the volume of the sea: larger with the waves of the day, and in the water.
     * 
     * @param height The breaking height of the waves, in meters.
     * @param afloat <code>true</code> if the player is on the board.
     * @return The volume, from 0 to {@link SoundTuning#SOUND_SEA}.
     */
    static double getSeaGain(double height, boolean afloat)
    {
        final double swell = Math.min(1.0, height / SoundTuning.SOUND_SEA_HEIGHT);
        final double place = afloat ? 1.0 : SoundTuning.SOUND_SEA_ASHORE;
        return SoundTuning.SOUND_SEA * place * Curve.mix(SoundTuning.SOUND_SEA_CALM, 1.0, swell);
    }

    @Override
    public void update(double stepSeconds, FirstScene scene)
    {
        final Surfer surfer = scene.getSurfer();
        audio.setListener(surfer.getX(), surfer.getY());
        final SurferState state = surfer.getState();
        final double gain = getSeaGain(scene.getShore().breakingHeight(), state.isInWater());
        if (!started)
        {
            started = true;
            sea.setGain(gain);
            audio.play(sea, Audio.MAX_PRIORITY);
        }
        else if (Double.compare(gain, sea.getGain()) != 0)
        {
            sea.fade(gain, SoundTuning.SOUND_SEA_SECONDS);
        }
        air.update(scene.getLight().getAir());
        waves.update(stepSeconds, scene);
        steps.update(stepSeconds, scene);
        ride.update(stepSeconds, surfer);
        losses.update(surfer);
        life.update(stepSeconds, scene.getLife(), surfer.getX());
    }

    /**
     * Stop the tumble of the player, the water under its board and the foam that rolls. The sea, the rain and the wind
     * go on.
     */
    @Override
    public void pause()
    {
        waves.pause();
        steps.pause();
        ride.pause();
    }

    /**
     * Get the sounds by name.
     * 
     * @return The sounds.
     */
    SoundBank getBank()
    {
        return bank;
    }

    /**
     * Stop and release the sounds. The audio stays open.
     */
    @Override
    public void close()
    {
        audio.stopAll();
        bank.close();
    }
}
