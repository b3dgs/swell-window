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

import com.b3dgs.lionengine.audio.FakeAudioBackend;
import com.b3dgs.lionengine.composition.GameLaunch;
import com.b3dgs.lionengine.composition.LaunchOptions;
import com.b3dgs.lionengine.input.DeviceEvents;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.lionengine.input.PointerConversion;
import com.b3dgs.lionengine.resources.MemoryProvider;
import com.b3dgs.lionengine.resources.SaveStore;
import com.b3dgs.lionengine.runtime.ControllableClock;
import com.b3dgs.lionengine.runtime.GameLoop;
import com.b3dgs.lionengine.runtime.Scene;
import com.b3dgs.lionengine.testsupport.HeadlessPlatform;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * Starts the whole game as a launcher does, without a window, and plays it: a frame for each step.
 */
final class GameRobot implements AutoCloseable
{
    /** The options of the game. */
    private static final LaunchOptions OPTIONS = Game.createOptions();
    /** The places of the button of the quick session in the menu, then of the one that goes surfing. */
    private static final double[][] QUICK =
    {
        {
            Tuning.VIEW_WIDTH / 2.0, 458.0
        },
        {
            1090.0, 648.0
        }
    };

    /** The platform. */
    final HeadlessPlatform platform = new HeadlessPlatform(OPTIONS.size().width(),
                                                           OPTIONS.size().height(),
                                                           OPTIONS.display(),
                                                           OPTIONS.log().getSink());
    /** The renderer. */
    final RecordingBackend backend = new RecordingBackend();
    /** The time. */
    private final ControllableClock clock = new ControllableClock();
    /** The launch. */
    final GameLaunch launch = new GameLaunch(OPTIONS, platform, backend, clock);
    /** The device of the player, its pointers in the pixels of the frame. */
    final DeviceEvents device = new DeviceEvents(launch.getInbox(), new Frame());
    /** The sounds. */
    final FakeAudioBackend speakers = new FakeAudioBackend(launch.getInbox());

    /**
     * Create a game that is not started, with a device, a sound device and a storage of its own.
     */
    GameRobot()
    {
        this(new MemoryProvider());
    }

    /**
     * Create a game that is not started, with a device and a sound device.
     * 
     * @param storage The storage.
     */
    GameRobot(MemoryProvider storage)
    {
        super();
        backend.keepLastFrames(1);
        launch.setDevice(device);
        launch.setAudioBackend(speakers);
        launch.openStorage((name, log, readLimit) -> new SaveStore(storage, readLimit));
    }

    /**
     * Start the game, until its first frame.
     */
    void start()
    {
        launch.start(Game::create);
        platform.iterate();
    }

    /**
     * Run steps.
     * 
     * @param steps The number of steps.
     */
    void run(int steps)
    {
        for (int step = 0; step < steps; step++)
        {
            clock.advance(OPTIONS.loop().stepNanos());
            platform.iterate();
        }
    }

    /**
     * Press and release keys, or buttons, one after the other.
     * 
     * @param codes The keys.
     */
    void press(int... codes)
    {
        for (final int code : codes)
        {
            device.press(code);
            run(1);
            device.release(code);
            run(1);
        }
    }

    /**
     * Start the quick session as it is set, from the menu.
     */
    void startQuick()
    {
        for (final double[] place : QUICK)
        {
            device.move(0, place[0], place[1]);
            press(PointerButton.LEFT);
        }
        run(Game.RATE);
    }

    /**
     * Get the loop.
     * 
     * @return The loop.
     */
    GameLoop getLoop()
    {
        return launch.getContext().getWiring().getLoop();
    }

    /**
     * Get what is shown.
     * 
     * @return The scene, <code>null</code> once the game is closed.
     */
    Scene getScene()
    {
        return launch.getContext().getWiring().getScenes().getActive();
    }

    @Override
    public void close()
    {
        launch.close();
    }

    /**
     * The window, as large as the frame.
     */
    private static final class Frame implements PointerConversion
    {
        /**
         * Create the window.
         */
        Frame()
        {
            super();
        }

        @Override
        public boolean contains(double deviceX, double deviceY)
        {
            return true;
        }

        @Override
        public double toLogicalX(double deviceX)
        {
            return deviceX;
        }

        @Override
        public double toLogicalY(double deviceY)
        {
            return deviceY;
        }
    }
}
