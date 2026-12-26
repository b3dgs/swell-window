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
package com.b3dgs.swellwindow.wind;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.lionengine.testsupport.RecordedCommand;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.light.LightTuning;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.surfer.SlotWaves;
import com.b3dgs.swellwindow.waves.WaveField;
import com.b3dgs.swellwindow.weather.Weather;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * Test {@link WindBreeze}, {@link WindGrid}, {@link WindPainter}, {@link WindCrests} and {@link WindSheets}, over the
 * waves of a day with any wind.
 */
final class WindSeaTest
{
    /** Width of the image of the streaks, in pixels. */
    private static final int STREAKS = 1680;
    /** Width of the image of the white caps, in pixels. */
    private static final int CAPS = 896;
    /** Width of the image of the spray, in pixels. */
    private static final int SPRAYS = 1600;
    /** A step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;
    /** A wind straight from the ocean. */
    private static final double ONSHORE = 0.0;
    /** A wind straight from the land. */
    private static final double OFFSHORE = 180.0;

    /** The renderer. */
    private final RecordingBackend backend = new RecordingBackend();
    /** The pieces. */
    private final WindSheets sheets = new WindSheets(Game.createResources(),
                                                     new ImageCache(Game.createResources(), backend));
    /** The waves. */
    private final SlotWaves waves = createWaves();
    /** The part of the beach in view. */
    private final ViewWindow window = new ViewWindow(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT);

    /**
     * Create the waves of the first day.
     * 
     * @return The waves.
     */
    private static SlotWaves createWaves()
    {
        final Weather weather = new Weather(Tuning.VIEW_SEED);
        final Sandbanks banks = new Sandbanks(weather,
                                              Tuning.VIEW_SEED,
                                              Tuning.BEACH_UNITS,
                                              Tuning.BEACH_FACE_SLOPE);
        final Beach beach = banks.at(Tuning.VIEW_DAY);
        final SlotWaves waves = SlotWaves.of(Tuning.VIEW_SEED, weather, beach.getLength());
        waves.enter(beach, Tuning.VIEW_DAY, Tuning.VIEW_SLOT);
        waves.watch((2000.0 + Tuning.VIEW_WIDTH / 2.0) / Tuning.VIEW_SCALE);
        return waves;
    }

    /**
     * Release the images.
     */
    @AfterEach
    void close()
    {
        sheets.close();
    }

    /**
     * Create a wind that has blown for some time.
     * 
     * @param direction Where it comes from, in degrees.
     * @param speed The speed, in knots.
     * @param seconds The time, in seconds.
     * @return The wind.
     */
    private static WindBreeze blow(double direction, double speed, double seconds)
    {
        final Wind wind = new Wind(direction, speed);
        final WindBreeze breeze = new WindBreeze(wind);
        for (int step = 0; step < seconds * Game.RATE; step++)
        {
            breeze.update(STEP, wind);
        }
        return breeze;
    }

    /**
     * Draw a wind.
     * 
     * @param breeze The wind.
     * @return What is drawn.
     */
    private List<RecordedCommand> draw(WindBreeze breeze)
    {
        window.look(2000.0, 0.0, 1.0);
        final CommandBuffer frame = new CommandBuffer(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, 64);
        final WindPainter painter = new WindPainter(sheets, waves.getField(), breeze, Tuning.VIEW_HEIGHT);
        painter.renderStreaks(frame, window);
        painter.renderCaps(frame, window);
        new WindCrests(sheets, waves.getField(), breeze, Tuning.VIEW_HEIGHT).render(frame, window);
        backend.present(frame);
        return backend.getLastFrame();
    }

    /**
     * Get what is drawn from an image.
     * 
     * @param drawn What is drawn.
     * @param width The width of the image, in pixels.
     * @return The pieces.
     */
    private List<RecordedCommand> find(List<RecordedCommand> drawn, int width)
    {
        return drawn.stream().filter(piece -> backend.getTextureWidth(piece.getTexture()) == width).toList();
    }

    /**
     * Get the depth under the middle of a piece.
     * 
     * @param piece The piece.
     * @return The depth, in meters.
     */
    private double getDepth(RecordedCommand piece)
    {
        final double x = (window.getLeft() + piece.getX() + piece.getSourceWidth() / 2.0) / Tuning.VIEW_SCALE;
        final double row = window.getTop() + piece.getY() + piece.getSourceHeight() / 2.0;
        final double y = (Tuning.VIEW_HEIGHT - row) / Tuning.VIEW_SCALE - Tuning.VIEW_LAND;
        return waves.getField().getBeach().depth(x, y) + waves.getField().getLevel();
    }

    /**
     * Get the places of the pieces.
     * 
     * @param drawn What is drawn.
     * @return The places and the cells.
     */
    private static List<List<Object>> getPlaces(List<RecordedCommand> drawn)
    {
        final List<List<Object>> places = new ArrayList<>();
        for (final RecordedCommand piece : drawn)
        {
            places.add(List.of(piece.getX(), piece.getY(), piece.getSourceX(), piece.getSourceY()));
        }
        return places;
    }

    /**
     * Test that a calm draws nothing, from any side.
     */
    @Test
    void testCalm()
    {
        for (double direction = -180.0; direction <= 180.0; direction += 30.0)
        {
            assertTrue(draw(blow(direction, Tuning.WIND_LIGHT, 1.0)).isEmpty());
        }
        final WindBreeze none = new WindBreeze(new Wind(0.0, 0.0));
        assertEquals(0.0, none.getRight());
        assertEquals(1.0, none.getDown());
        assertEquals(0.0, none.getOffshore());
        assertTrue(draw(none).isEmpty());
    }

    /**
     * Test that the streaks grow in number and in length with the wind, and that only more than a moderate wind raises
     * white caps.
     */
    @Test
    void testStrength()
    {
        int count = 0;
        double size = -1.0;
        for (final double speed : new double[]
        {
            6.0, 11.0, 18.0
        })
        {
            final List<RecordedCommand> streaks = find(draw(blow(ONSHORE, speed, 5.0)), STREAKS);
            final double mean = streaks.stream().mapToInt(piece -> piece.getSourceX() / 144).average().orElseThrow();
            assertTrue(streaks.size() > count * 4 / 3, speed + " knots " + streaks.size());
            assertTrue(mean > size, speed + " knots " + mean);
            count = streaks.size();
            size = mean;
        }
        assertTrue(count < 500, "commands " + count);
        assertTrue(find(draw(blow(ONSHORE, Tuning.WIND_MODERATE, 5.0)), CAPS).isEmpty());
        final int some = find(draw(blow(ONSHORE, 16.0, 5.0)), CAPS).size();
        final int many = find(draw(blow(ONSHORE, 30.0, 5.0)), CAPS).size();
        assertTrue(some > 0 && many > 2 * some, some + " then " + many);
    }

    /**
     * Test that the winds show all the drawings of the streaks of one direction, a place keeping its own as long as it
     * lives.
     */
    @Test
    void testDrawings()
    {
        final Set<Integer> pieces = new HashSet<>();
        for (final double speed : new double[]
        {
            6.0, 11.0, 18.0
        })
        {
            for (final RecordedCommand streak : find(draw(blow(ONSHORE, speed, 5.0)), STREAKS))
            {
                pieces.add(Integer.valueOf((streak.getSourceY() / 40 * 42 + streak.getSourceX() / 40) / 12));
            }
        }
        // two sizes with three drawings, and the smallest one
        assertEquals(7, pieces.size(), pieces.toString());

        final Set<Integer> ranks = new HashSet<>();
        for (int size = 0; size < WindSheets.STREAK_SIZES; size++)
        {
            for (int drawing = 0; drawing < WindSheets.STREAK_DRAWINGS; drawing++)
            {
                ranks.add(Integer.valueOf(WindSheets.getStreak(size, drawing)));
            }
        }
        assertEquals(Set.of(0, 1, 2, 3, 4, 5, 6), ranks);

        final WindGrid grid = new WindGrid(LightTuning.STREAK_CELL, 1.0e6, 1.0, 1L);
        assertTrue(grid.look(window, blow(ONSHORE, 18.0, 1.0)) > 5);
        grid.go(5);
        final int drawing = grid.getDrawing(100);
        grid.go(4);
        assertNotEquals(drawing, grid.getDrawing(100));
        grid.go(5);
        assertEquals(drawing, grid.getDrawing(100));
    }

    /**
     * Test that the streaks and the white caps lie on the water only, the caps on deeper water.
     */
    @Test
    void testWater()
    {
        for (int second = 0; second < 5; second++)
        {
            final WindBreeze breeze = blow(40.0, 30.0, second);
            final List<RecordedCommand> drawn = draw(breeze);
            // the places are on a pixel, so a little off
            assertTrue(find(drawn, STREAKS).stream().allMatch(piece -> getDepth(piece) > LightTuning.STREAK_DEPTH - 0.2));
            assertTrue(find(drawn, CAPS).stream().allMatch(piece -> getDepth(piece) > 0.5));
        }
    }

    /**
     * Test that the water goes where the wind does, as fast as it blows, with the pieces that show it.
     */
    @Test
    void testTravel()
    {
        final double way = 10.0 * LightTuning.WIND_DRIFT * Tuning.VIEW_SCALE * 2.0;
        final WindBreeze down = blow(ONSHORE, 10.0, 2.0);
        assertEquals(0.0, down.getDriftX(), 1.0e-6);
        assertEquals(way, down.getDriftY(), 1.0e-6);
        assertEquals(-way, blow(OFFSHORE, 10.0, 2.0).getDriftY(), 1.0e-6);
        // from the positive side, so to the left
        assertEquals(-way, blow(90.0, 10.0, 2.0).getDriftX(), 1.0e-6);

        final Wind wind = new Wind(45.0, 20.0);
        final WindBreeze breeze = blow(45.0, 20.0, 1.0);
        final WindGrid grid = new WindGrid(LightTuning.STREAK_CELL, 1.0e6, 1.0, 1L);
        window.look(2000.0, 0.0, 1.0);
        assertTrue(grid.look(window, breeze) > 0);
        grid.go(100);
        final double x = grid.getX();
        final double y = grid.getY();
        breeze.update(STEP, wind);
        grid.look(window, breeze);
        grid.go(100);
        final double step = 20.0 * LightTuning.WIND_DRIFT * Tuning.VIEW_SCALE * STEP * Math.sqrt(0.5);
        assertEquals(x - step, grid.getX(), 1.0e-6);
        assertEquals(y + step, grid.getY(), 1.0e-6);
    }

    /**
     * Test the ways of the pieces: those of the wind.
     */
    @Test
    void testWays()
    {
        assertEquals(4, blow(ONSHORE, 10.0, 0.0).getTurn());
        assertEquals(4, blow(OFFSHORE, 10.0, 0.0).getTurn());
        assertEquals(0, blow(90.0, 10.0, 0.0).getTurn());
        assertEquals(0, blow(-90.0, 10.0, 0.0).getTurn());
        // from the right of the ocean to the left of the land
        assertEquals(2, blow(45.0, 10.0, 0.0).getTurn());
        assertEquals(6, blow(-45.0, 10.0, 0.0).getTurn());
        assertEquals(Facing.DOWN, blow(ONSHORE, 10.0, 0.0).getFacing());
        assertEquals(Facing.LEFT, blow(90.0, 10.0, 0.0).getFacing());
        assertEquals(Facing.DOWN_RIGHT, blow(-45.0, 10.0, 0.0).getFacing());
        assertEquals(2, blow(OFFSHORE, 10.0, 0.0).getLean());
        assertEquals(0, blow(135.0, 10.0, 0.0).getLean());
        assertEquals(3, blow(-157.0, 10.0, 0.0).getLean());
        assertEquals(4, blow(-100.0, 10.0, 0.0).getLean());
        final WindBreeze other = blow(ONSHORE, 10.0, 0.0);
        assertNotEquals(other.getCap(0.1), other.getCap(0.9));
    }

    /**
     * Test that a wind from the land tears spray off the waves that have just broken, and off nothing else, more and
     * longer when stronger, and that no other wind does.
     */
    @Test
    void testSpray()
    {
        assertTrue(find(draw(blow(ONSHORE, 30.0, 3.0)), SPRAYS).isEmpty());
        assertTrue(find(draw(blow(80.0, 30.0, 3.0)), SPRAYS).isEmpty());
        int light = 0;
        int strong = 0;
        for (int second = 0; second < 20; second++)
        {
            for (int step = 0; step < Game.RATE; step++)
            {
                waves.advance(STEP);
            }
            waves.follow();
            light += find(draw(blow(OFFSHORE, 5.0, 2.0)), SPRAYS).size();
            final List<RecordedCommand> spray = find(draw(blow(OFFSHORE, 14.0, 2.0)), SPRAYS);
            strong += spray.size();
            spray.forEach(this::assertOnBreak);
        }
        assertTrue(light > 0 && strong > 2 * light, light + " then " + strong);
    }

    /**
     * Assert that a plume starts at the top of a wave that is broken there.
     * 
     * @param plume The plume.
     */
    private void assertOnBreak(RecordedCommand plume)
    {
        final WaveField field = waves.getField();
        final double pixel = window.getLeft() + plume.getX() + plume.getSourceWidth() / 2.0;
        final double row = window.getTop() + plume.getY() + plume.getSourceHeight() / 2.0 + LightTuning.SPRAY_RISE;
        final double place = (Tuning.VIEW_HEIGHT - row) / Tuning.VIEW_SCALE - Tuning.VIEW_LAND;
        final int part = (int) (pixel / Tuning.VIEW_WAVE_COLUMN) / LightTuning.CREST_COLUMNS;
        final int column = part * LightTuning.CREST_COLUMNS + LightTuning.CREST_COLUMNS / 2;
        boolean found = false;
        for (int near = column - LightTuning.CREST_COLUMNS; near <= column + LightTuning.CREST_COLUMNS; near++)
        {
            for (final Breaker breaker : field.getBreakers())
            {
                final double since = field.getSince(breaker, near);
                found |= breaker.isBroken(near, since) && Math.abs(field.getPlace(near, since) - place) < 2.0;
            }
        }
        assertTrue(found, "plume at " + pixel + ", " + row);
    }

    /**
     * Test that near the shore the land shelters the water from a wind that comes from it, not from the others.
     */
    @Test
    void testShelter()
    {
        final int limit = Tuning.VIEW_HEIGHT / 2;
        final long sheltered = find(draw(blow(OFFSHORE, 18.0, 3.0)), STREAKS).stream()
                                                                             .filter(piece -> piece.getY() > limit)
                                                                             .count();
        final long open = find(draw(blow(ONSHORE, 18.0, 3.0)), STREAKS).stream()
                                                                       .filter(piece -> piece.getY() > limit)
                                                                       .count();
        assertTrue(2 * sheltered < open, sheltered + " and " + open);
    }

    /**
     * Test that the same wind draws the same pieces, and that they change with the time.
     */
    @Test
    void testSame()
    {
        final List<List<Object>> places = getPlaces(draw(blow(30.0, 25.0, 4.0)));
        assertFalse(places.isEmpty());
        assertEquals(places, getPlaces(draw(blow(30.0, 25.0, 4.0))));
        assertNotEquals(places, getPlaces(draw(blow(30.0, 25.0, 4.1))));
    }

    /**
     * Test that the wind drawn follows the one of the rules without a jump.
     */
    @Test
    void testFollow()
    {
        final WindBreeze breeze = blow(ONSHORE, 20.0, 0.0);
        final Wind land = new Wind(OFFSHORE, 10.0);
        double last = breeze.getSpeed();
        for (int step = 0; step < 6 * LightTuning.WIND_FOLLOW * Game.RATE; step++)
        {
            breeze.update(STEP, land);
            assertEquals(last, breeze.getSpeed(), 0.2);
            last = breeze.getSpeed();
        }
        assertEquals(10.0, breeze.getSpeed(), 0.1);
        assertEquals(1.0, breeze.getOffshore(), 1.0e-6);
    }
}
