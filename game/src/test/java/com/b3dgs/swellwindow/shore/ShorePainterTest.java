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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.IntPredicate;
import java.util.function.IntToDoubleFunction;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.graphics.Image;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Bank;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Current;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.surfer.SurferSea;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Test {@link ShorePainter} and {@link ShorePages} over their {@link BeachMap}: the limits the player sees are those of
 * the bed, at the pixel.
 */
final class ShorePainterTest
{
    /** Bank units of the formed beach: a row of banks at the left of the coast, without its groynes. */
    private static final int UNITS = 7;
    /** Side of a tile, in pixels. */
    private static final int TILE = 32;
    /** Column of the plain tile of a terrain with borders, in the sheet. */
    private static final int PLAIN = 16;
    /** Tiles in a row of the sheet. */
    private static final int ROW = 64;
    /** Left of the view, in pixels. */
    private static final int LEFT = 1284;
    /** Columns looked at together, in pixels. */
    private static final int SPAN = 128;
    /** Rows looked at on each side of a limit, in pixels. */
    private static final int REACH = 22;
    /** The levels of the tide, in meters. */
    private static final double[] LEVELS = {-1.6, -0.7, 0.3, 1.1};
    /** A straight beach. */
    private static final Beach FAR = new Beach(List.of(new Bank(250.0, 2.5, 0.0, PeelSide.BOTH, 2.5, 0.0)),
                                               Tuning.BEACH_FACE_SLOPE);

    /** The renderer. */
    private final RecordingBackend backend = new RecordingBackend();
    /** The images. */
    private final ImageCache images = new ImageCache(Game.createResources(), backend);
    /** The tiles. */
    private final Image sheet = images.load(new ResourceKey("tiles/beach.png"));
    /** The beach of a game, well formed. */
    private final Beach formed = new Sandbanks(new Weather(11L), 11L, UNITS, Tuning.BEACH_FACE_SLOPE).at(80);
    /** The map. */
    private final BeachMap map = new BeachMap(Game.createResources(),
                                              backend,
                                              images,
                                              Tuning.VIEW_WIDTH,
                                              Tuning.VIEW_HEIGHT,
                                              1L);
    /** The part of the beach in view. */
    private final ViewWindow window = new ViewWindow(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT);

    /**
     * Get the place alongshore of a column of the view.
     * 
     * @param column The column, in pixels.
     * @return The place of its middle, in meters.
     */
    private static double toX(int column)
    {
        return (LEFT + column + 0.5) / Tuning.VIEW_SCALE;
    }

    /**
     * Get the row of the view of a distance from the shoreline.
     * 
     * @param y The distance, in meters.
     * @return The row, in pixels.
     */
    private static double toRow(double y)
    {
        return Tuning.VIEW_HEIGHT - (y + Tuning.VIEW_LAND) * Tuning.VIEW_SCALE;
    }

    /**
     * Get the distance from the shoreline of a row of the view.
     * 
     * @param row The row, in pixels.
     * @return The distance, in meters.
     */
    private static double toY(double row)
    {
        return (Tuning.VIEW_HEIGHT - row) / Tuning.VIEW_SCALE - Tuning.VIEW_LAND;
    }

    /**
     * Create a shore whose tide has been higher.
     * 
     * @param level The level of the tide, in meters.
     * @return The shore.
     */
    private static Shore shore(double level)
    {
        return new Shore(level, Math.max(0.2, level), 0.5);
    }

    /**
     * Look at the middle of the beach, without zoom.
     */
    @BeforeEach
    void look()
    {
        window.look((double) LEFT, 0.0, 1.0);
    }

    /**
     * Release the images.
     */
    @AfterEach
    void close()
    {
        sheet.release();
        map.close();
    }

    /**
     * Get the mean color of a plain tile.
     * 
     * @param row The row of the tile in the sheet.
     * @param column The column of the tile in the sheet.
     * @return The red, the green and the blue, from 0 to 255.
     */
    private double[] mean(int row, int column)
    {
        final double[] mean = new double[3];
        for (int pixel = 0; pixel < TILE * TILE; pixel++)
        {
            add(mean, sheet.getPixel(column * TILE + pixel % TILE, row * TILE + pixel / TILE), TILE * TILE);
        }
        return mean;
    }

    /**
     * Add a color to a mean.
     * 
     * @param mean The mean.
     * @param color The color.
     * @param count The number of colors of the mean.
     */
    private static void add(double[] mean, int color, int count)
    {
        for (int part = 0; part < mean.length; part++)
        {
            mean[part] += (color >> 16 - 8 * part & 0xFF) / (double) count;
        }
    }

    /**
     * Get the distance of a drawn limit from where the bed has it: where the mean color of the pixels along the limit,
     * that many rows away from it, is halfway between those of both sides.
     * 
     * @param picture The picture.
     * @param first The first column.
     * @param rows The row of the limit of each column.
     * @param over The mean color on the side of the ocean.
     * @param under The mean color on the side of the land.
     * @return The distance, in pixels, positive toward the land.
     */
    private static double findShift(BeachPicture picture,
                                    int first,
                                    IntToDoubleFunction rows,
                                    double[] over,
                                    double[] under)
    {
        double last = 0.0;
        double shift = Double.NaN;
        for (int away = -REACH; away <= REACH && Double.isNaN(shift); away++)
        {
            final double[] mean = new double[3];
            for (int column = first; column < first + SPAN; column++)
            {
                add(mean, picture.get(column, (int) Math.floor(rows.applyAsDouble(column)) + away), SPAN);
            }
            double way = 0.0;
            double whole = 0.0;
            for (int part = 0; part < 3; part++)
            {
                way += (mean[part] - over[part]) * (under[part] - over[part]);
                whole += (under[part] - over[part]) * (under[part] - over[part]);
            }
            final double at = way / whole;
            if (at >= 0.5)
            {
                shift = away - (at - 0.5) / Math.max(1.0E-6, at - last);
            }
            last = at;
        }
        return shift;
    }

    /**
     * Check if a limit can be measured in some columns: in the view, not steep, without jump, and with nothing else near
     * it.
     * 
     * @param first The first column.
     * @param rows The row of the limit of each column.
     * @param clear Tells if a column has only the terrain of each side near the limit.
     * @return <code>true</code> if so.
     */
    private static boolean isEven(int first, IntToDoubleFunction rows, IntPredicate clear)
    {
        boolean even = true;
        for (int column = first; column < first + SPAN && even; column++)
        {
            final double row = rows.applyAsDouble(column);
            even = row > REACH + 1.0
                   && row < Tuning.VIEW_HEIGHT - REACH - 1.0
                   && Math.abs(rows.applyAsDouble(column + 1) - row) < 0.7
                   && clear.test(column);
        }
        return even;
    }

    /**
     * Test that the limit of the deep water is drawn within a pixel of where the bed has it, at any tide.
     */
    @Test
    void testDeep()
    {
        final double[] deep = mean(35, PLAIN);
        final double[] water = mean(11, PLAIN);
        int measured = 0;
        for (final double level : LEVELS)
        {
            map.show(formed, shore(level));
            final BeachPicture picture = BeachPicture.ofGround(backend, map, window);
            final IntToDoubleFunction rows = c -> toRow(formed.breakLine(toX(c), Tuning.VIEW_DEEP, level));
            for (int first = 0; first + SPAN < Tuning.VIEW_WIDTH; first += SPAN / 4)
            {
                if (isEven(first, rows, column ->
                {
                    final double x = toX(column);
                    final double y = toY(rows.applyAsDouble(column));
                    final double side = REACH / (double) Tuning.VIEW_SCALE;
                    return formed.depth(x, y + side) + level > Tuning.VIEW_DEEP + 0.2
                           && formed.depth(x, y - side) + level < Tuning.VIEW_DEEP - 0.2;
                }))
                {
                    assertEquals(0.0, findShift(picture, first, rows, deep, water), 1.0, "at " + first + " " + level);
                    measured++;
                }
            }
        }
        assertTrue(measured > 40, "measured " + measured);
    }

    /**
     * Test that the edge of the wet sand is drawn within a pixel of where the tide and the waves have left it.
     */
    @Test
    void testWet()
    {
        final double[] wet = mean(2, PLAIN);
        final double[] dry = mean(1, 0);
        int measured = 0;
        for (final double level : LEVELS)
        {
            final Shore shore = shore(level);
            map.show(formed, shore);
            final BeachPicture picture = BeachPicture.ofGround(backend, map, window);
            final IntToDoubleFunction rows = c -> toRow(shore.lines(formed, toX(c), -200.0).wet());
            for (int first = 0; first + SPAN < Tuning.VIEW_WIDTH; first += SPAN / 4)
            {
                // the dune is under these rows
                if (isEven(first, rows, column -> rows.applyAsDouble(column) < 610.0))
                {
                    assertEquals(0.0, findShift(picture, first, rows, wet, dry), 1.0, "at " + first + " " + level);
                    measured++;
                }
            }
        }
        assertTrue(measured > 40, "measured " + measured);
    }

    /**
     * Get the colors of a row of plain tiles.
     * 
     * @param row The row of the tiles in the sheet.
     * @param column The column of the first of the four variants.
     * @return The colors.
     */
    private Set<Integer> colors(int row, int column)
    {
        final Set<Integer> colors = new HashSet<>();
        for (int pixel = 0; pixel < 4 * TILE * TILE; pixel++)
        {
            colors.add(Integer.valueOf(sheet.getPixel(column * TILE + pixel % (4 * TILE), row * TILE + pixel / (4 * TILE))));
        }
        return colors;
    }

    /**
     * Get the row where the wet sand starts in a column.
     * 
     * @param picture The picture.
     * @param wet The colors of the wet sand.
     * @param column The column.
     * @param level The level of the tide, in meters.
     * @param beach The beach.
     * @return The first row of sand from the water, near the waterline.
     */
    private static int findSand(BeachPicture picture, Set<Integer> wet, int column, double level, Beach beach)
    {
        int row = (int) toRow(beach.waterline(toX(column), level)) - 6;
        while (!wet.contains(Integer.valueOf(picture.get(column, row))))
        {
            row++;
        }
        return row;
    }

    /**
     * Test that the sand starts within a pixel of the waterline of the simulation in every column, at any tide, without
     * any stair: it goes by two pixels at most from a column to the next one.
     */
    @Test
    void testWaterline()
    {
        final Set<Integer> wet = colors(2, PLAIN);
        for (final double level : LEVELS)
        {
            map.show(formed, shore(level));
            final BeachPicture picture = BeachPicture.ofGround(backend, map, window);
            int last = findSand(picture, wet, 0, level, formed);
            for (int column = 0; column < Tuning.VIEW_WIDTH; column++)
            {
                final int row = findSand(picture, wet, column, level, formed);
                assertEquals(toRow(formed.waterline(toX(column), level)), row, 1.0, "at " + column + " " + level);
                assertTrue(Math.abs(row - last) <= 2, "step at " + column);
                last = row;
            }
        }
    }

    /**
     * Test that the player gets its feet wet where the drawn water starts, in a bay and on a horn, and that the bay is
     * nearer to the land.
     */
    @Test
    void testEntry()
    {
        final Set<Integer> wet = colors(2, PLAIN);
        final double time = Calendar.time(80, Slot.DAWN);
        final double level = Tide.level(time);
        final Conditions conditions = new Weather(11L).at(80, Slot.DAWN);
        map.show(formed, shore(level));
        final BeachPicture picture = BeachPicture.ofGround(backend, map, window);
        final SurferSea sea = new SurferSea(formed, time, conditions);
        // the channel of the unit in the middle is on one side of its shoal
        final double away = Tuning.BANK_CHANNEL_PLACE * Tuning.BEACH_UNIT_WIDTH;
        final double horn = formed.shoal(2);
        final double bay = formed.getBanks().get(2).side() == PeelSide.LEFT ? horn + away : horn - away;
        final double[] edges = new double[2];
        for (int place = 0; place < 2; place++)
        {
            final double x = place == 0 ? horn : bay;
            final int column = (int) (x * Tuning.VIEW_SCALE) - LEFT;
            final int row = findSand(picture, wet, column, level, formed);
            assertTrue(sea.depth(x, toY(row + 1.5)) < 0.0);
            assertTrue(sea.depth(x, toY(row - 1.5)) > 0.0);
            assertEquals(Current.NONE, sea.current(x, toY(row + 1.5)));
            edges[place] = toY(row);
        }
        assertTrue(edges[1] < edges[0] - Tuning.SHORE_BAY / 2.0, edges[1] + " " + edges[0]);
    }

    /**
     * Test that a bar that dries shows as sand with the edge of the water all around it, and shallow water before it.
     */
    @Test
    void testBar()
    {
        final double level = -1.6;
        final Set<Integer> wet = colors(2, PLAIN);
        map.show(formed, shore(level));
        final BeachPicture ground = BeachPicture.ofGround(backend, map, window);
        final int column = (int) (formed.shoal(2) * Tuning.VIEW_SCALE) - LEFT;
        final double x = toX(column);
        int dried = 0;
        for (int row = 0; row < Tuning.VIEW_HEIGHT; row++)
        {
            final double y = toY(row + 0.5);
            final boolean sand = wet.contains(Integer.valueOf(ground.get(column, row)));
            final double depth = formed.depth(x, y) + level;
            if (y > formed.waterline(x, level) + 1.0 && Math.abs(depth) > 0.03)
            {
                assertEquals(depth < 0.0, sand, "at " + y);
                dried += sand ? 1 : 0;
            }
        }
        assertTrue(dried > TILE, "dried " + dried);
    }

    /**
     * Test that nothing moves on the beach when the view goes along it.
     */
    @Test
    void testScroll()
    {
        final int way = 37;
        map.show(formed, shore(0.3));
        final BeachPicture before = BeachPicture.of(backend, map, window);
        window.look(LEFT + (double) way, 0.0, 1.0);
        final BeachPicture after = BeachPicture.of(backend, map, window);
        for (int column = 0; column + way < Tuning.VIEW_WIDTH; column += 3)
        {
            for (int row = 0; row < Tuning.VIEW_HEIGHT; row++)
            {
                assertEquals(before.get(column + way, row), after.get(column, row));
            }
        }
    }

    /**
     * Test that as the tide falls step by step the edge of the water follows it, never by more than a pixel at a time,
     * each part of the beach in its turn, and that a frame drawn twice is the same.
     */
    @Test
    void testSmoothTide()
    {
        final Set<Integer> wet = colors(2, PLAIN);
        double level = 0.6;
        map.show(FAR, new Shore(level, level, 0.3));
        BeachPicture picture = BeachPicture.ofGround(backend, map, window);
        final int[] rows = new int[4];
        for (int index = 0; index < rows.length; index++)
        {
            rows[index] = findSand(picture, wet, index * 300, level, FAR);
        }
        final int first = rows[0];
        for (int step = 0; step < 40; step++)
        {
            level -= Tuning.VIEW_TIDE_STEP;
            map.show(FAR, new Shore(level, 0.6, 0.3));
            for (int part = 0; part < 12; part++)
            {
                map.update(1.0 / Game.RATE);
            }
            picture = BeachPicture.ofGround(backend, map, window);
            for (int index = 0; index < rows.length; index++)
            {
                final int row = findSand(picture, wet, index * 300, level, FAR);
                final int move = rows[index] - row;
                assertTrue(move == 0 || move == 1, "move " + move + " at " + level);
                rows[index] = row;
            }
        }
        final double fall = 40.0 * Tuning.VIEW_TIDE_STEP / Tuning.BEACH_FACE_SLOPE * Tuning.VIEW_SCALE;
        assertEquals(fall, first - (double) rows[0], 1.0);

        // a small move waits for the steps, a frame changes nothing
        map.show(FAR, new Shore(level - Tuning.VIEW_TIDE_STEP, 0.6, 0.3));
        final BeachPicture one = BeachPicture.of(backend, map, window);
        final BeachPicture two = BeachPicture.of(backend, map, window);
        for (int row = 0; row < Tuning.VIEW_HEIGHT; row++)
        {
            assertEquals(one.get(640, row), two.get(640, row));
        }
    }

    /**
     * Test that the edge of the water goes through its frames, then starts again, while the ground stays.
     */
    @Test
    void testBreath()
    {
        map.show(FAR, shore(0.0));
        final List<RecordedCommand> first = capturePainted();
        final Set<List<Integer>> frames = new HashSet<>();
        for (int frame = 0; frame < ShoreArt.LACE_FRAMES; frame++)
        {
            frames.add(capturePainted().stream()
                               .map(command -> Integer.valueOf(command.getSourceY() * 1000 + command.getSourceX()))
                               .toList());
            map.update(Tuning.VIEW_SHORE_SECONDS + 1.0E-6);
        }
        assertEquals(ShoreArt.LACE_FRAMES, frames.size());
        // the tiles have moved, the painted cells are at their places
        assertEquals(first.stream().map(RecordedCommand::getX).toList(),
                     capturePainted().stream().map(RecordedCommand::getX).toList());
    }

    /**
     * Get the commands of the painted cells.
     * 
     * @return The commands.
     */
    private List<RecordedCommand> capturePainted()
    {
        return BeachPicture.capture(backend, map, window)
                           .stream()
                           .filter(command -> BeachPicture.isPainted(backend, command))
                           .toList();
    }

    /**
     * Test that only the painted cells in the view are drawn, and that the parts of the beach out of it are forgotten.
     */
    @Test
    void testOut()
    {
        map.show(FAR, shore(0.0));
        assertFalse(capturePainted().isEmpty());
        final int texture = capturePainted().get(0).getTexture();
        window.look((double) LEFT, 200.0, 2.0);
        for (final RecordedCommand command : capturePainted())
        {
            assertTrue(command.getX() > -TILE && command.getX() < window.getWidth());
            assertTrue(command.getY() > -TILE && command.getY() < window.getHeight());
        }
        assertTrue(backend.isAlive(texture));
        window.look(0.0, 0.0, 2.0);
        assertFalse(capturePainted().isEmpty());
        assertFalse(backend.isAlive(texture));
        assertEquals(ROW * TILE, sheet.getWidth());
    }
}
