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

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.audio.FakeAudioBackend;
import com.b3dgs.lionengine.audio.SilentAudioBackend;
import com.b3dgs.lionengine.composition.GameContext;
import com.b3dgs.lionengine.composition.LaunchOptions;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.lionengine.platform.DisplayRequest;
import com.b3dgs.lionengine.platform.HardwareKeyboard;
import com.b3dgs.lionengine.platform.PlatformEvent;
import com.b3dgs.lionengine.platform.ScreenMode;
import com.b3dgs.lionengine.platform.SystemCursor;
import com.b3dgs.lionengine.platform.WindowIcon;
import com.b3dgs.lionengine.resources.Resources;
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
import com.b3dgs.swellwindow.save.SaveSlot;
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
    /** The sample rate of the music, in Hz. */
    private static final int MUSIC_RATE = 44_100;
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
     * Test that the game launched presents its menu over the beach in the logical frame, and releases all once closed.
     */
    @Test
    void testStart()
    {
        final GameRobot robot = new GameRobot();
        robot.start();
        robot.run(2);

        assertNotNull(robot.getScene());
        final RecordingBackend backend = robot.backend;
        assertFalse(backend.getLastFrame().isEmpty());
        final int texture = backend.getLastFrame().get(0).getTexture();
        assertTrue(backend.isAlive(texture));
        final FakeAudioBackend speakers = robot.speakers;
        assertTrue(speakers.getPlayingCount() > 0);
        // the interface is heard over the beach
        final int played = speakers.getPlayed().size();
        robot.press(Key.DOWN);
        assertEquals(played + 1, speakers.getPlayed().size());
        robot.close();
        assertEquals(0, speakers.getPlayingCount());
        assertFalse(backend.isAlive(texture));
        assertNull(robot.getScene());
    }

    /**
     * Test the options: the name and the emblem of the game on its window, no gamepad on desktop, and a storage that
     * takes a long game.
     */
    @Test
    void testOptions()
    {
        final LaunchOptions options = Game.createOptions();
        assertEquals("Swell Window", options.title());
        assertEquals(Game.display(), options.display());
        assertEquals(Game.loop(Game.RATE), options.loop());
        assertFalse(options.gamepads());
        assertEquals("swell-window", options.storage());
        assertEquals(SaveSlot.READ_LIMIT, options.readLimit());

        final WindowIcon icon = options.icon();
        assertEquals(EMBLEM, icon.getWidth());
        assertEquals(EMBLEM, icon.getHeight());
        // clear in its corners, with the red of the board, the white of the wave and the sand of the border
        final int[] pixels = icon.getPixels();
        assertEquals(0, pixels[0]);
        assertEquals(0, pixels[pixels.length - 1]);
        assertEquals(0xFFEC5C46, pixels[30 * EMBLEM + 7]);
        assertEquals(0xFFFAFDFC, pixels[8 * EMBLEM + 42]);
        assertEquals(0xFFE9D2A0, pixels[30 * EMBLEM + 60]);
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
        final GameRobot robot = new GameRobot();
        final Pointer pointer = new Pointer();
        robot.platform.setCapability(SystemCursor.class, pointer);
        robot.start();
        robot.run(1);
        assertTrue(pointer.isVisible());

        robot.startQuick();
        assertFalse(pointer.isVisible());

        // the pause and its answers: go on, then end
        robot.press(Key.ESCAPE);
        assertTrue(pointer.isVisible());
        robot.press(Key.ESCAPE);
        assertFalse(pointer.isVisible());
        robot.press(Key.ESCAPE, Key.DOWN, Key.DOWN, Key.DOWN, Key.DOWN, Key.ENTER);
        robot.run(Game.RATE);
        assertTrue(pointer.isVisible());
        // the sum-up of the session: all of it, then the menu
        robot.press(Key.ENTER, Key.ENTER);
        assertTrue(pointer.isVisible());

        robot.startQuick();
        assertFalse(pointer.isVisible());
        robot.close();
        assertTrue(pointer.isVisible());
    }

    /**
     * Test the music: heard on the menu over the beach, faded when a session starts, silent in it and in its pause,
     * back from its beginning on the sum-up and the menu, and released with the game.
     */
    @Test
    void testMusic()
    {
        final GameRobot robot = new GameRobot();
        final FakeAudioBackend speakers = robot.speakers;
        robot.start();
        robot.run(1);
        assertEquals(1, speakers.getStreamVoices().size());
        final int menu = speakers.getStreamVoices().get(0).intValue();
        final double gain = speakers.getGain(menu);
        assertTrue(gain > 0.0);
        assertFalse(speakers.isFading(menu));
        // the sounds of the beach are there with it
        assertTrue(speakers.getPlayingCount() > 1);

        // the picture goes dark: the music fades, then only the place is heard
        robot.startQuick();
        speakers.advance(MUSIC_RATE);
        robot.run(1);
        assertTrue(speakers.getStreamVoices().isEmpty());
        assertTrue(speakers.getPlayingCount() > 0);
        robot.press(Key.ESCAPE);
        robot.run(Game.RATE);
        assertTrue(speakers.getStreamVoices().isEmpty());

        // the end of the session: its sum-up has the music, the menu after it too, without a new start
        robot.press(Key.DOWN, Key.DOWN, Key.DOWN, Key.DOWN, Key.ENTER);
        robot.run(Game.RATE);
        assertEquals(1, speakers.getStreamVoices().size());
        final int after = speakers.getStreamVoices().get(0).intValue();
        assertEquals(gain, speakers.getGain(after), 1.0E-9);
        assertEquals(2, speakers.getStreams().size());
        robot.press(Key.ENTER, Key.ENTER);
        robot.run(Game.RATE);
        assertEquals(2, speakers.getStreams().size());
        assertEquals(1, speakers.getStreamVoices().size());

        robot.close();
        assertEquals(0, speakers.getPlayingCount());
    }

    /**
     * Test that a player with a touch screen and no keyboard gets the buttons once in the water, led there by a finger,
     * and loses them when a keyboard is plugged in.
     */
    @Test
    void testStartTouch()
    {
        try (GameRobot robot = new GameRobot())
        {
            final AtomicBoolean attached = new AtomicBoolean();
            final HardwareKeyboard keyboard = attached::get;
            robot.platform.setCapability(HardwareKeyboard.class, keyboard);
            robot.start();
            assertFalse(isPressable(robot.backend));
            // then the ocean
            robot.startQuick();
            robot.device.move(0, Tuning.VIEW_WIDTH / 2.0, Tuning.VIEW_HEIGHT / 2.0);
            robot.device.press(PointerButton.LEFT);
            robot.run(1);
            robot.device.move(0, Tuning.VIEW_WIDTH / 2.0, 0.0);
            robot.run(5 * Game.RATE);
            assertTrue(isPressable(robot.backend));

            attached.set(true);
            robot.run(1);
            assertFalse(isPressable(robot.backend));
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
        try (GameRobot robot = new GameRobot())
        {
            robot.launch.setAudioBackend(new SilentAudioBackend());
            robot.start();
            robot.run(2);
            robot.press(Key.DOWN);

            assertNotNull(robot.getScene());
            assertFalse(robot.backend.getLastFrame().isEmpty());
        }
    }

    /**
     * Test that the game starts and draws on a renderer whose driver refuses the shaders of its effects: none of them
     * is asked for.
     */
    @Test
    void testRefusedShaders()
    {
        try (GameRobot robot = new GameRobot())
        {
            final RecordingBackend backend = robot.backend;
            backend.refuse(WindFilter.FILTER);
            backend.refuse(LightFilter.FILTER);
            backend.refuse(AirFilter.FILTER);
            robot.start();
            robot.run(2);

            assertNotNull(robot.getScene());
            assertFalse(backend.getLastFrame().isEmpty());
            assertTrue(backend.getStages(backend.getFrameCount() - 1).isEmpty());
        }
    }

    /**
     * Test that the game goes on whatever the player presses, in a session too, until the player leaves it from its
     * menu.
     */
    @Test
    void testQuit()
    {
        try (GameRobot robot = new GameRobot())
        {
            robot.start();
            robot.startQuick();
            robot.press(Key.ESCAPE, Key.ESCAPE);
            assertTrue(robot.getLoop().isRunning());
        }
        try (GameRobot robot = new GameRobot())
        {
            robot.start();
            robot.press(Key.DOWN);
            assertTrue(robot.getLoop().isRunning());
            robot.device.press(Key.ESCAPE);
            robot.run(1);
            assertFalse(robot.getLoop().isRunning());
        }
    }

    /**
     * Test that a game that cannot be created is left without another error.
     */
    @Test
    void testFailedEnter()
    {
        final Resources resources = Game.createResources();
        final GameContext context = new GameRobot().launch.getContext();
        final Stage stage = new Stage(context,
                                      resources,
                                      Controls.create(resources),
                                      new SoundOutput(context.getAudio()),
                                      Strings.load(resources, Strings.REFERENCE),
                                      new Settings(),
                                      null,
                                      () -> false);
        final SceneManager scenes = new SceneManager();
        scenes.switchTo(stage);

        final NullPointerException failure = assertThrows(NullPointerException.class,
                                                          () -> scenes.update(1.0 / Game.RATE));
        assertEquals(0, failure.getSuppressed().length);
        assertNull(scenes.getActive());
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
            final GameRobot robot = new GameRobot();
            final Pointer pointer = new Pointer();
            robot.platform.setCapability(SystemCursor.class, pointer);
            robot.start();
            robot.run(1);
            lose(robot.platform, kind);

            robot.startQuick();
            assertFalse(pointer.isVisible());
            lose(robot.platform, kind);
            // the first frame after the background runs no step: the time spent there is not played
            robot.run(2);
            assertTrue(pointer.isVisible(), kind + " does not pause");
            lose(robot.platform, kind);
            robot.run(2);
            robot.press(Key.ESCAPE);
            assertFalse(pointer.isVisible(), kind + " cannot go on");
            robot.close();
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
