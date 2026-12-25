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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.ShortBuffer;
import java.util.function.Function;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.Inbox;
import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.lionengine.audio.mixer.SoftwareMixer;
import com.b3dgs.lionengine.input.ActionFrame;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.PaddleRobot;
import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * Mix a minute of the scene, then a paddle-out, as a sound device plays them, and test their levels. To write them in
 * files to listen to, give a path: <code>mvn verify -pl game -Dtest=SoundMixdownTest
 * -DsoundMixdown=/path/scene-minute.wav -DsoundPaddle=/path/paddle-out.wav</code>.
 */
final class SoundMixdownTest
{
    /** The property with the path of the file to write. */
    private static final String FILE = "soundMixdown";
    /** The property with the path of the file to write for the paddle-out. */
    private static final String PADDLE_FILE = "soundPaddle";
    /** Duration of the paddle-out, in seconds. */
    private static final int PADDLE_SECONDS = 60;
    /** Frames per second. */
    private static final int RATE = 22_050;
    /** Frames of a buffer: 150 buffers per second. */
    private static final int BUFFER = 147;
    /** Channels. */
    private static final int CHANNELS = 2;
    /** Full scale of a sample. */
    private static final double FULL = 32_768.0;
    /**
     * The moves: alongshore, toward the ocean, and their time in seconds. The player stands, walks along the beach and
     * back, goes in the sea, paddles out toward the waves that break, floats, paddles a little more, and floats.
     */
    private static final double[][] MOVES =
    {
        {0.0, 0.0, 10.0}, {1.0, 0.0, 4.0}, {-1.0, 0.0, 3.0}, {0.0, 1.0, 12.0}, {0.0, 0.0, 14.0}, {0.3, 1.0, 3.0},
        {0.0, 0.0, 14.0}
    };

    /**
     * Mix the scene on a day with a large wave that breaks near the player.
     * 
     * @return The samples, 16 bits, left then right, the low byte first.
     */
    private static byte[] mix()
    {
        final ActionFrame actions = new ActionFrame(Controls.ACTIONS);
        return mix(80, Slot.DAWN, 60, scene ->
        {
            double end = 0.0;
            for (final double[] move : MOVES)
            {
                if (scene.getSteps() >= end * Game.RATE)
                {
                    actions.setValue(Controls.MOVE_X, move[0]);
                    actions.setValue(Controls.MOVE_Y, move[1]);
                }
                end += move[2];
            }
            return actions;
        });
    }

    /**
     * Mix a paddle-out on the day with larger waves: the first wave passed by a dive, the second one missed.
     * 
     * @return The samples.
     */
    private static byte[] mixPaddle()
    {
        final ActionFrame actions = new ActionFrame(Controls.ACTIONS);
        actions.setValue(Controls.MOVE_Y, 1.0);
        return mix(PaddleRobot.BIG_DAY, PaddleRobot.BIG_SLOT, PADDLE_SECONDS, scene ->
        {
            final Surfer surfer = scene.getSurfer();
            final boolean press = surfer.getLastPass().isEmpty()
                                  && surfer.getGauge()
                                           .filter(gauge -> gauge.getCursor() >= gauge.getBest())
                                           .isPresent();
            actions.setDigital(Controls.ACT, press, press, false);
            return actions;
        });
    }

    /**
     * Mix a scene.
     * 
     * @param day The day.
     * @param slot The slot.
     * @param seconds The duration, in seconds.
     * @param player Gives the actions of each step.
     * @return The samples, 16 bits, left then right, the low byte first.
     */
    private static byte[] mix(int day, Slot slot, int seconds, Function<FirstScene, ActionFrame> player)
    {
        final ByteArrayOutputStream mixed = new ByteArrayOutputStream();
        final Inbox inbox = SoundTrack.createInbox();
        final InputState input = Controls.create(Game.createResources());
        final SoftwareMixer mixer = new SoftwareMixer(inbox, Audio.DEFAULT_MAX_VOICES, RATE, BUFFER);
        try (FirstScene scene = new FirstScene(Tuning.VIEW_WIDTH,
                                               Tuning.VIEW_HEIGHT,
                                               Game.createResources(),
                                               new RecordingBackend(),
                                               input,
                                               day,
                                               slot))
        {
            final Audio audio = new Audio(mixer);
            audio.setMasterGain(SoundTuning.SOUND_MASTER);
            scene.setSounds(new SoundScene(audio, Game.createResources()));
            final byte[] buffer = new byte[mixer.getBufferBytes()];
            for (int step = 0; step < seconds * Game.RATE; step++)
            {
                input.advance(player.apply(scene));
                inbox.deliverAll();
                scene.update(1.0 / Game.RATE);
                while (mixer.getMixedFrames() < scene.getSteps() * RATE / Game.RATE)
                {
                    mixer.mix(buffer);
                    mixed.writeBytes(buffer);
                }
            }
            assertTrue(scene.isInWater());
        }
        mixer.close();
        return mixed.toByteArray();
    }

    /**
     * Get the level of a part of the mix.
     * 
     * @param samples The samples.
     * @param from The start, in seconds.
     * @param to The end, in seconds.
     * @return The level, 1 being the full scale.
     */
    private static double getLevel(ShortBuffer samples, int from, int to)
    {
        double sum = 0.0;
        for (int index = from * RATE * CHANNELS; index < to * RATE * CHANNELS; index++)
        {
            final double sample = samples.get(index) / FULL;
            sum += sample * sample;
        }
        return Math.sqrt(sum / ((to - from) * RATE * CHANNELS));
    }

    /**
     * Assert that nothing clips.
     * 
     * @param samples The samples.
     */
    private static void assertPeak(ShortBuffer samples)
    {
        int peak = 0;
        for (int index = 0; index < samples.limit(); index++)
        {
            peak = Math.max(peak, Math.abs(samples.get(index)));
        }
        assertTrue(peak < 0.9 * FULL, "peak " + peak);
    }

    /**
     * Write a mix if its file is asked.
     * 
     * @param bytes The samples.
     * @param property The property with the path of the file.
     * @throws IOException If the file cannot be written.
     */
    private static void write(byte[] bytes, String property) throws IOException
    {
        final String file = System.getProperty(property);
        if (file != null)
        {
            final AudioFormat format = new AudioFormat(RATE, Short.SIZE, CHANNELS, true, false);
            try (AudioInputStream stream = new AudioInputStream(new ByteArrayInputStream(bytes),
                                                                format,
                                                                bytes.length / format.getFrameSize()))
            {
                AudioSystem.write(stream, AudioFileFormat.Type.WAVE, new File(file));
            }
        }
    }

    /**
     * Get the samples of a mix.
     * 
     * @param bytes The bytes.
     * @return The samples.
     */
    private static ShortBuffer read(byte[] bytes)
    {
        return ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer();
    }

    /**
     * Test that nothing clips, that the sea is there alone, and that a wave that breaks is well over it.
     * 
     * @throws IOException If the file asked cannot be written.
     */
    @Test
    void testMix() throws IOException
    {
        final byte[] bytes = mix();
        final ShortBuffer samples = read(bytes);
        assertEquals(60.0, samples.limit() / (double) (RATE * CHANNELS), 0.01);
        assertPeak(samples);
        final double sea = getLevel(samples, 5, 8);
        assertTrue(sea > 0.005, "sea " + sea);
        final double wave = getLevel(samples, 24, 26);
        assertTrue(wave > 2.0 * sea, "wave " + wave + " sea " + sea);
        write(bytes, FILE);
    }

    /**
     * Test that nothing clips in a paddle-out, where the dive and the tumble add to the waves that break.
     * 
     * @throws IOException If the file asked cannot be written.
     */
    @Test
    void testMixPaddle() throws IOException
    {
        final byte[] bytes = mixPaddle();
        final ShortBuffer samples = read(bytes);
        assertEquals(PADDLE_SECONDS, samples.limit() / (double) (RATE * CHANNELS), 0.01);
        assertPeak(samples);
        assertTrue(getLevel(samples, 25, PADDLE_SECONDS) > getLevel(samples, 4, 7));
        write(bytes, PADDLE_FILE);
    }
}
