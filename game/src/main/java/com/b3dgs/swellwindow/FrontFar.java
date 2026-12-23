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

import com.b3dgs.lionengine.render.CommandBuffer;

/**
 * What is between the wave of a ride seen from the front and the horizon behind it: the fog and the hazes of the slot.
 */
@FunctionalInterface
interface FrontFar
{
    /** Nothing: a clear air. */
    FrontFar NONE = (commands, horizon) ->
    {
        // nothing hides the horizon
    };

    /**
     * Draw it over the sky and the sea, before the wave is drawn.
     * 
     * @param commands The frame to fill, its viewport the one of the picture.
     * @param horizon The row of the horizon, in pixels of the picture.
     */
    void render(CommandBuffer commands, int horizon);
}
