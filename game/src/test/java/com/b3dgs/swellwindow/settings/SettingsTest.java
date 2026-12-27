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
package com.b3dgs.swellwindow.settings;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.LogLevel;
import com.b3dgs.lionengine.resources.MemoryProvider;
import com.b3dgs.lionengine.resources.ResourceException;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.ResourceProvider;
import com.b3dgs.lionengine.resources.SaveStore;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.common.TimingAid;

/**
 * Test {@link Settings}.
 */
final class SettingsTest
{
    /** Units that are none of the default ones. */
    private static final Units OTHER = new Units(WindUnit.BEAUFORT, HeightUnit.FEET, TemperatureUnit.FAHRENHEIT);

    /** What the settings told. */
    private final List<String> told = new ArrayList<>();
    /** Where they tell it. */
    private final Log log = new Log((level, message, error) -> told.add(message.toString()));

    /**
     * Create the test, told of what the storage refuses only.
     */
    SettingsTest()
    {
        super();
        log.setLevel(LogLevel.WARNING);
    }

    /**
     * A storage that refuses what it is asked while it is closed.
     */
    private static final class Refusing implements ResourceProvider
    {
        /** <code>true</code> to refuse. */
        private boolean closed = true;
        /** What it holds. */
        private final MemoryProvider memory = new MemoryProvider();

        @Override
        public boolean has(ResourceKey key)
        {
            return closed || memory.has(key);
        }

        @Override
        public InputStream open(ResourceKey key)
        {
            if (closed)
            {
                throw new ResourceException(key, ResourceException.Reason.INACCESSIBLE, null);
            }
            return memory.open(key);
        }

        @Override
        public boolean isWritable()
        {
            return true;
        }

        @Override
        public OutputStream openWrite(ResourceKey key)
        {
            if (closed)
            {
                throw new ResourceException(key, ResourceException.Reason.INACCESSIBLE, null);
            }
            return memory.openWrite(key);
        }
    }

    /**
     * Create a storage that holds a file.
     * 
     * @param content The content of the file.
     * @return The storage.
     */
    private static MemoryProvider store(String content)
    {
        final MemoryProvider storage = new MemoryProvider();
        try (OutputStream output = storage.openWrite(Settings.KEY))
        {
            output.write(content.getBytes(StandardCharsets.UTF_8));
        }
        catch (final IOException exception)
        {
            throw new UncheckedIOException(exception);
        }
        return storage;
    }

    /**
     * Test the settings without storage.
     */
    @Test
    void testMemory()
    {
        final Settings settings = new Settings();
        assertEquals(Units.DEFAULT, settings.getUnits());
        settings.setUnits(OTHER);
        settings.save();
        assertEquals(OTHER, settings.getUnits());
    }

    /**
     * Test that the settings are the same in the next run, whatever they are.
     */
    @Test
    void testKept()
    {
        final MemoryProvider storage = new MemoryProvider();
        for (final WindUnit wind : WindUnit.values())
        {
            for (final HeightUnit height : HeightUnit.values())
            {
                for (final TemperatureUnit temperature : TemperatureUnit.values())
                {
                    final Units units = new Units(wind, height, temperature);
                    final Settings settings = Settings.open(new SaveStore(storage), log);
                    settings.setUnits(units);
                    settings.save();
                    assertEquals(units, Settings.open(new SaveStore(storage), log).getUnits());
                }
            }
        }
        assertEquals(List.of(), told);
    }

    /**
     * Test that the view of the ride is the same in the next run, whatever the units, and that a file from before it
     * gives the one from above with its units.
     */
    @Test
    void testRideView()
    {
        final MemoryProvider storage = new MemoryProvider();
        assertEquals(FrontOption.ABOVE, new Settings().getRideView());
        for (final FrontOption view : List.of(FrontOption.FRONT, FrontOption.ABOVE, FrontOption.FRONT))
        {
            final Settings settings = Settings.open(new SaveStore(storage), log);
            settings.setUnits(OTHER);
            settings.setRideView(view);
            settings.save();
            final Settings next = Settings.open(new SaveStore(storage), log);
            assertEquals(view, next.getRideView());
            assertEquals(OTHER, next.getUnits());
        }
        final MemoryProvider old = store("{\"format\":\"game.settings\",\"version\":1,\"wind\":\"beaufort\","
                                         + "\"height\":\"feet\",\"temperature\":\"fahrenheit\"}");
        final Settings settings = Settings.open(new SaveStore(old), log);
        assertEquals(FrontOption.ABOVE, settings.getRideView());
        assertEquals(OTHER, settings.getUnits());
        assertEquals(List.of(), told);
    }

    /**
     * Test that the difficulty is the same in the next run, and that a file from before it gives the arcade one with
     * its own choices.
     */
    @Test
    void testDifficulty()
    {
        final MemoryProvider storage = new MemoryProvider();
        assertEquals(Difficulty.ARCADE, new Settings().getDifficulty());
        for (final Difficulty difficulty : List.of(Difficulty.REAL, Difficulty.ARCADE, Difficulty.REAL))
        {
            final Settings settings = Settings.open(new SaveStore(storage), log);
            settings.setRideView(FrontOption.FRONT);
            settings.setDifficulty(difficulty);
            settings.save();
            final Settings next = Settings.open(new SaveStore(storage), log);
            assertEquals(difficulty, next.getDifficulty());
            assertEquals(FrontOption.FRONT, next.getRideView());
        }
        final MemoryProvider old = store("{\"format\":\"game.settings\",\"version\":2,\"wind\":\"beaufort\","
                                         + "\"height\":\"feet\",\"temperature\":\"fahrenheit\","
                                         + "\"ride-view\":\"front\"}");
        final Settings settings = Settings.open(new SaveStore(old), log);
        assertEquals(Difficulty.ARCADE, settings.getDifficulty());
        assertEquals(FrontOption.FRONT, settings.getRideView());
        assertEquals(OTHER, settings.getUnits());
        assertEquals(List.of(), told);
    }

    /**
     * Test that a file of the version 3, the first with the difficulty, gives all of its choices, whatever the newest
     * version is.
     */
    @Test
    void testVersion3()
    {
        final MemoryProvider old = store("{\"format\":\"game.settings\",\"version\":3,\"wind\":\"beaufort\","
                                         + "\"height\":\"feet\",\"temperature\":\"fahrenheit\","
                                         + "\"ride-view\":\"front\",\"difficulty\":\"real\"}");
        final Settings settings = Settings.open(new SaveStore(old), log);
        assertEquals(Difficulty.REAL, settings.getDifficulty());
        assertEquals(FrontOption.FRONT, settings.getRideView());
        assertEquals(OTHER, settings.getUnits());
        assertEquals(List.of(), told);
    }

    /**
     * Test that the aids, the volume and the language are the same in the next run, and that a file of the version 3,
     * from before them, gives their defaults: no aid, the whole volume and the language of the system.
     */
    @Test
    void testAids()
    {
        final MemoryProvider storage = new MemoryProvider();
        for (int rank = 0; rank < Language.values().length; rank++)
        {
            final TimingAid timing = TimingAid.values()[rank % TimingAid.values().length];
            final PaddleOption paddle = PaddleOption.values()[rank % PaddleOption.values().length];
            final SoundVolume volume = SoundVolume.values()[rank % SoundVolume.values().length];
            final Language language = Language.values()[rank];
            final Settings settings = Settings.open(new SaveStore(storage), log);
            settings.setTiming(timing);
            settings.setPaddle(paddle);
            settings.setVolume(volume);
            settings.setLanguage(language);
            settings.save();
            final Settings next = Settings.open(new SaveStore(storage), log);
            assertEquals(timing, next.getTiming());
            assertEquals(paddle, next.getPaddle());
            assertEquals(volume, next.getVolume());
            assertEquals(language, next.getLanguage());
        }
        final MemoryProvider old = store("{\"format\":\"game.settings\",\"version\":3,\"wind\":\"beaufort\","
                                         + "\"height\":\"feet\",\"temperature\":\"fahrenheit\","
                                         + "\"ride-view\":\"front\",\"difficulty\":\"real\"}");
        final Settings settings = Settings.open(new SaveStore(old), log);
        assertEquals(TimingAid.NORMAL, settings.getTiming());
        assertEquals(PaddleOption.TAP, settings.getPaddle());
        assertEquals(SoundVolume.FULL, settings.getVolume());
        assertEquals(Language.SYSTEM, settings.getLanguage());
        assertEquals(OTHER, settings.getUnits());
        assertEquals(List.of(), told);
    }

    /**
     * Test that a file of the version 4, the first with the aids, gives all of its choices.
     */
    @Test
    void testVersion4()
    {
        final MemoryProvider old = store("{\"format\":\"game.settings\",\"version\":4,\"wind\":\"beaufort\","
                                         + "\"height\":\"feet\",\"temperature\":\"fahrenheit\","
                                         + "\"ride-view\":\"front\",\"difficulty\":\"real\","
                                         + "\"timing\":\"automatic\",\"paddle\":\"hold\","
                                         + "\"volume\":\"low\",\"language\":\"pt\"}");
        final Settings settings = Settings.open(new SaveStore(old), log);
        assertEquals(TimingAid.AUTOMATIC, settings.getTiming());
        assertEquals(PaddleOption.HOLD, settings.getPaddle());
        assertEquals(SoundVolume.LOW, settings.getVolume());
        assertEquals(Language.PT, settings.getLanguage());
        assertEquals(Difficulty.REAL, settings.getDifficulty());
        assertEquals(List.of(), told);
    }

    /**
     * Test that nothing is written without a change.
     */
    @Test
    void testUnchanged()
    {
        final MemoryProvider storage = new MemoryProvider();
        final Settings settings = Settings.open(new SaveStore(storage), log);
        settings.save();
        assertFalse(storage.has(Settings.KEY));
        settings.setUnits(OTHER);
        settings.save();
        assertTrue(storage.delete(Settings.KEY));
        settings.save();
        assertFalse(storage.has(Settings.KEY));
    }

    /**
     * Test that a damaged file gives the settings by default and is told once, and that the next choice is kept.
     * 
     * @param content The content of the file.
     */
    @ParameterizedTest
    @ValueSource(strings =
    {
        "", "{", "[]", "{\"format\":\"other\",\"version\":1}",
        "{\"format\":\"game.settings\",\"version\":2,\"wind\":\"knots\",\"height\":\"feet\","
                                                                    + "\"temperature\":\"celsius\"}",
        "{\"format\":\"game.settings\",\"version\":3,\"wind\":\"knots\",\"height\":\"feet\","
                                                                    + "\"temperature\":\"celsius\","
                                                                    + "\"ride-view\":\"front\"}",
        "{\"format\":\"game.settings\",\"version\":4,\"wind\":\"knots\",\"height\":\"feet\","
                                                                    + "\"temperature\":\"celsius\","
                                                                    + "\"ride-view\":\"front\","
                                                                    + "\"difficulty\":\"real\"}",
        "{\"format\":\"game.settings\",\"version\":1,\"wind\":\"knots\",\"height\":\"feet\"}",
        "{\"format\":\"game.settings\",\"version\":1,\"wind\":\"parsecs\",\"height\":\"feet\","
                                                                                 + "\"temperature\":\"celsius\"}"
    })
    void testDamaged(String content)
    {
        final MemoryProvider storage = store(content);
        final Settings settings = Settings.open(new SaveStore(storage), log);
        assertEquals(Units.DEFAULT, settings.getUnits());
        assertEquals(1, told.size());
        settings.setUnits(OTHER);
        settings.save();
        assertEquals(OTHER, Settings.open(new SaveStore(storage), log).getUnits());
        assertEquals(1, told.size());
    }

    /**
     * Test that a storage that cannot be opened leaves the settings in memory.
     * 
     * @param folder A folder for the file that is where the one of the storage should be.
     * @throws IOException If the file cannot be created.
     */
    @Test
    void testNoStorage(@TempDir File folder) throws IOException
    {
        final File file = new File(folder, "file");
        assertTrue(file.createNewFile());
        final Settings settings = Settings.open(SaveStore.openOrOff(file, log), log);
        assertEquals(Units.DEFAULT, settings.getUnits());
        settings.setUnits(OTHER);
        settings.save();
        assertEquals(OTHER, settings.getUnits());
        assertEquals(1, told.size());
    }

    /**
     * Test that a storage that refuses to read and to write never stops the game, and that the write is tried again.
     */
    @Test
    void testRefused()
    {
        final Refusing storage = new Refusing();
        final Settings settings = Settings.open(new SaveStore(storage), log);
        assertEquals(Units.DEFAULT, settings.getUnits());
        assertEquals(1, told.size());
        settings.setUnits(OTHER);
        settings.save();
        assertEquals(OTHER, settings.getUnits());
        assertEquals(2, told.size());
        assertFalse(storage.memory.has(Settings.KEY));
        storage.closed = false;
        settings.save();
        assertTrue(storage.memory.has(Settings.KEY));
    }

    /**
     * Test that the settings tell nothing below the level of the log.
     */
    @Test
    void testLogLevel()
    {
        log.setLevel(LogLevel.ERROR);
        final Settings settings = Settings.open(new SaveStore(new Refusing()), log);
        settings.setUnits(OTHER);
        settings.save();
        assertEquals(List.of(), told);
    }
}
