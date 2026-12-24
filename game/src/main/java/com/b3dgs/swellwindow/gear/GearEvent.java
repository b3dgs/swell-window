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
package com.b3dgs.swellwindow.gear;

/**
 * What happens to the equipment during a session, that the player is told.
 */
public enum GearEvent
{
    /** A blow damaged the board. */
    BOARD_DAMAGED,
    /** The board broke: the surfer swims in and the session ends. */
    BOARD_BROKEN,
    /** A fin was lost or broke. */
    FIN_LOST,
    /** The leash snapped and the board went to the shore: the surfer swims in to take it back. */
    LEASH_SNAPPED,
    /** Without leash, the board went to the shore: the surfer swims in to take it back. */
    BOARD_GONE,
    /** The surfer has its board again, on the sand. */
    BOARD_BACK
}
