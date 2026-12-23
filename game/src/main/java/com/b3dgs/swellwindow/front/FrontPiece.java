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

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.AnimationLoop;
import com.b3dgs.lionengine.graphics.SpriteSheet;

/**
 * A piece of the picture, with its cells for a surfer that goes to the right and for one that goes to the left: no cell
 * is turned by the game.
 * 
 * @param sheet The sheet.
 * @param right The cells to the right.
 * @param left The cells to the left, the same for a piece without side.
 */
public record FrontPiece(SpriteSheet sheet, Animation right, Animation left)
{
    /**
     * Get the name of an animation with its side.
     * 
     * @param name The name without its side.
     * @param toLeft <code>true</code> for a surfer that goes to the left of the picture.
     * @return The name.
     */
    public static String getName(String name, boolean toLeft)
    {
        return name + (toLeft ? "_left" : "_right");
    }

    /**
     * Get the animation of a side.
     * 
     * @param toLeft <code>true</code> for a surfer that goes to the left of the picture.
     * @return The animation.
     */
    Animation getAnimation(boolean toLeft)
    {
        return toLeft ? left : right;
    }

    /**
     * Get the cell at a time, with the times of the sheet.
     * 
     * @param time The time since the start, in seconds.
     * @param toLeft <code>true</code> for a surfer that goes to the left of the picture.
     * @return The cell of the sheet: the last one after the end of a piece played once.
     */
    int getCell(double time, boolean toLeft)
    {
        final Animation cells = getAnimation(toLeft);
        final int count = cells.getFrameCount();
        final int rank = (int) (time / cells.getFrameDuration(0));
        return cells.getFrame(cells.getLoop() == AnimationLoop.LOOP ? rank % count : Math.min(rank, count - 1));
    }

    /**
     * Get the time a piece played once lasts.
     * 
     * @return The time, in seconds.
     */
    double getSeconds()
    {
        return right.getFrameCount() * right.getFrameDuration(0);
    }
}
