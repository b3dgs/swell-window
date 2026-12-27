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
package com.b3dgs.swellwindow.lookout;

import com.b3dgs.lionengine.graphics.Animation;
import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.render.CommandBuffer;

/**
 * Draws the small things of the lookout, each one by its foot.
 */
final class LookoutThings
{
    /** Column of the foot of a thing in its cell, in pixels. */
    private static final int FOOT_X = 20;
    /** Row under the foot of a thing in its cell, in pixels. */
    private static final int FOOT_Y = 29;

    /** The things. */
    private final SpriteSheet sheet;
    /** The frame to fill. */
    private CommandBuffer commands;

    /**
     * Create the drawing.
     * 
     * @param sheet The things.
     */
    LookoutThings(SpriteSheet sheet)
    {
        super();
        this.sheet = sheet;
    }

    /**
     * Start a frame.
     * 
     * @param frame The frame to fill.
     */
    void start(CommandBuffer frame)
    {
        commands = frame;
    }

    /**
     * Find a thing.
     * 
     * @param name Its name.
     * @return Its frames.
     */
    Animation find(String name)
    {
        return sheet.getAnimation(name);
    }

    /**
     * Find the things of a kind.
     * 
     * @param start The start of their names, before their number.
     * @param end The end of their names.
     * @param count How many there are, their numbers from 1.
     * @return The frames of each one.
     */
    Animation[] find(String start, String end, int count)
    {
        final Animation[] found = new Animation[count];
        for (int index = 0; index < count; index++)
        {
            found[index] = find(start + (index + 1) + end);
        }
        return found;
    }

    /**
     * Draw a thing.
     * 
     * @param thing Its frames.
     * @param time The time of its animation, in seconds.
     * @param column The column of its foot, in pixels of the picture.
     * @param row The row under its foot, in pixels of the picture.
     * @param alpha The opacity, from 0 to 1.
     */
    void draw(Animation thing, double time, double column, double row, double alpha)
    {
        final int cell = thing.getFrameAt(time);
        final long x = Math.round(column) - FOOT_X;
        final long y = Math.round(row) - FOOT_Y;
        if (x > -sheet.getCellWidth() && x < LookoutTuning.WIDTH && y < LookoutTuning.HEIGHT)
        {
            final Image image = sheet.getImage();
            commands.add(image.getTexture(),
                         image.getTextureX() + sheet.getCellX(cell),
                         image.getTextureY() + sheet.getCellY(cell),
                         sheet.getCellWidth(),
                         sheet.getCellHeight())
                    .position((float) x, (float) y)
                    .alpha((float) alpha);
        }
    }
}
