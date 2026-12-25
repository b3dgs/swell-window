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

/**
 * What listens to the scene: told after each update step, it reads the scene and never changes it.
 */
@FunctionalInterface
public interface SoundObserver extends AutoCloseable
{
    /** Nobody: the scene is silent. */
    SoundObserver NONE = (stepSeconds, scene) ->
    {
        // Nothing to play.
    };

    /**
     * Follow the scene for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param scene The scene, to read only.
     */
    void update(double stepSeconds, FirstScene scene);

    /**
     * Stop what lasts as long as the player moves: the scene waits, until the next step.
     */
    default void pause()
    {
        // Nothing to stop.
    }

    /**
     * Stop listening.
     */
    @Override
    default void close()
    {
        // Nothing to release.
    }
}
