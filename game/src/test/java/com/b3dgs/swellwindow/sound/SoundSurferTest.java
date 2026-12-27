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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.TimedState;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.scene.PaddleRobot;
import com.b3dgs.swellwindow.sound.SoundTrack.Heard;
import com.b3dgs.swellwindow.surfer.Surfer;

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
        return play(track, moveX, moveY, seconds);
    }

    /**
     * Play a scene.
     * 
     * @param scene The scene.
     * @param moveX The move asked alongshore.
     * @param moveY The move asked toward the ocean.
     * @param seconds The duration, in seconds.
     * @return What the player made heard meanwhile.
     */
    private static List<Heard> play(SoundTrack scene, double moveX, double moveY, double seconds)
    {
        return scene.play(moveX, moveY, seconds).stream().filter(Heard::isPlayer).toList();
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
            assertEquals(1.0, sound.pitch(), SoundTuning.SOUND_PITCH);
            assertEquals(sound.name().getGain() * SoundTuning.SOUND_MASTER, sound.gain(), 1.0E-9);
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
        try (SoundTrack dry = new SoundTrack(PaddleRobot.CALM_DAY, Slot.DAWN))
        {
            // between the huts and the wet sand, that goes farther up the beach in a bay
            play(dry, 0.0, -1.0, 0.1);
            assertEquals(List.of(), play(dry, 0.0, 0.0, 1.0));

            final List<Heard> steps = play(dry, 1.0, 0.0, 10.0 * 2.0 * SoundTuning.SOUND_STEP_SECONDS - 0.1);
            assertEquals(20, steps.size());
            assertBeats(steps,
                        EnumSet.of(SoundName.STEP_SAND_1, SoundName.STEP_SAND_2),
                        SoundTuning.SOUND_STEP_SECONDS);

            assertEquals(List.of(), play(dry, 0.0, 0.0, 1.0));

            play(dry, 1.0, 0.0, 70.0);
            assertSame(SurferState.WALKING, dry.getScene().getSurfer().getState());
            assertEquals(List.of(), play(dry, 1.0, 0.0, 1.0));
        }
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
        assertBeats(onSand, sand, SoundTuning.SOUND_STEP_SECONDS);
        assertBeats(onWet, wet, SoundTuning.SOUND_STEP_SECONDS);
        assertBeats(inWater,
                    wade,
                    SoundTuning.SOUND_STEP_SECONDS * Tuning.PLAYER_WALK_SPEED / Tuning.PLAYER_WADE_SPEED);
        assertTrue(!onSand.isEmpty() && !onWet.isEmpty() && inWater.size() > 1);

        final List<Heard> entry = goUntil(SurferState.PADDLING);
        assertEquals(List.of(SoundName.BOARD), entry.stream().map(Heard::name).toList());
    }

    /**
     * Get the sounds of the waves met by the player.
     * 
     * @param sounds All the sounds.
     * @return The names, in order.
     */
    private static List<SoundName> getPasses(List<Heard> sounds)
    {
        return sounds.stream()
                     .map(Heard::name)
                     .filter(name -> name.ordinal() >= SoundName.DIVE.ordinal())
                     .toList();
    }

    /**
     * Paddle out on the day with larger waves.
     * 
     * @param big The scene.
     * @param cursor The place of the gauge from which to press, over 1 for no press.
     * @param state The state that ends the run.
     * @return What was heard of the waves.
     */
    private static List<SoundName> paddle(SoundTrack big, double cursor, SurferState state)
    {
        final Surfer surfer = big.getScene().getSurfer();
        final int before = big.getHeard().size();
        while (surfer.getState() != state)
        {
            final boolean press = surfer.getGauge()
                                        .filter(gauge -> gauge.getState() == TimedState.RUNNING)
                                        .filter(gauge -> gauge.getCursor() >= cursor)
                                        .isPresent();
            big.step(0.0, 1.0, press);
        }
        return getPasses(big.getHeard().subList(before, big.getHeard().size()));
    }

    /**
     * Test the sounds of the waves, each once: the dive and its good tick on the same step, the tick of a press too
     * early before the tumble, that rolls until its end, and the board thrown away.
     */
    @Test
    void testPasses()
    {
        try (SoundTrack big = new SoundTrack(PaddleRobot.BIG_DAY, PaddleRobot.BIG_SLOT))
        {
            assertEquals(List.of(SoundName.TICK_GOOD, SoundName.DIVE),
                         paddle(big, Tuning.TIMED_BEST, SurferState.DIVING));
            assertEquals(big.find(SoundName.TICK_GOOD).orElseThrow().step(),
                         big.find(SoundName.DIVE).orElseThrow().step());
            assertEquals(List.of(), paddle(big, 1.0, SurferState.PADDLING));

            assertEquals(List.of(SoundName.TICK_MISS, SoundName.TUMBLE),
                         paddle(big, Tuning.TIMED_BEST / 3.0, SurferState.TUMBLING));
            final Heard tumble = big.find(SoundName.TUMBLE).orElseThrow();
            assertTrue(big.find(SoundName.TICK_MISS).orElseThrow().step() < tumble.step());
            assertTrue(big.getBackend().isLooping(tumble.voice()));
            assertEquals(SoundTuning.SOUND_TUMBLE * SoundTuning.SOUND_MASTER, tumble.gain(), 1.0E-9);
            while (big.getScene().getSurfer().getState() == SurferState.TUMBLING)
            {
                assertTrue(big.getBackend().isPlaying(tumble.voice()));
                big.step(0.0, 1.0);
            }
            // it goes silent in a short time, not at once
            assertTrue(big.getBackend().isFading(tumble.voice()));
            assertEquals(0.0, big.getBackend().getFadeTarget(tumble.voice()));
            big.play(0.0, 1.0, SoundTuning.SOUND_RELEASE_SECONDS + 0.1);
            assertFalse(big.getBackend().isPlaying(tumble.voice()));

            // a wave missed without any press: the tick comes with the tumble
            assertEquals(List.of(SoundName.TICK_MISS, SoundName.TUMBLE), paddle(big, 2.0, SurferState.TUMBLING));
            paddle(big, 2.0, SurferState.PADDLING);

            // exhausted, told by one tick; then no action, so no other one
            big.getScene().getSurfer().getEnergy().spend(EnergyTuning.ENERGY_TANK);
            assertEquals(List.of(SoundName.TICK_MISS, SoundName.TUMBLE), paddle(big, 0.0, SurferState.TUMBLING));
        }
        try (SoundTrack big = new SoundTrack(PaddleRobot.BIG_DAY, PaddleRobot.BIG_SLOT))
        {
            assertEquals(List.of(SoundName.TICK_GOOD,
                                 SoundName.DIVE,
                                 SoundName.TICK_GOOD,
                                 SoundName.DIVE,
                                 SoundName.TICK_GOOD,
                                 SoundName.BOARD_THROWN),
                         paddle(big, Tuning.TIMED_BEST - 0.01, SurferState.BAILING));
        }
    }

    /**
     * Test that the tumble stops while the scene waits, goes on after it and still ends with the tumble.
     */
    @Test
    void testPause()
    {
        try (SoundTrack big = new SoundTrack(PaddleRobot.BIG_DAY, PaddleRobot.BIG_SLOT))
        {
            big.getScene().pause();
            paddle(big, 2.0, SurferState.TUMBLING);
            final Heard sea = big.find(SoundName.SEA).orElseThrow();
            final Heard tumble = big.find(SoundName.TUMBLE).orElseThrow();
            big.step(0.0, 0.0);
            assertTrue(big.getBackend().isPlaying(tumble.voice()));
            big.getScene().pause();
            big.getScene().pause();
            assertFalse(big.getBackend().isPlaying(tumble.voice()));
            assertTrue(big.getBackend().isPlaying(sea.voice()));

            final int before = big.getHeard().size();
            big.step(0.0, 0.0);
            final Heard again = big.getHeard()
                                   .subList(before, big.getHeard().size())
                                   .stream()
                                   .filter(sound -> sound.name() == SoundName.TUMBLE)
                                   .findFirst()
                                   .orElseThrow();
            assertTrue(big.getBackend().isPlaying(again.voice()));
            while (big.getScene().getSurfer().getState() == SurferState.TUMBLING)
            {
                big.step(0.0, 0.0);
            }
            big.play(0.0, 0.0, SoundTuning.SOUND_RELEASE_SECONDS + 0.1);
            assertFalse(big.getBackend().isPlaying(again.voice()));
        }
    }

    /**
     * Test two strokes for each cycle of the paddle, none when floating, and a board again at the next entry only.
     */
    @Test
    void testStrokes()
    {
        // enter between two waves: none meets the player that floats
        play(0.0, 0.0, 6.0);
        goUntil(SurferState.PADDLING);
        final List<Heard> strokes = play(0.0, 1.0, 5.0 * 2.0 * SoundTuning.SOUND_STROKE_SECONDS + 0.1);
        assertEquals(10, strokes.size());
        assertBeats(strokes, EnumSet.of(SoundName.PADDLE_1, SoundName.PADDLE_2), SoundTuning.SOUND_STROKE_SECONDS);

        assertEquals(List.of(), play(0.0, 0.0, 3.0));
        assertSame(SurferState.FLOATING, track.getScene().getSurfer().getState());

        final List<Heard> back = play(0.0, -1.0, 12.0);
        assertSame(SurferState.WALKING, track.getScene().getSurfer().getState());
        assertTrue(back.stream().noneMatch(sound -> sound.name() == SoundName.BOARD));
        goUntil(SurferState.PADDLING);
        assertEquals(2L, track.getHeard().stream().filter(sound -> sound.name() == SoundName.BOARD).count());
    }
}
