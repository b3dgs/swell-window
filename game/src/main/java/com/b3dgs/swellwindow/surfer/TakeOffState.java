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
package com.b3dgs.swellwindow.surfer;

/**
 * What becomes of a surfer that paddles for a wave (REQ-14).
 */
public enum TakeOffState
{
    /** Paddling, the wave behind. */
    PADDLING,
    /** On the feet: the ride starts. */
    RIDING,
    /** Too slow, too far out or up too early: the wave passes under, the surfer stays behind it. */
    BEHIND,
    /** Too late or too far inside: in the foam. */
    FALLEN,
    /** The surfer turned back toward the ocean. */
    ABANDONED
}
