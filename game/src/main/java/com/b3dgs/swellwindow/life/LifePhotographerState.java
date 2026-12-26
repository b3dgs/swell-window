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
package com.b3dgs.swellwindow.life;

/**
 * What a photographer does.
 */
enum LifePhotographerState
{
    /** Not on the beach. */
    AWAY(""),
    /** On its way to a place. */
    WALKING(""),
    /** Follows the surfers behind its lens. */
    AIMING("aim"),
    /** Takes a picture. */
    SHOOTING("shot"),
    /** The camera has just jumped back. */
    JUMPING("back"),
    /** Looks at the sea over its camera. */
    LOOKING("rest");

    /** The name of its cells, empty when it is not behind its camera. */
    private final String frame;

    /**
     * Create a state.
     * 
     * @param frame The name of its cells, empty when it is not behind its camera.
     */
    LifePhotographerState(String frame)
    {
        this.frame = frame;
    }

    /**
     * Get the name of its cells.
     * 
     * @return The name, empty when it is not behind its camera.
     */
    String getFrame()
    {
        return frame;
    }

    /**
     * Check if the camera is on its tripod.
     * 
     * @return <code>true</code> if so.
     */
    boolean isAtWork()
    {
        return !frame.isEmpty();
    }
}
