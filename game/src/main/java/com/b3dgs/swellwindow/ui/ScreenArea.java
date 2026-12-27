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

/**
 * A rectangle of the logical frame, in pixels.
 * 
 * @param x The left.
 * @param y The top.
 * @param width The width.
 * @param height The height.
 */
public record ScreenArea(int x, int y, int width, int height)
{
    /**
     * Get the area with a margin inside each side.
     * 
     * @param margin The margin, negative to grow.
     * @return The area.
     */
    public ScreenArea inset(int margin)
    {
        return new ScreenArea(x + margin, y + margin, width - 2 * margin, height - 2 * margin);
    }

    /**
     * Get the closest area up and to the left whose sides are on the pixels of the interface, each {@link
     * ScreenLayout#SCALE} pixels of the frame, for the pictures and the frames to share one grid.
     * 
     * @return The area, this one if it is on them.
     */
    ScreenArea onGrid()
    {
        final int left = toGrid(x, ScreenLayout.SCALE);
        final int top = toGrid(y, ScreenLayout.SCALE);
        return new ScreenArea(left,
                              top,
                              toGrid(x + width, ScreenLayout.SCALE) - left,
                              toGrid(y + height, ScreenLayout.SCALE) - top);
    }

    /**
     * Get the closest multiple under a value.
     * 
     * @param value The value.
     * @param step The step.
     * @return The multiple of the step.
     */
    static int toGrid(int value, int step)
    {
        return Math.floorDiv(value, step) * step;
    }

    /**
     * Check if another area covers a part of this one.
     * 
     * @param other The other area.
     * @return <code>true</code> if so.
     */
    public boolean overlaps(ScreenArea other)
    {
        return x < other.x + other.width
               && other.x < x + width
               && y < other.y + other.height
               && other.y < y + height;
    }

    /**
     * Check if a point is in the area.
     * 
     * @param pointX The horizontal place.
     * @param pointY The vertical place.
     * @return <code>true</code> if inside.
     */
    public boolean contains(double pointX, double pointY)
    {
        return pointX >= x && pointX < x + width && pointY >= y && pointY < y + height;
    }
}
