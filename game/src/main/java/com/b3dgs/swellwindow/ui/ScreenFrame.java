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
package com.b3dgs.swellwindow.ui;

import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.ui.NineSlice;

/**
 * The frames of the screens, each an image whose corners keep their size when it is stretched.
 */
public enum ScreenFrame
{
    /** Driftwood around sand, behind a screen. */
    PANEL("panel", 8),
    /** A paler area in a panel. */
    INSET("panel-inset", 4),
    /** The same area for what is chosen. */
    SELECTED("panel-selected", 4),
    /** Deep water under a title. */
    TITLE("title-bar", 6),
    /** A button. */
    BUTTON("button", 4),
    /** A button with the focus. */
    BUTTON_FOCUSED("button-focused", 4),
    /** A button held down. */
    BUTTON_PRESSED("button-pressed", 4),
    /** A button refused, or a piece of gear not owned. */
    BUTTON_DISABLED("button-disabled", 4),
    /** The rope around a piece of gear owned. */
    OWNED("owned", 6),
    /** The cursor around the widget that has the focus. */
    FOCUS("focus", 6);

    /** The image and its borders. */
    private final NineSlice slice;

    /**
     * Create a frame.
     * 
     * @param name The name of the image, without its folder nor its extension.
     * @param border The border that is not stretched, the same on each side, in pixels of the image.
     */
    ScreenFrame(String name, int border)
    {
        slice = new NineSlice(new ResourceKey("ui/" + name + ".png"), border, border, border, border);
    }

    /**
     * Get the image and its borders.
     * 
     * @return The image and its borders.
     */
    NineSlice getSlice()
    {
        return slice;
    }
}
