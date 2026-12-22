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
package com.b3dgs.swellwindow.desktop;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicReference;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.platform.awt.AwtPlatform;
import com.b3dgs.lionengine.render.FrameSource;
import com.b3dgs.lionengine.render.awt.AwtRenderBackend;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.runtime.GameLoop;
import com.b3dgs.swellwindow.Controls;
import com.b3dgs.swellwindow.Flow;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.Screens;
import com.b3dgs.swellwindow.Strings;
import com.b3dgs.swellwindow.Tuning;

/**
 * Take a picture of each of the {@link Screens} in the desktop window, for people to look at:
 * <code>-DscreensCapture=folder</code>.
 */
final class ScreensCaptureTest
{
    /** Property that enables the captures, the folder to write in. */
    private static final String PROPERTY = "screensCapture";
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;

    /**
     * A picture to take.
     * 
     * @param name The name of the file, without its extension.
     * @param language The language.
     * @param keys The keys to press from the menu.
     */
    private record Shot(String name, String language, int... keys)
    {
        /**
         * Create a picture taken some keys after another.
         * 
         * @param newName The name of the file, without its extension.
         * @param more The keys to press after those of this picture.
         * @return The picture.
         */
        private Shot then(String newName, int... more)
        {
            final int[] all = Arrays.copyOf(keys, keys.length + more.length);
            System.arraycopy(more, 0, all, keys.length, more.length);
            return new Shot(newName, language, all);
        }
    }

    /**
     * Get the pictures to take.
     * 
     * @return The pictures.
     */
    private static Queue<Shot> createShots()
    {
        final Shot english = new Shot("menu-en", "en");
        final Shot french = new Shot("menu-fr", "fr");
        final Shot german = new Shot("menu-de", "de");
        final int[] toDays =
        {
            Key.DOWN, Key.DOWN, Key.DOWN, Key.DOWN
        };
        final Shot calendar = english.then("calendar-en", Key.ENTER);
        final Shot days = calendar.then("calendar-days-en", toDays);
        final Shot character = calendar.then("character-en", Key.UP, Key.LEFT, Key.ENTER);
        return new ArrayDeque<>(List.of(english,
                                        calendar,
                                        french.then("calendar-fr", Key.ENTER),
                                        german.then("calendar-de", Key.ENTER),
                                        days.then("calendar-forecast-en",
                                                  Key.RIGHT,
                                                  Key.RIGHT,
                                                  Key.RIGHT,
                                                  Key.RIGHT,
                                                  Key.RIGHT),
                                        days.then("calendar-refused-en",
                                                  Key.DOWN,
                                                  Key.RIGHT,
                                                  Key.RIGHT,
                                                  Key.ENTER,
                                                  Key.ENTER),
                                        character,
                                        character.then("equipment-en", Key.RIGHT, Key.RIGHT, Key.ENTER),
                                        french.then("equipment-fr",
                                                    Key.ENTER,
                                                    Key.UP,
                                                    Key.RIGHT,
                                                    Key.RIGHT,
                                                    Key.ENTER,
                                                    Key.DOWN,
                                                    Key.LEFT,
                                                    Key.ENTER)));
    }

    /**
     * Take a picture.
     * 
     * @param shot The picture.
     * @param renderer The renderer of the window.
     * @param folder The folder to write in.
     */
    private static void take(Shot shot, AwtRenderBackend renderer, Path folder)
    {
        final Resources resources = Game.createResources();
        final InputState input = Controls.create(resources);
        try (Screens screens = new Screens(resources,
                                           renderer.getTextureStore(),
                                           Strings.load(resources, shot.language()),
                                           input,
                                           new Flow()))
        {
            for (final int key : shot.keys())
            {
                input.press(key);
                input.advance();
                screens.update(STEP);
                input.release(key);
                input.advance();
                screens.update(STEP);
            }
            renderer.present(screens.render());
            final int[] pixels = new int[Tuning.VIEW_WIDTH * Tuning.VIEW_HEIGHT];
            renderer.capture(FrameSource.LOGICAL, pixels);
            final BufferedImage image = new BufferedImage(Tuning.VIEW_WIDTH,
                                                          Tuning.VIEW_HEIGHT,
                                                          BufferedImage.TYPE_INT_RGB);
            image.setRGB(0, 0, Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, pixels, 0, Tuning.VIEW_WIDTH);
            assertTrue(ImageIO.write(image, "png", folder.resolve(shot.name() + ".png").toFile()));
        }
        catch (final IOException exception)
        {
            throw new UncheckedIOException(exception);
        }
    }

    /**
     * Take the pictures, one per frame of the window.
     * 
     * @throws IOException If the folder cannot be created.
     */
    @Test
    @EnabledIfSystemProperty(named = PROPERTY, matches = ".+")
    void testCaptures() throws IOException
    {
        final Path folder = Files.createDirectories(Path.of(System.getProperty(PROPERTY)));
        final Queue<Shot> shots = createShots();
        final AwtPlatform platform = new AwtPlatform(Tuning.VIEW_WIDTH,
                                                     Tuning.VIEW_HEIGHT,
                                                     Game.display(),
                                                     new Log().getSink());
        final AwtRenderBackend renderer = new AwtRenderBackend(platform);
        platform.attach(renderer);
        final AtomicReference<GameLoop> loop = new AtomicReference<>();
        final AtomicReference<Throwable> error = new AtomicReference<>();
        loop.set(new GameLoop(Game.loop(Game.RATE), new Log(platform.getLogSink()), step ->
        {
            // the screens are updated by the script of each picture
        }, (alpha, delta) ->
        {
            try
            {
                take(shots.remove(), renderer, folder);
            }
            catch (final RuntimeException exception)
            {
                error.set(exception);
                shots.clear();
            }
            if (shots.isEmpty())
            {
                loop.get().stop();
            }
        }));
        platform.start(loop.get(), loop.get().getInbox());
        assertNull(error.get());
    }
}
