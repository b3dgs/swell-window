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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.audio.Audio;
import com.b3dgs.lionengine.audio.FakeAudioBackend;
import com.b3dgs.lionengine.input.ActionFrame;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.SceneFrame;
import com.b3dgs.swellwindow.scene.SoundObserver;
import com.b3dgs.swellwindow.sound.SoundTrack.Heard;

/**
 * Test {@link SoundScene} and {@link SoundObserver}.
 */
final class SoundSceneTest
{
    /** The moves of a script: alongshore, toward the ocean, and their time in seconds. */
    private static final double[][] MOVES =
    {
        {0.0, 0.0, 2.0}, {1.0, 0.0, 3.0}, {0.2, 1.0, 6.0}, {0.0, 0.0, 10.0}, {0.0, -1.0, 9.0}, {0.0, 0.0, 15.0}
    };

    /**
     * Play the script.
     * 
     * @return What was heard.
     */
    private static List<Heard> play()
    {
        try (SoundTrack track = new SoundTrack())
        {
            for (final double[] move : MOVES)
            {
                track.play(move[0], move[1], move[2]);
            }
            return List.copyOf(track.getHeard());
        }
    }

    /**
     * Play the script, and draw it.
     * 
     * @param sounds The sounds.
     * @return The state and the frame of each second.
     */
    private static List<List<Object>> draw(SoundObserver sounds)
    {
        final RecordingBackend backend = new RecordingBackend();
        final InputState input = Controls.create(Game.createResources());
        final ActionFrame actions = new ActionFrame(Controls.ACTIONS);
        final List<List<Object>> states = new ArrayList<>();
        try (FirstScene scene = new FirstScene(Tuning.VIEW_WIDTH,
                                               Tuning.VIEW_HEIGHT,
                                               Game.createResources(),
                                               backend,
                                               input))
        {
            scene.setSounds(sounds);
            for (final double[] move : MOVES)
            {
                actions.setValue(Controls.MOVE_X, move[0]);
                actions.setValue(Controls.MOVE_Y, move[1]);
                for (int step = 0; step < move[2] * Game.RATE; step++)
                {
                    input.advance(actions);
                    scene.update(1.0 / Game.RATE);
                    if (scene.getSteps() % Game.RATE == 0L)
                    {
                        SceneFrame.present(backend, scene);
                        states.add(List.of(scene.getSurfer().getState(),
                                           Double.valueOf(scene.getSurfer().getX()),
                                           Double.valueOf(scene.getSurfer().getY()),
                                           Double.valueOf(scene.getDate()),
                                           backend.getLastFrame().stream().map(SoundSceneTest::toList).toList()));
                    }
                }
            }
        }
        return states;
    }

    /**
     * Get what a command draws.
     * 
     * @param command The command.
     * @return The numbers.
     */
    private static List<Number> toList(RecordedCommand command)
    {
        return List.of(command.getTexture(),
                       command.getSourceX(),
                       command.getSourceY(),
                       command.getSourceWidth(),
                       command.getSourceHeight(),
                       command.getX(),
                       command.getY());
    }

    /**
     * Test the sea: from the first step, without end, louder on the board, then silent once closed.
     */
    @Test
    void testSea()
    {
        final SoundTrack track = new SoundTrack();
        final FakeAudioBackend backend = track.getBackend();
        assertEquals(0, backend.getPlayingCount());

        track.step(0.0, 0.0);
        final Heard sea = track.getHeard().get(0);
        assertSame(SoundName.SEA, sea.name());
        assertEquals(1, sea.step());
        assertEquals(Audio.CENTER_PAN, sea.pan());
        assertTrue(backend.isLooping(sea.voice()));

        track.play(0.0, 0.0, 20.0);
        assertTrue(backend.isPlaying(sea.voice()));
        assertEquals(sea.gain(), backend.getGain(sea.voice()));

        track.play(0.0, 1.0, 6.0);
        assertTrue(track.getScene().getSurfer().getState().isAfloat());
        final double afloat = backend.getGain(sea.voice());
        assertTrue(afloat > sea.gain());
        assertTrue(afloat <= SoundTuning.SOUND_SEA * SoundTuning.SOUND_MASTER);
        assertEquals(1L, track.getHeard().stream().filter(sound -> sound.name() == SoundName.SEA).count());

        track.close();
        assertEquals(0, backend.getPlayingCount());
        assertFalse(backend.isClosed());
        assertTrue(track.getSounds().getBank().get(SoundName.SEA).isReleased());
    }

    /**
     * Test the volume of the sea with the waves, within its bounds.
     */
    @Test
    void testSeaGain()
    {
        assertEquals(SoundTuning.SOUND_SEA * SoundTuning.SOUND_SEA_CALM * SoundTuning.SOUND_SEA_ASHORE,
                     SoundScene.getSeaGain(0.0, false),
                     1.0E-9);
        assertTrue(SoundScene.getSeaGain(1.0, false) > SoundScene.getSeaGain(0.0, false));
        assertTrue(SoundScene.getSeaGain(1.0, true) > SoundScene.getSeaGain(1.0, false));
        assertEquals(SoundTuning.SOUND_SEA, SoundScene.getSeaGain(SoundTuning.SOUND_SEA_HEIGHT, true), 1.0E-9);
        assertEquals(SoundTuning.SOUND_SEA, SoundScene.getSeaGain(9.0, true), 1.0E-9);
    }

    /**
     * Test that the same script is heard the same twice, without the sounds of the paddle-out.
     */
    @Test
    void testReplay()
    {
        final List<Heard> heard = play();
        assertEquals(heard, play());
        assertTrue(heard.stream().anyMatch(Heard::isWave));
        assertTrue(heard.stream().anyMatch(Heard::isSwash));
        assertTrue(heard.stream().noneMatch(sound -> sound.name().ordinal() >= SoundName.DIVE.ordinal()));
    }

    /**
     * Test that the scene plays and shows the same without sounds.
     */
    @Test
    void testSilent()
    {
        try (SoundTrack track = new SoundTrack())
        {
            assertEquals(draw(SoundObserver.NONE), draw(track.getSounds()));
            assertFalse(track.getBackend().getPlayed().isEmpty());
        }
    }
}
