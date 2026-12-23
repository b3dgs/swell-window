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
 * The faces of a wave seen from the front, by how its lip falls.
 */
public enum FrontKind
{
    /** A soft face, whose lip crumbles far ahead of the foam. */
    SOFT(FrontPart.FACE_SOFT, FrontPart.LIP_SOFT, FrontPart.LIP_SOFT_END, 64),
    /** A steep face, whose lip crumbles close to the foam. */
    STEEP(FrontPart.FACE_STEEP, FrontPart.LIP_SOFT, FrontPart.LIP_SOFT_END, 32),
    /** A hollow face, whose lip is thrown. */
    HOLLOW(FrontPart.FACE_HOLLOW, FrontPart.LIP_THROW, FrontPart.LIP_THROW_END, 128);

    /** The face. */
    private final FrontPart face;
    /** The lip that falls. */
    private final FrontPart lip;
    /** The end of the lip that falls. */
    private final FrontPart lipEnd;
    /** Width of the lip that falls, without its end, in pixels. */
    private final int width;

    /**
     * Create a kind.
     * 
     * @param face The face.
     * @param lip The lip that falls.
     * @param lipEnd The end of the lip that falls.
     * @param width The width of the lip that falls, without its end, in pixels.
     */
    FrontKind(FrontPart face, FrontPart lip, FrontPart lipEnd, int width)
    {
        this.face = face;
        this.lip = lip;
        this.lipEnd = lipEnd;
        this.width = width;
    }

    /**
     * Get the kind of a face.
     * 
     * @param hollow How hollow it is, from 0 to 1.
     * @return The kind.
     */
    static FrontKind of(double hollow)
    {
        final FrontKind kind;
        if (hollow >= FrontTuning.HOLLOW)
        {
            kind = HOLLOW;
        }
        else
        {
            kind = hollow < FrontTuning.SOFT ? SOFT : STEEP;
        }
        return kind;
    }

    /**
     * Get the face.
     * 
     * @return The piece.
     */
    FrontPart getFace()
    {
        return face;
    }

    /**
     * Get the lip that falls.
     * 
     * @return The piece.
     */
    FrontPart getLip()
    {
        return lip;
    }

    /**
     * Get the end of the lip that falls.
     * 
     * @return The piece.
     */
    FrontPart getLipEnd()
    {
        return lipEnd;
    }

    /**
     * Get the width of the lip that falls, without its end.
     * 
     * @return The width, in pixels.
     */
    int getLipWidth()
    {
        return width;
    }
}
