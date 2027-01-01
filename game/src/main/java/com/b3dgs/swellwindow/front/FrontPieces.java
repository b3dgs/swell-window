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
import java.util.Deque;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import com.b3dgs.lionengine.graphics.ImageAtlas;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.gear.GearLook;
import com.b3dgs.swellwindow.surfer.view.BoardLook;

/**
 * The images of the ride seen from the front: the one place that loads them. They are large, and most scenes never show
 * them: each sheet is loaded when a piece of it is first asked for, or before, one at a time, by {@link #loadNext()}.
 */
public final class FrontPieces implements AutoCloseable
{
    /** The layer of the wetsuit of the surfer. */
    private static final ResourceKey SUIT_SHEET = new ResourceKey(FrontSheet.PATH + "surfer-suit.json");

    /** The resources of the game. */
    private final Resources resources;
    /** The images of the game. */
    private final ImageCache cache;
    /** The images. */
    private final SheetGroup group;
    /** The board under the surfer. */
    private final FrontBoard board;
    /** The images packed, <code>null</code> before the first sheet. */
    private ImageAtlas atlas;
    /** What loads the sheets. */
    private final SheetLoader loader;
    /** The sheets loaded, by their definition. */
    private final Map<ResourceKey, SpriteSheet> sheets = new HashMap<>();
    /** The sheets not loaded ahead yet, in the order they are needed. */
    private final Deque<ResourceKey> waiting = new ArrayDeque<>();
    /** The pieces of the wave already asked for. */
    private final Map<FrontPart, FrontPiece> parts = new EnumMap<>(FrontPart.class);
    /** The poses of the surfer already asked for. */
    private final Map<FrontPose, FrontPiece> poses = new EnumMap<>(FrontPose.class);
    /** If that layer is to be loaded ahead, after the sheets. */
    private boolean suited;

    /**
     * Create the pieces, without loading any of them.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     */
    public FrontPieces(Resources resources, ImageCache images)
    {
        super();
        this.resources = resources;
        cache = images;
        group = new SheetGroup(images);
        loader = new SheetLoader(resources);
        board = new FrontBoard(loader, images);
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
     * Tell if the layer of the wetsuit is to be drawn, to load it ahead.
     * 
     * @param drawn <code>true</code> for a color that is not the one of the sheet.
     */
    void setSuited(boolean drawn)
    {
        suited = drawn;
    }

    /**
     * Load the next sheet ahead of its use, or once all are loaded the layer of the wetsuit, then the board.
     * 
     * @return <code>true</code> if one has been loaded, <code>false</code> if all of them were.
     */
    public boolean loadNext()
    {
        while (!waiting.isEmpty() && sheets.containsKey(waiting.element()))
        {
            waiting.remove();
        }
        final boolean loaded;
        if (!waiting.isEmpty())
        {
            load(waiting.remove());
            loaded = true;
        }
        else if (suited && !sheets.containsKey(SUIT_SHEET))
        {
            getSuit();
            loaded = true;
        }
        else
        {
            loaded = board.load(getSurfer());
        }
        return loaded;
    }

    /**
     * Get a sheet, loaded if it is not yet.
     * 
     * @param key Its definition.
     * @return The sheet.
     */
    private SpriteSheet load(ResourceKey key)
    {
        if (atlas == null)
        {
            atlas = FrontSheet.pack(resources, cache);
        }
        return sheets.computeIfAbsent(key, missing -> loader.load(group, missing));
    }

    /**
     * Get the number of sheets loaded.
     * 
     * @return The number of sheets, the one of the board as well.
     */
    public int getLoaded()
    {
        return sheets.size() + (board.isLoaded() ? 1 : 0);
    }

    /**
     * Get the sheet of the surfer, loaded if it is not yet.
     * 
     * @return The sheet.
     */
    private SpriteSheet getSurfer()
    {
        return load(FrontSheet.SURFER.getKey());
    }

    /**
     * Get the board under the surfer.
     * 
     * @return The board, not loaded by this.
     */
    FrontBoard getBoard()
    {
        return board;
    }

    /**
     * Create the board of another surfer.
     * 
     * @param look Its look.
     * @param gear The fins.
     * @return The board, to close.
     */
    FrontBoard createBoard(BoardLook look, GearLook gear)
    {
        final FrontBoard other = new FrontBoard(loader, cache);
        other.setLook(look, gear);
        other.load(getSurfer());
        return other;
    }

    /**
     * Draw the board over the surfer, that leaves room for it, loaded if it is not yet.
     * 
     * @param pen What lays the pieces.
     * @param cell The cell of the surfer.
     * @param row The row of the middle of the deck, in pixels.
     */
    void renderBoard(FrontPen pen, int cell, double row)
    {
        board.load(getSurfer());
        board.render(pen, cell, row);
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
                                     missing -> create(getSurfer(),
                                                       missing.getName(false),
                                                       missing.getName(true)));
    }

    /**
     * Get the layer of the wetsuit, loaded if it is not yet: a part of the surfer in the cells of its sheet, to color.
     * 
     * @return Its cells.
     */
    SpriteSheet getSuit()
    {
        return load(SUIT_SHEET);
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
        board.close();
        group.release();
        if (atlas != null)
        {
            atlas.release();
        }
    }
}
