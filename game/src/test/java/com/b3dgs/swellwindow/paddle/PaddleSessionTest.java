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
package com.b3dgs.swellwindow.paddle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.Wave;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.waves.PaddleWave;
import com.b3dgs.swellwindow.waves.WaveField;
import com.b3dgs.swellwindow.waves.WaveSets;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * Test {@link PaddleSession} on beaches of a game, against the waves as {@link WaveField} draws them.
 */
final class PaddleSessionTest
{
    /** Time between a wave drawn and the rule, in seconds: far under a step of the front on the screen. */
    private static final double PRECISION = 0.05;
    /** Distance from an edge of the foam where the columns drawn are not compared, in meters. */
    private static final double EDGE = 1.0;
    /** The banks of a game: few enough for their waves to be followed on all of them. */
    private static final Beach BEACH = Beach.first(Tuning.VIEW_SEED, 7, Tuning.BEACH_FACE_SLOPE);
    /** A swell of a mid-size day, oblique. */
    private static final Swell SWELL = new Swell(1.2, 11.0, 20.0);
    /** Its waves. */
    private static final WaveSets SETS = new WaveSets(1L, 0, Slot.DAWN, SWELL, 3.0E6);

    /**
     * Get the conditions with a swell alone.
     * 
     * @param swell The swell.
     * @return The conditions.
     */
    private static Conditions conditions(Swell swell)
    {
        return new Conditions(swell, List.of(), new Swell(0.0, 4.0, 0.0), new Wind(0.0, 0.0), 15.0, 15.0);
    }

    /**
     * Get the first broken wave drawn that comes to a place, no later than the rule looks ahead.
     * 
     * @param field The waves drawn, at a time.
     * @param column The column.
     * @param place The distance from the shoreline, in meters.
     * @return The wave, empty if none.
     */
    private static Optional<Breaker> findDrawn(WaveField field, int column, double place)
    {
        final double at = field.getTime(column, place);
        return field.getBreakers()
                    .stream()
                    .filter(breaker -> field.getSince(breaker, column) < at)
                    .filter(breaker -> field.getSince(breaker, column) > at - PaddleSession.AHEAD_SECONDS)
                    .filter(breaker -> breaker.isBroken(column, at))
                    .findFirst();
    }

    /**
     * Check if a place is near an edge of the foam of a wave, where a column is not precise enough.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @param level The level of the tide, in meters.
     * @return <code>true</code> if near the edge of the foam of a wave of the session.
     */
    private static boolean isEdge(double x, double y, double level)
    {
        return SETS.between(-Tuning.SET_BEFORE_SECONDS, 600.0).stream().anyMatch(wave ->
        {
            final double depth = WaveMath.breakingDepth(wave.height());
            return Math.abs(BEACH.breakLine(x, depth, level) - y) < EDGE
                   || Math.abs(BEACH.breakLine(x, Tuning.VIEW_BAR_WATER, level) - y) < EDGE
                   || Math.abs(BEACH.foamEnd(x, depth, level) - y) < EDGE;
        });
    }

    /**
     * Test that the waves are those drawn: the same wave, broken at the same places, at the same time, of the same
     * height, over the whole beach at several levels of the tide, one that nearly dries the bars among them.
     */
    @Test
    void testAsDrawn()
    {
        int broken = 0;
        int none = 0;
        for (final double level : new double[] {-1.6, -0.3, 1.0})
        {
            final WaveField field = WaveField.of(BEACH.getLength());
            field.enter(BEACH, SETS, conditions(SWELL), level, 1.0);
            final double played = 100.0;
            field.advance(played);
            final PaddleWaves waves = PaddleSession.of(BEACH, SETS, conditions(SWELL), level, 1.0);
            for (int column = 3; column < field.getColumns(); column += 47)
            {
                final double x = (column + 1.0 / 2.0) * Tuning.VIEW_WAVE_COLUMN / Tuning.VIEW_SCALE;
                for (double y = 1.0; y < 240.0; y += 7.0)
                {
                    final Optional<Breaker> drawn = findDrawn(field, column, y);
                    final Optional<PaddleWave> wave = waves.next(x, y, played);
                    if (drawn.isPresent() && !isEdge(x, y, level))
                    {
                        final double at = field.getTime(column, y);
                        final PaddleWave met = wave.orElseThrow();
                        assertEquals(drawn.get().getWave().played(), met.crossing());
                        assertEquals(played + at - field.getSince(drawn.get(), column), met.arrival(), PRECISION);
                        assertEquals(drawn.get().getHeight(column, at), met.height(), PRECISION);
                        broken++;
                    }
                    else if (drawn.isEmpty() && !isEdge(x, y, level))
                    {
                        // a wave of the rule alone is not in the water yet
                        assertTrue(wave.filter(met -> field.getBreakers()
                                                           .stream()
                                                           .anyMatch(b -> b.getWave().played() == met.crossing()))
                                       .isEmpty());
                        none++;
                    }
                }
            }
        }
        assertTrue(broken > 100, "broken " + broken);
        assertTrue(none > 100, "none " + none);
    }

    /**
     * Test the foam of each wave of a session: broken between its break line and its end, no wave out of it, and the
     * speed of the front that of its travel.
     */
    @Test
    void testFoam()
    {
        final PaddleWaves waves = new PaddleSession(BEACH, SETS, SWELL, 0.0, 1.1);
        final double x = BEACH.shoal(2);
        for (final Wave wave : SETS.between(0.0, 200.0))
        {
            final double depth = WaveMath.breakingDepth(wave.height()) * 1.1;
            final double breaks = BEACH.breakLine(x, depth, 0.0);
            final double ends = BEACH.foamEnd(x, depth, 0.0);
            final double before = wave.played() + BEACH.travel(x, breaks, 0.0) - 2.0;
            final double after = wave.played() + BEACH.travel(x, ends, 0.0) - 2.0;
            assertEquals(wave.played(), waves.next(x, breaks - 0.01, before).orElseThrow().crossing());
            assertEquals(wave.played(), waves.next(x, ends + 0.01, after).orElseThrow().crossing());
            assertTrue(waves.next(x, breaks + 0.01, before).filter(m -> m.crossing() == wave.played()).isEmpty());
            assertTrue(waves.next(x, ends - 0.01, after).filter(m -> m.crossing() == wave.played()).isEmpty());

            final PaddleWave met = waves.next(x, breaks - 5.0, before).orElseThrow();
            assertEquals(wave.swell().period(), met.period());
            assertEquals(WaveMath.shallowSpeed(BEACH.depth(x, breaks - 6.0)), met.speed(), 0.2);
        }
    }

    /**
     * Test that asking again from the arrival of a wave gives the one after it.
     */
    @Test
    void testOrder()
    {
        final PaddleWaves waves = new PaddleSession(BEACH, SETS, SWELL, 0.0, 1.0);
        int count = 0;
        for (double x = 20.0; x < BEACH.getLength(); x += 3.0)
        {
            Optional<PaddleWave> wave = waves.next(x, 100.0, 50.0);
            while (wave.isPresent() && wave.get().arrival() < 300.0)
            {
                final PaddleWave before = wave.get();
                wave = waves.next(x, 100.0, before.arrival());
                assertTrue(wave.filter(after -> after.crossing() <= before.crossing()
                                                || after.arrival() <= before.arrival()).isEmpty());
                count++;
            }
        }
        assertTrue(count > 20, "count " + count);
    }

    /**
     * Test the places without any wave: on the dry sand, and beyond the outer line where nothing is drawn. A flat sea
     * has none at all.
     */
    @Test
    void testNone()
    {
        final double x = BEACH.shoal(2);
        final PaddleWaves waves = new PaddleSession(BEACH, SETS, SWELL, 0.0, 1.0);
        assertTrue(waves.next(x, -5.0, 100.0).isEmpty());
        assertTrue(waves.next(x, Tuning.BEACH_OUTER_LINE, 100.0).isEmpty());
        assertTrue(waves.next(x, Tuning.BEACH_OUTER_LINE + 1.0, 100.0).isEmpty());
        final Conditions flat = conditions(new Swell(Tuning.SWELL_FLAT_HEIGHT / 2.0, 11.0, 0.0));
        assertSame(PaddleWaves.NONE, PaddleSession.of(BEACH, SETS, flat, 0.0, 1.0));
    }

    /**
     * Test the values refused.
     */
    @Test
    void testInvalid()
    {
        final PaddleWaves waves = new PaddleSession(BEACH, SETS, SWELL, 0.0, 1.0);
        final Class<IllegalArgumentException> refused = IllegalArgumentException.class;
        assertThrows(refused, () -> new PaddleSession(BEACH, SETS, SWELL, Double.NaN, 1.0));
        assertThrows(refused, () -> new PaddleSession(BEACH, SETS, SWELL, 0.0, 0.0));
        assertThrows(refused, () -> waves.next(Double.NaN, 0.0, 0.0));
        assertThrows(refused, () -> waves.next(0.0, 0.0, Double.NaN));
    }
}
