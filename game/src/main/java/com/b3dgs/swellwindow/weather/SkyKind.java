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
package com.b3dgs.swellwindow.weather;

/**
 * The skies a slot can have, by what is seen of them first.
 */
public enum SkyKind
{
    /** Nothing in the air. */
    CLEAR,
    /** A fog over the sea. */
    FOG,
    /** A haze of salt and spray over the sea. */
    HAZE_SEA,
    /** A warm haze over the sand and the dune. */
    HAZE_LAND,
    /** Both hazes. */
    HAZE_BOTH,
    /** A light rain. */
    RAIN_LIGHT,
    /** A steady rain. */
    RAIN_STEADY
}
