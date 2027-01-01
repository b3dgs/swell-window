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

import java.util.EnumMap;
import java.util.Map;

import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;

/**
 * The images of the lookout, loaded once somebody looks, one after the other.
 */
final class LookoutPictures implements AutoCloseable
{
    /** The parts. */
    private static final LookoutPart[] ALL_PARTS = LookoutPart.values();
    /** The sheet of the things. */
    private static final ResourceKey THINGS_SHEET = new ResourceKey("lookout/things.json");

    /** The resources of the game. */
    private final Resources resources;
    /** The images of the game. */
    private final ImageCache images;
    /** The images loaded. */
    private final Map<LookoutPart, Image> parts = new EnumMap<>(LookoutPart.class);
    /** The sheets, <code>null</code> until they are loaded. */
    private SheetGroup group;
    /** The things, <code>null</code> until they are loaded. */
    private SpriteSheet things;

    /**
     * Create without any image.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     */
    LookoutPictures(Resources resources, ImageCache images)
    {
        super();
        this.resources = resources;
        this.images = images;
    }

    /**
     * Load the next image, if one is missing.
     */
    void loadNext()
    {
        if (parts.size() < ALL_PARTS.length)
        {
            final LookoutPart part = ALL_PARTS[parts.size()];
            parts.put(part, images.load(part.getKey()));
        }
        else if (things == null)
        {
            group = new SheetGroup(images);
            things = new SheetLoader(resources).load(group, THINGS_SHEET);
        }
    }

    /**
     * Check if all is loaded.
     * 
     * @return <code>true</code> if so.
     */
    boolean isReady()
    {
        return things != null;
    }

    /**
     * Get an image.
     * 
     * @param part Which one, loaded.
     * @return The image.
     */
    Image get(LookoutPart part)
    {
        return parts.get(part);
    }

    /**
     * Get the things.
     * 
     * @return The sheet, loaded.
     */
    SpriteSheet getThings()
    {
        return things;
    }

    /**
     * Release the images, to load again if they are asked for.
     */
    @Override
    public void close()
    {
        parts.values().forEach(Image::release);
        parts.clear();
        if (group != null)
        {
            group.release();
            group = null;
        }
        things = null;
    }
}
