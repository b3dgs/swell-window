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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.tilemap.TileMap;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;

/**
 * Test {@link BeachMap}.
 */
final class BeachMapTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-9;
    /** Side of a tile, in pixels. */
    private static final int TILE = 32;
    /** Side of a chunk, in cells. */
    private static final int CHUNK = 8;
    /** Side of a chunk, in pixels. */
    private static final int WIDE = CHUNK * TILE;
    /** Steps of the loop of the sea. */
    private static final int TICKS = 24;
    /** Duration of a step of the sea, in seconds, and a little more for the rounding. */
    private static final double TICK_SECONDS = 0.4 + 1.0E-6;
    /** The left of a view in the middle of the beach, in pixels. */
    private static final int LEFT = 1280;
    /** Breaking height of the waves, in meters. */
    private static final double HEIGHT = 0.3;
    /** A beach with bars far out, so an even slope near the shore. */
    private static final Beach FAR = new Beach(List.of(new Bank(250.0, 2.5, 0.0, PeelSide.BOTH, 2.5, 0.0)),
                                               Tuning.BEACH_FACE_SLOPE);
    /** A beach with a bar that dries at low tide. */
    private static final Beach BAR = new Beach(List.of(new Bank(140.0, 0.9, 0.9, PeelSide.LEFT, 2.6, 0.0)),
                                               Tuning.BEACH_FACE_SLOPE);

    /** The renderer. */
    private final RecordingBackend backend = new RecordingBackend();
    /** The map. */
    private final BeachMap map = create();
    /** The part of the beach in view. */
    private final ViewWindow window = new ViewWindow(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT);

    /**
     * Look at the middle of the beach, from the outer limit, without zoom.
     */
    @BeforeEach
    void look()
    {
        window.look((double) LEFT, 0.0, 1.0);
    }

    /**
     * Create a map of the view of the game.
     * 
     * @return The map.
     */
    private BeachMap create()
    {
        final Resources resources = Game.createResources();
        return new BeachMap(resources,
                            backend,
                            new ImageCache(resources, backend),
                            Tuning.VIEW_WIDTH,
                            Tuning.VIEW_HEIGHT,
                            1L);
    }

    /**
     * Create a shore whose tide has not been higher.
     * 
     * @param level The level of the tide, in meters.
     * @return The shore.
     */
    private static Shore shore(double level)
    {
        return new Shore(level, level, HEIGHT);
    }

    /**
     * Get the row of the edge of the water in a column.
     * 
     * @param tx The column.
     * @return The row, from the bottom.
     */
    private int splashRow(int tx)
    {
        int ty = 0;
        while (map.getTerrain(tx, ty) != Terrain.SPLASH)
        {
            ty++;
        }
        return ty;
    }

    /**
     * Assert that no terrain touches one more than a step nearer to the land, and that each tile is of the terrain of
     * its cell.
     */
    private void assertSteps()
    {
        for (int ty = 1; ty < map.getHeight(); ty++)
        {
            for (int tx = 1; tx < map.getWidth(); tx++)
            {
                assertStep(map.getTerrain(tx, ty), map.getTerrain(tx - 1, ty));
                assertStep(map.getTerrain(tx, ty), map.getTerrain(tx, ty - 1));
                assertStep(map.getTerrain(tx, ty), map.getTerrain(tx - 1, ty - 1));
                assertStep(map.getTerrain(tx - 1, ty), map.getTerrain(tx, ty - 1));
            }
        }
    }

    /**
     * Assert that two terrains may touch.
     * 
     * @param first A terrain.
     * @param second The other one.
     */
    private static void assertStep(Terrain first, Terrain second)
    {
        final int nearest = Math.max(1, Math.min(first.ordinal(), second.ordinal()));
        assertTrue(Math.max(first.ordinal(), second.ordinal()) - nearest <= 1, first + " beside " + second);
    }

    /**
     * Release the map.
     */
    @AfterEach
    void close()
    {
        map.close();
    }

    /**
     * Test the place of the cells: the map covers the beach from end to end, a margin of a cell around it.
     */
    @Test
    void testPlaces()
    {
        final double length = Tuning.BEACH_UNITS * Tuning.BEACH_UNIT_WIDTH;

        assertEquals(120, map.getWidth());
        assertEquals(25, map.getHeight());
        assertEquals(-8.0, map.getX(0), PRECISION);
        assertTrue(map.getX(map.getWidth() - 1) > length);
        assertEquals(16.0, map.getX(1) - map.getX(0), PRECISION);
        assertEquals(8.0 - Tuning.VIEW_LAND, map.getY(1), PRECISION);
        assertEquals(24.0 - Tuning.VIEW_LAND, map.getY(2), PRECISION);
    }

    /**
     * Test that a map has nothing to draw before its first beach.
     */
    @Test
    void testEmpty()
    {
        final CommandBuffer frame = new CommandBuffer(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, 1);

        map.render(frame, window);

        assertEquals(0, frame.size());
        assertNull(map.getTerrain(0, 0));
        assertEquals(TileMap.EMPTY, map.getTile(0, 0));
    }

    /**
     * Test that the terrains are in order from the bottom row, the land, to the top row, the ocean, without a bar, and
     * that all of them show.
     */
    @Test
    void testOrder()
    {
        assertTrue(map.show(FAR, shore(0.0)));

        final Set<Terrain> column = new HashSet<>();
        for (int tx = 0; tx < map.getWidth(); tx++)
        {
            column.clear();
            Terrain previous = Terrain.DUNE;
            // the bar rises in the last rows
            for (int ty = 0; map.getY(ty) < 120.0; ty++)
            {
                final Terrain terrain = map.getTerrain(tx, ty);
                assertTrue(terrain.compareTo(previous) >= 0, terrain + " over " + previous);
                column.add(terrain);
                previous = terrain;
            }
            assertTrue(column.size() >= Terrain.values().length - 1, column.toString());
            assertSame(Terrain.DEEP_WATER, previous);
        }
        assertTrue(column.contains(Terrain.SPLASH));
        assertSteps();
    }

    /**
     * Test that the tide moves the edge of the water: a higher tide puts it lower on the screen, nearer to the dune.
     */
    @Test
    void testTide()
    {
        map.show(FAR, shore(-1.5));
        final int low = splashRow(5);
        map.show(FAR, shore(0.0));
        final int mean = splashRow(5);
        map.show(FAR, shore(1.5));
        final int high = splashRow(5);

        assertTrue(high < mean && mean < low, high + " " + mean + " " + low);
        assertEquals(0.0, map.getY(mean), 8.0);
        assertEquals(45.0, map.getY(low), 8.0);
        assertEquals(-45.0, map.getY(high), 8.0);
    }

    /**
     * Test that the sand stays wet down to the highest waterline of the last hours.
     */
    @Test
    void testWetSand()
    {
        map.show(FAR, shore(-1.5));
        final int splash = splashRow(5);
        assertSame(Terrain.DRY_SAND, map.getTerrain(5, splash - 4));

        assertTrue(map.show(FAR, new Shore(-1.5, 1.0, HEIGHT)));

        assertEquals(splash, splashRow(5));
        assertSame(Terrain.WET_SAND, map.getTerrain(5, splash - 4));
    }

    /**
     * Test that a bar out of the water shows as wet sand with splash around it, and that the terrains never jump, at
     * any level.
     */
    @Test
    void testBar()
    {
        for (double level = -2.2; level < 2.3; level += 0.1)
        {
            map.show(BAR, shore(level));
            assertSteps();
        }
        map.show(BAR, shore(-1.2));
        int row = splashRow(59) + 1;
        while (row < map.getHeight() && map.getTerrain(59, row) != Terrain.WET_SAND)
        {
            row++;
        }
        assertTrue(row < map.getHeight(), "no dried bar");
        assertSame(Terrain.SPLASH, map.getTerrain(59, row - 1));
        assertSame(Terrain.DEEP_WATER, map.getTerrain(59, map.getHeight() - 1));
    }

    /**
     * Test that the edge of the water stays straight at the highest tides, the dune giving way.
     */
    @Test
    void testHighestTide()
    {
        final double highest = Tuning.TIDE_COEFFICIENT_MAX / 100.0 * Tuning.TIDE_HALF_RANGE;
        map.show(FAR, shore(highest));

        final int row = splashRow(0);
        assertEquals(-30.0 * highest, map.getY(row), 8.0);
        for (int tx = 0; tx < map.getWidth(); tx++)
        {
            assertEquals(row, splashRow(tx));
            assertSame(Terrain.WET_SAND, map.getTerrain(tx, row - 1));
        }
        assertSteps();
    }

    /**
     * Test that a map changed step by step has the tiles of a map made at once, and that the same shore changes
     * nothing.
     */
    @Test
    void testChange()
    {
        for (double level = 1.5; level > -1.5; level -= 0.05)
        {
            map.show(BAR, shore(level));
        }
        map.show(FAR, shore(0.3));
        map.show(BAR, shore(-1.0));
        assertFalse(map.show(BAR, shore(-1.0)));

        try (BeachMap other = create())
        {
            other.show(BAR, shore(-1.0));
            for (int ty = 0; ty < map.getHeight(); ty++)
            {
                for (int tx = 0; tx < map.getWidth(); tx++)
                {
                    assertSame(other.getTerrain(tx, ty), map.getTerrain(tx, ty));
                    assertEquals(other.getTile(tx, ty), map.getTile(tx, ty));
                }
            }
        }
    }

    /**
     * Test that the plain tiles have variants.
     */
    @Test
    void testVariants()
    {
        map.show(FAR, shore(0.0));

        final Set<Integer> tiles = new HashSet<>();
        final int row = splashRow(0) + 3;
        for (int tx = 0; tx < map.getWidth(); tx++)
        {
            assertSame(Terrain.WATER, map.getTerrain(tx, row));
            tiles.add(Integer.valueOf(map.getTile(tx, row)));
        }
        assertEquals(4, tiles.size());
    }

    /**
     * Get the number of cells of the terrains that move in the chunks of the view.
     * 
     * @return The number of cells.
     */
    private int getSeaCells()
    {
        int cells = 0;
        for (int ty = 0; ty < map.getHeight(); ty++)
        {
            for (int tx = LEFT / WIDE * CHUNK; tx < (LEFT + Tuning.VIEW_WIDTH) / WIDE * CHUNK + CHUNK; tx++)
            {
                if (map.getTerrain(tx, ty).compareTo(Terrain.SPLASH) >= 0)
                {
                    cells++;
                }
            }
        }
        return cells;
    }

    /**
     * Get the places in the sheet of the tiles drawn for the cells that move.
     * 
     * @return The column and the row of each, in the order they are drawn.
     */
    private List<List<Integer>> drawSea()
    {
        final CommandBuffer frame = new CommandBuffer(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, 1);
        map.render(frame, window);
        backend.present(frame);
        return backend.getLastFrame()
                      .stream()
                      .filter(command -> command.getSourceWidth() <= TILE)
                      .map(command -> List.of(Integer.valueOf(command.getSourceX() / TILE),
                                              Integer.valueOf(command.getSourceY() / TILE)))
                      .toList();
    }

    /**
     * Test that the sea moves in a loop: the same variants and shapes, all the terrains on one clock, back to the first
     * frame after the last one, while the cells of the map stay.
     */
    @Test
    void testAnimation()
    {
        map.show(FAR, shore(0.0));
        final int tile = map.getTile(3, splashRow(3) + 3);
        final List<List<Integer>> first = drawSea();
        assertEquals(first, drawSea());

        List<List<Integer>> last = first;
        final Set<List<List<Integer>>> pictures = new HashSet<>();
        for (int tick = 0; tick < TICKS; tick++)
        {
            pictures.add(last);
            map.update(TICK_SECONDS);
            final List<List<Integer>> next = drawSea();
            assertNotEquals(last, next);
            assertEquals(first.stream().map(place -> place.get(0)).toList(),
                         next.stream().map(place -> place.get(0)).toList());
            assertEquals(tile, map.getTile(3, splashRow(3) + 3));
            last = next;
        }
        assertEquals(TICKS, pictures.size());
        assertEquals(first, last);
    }

    /**
     * Test that a frame takes a command per chunk, not per cell but those of the sea, and that closing releases the
     * textures.
     */
    @Test
    void testRender()
    {
        final CommandBuffer frame = new CommandBuffer(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, 1);
        map.show(FAR, shore(0.0));

        map.render(frame, window);
        backend.present(frame);

        final List<RecordedCommand> commands = backend.getLastFrame();
        assertEquals(18, commands.stream().filter(command -> command.getSourceWidth() > TILE).count());
        final int cells = getSeaCells();
        final int around = 2 * map.getWidth();
        assertTrue(frame.size() - 18 <= cells && frame.size() - 18 >= cells - around, frame.size() + " " + cells);
        final int texture = commands.get(0).getTexture();
        assertNotNull(backend.getPixels(texture));
        map.close();
        assertFalse(backend.isAlive(texture));
    }
}
