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

import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.PaddleRobot;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.sound.SoundTrack.Heard;
import com.b3dgs.swellwindow.waves.WaveField;

/**
 * Test {@link SoundWaves}, {@link SoundBreak}, {@link SoundRoll} and {@link SoundFoam}.
 */
final class SoundWavesTest
{
    /** Width of a column of the waves, in meters. */
    private static final double COLUMN = Tuning.VIEW_WAVE_COLUMN / (double) Tuning.VIEW_SCALE;
    /** The largest change of the volume of the foam in a step. */
    private static final double JUMP = 0.1;

    /**
     * Get the columns heard.
     * 
     * @param scene The scene.
     * @return The columns.
     */
    private static IntStream getColumns(FirstScene scene)
    {
        final int last = scene.getField().getColumns() - 1;
        final double x = scene.getSurfer().getX();
        return IntStream.rangeClosed((int) Math.max(0.0, (x - SoundTuning.SOUND_FAR) / COLUMN),
                                     (int) Math.min(last, (x + SoundTuning.SOUND_FAR) / COLUMN));
    }

    /**
     * Find where a wave is broken.
     * 
     * @param field The waves.
     * @param wave The wave.
     * @param columns The columns to look at.
     * @return The columns where it is broken.
     */
    private static int[] findBroken(WaveField field, Breaker wave, IntStream columns)
    {
        return columns.filter(column -> wave.isBroken(column, field.getSince(wave, column))).toArray();
    }

    /**
     * Check if a wave has just broken in a column at least, on a side of the surfer or in front of it.
     * 
     * @param scene The scene.
     * @param wave The wave.
     * @param pan The side heard.
     * @return <code>true</code> if so.
     */
    private static boolean isFresh(FirstScene scene, Breaker wave, double pan)
    {
        final WaveField field = scene.getField();
        return Arrays.stream(findBroken(field, wave, getColumns(scene)))
                     .filter(column -> field.getSince(wave, column) < wave.getBreakAt(column)
                                                                      + SoundTuning.SOUND_WAVE_START)
                     .anyMatch(column -> ((column + 0.5) * COLUMN - scene.getSurfer().getX()) * pan >= 0.0);
    }

    /**
     * Get the sound of a height.
     * 
     * @param height The height, in meters.
     * @return The name.
     */
    private static SoundName getSize(double height)
    {
        final SoundName large = height < SoundTuning.SOUND_WAVE_LARGE ? SoundName.WAVE_MEDIUM : SoundName.WAVE_LARGE;
        return height < SoundTuning.SOUND_WAVE_MEDIUM ? SoundName.WAVE_SMALL : large;
    }

    /**
     * Test the waves of three minutes: each heard has the sound of its height, comes from the side where one of this
     * height breaks at that time, and is no louder than at the place of the surfer.
     */
    @Test
    void testBreak()
    {
        try (SoundTrack track = new SoundTrack())
        {
            final FirstScene scene = track.getScene();
            for (int step = 0; step < 180 * Game.RATE; step++)
            {
                for (final Heard sound : track.play(0.0, 0.0, 1.0 / Game.RATE).stream().filter(Heard::isWave).toList())
                {
                    assertTrue(scene.getField()
                                    .getBreakers()
                                    .stream()
                                    .filter(wave -> getSize(wave.getWave().height()) == sound.name())
                                    .anyMatch(wave -> isFresh(scene, wave, sound.pan())),
                               sound.toString());
                    assertTrue(sound.gain() > 0.0 && sound.gain() <= SoundTuning.SOUND_WAVES * SoundTuning.SOUND_MASTER);
                }
            }
            assertEquals(EnumSet.of(SoundName.WAVE_SMALL, SoundName.WAVE_MEDIUM, SoundName.WAVE_LARGE),
                         track.getHeard().stream().filter(Heard::isWave).map(Heard::name).collect(Collectors.toSet()));
        }
    }

    /**
     * Test that a wave that plays stays where it broke when the surfer walks: louder and in front of who comes to it.
     */
    @Test
    void testFollow()
    {
        try (SoundTrack track = new SoundTrack(80, Slot.DAWN))
        {
            track.keep();
            Optional<Heard> wave = Optional.empty();
            while (wave.isEmpty())
            {
                wave = track.play(0.0, 0.0, 1.0 / Game.RATE)
                            .stream()
                            .filter(sound -> sound.isWave() && sound.pan() > 0.2)
                            .findFirst();
            }
            final Heard start = wave.orElseThrow();
            track.play(1.0, 0.0, 2.0);
            assertTrue(track.getBackend().getPan(start.voice()) < start.pan());
            assertTrue(track.getBackend().getGain(start.voice()) > start.gain());
        }
    }

    /**
     * Test the foam that rolls: one voice ahead and one behind at most, that go up as it comes, never by a jump, and
     * the foam behind muffled.
     */
    @Test
    void testRoll()
    {
        try (SoundTrack track = new SoundTrack(PaddleRobot.BIG_DAY, PaddleRobot.BIG_SLOT))
        {
            final Map<Integer, Double> gains = new HashMap<>();
            final Set<Double> sides = new HashSet<>();
            double loudest = 0.0;
            for (int step = 0; step < 60 * Game.RATE; step++)
            {
                track.step(0.0, step < 25 * Game.RATE ? 1.0 : 0.0);
                final List<Integer> voices = track.getHeard()
                                                  .stream()
                                                  .filter(sound -> sound.name() == SoundName.FOAM)
                                                  .map(sound -> Integer.valueOf(sound.voice()))
                                                  .filter(voice -> track.getBackend().isPlaying(voice.intValue()))
                                                  .toList();
                assertTrue(voices.size() <= 2, voices.toString());
                for (final Integer voice : voices)
                {
                    final double gain = track.getBackend().getGain(voice.intValue());
                    assertEquals(gains.getOrDefault(voice, Double.valueOf(0.0)).doubleValue(), gain, JUMP);
                    gains.put(voice, Double.valueOf(gain));
                    sides.add(Double.valueOf(track.getBackend().getLowPass(voice.intValue())));
                    loudest = Math.max(loudest, gain);
                }
            }
            assertEquals(Set.of(Double.valueOf(Audio.NO_LOW_PASS), Double.valueOf(SoundTuning.SOUND_BEHIND_HERTZ)), sides);
            assertTrue(loudest > 0.3, "loudest " + loudest);
            assertTrue(loudest <= SoundTuning.SOUND_FOAM * SoundTuning.SOUND_MASTER);
        }
    }

    /**
     * Test that the foam goes silent in a pause, and comes back after it.
     */
    @Test
    void testPause()
    {
        try (SoundTrack track = new SoundTrack(PaddleRobot.BIG_DAY, PaddleRobot.BIG_SLOT))
        {
            track.play(0.0, 1.0, 12.0);
            assertTrue(countFoam(track) > 0);
            track.getSounds().pause();
            track.getBackend().advance(SoundTrack.RATE);
            assertEquals(0, countFoam(track));
            track.play(0.0, 0.0, 1.0);
            assertTrue(countFoam(track) > 0);
        }
    }

    /**
     * Count the foams heard.
     * 
     * @param track The scene.
     * @return The number of voices with a volume.
     */
    private static long countFoam(SoundTrack track)
    {
        return track.getHeard()
                    .stream()
                    .filter(sound -> sound.name() == SoundName.FOAM)
                    .filter(sound -> track.getBackend().isPlaying(sound.voice()))
                    .filter(sound -> track.getBackend().getGain(sound.voice()) > 0.0)
                    .count();
    }

    /**
     * Test the volume of a foam: with its height and its width.
     */
    @Test
    void testRollGain()
    {
        final double wide = 2.0 * SoundTuning.SOUND_WAVE_WIDTH;
        assertEquals(SoundTuning.SOUND_FOAM, SoundRoll.getGain(SoundTuning.SOUND_FOAM_HEIGHT, wide), 1.0E-9);
        assertEquals(SoundTuning.SOUND_FOAM * SoundTuning.SOUND_FOAM_LOW, SoundRoll.getGain(0.0, wide), 1.0E-9);
        assertTrue(SoundRoll.getGain(1.0, wide) > SoundRoll.getGain(0.5, wide));
        assertEquals(SoundRoll.getGain(1.0, wide) / 2.0,
                     SoundRoll.getGain(1.0, SoundTuning.SOUND_WAVE_WIDTH / 2.0),
                     1.0E-9);
    }

    /**
     * Test that the far view does not move the ears of the surfer: the same is heard with it and without.
     */
    @Test
    void testFarView()
    {
        try (SoundTrack near = new SoundTrack(); SoundTrack far = new SoundTrack())
        {
            near.play(0.0, 1.0, 20.0);
            far.play(0.0, 1.0, 20.0);
            far.getScene().getView().lookFar();
            near.play(0.0, 0.0, 6.0);
            far.play(0.0, 0.0, 6.0);

            assertEquals(near.getHeard().stream().filter(sound -> !sound.isLife()).toList(),
                         far.getHeard().stream().filter(sound -> !sound.isLife()).toList());
            assertTrue(far.getHeard().stream().anyMatch(Heard::isWave));
        }
    }

    /**
     * Get the first large wave.
     * 
     * @param heard What was heard.
     * @return The sound of the wave.
     */
    private static Heard findLarge(List<Heard> heard)
    {
        return heard.stream().filter(sound -> sound.name() == SoundName.WAVE_LARGE).findFirst().orElseThrow();
    }

    /**
     * Test that the same wave comes from the other side once the player has walked past it.
     */
    @Test
    void testSide()
    {
        try (SoundTrack still = new SoundTrack(80, Slot.DAWN); SoundTrack walk = new SoundTrack(80, Slot.DAWN))
        {
            still.play(0.0, 0.0, 30.0);
            walk.play(1.0, 0.0, 5.0);
            walk.play(0.0, 0.0, 25.0);
            // a wave breaks near the middle then, not one of those already in the water at the start
            final Heard before = findLarge(still.play(0.0, 0.0, 10.0));
            final Heard after = findLarge(walk.play(0.0, 0.0, 10.0));

            assertTrue(before.pan() > 0.02, before.toString());
            assertTrue(after.pan() < -0.02, after.toString());
        }
    }

    /**
     * Test that a wave broken only out of reach is silent.
     */
    @Test
    void testFar()
    {
        try (SoundTrack track = new SoundTrack())
        {
            final FirstScene scene = track.getScene();
            final WaveField field = scene.getField();
            track.play(-1.0, 0.0, 25.0);
            int far = 0;
            for (int step = 0; step < 60 * Game.RATE; step++)
            {
                final boolean heard = track.play(0.0, 0.0, 1.0 / Game.RATE).stream().anyMatch(Heard::isWave);
                int near = 0;
                for (final Breaker wave : field.getBreakers())
                {
                    if (findBroken(field, wave, getColumns(scene)).length > 0)
                    {
                        near++;
                    }
                    else if (findBroken(field, wave, IntStream.range(0, field.getColumns())).length > 0)
                    {
                        far++;
                    }
                }
                assertTrue(near > 0 || !heard);
            }
            assertTrue(far > 0);
        }
    }

    /**
     * Test that a few waves at most are heard at once, and that sounds that end leave their voice to more of them.
     */
    @Test
    void testVoices()
    {
        try (SoundTrack track = new SoundTrack(); SoundTrack ending = new SoundTrack())
        {
            track.keep();
            for (int second = 0; second < 180; second++)
            {
                track.play(0.0, 0.0, 1.0);
                assertTrue(track.getHeard()
                                .stream()
                                .filter(Heard::isWave)
                                .filter(sound -> track.getBackend().isPlaying(sound.voice()))
                                .count() <= SoundTuning.SOUND_WAVE_VOICES);
            }
            final long kept = track.getHeard().stream().filter(Heard::isWave).count();
            assertTrue(kept > SoundTuning.SOUND_WAVE_VOICES);
            assertTrue(ending.play(0.0, 0.0, 180.0).stream().filter(Heard::isWave).count() > kept);
        }
    }

    /**
     * Test the swash: when a wave reaches the edge of the water in front of the player, in the middle, and no more once
     * the edge is far.
     */
    @Test
    void testSwash()
    {
        try (SoundTrack track = new SoundTrack())
        {
            final FirstScene scene = track.getScene();
            final int column = (int) (scene.getSurfer().getX() / COLUMN);
            final Set<Breaker> landed = new HashSet<>();
            int count = 0;
            for (int step = 0; step < 60 * Game.RATE; step++)
            {
                final List<Heard> swash = track.play(0.0, 0.0, 1.0 / Game.RATE).stream().filter(Heard::isSwash).toList();
                final int before = landed.size();
                scene.getField()
                     .getBreakers()
                     .stream()
                     .filter(wave -> scene.getField().getSince(wave, column) >= wave.getEdgeAt(column))
                     .forEach(landed::add);
                if (step > 0)
                {
                    assertEquals(landed.size() - before, swash.size());
                    swash.forEach(sound -> assertEquals(0.0, sound.pan(), 1.0E-9));
                }
                count += swash.size();
            }
            assertTrue(count > 1);

            track.play(0.0, 1.0, 20.0);
            assertEquals(List.of(), track.play(0.0, 0.0, 60.0).stream().filter(Heard::isSwash).toList());
        }
    }
}
