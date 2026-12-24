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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;

/**
 * The images of the ride seen from the front: the one place that loads them. They are large, and most scenes never show
 * them: each sheet is loaded when a piece of it is first asked for, or before, one at a time, by {@link #loadNext()}.
 */
public final class FrontPieces implements AutoCloseable
{
    /** The images of the game. */
    private final ImageCache cache;
    /** The images. */
    private final SheetGroup group;
    /** The layers of the surfer loaded, by the end of their names. */
    private final Map<String, Image> layers = new HashMap<>();
    /** What loads the sheets. */
    private final SheetLoader loader;
    /** The sheets loaded, by their definition. */
    private final Map<ResourceKey, SpriteSheet> sheets = new HashMap<>();
    /** The layers of the surfer to load ahead, after the sheets. */
    private final List<String> expected = new ArrayList<>();
    /** The sheets not loaded ahead yet, in the order they are needed. */
    private final Deque<ResourceKey> waiting = new ArrayDeque<>();
    /** The pieces of the wave already asked for. */
    private final Map<FrontPart, FrontPiece> parts = new EnumMap<>(FrontPart.class);
    /** The poses of the surfer already asked for. */
    private final Map<FrontPose, FrontPiece> poses = new EnumMap<>(FrontPose.class);

    /**
     * Create the pieces, without loading any of them.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     */
    public FrontPieces(Resources resources, ImageCache images)
    {
        super();
        cache = images;
        group = new SheetGroup(images);
        loader = new SheetLoader(resources);
        // the water first: the mist of a change of view is made of it
        for (final FrontSheet sheet : FrontSheet.values())
        {
            waiting.add(sheet.getKey());
        }
        for (int rank = 0; rank < FrontTuning.TUBE_WALLS.size(); rank++)
        {
            waiting.add(getTube(rank));
        }
    }

    /**
     * Get the definition of the sheet of a tube.
     * 
     * @param rank The rank of its face in {@link FrontTuning#TUBE_WALLS}.
     * @return Its key.
     */
    private static ResourceKey getTube(int rank)
    {
        return new ResourceKey(FrontSheet.PATH + "tube-" + FrontTuning.TUBE_WALLS.get(rank) + ".json");
    }

    /**
     * Create a piece with its two sides.
     * 
     * @param sheet The sheet.
     * @param name The name of its animations without their side.
     * @return The piece.
     */
    private static FrontPiece createSided(SpriteSheet sheet, String name)
    {
        return create(sheet, FrontPiece.getName(name, false), FrontPiece.getName(name, true));
    }

    /**
     * Create a piece.
     * 
     * @param sheet The sheet.
     * @param right The name of its animation to the right.
     * @param left The name of its animation to the left.
     * @return The piece.
     */
    private static FrontPiece create(SpriteSheet sheet, String right, String left)
    {
        return new FrontPiece(sheet, sheet.getAnimation(right), sheet.getAnimation(left));
    }

    /**
     * Tell which layers of the surfer are to be drawn, to load them ahead.
     * 
     * @param names The ends of their names.
     */
    void expect(Collection<String> names)
    {
        expected.clear();
        expected.addAll(names);
        expected.removeAll(layers.keySet());
    }

    /**
     * Load the next sheet ahead of its use, or once all are loaded the next layer of the surfer.
     * 
     * @return <code>true</code> if one has been loaded, <code>false</code> if all of them were.
     */
    public boolean loadNext()
    {
        while (!waiting.isEmpty() && sheets.containsKey(waiting.element()))
        {
            waiting.remove();
        }
        final boolean left = !waiting.isEmpty();
        final boolean layered = !left && !expected.isEmpty();
        if (left)
        {
            load(waiting.remove());
        }
        else if (layered)
        {
            getLayer(expected.remove(expected.size() - 1));
        }
        return left || layered;
    }

    /**
     * Get a sheet, loaded if it is not yet.
     * 
     * @param key Its definition.
     * @return The sheet.
     */
    private SpriteSheet load(ResourceKey key)
    {
        return sheets.computeIfAbsent(key, missing -> loader.load(group, missing));
    }

    /**
     * Get the number of sheets loaded.
     * 
     * @return The number of sheets.
     */
    public int getLoaded()
    {
        return sheets.size();
    }

    /**
     * Get a piece of the wave.
     * 
     * @param part The piece.
     * @return Its cells.
     */
    FrontPiece get(FrontPart part)
    {
        return parts.computeIfAbsent(part,
                                     missing -> create(load(missing.getSheet().getKey()),
                                                       missing.getName(false),
                                                       missing.getName(true)));
    }

    /**
     * Get a pose of the surfer.
     * 
     * @param pose The pose.
     * @return Its cells.
     */
    FrontPiece get(FrontPose pose)
    {
        return poses.computeIfAbsent(pose,
                                     missing -> create(load(FrontSheet.SURFER.getKey()),
                                                       missing.getName(false),
                                                       missing.getName(true)));
    }

    /**
     * Get a layer of the surfer, loaded if it is not yet: a part of it in the cells of its sheet, to color.
     * 
     * @param name The end of its name.
     * @return The image.
     */
    Image getLayer(String name)
    {
        return layers.computeIfAbsent(name,
                                      missing -> cache.load(new ResourceKey(FrontSheet.PATH
                                                                            + "surfer-"
                                                                            + missing
                                                                            + ".png")));
    }

    /**
     * Get the inside of a tube, drawn under the surfer.
     * 
     * @param rank The rank of its face in {@link FrontTuning#TUBE_WALLS}.
     * @return Its cells.
     */
    FrontPiece getBack(int rank)
    {
        return createSided(load(getTube(rank)), "back");
    }

    /**
     * Get the curtain of a tube, drawn over the surfer.
     * 
     * @param rank The rank of its face in {@link FrontTuning#TUBE_WALLS}.
     * @return Its cells.
     */
    FrontPiece getCurtain(int rank)
    {
        return createSided(load(getTube(rank)), "curtain");
    }

    /**
     * Release the images.
     */
    @Override
    public void close()
    {
        layers.values().forEach(Image::release);
        group.release();
    }
}
