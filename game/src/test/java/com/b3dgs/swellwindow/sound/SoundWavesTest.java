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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.sound.SoundTrack.Heard;
import com.b3dgs.swellwindow.waves.WaveField;

/**
 * Test {@link SoundWaves}, {@link SoundBreak} and {@link SoundFoam}.
 */
final class SoundWavesTest
{
    /** Width of a column of the waves, in meters. */
    private static final double COLUMN = Tuning.VIEW_WAVE_COLUMN / (double) Tuning.VIEW_SCALE;
    /** Distance from the middle of the view where a wave is heard, in meters. */
    private static final double REACH = Tuning.VIEW_WIDTH / 2.0 / Tuning.VIEW_SCALE + SoundTuning.SOUND_WAVE_MARGIN;

    /**
     * Get the columns heard.
     * 
     * @param scene The scene.
     * @return The columns.
     */
    private static IntStream getColumns(FirstScene scene)
    {
        final int last = scene.getField().getColumns() - 1;
        return IntStream.rangeClosed((int) Math.max(0.0, (scene.getViewX() - REACH) / COLUMN),
                                     (int) Math.min(last, (scene.getViewX() + REACH) / COLUMN));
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
     * Check if a wave has just broken in a column at least.
     * 
     * @param field The waves.
     * @param wave The wave.
     * @param columns The columns.
     * @return <code>true</code> if so.
     */
    private static boolean isFresh(WaveField field, Breaker wave, int... columns)
    {
        return Arrays.stream(columns)
                     .anyMatch(column -> field.getSince(wave, column) < wave.getBreakAt(column)
                                                                        + SoundTuning.SOUND_WAVE_START);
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
     * Play a second of the scene, and check that each wave that breaks near the view is heard once, when its foam gets
     * wide, with the sound of its height, from its side.
     * 
     * @param track The scene.
     * @param wide The waves already wide, completed.
     */
    private static void check(SoundTrack track, Set<Breaker> wide)
    {
        final FirstScene scene = track.getScene();
        final WaveField field = scene.getField();
        for (int step = 0; step < Game.RATE; step++)
        {
            final List<Heard> heard = track.play(0.0, 0.0, 1.0 / Game.RATE).stream().filter(Heard::isWave).toList();
            final List<Heard> expected = new ArrayList<>();
            for (final Breaker wave : field.getBreakers())
            {
                final int[] columns = findBroken(field, wave, getColumns(scene));
                if (columns.length * COLUMN >= SoundTuning.SOUND_WAVE_WIDTH && wide.add(wave)
                    && isFresh(field, wave, columns))
                {
                    final double middle = (Arrays.stream(columns).average().orElseThrow() + 0.5) * COLUMN;
                    final Heard sound = heard.get(expected.size());
                    expected.add(sound);
                    assertSame(getSize(wave.getWave().height()), sound.name());
                    assertEquals((middle - scene.getSurfer().getX()) / SoundTuning.SOUND_FAR, sound.pan(), 1.0E-9);
                    assertTrue(sound.gain() > 0.0 && sound.gain() <= SoundTuning.SOUND_WAVES * SoundTuning.SOUND_MASTER);
                }
            }
            assertEquals(expected, heard);
        }
    }

    /**
     * Test the waves of the start: each once, with its size and its side.
     */
    @Test
    void testBreak()
    {
        try (SoundTrack track = new SoundTrack())
        {
            final Set<Breaker> wide = new HashSet<>();
            for (int second = 0; second < 180; second++)
            {
                check(track, wide);
            }
            assertEquals(EnumSet.of(SoundName.WAVE_SMALL, SoundName.WAVE_MEDIUM, SoundName.WAVE_LARGE),
                         track.getHeard().stream().filter(Heard::isWave).map(Heard::name).collect(Collectors.toSet()));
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
     * Test that a wave broken only far from the view is silent.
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
     * Test that a few waves at most are heard at once, the highest and the closest ones.
     */
    @Test
    void testVoices()
    {
        try (SoundTrack track = new SoundTrack(); SoundTrack ending = new SoundTrack())
        {
            track.keep();
            final List<Heard> waves = track.play(0.0, 0.0, 180.0).stream().filter(Heard::isWave).toList();
            final List<Heard> left = waves.stream()
                                          .filter(sound -> track.getBackend().isPlaying(sound.voice()))
                                          .toList();

            assertTrue(waves.size() > SoundTuning.SOUND_WAVE_VOICES, waves.toString());
            assertEquals(SoundTuning.SOUND_WAVE_VOICES, left.size());
            // the small waves of these minutes are heard only once the sound of a larger one has ended
            assertTrue(ending.play(0.0, 0.0, 180.0).stream().anyMatch(sound -> sound.name() == SoundName.WAVE_SMALL));
            assertTrue(left.stream().noneMatch(sound -> sound.name() == SoundName.WAVE_SMALL), left.toString());
        }
    }

    /**
     * Test the swash: when a wave reaches the edge of the water in front of the player, in the middle, and no more once
     * the edge is out of the view.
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
