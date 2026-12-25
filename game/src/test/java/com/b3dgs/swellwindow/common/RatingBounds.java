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
 * What the design calls a bad and a good surf, for the tests of the ratings.
 */
public final class RatingBounds
{
    /** Rating under which the surf is bad, without unit (REQ-08; added by the foundation run, PROPOSED). */
    public static final double RATING_POOR = 0.2;
    /** Rating from which the surf is good, without unit (REQ-08; added by the foundation run, PROPOSED). */
    public static final double RATING_GOOD = 0.6;

    /**
     * Private constructor.
     */
    private RatingBounds()
    {
        throw new UnsupportedOperationException();
    }
}
