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
import java.util.function.BooleanSupplier;

import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.StringTable;
import com.b3dgs.lionengine.composition.GameContext;
import com.b3dgs.lionengine.composition.LaunchOptions;
import com.b3dgs.lionengine.composition.WindowIcons;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.platform.DisplayRequest;
import com.b3dgs.lionengine.platform.HardwareKeyboard;
import com.b3dgs.lionengine.platform.Platform;
import com.b3dgs.lionengine.platform.ScreenMode;
import com.b3dgs.lionengine.render.ScalingPolicy;
import com.b3dgs.lionengine.resources.ClassPathProvider;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.resources.SaveStore;
import com.b3dgs.lionengine.runtime.LoopConfig;
import com.b3dgs.lionengine.runtime.Scene;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.save.SaveSlot;
import com.b3dgs.swellwindow.settings.Settings;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.sound.SoundOutput;

/**
 * The game as a launcher takes it, the same on each: its options, and the creation of its scene. The launcher owns the
 * window, the renderer, the devices, the sounds and the storage.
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
    /** Name of the folder of the game in the data of the user, on desktop. */
    private static final String STORAGE = "swell-window";
    /** The icon of the window: the emblem, a window of sand on a big wave, the board planted beside it. */
    private static final ResourceKey EMBLEM = new ResourceKey("identity/emblem-64.png");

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
     * Create the resources of the game, read from the class path under {@link #RESOURCES} on every platform but the
     * web, where they are files beside the page.
     * 
     * @return The resources.
     */
    public static Resources createResources()
    {
        return new Resources(new ClassPathProvider(Game.class.getClassLoader(), RESOURCES));
    }

    /**
     * Load the texts in the language of the system.
     * 
     * @param resources The resources of the game.
     * @return The texts.
     */
    private static StringTable loadStrings(Resources resources)
    {
        return Strings.load(resources, Locale.getDefault().getLanguage());
    }

    /**
     * Create the options of the game with the resources of the class path.
     * 
     * @return The options.
     * @see #createOptions(Resources)
     */
    public static LaunchOptions createOptions()
    {
        return createOptions(createResources());
    }

    /**
     * Create the options of the game, the same for each launcher. No gamepad is opened on desktop: its library makes a
     * recent Java print a warning at the start. The ones of Android are always there.
     * 
     * @param resources The resources of the game.
     * @return The options.
     */
    public static LaunchOptions createOptions(Resources resources)
    {
        return LaunchOptions.of(loadStrings(resources).get(Strings.TITLE), Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT)
                            .withIcon(WindowIcons.load(resources, EMBLEM))
                            .withDisplay(display())
                            .withLoop(loop(RATE))
                            .withGamepads(false)
                            .withStorage(STORAGE, SaveSlot.READ_LIMIT)
                            .withShaders(resources);
    }

    /**
     * Create the game with the resources of the class path. The player has no keyboard where the platform tells so.
     * 
     * @param context What the launcher gives the game.
     * @return The scene of the whole game.
     * @see #create(GameContext, Resources, BooleanSupplier)
     */
    public static Scene create(GameContext context)
    {
        // no such capability where a keyboard is always there
        final HardwareKeyboard keyboard = context.getPlatform().getCapability(HardwareKeyboard.class);
        return create(context, createResources(), () -> keyboard != null && !keyboard.isAttached());
    }

    /**
     * Create the game, on its menu, before the loop of the launcher starts. What it shows is created by the loop, on
     * the thread that owns its images. The loop stops when the player leaves the game from the menu.
     * 
     * @param context What the launcher gives the game.
     * @param resources The resources of the game.
     * @param touch Tells if the player has a touch screen and no keyboard, asked at each step.
     * @return The scene of the whole game.
     */
    public static Scene create(GameContext context, Resources resources, BooleanSupplier touch)
    {
        final InputState input = Controls.create(resources);
        context.addInput(input);
        final Log log = context.getOptions().log();
        final SaveStore store = context.getSaves();
        final Platform platform = context.getPlatform();
        final Stage stage = new Stage(context,
                                      resources,
                                      input,
                                      new SoundOutput(context.getAudio()),
                                      loadStrings(resources),
                                      Settings.open(store, log),
                                      SaveSlot.open(store, log),
                                      touch);
        platform.addFocusListener(stage::attend);
        platform.addLifecycleListener(stage::attend);
        return stage;
    }

    /**
     * Private constructor.
     */
    private Game()
    {
        throw new UnsupportedOperationException();
    }
}
