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

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.lionengine.audio.AudioBackend;
import com.b3dgs.lionengine.audio.SoundEmitter;
import com.b3dgs.lionengine.audio.VariantSet;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.common.TimedState;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.paddle.PaddleResult;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.shore.Shore;
import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * The sounds of the player: a step each time a foot lands, as the ground under it, a stroke each time a hand enters the
 * water, and the board when the player lies down on it. The feet and the hands follow the animations of the player,
 * which start again with each state: one beat when they start, then one every half cycle, slower as the player is. In a
 * broken wave: the tick of the timed action when it is decided, the dive when it starts, and the tumble as long as it
 * lasts.
 */
final class SoundSurfer
{
    /** The audio. */
    private final Audio audio;
    /** The sounds. */
    private final SoundBank bank;
    /** The steps on dry sand. */
    private final VariantSet sand;
    /** The steps on wet sand. */
    private final VariantSet wet;
    /** The steps in the water. */
    private final VariantSet wade;
    /** The strokes. */
    private final VariantSet strokes;
    /** The pitch of the last sound. At the place of the player, so in the middle. */
    private final SoundEmitter emitter = new SoundEmitter();
    /** The changes of the pitch. */
    private final RandomSource random = new RandomSource(Tuning.VIEW_SEED);
    /** The state at the last step. */
    private SurferState last = SurferState.STANDING;
    /** The time played of the animation since the last beat, in seconds. */
    private double sinceBeat;
    /** The voice of the tumble. */
    private int tumble = AudioBackend.NO_VOICE;
    /** If the tumble was stopped while the scene waits. */
    private boolean paused;
    /** If a timed action waits for its tick. */
    private boolean timed;
    /** The last wave met. */
    private Optional<PaddleResult> lastPass = Optional.empty();

    /**
     * Create the sounds of a player that stands.
     * 
     * @param audio The audio.
     * @param bank The sounds.
     */
    SoundSurfer(Audio audio, SoundBank bank)
    {
        super();
        this.audio = audio;
        this.bank = bank;
        sand = bank.pair(SoundName.STEP_SAND_1, SoundName.STEP_SAND_2);
        wet = bank.pair(SoundName.STEP_WET_1, SoundName.STEP_WET_2);
        wade = bank.pair(SoundName.WADE_1, SoundName.WADE_2);
        strokes = bank.pair(SoundName.PADDLE_1, SoundName.PADDLE_2);
    }

    /**
     * Check if the hands of the player stroke the water in a state.
     * 
     * @param state The state.
     * @return <code>true</code> while paddling, for a wave too.
     */
    private static boolean isStroking(SurferState state)
    {
        return state == SurferState.PADDLING || state == SurferState.CHASING;
    }

    /**
     * Get the pace of the steps and of the strokes, the one of the animation of the player.
     * 
     * @param surfer The player.
     * @return The part of the time to play, 0 when nothing sounds.
     */
    private static double getPace(Surfer surfer)
    {
        final SurferState state = surfer.getState();
        return state == SurferState.WALKING || isStroking(state) ? surfer.getPace() : 0.0;
    }

    /**
     * Follow the player for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param scene The scene.
     */
    void update(double stepSeconds, FirstScene scene)
    {
        final Surfer surfer = scene.getSurfer();
        final SurferState state = surfer.getState();
        final double pace = getPace(surfer);
        final double beat = isStroking(state) ? SoundTuning.SOUND_STROKE_SECONDS : SoundTuning.SOUND_STEP_SECONDS;
        tick(surfer);
        if (paused)
        {
            paused = false;
            tumble = audio.play(bank.get(SoundName.TUMBLE));
        }
        if (state != last)
        {
            sinceBeat = 0.0;
            roll(state);
            if (last == SurferState.ENTERING && state.isAfloat())
            {
                audio.play(bank.get(SoundName.BOARD));
            }
            else if (state == SurferState.DIVING)
            {
                audio.play(bank.get(SoundName.DIVE));
            }
            else if (pace > 0.0)
            {
                play(scene);
            }
            last = state;
        }
        else
        {
            sinceBeat += stepSeconds * pace;
            if (sinceBeat >= beat)
            {
                sinceBeat %= beat;
                play(scene);
            }
        }
    }

    /**
     * Stop the tumble until the next step, that starts it again.
     */
    void pause()
    {
        if (tumble != AudioBackend.NO_VOICE)
        {
            audio.stop(tumble);
            tumble = AudioBackend.NO_VOICE;
            paused = true;
        }
    }

    /**
     * Play the tick of a timed action once it is decided: good when the wave is passed, missed on a press too early or
     * when the wave takes the player. An exhausted player has no action, so no tick.
     * 
     * @param surfer The player.
     */
    private void tick(Surfer surfer)
    {
        final Optional<TimedState> gauge = surfer.getGauge().map(TimedAction::getState);
        final Optional<PaddleResult> pass = surfer.getLastPass();
        final boolean decided = gauge.isPresent() ? gauge.get() == TimedState.FAILED : !pass.equals(lastPass);
        if (timed && decided)
        {
            final boolean good = gauge.isEmpty() && pass.filter(PaddleResult::isPassed).isPresent();
            audio.play(bank.get(good ? SoundName.TICK_GOOD : SoundName.TICK_MISS));
        }
        timed = gauge.isPresent() && !decided;
        lastPass = pass;
    }

    /**
     * Start the sound of the tumble with it, and stop it after it.
     * 
     * @param state The new state.
     */
    private void roll(SurferState state)
    {
        if (state == SurferState.TUMBLING)
        {
            tumble = audio.play(bank.get(SoundName.TUMBLE));
        }
        else if (last == SurferState.TUMBLING && tumble != AudioBackend.NO_VOICE)
        {
            audio.stop(tumble);
            tumble = AudioBackend.NO_VOICE;
        }
    }

    /**
     * Play a step or a stroke.
     * 
     * @param scene The scene.
     */
    private void play(FirstScene scene)
    {
        emitter.setPitch(1.0 + SoundTuning.SOUND_PITCH * Randomness.even(random));
        audio.play(getSounds(scene), Audio.DEFAULT_PRIORITY, emitter);
    }

    /**
     * Get the sounds of the player at its place.
     * 
     * @param scene The scene.
     * @return The strokes, or the steps on the ground there.
     */
    private VariantSet getSounds(FirstScene scene)
    {
        final Surfer surfer = scene.getSurfer();
        final Beach beach = scene.getBeach();
        final double x = surfer.getX();
        final double y = surfer.getY();
        final VariantSet sounds;
        if (isStroking(surfer.getState()))
        {
            sounds = strokes;
        }
        else if (beach.depth(x, y) + scene.getTide() >= Tuning.PLAYER_WADE_DEPTH)
        {
            sounds = wade;
        }
        else
        {
            final Shore shore = scene.getShore();
            final double dry = beach.waterline(x, shore.highest()) - shore.runUp(beach, x);
            sounds = y < dry ? sand : wet;
        }
        return sounds;
    }
}
