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
package com.b3dgs.swellwindow.front;

/**
 * The pieces of the wave seen from the front, by the names of their animations in the sheets.
 */
enum FrontPart
{
    /** The sky. */
    SKY_HIGH(FrontSheet.WATER, "sky-high", false),
    /** The sky over the horizon. */
    SKY_LOW(FrontSheet.WATER, "sky-low", false),
    /** The first cloud. */
    CLOUD_1(FrontSheet.WATER, "cloud-1", false),
    /** The second cloud. */
    CLOUD_2(FrontSheet.WATER, "cloud-2", false),
    /** The third cloud. */
    CLOUD_3(FrontSheet.WATER, "cloud-3", false),
    /** The fourth cloud. */
    CLOUD_4(FrontSheet.WATER, "cloud-4", false),
    /** The sea far away, the horizon in its first row. */
    SEA(FrontSheet.WATER, "sea", false),
    /** The water in front of the wave, under its trough. */
    TROUGH(FrontSheet.WATER, "trough", false),
    /** The water farther in front. */
    FLAT(FrontSheet.WATER, "flat", false),
    /** The shade at the foot of the wave. */
    SHADE(FrontSheet.WATER, "shade", true),
    /** The soft face. */
    FACE_SOFT(FrontSheet.FACE, FrontPart.SOFT, true),
    /** The steep face. */
    FACE_STEEP(FrontSheet.FACE, "steep", true),
    /** The hollow face. */
    FACE_HOLLOW(FrontSheet.FACE, "hollow", true),
    /** The lip not broken yet. */
    LIP_CREST(FrontSheet.LIP, "crest", true),
    /** The lip that crumbles. */
    LIP_SOFT(FrontSheet.LIP, FrontPart.SOFT, true),
    /** The end of the lip that crumbles. */
    LIP_SOFT_END(FrontSheet.LIP, "soft-end", true),
    /** The lip that is thrown. */
    LIP_THROW(FrontSheet.LIP, "throw", true),
    /** The end of the lip that is thrown. */
    LIP_THROW_END(FrontSheet.LIP, "throw-end", true),
    /** The wall of white water. */
    FOAM_BODY(FrontSheet.FOAM, "body", false),
    /** The top of the white water. */
    FOAM_TOP(FrontSheet.FOAM, "top", false),
    /** The foot of the white water. */
    FOAM_FOOT(FrontSheet.FOAM, "foot", false),
    /** The edge of the white water, that runs after the surfer. */
    FOAM_EDGE(FrontSheet.FOAM, "edge", true),
    /** A ball of foam. */
    BALL(FrontSheet.SPRAY, "ball", true),
    /** The spray of a turn, played once. */
    SPRAY(FrontSheet.SPRAY, "spray", true),
    /** The trail of the board, a cell for each age. */
    TRAIL(FrontSheet.SPRAY, "trail", true);

    /** The name shared by the soft face and its lip. */
    private static final String SOFT = "soft";

    /** The sheet. */
    private final FrontSheet sheet;
    /** The name of the animation, without its side. */
    private final String name;
    /** If there is an animation for each side. */
    private final boolean sided;

    /**
     * Create a piece.
     * 
     * @param sheet The sheet.
     * @param name The name of the animation, without its side.
     * @param sided <code>true</code> if there is an animation for each side.
     */
    FrontPart(FrontSheet sheet, String name, boolean sided)
    {
        this.sheet = sheet;
        this.name = name;
        this.sided = sided;
    }

    /**
     * Get the sheet.
     * 
     * @return The sheet.
     */
    FrontSheet getSheet()
    {
        return sheet;
    }

    /**
     * Get the name of its animation.
     * 
     * @param left <code>true</code> for the one of a surfer that goes to the left of the picture.
     * @return The name.
     */
    String getName(boolean left)
    {
        return sided ? FrontPiece.getName(name, left) : name;
    }
}
