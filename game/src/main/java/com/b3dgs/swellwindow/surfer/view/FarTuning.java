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
package com.b3dgs.swellwindow.surfer.view;

/**
 * The numbers of the far view (REQ-13), beside those of the view in {@code Tuning}, whose file is full. The owner asked
 * for it on 2026-12-26 with the mouse wheel, for a few seconds and on a curve; the numbers are {@code PROPOSED}.
 */
public final class FarTuning
{
    /** Zoom of the far view: the one of the sand, twice as far as the one of the water, on whole pixels. */
    public static final double FAR_ZOOM = 1.0;
    /** Time the far view takes to open, in seconds. */
    public static final double FAR_OPEN_SECONDS = 1.1;
    /** Time it stays open once it is, in seconds. */
    public static final double FAR_HOLD_SECONDS = 4.0;
    /** Time it takes to close, in seconds. */
    public static final double FAR_CLOSE_SECONDS = 1.3;
    /** Time it takes to close when a wave comes to answer, in seconds: before the press of the shortest gauge. */
    public static final double FAR_HASTE_SECONDS = 0.6;

    /**
     * Private constructor.
     */
    private FarTuning()
    {
        throw new UnsupportedOperationException();
    }
}
