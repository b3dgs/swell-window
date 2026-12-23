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
package com.b3dgs.swellwindow.career;

/**
 * What the character can do with a day.
 */
public enum Availability
{
    /** An idle day. */
    FREE(true),
    /** A work day turned free by a leave day, for a session not to miss. */
    LEAVE(true),
    /** A day at work. */
    WORK(false),
    /** A free day blocked by a random event. */
    BLOCKED(false);

    /** <code>true</code> if the character can surf. */
    private final boolean open;

    /**
     * Create an availability.
     * 
     * @param open <code>true</code> if the character can surf.
     */
    Availability(boolean open)
    {
        this.open = open;
    }

    /**
     * Check if the character can surf this day.
     * 
     * @return <code>true</code> if a session is possible.
     */
    public boolean isOpen()
    {
        return open;
    }
}
