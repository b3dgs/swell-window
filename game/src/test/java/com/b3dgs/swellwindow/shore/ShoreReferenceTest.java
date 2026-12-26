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

import java.util.ArrayList;
import java.util.List;
import java.util.zip.CRC32;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.resources.Resources;
import com.b3dgs.lionengine.testsupport.RecordingBackend;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.ViewWindow;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.surfer.SlotWaves;
import com.b3dgs.swellwindow.waves.WaveField;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Test that what the start of a scene prepares is the same as before it was made fast, whatever the way it is
 * prepared: the pictures of the beach pixel by pixel, the waves on their way and the power of the days, against sums
 * made by this class on the code just before the preparation changed. The sums of the pictures were made again when the
 * water got more frames, then more variants: with the tiles it had before, the code of that change still gave the first
 * ones. All but the power were made again with the two banks added at the end of the beach: its map has more columns, so
 * its plain tiles are drawn anew, and the waves are known before they cross the outer line; the beds of the first banks
 * are the same ({@code SandbanksTest}). They were made again for the coast of the spots, from its two ends and from the
 * middle of the town: the map is wider again, the waves are followed around the town only, and the dune gives way to the
 * sea wall. When the drawing or a rule changes on purpose, a failure shows the new sums.
 */
final class ShoreReferenceTest
{
    /** The sums. */
    private static final List<String> REFERENCE = List.of("beach 0 -1.6 0 986553874 2191422937",
                                                          "beach 0 -0.3 5734 2186541705 2788324823",
                                                          "beach 0 1.1 11470 2631635904 531082889",
                                                          "beach 27 -1.6 5734 473254397 2489661291",
                                                          "beach 27 -0.3 11470 1150969927 37901922",
                                                          "beach 27 1.1 0 3930996042 3176834092",
                                                          "beach 80 -1.6 11470 60103119 594094180",
                                                          "beach 80 -0.3 0 4285652674 2105537710",
                                                          "beach 80 1.1 5734 1433335431 1286094650",
                                                          "beach 110 -1.6 0 2642004107 1490117919",
                                                          "beach 110 -0.3 5734 186138001 2968298315",
                                                          "beach 110 1.1 11470 3928612548 1531508979",
                                                          "waves 0 3525041674 474303247",
                                                          "waves 27 3264421951 2305492929",
                                                          "waves 80 2817900512 3602145315",
                                                          "waves 110 2965218418 2343959206",
                                                          "power 2335878260");
    /** The seed of the game. */
    private static final long SEED = 11L;
    /** The days looked at: beaches from the first one to a well formed one. */
    private static final int[] DAYS = {0, 27, 80, 110};
    /** The levels of the tide, in meters. */
    private static final double[] LEVELS = {-1.6, -0.3, 1.1};
    /** The left of the views, in pixels: both ends of the coast and the middle of the town. */
    private static final int[] LEFTS = {0, 5734, 11470};
    /** Steps between two pictures of a moving sea, enough for the splash and the ripples to move. */
    private static final int STEPS = 73;
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;
    /** Bits of a number. */
    private static final int BITS = 64;

    /**
     * Add a number to a sum.
     * 
     * @param sum The sum.
     * @param value The number.
     */
    private static void add(CRC32 sum, long value)
    {
        for (int shift = 0; shift < BITS; shift += Byte.SIZE)
        {
            sum.update((int) (value >>> shift & 0xFF));
        }
    }

    /**
     * Sum the pixels of the view.
     * 
     * @param backend The renderer.
     * @param map The map.
     * @param window The part of the beach in view.
     * @return The sum.
     */
    private static long sum(RecordingBackend backend, BeachMap map, ViewWindow window)
    {
        final BeachPicture picture = BeachPicture.of(backend, map, window);
        final CRC32 sum = new CRC32();
        for (int pixel = 0; pixel < window.getWidth() * window.getHeight(); pixel++)
        {
            add(sum, picture.get(pixel % window.getWidth(), pixel / window.getWidth()));
        }
        return sum.getValue();
    }

    /**
     * Sum the pictures of the beaches of some days, at once then as the sea moves.
     * 
     * @param lines The lines to fill.
     */
    private static void sumPictures(List<String> lines)
    {
        final Sandbanks sandbanks = new Sandbanks(new Weather(SEED), SEED, Tuning.BEACH_UNITS, Tuning.BEACH_FACE_SLOPE);
        final Resources resources = Game.createResources();
        final RecordingBackend backend = new RecordingBackend();
        final ViewWindow window = new ViewWindow(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT);
        for (int rank = 0; rank < DAYS.length * LEVELS.length; rank++)
        {
            final int day = DAYS[rank / LEVELS.length];
            final double level = LEVELS[rank % LEVELS.length];
            final int left = LEFTS[(rank + rank / LEVELS.length) % LEFTS.length];
            try (BeachMap map = new BeachMap(resources,
                                             backend,
                                             new ImageCache(resources, backend),
                                             Tuning.VIEW_WIDTH,
                                             Tuning.VIEW_HEIGHT,
                                             SEED))
            {
                window.look(left, 0.0, rank % 2 + 1.0);
                map.show(sandbanks.at(day), new Shore(level, Math.max(0.2, level), 0.8));
                final StringBuilder line = new StringBuilder("beach " + day + ' ' + level + ' ' + left);
                line.append(' ').append(sum(backend, map, window));
                for (int step = 0; step < STEPS; step++)
                {
                    map.update(STEP);
                }
                lines.add(line.append(' ').append(sum(backend, map, window)).toString());
            }
        }
    }

    /**
     * Sum the places and the times of the waves on their way when a slot starts, and later.
     * 
     * @param lines The lines to fill.
     */
    private static void sumWaves(List<String> lines)
    {
        final Weather weather = new Weather(SEED);
        final Sandbanks sandbanks = new Sandbanks(weather, SEED, Tuning.BEACH_UNITS, Tuning.BEACH_FACE_SLOPE);
        for (final int day : DAYS)
        {
            final Beach beach = sandbanks.at(day);
            final SlotWaves waves = SlotWaves.of(SEED, weather, beach.getLength());
            waves.enter(beach, day, Slot.AFTERNOON);
            final long start = sum(waves.getField());
            waves.advance(200.0);
            waves.follow();
            lines.add("waves " + day + ' ' + start + ' ' + sum(waves.getField()));
        }
    }

    /**
     * Sum the waves of a field.
     * 
     * @param field The field.
     * @return The sum.
     */
    private static long sum(WaveField field)
    {
        final CRC32 sum = new CRC32();
        for (final Breaker breaker : field.getBreakers())
        {
            for (int column = 0; column < field.getColumns(); column++)
            {
                add(sum, Double.doubleToLongBits(breaker.getBreakAt(column)));
                add(sum, Double.doubleToLongBits(breaker.getEndAt(column)));
                add(sum, Double.doubleToLongBits(breaker.getEdgeAt(column)));
                add(sum, Double.doubleToLongBits(breaker.getSide(column)));
            }
        }
        return sum.getValue();
    }

    /**
     * Sum the power of the days of two years.
     * 
     * @param lines The lines to fill.
     */
    private static void sumPowers(List<String> lines)
    {
        final Weather weather = new Weather(SEED);
        final CRC32 sum = new CRC32();
        for (int day = 0; day < 730; day++)
        {
            add(sum, Double.doubleToLongBits(weather.power(day)));
        }
        lines.add("power " + sum.getValue());
    }

    /**
     * Make all the sums.
     * 
     * @return The sums, a line each.
     */
    static List<String> compute()
    {
        final List<String> lines = new ArrayList<>();
        sumPictures(lines);
        sumWaves(lines);
        sumPowers(lines);
        return lines;
    }

    /**
     * Test that all the sums are those of the reference.
     */
    @Test
    void testReference()
    {
        final List<String> sums = compute();
        assertEquals(REFERENCE, sums, "new sums:\n" + String.join("\n", sums));
    }
}
