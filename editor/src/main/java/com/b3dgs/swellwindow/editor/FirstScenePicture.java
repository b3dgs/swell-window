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
package com.b3dgs.swellwindow.editor;

import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.RenderBackend;
import com.b3dgs.swellwindow.play.Play;

/**
 * The picture of a run: the game drawn in a frame, filled again each time, and presented.
 */
final class FirstScenePicture
{
    /** The renderer. */
    private final RenderBackend backend;
    /** The frame. */
    private final CommandBuffer frame = Play.createFrame();

    /**
     * Create the picture.
     * 
     * @param backend The renderer.
     */
    FirstScenePicture(RenderBackend backend)
    {
        super();
        this.backend = backend;
    }

    /**
     * Draw the current state of the game.
     * 
     * @param play The game.
     */
    void draw(Play play)
    {
        frame.clear();
        play.render(frame, 1.0);
        backend.present(frame);
    }
}
