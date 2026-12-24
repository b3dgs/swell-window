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
package com.b3dgs.swellwindow.gear;

import java.util.List;

/**
 * The colors of the equipment. They change nothing but its look.
 */
public enum GearColor
{
    /** The only one of what is not made in several. */
    PLAIN(0xFFFFFFFF),
    /** White. */
    WHITE(0xFFE8EAE2),
    /** Yellow. */
    YELLOW(0xFFFAC83E),
    /** Red. */
    RED(0xFFEC5C46),
    /** Blue. */
    BLUE(0xFF3A74BE),
    /** Green. */
    GREEN(0xFF489E5C),
    /** Black. */
    BLACK(0xFF3A3E54);

    /** What is not made in several colors. */
    static final List<GearColor> ONE = List.of(PLAIN);
    /** Those of a board, red as the one of the pictures first. */
    static final List<GearColor> LIGHT = List.of(RED, WHITE, YELLOW, BLUE, GREEN, BLACK);
    /** Those of a wetsuit, of fins and of a leash, black as most of them first. */
    static final List<GearColor> DARK = List.of(BLACK, WHITE, YELLOW, RED, BLUE, GREEN);

    /** The color itself, 0xAARRGGBB. */
    private final int argb;

    /**
     * Create a color.
     * 
     * @param argb The color itself, 0xAARRGGBB.
     */
    GearColor(int argb)
    {
        this.argb = argb;
    }

    /**
     * Get the color itself, the plain tone of the pictures of the equipment.
     * 
     * @return The color, 0xAARRGGBB.
     */
    public int getArgb()
    {
        return argb;
    }
}
