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
package com.b3dgs.swellwindow.forecast;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * Test {@link ForecastError}.
 */
final class ForecastErrorTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-9;
    /** Seed of the game. */
    private static final long SEED = 5L;
    /** Targets of the statistics. */
    private static final int DAYS = 5000;

    /**
     * Test the spread at the leads it is given at and between them, never falling.
     */
    @Test
    void testSpread()
    {
        assertEquals(Tuning.FORECAST_HEIGHT.get(1).doubleValue(), ForecastError.HEIGHT.spread(1), PRECISION);
        assertEquals(Tuning.FORECAST_HEIGHT.get(2).doubleValue(), ForecastError.HEIGHT.spread(4), PRECISION);
        assertEquals(Tuning.FORECAST_HEIGHT.get(3).doubleValue(), ForecastError.HEIGHT.spread(7), PRECISION);
        assertEquals(Tuning.FORECAST_ARRIVAL.get(1).doubleValue() / 3.0, ForecastError.ARRIVAL.spread(1), PRECISION);
        assertEquals(Tuning.FORECAST_ARRIVAL.get(1).doubleValue(), ForecastError.ARRIVAL.spread(3), PRECISION);
        for (final ForecastError error : ForecastError.values())
        {
            assertEquals(0.0, error.spread(0));
            for (int lead = 1; lead <= Tuning.FORECAST_HORIZON; lead++)
            {
                assertTrue(error.spread(lead) >= error.spread(lead - 1), error.name());
            }
            assertTrue(error.spread(Tuning.FORECAST_HORIZON) > error.spread(1));
            assertEquals(error.spread(Tuning.FORECAST_HORIZON), error.spread(100), PRECISION);
        }
    }

    /**
     * Test that the draws have the spread, around nothing, and that an error is the same each time.
     */
    @Test
    void testDraw()
    {
        for (final int lead : new int[] {1, 4, 7})
        {
            double sum = 0.0;
            double squares = 0.0;
            for (int day = 0; day < DAYS; day++)
            {
                final double error = ForecastError.AIR.draw(SEED, day, Slot.DAWN, lead);
                sum += error;
                squares += error * error;
            }
            final double spread = ForecastError.AIR.spread(lead);
            assertEquals(0.0, sum / DAYS, 0.05 * spread);
            assertEquals(spread, Math.sqrt(squares / DAYS), 0.05 * spread);
        }
        assertEquals(ForecastError.AIR.draw(SEED, 3, Slot.DAWN, 5), ForecastError.AIR.draw(SEED, 3, Slot.DAWN, 5));
        assertNotEquals(ForecastError.AIR.draw(SEED, 3, Slot.DAWN, 5),
                        ForecastError.AIR.draw(SEED + 1L, 3, Slot.DAWN, 5));
    }

    /**
     * Test that the errors, the days, the slots and the leads all have their own draws.
     */
    @Test
    void testStreams()
    {
        final Set<Double> draws = new TreeSet<>();
        int count = 0;
        for (final ForecastError error : ForecastError.values())
        {
            for (int day = 0; day < 3; day++)
            {
                for (final Slot slot : Slot.values())
                {
                    for (int lead = 4; lead <= Tuning.FORECAST_HORIZON; lead++)
                    {
                        final double last = error.draw(SEED, day, slot, lead) - error.draw(SEED, day, slot, lead - 1);
                        final double before = error.spread(lead - 1);
                        final double after = error.spread(lead);
                        draws.add(Double.valueOf(last / Math.sqrt(after * after - before * before)));
                        count++;
                    }
                }
            }
        }
        assertEquals(count, draws.size());
    }
}
