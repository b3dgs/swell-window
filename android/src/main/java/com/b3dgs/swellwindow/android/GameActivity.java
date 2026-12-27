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

import android.app.Activity;
import android.media.AudioManager;
import android.os.Bundle;

import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.audio.android.AndroidAudioBackend;
import com.b3dgs.lionengine.composition.BackgroundAudioPause;
import com.b3dgs.lionengine.input.android.AndroidInput;
import com.b3dgs.lionengine.platform.android.AndroidLogSink;
import com.b3dgs.lionengine.platform.android.AndroidPlatform;
import com.b3dgs.lionengine.render.opengl.GlRenderBackend;
import com.b3dgs.lionengine.resources.SaveStore;
import com.b3dgs.lionengine.resources.android.ApplicationStorage;
import com.b3dgs.lionengine.runtime.SceneManager;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sound.SoundOutput;

/**
 * Android launcher. The platform installs the GL view, scales the logical frame of the game in it and observes the
 * activity lifecycle events. The touches, the keys and the first gamepad play; Back goes back, and closes the game from
 * its menu. The sounds stop while the application is in the background. The settings and the saved game are in the
 * files folder of the application.
 */
public final class GameActivity extends Activity
{
    /** The scenes of the game. */
    private SceneManager scenes;
    /** The sounds of the game. */
    private SoundOutput sound;

    /**
     * Create the activity.
     */
    public GameActivity()
    {
        super();
    }

    @Override
    protected void onCreate(Bundle state)
    {
        super.onCreate(state);
        setVolumeControlStream(AudioManager.STREAM_MUSIC);

        final Log log = new Log(new AndroidLogSink());
        final AndroidPlatform platform = new AndroidPlatform(this,
                                                             Tuning.VIEW_WIDTH,
                                                             Tuning.VIEW_HEIGHT,
                                                             Game.display(),
                                                             log.getSink());
        sound = new SoundOutput(inbox -> new AndroidAudioBackend(this, inbox),
                                audio -> BackgroundAudioPause.attach(platform, audio));
        scenes = Game.start(platform, new GlRenderBackend(platform, Game.createResources()), log, (inbox, input) ->
        {
            final AndroidInput devices = new AndroidInput(platform, inbox);
            devices.attach(input);
            devices.getGamepad(0).attach(input);
        }, sound, SaveStore.openOrOff(getFilesDir(), log), () -> ApplicationStorage.forFilesFolder(this));
    }

    @Override
    protected void onDestroy()
    {
        super.onDestroy();
        // the platform has stopped the loop
        scenes.clear();
        sound.close();
    }
}
