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
package com.b3dgs.swellwindow.waves;

import java.util.ArrayList;
import java.util.List;

import com.b3dgs.lionengine.render.Mesh;
import com.b3dgs.lionengine.testsupport.RecordedCommand;

/**
 * A column of the waves as the renderer got it, read from the mesh of a command.
 * 
 * @param left The left side, in pixels of the frame, before the viewport.
 * @param right The right side.
 * @param leftTop The first row at the left side.
 * @param rightTop The first row at the right side.
 * @param leftBottom The row after the last one at the left side.
 * @param rightBottom The row after the last one at the right side.
 * @param source The row of the sheet at the first row of the left side.
 */
public record WaveColumn(double left, double right, double leftTop, double rightTop, double leftBottom,
                         double rightBottom, double source)
{
    /** Corners of a column in the mesh, clockwise from the top left. */
    private static final int CORNERS = 4;

    /**
     * Read the columns of a command.
     * 
     * @param command The command.
     * @return The columns, none for a command without mesh.
     */
    public static List<WaveColumn> of(RecordedCommand command)
    {
        final List<WaveColumn> columns = new ArrayList<>();
        final Mesh mesh = command.getMesh();
        if (mesh != null)
        {
            final double x = command.getX();
            final double y = command.getY();
            for (int corner = 0; corner < mesh.getVertexCount(); corner += CORNERS)
            {
                columns.add(new WaveColumn(x + mesh.getX(corner),
                                           x + mesh.getX(corner + 1),
                                           y + mesh.getY(corner),
                                           y + mesh.getY(corner + 1),
                                           y + mesh.getY(corner + CORNERS - 1),
                                           y + mesh.getY(corner + 2),
                                           (double) command.getSourceY() + mesh.getV(corner)));
            }
        }
        return columns;
    }

    /**
     * Get the strip of the sheet the column shows, for a line or a front.
     * 
     * @return The strip, from 0.
     */
    public int getStrip()
    {
        return (int) source / WavePainter.ROWS;
    }

    /**
     * Get the row of the crest at the left side.
     * 
     * @return The row, in pixels of the frame, before the viewport.
     */
    public double getLeftCrest()
    {
        return leftTop + WavePainter.CREST - source % WavePainter.ROWS;
    }

    /**
     * Get the row of the crest at the right side.
     * 
     * @return The row, in pixels of the frame, before the viewport.
     */
    public double getRightCrest()
    {
        return rightTop + WavePainter.CREST - source % WavePainter.ROWS;
    }

    /**
     * Get the rows of the crest of the columns of a sheet at a place of the screen.
     * 
     * @param command The command.
     * @param x The place on the screen, in pixels.
     * @param first The first strip to look at.
     * @param end The strip after the last one.
     * @return The rows on the screen, in pixels.
     */
    public static List<Double> findCrests(RecordedCommand command, double x, int first, int end)
    {
        final double zoom = command.getViewport().zoom();
        final double place = (x - command.getViewport().x()) / zoom;
        final List<Double> rows = new ArrayList<>();
        for (final WaveColumn column : of(command))
        {
            if (column.getStrip() >= first
                && column.getStrip() < end
                && place >= column.left
                && place < column.right)
            {
                final double way = (place - column.left) / (column.right - column.left);
                final double row = column.getLeftCrest() + (column.getRightCrest() - column.getLeftCrest()) * way;
                rows.add(Double.valueOf(command.getViewport().y() + row * zoom));
            }
        }
        return rows;
    }
}
