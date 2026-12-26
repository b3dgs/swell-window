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
package com.b3dgs.swellwindow.play;

/**
 * The numbers of the way out of a session by the dune (REQ-17). The way out was asked by the owner on 2026-12-26; the
 * numbers are PROPOSED.
 */
final class PlayTuning
{
    /** Distance from the last sand under which a surfer on its feet is told the way out, in meters. */
    static final double DUNE_NEAR = 30.0;
    /** Distance from the last sand under which it is on the dune, in meters: more than a finger that leads reaches. */
    static final double DUNE_EDGE = 10.0;
    /** Way back toward the dune from which a surfer is told, in meters: not one that stands where it starts. */
    static final double DUNE_WAY = 2.0;
    /** Time on the dune after which the session ends, in seconds: enough to read it and to turn back. */
    static final double DUNE_SECONDS = 1.5;

    /**
     * Private constructor.
     */
    private PlayTuning()
    {
        throw new UnsupportedOperationException();
    }
}
