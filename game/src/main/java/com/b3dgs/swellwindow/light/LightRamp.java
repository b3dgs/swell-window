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
package com.b3dgs.swellwindow.light;

/**
 * The colors a light gives to a matter, from its darkest parts to its brightest: what is between two of them is mixed.
 * 
 * @param dark The color of the dark parts, under {@link LightTone#DARK}, as {@code 0xRRGGBB}.
 * @param middle The color of the parts at {@link LightTone#MIDDLE}, as {@code 0xRRGGBB}.
 * @param bright The color of the white, as {@code 0xRRGGBB}.
 */
record LightRamp(int dark, int middle, int bright)
{
    /**
     * Get one of the colors.
     * 
     * @param rank The rank, 0 for the dark one, 1 for the middle, 2 for the bright one.
     * @return The color, as {@code 0xRRGGBB}.
     */
    int get(int rank)
    {
        return switch (rank)
        {
            case 0 -> dark;
            case 1 -> middle;
            default -> bright;
        };
    }
}
