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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.audio.FakeAudioBackend;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.lionengine.platform.DisplayRequest;
import com.b3dgs.lionengine.platform.HardwareKeyboard;
import com.b3dgs.lionengine.platform.PlatformEvent;
import com.b3dgs.lionengine.platform.ScreenMode;
import com.b3dgs.lionengine.platform.SystemCursor;
import com.b3dgs.lionengine.platform.WindowAppearance;
import com.b3dgs.lionengine.platform.WindowIcon;
import com.b3dgs.lionengine.resources.MemoryProvider;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.resources.SaveStore;
import com.b3dgs.lionengine.runtime.GameLoop;
import com.b3dgs.lionengine.runtime.LoopConfig;
import com.b3dgs.lionengine.runtime.SceneManager;
import com.b3dgs.lionengine.testsupport.HeadlessPlatform;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.air.AirFilter;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.input.TouchButton;
import com.b3dgs.swellwindow.light.LightFilter;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.sound.SoundOutput;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenPlaces;
import com.b3dgs.swellwindow.wind.WindFilter;

/**
 * Test {@link Game}.
 */
final class GameTest
{
    /** Rate of a game that updates less often than the template. */
    private static final int SLOW_RATE = 50;
    /** Simulated duration of a run, in seconds. */
    private static final double RUN_SECONDS = 2.0;
    /** Simulated duration of a frame, in nanoseconds: 100 frames per second. */
    private static final long FRAME_NANOS = 10_000_000L;
    /** Size of the emblem on the window, in pixels. */
    private static final int EMBLEM = 64;
    /** Precision of a simulated time, in seconds. */
    private static final double PRECISION = 1.0E-9;

    /**
     * A window that records what the game shows on it.
     */
    private static final class Window implements WindowAppearance
    {
        /** The title. */
        private String title;
        /** The icon. */
        private WindowIcon icon;

        @Override
        public void setTitle(String name)
        {
            title = name;
        }

        @Override
        public String getTitle()
        {
            return title;
        }

        @Override
        public void setIcon(WindowIcon image)
        {
            icon = image;
        }

        @Override
        public WindowIcon getIcon()
        {
            return icon;
        }
    }

    /**
     * Run the first scene in a game loop on a simulated clock.
     * 
     * @param rate The update rate.
     * @return The scene after {@link #RUN_SECONDS} of simulated frames.
     */
    private static FirstScene run(int rate)
    {
        final long[] nanos =
        {
            0L
        };
        final FirstScene scene = new FirstScene(1,
                                                1,
                                                Game.createResources(),
                                                new RecordingBackend(),
                                                Controls.create(Game.createResources()));
        final GameLoop loop = new GameLoop(Game.loop(rate), () -> nanos[0], new Log(), scene::update, (a, d) ->
        {
            // Nothing drawn without a renderer.
        });
        loop.iterate();
        final long end = Math.round(RUN_SECONDS * 1.0E9);
        while (nanos[0] < end)
        {
            nanos[0] += FRAME_NANOS;
            loop.iterate();
        }
        return scene;
    }

    /**
     * Assert that the logic runs every whole step of the simulated time, each of the step of the rate.
     * 
     * @param rate The update rate.
     */
    private static void assertRate(int rate)
    {
        final LoopConfig config = Game.loop(rate);
        final FirstScene scene = run(rate);

        assertEquals(Math.round(RUN_SECONDS * 1.0E9) / config.stepNanos(), scene.getSteps());
        assertEquals(scene.getSteps() * config.stepSeconds(), scene.getTime(), PRECISION);
    }

    /**
     * Test the constructor.
     * 
     * @throws ReflectiveOperationException If the constructor is not found.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        final Constructor<Game> constructor = Game.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        final InvocationTargetException exception = assertThrows(InvocationTargetException.class,
                                                                 constructor::newInstance);
        assertInstanceOf(UnsupportedOperationException.class, exception.getCause());
    }

    /**
     * Test that the video mode and the window size are left to the display.
     */
    @Test
    void testDisplay()
    {
        final DisplayRequest request = Game.display();

        assertEquals(ScreenMode.FULL_WINDOW, request.screenMode());
        assertNull(request.displayMode());
        assertNull(request.windowSize());
        assertTrue(request.filters().isEmpty());
    }

    /**
     * Test that the loop of the game updates at {@link Game#RATE} with the engine defaults otherwise.
     */
    @Test
    void testLoop()
    {
        final LoopConfig config = Game.loop(Game.RATE);

        assertEquals(Game.RATE, config.updateRate());
        assertEquals(LoopConfig.DEFAULT.lagCapSeconds(), config.lagCapSeconds());
        assertEquals(LoopConfig.DEFAULT.inboxCapacity(), config.inboxCapacity());
        assertEquals(LoopConfig.DEFAULT.maxFrameRate(), config.maxFrameRate());
    }

    /**
     * Test that the logic runs at {@link Game#RATE} steps per simulated second.
     */
    @Test
    void testLogicAtGameRate()
    {
        assertRate(Game.RATE);
    }

    /**
     * Test that the logic follows another rate: the same simulated time in fewer, longer steps.
     */
    @Test
    void testLogicAtFifty()
    {
        assertRate(SLOW_RATE);
        assertEquals(Math.round(RUN_SECONDS * SLOW_RATE), run(SLOW_RATE).getSteps());
    }

    /**
     * Test that the game started on a platform presents its menu over the beach in the logical frame, and releases all
     * once cleared.
     */
    @Test
    void testStart()
    {
        final HeadlessPlatform platform = new HeadlessPlatform(Tuning.VIEW_WIDTH,
                                                               Tuning.VIEW_HEIGHT,
                                                               Game.display(),
                                                               new Log().getSink());
        final RecordingBackend backend = new RecordingBackend();
        final AtomicReference<FakeAudioBackend> speakers = new AtomicReference<>();
        final SoundOutput sound = new SoundOutput(inbox ->
        {
            speakers.set(new FakeAudioBackend(inbox));
            return speakers.get();
        });

        final AtomicReference<InputState> keys = new AtomicReference<>();
        final SceneManager scenes = Game.start(platform, backend, new Log(), (inbox, input) ->
        {
            keys.set(input);
        }, sound, new SaveStore(new MemoryProvider()), MemoryProvider::new);
        platform.iterate();
        platform.iterate();
        platform.iterate();

        assertNotNull(scenes.getActive());
        assertFalse(backend.getLastFrame().isEmpty());
        final int texture = backend.getLastFrame().get(0).getTexture();
        assertTrue(backend.isAlive(texture));
        assertTrue(speakers.get().getPlayingCount() > 0);
        // the interface is heard over the beach
        final int played = speakers.get().getPlayed().size();
        press(keys.get(), scenes, Key.DOWN);
        assertEquals(played + 1, speakers.get().getPlayed().size());
        scenes.clear();
        assertEquals(0, speakers.get().getPlayingCount());
        sound.close();
        assertTrue(speakers.get().isClosed());
        assertFalse(backend.isAlive(texture));
    }

    /**
     * Test that the window has the name and the emblem of the game.
     */
    @Test
    void testWindow()
    {
        final HeadlessPlatform platform = new HeadlessPlatform(Tuning.VIEW_WIDTH,
                                                               Tuning.VIEW_HEIGHT,
                                                               Game.display(),
                                                               new Log().getSink());
        final Window window = new Window();
        platform.setCapability(WindowAppearance.class, window);
        final SoundOutput sound = new SoundOutput(FakeAudioBackend::new);

        final SceneManager scenes = Game.start(platform, new RecordingBackend(), new Log(), (inbox, input) ->
        {
            // No device.
        }, sound, new SaveStore(new MemoryProvider()), MemoryProvider::new);

        assertEquals("Swell Window", window.getTitle());
        final WindowIcon icon = window.getIcon();
        assertEquals(EMBLEM, icon.getWidth());
        assertEquals(EMBLEM, icon.getHeight());
        // clear in its corners, with the red of the board, the white of the wave and the sand of the border
        final int[] pixels = icon.getPixels();
        assertEquals(0, pixels[0]);
        assertEquals(0, pixels[pixels.length - 1]);
        assertEquals(0xFFEC5C46, pixels[30 * EMBLEM + 7]);
        assertEquals(0xFFFAFDFC, pixels[8 * EMBLEM + 42]);
        assertEquals(0xFFE9D2A0, pixels[30 * EMBLEM + 60]);
        scenes.clear();
        sound.close();
    }

    /**
     * The pointer of a system, that remembers if it is shown.
     */
    private static final class Pointer implements SystemCursor
    {
        /** If it is shown. */
        private boolean shown = true;

        @Override
        public void setVisible(boolean visible)
        {
            shown = visible;
        }

        @Override
        public boolean isVisible()
        {
            return shown;
        }
    }

    /**
     * Test the pointer of the mouse: shown on the menu, hidden while a session plays, shown again in its pause,
     * hidden when it goes on, and shown on the menu after it and once the game is left.
     */
    @Test
    void testPointer()
    {
        final HeadlessPlatform platform = new HeadlessPlatform(Tuning.VIEW_WIDTH,
                                                               Tuning.VIEW_HEIGHT,
                                                               Game.display(),
                                                               new Log().getSink());
        final Pointer pointer = new Pointer();
        platform.setCapability(SystemCursor.class, pointer);
        final SoundOutput sound = new SoundOutput(FakeAudioBackend::new);
        final AtomicReference<InputState> keys = new AtomicReference<>();
        final SceneManager scenes = Game.start(platform, new RecordingBackend(), new Log(), (inbox, input) ->
        {
            keys.set(input);
        }, sound, new SaveStore(new MemoryProvider()), MemoryProvider::new);
        platform.iterate();
        final InputState input = keys.get();
        run(input, scenes, 1);
        assertTrue(pointer.isVisible());

        startQuick(input, scenes);
        assertFalse(pointer.isVisible());

        // the pause and its answers: go on, then end
        press(input, scenes, Key.ESCAPE);
        assertTrue(pointer.isVisible());
        press(input, scenes, Key.ESCAPE);
        assertFalse(pointer.isVisible());
        press(input, scenes, Key.ESCAPE);
        press(input, scenes, Key.DOWN);
        press(input, scenes, Key.DOWN);
        press(input, scenes, Key.DOWN);
        press(input, scenes, Key.DOWN);
        press(input, scenes, Key.ENTER);
        run(input, scenes, Game.RATE);
        assertTrue(pointer.isVisible());
        // the sum-up of the session: all of it, then the menu
        press(input, scenes, Key.ENTER);
        press(input, scenes, Key.ENTER);
        assertTrue(pointer.isVisible());

        startQuick(input, scenes);
        assertFalse(pointer.isVisible());
        scenes.clear();
        assertTrue(pointer.isVisible());
        sound.close();
    }

    /**
     * Press and release a key.
     * 
     * @param input The input.
     * @param scenes The scenes.
     * @param key The key.
     */
    private static void press(InputState input, SceneManager scenes, int key)
    {
        input.press(key);
        run(input, scenes, 1);
        input.release(key);
        run(input, scenes, 1);
    }

    /**
     * Test that a player with a touch screen and no keyboard gets the buttons once in the water, led there by a finger,
     * and loses them when a keyboard is plugged in.
     */
    @Test
    void testStartTouch()
    {
        final HeadlessPlatform platform = new HeadlessPlatform(Tuning.VIEW_WIDTH,
                                                               Tuning.VIEW_HEIGHT,
                                                               Game.display(),
                                                               new Log().getSink());
        final AtomicBoolean attached = new AtomicBoolean();
        final HardwareKeyboard keyboard = attached::get;
        platform.setCapability(HardwareKeyboard.class, keyboard);
        final RecordingBackend backend = new RecordingBackend();
        final SoundOutput sound = new SoundOutput(FakeAudioBackend::new);
        final AtomicReference<InputState> fingers = new AtomicReference<>();
        final SceneManager scenes = Game.start(platform, backend, new Log(), (inbox, input) ->
        {
            fingers.set(input);
        }, sound, new SaveStore(new MemoryProvider()), MemoryProvider::new);
        platform.iterate();
        assertFalse(isPressable(backend));
        final InputState finger = fingers.get();
        // then the ocean
        startQuick(finger, scenes);
        finger.setPointer(0, Tuning.VIEW_WIDTH / 2.0, 0.0, true);
        finger.press(PointerButton.LEFT);
        run(finger, scenes, 5 * Game.RATE);
        platform.iterate();
        assertTrue(isPressable(backend));

        attached.set(true);
        scenes.update(1.0 / Game.RATE);
        platform.iterate();
        assertFalse(isPressable(backend));
        scenes.clear();
        sound.close();
    }

    /**
     * Run steps of the scenes.
     * 
     * @param input The input.
     * @param scenes The scenes.
     * @param steps The number of steps.
     */
    private static void run(InputState input, SceneManager scenes, int steps)
    {
        for (int step = 0; step < steps; step++)
        {
            input.advance();
            scenes.update(1.0 / Game.RATE);
        }
    }

    /**
     * Check if the buttons of the touch screen are in the last frame.
     * 
     * @param backend The renderer.
     * @return <code>true</code> if something of the interface is drawn at their place, over the one of the conditions
     *         that are there without them.
     */
    private static boolean isPressable(RecordingBackend backend)
    {
        final ScreenArea area = TouchButton.PADDLE.getArea();
        return backend.getLastFrame()
                      .stream()
                      .filter(command -> command.getLayer() > 0 && command.getY() < ScreenPlaces.CONDITIONS.y())
                      .anyMatch(command -> area.contains(command.getX(), command.getY()));
    }

    /**
     * Test that the game starts without a sound device.
     */
    @Test
    void testNoSoundDevice()
    {
        final HeadlessPlatform platform = new HeadlessPlatform(Tuning.VIEW_WIDTH,
                                                               Tuning.VIEW_HEIGHT,
                                                               Game.display(),
                                                               new Log().getSink());
        final RecordingBackend backend = new RecordingBackend();

        final SceneManager scenes = Game.start(platform, backend, new Log(), (inbox, input) ->
        {
            // No device.
        }, new SoundOutput(inbox ->
        {
            throw new IllegalStateException("No line");
        }), new SaveStore(new MemoryProvider()), MemoryProvider::new);
        platform.iterate();
        platform.iterate();
        platform.iterate();

        assertNotNull(scenes.getActive());
        assertFalse(backend.getLastFrame().isEmpty());
        scenes.clear();
    }

    /**
     * Test that the game starts and draws on a renderer whose driver refuses the shaders of its effects: none of them
     * is asked for.
     */
    @Test
    void testRefusedShaders()
    {
        final HeadlessPlatform platform = new HeadlessPlatform(Tuning.VIEW_WIDTH,
                                                               Tuning.VIEW_HEIGHT,
                                                               Game.display(),
                                                               new Log().getSink());
        final RecordingBackend backend = new RecordingBackend();

        final SceneManager scenes = Game.start(platform, backend, new Log(), (inbox, input) ->
        {
            // No device.
        }, new SoundOutput(FakeAudioBackend::new), new SaveStore(new MemoryProvider()), MemoryProvider::new);
        backend.refuse(WindFilter.FILTER);
        backend.refuse(LightFilter.FILTER);
        backend.refuse(AirFilter.FILTER);
        platform.iterate();
        platform.iterate();
        platform.iterate();

        assertNotNull(scenes.getActive());
        assertFalse(backend.getLastFrame().isEmpty());
        assertTrue(backend.getStages(backend.getFrameCount() - 1).isEmpty());
        scenes.clear();
    }

    /**
     * Test that the devices are asked once, on the inbox of the loop, and that the player leaves the game from its menu:
     * nothing is updated any more.
     */
    @Test
    void testQuit()
    {
        final HeadlessPlatform platform = new HeadlessPlatform(Tuning.VIEW_WIDTH,
                                                               Tuning.VIEW_HEIGHT,
                                                               Game.display(),
                                                               new Log().getSink());
        final RecordingBackend backend = new RecordingBackend();
        final AtomicReference<InputState> player = new AtomicReference<>();
        final SceneManager scenes = Game.start(platform, backend, new Log(), (inbox, input) ->
        {
            assertNull(player.get());
            assertTrue(inbox.post(() -> input.press(Key.F)));
            player.set(input);
        }, new SoundOutput(FakeAudioBackend::new), new SaveStore(new MemoryProvider()), MemoryProvider::new);
        platform.iterate();
        scenes.update(1.0 / Game.RATE);
        assertNotNull(scenes.getActive());
        scenes.clear();
        assertNull(scenes.getActive());
    }

    /**
     * Test that a game that cannot be created is left without another error.
     */
    @Test
    void testFailedEnter()
    {
        final Resources resources = Game.createResources();
        final Stage stage = new Stage(new RecordingBackend(),
                                      Controls.create(resources),
                                      new SoundOutput(FakeAudioBackend::new),
                                      Strings.load(resources, Strings.REFERENCE),
                                      new Settings(),
                                      null,
                                      () -> false);
        final SceneManager scenes = stage.open();

        final NullPointerException failure = assertThrows(NullPointerException.class,
                                                          () -> scenes.update(1.0 / Game.RATE));
        assertEquals(0, failure.getSuppressed().length);
        assertNull(scenes.getActive());
    }

    /**
     * Test that the loop goes on whatever the player presses until what is shown says that it leaves the game, after
     * the step that says so.
     */
    @Test
    void testSession()
    {
        final long[] nanos =
        {
            0L
        };
        final InputState input = Controls.create(Game.createResources());
        final AtomicBoolean quit = new AtomicBoolean();
        final Session session = new Session(new Log(), () -> nanos[0], input, new SceneManager(), quit::get);
        input.press(Key.ESCAPE);
        for (int frame = 0; frame < 10; frame++)
        {
            nanos[0] += FRAME_NANOS * 2L;
            session.getLoop().iterate();
        }
        assertTrue(session.getLoop().isRunning());

        quit.set(true);
        nanos[0] += FRAME_NANOS * 2L;
        session.getLoop().iterate();
        assertFalse(session.getLoop().isRunning());
    }

    /**
     * Test that the game resources are read from the folder of its package.
     */
    @Test
    void testResources()
    {
        assertEquals(Game.class.getPackageName(), Game.RESOURCES.replace('/', '.'));
        assertTrue(Game.createResources().exists(Strings.key(Strings.REFERENCE)));
    }

    /**
     * Start the quick session as it is set: its button in the menu, then the one that goes surfing.
     * 
     * @param input The input of the player.
     * @param scenes The scenes.
     */
    private static void startQuick(InputState input, SceneManager scenes)
    {
        for (final double[] place : new double[][] {{Tuning.VIEW_WIDTH / 2.0, 458.0}, {1090.0, 648.0}})
        {
            input.setPointer(0, place[0], place[1], true);
            input.press(PointerButton.LEFT);
            run(input, scenes, 1);
            input.release(PointerButton.LEFT);
            run(input, scenes, 1);
        }
        run(input, scenes, Game.RATE);
    }

    /**
     * Test that a session waits as soon as the window loses the focus or the application goes to the background, once,
     * until the player goes on; and that the menu does not care.
     */
    @Test
    void testAttention()
    {
        for (final PlatformEvent.Kind kind : new PlatformEvent.Kind[]
        {
            PlatformEvent.Kind.FOCUS_LOST, PlatformEvent.Kind.BACKGROUND
        })
        {
            final HeadlessPlatform platform = new HeadlessPlatform(Tuning.VIEW_WIDTH,
                                                                   Tuning.VIEW_HEIGHT,
                                                                   Game.display(),
                                                                   new Log().getSink());
            final Pointer pointer = new Pointer();
            platform.setCapability(SystemCursor.class, pointer);
            final SoundOutput sound = new SoundOutput(FakeAudioBackend::new);
            final AtomicReference<InputState> keys = new AtomicReference<>();
            final SceneManager scenes = Game.start(platform, new RecordingBackend(), new Log(), (inbox, input) ->
            {
                keys.set(input);
            }, sound, new SaveStore(new MemoryProvider()), MemoryProvider::new);
            platform.iterate();
            final InputState input = keys.get();
            run(input, scenes, 1);
            lose(platform, kind);

            startQuick(input, scenes);
            assertFalse(pointer.isVisible());
            lose(platform, kind);
            run(input, scenes, 1);
            assertTrue(pointer.isVisible(), kind + " does not pause");
            lose(platform, kind);
            run(input, scenes, 1);
            press(input, scenes, Key.ESCAPE);
            assertFalse(pointer.isVisible(), kind + " cannot go on");
            scenes.clear();
            sound.close();
        }
    }

    /**
     * Take the attention of the player away for a frame, then give it back.
     * 
     * @param platform The platform.
     * @param kind What happens.
     */
    private static void lose(HeadlessPlatform platform, PlatformEvent.Kind kind)
    {
        platform.post(kind);
        platform.iterate();
        platform.post(kind == PlatformEvent.Kind.FOCUS_LOST ? PlatformEvent.Kind.FOCUS_GAINED
                                                            : PlatformEvent.Kind.FOREGROUND);
        platform.iterate();
    }
}
