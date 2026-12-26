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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Spot;
import com.b3dgs.swellwindow.common.CoastTuning;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * Test the part of a long coast whose waves a {@link WaveField} follows.
 */
final class WaveWindowTest
{
    /** Precision of a time, in seconds. */
    private static final double PRECISION = 1.0E-9;
    /** The width of a column, in meters. */
    private static final double SIZE = Tuning.VIEW_WAVE_COLUMN / (double) Tuning.VIEW_SCALE;
    /** Columns of a bank unit. */
    private static final double UNIT = Tuning.BEACH_UNIT_WIDTH / SIZE;
    /** The coast. */
    private static final Beach COAST = Beach.first(3L, Tuning.BEACH_UNITS, Tuning.BEACH_FACE_SLOPE);
    /** A very oblique swell: its waves come to an end of the coast long before the other one. */
    private static final Swell SWELL = new Swell(1.4, 12.0, 35.0);

    /**
     * Start the waves of a session.
     * 
     * @param field The field.
     */
    private static void enter(WaveField field)
    {
        field.enter(COAST,
                    new WaveSets(1L, 0, Slot.DAWN, SWELL, 3.0E6),
                    new Conditions(SWELL, List.of(), new Swell(0.0, 4.0, 0.0), new Wind(0.0, 0.0), 15.0, 15.0),
                    0.0,
                    1.0);
    }

    /**
     * Assert that the waves followed are those of a field that follows them all.
     * 
     * @param all The other field, at the same time.
     * @param field The field.
     * @param x The place of the surfer alongshore, in meters.
     */
    private static void assertSameWaves(WaveField all, WaveField field, double x)
    {
        int seen = 0;
        final int column = (int) (x / SIZE);
        for (final Breaker wave : all.getBreakers())
        {
            final double since = all.getSince(wave, column);
            if (since > 0.0 && since < wave.getEdgeAt(column))
            {
                final Breaker same = field.getBreakers()
                                          .stream()
                                          .filter(other -> other.getRank() == wave.getRank())
                                          .findFirst()
                                          .orElseThrow();
                assertEquals(wave.getWave(), same.getWave());
                assertEquals(since, field.getSince(same, column), PRECISION);
                assertEquals(wave.getBreakAt(column), same.getBreakAt(column), PRECISION);
                assertEquals(wave.getEndAt(column), same.getEndAt(column), PRECISION);
                assertEquals(wave.getEdgeAt(column), same.getEdgeAt(column), PRECISION);
                seen++;
            }
        }
        assertTrue(seen > 0, "no wave at " + x);
    }

    /**
     * Test that a surfer that goes along the whole coast, one way then the other, meets the waves it would if they were
     * followed everywhere.
     */
    @Test
    void testSame()
    {
        final double length = COAST.getLength();
        final WaveField all = new WaveField(0.0, SIZE, (int) (length / SIZE) + 1, -Tuning.VIEW_LAND);
        final WaveField field = WaveField.of(length);
        enter(all);
        enter(field);
        assertFalse(field.isFollowed(10.0, 0.0));
        double played = 0.0;
        for (final double to : new double[] {10.0, length - 10.0, Spot.TOWN.getStart()})
        {
            double x = field.getX((field.getFrom() + field.getEnd()) / 2);
            while (Math.abs(to - x) > 1.0)
            {
                x += Math.signum(to - x) * Math.min(120.0, Math.abs(to - x));
                played += 3.0;
                all.advance(played);
                field.advance(played);
                field.watch(x);
                assertSameWaves(all, field, x);
            }
        }
    }

    /**
     * Test that the columns followed do not grow with the coast, that they reach out of the view on both sides of the
     * surfer, and that they change only when it leaves its bank for good.
     */
    @Test
    void testCost()
    {
        final WaveField field = WaveField.of(COAST.getLength());
        enter(field);
        final double border = Spot.TOWN.getStart() + Tuning.BEACH_UNIT_WIDTH / 2.0;
        final int changes = field.getChanges();
        field.watch(border + CoastTuning.WAVE_SLIDE - 1.0);
        assertEquals(changes, field.getChanges());
        field.watch(border + CoastTuning.WAVE_SLIDE + 1.0);
        assertEquals(changes + 1, field.getChanges());
        field.watch(border - CoastTuning.WAVE_SLIDE + 1.0);
        assertEquals(changes + 1, field.getChanges());

        for (double x = 0.0; x < COAST.getLength(); x += 50.0)
        {
            field.watch(x);
            assertTrue(field.getEnd() - field.getFrom() <= (2 * CoastTuning.WAVE_UNITS + 1) * UNIT + 1.0);
            final double view = Tuning.VIEW_WIDTH / 2.0 / Tuning.VIEW_SCALE;
            assertTrue(x < view || x > COAST.getLength() - view || field.isFollowed(x, view), "at " + x);
        }
    }

    /**
     * Test that a short beach is followed as a whole, wherever the surfer is.
     */
    @Test
    void testShort()
    {
        final WaveField field = WaveField.of(SeaTuning.SEA_BANKS * Tuning.BEACH_UNIT_WIDTH);
        assertEquals(0, field.getFrom());
        assertEquals(field.getColumns(), field.getEnd());
        field.watch(0.0);
        assertEquals(field.getColumns(), field.getEnd());
    }
}
