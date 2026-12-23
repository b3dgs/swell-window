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

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.AnimationLoop;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.common.Facing;

/**
 * The sheets of the life of the beach, and their animations by direction: the one place that knows their names.
 */
final class LifeSheets implements AutoCloseable
{
    /** The first shape of the line of seaweed. */
    private static final String LINE = "wrack-1";

    /** The images. */
    private final SheetGroup group;
    /** The gulls. */
    private final SpriteSheet gulls;
    /** The birds over the sea. */
    private final SpriteSheet birds;
    /** The dolphins. */
    private final SpriteSheet dolphins;
    /** The wood. */
    private final SpriteSheet wood;
    /** The seaweed. */
    private final SpriteSheet weed;
    /** The animations of the gulls, by direction. */
    private final Map<LifeMove, Animation[]> moves = new EnumMap<>(LifeMove.class);
    /** The shadows of the gulls in the air, by direction. */
    private final Map<LifeMove, Animation[]> shadows = new EnumMap<>(LifeMove.class);

    /**
     * Load the sheets.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     */
    LifeSheets(Resources resources, ImageCache images)
    {
        super();
        group = new SheetGroup(images);
        final SheetLoader loader = new SheetLoader(resources);
        gulls = loader.load(group, new ResourceKey("life/gulls.json"));
        birds = loader.load(group, new ResourceKey("life/birds.json"));
        dolphins = loader.load(group, new ResourceKey("life/dolphin.json"));
        wood = loader.load(group, new ResourceKey("life/wood.json"));
        weed = loader.load(group, new ResourceKey("life/weed.json"));
        for (final LifeMove move : LifeMove.values())
        {
            moves.put(move, find(gulls, move.getAnimation()));
            if (move.isInAir())
            {
                shadows.put(move, find(gulls, "shadow-" + move.getAnimation()));
            }
        }
        final Animation[] landing = moves.get(LifeMove.LAND);
        for (int direction = 0; direction < landing.length; direction++)
        {
            landing[direction] = reverse(landing[direction]);
        }
    }

    /**
     * Find an animation in each direction.
     * 
     * @param sheet The sheet.
     * @param name The name of the animation, without the direction.
     * @return The animations, by rank of {@link Facing}.
     */
    private static Animation[] find(SpriteSheet sheet, String name)
    {
        final Facing[] directions = Facing.values();
        final Animation[] animations = new Animation[directions.length];
        for (final Facing facing : directions)
        {
            animations[facing.ordinal()] = sheet.getAnimation(name + '_' + facing.name().toLowerCase(Locale.ROOT));
        }
        return animations;
    }

    /**
     * Find an animation of the dolphins, that look only at the right and at the left.
     * 
     * @param name The name of the animation, without the direction.
     * @return The animations, by rank of {@link Facing}: the one of the closest side.
     */
    private Animation[] findSides(String name)
    {
        final Animation[] animations = new Animation[Facing.values().length];
        for (final Facing facing : Facing.values())
        {
            final boolean left = Math.abs(LifeBody.angle(Facing.LEFT.getAngle(), facing.getAngle())) < 90.0;
            animations[facing.ordinal()] = dolphins.getAnimation(name + (left ? "_left" : "_right"));
        }
        return animations;
    }

    /**
     * Get an animation played backward, once.
     * 
     * @param animation The animation.
     * @return The other one.
     */
    private static Animation reverse(Animation animation)
    {
        final int count = animation.getFrameCount();
        final int[] frames = new int[count];
        final double[] durations = new double[count];
        for (int index = 0; index < count; index++)
        {
            frames[index] = animation.getFrame(count - 1 - index);
            durations[index] = animation.getFrameDuration(count - 1 - index);
        }
        return new Animation(frames, durations, AnimationLoop.ONCE);
    }

    /**
     * Get the animation of what a gull does.
     * 
     * @param move The move.
     * @return The animations, by rank of {@link Facing}, to read only.
     */
    Animation[] getMove(LifeMove move)
    {
        return moves.get(move);
    }

    /**
     * Get the cell of the shadow of a gull in the air.
     * 
     * @param gull The gull, in the air.
     * @return The cell of the sheet, of the same frame as the gull.
     */
    int getShadow(LifeGull gull)
    {
        return getShadow(shadows.get(gull.getMove()), gull.getBody());
    }

    /**
     * Get the cell of the shadow of an animal that flies.
     * 
     * @param shadow The shadows of its flight, by rank of {@link Facing}, each with the frames of the flight.
     * @param body The animal.
     * @return The cell of the sheet, of the same frame as the animal.
     */
    static int getShadow(Animation[] shadow, LifeBody body)
    {
        return shadow[body.getFacing().ordinal()].getFrame(body.getIndex());
    }

    /**
     * Get the flight of a kind of bird of the sea.
     * 
     * @param dark <code>true</code> for a cormorant, <code>false</code> for a tern.
     * @return The animations, by rank of {@link Facing}.
     */
    Animation[] findFlight(boolean dark)
    {
        return find(birds, dark ? "dark-fly" : "fly");
    }

    /**
     * Get the shadow of a kind of bird of the sea.
     * 
     * @param dark <code>true</code> for a cormorant, <code>false</code> for a tern.
     * @return The animations, by rank of {@link Facing}, with the frames of the flight.
     */
    Animation[] findShadow(boolean dark)
    {
        return find(birds, dark ? "dark-shadow" : "shadow");
    }

    /**
     * Get the passage of a dolphin at the surface.
     * 
     * @return The animations, by rank of {@link Facing}.
     */
    Animation[] findSurface()
    {
        return findSides("surface");
    }

    /**
     * Get the fin of a dolphin.
     * 
     * @return The animations, by rank of {@link Facing}.
     */
    Animation[] findFin()
    {
        return findSides("fin");
    }

    /**
     * Get the sheet of the gulls.
     * 
     * @return The sheet.
     */
    SpriteSheet getGulls()
    {
        return gulls;
    }

    /**
     * Get the sheet of the birds of the sea.
     * 
     * @return The sheet.
     */
    SpriteSheet getBirds()
    {
        return birds;
    }

    /**
     * Get the sheet of the dolphins.
     * 
     * @return The sheet.
     */
    SpriteSheet getDolphins()
    {
        return dolphins;
    }

    /**
     * Get the sheet of the wood.
     * 
     * @return The sheet, a cell by size.
     */
    SpriteSheet getWood()
    {
        return wood;
    }

    /**
     * Get the sheet of the seaweed.
     * 
     * @return The sheet: the clumps, then the shapes of the line.
     */
    SpriteSheet getWeed()
    {
        return weed;
    }

    /**
     * Get the cell of the first shape of the line of seaweed.
     * 
     * @return The cell of the sheet of the seaweed, the other shapes after it.
     */
    int getLine()
    {
        return weed.getAnimation(LINE).getFrame(0);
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
