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

import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.render.LineTable;
import com.b3dgs.lionengine.render.WrapMode;

/**
 * Rows of the picture that go each at its own speed as the eye goes along the coast. The renderer does not zoom what is
 * drawn row by row: each row of the picture is told as many times as it takes rows of the frame.
 */
final class LookoutRows
{
    /** The first row, in pixels of the picture. */
    private final int top;
    /** The number of rows. */
    private final int count;
    /** The rows of the frame. */
    private final LineTable lines;

    /**
     * Create the rows, not moved yet.
     * 
     * @param top The first row, in pixels of the picture.
     * @param count The number of rows.
     */
    LookoutRows(int top, int count)
    {
        super();
        this.top = top;
        this.count = count;
        lines = new LineTable(count * LookoutTuning.ZOOM);
    }

    /**
     * Follow the eye.
     * 
     * @param side The way of the eye along the coast since it looks, in meters.
     * @param first The first column of the image without any way.
     * @param repeat The columns after which the image joins itself, 0 for never.
     */
    void look(double side, int first, int repeat)
    {
        for (int row = 0; row < count; row++)
        {
            final double scale = (top + row + 1.0 / 2.0 - LookoutTuning.HORIZON) / LookoutTuning.EYE_HEIGHT;
            final int way = first + (int) Math.round(side * scale);
            final int start = repeat > 0 ? Math.floorMod(way, repeat) : way;
            for (int line = 0; line < LookoutTuning.ZOOM; line++)
            {
                lines.set(row * LookoutTuning.ZOOM + line,
                          row,
                          start * LineTable.ONE,
                          LineTable.ONE / LookoutTuning.ZOOM);
            }
        }
    }

    /**
     * Lay the rows of an image across the picture.
     * 
     * @param commands The frame to fill.
     * @param texture The texture.
     * @param x The first column of the image in it.
     * @param y The first row of the image in it.
     * @param width The columns of the image, that joins itself if they are fewer than those of the picture.
     * @param alpha The opacity, from 0 to 1.
     */
    void lay(CommandBuffer commands, int texture, int x, int y, int width, double alpha)
    {
        final int place = top * LookoutTuning.ZOOM;
        commands.add(texture, x, y, width, count)
                .position(0.0F, (float) place)
                .lines(lines,
                       LookoutTuning.WIDTH * LookoutTuning.ZOOM,
                       width < LookoutTuning.WIDTH ? WrapMode.REPEAT : WrapMode.CLAMP)
                .alpha((float) alpha);
    }
}
