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

import com.b3dgs.lionengine.Log;
import com.b3dgs.lionengine.audio.javasound.JavaSoundBackend;
import com.b3dgs.lionengine.input.awt.AwtInput;
import com.b3dgs.lionengine.platform.awt.AwtPlatform;
import com.b3dgs.lionengine.render.awt.AwtRenderBackend;
import com.b3dgs.lionengine.resources.FileStorageProvider;
import com.b3dgs.lionengine.resources.SaveStore;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sound.SoundOutput;

/**
 * Borderless desktop launcher. The window covers the display at its current mode, the logical frame of the game scaled
 * in it. The keyboard and the mouse play, the default sound device gives the sounds, if there is one. Close with the
 * quit action on the menu, or with the system window shortcut. The settings and the saved game are in the data
 * folder of the user.
 */
public final class Desktop
{
    /** Name of the folder of the game in the data of the user. */
    private static final String ID = "swell-window";
    /** The log of the game, whose sink the platform reports to. */
    private static final Log LOG = new Log();

    /**
     * Main function.
     * 
     * @param args The arguments (none).
     */
    public static void main(String[] args) // CHECKSTYLE IGNORE LINE: TrailingComment|UncommentedMain
    {
        final AwtPlatform platform = new AwtPlatform(Tuning.VIEW_WIDTH,
                                                     Tuning.VIEW_HEIGHT,
                                                     Game.display(),
                                                     LOG.getSink());
        try (SoundOutput sound = new SoundOutput(JavaSoundBackend::new))
        {
            Game.start(platform,
                       new AwtRenderBackend(platform),
                       LOG,
                       (inbox, input) -> new AwtInput(platform, inbox).attach(input),
                       sound,
                       SaveStore.openOrOff(ID, LOG),
                       () -> FileStorageProvider.forUserData(ID))
                .clear();
        }
    }

    /**
     * Private constructor.
     */
    private Desktop()
    {
        throw new UnsupportedOperationException();
    }
}
