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
package com.b3dgs.swellwindow.scene;

import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.RenderBackend;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * The frame of a scene, as a launcher presents it.
 */
public final class SceneFrame
{
    /** Drawing commands of a frame at first: it takes more when it needs to. */
    private static final int COMMANDS = 1024;

    /**
     * Create an empty frame.
     * 
     * @return The frame.
     */
    public static CommandBuffer create()
    {
        return new CommandBuffer(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, COMMANDS);
    }

    /**
     * Present the current state of a scene.
     * 
     * @param backend The renderer.
     * @param scene The scene.
     */
    public static void present(RenderBackend backend, FirstScene scene)
    {
        final CommandBuffer frame = create();
        scene.render(frame, 1.0);
        backend.present(frame);
    }

    /**
     * Private constructor.
     */
    private SceneFrame()
    {
        throw new UnsupportedOperationException();
    }
}
