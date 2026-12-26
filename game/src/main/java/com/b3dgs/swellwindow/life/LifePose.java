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

/**
 * What a bather is seen doing.
 */
enum LifePose
{
    /** On its feet on the sand, on its way. */
    WALK("walk"),
    /** In the water to the waist, or its feet in it. */
    WADE("wade"),
    /** In the water, the body along it. */
    SWIM("swim"),
    /** On a towel, on its back. */
    BACK("back"),
    /** On a towel, on its front. */
    FRONT("front"),
    /** Sitting on a towel, toward the sea. */
    SIT("sit"),
    /** The same with a book. */
    READ("read"),
    /** A child that digs. */
    DIG("dig");

    /** The poses of an adult on a towel. */
    private static final LifePose[] TOWEL = {BACK, FRONT, SIT, READ};

    /** The name of the animation. */
    private final String animation;

    /**
     * Create a pose.
     * 
     * @param animation The name of the animation, without the look and the direction.
     */
    LifePose(String animation)
    {
        this.animation = animation;
    }

    /**
     * Get the number of poses of an adult on a towel.
     * 
     * @return The number.
     */
    static int countTowel()
    {
        return TOWEL.length;
    }

    /**
     * Get a pose of an adult on a towel.
     * 
     * @param rank The rank, from 0.
     * @return The pose.
     */
    static LifePose getTowel(int rank)
    {
        return TOWEL[rank];
    }

    /**
     * Get the name of the animation.
     * 
     * @return The name, without the look and the direction.
     */
    String getAnimation()
    {
        return animation;
    }

    /**
     * Check if the pose has a cell for each direction.
     * 
     * @return <code>true</code> for who is on the way, <code>false</code> for who stays at a place of the sand.
     */
    boolean isMoving()
    {
        return ordinal() <= SWIM.ordinal();
    }
}
