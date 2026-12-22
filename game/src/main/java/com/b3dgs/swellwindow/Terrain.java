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
package com.b3dgs.swellwindow;

import java.util.Arrays;

/**
 * The terrains of the beach seen from above, from the land to the ocean, in the order of the terrains of
 * {@code tiles/beach-terrains.json}: the number of a terrain in the rules of the tiles is its ordinal.
 */
enum Terrain
{
    /** The dune, over the reach of the water. */
    DUNE,
    /** The sand the water has not covered lately. */
    DRY_SAND,
    /** The sand the water has left: the beach face, or the top of a bar. */
    WET_SAND,
    /** The edge of the water. */
    SPLASH,
    /** Shallow water. */
    WATER,
    /** Deep water. */
    DEEP_WATER;

    /** The terrains, from the land. */
    private static final Terrain[] VALUES = values();

    /**
     * Get the terrain of a cell.
     * 
     * @param cell The place of the cell across the shore.
     * @param water The depth of the water at the middle of the cell, in meters, negative on dry ground.
     * @param shore The lines of the shore along the column of the cell.
     * @return The terrain, before {@link #step(Terrain[], int)} and {@link #thin(Terrain[], int)}.
     */
    static Terrain of(Cell cell, double water, Lines shore)
    {
        final Terrain terrain;
        if (cell.holds(shore.waterline()))
        {
            terrain = SPLASH;
        }
        else if (water > Tuning.VIEW_DEEP)
        {
            terrain = DEEP_WATER;
        }
        else if (water > 0.0)
        {
            terrain = WATER;
        }
        else if (cell.middle() > shore.waterline())
        {
            terrain = WET_SAND;
        }
        else if (cell.middle() < shore.dune())
        {
            terrain = DUNE;
        }
        else
        {
            terrain = cell.middle() < shore.wet() ? DRY_SAND : WET_SAND;
        }
        return terrain;
    }

    /**
     * Bring nearer to the land the terrains that would touch, by a side or a corner, one more than a step nearer to the
     * land: the border of a tile shows the terrain just before its own. The dune and the wet sand may touch, since both
     * show dry sand at their borders.
     * 
     * @param cells The terrains by rows of cells, changed in place.
     * @param width The number of cells in a row.
     */
    static void step(Terrain[] cells, int width)
    {
        // a cell changed for a terrain only matters to the terrains after it: once in their order is enough
        for (int limit = WET_SAND.ordinal(); limit < DEEP_WATER.ordinal(); limit++)
        {
            for (int index = 0; index < cells.length; index++)
            {
                if (cells[index].ordinal() < limit)
                {
                    lower(cells, width, index, VALUES[limit]);
                }
            }
        }
    }

    /**
     * Limit the terrains around a cell.
     * 
     * @param cells The terrains by rows of cells.
     * @param width The number of cells in a row.
     * @param index The cell.
     * @param limit The last terrain its neighbors may have.
     */
    private static void lower(Terrain[] cells, int width, int index, Terrain limit)
    {
        final int tx = index % width;
        final int ty = index / width;
        for (int y = Math.max(0, ty - 1); y <= Math.min(cells.length / width - 1, ty + 1); y++)
        {
            for (int x = Math.max(0, tx - 1); x <= Math.min(width - 1, tx + 1); x++)
            {
                if (cells[y * width + x].compareTo(limit) > 0)
                {
                    cells[y * width + x] = limit;
                }
            }
        }
    }

    /**
     * Draw as shallow the deep water less than two cells wide, whose borders would leave only a dark line.
     * 
     * @param cells The terrains by rows of cells, changed in place.
     * @param width The number of cells in a row.
     */
    static void thin(Terrain[] cells, int width)
    {
        final int[] block =
        {
            0, 1, width, width + 1
        };
        final boolean[] wide = new boolean[cells.length];
        for (int index = 0; index + width + 1 < cells.length; index++)
        {
            final int corner = index;
            if (index % width < width - 1
                && Arrays.stream(block).allMatch(offset -> cells[corner + offset] == DEEP_WATER))
            {
                Arrays.stream(block).forEach(offset -> wide[corner + offset] = true);
            }
        }
        for (int index = 0; index < cells.length; index++)
        {
            if (cells[index] == DEEP_WATER && !wide[index])
            {
                cells[index] = WATER;
            }
        }
    }

    /**
     * The place of a cell across the shore.
     * 
     * @param middle The distance of its middle from the shoreline, in meters, positive toward the ocean.
     * @param size The size of the cell, in meters.
     */
    record Cell(double middle, double size)
    {
        /**
         * Check if a line crosses the cell.
         * 
         * @param line The distance of the line from the shoreline, in meters.
         * @return <code>true</code> if in the cell, its edge on the land side included and the other one excluded: a
         *         line is in one cell of a column.
         */
        boolean holds(double line)
        {
            return line >= middle - size / 2.0 && line < middle + size / 2.0;
        }
    }

    /**
     * The lines of the shore at a place alongshore, each a distance from the shoreline in meters, positive toward the
     * ocean.
     * 
     * @param dune The foot of the dune.
     * @param wet The edge of the sand the water has covered lately.
     * @param waterline The edge of the water.
     */
    record Lines(double dune, double wet, double waterline)
    {
        // Values only.
    }
}
