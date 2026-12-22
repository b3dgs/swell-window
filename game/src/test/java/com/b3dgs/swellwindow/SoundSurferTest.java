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
package com.b3dgs.swellwindow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.swellwindow.SoundTrack.Heard;

/**
 * Test {@link SoundSurfer}.
 */
final class SoundSurferTest
{
    /** The scene played. */
    private final SoundTrack track = new SoundTrack();

    /**
     * Play the scene.
     * 
     * @param moveX The move asked alongshore.
     * @param moveY The move asked toward the ocean.
     * @param seconds The duration, in seconds.
     * @return What the player made heard meanwhile.
     */
    private List<Heard> play(double moveX, double moveY, double seconds)
    {
        return track.play(moveX, moveY, seconds).stream().filter(Heard::isPlayer).toList();
    }

    /**
     * Go toward the ocean until a state.
     * 
     * @param state The state.
     * @return What the player made heard meanwhile.
     */
    private List<Heard> goUntil(SurferState state)
    {
        final int before = track.getHeard().size();
        while (track.getScene().getSurfer().getState() != state)
        {
            track.step(0.0, 1.0);
        }
        return track.getHeard()
                    .subList(before, track.getHeard().size())
                    .stream()
                    .filter(Heard::isPlayer)
                    .toList();
    }

    /**
     * Check that sounds come at a pace, each one other than the one before, in the middle.
     * 
     * @param sounds The sounds.
     * @param names The names expected.
     * @param seconds The time from one to the next, in seconds.
     */
    private static void assertBeats(List<Heard> sounds, Set<SoundName> names, double seconds)
    {
        for (int index = 0; index < sounds.size(); index++)
        {
            final Heard sound = sounds.get(index);
            assertTrue(names.contains(sound.name()), sound.toString());
            assertEquals(Audio.CENTER_PAN, sound.pan());
            assertEquals(1.0, sound.pitch(), Tuning.SOUND_PITCH);
            assertEquals(sound.name().getGain() * Tuning.SOUND_MASTER, sound.gain(), 1.0E-9);
            if (index > 0)
            {
                final Heard before = sounds.get(index - 1);
                assertNotEquals(before.name(), sound.name());
                assertEquals(seconds * Game.RATE, sound.step() - before.step(), 1.0);
            }
        }
    }

    /**
     * Release the scene.
     */
    @AfterEach
    void close()
    {
        track.close();
    }

    /**
     * Test two steps for each cycle of the walk on dry sand, none when standing or against the end of the beach.
     */
    @Test
    void testSteps()
    {
        assertEquals(List.of(), play(0.0, 0.0, 1.0));

        final List<Heard> steps = play(1.0, 0.0, 10.0 * 2.0 * Tuning.SOUND_STEP_SECONDS - 0.1);
        assertEquals(20, steps.size());
        assertBeats(steps, EnumSet.of(SoundName.STEP_SAND_1, SoundName.STEP_SAND_2), Tuning.SOUND_STEP_SECONDS);

        assertEquals(List.of(), play(0.0, 0.0, 1.0));

        play(1.0, 0.0, 25.0);
        assertSame(SurferState.WALKING, track.getScene().getSurfer().getState());
        assertEquals(List.of(), play(1.0, 0.0, 1.0));
    }

    /**
     * Test the way to the water: dry sand, wet sand, then slower steps in the water, and the board once.
     */
    @Test
    void testGrounds()
    {
        final List<Heard> way = goUntil(SurferState.ENTERING);
        final Set<SoundName> sand = EnumSet.of(SoundName.STEP_SAND_1, SoundName.STEP_SAND_2);
        final Set<SoundName> wet = EnumSet.of(SoundName.STEP_WET_1, SoundName.STEP_WET_2);
        final Set<SoundName> wade = EnumSet.of(SoundName.WADE_1, SoundName.WADE_2);
        final List<Heard> onSand = way.stream().filter(sound -> sand.contains(sound.name())).toList();
        final List<Heard> onWet = way.stream().filter(sound -> wet.contains(sound.name())).toList();
        final List<Heard> inWater = way.stream().filter(sound -> wade.contains(sound.name())).toList();

        assertEquals(way, List.of(onSand, onWet, inWater).stream().flatMap(List::stream).toList());
        assertBeats(onSand, sand, Tuning.SOUND_STEP_SECONDS);
        assertBeats(onWet, wet, Tuning.SOUND_STEP_SECONDS);
        assertBeats(inWater,
                    wade,
                    Tuning.SOUND_STEP_SECONDS * Tuning.PLAYER_WALK_SPEED / Tuning.PLAYER_WADE_SPEED);
        assertTrue(!onSand.isEmpty() && !onWet.isEmpty() && inWater.size() > 1);

        final List<Heard> entry = goUntil(SurferState.PADDLING);
        assertEquals(List.of(SoundName.BOARD), entry.stream().map(Heard::name).toList());
    }

    /**
     * Test two strokes for each cycle of the paddle, none when floating, and a board again at the next entry only.
     */
    @Test
    void testStrokes()
    {
        goUntil(SurferState.PADDLING);
        final List<Heard> strokes = play(0.0, 1.0, 5.0 * 2.0 * Tuning.SOUND_STROKE_SECONDS + 0.1);
        assertEquals(10, strokes.size());
        assertBeats(strokes, EnumSet.of(SoundName.PADDLE_1, SoundName.PADDLE_2), Tuning.SOUND_STROKE_SECONDS);

        assertEquals(List.of(), play(0.0, 0.0, 3.0));
        assertSame(SurferState.FLOATING, track.getScene().getSurfer().getState());

        final List<Heard> back = play(0.0, -1.0, 12.0);
        assertSame(SurferState.WALKING, track.getScene().getSurfer().getState());
        assertTrue(back.stream().noneMatch(sound -> sound.name() == SoundName.BOARD));
        goUntil(SurferState.PADDLING);
        assertEquals(2L, track.getHeard().stream().filter(sound -> sound.name() == SoundName.BOARD).count());
    }
}
