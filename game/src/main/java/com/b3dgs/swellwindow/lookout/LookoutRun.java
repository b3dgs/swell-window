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

import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.render.CommandBuffer;

/**
 * Lays strips of an image column after column, those that follow each other in the picture and in the image in one
 * command.
 */
final class LookoutRun
{
    /** Width of a column, in pixels. */
    static final int STEP = 4;
    /** Steps of the opacity: close ones are laid together. */
    private static final double SHADES = 16.0;

    /** The frame to fill. */
    private CommandBuffer commands;
    /** The image. */
    private Image image;
    /** The first column laid, in pixels. */
    private int left;
    /** The columns laid, in pixels, 0 for none. */
    private int width;
    /** The first column of the image. */
    private int sourceX;
    /** The first row of the image. */
    private int sourceY;
    /** The number of rows. */
    private int rows;
    /** The first row in the picture. */
    private int top;
    /** The opacity, in steps. */
    private int shade;

    /**
     * Create a run without any image.
     */
    LookoutRun()
    {
        super();
    }

    /**
     * Start with an image.
     * 
     * @param frame The frame to fill.
     * @param strips The image.
     */
    void start(CommandBuffer frame, Image strips)
    {
        commands = frame;
        image = strips;
        width = 0;
    }

    /**
     * Lay a column.
     * 
     * @param column The rank of the column in the picture.
     * @param x The first column of the image.
     * @param y The first row of the image.
     * @param count The number of rows.
     * @param row The first row in the picture.
     * @param alpha The opacity, from 0 to 1.
     */
    void add(int column, int x, int y, int count, int row, double alpha)
    {
        final int nextShade = (int) Math.round(alpha * SHADES);
        if (count > 0 && nextShade > 0)
        {
            final boolean same = y == sourceY && count == rows && row == top && nextShade == shade;
            if (!same || !isNext(column, x))
            {
                end();
                left = column * STEP;
                sourceX = x;
                sourceY = y;
                rows = count;
                top = row;
                shade = nextShade;
            }
            width += STEP;
        }
    }

    /**
     * Check if a column follows the last one, in the picture and in the image.
     * 
     * @param column The rank of the column in the picture.
     * @param x The first column of the image.
     * @return <code>true</code> if so.
     */
    private boolean isNext(int column, int x)
    {
        return width > 0 && column * STEP == left + width && x == sourceX + width;
    }

    /**
     * Lay what is left.
     */
    void end()
    {
        if (width > 0)
        {
            commands.add(image.getTexture(),
                         image.getTextureX() + sourceX,
                         image.getTextureY() + sourceY,
                         width,
                         rows)
                    .position((float) left, (float) top)
                    .alpha((float) (shade / SHADES));
            width = 0;
        }
    }
}
