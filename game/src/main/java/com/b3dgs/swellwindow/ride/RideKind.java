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
package com.b3dgs.swellwindow.ride;

/**
 * What a surfer rides (REQ-14, REQ-15): the wave as it is where the take-off is.
 */
public enum RideKind
{
    /** The face of a wave about to break: the only one with manoeuvres, and with foam that comes. */
    FACE,
    /** The foam of a wave already broken, straight to the shore. */
    FOAM,
    /** A swell that does not break, on a board that floats enough: a glide along it, without foam nor lip. */
    SWELL
}
