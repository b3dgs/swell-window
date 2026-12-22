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

import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.platform.Platform;
import com.b3dgs.lionengine.runtime.Clock;
import com.b3dgs.lionengine.runtime.GameLoop;
import com.b3dgs.lionengine.runtime.SceneManager;

/**
 * The loop of the game: at each step the input first, then the scenes, until the player quits.
 */
final class Session
{
    /** The input of the player. */
    private final InputState input;
    /** The scenes. */
    private final SceneManager scenes;
    /** The loop. */
    private final GameLoop loop;

    /**
     * Create the loop, to start with {@link #start(Platform)}.
     * 
     * @param log The log.
     * @param clock The clock of the loop.
     * @param input The input of the player.
     * @param scenes The scenes.
     */
    Session(Log log, Clock clock, InputState input, SceneManager scenes)
    {
        this.input = input;
        this.scenes = scenes;
        loop = new GameLoop(Game.loop(Game.RATE), clock, log, this::update, scenes);
    }

    /**
     * Run a step. The one that quits is the last one, without the scenes.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    private void update(double stepSeconds)
    {
        input.advance();
        if (input.wasPressed(Controls.QUIT))
        {
            loop.stop();
        }
        else
        {
            scenes.update(stepSeconds);
        }
    }

    /**
     * Get the loop, whose inbox takes the events of the devices.
     * 
     * @return The loop.
     */
    GameLoop getLoop()
    {
        return loop;
    }

    /**
     * Start the loop on the game thread of a platform.
     * 
     * @param platform The platform.
     */
    void start(Platform platform)
    {
        platform.start(loop, loop.getInbox());
    }
}
