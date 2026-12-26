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
package com.b3dgs.swellwindow.others;

/**
 * How the player and the others got on in a session.
 * 
 * @param given The waves the player had a right to and left to another surfer.
 * @param robbed The waves it stole from another surfer.
 * @param suffered The waves another surfer stole from it.
 */
public record Manners(int given, int robbed, int suffered)
{
    /** Nothing happened. */
    public static final Manners NONE = new Manners(0, 0, 0);

    /**
     * Check if there is something to tell.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isAny()
    {
        return given + robbed + suffered > 0;
    }

    /**
     * Count a wave left.
     * 
     * @return The count with it.
     */
    Manners withGiven()
    {
        return new Manners(given + 1, robbed, suffered);
    }

    /**
     * Count a wave the player stole.
     * 
     * @return The count with it.
     */
    Manners withRobbed()
    {
        return new Manners(given, robbed + 1, suffered);
    }

    /**
     * Count a wave stolen from the player.
     * 
     * @return The count with it.
     */
    Manners withSuffered()
    {
        return new Manners(given, robbed, suffered + 1);
    }
}
