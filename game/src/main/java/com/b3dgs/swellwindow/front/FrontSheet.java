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
package com.b3dgs.swellwindow.front;

import java.util.Locale;

import com.b3dgs.lionengine.graphics.AtlasLoader;
import com.b3dgs.lionengine.graphics.ImageAtlas;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;

/**
 * The sheets of the ride seen from the front, but those of the tubes.
 */
public enum FrontSheet
{
    /** The sky, the sea far away and the water in front. */
    WATER,
    /** The faces. */
    FACE,
    /** The lips. */
    LIP,
    /** The white water. */
    FOAM,
    /** The balls of foam, the spray and the trail. */
    SPRAY,
    /** The surfer. */
    SURFER;

    /** The sheets that are mostly empty, packed without their empty borders. */
    private static final ResourceKey ATLAS = new ResourceKey("atlas/front.json");
    /** The start of the paths of the definitions. */
    static final String PATH = "ride/front-";

    /**
     * Load the images of the sheets that are packed, before the first sheet.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     * @return The images, to release after the sheets.
     */
    static ImageAtlas pack(Resources resources, ImageCache images)
    {
        return new AtlasLoader(resources).load(images, ATLAS);
    }

    /**
     * Get the definition of the sheet.
     * 
     * @return Its key.
     */
    public ResourceKey getKey()
    {
        return new ResourceKey(PATH + name().toLowerCase(Locale.ROOT) + ".json");
    }
}
