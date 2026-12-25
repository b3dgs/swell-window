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
package com.b3dgs.swellwindow.settings;

/**
 * How loud the game is, chosen in the options.
 */
public enum SoundVolume
{
    /** As loud as the sounds are made. */
    FULL(1.0),
    /** Three quarters. */
    HIGH(0.75),
    /** A half. */
    HALF(0.5),
    /** A quarter. */
    LOW(0.25),
    /** Nothing is heard. */
    OFF(0.0);

    /** The part of the volume. */
    private final double part;

    /**
     * Create a volume.
     * 
     * @param part The part of the volume, from 0 to 1.
     */
    SoundVolume(double part)
    {
        this.part = part;
    }

    /**
     * Get the part of the volume that is left.
     * 
     * @return The part, from 0 for none to 1.
     */
    public double getPart()
    {
        return part;
    }
}
