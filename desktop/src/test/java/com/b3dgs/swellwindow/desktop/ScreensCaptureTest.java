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
import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.platform.awt.AwtPlatform;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.FrameSource;
import com.b3dgs.lionengine.render.awt.AwtRenderBackend;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.runtime.GameLoop;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.career.CareerCost;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowMove;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.log.LogCount;
import com.b3dgs.swellwindow.log.LogEnd;
import com.b3dgs.swellwindow.log.LogWaves;
import com.b3dgs.swellwindow.play.Play;
import com.b3dgs.swellwindow.settings.Strings;

/**
 * Take a picture of each screen of the {@link Play} in the desktop window, for people to look at:
 * <code>-DscreensCapture=folder</code>.
 */
final class ScreensCaptureTest
{
    /** Property that enables the captures, the folder to write in. */
    private static final String PROPERTY = "screensCapture";
    /** Sessions of the career of the pictures of the log. */
    private static final int LOG_SESSIONS = 14;
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;

    /**
     * A picture to take.
     * 
     * @param name The name of the file, without its extension.
     * @param language The language.
     * @param sessions The sessions in the log of the game in progress, without any game if none.
     * @param keys The keys to press from the menu.
     */
    private record Shot(String name, String language, int sessions, int... keys)
    {
        /**
         * Create the picture of the menu without any game.
         * 
         * @param name The name of the file, without its extension.
         * @param language The language.
         */
        private Shot(String name, String language)
        {
            this(name, language, 0);
        }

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
            return new Shot(newName, language, sessions, all);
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
        // from any slot: the calendar opens on the best one
        final int[] toTabs =
        {
            Key.UP, Key.UP, Key.UP, Key.UP, Key.LEFT, Key.ENTER
        };
        final Shot calendar = english.then("calendar-en", Key.ENTER);
        final Shot days = calendar.then("calendar-days-en", toDays);
        final Shot character = calendar.then("character-en", toTabs);
        final Shot equipment = character.then("equipment-en", Key.RIGHT, Key.RIGHT, Key.ENTER);
        final Queue<Shot> shots = new ArrayDeque<>(getUnits(english, french, german));
        shots.addAll(getLog());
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
                             equipment,
                             equipment.then("inventory-en", Key.UP, Key.RIGHT, Key.ENTER),
                             equipment.then("shop-en", Key.UP, Key.RIGHT, Key.RIGHT, Key.ENTER),
                             french.then("equipment-fr",
                                         Key.ENTER,
                                         Key.UP,
                                         Key.UP,
                                         Key.UP,
                                         Key.UP,
                                         Key.RIGHT,
                                         Key.RIGHT,
                                         Key.ENTER,
                                         Key.DOWN,
                                         Key.LEFT)));
        return shots;
    }

    /**
     * Get the pictures of the log, of a session just done and of the question of a new game.
     * 
     * @return The pictures.
     */
    private static List<Shot> getLog()
    {
        final int[] toLog =
        {
            Key.ENTER,
            Key.UP,
            Key.UP,
            Key.UP,
            Key.UP,
            Key.LEFT,
            Key.LEFT,
            Key.LEFT,
            Key.RIGHT,
            Key.RIGHT,
            Key.RIGHT,
            Key.ENTER
        };
        final int[] toLogDone =
        {
            Key.ENTER, Key.UP, Key.UP, Key.LEFT, Key.LEFT, Key.LEFT, Key.RIGHT, Key.RIGHT, Key.RIGHT, Key.ENTER
        };
        final Shot career = new Shot("menu-saved", "en", LOG_SESSIONS);
        final Shot log = career.then("log-en", toLogDone);
        return List.of(career,
                       new Shot("log-empty", "en").then("log-empty", toLog),
                       log,
                       log.then("log-row", Key.DOWN, Key.DOWN, Key.DOWN),
                       new Shot("log-fr", "fr", LOG_SESSIONS).then("log-fr", toLogDone),
                       new Shot("log-de", "de", LOG_SESSIONS).then("log-de", toLogDone),
                       new Shot("log-few", "en", 2).then("log-few", toLogDone),
                       new Shot("log-first", "en", 1).then("log-first", Key.ENTER),
                       career.then("log-summary", Key.ENTER),
                       career.then("log-confirm", Key.DOWN, Key.ENTER));
    }

    /**
     * Create the flow of a picture, on its menu.
     * 
     * @param sessions The sessions in the log of the game in progress, without any game if none.
     * @return The flow. The last session is the one of its day.
     */
    private static Flow createFlow(int sessions)
    {
        final Flow flow = new Flow();
        if (sessions > 0)
        {
            final RandomSource random = new RandomSource(sessions);
            flow.ask(FlowMove.NEW_GAME);
            for (int session = 0; session < sessions; session++)
            {
                while (flow.refusal(FlowMove.GO_SURFING).isPresent())
                {
                    flow.ask(FlowMove.NEXT_DAY);
                }
                flow.setSlot(Slot.values()[random.nextInt(Slot.values().length)]);
                flow.ask(FlowMove.GO_SURFING);
                final LogCount count = createCount(random, session);
                flow.endSession(new CareerCost(count.seconds() + 60.0, 1.0 - count.energy()), count);
            }
            flow.ask(FlowMove.MENU);
        }
        return flow;
    }

    /**
     * Draw what was counted in a session, a little better from session to session.
     * 
     * @param random The numbers.
     * @param session The rank of the session.
     * @return The count.
     */
    private static LogCount createCount(RandomSource random, int session)
    {
        LogWaves waves = LogWaves.NONE;
        final int rides = random.nextInt(4 + session / 3);
        for (int ride = 0; ride < rides; ride++)
        {
            final double height = 0.7 + 1.5 * random.nextDouble();
            final double length = 15.0 + (30.0 + 5.0 * session) * random.nextDouble();
            waves = new LogWaves(waves.count() + 1,
                                 waves.heights() + height,
                                 Math.max(waves.largest(), height),
                                 Math.max(waves.longest(), length),
                                 Math.max(waves.lasting(), length / 7.0),
                                 7.0,
                                 waves.manoeuvres() + random.nextInt(3));
        }
        return new LogCount(240.0 + 700.0 * random.nextDouble(),
                            waves,
                            random.nextInt(9),
                            random.nextInt(4),
                            0.6 * random.nextDouble(),
                            random.nextInt(3) == 0 ? LogEnd.EXHAUSTED : LogEnd.ASKED);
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
        final int[] toWind =
        {
            Key.DOWN, Key.DOWN, Key.DOWN, Key.DOWN, Key.DOWN, Key.DOWN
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
        final Shot forces = options.then("options-bft-ft-en", toWind).then("options-bft-ft-en", toForceAndFeet);
        final Shot frenchForces = french.then("options-fr", toOptions)
                                        .then("options-fr", toWind)
                                        .then("options-fr", toForceAndFeet);
        final Shot kilometers = options.then("options-kmh-en", toWind).then("options-kmh-en", Key.RIGHT);
        final Shot germanForces = german.then("options-de", toOptions)
                                        .then("options-de", toWind)
                                        .then("options-de", toForceAndFeet);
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
                       forces.then("character-ft", toCalendar).then("character-ft",
                                                                      Key.UP,
                                                                      Key.UP,
                                                                      Key.UP,
                                                                      Key.UP,
                                                                      Key.LEFT,
                                                                      Key.ENTER),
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
                                  createFlow(shot.sessions())))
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
            final CommandBuffer frame = Play.createFrame();
            play.render(frame, 1.0);
            renderer.present(frame);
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
        loop.set(new GameLoop(Game.loop(Game.RATE), new Log(), step ->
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
