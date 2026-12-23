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
package com.b3dgs.swellwindow.beach;

/**
 * Where a wave breaks, from the ocean to the beach.
 */
public enum BreakZone
{
    /** On the outer bed, before the bar: a wave too large for the bar, which closes out. */
    OUTSIDE,
    /** On the bar, with enough water: the surfable zone. */
    BAR,
    /** At once in very shallow water: the bar is nearly dry. */
    SHALLOW,
    /** On the beach face, having passed the bar unbroken: a shore break. */
    SHORE
}
