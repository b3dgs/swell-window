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
 * What a surfer lets the others know, in a bubble of drawings: no word, so the same in every language.
 */
public enum OtherCry
{
    /** It swears: its wave was stolen. */
    SWEAR(2.6),
    /** It grumbles: it has not forgotten. */
    GRUMBLE(2.0),
    /** It is sorry: it had not seen. */
    SORRY(2.0),
    /** It says thanks. */
    THANKS(2.0);

    /** How long it lasts, in seconds. */
    private final double seconds;

    /**
     * Create a cry.
     * 
     * @param seconds How long it lasts, in seconds.
     */
    OtherCry(double seconds)
    {
        this.seconds = seconds;
    }

    /**
     * Get how long it lasts.
     * 
     * @return The time, in seconds.
     */
    public double getSeconds()
    {
        return seconds;
    }
}
