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

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.b3dgs.lionengine.Inbox;
import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.lionengine.audio.FakeAudioBackend;
import com.b3dgs.lionengine.audio.PcmBuffer;
import com.b3dgs.lionengine.audio.WavDecoder;
import com.b3dgs.lionengine.input.ActionFrame;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.runtime.GameLoop;
import com.b3dgs.lionengine.runtime.LoopConfig;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.PaddleRobot;

/**
 * A scene played by a script, with what it plays: tells the sounds by their names.
 */
public final class SoundTrack implements AutoCloseable
{
    /** The rate of the files, in frames per second. */
    public static final int RATE = 22_050;

    /** The names by the content of the files. */
    private static final Map<Integer, SoundName> NAMES = readNames();

    /** The inbox. */
    private final Inbox inbox = createInbox();
    /** The backend. */
    private final FakeAudioBackend backend = new FakeAudioBackend(inbox, 256);
    /** The audio. */
    private final Audio audio = new Audio(backend);
    /** The input. */
    private final InputState input = Controls.create(Game.createResources());
    /** The scene. */
    private final FirstScene scene;
    /** The sounds of the scene. */
    private final SoundScene sounds = createSounds(audio);
    /** What was heard. */
    private final List<Heard> heard = new ArrayList<>();
    /** If the sounds end by themselves. */
    private boolean ending = true;
    /** Steps played. */
    private int steps;

    /**
     * Create the sounds of a scene, at the volume of a session.
     * 
     * @param audio The audio.
     * @return The sounds.
     */
    private static SoundScene createSounds(Audio audio)
    {
        audio.setMasterGain(SoundTuning.SOUND_MASTER);
        return new SoundScene(audio, Game.createResources());
    }

    /**
     * Create a track on the day with waves that can all be dived.
     */
    SoundTrack()
    {
        this(PaddleRobot.CALM_DAY, PaddleRobot.CALM_SLOT);
    }

    /**
     * Create a track.
     * 
     * @param day The day.
     * @param slot The slot.
     */
    public SoundTrack(int day, Slot slot)
    {
        this(CareerSession.plain(day, slot));
    }

    /**
     * Create a track.
     * 
     * @param start The session to play.
     */
    SoundTrack(CareerSession start)
    {
        super();
        scene = new FirstScene(Tuning.VIEW_WIDTH,
                               Tuning.VIEW_HEIGHT,
                               Game.createResources(),
                               new RecordingBackend(),
                               input,
                               start);
        scene.setSounds(sounds);
    }

    /**
     * Create an inbox: the one of a loop that does not run.
     * 
     * @return The inbox.
     */
    public static Inbox createInbox()
    {
        return new GameLoop(LoopConfig.DEFAULT, new Log(), stepSeconds ->
        {
            // Never run.
        }, (alpha, seconds) ->
        {
            // Nothing drawn.
        }).getInbox();
    }

    /**
     * Read the files.
     * 
     * @return The names by content.
     */
    private static Map<Integer, SoundName> readNames()
    {
        final Map<Integer, SoundName> names = new HashMap<>();
        for (final SoundName name : SoundName.values())
        {
            try (InputStream file = Game.createResources().open(name.getKey()))
            {
                names.put(hash(new WavDecoder().decode(file)), name);
            }
            catch (final IOException exception)
            {
                throw new UncheckedIOException(exception);
            }
        }
        return names;
    }

    /**
     * Get the name of a sound by its samples.
     * 
     * @param buffer The sound.
     * @return The name.
     */
    public static SoundName getName(PcmBuffer buffer)
    {
        return NAMES.get(hash(buffer));
    }

    /**
     * Get a number for the samples of a sound.
     * 
     * @param buffer The sound.
     * @return The number.
     */
    private static Integer hash(PcmBuffer buffer)
    {
        final short[] samples = new short[buffer.getFrames() * buffer.getFormat().channels()];
        buffer.readFrames(0, samples, 0, buffer.getFrames());
        return Integer.valueOf(Arrays.hashCode(samples));
    }

    /**
     * Keep all the sounds playing.
     */
    void keep()
    {
        ending = false;
    }

    /**
     * Play the scene.
     * 
     * @param moveX The move asked alongshore.
     * @param moveY The move asked toward the ocean.
     * @param seconds The duration, in seconds.
     * @return What was heard meanwhile.
     */
    public List<Heard> play(double moveX, double moveY, double seconds)
    {
        final int before = heard.size();
        final long count = Math.round(seconds * Game.RATE);
        for (long step = 0; step < count; step++)
        {
            step(moveX, moveY);
        }
        return List.copyOf(heard.subList(before, heard.size()));
    }

    /**
     * Play a step of the scene.
     * 
     * @param moveX The move asked alongshore.
     * @param moveY The move asked toward the ocean.
     */
    public void step(double moveX, double moveY)
    {
        step(moveX, moveY, false);
    }

    /**
     * Play a step of the scene.
     * 
     * @param moveX The move asked alongshore.
     * @param moveY The move asked toward the ocean.
     * @param act <code>true</code> if the timed press goes down.
     */
    void step(double moveX, double moveY, boolean act)
    {
        step(moveX, moveY, act, false);
    }

    /**
     * Play a step of the scene.
     * 
     * @param moveX The move asked alongshore.
     * @param moveY The move asked toward the ocean.
     * @param act <code>true</code> if the timed press goes down.
     * @param paddle <code>true</code> if the repeated press goes down.
     */
    void step(double moveX, double moveY, boolean act, boolean paddle)
    {
        final ActionFrame actions = new ActionFrame(Controls.ACTIONS);
        actions.setDigital(Controls.ACT, act, act, false);
        actions.setDigital(Controls.PADDLE, paddle, paddle, false);
        actions.setValue(Controls.MOVE_X, moveX);
        actions.setValue(Controls.MOVE_Y, moveY);
        input.advance(actions);
        inbox.deliverAll();
        scene.update(1.0 / Game.RATE);
        steps++;
        final List<PcmBuffer> played = backend.getPlayed();
        for (int index = heard.size(); index < played.size(); index++)
        {
            // the voices are numbered from 1 in the order they start
            final int voice = index + 1;
            heard.add(new Heard(steps,
                                NAMES.get(hash(played.get(index))),
                                voice,
                                backend.getPan(voice),
                                backend.getGain(voice),
                                backend.getPitch(voice)));
        }
        if (ending)
        {
            backend.advance(RATE / Game.RATE);
        }
    }

    /**
     * Get all that was heard.
     * 
     * @return The sounds, in order.
     */
    public List<Heard> getHeard()
    {
        return heard;
    }

    /**
     * Get the scene.
     * 
     * @return The scene.
     */
    public FirstScene getScene()
    {
        return scene;
    }

    /**
     * Get the sounds of the scene.
     * 
     * @return The sounds.
     */
    SoundScene getSounds()
    {
        return sounds;
    }

    /**
     * Get the backend.
     * 
     * @return The backend.
     */
    FakeAudioBackend getBackend()
    {
        return backend;
    }

    /**
     * Get the first sound of a name.
     * 
     * @param name The name.
     * @return The sound, empty if never heard.
     */
    Optional<Heard> find(SoundName name)
    {
        return heard.stream().filter(sound -> sound.name() == name).findFirst();
    }

    @Override
    public void close()
    {
        scene.close();
    }

    /**
     * A sound that started.
     * 
     * @param step The step, from 1.
     * @param name The name.
     * @param voice The voice.
     * @param pan The side.
     * @param gain The volume.
     * @param pitch The pitch.
     */
    public record Heard(int step, SoundName name, int voice, double pan, double gain, double pitch)
    {
        /**
         * Check if this is a wave that breaks.
         * 
         * @return <code>true</code> if so.
         */
        boolean isWave()
        {
            return name.name().startsWith("WAVE_");
        }

        /**
         * Check if this is a swash.
         * 
         * @return <code>true</code> if so.
         */
        boolean isSwash()
        {
            return name.name().startsWith("SWASH_");
        }

        /**
         * Check if the player makes it.
         * 
         * @return <code>true</code> if so.
         */
        boolean isPlayer()
        {
            return name != SoundName.SEA && name != SoundName.FOAM && !isAir() && !isWave() && !isSwash() && !isLife();
        }

        /**
         * Check if this is the rain or the wind.
         * 
         * @return <code>true</code> if so.
         */
        boolean isAir()
        {
            return name == SoundName.RAIN || name == SoundName.WIND;
        }

        /**
         * Check if an animal makes it.
         * 
         * @return <code>true</code> if so.
         */
        public boolean isLife()
        {
            return name == SoundName.SPLASH_SMALL || name.name().startsWith("GULL_");
        }
    }
}
