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
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;

/**
 * Test {@link ShorePainter} over its {@link BeachMap}.
 */
final class ShorePainterTest
{
    /** Precision of the places, in pixels. */
    private static final double PRECISION = 1.0E-6;
    /** Side of a tile, in pixels. */
    private static final int TILE = 32;
    /** Width of the sheet of the strip, in pixels. */
    private static final int SHEET = 256;
    /** Left of the view, in pixels. */
    private static final int LEFT = 1284;
    /** A beach with bars far out: an even slope near the shore. */
    private static final Beach FAR = new Beach(List.of(new Bank(250.0, 2.5, 0.0, PeelSide.BOTH, 2.5, 0.0)),
                                               Tuning.BEACH_FACE_SLOPE);
    /** A beach whose shoals hold to the shore at low tide. */
    private static final Beach WELDED = new Beach(List.of(new Bank(70.0, 0.8, 0.9, PeelSide.LEFT, 2.6, 0.0)),
                                                  Tuning.BEACH_FACE_SLOPE);

    /** The renderer. */
    private final RecordingBackend backend = new RecordingBackend();
    /** The images. */
    private final ImageCache images = new ImageCache(Game.createResources(), backend);
    /** The map. */
    private final BeachMap map = create();
    /** The painter. */
    private final ShorePainter painter = ShorePainter.over(images, map, Tuning.BEACH_UNITS * Tuning.BEACH_UNIT_WIDTH);
    /** The part of the beach in view. */
    private final ViewWindow window = new ViewWindow(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT);

    /**
     * Create the map.
     * 
     * @return The map.
     */
    private BeachMap create()
    {
        final Resources resources = Game.createResources();
        return new BeachMap(resources, backend, images, Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, 1L);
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
        painter.close();
        map.close();
    }

    /**
     * Show a beach at a level of the tide.
     * 
     * @param beach The beach.
     * @param level The level, in meters.
     */
    private void show(Beach beach, double level)
    {
        map.show(beach, new Shore(level, level, 0.3));
        painter.settle(beach, level);
    }

    /**
     * Draw the edge of the water.
     * 
     * @return The commands.
     */
    private List<RecordedCommand> draw()
    {
        final CommandBuffer frame = new CommandBuffer(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, 1);
        painter.render(frame, window);
        backend.present(frame);
        return backend.getLastFrame();
    }

    /**
     * Get the pieces of the strip.
     * 
     * @param commands The commands.
     * @return The ones of the strip.
     */
    private List<RecordedCommand> findStrip(List<RecordedCommand> commands)
    {
        return commands.stream().filter(command -> backend.getTextureWidth(command.getTexture()) == SHEET).toList();
    }

    /**
     * Test that nothing is drawn before the first beach.
     */
    @Test
    void testEmpty()
    {
        assertTrue(draw().isEmpty());
    }

    /**
     * Test that the strip is on the waterline of the simulation in each column, and moves by the pixels of the tide.
     */
    @Test
    void testWaterline()
    {
        final double step = 0.05;
        show(FAR, 0.31);
        assertPlaces(FAR, 0.31);
        final double row = painter.getRow(400);
        assertStrip(row);

        show(FAR, 0.31 + step);
        assertPlaces(FAR, 0.31 + step);
        // a higher tide comes nearer to the land, at the bottom
        assertEquals(step / Tuning.BEACH_FACE_SLOPE * Tuning.VIEW_SCALE, painter.getRow(400) - row, 0.5);
        assertStrip(painter.getRow(400));

        // the bars hold to the shore
        show(WELDED, -1.5);
        assertPlaces(WELDED, -1.5);
    }

    /**
     * Assert that the waterline drawn is the one of a beach, at half a pixel of the closest view.
     * 
     * @param beach The beach.
     * @param level The level of the tide, in meters.
     */
    private void assertPlaces(Beach beach, double level)
    {
        for (int column = 0; column < Tuning.BEACH_UNITS * Tuning.BEACH_UNIT_WIDTH / 2.0 - 1.0; column++)
        {
            final double x = (column + 0.5) * Tuning.VIEW_WAVE_COLUMN / Tuning.VIEW_SCALE;
            final double place = (beach.waterline(x, level) + Tuning.VIEW_LAND) * Tuning.VIEW_SCALE;
            assertEquals(Tuning.VIEW_HEIGHT - place, painter.getRow(column), 0.25 + PRECISION);
        }
    }

    /**
     * Assert that the strip covers the width of the view on an even waterline.
     * 
     * @param row The waterline, in pixels from the top.
     */
    private void assertStrip(double row)
    {
        float right = 0.0F;
        for (final RecordedCommand piece : findStrip(draw()))
        {
            assertEquals(row - ShorePainter.LINE, piece.getY(), PRECISION);
            assertEquals(ShorePainter.ROWS, piece.getSourceHeight());
            assertEquals((LEFT + Math.round(piece.getX())) % SHEET, piece.getSourceX());
            assertEquals(right, piece.getX());
            right = piece.getX() + piece.getSourceWidth();
        }
        assertEquals(Tuning.VIEW_WIDTH, right, (double) Tuning.VIEW_WAVE_COLUMN);
    }

    /**
     * Test that as the tide falls by two cells little by little, the edge of the water never moves by more than a pixel
     * at a time, nor the start of the water in front of it.
     */
    @Test
    void testSmoothTide()
    {
        final double step = Tuning.VIEW_SHORE_TIDE_STEP * 2.0;
        show(FAR, 0.6);
        List<Float> last = getGround();
        final Set<Integer> cells = new HashSet<>();
        for (double level = 0.6 - step; level > -0.5; level -= step)
        {
            show(FAR, level);
            cells.add(Integer.valueOf(map.getShoreRow(60)));
            final List<Float> next = getGround();
            assertEquals(last.size(), next.size());
            for (int index = 0; index < last.size(); index++)
            {
                final float move = last.get(index).floatValue() - next.get(index).floatValue();
                assertTrue(move >= 0.0F && move <= 1.0F, "move " + move + " at " + level);
            }
            last = next;
        }
        assertTrue(cells.size() >= 3, cells.toString());
    }

    /**
     * Get the rows of the ground drawn in the first whole column of cells: the start of the water and of the splash.
     * 
     * @return The two rows, in pixels from the top.
     */
    private List<Float> getGround()
    {
        final float x = (float) (Math.ceilDiv(LEFT, TILE) * TILE - LEFT);
        return draw().stream()
                     .filter(command -> command.getSourceWidth() == TILE && command.getSourceHeight() == TILE)
                     .filter(command -> Float.compare(command.getX(), x) == 0)
                     .map(command -> Float.valueOf(command.getY()))
                     .limit(3)
                     .sorted()
                     .limit(2)
                     .toList();
    }

    /**
     * Test that the sand goes down to the bottom of its cell from the waterline, and that the splash ends there.
     */
    @Test
    void testGround()
    {
        show(FAR, 0.31);
        final double row = painter.getRow(400);
        final int bottom = map.getTop(map.getShoreRow(60)) + TILE;
        double sand = 0.0;
        boolean splash = false;
        for (final RecordedCommand part : draw())
        {
            final double end = part.getY() + part.getSourceHeight();
            if (part.getSourceWidth() <= TILE && part.getY() > row - 1.0)
            {
                assertEquals(Math.floor(row), part.getY(), PRECISION);
                assertEquals(bottom, end, PRECISION);
                sand += part.getSourceWidth();
            }
            splash |= part.getSourceWidth() == TILE && Math.abs(end - row) < PRECISION;
        }
        assertEquals(Tuning.VIEW_WIDTH, sand, (double) TILE);
        assertTrue(splash);
    }

    /**
     * Test that where shoals hold to the shore, the cells of the bars are left to the map.
     */
    @Test
    void testWelded()
    {
        show(WELDED, -1.5);
        final Set<Double> places = new HashSet<>();
        for (int column = LEFT / 4; column < (LEFT + Tuning.VIEW_WIDTH) / 4; column++)
        {
            places.add(Double.valueOf(painter.getRow(column)));
        }
        assertTrue(places.size() > 5, places.toString());
        final List<RecordedCommand> commands = draw();
        final double width = findStrip(commands).stream().mapToInt(RecordedCommand::getSourceWidth).sum();
        assertEquals(Tuning.VIEW_WIDTH, width, (double) Tuning.VIEW_WAVE_COLUMN);
        boolean even = true;
        for (int tx = map.toColumn(LEFT); tx < map.toColumn(LEFT + Tuning.VIEW_WIDTH); tx++)
        {
            even &= map.isShoreEven(tx);
        }
        assertFalse(even);
    }

    /**
     * Test that the strip goes through its frames, then starts again, and stays where it is.
     */
    @Test
    void testBreath()
    {
        show(FAR, 0.0);
        final float y = findStrip(draw()).get(0).getY();
        final Set<Integer> frames = new HashSet<>();
        final int first = findStrip(draw()).get(0).getSourceY();
        for (int frame = 0; frame < 6; frame++)
        {
            frames.add(Integer.valueOf(findStrip(draw()).get(0).getSourceY()));
            painter.update(Tuning.VIEW_SHORE_SECONDS);
            assertEquals(y, findStrip(draw()).get(0).getY());
        }
        assertEquals(6, frames.size());
        assertEquals(first, findStrip(draw()).get(0).getSourceY());
    }

    /**
     * Test that nothing is drawn when the waterline is out of the view.
     */
    @Test
    void testOut()
    {
        show(FAR, 0.0);
        window.look((double) LEFT, 0.0, 2.0);
        assertTrue(draw().isEmpty());
        window.look((double) LEFT, 360.0, 2.0);
        assertFalse(draw().isEmpty());
    }

    /**
     * Test that the parts of the tiles go through the same frames as the map.
     */
    @Test
    void testClock()
    {
        show(FAR, 0.0);
        final BeachTiles tiles = map.getTiles();
        final int tx = map.toColumn(LEFT) + 2;
        final int ty = map.getShoreRow(tx) + 3;
        final float x = (tx - 1.0F) * TILE - LEFT;
        final int top = map.getTop(ty);
        final float y = (float) top;
        for (int tick = 0; tick < 30; tick++)
        {
            final CommandBuffer frame = new CommandBuffer(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, 1);
            map.render(frame, window);
            tiles.span(0, TILE);
            tiles.render(frame, map.getTile(tx, ty), 0, 0.0, 0.0);
            backend.present(frame);
            final List<RecordedCommand> commands = backend.getLastFrame();
            final RecordedCommand part = commands.get(commands.size() - 1);
            assertTrue(commands.stream()
                               .limit(commands.size() - 1L)
                               .filter(command -> Float.compare(command.getX(), x) == 0)
                               .filter(command -> Float.compare(command.getY(), y) == 0)
                               .anyMatch(command -> command.getSourceY() == part.getSourceY()
                                                    && command.getSourceX() == part.getSourceX()),
                       "tick " + tick);
            map.update(0.4);
        }
    }
}
