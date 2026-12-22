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

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.b3dgs.lionengine.Configuration;
import com.b3dgs.lionengine.JsonArray;
import com.b3dgs.lionengine.JsonReader;
import com.b3dgs.lionengine.resources.ResourceKey;

/**
 * Test {@link Terrain}.
 */
final class TerrainTest
{
    /** Size of a cell, in meters. */
    private static final double SIZE = 16.0;
    /** The foot of the dune, in meters. */
    private static final double DUNE = -90.0;
    /** The largest rules file read, in bytes. */
    private static final int LIMIT = 1 << 20;

    /**
     * Read terrains drawn with their ordinals.
     * 
     * @param rows The rows of cells.
     * @return The terrains.
     */
    private static Terrain[] read(String... rows)
    {
        return String.join("", rows).chars().mapToObj(c -> Terrain.values()[c - '0']).toArray(Terrain[]::new);
    }

    /**
     * Assert the terrains after {@link Terrain#step(Terrain[], int)}.
     * 
     * @param expected The expected rows.
     * @param rows The rows before.
     */
    private static void assertStep(String[] expected, String... rows)
    {
        final Terrain[] cells = read(rows);
        Terrain.step(cells, rows[0].length());
        assertArrayEquals(read(expected), cells);
    }

    /**
     * Test the terrain of a cell on a beach face of slope 1/30, by its place, the level of the tide and the highest
     * level lately.
     * 
     * @param middle The distance of the middle of the cell from the shoreline, in meters.
     * @param level The level of the tide, in meters.
     * @param highest The highest level lately, in meters.
     * @param expected The terrain.
     */
    @ParameterizedTest
    @CsvSource(
    {
        "-104,  0.0,  0.0, DUNE",
        "-88,   0.0,  0.0, DRY_SAND",
        "-40,   0.0,  0.0, DRY_SAND",
        "-24,   0.0,  0.0, WET_SAND",
        "-8.5,  0.0,  0.0, WET_SAND",
        "-8,    0.0,  0.0, WET_SAND",
        "-7.5,  0.0,  0.0, SPLASH",
        "8,     0.0,  0.0, SPLASH",
        "8.5,   0.0,  0.0, WATER",
        "90,    0.0,  0.0, WATER",
        "91,    0.0,  0.0, DEEP_WATER",
        "8,     1.0,  1.0, WATER",
        "-30,   1.0,  1.0, SPLASH",
        "61,    1.0,  1.0, DEEP_WATER",
        "8,    -1.0, -1.0, WET_SAND",
        "-8,   -1.0, -1.0, DRY_SAND",
        "-8,   -1.0,  1.0, WET_SAND",
        "30,   -1.0,  1.0, SPLASH",
        "110,  -1.0,  1.0, WATER",
        "-95,   2.0,  2.5, DUNE"
    })
    void testCell(double middle, double level, double highest, Terrain expected)
    {
        final Terrain.Lines lines = new Terrain.Lines(DUNE, -30.0 * highest - Tuning.VIEW_RUN_UP, -30.0 * level);

        assertSame(expected, Terrain.of(new Terrain.Cell(middle, SIZE), middle / 30.0 + level, lines));
    }

    /**
     * Test that the top of a bar out of the water is wet sand, beyond the waterline.
     */
    @Test
    void testCellDriedBar()
    {
        final Terrain.Lines lines = new Terrain.Lines(DUNE, -30.0, 30.0);

        assertSame(Terrain.WET_SAND, Terrain.of(new Terrain.Cell(130.0, SIZE), -0.1, lines));
        assertSame(Terrain.WET_SAND, Terrain.of(new Terrain.Cell(130.0, SIZE), 0.0, lines));
        assertSame(Terrain.WATER, Terrain.of(new Terrain.Cell(130.0, SIZE), 0.1, lines));
    }

    /**
     * Test that a line is in one cell of a column only, the one it enters from the land.
     */
    @Test
    void testCellHolds()
    {
        final Terrain.Cell cell = new Terrain.Cell(8.0, SIZE);

        assertTrue(cell.holds(0.0));
        assertTrue(cell.holds(15.9));
        assertFalse(cell.holds(16.0));
        assertFalse(cell.holds(-0.1));
        assertTrue(new Terrain.Cell(24.0, SIZE).holds(16.0));
    }

    /**
     * Test that a terrain touches, sides and corners, only those one step nearer to the land at most.
     */
    @Test
    void testStep()
    {
        assertStep(new String[] {"0234555"}, "0555555");
        assertStep(new String[] {"1234555"}, "1255555");
        assertStep(new String[] {"44444", "43334", "43234", "43334", "44444"},
                   "55555",
                   "55555",
                   "55255",
                   "55555",
                   "55555");
        assertStep(new String[] {"12", "22"}, "14", "44");
    }

    /**
     * Test that terrains in order are left as they are, the wet sand beside the dune too.
     */
    @Test
    void testStepInOrder()
    {
        assertStep(new String[] {"0011", "0022", "2223", "3333", "4444", "5555"},
                   "0011",
                   "0022",
                   "2223",
                   "3333",
                   "4444",
                   "5555");
        assertStep(new String[] {"5432102"}, "5432102");
    }

    /**
     * Test that deep water keeps only its parts two cells wide at least, both ways.
     */
    @Test
    void testThin()
    {
        final Terrain[] cells = read("554445", "555554", "444454", "554445");

        Terrain.thin(cells, 6);

        assertArrayEquals(read("554444", "554444", "444444", "444444"), cells);
    }

    /**
     * Test that the ordinals of the terrains are their numbers in the rules of the tiles.
     */
    @Test
    void testRulesOrder()
    {
        final String name = "tiles/beach-terrains.json";
        final byte[] bytes = Game.createResources().readBytes(new ResourceKey(name), LIMIT);
        final JsonArray terrains = new Configuration(new JsonReader().read(bytes, name).asObject()).getArray("terrains");
        final List<String> expected = new ArrayList<>();
        final List<String> names = new ArrayList<>();
        for (final Terrain terrain : Terrain.values())
        {
            expected.add(new Configuration(terrains.get(terrain.ordinal()).asObject()).getString("name"));
            names.add(terrain.name().toLowerCase(Locale.ROOT).replace('_', '-'));
        }

        assertEquals(expected, names);
    }
}
