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

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.audio.FakeAudioBackend;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.resources.MemoryProvider;
import com.b3dgs.lionengine.resources.SaveStore;
import com.b3dgs.lionengine.runtime.SceneManager;
import com.b3dgs.lionengine.testsupport.HeadlessPlatform;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.settings.HeightUnit;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.TemperatureUnit;
import com.b3dgs.swellwindow.settings.Units;
import com.b3dgs.swellwindow.settings.WindUnit;
import com.b3dgs.swellwindow.sound.SoundOutput;

/**
 * Test that {@link Game} keeps the settings from a run to the next, over one storage.
 */
final class GameSettingsTest
{
    /** Lines of the options before the one of the wind. */
    private static final int WIND = 6;
    /** The storage, the same for all the runs of a test. */
    private final MemoryProvider storage = new MemoryProvider();

    /**
     * A run of the game, on its options.
     */
    private static final class Run implements AutoCloseable
    {
        /** The platform. */
        private final HeadlessPlatform platform = new HeadlessPlatform(Tuning.VIEW_WIDTH,
                                                                       Tuning.VIEW_HEIGHT,
                                                                       Game.display(),
                                                                       new Log().getSink());
        /** The input of the player. */
        private final AtomicReference<InputState> player = new AtomicReference<>();
        /** The scenes. */
        private final SceneManager scenes;

        /**
         * Start the game and go to its options.
         * 
         * @param storage The storage.
         */
        Run(MemoryProvider storage)
        {
            super();
            scenes = Game.start(platform,
                                new RecordingBackend(),
                                new Log(),
                                (inbox, input) -> player.set(input),
                                new SoundOutput(FakeAudioBackend::new),
                                new SaveStore(storage),
                                () -> storage);
            platform.iterate();
            open();
        }

        /**
         * Go from the menu to the line of the wind in the options, under those that are no unit.
         */
        private void open()
        {
            press(Key.DOWN, Key.DOWN, Key.ENTER);
            for (int line = 0; line < WIND; line++)
            {
                press(Key.DOWN);
            }
        }

        /**
         * Press and release keys, one after the other.
         * 
         * @param keys The keys.
         */
        private void press(int... keys)
        {
            for (final int key : keys)
            {
                player.get().press(key);
                step();
                player.get().release(key);
                step();
            }
        }

        /**
         * Run a step.
         */
        private void step()
        {
            player.get().advance();
            scenes.update(1.0 / Game.RATE);
        }

        @Override
        public void close()
        {
            scenes.clear();
        }
    }

    /**
     * Read the units of the storage, as the next run does.
     * 
     * @return The units.
     */
    private Units read()
    {
        return Settings.open(new SaveStore(storage), new Log()).getUnits();
    }

    /**
     * Test that a choice is there in the next run, and that nothing is written before the first one.
     */
    @Test
    void testKept()
    {
        try (Run run = new Run(storage))
        {
            run.press(Key.ESCAPE);
            run.open();
            assertEquals(List.of(), storage.list(""));
            run.press(Key.RIGHT, Key.ESCAPE);
        }
        assertEquals(Units.DEFAULT.with(WindUnit.KILOMETERS), read());
        try (Run run = new Run(storage))
        {
            run.press(Key.RIGHT, Key.ESCAPE);
        }
        assertEquals(Units.DEFAULT.with(WindUnit.BEAUFORT), read());
    }

    /**
     * Test that a choice is kept as soon as it is made: the system may end the application on the options without
     * telling it.
     */
    @Test
    void testEnded()
    {
        try (Run run = new Run(storage))
        {
            run.press(Key.DOWN, Key.RIGHT);
            assertEquals(Units.DEFAULT.with(HeightUnit.FEET), read());
            run.press(Key.DOWN, Key.LEFT);
            assertEquals(Units.DEFAULT.with(HeightUnit.FEET).with(TemperatureUnit.FAHRENHEIT), read());
        }
    }
}
