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
import com.b3dgs.swellwindow.Play;
import com.b3dgs.swellwindow.Strings;
import com.b3dgs.swellwindow.Tuning;

/**
 * Take a picture of each screen of the {@link Play} in the desktop window, for people to look at:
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
        final Queue<Shot> shots = new ArrayDeque<>(getUnits(english, french, german));
        shots.addAll(List.of(english,
                             french,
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
        return shots;
    }

    /**
     * Get the pictures of the options and of what they change.
     * 
     * @param english The menu in English.
     * @param french The menu in French.
     * @param german The menu in German.
     * @return The pictures.
     */
    private static List<Shot> getUnits(Shot english, Shot french, Shot german)
    {
        final int[] toOptions =
        {
            Key.DOWN, Key.DOWN, Key.ENTER
        };
        final int[] toForceAndFeet =
        {
            Key.LEFT, Key.DOWN, Key.RIGHT
        };
        final int[] toCalendar =
        {
            Key.ESCAPE, Key.ENTER
        };
        final Shot options = english.then("options-en", toOptions);
        final Shot forces = options.then("options-bft-ft-en", toForceAndFeet);
        final Shot frenchForces = french.then("options-fr", toOptions).then("options-fr", toForceAndFeet);
        final Shot kilometers = options.then("options-kmh-en", Key.RIGHT);
        final Shot germanForces = german.then("options-de", toOptions).then("options-de", toForceAndFeet);
        final Shot tide = english.then("calendar-en", Key.ENTER, Key.DOWN, Key.DOWN, Key.DOWN, Key.DOWN)
                                 .then("calendar-tide",
                                       Key.RIGHT,
                                       Key.RIGHT,
                                       Key.RIGHT,
                                       Key.RIGHT,
                                       Key.RIGHT,
                                       Key.RIGHT,
                                       Key.RIGHT,
                                       Key.RIGHT,
                                       Key.RIGHT);
        return List.of(english.then("menu-options", Key.DOWN, Key.DOWN),
                       options,
                       forces,
                       frenchForces,
                       germanForces,
                       kilometers.then("calendar-kmh-m", toCalendar),
                       forces.then("calendar-bft-ft", toCalendar),
                       frenchForces.then("calendar-bft-ft-fr", toCalendar),
                       germanForces.then("calendar-bft-ft-de", toCalendar),
                       forces.then("character-ft", toCalendar).then("character-ft", Key.UP, Key.LEFT, Key.ENTER),
                       tide);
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
        try (Play play = new Play(resources,
                                  renderer.getTextureStore(),
                                  Strings.load(resources, shot.language()),
                                  input,
                                  new Flow()))
        {
            for (final int key : shot.keys())
            {
                input.press(key);
                input.advance();
                play.update(STEP);
                input.release(key);
                input.advance();
                play.update(STEP);
            }
            renderer.present(play.render(1.0));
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
