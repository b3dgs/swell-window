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

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;

/**
 * The images of the ride seen from the front: the one place that loads them.
 */
final class FrontPieces implements AutoCloseable
{
    /** The images. */
    private final SheetGroup group;
    /** The pieces of the wave. */
    private final Map<FrontPart, FrontPiece> parts = new EnumMap<>(FrontPart.class);
    /** The poses of the surfer. */
    private final Map<FrontPose, FrontPiece> poses = new EnumMap<>(FrontPose.class);
    /** The insides of the tubes, by the rank of their face. */
    private final List<FrontPiece> backs = new ArrayList<>();
    /** The curtains of the tubes, by the rank of their face. */
    private final List<FrontPiece> curtains = new ArrayList<>();

    /**
     * Load the images.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     */
    FrontPieces(Resources resources, ImageCache images)
    {
        super();
        group = new SheetGroup(images);
        final SheetLoader loader = new SheetLoader(resources);
        final Map<FrontSheet, SpriteSheet> sheets = new EnumMap<>(FrontSheet.class);
        for (final FrontSheet sheet : FrontSheet.values())
        {
            sheets.put(sheet, loader.load(group, sheet.getKey()));
        }
        for (final FrontPart part : FrontPart.values())
        {
            parts.put(part, create(sheets.get(part.getSheet()), part.getName(false), part.getName(true)));
        }
        for (final FrontPose pose : FrontPose.values())
        {
            poses.put(pose, create(sheets.get(FrontSheet.SURFER), pose.getName(false), pose.getName(true)));
        }
        for (final Integer wall : FrontTuning.TUBE_WALLS)
        {
            final SpriteSheet tube = loader.load(group, new ResourceKey(FrontSheet.PATH + "tube-" + wall + ".json"));
            backs.add(createSided(tube, "back"));
            curtains.add(createSided(tube, "curtain"));
        }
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
     * Get a piece of the wave.
     * 
     * @param part The piece.
     * @return Its cells.
     */
    FrontPiece get(FrontPart part)
    {
        return parts.get(part);
    }

    /**
     * Get a pose of the surfer.
     * 
     * @param pose The pose.
     * @return Its cells.
     */
    FrontPiece get(FrontPose pose)
    {
        return poses.get(pose);
    }

    /**
     * Get the inside of a tube, drawn under the surfer.
     * 
     * @param rank The rank of its face in {@link FrontTuning#TUBE_WALLS}.
     * @return Its cells.
     */
    FrontPiece getBack(int rank)
    {
        return backs.get(rank);
    }

    /**
     * Get the curtain of a tube, drawn over the surfer.
     * 
     * @param rank The rank of its face in {@link FrontTuning#TUBE_WALLS}.
     * @return Its cells.
     */
    FrontPiece getCurtain(int rank)
    {
        return curtains.get(rank);
    }

    /**
     * Release the images.
     */
    @Override
    public void close()
    {
        group.release();
    }
}
