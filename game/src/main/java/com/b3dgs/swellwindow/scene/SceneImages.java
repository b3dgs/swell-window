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

import java.util.ArrayList;
import java.util.List;

import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.graphics.ImageAtlas;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;

/**
 * Holds the large images all the beaches have, from the end of a beach to the start of the next one: they are not
 * loaded again, and the last beach can go before the next one comes, so that there is never the memory of two of them.
 */
public final class SceneImages implements AutoCloseable
{
    /** The images that are not packed. */
    private static final List<ResourceKey> SINGLE = List.of(new ResourceKey("tiles/beach.png"),
                                                             new ResourceKey("sprites/waves.png"));

    /** The images packed. */
    private final ImageAtlas atlas;
    /** The other images. */
    private final List<Image> images = new ArrayList<>();

    /**
     * Hold the images, loaded if no beach has them.
     * 
     * @param resources The resources of the game.
     * @param cache The images of the game.
     */
    private SceneImages(Resources resources, ImageCache cache)
    {
        super();
        atlas = ShoreStage.pack(resources, cache);
        for (final ResourceKey key : SINGLE)
        {
            images.add(cache.load(key));
        }
    }

    /**
     * Hold the images, loaded if no beach has them.
     * 
     * @param resources The resources of the game.
     * @param cache The images of the game.
     * @return The images, to let go once the next beach is there.
     */
    public static SceneImages hold(Resources resources, ImageCache cache)
    {
        return new SceneImages(resources, cache);
    }

    /**
     * Let the images go.
     */
    @Override
    public void close()
    {
        images.forEach(Image::release);
        atlas.release();
    }
}
