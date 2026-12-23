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
 * What a gull does.
 */
enum LifeMove
{
    /** Still on the sand, looking around. */
    STAND,
    /** A few steps on the sand. */
    WALK,
    /** A peck in the sand. */
    PECK,
    /** Off the sand. */
    TAKE_OFF,
    /** In the air, beating its wings. */
    FLY,
    /** In the air, its wings still. */
    GLIDE,
    /** Back on the sand: a take-off seen backward. */
    LAND,
    /** Out of the beach, for the rest of the slot. */
    GONE;

    /**
     * Get the name of its animation.
     * 
     * @return The name in the sheet, without the direction.
     */
    String getAnimation()
    {
        return switch (this)
        {
            case STAND, GONE -> "stand";
            case WALK -> "walk";
            case PECK -> "peck";
            case TAKE_OFF, LAND -> "takeoff";
            case FLY -> "fly";
            case GLIDE -> "glide";
        };
    }

    /**
     * Check if the gull is on its feet.
     * 
     * @return <code>true</code> on the sand.
     */
    boolean isOnFeet()
    {
        return this == STAND || this == WALK || this == PECK;
    }

    /**
     * Check if the gull is in the air, its shadow away from it.
     * 
     * @return <code>true</code> if so, <code>false</code> while it takes off or lands.
     */
    boolean isInAir()
    {
        return this == FLY || this == GLIDE;
    }
}
