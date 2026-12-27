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
package com.b3dgs.swellwindow.shore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.lionengine.tilemap.TileMap;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Bank;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewWindow;

/**
 * Test {@link BeachMap}.
 */
final class BeachMapTest
{
    /** Side of a tile, in pixels. */
    private static final int TILE = 32;
    /** Tiles in a row of the sheet. */
    private static final int TILES = 64;
    /** The first row of each terrain in the sheet. */
    private static final int[] FIRST_ROWS = {0, 1, 2, 3, 11, 35};
    /** The first column of cells of the view. */
    private static final int FIRST = 41;
    /** The columns of cells of the view. */
    private static final int VIEW = 40;
    /** Frames of the loop of the ripples. */
    private static final int TICKS = 32;
    /** First row of the frames of the ripples in the sheet. */
    private static final int RIPPLES = 44;
    /** The row of the variants of the sea past the ones of the blocks, in the sheet. */
    private static final int MORE = RIPPLES - 1;
    /** Variants of a plain tile of the sea. */
    private static final int VARIANTS = 8;
    /** A frame of the ripples, in seconds, and a little more for the rounding. */
    private static final double TICK_SECONDS = 0.1 + 1.0E-6;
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
     * Draw the map, which paints what is in the view.
     * 
     * @return The commands.
     */
    private List<RecordedCommand> draw()
    {
        return BeachPicture.capture(backend, map, window);
    }

    /**
     * Get the terrain of the tile of a cell, by its row in the sheet.
     * 
     * @param tx The column.
     * @param ty The row, from the bottom.
     * @return The terrain.
     */
    private Terrain getTerrain(int tx, int ty)
    {
        final int row = map.getTile(tx, ty) / TILES;
        if (row == MORE)
        {
            // the foam that no map has, then the water, the deep water and the splash
            final int part = map.getTile(tx, ty) % TILES / (VARIANTS / 2);
            return part > 2 ? Terrain.SPLASH : List.of(Terrain.WATER, Terrain.DEEP_WATER).get(part - 1);
        }
        int terrain = Terrain.values().length - 1;
        while (row < FIRST_ROWS[terrain])
        {
            terrain--;
        }
        return Terrain.values()[terrain];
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
     * Test that the map covers the beach from end to end, a margin of a cell around it, and the open sea of the far view
     * over it, all of deep water.
     */
    @Test
    void testSize()
    {
        final double length = Tuning.BEACH_UNITS * Tuning.BEACH_UNIT_WIDTH * Tuning.VIEW_SCALE;

        assertEquals(401, map.getWidth());
        assertEquals(25 + SeaTuning.SEA_FAR_ROWS / TILE, map.getHeight());
        assertTrue((map.getWidth() - 2) * TILE >= length);
        assertTrue((map.getHeight() - 2) * TILE >= Tuning.VIEW_HEIGHT);
    }

    /**
     * Test that a map has nothing to draw before its first beach.
     */
    @Test
    void testEmpty()
    {
        assertEquals(0, draw().size());
        map.update(1.0);
        assertEquals(0, draw().size());
        assertEquals(TileMap.EMPTY, map.getTile(0, 0));
    }

    /**
     * Test that the tiles are in order from the bottom row, the land, to the top row, the ocean, without a bar, and
     * that they are plain ones: the limits are painted over them.
     */
    @Test
    void testOrder()
    {
        map.show(FAR, shore(0.0));
        draw();

        final Set<Terrain> terrains = new HashSet<>();
        final Set<Integer> shapes = new HashSet<>();
        for (int tx = FIRST; tx < FIRST + VIEW; tx++)
        {
            Terrain previous = Terrain.DUNE;
            // the bar rises in the last rows
            for (int ty = 0; ty < 15; ty++)
            {
                final Terrain terrain = getTerrain(tx, ty);
                assertTrue(terrain.compareTo(previous) >= 0, terrain + " over " + previous);
                terrains.add(terrain);
                shapes.add(Integer.valueOf(map.getTile(tx, ty) % TILES));
                previous = terrain;
            }
            assertSame(Terrain.DEEP_WATER, previous);
        }
        assertTrue(terrains.containsAll(Set.of(Terrain.DRY_SAND, Terrain.WATER, Terrain.DEEP_WATER)));
        assertTrue(shapes.stream().allMatch(shape -> shape.intValue() < 12 || shape.intValue() / 4 == 4));
    }

    /**
     * Test that at the highest tide wet sand lies all along the water, the dune giving way.
     */
    @Test
    void testHighestTide()
    {
        final double highest = Tuning.TIDE_COEFFICIENT_MAX / 100.0 * Tuning.TIDE_HALF_RANGE;
        map.show(FAR, shore(highest));

        final BeachPicture picture = BeachPicture.ofGround(backend, map, window);
        final int edge = (int) (Tuning.VIEW_HEIGHT - (FAR.waterline(0.0, highest) + Tuning.VIEW_LAND) * 2.0);
        for (int x = 0; x < Tuning.VIEW_WIDTH; x++)
        {
            // the sand is redder than any water
            assertTrue((picture.get(x, edge - 3) >> 16) < 0xDB);
            assertTrue((picture.get(x, edge + 3) >> 16 & 0xFF) > (picture.get(x, edge + 3) & 0xFF));
            assertTrue((picture.get(x, edge + 15) >> 16 & 0xFF) > (picture.get(x, edge + 15) & 0xFF));
        }
    }

    /**
     * Test that a map changed step by step has the tiles and the pixels of a map made at once.
     */
    @Test
    void testChange()
    {
        for (double level = 1.5; level > -1.5; level -= 0.05)
        {
            map.show(BAR, shore(level));
            draw();
        }
        map.show(FAR, shore(0.3));
        draw();
        map.show(BAR, shore(-1.0));

        try (BeachMap other = create())
        {
            other.show(BAR, shore(-1.0));
            final BeachPicture one = BeachPicture.of(backend, map, window);
            final BeachPicture two = BeachPicture.of(backend, other, window);
            for (int row = 0; row < Tuning.VIEW_HEIGHT; row++)
            {
                for (int x = 0; x < Tuning.VIEW_WIDTH; x += 5)
                {
                    assertEquals(two.get(x, row), one.get(x, row));
                }
            }
            for (int ty = 0; ty < map.getHeight(); ty++)
            {
                for (int tx = FIRST; tx < FIRST + VIEW; tx++)
                {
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
        draw();

        final Set<Integer> tiles = new HashSet<>();
        for (int tx = FIRST; tx < FIRST + VIEW; tx++)
        {
            assertSame(Terrain.WATER, getTerrain(tx, 9));
            tiles.add(Integer.valueOf(map.getTile(tx, 9)));
        }
        assertEquals(VARIANTS, tiles.size());
    }

    /**
     * Get the places in their sheet of the tiles drawn for the cells of the sea.
     * 
     * @return The column and the row of each, in the order they are drawn.
     */
    private List<List<Integer>> drawSea()
    {
        return draw().stream()
                     .filter(command -> command.getSourceWidth() <= TILE && !BeachPicture.isPainted(backend, command))
                     .map(command -> List.of(Integer.valueOf(command.getSourceX() / TILE),
                                             Integer.valueOf(command.getSourceY() / TILE)))
                     .toList();
    }

    /**
     * Get the variant of a tile drawn.
     * 
     * @param place The column and the row in the sheet.
     * @return The variant, from 0.
     */
    private static int getVariant(List<Integer> place)
    {
        return place.get(0).intValue() % VARIANTS;
    }

    /**
     * Test that the sea moves in a loop: the same variants, all the terrains on one clock, back to the first frame after
     * the last one, while the cells of the map stay.
     */
    @Test
    void testAnimation()
    {
        map.show(FAR, shore(0.0));
        final List<List<Integer>> first = drawSea();
        final int tile = map.getTile(FIRST, 9);
        assertEquals(first, drawSea());

        List<List<Integer>> last = first;
        final Set<List<List<Integer>>> pictures = new HashSet<>();
        for (int tick = 0; tick < TICKS; tick++)
        {
            pictures.add(last);
            map.update(TICK_SECONDS);
            final List<List<Integer>> next = drawSea();
            assertNotEquals(last, next);
            assertEquals(first.stream().map(BeachMapTest::getVariant).toList(),
                         next.stream().map(BeachMapTest::getVariant).toList());
            assertEquals(tile, map.getTile(FIRST, 9));
            last = next;
        }
        assertEquals(TICKS, pictures.size());
        assertEquals(first, last);
    }

    /**
     * Test that the painted cells keep in step with the tiles beside them: a pixel of deep water in a painted cell is
     * the one the plain tile has there, at any step.
     */
    @Test
    void testInStep()
    {
        map.show(FAR, shore(0.0));
        for (int tick = 0; tick < TICKS; tick++)
        {
            final Set<Integer> steps = new HashSet<>();
            for (final RecordedCommand command : draw())
            {
                if (command.getSourceWidth() == TILE && !BeachPicture.isPainted(backend, command))
                {
                    final int row = command.getSourceY() / TILE - RIPPLES;
                    final int rank = (row * TILES + command.getSourceX() / TILE) / VARIANTS;
                    steps.add(Integer.valueOf(rank % TICKS));
                }
            }
            assertEquals(Set.of(Integer.valueOf(tick)), steps);
            map.update(TICK_SECONDS);
        }
    }

    /**
     * Test that a frame takes a command per chunk and per cell of the sea, and few more for the limits, and that closing
     * releases the textures.
     */
    @Test
    void testRender()
    {
        map.show(FAR, shore(0.0));

        final List<RecordedCommand> commands = draw();

        assertEquals(18, commands.stream().filter(command -> command.getSourceWidth() > TILE).count());
        final long painted = commands.stream().filter(command -> BeachPicture.isPainted(backend, command)).count();
        // the straight limits: the deep water twice, the splash and the edge of the water, the wet sand, the dune
        assertTrue(painted > 4 * VIEW && painted < 12 * VIEW, "painted " + painted);
        assertTrue(commands.size() < (VIEW + 8) * map.getHeight() + painted);
        final int texture = commands.get(0).getTexture();
        final int page = commands.get(commands.size() - 1).getTexture();
        assertNotNull(backend.getPixels(texture));
        assertTrue(backend.isAlive(page));
        map.close();
        assertFalse(backend.isAlive(texture));
        assertFalse(backend.isAlive(page));
    }
}
