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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.beach.Bank;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.Wave;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.Weather;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * Test {@link WaveField} and {@link Breaker}.
 */
final class WaveFieldTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-6;
    /** Width of a column, in meters. */
    private static final double SIZE = 4.0;
    /** Number of columns: a bank unit. */
    private static final int COLUMNS = 94;
    /** The bottom of the view, in meters. */
    private static final double BOTTOM = -110.0;
    /** The top of the view, in meters. */
    private static final double TOP = 250.0;
    /** The period of the waves, in seconds. */
    private static final double PERIOD = 12.0;
    /** A beach with a well-formed shoal in its middle and a deep channel. */
    private static final Beach BEACH = new Beach(List.of(new Bank(150.0, 1.1, 0.9, PeelSide.LEFT, 3.0, 0.0)),
                                                 Tuning.BEACH_FACE_SLOPE);
    /** The column of the shoal. */
    private static final int SHOAL = (int) (BEACH.shoal(0) / SIZE);
    /** The column of the channel. */
    private static final int CHANNEL = (int) ((BEACH.shoal(0) + Tuning.BANK_CHANNEL_PLACE * Tuning.BEACH_UNIT_WIDTH)
                                              / SIZE);

    /** The waves. */
    private final WaveField field = new WaveField(0.0, SIZE, COLUMNS, BOTTOM);

    /**
     * Start a session of waves.
     * 
     * @param height The height of the swell in deep water, in meters.
     * @param direction The direction of the swell, in degrees.
     * @param level The level of the tide, in meters.
     * @return The waves of the session.
     */
    private WaveSets enter(double height, double direction, double level)
    {
        final Swell swell = new Swell(height, PERIOD, direction);
        final Conditions conditions = new Conditions(swell,
                                                     List.of(),
                                                     new Swell(0.0, 4.0, 0.0),
                                                     new Wind(0.0, 0.0),
                                                     15.0,
                                                     15.0);
        final WaveSets sets = new WaveSets(1L, 0, Slot.DAWN, swell, 3.0E6);
        field.enter(BEACH, sets, conditions, level, 1.0);
        return sets;
    }

    /**
     * Go on to the time the first wave of a set crossed the outer line.
     * 
     * @param sets The waves of the session.
     * @return The wave.
     */
    private Breaker findSetWave(WaveSets sets)
    {
        final Wave first = sets.getWaves().stream().filter(wave -> wave.set() != Wave.LULL).findFirst().orElseThrow();
        field.advance(first.played() + 1.0);
        return field.getBreakers().stream().filter(b -> b.getWave().equals(first)).findFirst().orElseThrow();
    }

    /**
     * Test the waves that did not cross the outer line yet, for the far view: they come at the speed they cross it with,
     * from the same place on, and only until they do.
     */
    @Test
    void testOutside()
    {
        final WaveSets sets = enter(1.5, 0.0, 0.0);
        final Wave wave = sets.getWaves().get(4);
        final FarLines lines = new FarLines(field, 1008);
        field.advance(wave.played() - 10.0);
        assertTrue(field.getOutside(20.0).contains(wave));
        final double far = lines.getPlace(wave, SHOAL);
        assertEquals(Tuning.BEACH_OUTER_LINE + 10.0 * lines.getSpeed(), far, 0.5);
        field.advance(wave.played() - 0.5);
        final double close = lines.getPlace(wave, SHOAL);
        field.advance(wave.played() + 0.5);
        final double in = field.getPlace(SHOAL, field.getSince(wave, SHOAL));
        assertEquals(lines.getSpeed(), close - in, 0.5);
        assertEquals(Tuning.BEACH_OUTER_LINE, lines.getPlace(wave, SHOAL), PRECISION);
        assertFalse(field.getOutside(0.0).stream().anyMatch(other -> other.played() < wave.played()));

        assertEquals(field.getBreakers()
                          .stream()
                          .filter(breaker -> breaker.getWave().equals(wave))
                          .findFirst()
                          .orElseThrow()
                          .getRank(),
                     field.getRank(wave));
    }

    /**
     * Test that a place and its time are the reverse of each other, and the times those of the beach.
     */
    @Test
    void testPlace()
    {
        enter(1.0, 0.0, 0.2);

        for (double place = BOTTOM + 5.0; place < Tuning.BEACH_OUTER_LINE; place += 7.3)
        {
            assertEquals(place, field.getPlace(SHOAL, field.getTime(SHOAL, place)), PRECISION);
        }
        assertEquals(BEACH.travel((SHOAL + 0.5) * SIZE, 100.0, 0.2), field.getTime(SHOAL, 100.0), PRECISION);
        assertEquals(Tuning.BEACH_OUTER_LINE, field.getPlace(SHOAL, -5.0));
        assertEquals(0.0, field.getTime(SHOAL, Tuning.BEACH_OUTER_LINE + 10.0));
        assertEquals(BOTTOM, field.getPlace(SHOAL, 1.0E6), PRECISION);
    }

    /**
     * Test that the crests go to the shore, and that no wave crosses another.
     */
    @Test
    void testCrests()
    {
        enter(1.2, 20.0, 0.0);
        for (double played = 60.0; played < 200.0; played += 0.5)
        {
            field.advance(played);
            for (int column = 0; column < COLUMNS; column += 7)
            {
                double last = Double.NEGATIVE_INFINITY;
                for (final Breaker breaker : field.getBreakers())
                {
                    final double since = field.getSince(breaker, column);
                    final double place = field.getPlace(column, since);
                    assertTrue(place >= last, "a wave crosses another");
                    if (since > 0.0 && place > BOTTOM)
                    {
                        assertTrue(field.getPlace(column, since + 0.1) < place);
                    }
                    last = place;
                }
            }
        }
        assertTrue(field.getBreakers().size() > 2);
    }

    /**
     * Test that the crest runs faster in the deep channel than over the shoal.
     */
    @Test
    void testCrestBends()
    {
        final Breaker breaker = findSetWave(enter(1.2, 0.0, 0.0));
        final double time = field.getTime(SHOAL, 140.0);

        assertTrue(field.getPlace(CHANNEL, time) < 135.0);
        assertEquals(field.getSince(breaker, CHANNEL), field.getSince(breaker, SHOAL), PRECISION);
    }

    /**
     * Test that a wave is known before it crosses the outer line, for the lineup to read it, and not seen until then.
     */
    @Test
    void testAhead()
    {
        final WaveSets sets = enter(1.2, 0.0, 0.0);
        final Wave first = sets.getWaves().stream().filter(wave -> wave.set() != Wave.LULL).findFirst().orElseThrow();
        field.advance(first.played() - SeaTuning.SEA_AHEAD + 1.0);
        final Breaker breaker = field.getBreakers()
                                     .stream()
                                     .filter(b -> b.getWave().equals(first))
                                     .findFirst()
                                     .orElseThrow();
        final double since = field.getSince(breaker, SHOAL);
        assertEquals(1.0 - SeaTuning.SEA_AHEAD, since, PRECISION);
        assertFalse(breaker.isLine(SHOAL, since));
        assertFalse(breaker.isBroken(SHOAL, since));
        assertEquals(Tuning.BEACH_OUTER_LINE, field.getPlace(SHOAL, since));
        assertTrue(SeaTuning.SEA_OUT < Tuning.BEACH_OUTER_LINE);
    }

    /**
     * Test that a swell from the positive side crosses the outer line there first.
     */
    @Test
    void testDirection()
    {
        final Breaker breaker = findSetWave(enter(1.2, 30.0, 0.0));

        assertTrue(field.getSince(breaker, COLUMNS - 1) > field.getSince(breaker, 0) + 5.0);
        final double middle = (field.getSince(breaker, 0) + field.getSince(breaker, COLUMNS - 1)) / 2.0;
        assertEquals(1.0, middle, PRECISION);
    }

    /**
     * Test that a wave has foam from its break line to its foam end only: on the shoal, then none behind the bar; in the
     * channel, only near the shore.
     */
    @Test
    void testFoam()
    {
        final Breaker breaker = findSetWave(enter(0.5, 0.0, 0.0));
        final double depth = WaveMath.breakingDepth(breaker.getWave().height());
        for (int column = 0; column < COLUMNS; column++)
        {
            final double x = (column + 0.5) * SIZE;
            final double line = BEACH.breakLine(x, depth, 0.0);
            final double end = BEACH.foamEnd(x, depth, 0.0);
            for (double time = 0.0; time < 120.0; time += 0.25)
            {
                final double place = field.getPlace(column, time);
                if (breaker.isBroken(column, time))
                {
                    assertTrue(place <= line + PRECISION && place >= end - PRECISION);
                    assertFalse(breaker.isLine(column, time));
                }
            }
            assertEquals(line, field.getPlace(column, breaker.getBreakAt(column)), PRECISION);
            assertEquals(end, field.getPlace(column, breaker.getEndAt(column)), PRECISION);
            assertTrue(breaker.isLine(column, 0.0));
        }
        final double behind = breaker.getEndAt(SHOAL) + 1.0;
        assertTrue(breaker.isLine(SHOAL, behind));
        assertTrue(field.getPlace(SHOAL, breaker.getBreakAt(SHOAL)) > 150.0);
        assertTrue(field.getPlace(CHANNEL, breaker.getBreakAt(CHANNEL)) < 90.0);
        assertEquals(breaker.getEndAt(CHANNEL), breaker.getEdgeAt(CHANNEL));
        assertFalse(breaker.isLine(SHOAL, breaker.getEdgeAt(SHOAL)));
        assertFalse(breaker.isLine(SHOAL, -1.0));
    }

    /**
     * Test that the foam and the swash of a wave follow the curved shore: in line with a channel the wave comes to the
     * edge of the bay, farther toward the land than in front of the shoal, each at the edge of the water there.
     */
    @Test
    void testCurvedShore()
    {
        for (final double level : new double[] {-0.1, 0.4, 1.2})
        {
            final Breaker breaker = findSetWave(enter(1.2, 0.0, level));
            for (int column = 0; column < COLUMNS; column++)
            {
                final double edge = BEACH.waterline((column + 0.5) * SIZE, level);
                assertEquals(edge, field.getPlace(column, breaker.getEdgeAt(column)), PRECISION);
                assertTrue(field.getPlace(column, breaker.getEndAt(column)) >= edge - PRECISION);
            }
            assertEquals(breaker.getEdgeAt(CHANNEL), breaker.getEndAt(CHANNEL));
            final double bay = field.getPlace(CHANNEL, breaker.getEdgeAt(CHANNEL));
            assertTrue(bay < field.getPlace(SHOAL, breaker.getEdgeAt(SHOAL)) - Tuning.SHORE_BAY / 3.0);
        }
    }

    /**
     * Test the height of a wave: growing to its break, falling in the foam, a part of it behind the bar, then nothing at
     * the edge.
     */
    @Test
    void testHeight()
    {
        final Breaker breaker = findSetWave(enter(0.5, 0.0, 0.0));
        final double height = breaker.getWave().height();
        final double breaks = breaker.getBreakAt(SHOAL);
        final double ends = breaker.getEndAt(SHOAL);

        assertEquals(Tuning.VIEW_LINE_OUTER * height, breaker.getHeight(SHOAL, 0.0), PRECISION);
        assertTrue(breaker.getHeight(SHOAL, breaks - 5.0) < breaker.getHeight(SHOAL, breaks - 1.0));
        assertEquals(height, breaker.getHeight(SHOAL, breaks), PRECISION);
        assertTrue(breaker.getHeight(SHOAL, ends - 0.1) < height);
        assertTrue(breaker.getHeight(SHOAL, ends) < breaker.getHeight(SHOAL, ends - 0.1) * 0.6);
        assertEquals(0.0, breaker.getHeight(SHOAL, breaker.getEdgeAt(SHOAL) - PRECISION), 1.0E-3);
    }

    /**
     * Test that the foam is thinner near its sides, where the break jumps, on both sides of the jump.
     */
    @Test
    void testSides()
    {
        final Breaker breaker = findSetWave(enter(0.7, 0.0, 0.0));
        int sides = 0;
        for (int column = 1; column < COLUMNS; column++)
        {
            final double jump = field.getPlace(column, breaker.getBreakAt(column))
                                - field.getPlace(column - 1, breaker.getBreakAt(column - 1));
            if (Math.abs(jump) > Tuning.VIEW_FOAM_SIDE)
            {
                assertEquals(0.0, breaker.getSide(column));
                assertEquals(0.0, breaker.getSide(column - 1));
                sides++;
            }
        }
        assertEquals(2, sides);
        assertEquals(1.0, breaker.getSide(SHOAL));
    }

    /**
     * Test that a bar nearly dry stops the waves.
     */
    @Test
    void testDryBar()
    {
        final Breaker breaker = findSetWave(enter(0.7, 0.0, -0.9));

        assertEquals(breaker.getEndAt(SHOAL), breaker.getEdgeAt(SHOAL));
        assertTrue(field.getPlace(SHOAL, breaker.getEdgeAt(SHOAL)) >= 150.0);
        assertTrue(field.getPlace(CHANNEL, breaker.getEdgeAt(CHANNEL)) < 60.0);
    }

    /**
     * Test the waves counted: those that came before the session at its start, a line, then a broken part too, and none
     * left once the last one is gone.
     */
    @Test
    void testCounts()
    {
        final WaveSets sets = enter(0.7, 0.0, 0.0);
        assertTrue(field.countLines(0, COLUMNS, BOTTOM, TOP) > 0);
        final Breaker breaker = findSetWave(sets);
        final double start = breaker.getWave().played();
        final int before = field.countLines(0, COLUMNS, BOTTOM, TOP);

        field.advance(start + field.getTime(CHANNEL, 200.0));
        assertTrue(field.countLines(0, COLUMNS, BOTTOM, TOP) > 0);
        field.advance(start + breaker.getBreakAt(SHOAL) + 1.0);
        assertTrue(field.countBroken(0, COLUMNS, BOTTOM, TOP) > 0);
        assertTrue(before >= 0);
        assertTrue(field.getBreakers().contains(breaker));

        field.advance(start + 200.0);
        assertFalse(field.getBreakers().contains(breaker));
        field.advance(1.0E5);
        field.advance(1.0E5 + 1.0);
        assertTrue(field.getBreakers().isEmpty());
        assertEquals(0, field.countLines(0, COLUMNS, BOTTOM, TOP) + field.countBroken(0, COLUMNS, BOTTOM, TOP));
    }

    /**
     * Test that the waves in the water at the start of a session are all those that came before it and are not over yet,
     * at the place their travel puts them.
     */
    @Test
    void testStart()
    {
        for (final double direction : new double[] {-40.0, 0.0, 25.0})
        {
            final WaveSets sets = enter(0.7, direction, 0.0);

            final List<Breaker> breakers = field.getBreakers();
            assertTrue(breakers.size() > 2);
            assertTrue(field.getLongest() < Tuning.SET_BEFORE_SECONDS);
            final double first = breakers.get(0).getWave().played();
            assertTrue(first < 0.0 && first >= -field.getLongest());
            assertEquals(sets.between(first, breakers.get(breakers.size() - 1).getWave().played() + PRECISION),
                         breakers.stream().map(Breaker::getWave).toList());
            for (final Breaker breaker : breakers)
            {
                final double since = field.getSince(breaker, COLUMNS / 2);
                assertEquals(-breaker.getWave().played(), since, 1.0);
            }
        }
    }

    /**
     * Test that the waves known before a session are enough on every beach of a year, at the lowest tide too.
     */
    @Test
    void testLongest()
    {
        final Weather weather = new Weather(Tuning.VIEW_SEED);
        final Sandbanks sandbanks = new Sandbanks(weather,
                                                  Tuning.VIEW_SEED,
                                                  Tuning.BEACH_UNITS,
                                                  Tuning.BEACH_FACE_SLOPE);
        final WaveField view = WaveField.of(Tuning.BEACH_UNITS * Tuning.BEACH_UNIT_WIDTH);
        for (int day = 0; day < Calendar.DAYS_PER_YEAR; day++)
        {
            final Slot slot = Slot.values()[day % Slot.values().length];
            final WaveSets sets = WaveSets.of(Tuning.VIEW_SEED, weather, day, slot);
            view.enter(sandbanks.at(day), sets, weather.at(day, slot), -Tuning.TIDE_HALF_RANGE, 1.0);

            assertTrue(view.getLongest() < Tuning.SET_BEFORE_SECONDS, day + ": " + view.getLongest());
        }
    }

    /**
     * Test that the tide and the wind move the break of the waves on their way.
     */
    @Test
    void testSettle()
    {
        final Breaker breaker = findSetWave(enter(0.7, 0.0, 0.0));
        final double place = field.getPlace(SHOAL, breaker.getBreakAt(SHOAL));

        field.settle(-0.5, 1.0);
        final double low = field.getPlace(SHOAL, breaker.getBreakAt(SHOAL));
        field.settle(-0.5, 1.2);

        assertTrue(low > place);
        assertTrue(field.getPlace(SHOAL, breaker.getBreakAt(SHOAL)) > low);
    }

    /**
     * Test that a flat sea has no wave, and that a session starts without the waves of the last one.
     */
    @Test
    void testFlat()
    {
        findSetWave(enter(0.7, 0.0, 0.0));
        assertFalse(field.getBreakers().isEmpty());

        enter(Tuning.SWELL_FLAT_HEIGHT / 2.0, 0.0, 0.0);
        assertTrue(field.getBreakers().isEmpty());
        field.advance(300.0);

        assertTrue(field.getBreakers().isEmpty());
        assertEquals(0, field.countLines(0, COLUMNS, BOTTOM, TOP));
    }

    /**
     * Test that the foam of a larger wave stays longer, within bounds.
     */
    @Test
    void testFoamSeconds()
    {
        final Swell swell = new Swell(1.0, PERIOD, 0.0);
        final Breaker small = new Breaker(new Wave(0.0, 0.0, swell, 0.1, 0), 0, 1);
        final Breaker mid = new Breaker(new Wave(0.0, 0.0, swell, Tuning.VIEW_FOAM_HEIGHT, 0), 3, 1);
        final Breaker large = new Breaker(new Wave(0.0, 0.0, swell, 9.0, 0), 0, 1);

        assertEquals(Tuning.VIEW_FOAM_SECONDS, mid.getFoamSeconds(), PRECISION);
        assertTrue(small.getFoamSeconds() < mid.getFoamSeconds());
        assertTrue(large.getFoamSeconds() > mid.getFoamSeconds());
        assertEquals(3, mid.getRank());
        assertSame(swell, mid.getWave().swell());
    }
}
