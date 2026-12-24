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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.body.EnergyTuning;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.paddle.PaddleInput;
import com.b3dgs.swellwindow.paddle.PaddleResult;
import com.b3dgs.swellwindow.paddle.PaddleWaves;

/**
 * Test {@link PaddleWave}, {@link PaddleResult} and {@link PaddleInput}.
 */
final class PaddleWaveTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-6;
    /** Period of the waves, in seconds. */
    private static final double PERIOD = 11.0;

    /**
     * Create a wave of a height.
     * 
     * @param height The height, in meters.
     * @return The wave.
     */
    private static PaddleWave wave(double height)
    {
        return new PaddleWave(0.0, 10.0, height, PERIOD, 5.0);
    }

    /**
     * Test the difficulty: it grows with the height, the period, the fatigue and the factor, and stays within 1.
     */
    @Test
    void testDifficulty()
    {
        final double middle = wave(1.2).difficulty(0.0, 1.0);
        assertEquals(0.0, wave(0.0).difficulty(0.0, 1.0));
        assertTrue(middle > 0.0 && middle < 1.0);
        assertTrue(wave(1.5).difficulty(0.0, 1.0) > middle);
        assertTrue(new PaddleWave(0.0, 10.0, 1.2, PERIOD + 4.0, 5.0).difficulty(0.0, 1.0) > middle);
        assertEquals(middle + Tuning.PASS_FATIGUE / 2.0, wave(1.2).difficulty(0.5, 1.0), PRECISION);
        assertEquals(middle / 2.0, wave(1.2).difficulty(0.0, 0.5), PRECISION);
        assertEquals(1.0, wave(20.0).difficulty(1.0, 3.0));
    }

    /**
     * Test the wave that is too strong for a duck dive: from a height that falls with the fatigue.
     */
    @Test
    void testTooStrong()
    {
        assertTrue(Tuning.PASS_DIVE_HEIGHT_TIRED < Tuning.PASS_DIVE_HEIGHT);
        assertFalse(wave(Tuning.PASS_DIVE_HEIGHT - 0.01).isTooStrong(0.0, 1.0));
        assertTrue(wave(Tuning.PASS_DIVE_HEIGHT).isTooStrong(0.0, 1.0));
        assertFalse(wave(Tuning.PASS_DIVE_HEIGHT_TIRED).isTooStrong(0.5, 1.0));
        assertTrue(wave(Tuning.PASS_DIVE_HEIGHT_TIRED).isTooStrong(1.0, 1.0));
        // a board that floats more dives under smaller waves only, and one that floats less under the same ones
        final double lower = Tuning.PASS_DIVE_HEIGHT * (1.0 - Tuning.PASS_DIVE_BOARD);
        assertTrue(wave(lower).isTooStrong(0.0, 2.0));
        assertFalse(wave(lower - 0.01).isTooStrong(0.0, 2.0));
        assertFalse(wave(Tuning.PASS_DIVE_HEIGHT - 0.01).isTooStrong(0.0, 0.7));
    }

    /**
     * Test the costs of a wave: a dive under a thrown board, itself under a tumble, in energy and in time, each growing
     * with the wave.
     */
    @Test
    void testCosts()
    {
        double previous = 0.0;
        for (double height = 0.0; height <= Tuning.PASS_HEIGHT_FULL; height += 0.25)
        {
            final PaddleWave wave = wave(height);
            final PaddleResult best = new PaddleResult(SurferState.DIVING, 1.0, wave);
            final PaddleResult poor = new PaddleResult(SurferState.DIVING, Tuning.TIMED_QUALITY_EDGE, wave);
            final PaddleResult bail = new PaddleResult(SurferState.BAILING, 1.0, wave);
            final PaddleResult tumble = new PaddleResult(SurferState.TUMBLING, 0.0, wave);
            assertTrue(best.isPassed() && bail.isPassed());
            assertFalse(tumble.isPassed());
            assertTrue(best.energy() > 0.0 && best.energy() < poor.energy());
            assertTrue(poor.energy() < bail.energy() && bail.energy() < tumble.energy());
            assertTrue(tumble.energy() > previous);
            previous = tumble.energy();
            assertTrue(best.seconds() < tumble.seconds());
            assertTrue(height < Tuning.PASS_DIVE_HEIGHT_TIRED || bail.seconds() < tumble.seconds());
        }
        assertEquals(EnergyTuning.ENERGY_TUMBLE_MAX, wave(9.0).tumbleEnergy(), PRECISION);
        // a small wave forgives a beginner, a large one does not
        assertTrue(wave(1.0).tumbleEnergy() < EnergyTuning.ENERGY_TUMBLE_MAX / 7.0);
        assertTrue(wave(2.0).tumbleEnergy() > 4.0 * wave(1.0).tumbleEnergy());
        assertEquals(Tuning.PASS_TUMBLE_SECONDS_MAX, wave(9.0).tumbleSeconds(), PRECISION);
        assertEquals(Tuning.PASS_TUMBLE_SECONDS_MIN, wave(0.0).tumbleSeconds(), PRECISION);
    }

    /**
     * Test that the moves of an input are brought back to their range.
     */
    @Test
    void testInput()
    {
        final PaddleInput input = PaddleInput.move(2.0, -3.0);
        assertEquals(1.0, input.moveX());
        assertEquals(-1.0, input.moveY());
        assertFalse(input.act() || input.paddle());
        assertTrue(input.waves().next(0.0, 0.0, 0.0).isEmpty());
    }

    /**
     * Test the values refused.
     */
    @Test
    void testInvalid()
    {
        final Class<IllegalArgumentException> refused = IllegalArgumentException.class;
        final PaddleWave wave = wave(1.0);
        assertThrows(refused, () -> new PaddleWave(Double.NaN, 0.0, 1.0, PERIOD, 5.0));
        assertThrows(refused, () -> new PaddleWave(0.0, Double.NaN, 1.0, PERIOD, 5.0));
        assertThrows(refused, () -> new PaddleWave(0.0, 0.0, -1.0, PERIOD, 5.0));
        assertThrows(refused, () -> new PaddleWave(0.0, 0.0, 1.0, 0.0, 5.0));
        assertThrows(refused, () -> new PaddleWave(0.0, 0.0, 1.0, PERIOD, 0.0));
        assertThrows(refused, () -> wave.difficulty(-0.1, 1.0));
        assertThrows(refused, () -> wave.difficulty(0.0, -1.0));
        assertThrows(refused, () -> new PaddleInput(0.0, 0.0, false, false, PaddleWaves.NONE, Double.NaN, 1.0));
        assertThrows(refused, () -> new PaddleInput(0.0, 0.0, false, false, PaddleWaves.NONE, 0.0, -1.0));
    }
}
