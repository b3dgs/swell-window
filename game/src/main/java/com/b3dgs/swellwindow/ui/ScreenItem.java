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

import com.b3dgs.lionengine.ui.Widget;

/**
 * A widget of a {@link ScreenPage}.
 * 
 * @param widget The widget of the engine.
 * @param area Its place on the screen.
 * @param text Its text, empty for what the screen draws.
 * @param action What it does, <code>null</code> for nothing.
 */
record ScreenItem(Widget widget, ScreenArea area, String text, Runnable action)
{
    /**
     * Get the identifier.
     * 
     * @return The identifier.
     */
    String id()
    {
        return widget.getId();
    }

    /**
     * Check if the widget can be used.
     * 
     * @return <code>true</code> if it can.
     */
    boolean isEnabled()
    {
        return widget.isEnabled();
    }

    /**
     * Get the distance to another widget alongside.
     * 
     * @param other The other widget.
     * @return The distance between their middles, in pixels.
     */
    int distance(ScreenItem other)
    {
        return Math.abs(area.x() + area.width() / 2 - other.area.x() - other.area.width() / 2);
    }
}
