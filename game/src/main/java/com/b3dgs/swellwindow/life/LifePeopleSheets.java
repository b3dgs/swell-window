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

import java.util.Arrays;
import java.util.Locale;

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.swellwindow.common.Facing;

/**
 * The sheets of the people of the beach, all the bathers and what they bring in a single one: the one place that knows
 * the names of their animations.
 */
final class LifePeopleSheets implements AutoCloseable
{
    /** Looks of the adults. */
    static final int ADULTS = 5;
    /** Looks of the children. */
    static final int CHILDREN = 2;
    /** Looks of the photographers. */
    static final int PHOTOGRAPHERS = 2;
    /** Paints of the towels. */
    static final int TOWELS = 5;
    /** Paints of the parasols. */
    static final int PARASOLS = 4;
    /** Ways a towel lies. */
    static final int LEANS = 3;
    /** Ways a camera looks at, from the left to the right of the sea. */
    static final int TURNS = 9;

    /** The names of the ways a towel lies. */
    private static final String[] LEAN_NAMES = {"straight", "left", "right"};

    /** The images. */
    private final SheetGroup group;
    /** The bathers, what they bring, and the photographers that walk. */
    private final SpriteSheet people;
    /** The photographers at work. */
    private final SpriteSheet cameras;

    /**
     * Load the sheets.
     * 
     * @param resources The resources of the game.
     * @param images The images of the game.
     */
    LifePeopleSheets(Resources resources, ImageCache images)
    {
        super();
        group = new SheetGroup(images);
        final SheetLoader loader = new SheetLoader(resources);
        people = loader.load(group, new ResourceKey("life/people.json"));
        cameras = loader.load(group, new ResourceKey("life/photographer.json"));
    }

    /**
     * Get the name of a look.
     * 
     * @param kind The kind.
     * @param look The rank of the look, from 0.
     * @return The start of the names of its animations.
     */
    private static String getLook(String kind, int look)
    {
        return kind + '-' + (look + 1);
    }

    /**
     * Find an animation in each direction.
     * 
     * @param look The start of the name.
     * @param pose The pose.
     * @return The animations, by rank of {@link Facing}.
     */
    private Animation[] findWays(String look, LifePose pose)
    {
        final Facing[] directions = Facing.values();
        final Animation[] ways = new Animation[directions.length];
        for (final Facing facing : directions)
        {
            ways[facing.ordinal()] = people.getAnimation(look
                                                         + '-'
                                                         + pose.getAnimation()
                                                         + '_'
                                                         + facing.name().toLowerCase(Locale.ROOT));
        }
        return ways;
    }

    /**
     * Get an animation that is the same whatever the direction.
     * 
     * @param name The name.
     * @return The animations, by rank of {@link Facing}.
     */
    private Animation[] findStill(String name)
    {
        final Animation[] ways = new Animation[Facing.values().length];
        Arrays.fill(ways, people.getAnimation(name));
        return ways;
    }

    /**
     * Find what an adult does.
     * 
     * @param look The look, from 0.
     * @param lean The way its towel lies, from 0.
     * @return The animations by rank of {@link LifePose}, then of {@link Facing}, none for a pose of a child.
     */
    Animation[][] findAdult(int look, int lean)
    {
        final String name = getLook("adult", look);
        final Animation[][] poses = new Animation[LifePose.values().length][];
        for (final LifePose pose : LifePose.values())
        {
            if (pose.isMoving())
            {
                poses[pose.ordinal()] = findWays(name, pose);
            }
            else if (pose != LifePose.DIG)
            {
                poses[pose.ordinal()] = findStill(name + '-' + pose.getAnimation() + '_' + LEAN_NAMES[lean]);
            }
        }
        return poses;
    }

    /**
     * Find what a child does.
     * 
     * @param look The look, from 0.
     * @return The animations by rank of {@link LifePose}, then of {@link Facing}, none for a pose of an adult.
     */
    Animation[][] findChild(int look)
    {
        final String name = getLook("child", look);
        final Animation[][] poses = new Animation[LifePose.values().length][];
        for (final LifePose pose : LifePose.values())
        {
            if (pose.isMoving())
            {
                poses[pose.ordinal()] = findWays(name, pose);
            }
        }
        poses[LifePose.DIG.ordinal()] = findStill(name + '-' + LifePose.DIG.getAnimation());
        return poses;
    }

    /**
     * Find the walk of a photographer.
     * 
     * @param look The look, from 0.
     * @return The animations, by rank of {@link Facing}.
     */
    Animation[] findPhotographer(int look)
    {
        return findWays(getLook("photographer", look), LifePose.WALK);
    }

    /**
     * Find the cells of a photographer at work.
     * 
     * @param look The look, from 0.
     * @param frame The name of what it does.
     * @return The cells, by way the camera looks at, from the left.
     */
    int[] findCamera(int look, String frame)
    {
        final int[] cells = new int[TURNS];
        for (int turn = 0; turn < cells.length; turn++)
        {
            cells[turn] = cameras.getAnimation(getLook(frame, look) + '_' + turn).getFrame(0);
        }
        return cells;
    }

    /**
     * Get the cell of a towel.
     * 
     * @param paint The paint, from 0.
     * @param lean The way it lies, from 0.
     * @return The cell of the sheet of the people.
     */
    int getTowel(int paint, int lean)
    {
        return getCell(getLook("towel", paint) + '_' + LEAN_NAMES[lean]);
    }

    /**
     * Get the cell of a parasol.
     * 
     * @param paint The paint, from 0.
     * @return The cell of the sheet of the people.
     */
    int getParasol(int paint)
    {
        return getCell(getLook("parasol", paint));
    }

    /**
     * Get the cell of a thing.
     * 
     * @param name The name.
     * @return The cell of the sheet of the people.
     */
    int getCell(String name)
    {
        return people.getAnimation(name).getFrame(0);
    }

    /**
     * Get the sheet of the people.
     * 
     * @return The sheet.
     */
    SpriteSheet getPeople()
    {
        return people;
    }

    /**
     * Get the sheet of the photographers at work.
     * 
     * @return The sheet.
     */
    SpriteSheet getCameras()
    {
        return cameras;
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
