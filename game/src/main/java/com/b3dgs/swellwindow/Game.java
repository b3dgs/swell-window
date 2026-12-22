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

import java.util.Collections;
import java.util.Locale;
import java.util.function.BiConsumer;

import com.b3dgs.lionengine.Inbox;
import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.StringTable;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.platform.DisplayRequest;
import com.b3dgs.lionengine.platform.HardwareKeyboard;
import com.b3dgs.lionengine.platform.Platform;
import com.b3dgs.lionengine.platform.ScreenMode;
import com.b3dgs.lionengine.platform.WindowAppearance;
import com.b3dgs.lionengine.render.RenderBackend;
import com.b3dgs.lionengine.render.ScalingPolicy;
import com.b3dgs.lionengine.resources.ClassPathProvider;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.runtime.LoopConfig;
import com.b3dgs.lionengine.runtime.SceneManager;

/**
 * Shared game logic. Each launcher owns its window and renderer.
 */
public final class Game
{
    /** Update rate: the fixed steps of the game state per second, the one place that sets it. */
    public static final int RATE = 60;
    /**
     * Folder of the game resources in the class path: the folder of this package, the root the editor registers. Cut
     * from the class name, since {@code Class.getPackageName()} is missing before Android API 31.
     */
    public static final String RESOURCES = Game.class.getName()
                                                     .substring(0, Game.class.getName().lastIndexOf('.'))
                                                     .replace('.', '/');

    /**
     * Create the display request, covering the display without changing its current video mode.
     * 
     * @return The display request.
     */
    public static DisplayRequest display()
    {
        return new DisplayRequest(ScreenMode.FULL_WINDOW, null, null, ScalingPolicy.FIT, Collections.emptyList());
    }

    /**
     * Create the loop configuration of an update rate, the other values being the engine defaults.
     * 
     * @param rate The update steps per second, {@link #RATE} for the game.
     * @return The loop configuration.
     * @throws IllegalArgumentException If the rate is outside the range of {@link LoopConfig}.
     */
    public static LoopConfig loop(int rate)
    {
        return new LoopConfig(rate,
                              LoopConfig.DEFAULT_LAG_CAP_SECONDS,
                              LoopConfig.DEFAULT_TIME_SCALE,
                              LoopConfig.DEFAULT_SNAP_TOLERANCE_SECONDS,
                              LoopConfig.DEFAULT_INBOX_CAPACITY,
                              LoopConfig.DEFAULT.maxFrameRate());
    }

    /**
     * Create the resources of the game, read from the class path under {@link #RESOURCES} on every platform.
     * 
     * @return The resources.
     */
    public static Resources createResources()
    {
        return new Resources(new ClassPathProvider(Game.class.getClassLoader(), RESOURCES));
    }

    /**
     * Start the game on the game thread of the calling platform. The first scene is created on that thread, which owns
     * its images. The game stops when the player quits.
     * 
     * @param platform The platform owning the window.
     * @param renderer The renderer to attach and to present frames with.
     * @param devices Creates the input devices of the platform on the inbox of the loop, and attaches them to the input
     *            of the player. Called once, before the start.
     * @param sound Where the sounds go, opened here, to close once the scenes are cleared.
     * @return The scenes, to clear once the platform has stopped the loop.
     */
    public static SceneManager start(Platform platform,
                                     RenderBackend renderer,
                                     BiConsumer<Inbox, InputState> devices,
                                     SoundOutput sound)
    {
        final Resources resources = createResources();
        final StringTable strings = Strings.load(resources, Locale.getDefault().getLanguage());
        final WindowAppearance window = platform.getCapability(WindowAppearance.class);
        if (window != null)
        {
            window.setTitle(strings.get(Strings.TITLE));
        }
        platform.attach(renderer);
        final InputState input = Controls.create(resources);
        // no such capability where a keyboard is always there
        final HardwareKeyboard keyboard = platform.getCapability(HardwareKeyboard.class);
        final SceneManager scenes = new Stage(platform.getLogicalWidth(),
                                              platform.getLogicalHeight(),
                                              renderer,
                                              input,
                                              sound,
                                              strings,
                                              () -> keyboard != null && !keyboard.isAttached()).open();
        final Session session = open(new Log(platform.getLogSink()), input, scenes, sound);
        devices.accept(session.getLoop().getInbox(), input);
        session.start(platform);
        return scenes;
    }

    /**
     * Create the session of the scenes and open the sound on its loop.
     * 
     * @param log The log of the platform.
     * @param input The input of the player.
     * @param scenes The scenes.
     * @param sound The sound output.
     * @return The session, not started.
     */
    private static Session open(Log log, InputState input, SceneManager scenes, SoundOutput sound)
    {
        final Session session = new Session(log, System::nanoTime, input, scenes);
        sound.open(session.getLoop().getInbox(), log);
        return session;
    }

    /**
     * Private constructor.
     */
    private Game()
    {
        throw new UnsupportedOperationException();
    }
}
