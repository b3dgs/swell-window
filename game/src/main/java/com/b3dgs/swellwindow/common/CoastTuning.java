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
package com.b3dgs.swellwindow.common;

/**
 * The numbers of the coast and of its spots, beside those of {@link Tuning}, whose file is full. The owner asked for a
 * larger coast with the spot of the town in its middle on 2026-12-26; the numbers are {@code PROPOSED}.
 */
public final class CoastTuning
{
    /** Part of the surfers of the town that come to the town, from 0 to 1. */
    public static final double FAME_TOWN = 1.0;
    /** Part of the surfers of the town that go to a spot beside it, from 0 to 1. */
    public static final double FAME_NEAR = 0.4;
    /** Part of the surfers of the town that go to a far spot, from 0 to 1. */
    public static final double FAME_FAR = 0.2;
    /** Bank units on each side of the one of the surfer where the waves are followed: far out of the view. */
    public static final int WAVE_UNITS = 3;
    /** Way out of its unit from which the waves are followed around the next one, in meters. */
    public static final double WAVE_SLIDE = 40.0;
    /** Time after a slot up to which its waves are known, in seconds as played. */
    public static final double SET_AFTER_SECONDS = 180.0;
    /** Distance of the sea wall of the town from the shoreline, in meters. */
    public static final double WALL = -86.0;
    /** Way in which the foot of the dune comes to the sea wall at both ends of the town, in meters. */
    public static final double WALL_WAY = 40.0;

    /**
     * Private constructor.
     */
    private CoastTuning()
    {
        throw new UnsupportedOperationException();
    }
}
