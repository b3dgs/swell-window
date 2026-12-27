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
package com.b3dgs.swellwindow.android;

import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.composition.GameContext;
import com.b3dgs.lionengine.composition.LaunchOptions;
import com.b3dgs.lionengine.platform.android.AndroidLogSink;
import com.b3dgs.lionengine.runtime.Scene;
import com.b3dgs.swellwindow.Game;

/**
 * Android launcher. The engine installs the GL view, scales the logical frame of the game in it and observes the
 * activity lifecycle events. The touches, the keys and the gamepads play; Back goes back, and closes the game from
 * its menu. The sounds stop while the application is in the background. The settings and the saved game are in the
 * files folder of the application.
 */
public final class GameActivity extends com.b3dgs.lionengine.launcher.android.GameActivity
{
    /**
     * Create the activity.
     */
    public GameActivity()
    {
        super();
    }

    @Override
    protected LaunchOptions createOptions()
    {
        return Game.createOptions().withLog(new Log(new AndroidLogSink()));
    }

    @Override
    public Scene create(GameContext context)
    {
        return Game.create(context);
    }
}
