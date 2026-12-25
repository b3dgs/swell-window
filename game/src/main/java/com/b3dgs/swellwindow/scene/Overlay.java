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

import java.util.function.Consumer;

import com.b3dgs.lionengine.render.CommandBuffer;

/**
 * What is drawn over the world at the size of the logical frame, whatever the zoom of the view: the interface. It is
 * told after each update step, reads the scene and never changes it. It takes the frame to fill, in the pixels of the
 * logical frame.
 */
@FunctionalInterface
public interface Overlay extends Consumer<CommandBuffer>, AutoCloseable
{
    /** Nothing over the world. */
    Overlay NONE = commands ->
    {
        // Nothing to draw.
    };

    /**
     * Follow the scene for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param scene The scene, to read only.
     */
    default void update(double stepSeconds, FirstScene scene)
    {
        // Nothing to follow.
    }

    /**
     * Write again all that is shown, after a change of the language or of the units.
     */
    default void rewrite()
    {
        // Nothing written.
    }

    /**
     * Release the images.
     */
    @Override
    default void close()
    {
        // Nothing to release.
    }

    /**
     * Draw over the world.
     * 
     * @param commands The frame to fill, in the pixels of the logical frame.
     */
    default void render(CommandBuffer commands)
    {
        accept(commands);
    }
}
