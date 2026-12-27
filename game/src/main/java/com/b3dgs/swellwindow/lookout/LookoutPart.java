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
package com.b3dgs.swellwindow.lookout;

import com.b3dgs.lionengine.resources.ResourceKey;

/**
 * An image of the lookout, whose layout {@code generate-lookout.py} tells.
 */
enum LookoutPart
{
    /** The sky, clear then in the rain, and the glow of a low sun. */
    SKY("sky"),
    /** The clouds. */
    CLOUDS("clouds"),
    /** The waters and the sands. */
    GROUND("ground"),
    /** The ripples. */
    WATER("water"),
    /** The sun on the water. */
    GLITTER("glitter"),
    /** The waves. */
    WAVES("waves"),
    /** The foam the waves leave. */
    FOAM("foam"),
    /** The foam on the sand and the edge of the water. */
    EDGE("edge");

    /** The key of the image. */
    private final ResourceKey key;

    /**
     * Create a part.
     * 
     * @param name The name of its file.
     */
    LookoutPart(String name)
    {
        key = new ResourceKey("lookout/" + name + ".png");
    }

    /**
     * Get the key of the image.
     * 
     * @return The key.
     */
    ResourceKey getKey()
    {
        return key;
    }
}
