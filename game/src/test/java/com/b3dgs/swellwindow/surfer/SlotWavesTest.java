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
package com.b3dgs.swellwindow.surfer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.waves.WaveField;
import com.b3dgs.swellwindow.weather.WaveFace;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Test {@link SlotWaves}.
 */
final class SlotWavesTest
{
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;
    /** Time played, in seconds. */
    private static final int SECONDS = 300;
    /** Most times the waves are worked out again meanwhile, for the tide mostly. */
    private static final int MOST = 100;
    /** Largest way of the line of the break from the one of the wind of the moment, in meters. */
    private static final double CLOSE = 0.1;

    /**
     * Test that the waves are not worked out again each time the wind moves by nothing, and that they still break where
     * the wind of the moment makes them.
     */
    @Test
    void testSettles()
    {
        final Weather weather = new Weather(Tuning.VIEW_SEED);
        final Beach beach = new Sandbanks(weather,
                                          Tuning.VIEW_SEED,
                                          Tuning.BEACH_UNITS,
                                          Tuning.BEACH_FACE_SLOPE).at(Tuning.VIEW_DAY);
        final SlotWaves waves = SlotWaves.of(Tuning.VIEW_SEED, weather, beach.getLength());
        waves.enter(beach, Tuning.VIEW_DAY, Slot.MORNING);
        final WaveField field = waves.getField();
        final double x = beach.getLength() / 2.0;
        final double height = WaveMath.breakingDepth(waves.getBreakingHeight());
        double level = field.getLevel();
        double factor = field.getDepthFactor();
        int settles = 0;
        for (int step = 0; step < SECONDS * Game.RATE; step++)
        {
            waves.advance(STEP);
            waves.follow();
            if (Double.compare(level, field.getLevel()) != 0 || Double.compare(factor, field.getDepthFactor()) != 0)
            {
                settles++;
                level = field.getLevel();
                factor = field.getDepthFactor();
            }
            if (step % Game.RATE == 0)
            {
                final double exact = WaveFace.of(weather.wind(waves.getDate())).depthFactor();
                assertEquals(beach.breakLine(x, height * exact, level),
                             beach.breakLine(x, height * factor, level),
                             CLOSE,
                             "step " + step);
            }
        }
        assertTrue(settles > 0 && settles < MOST, "settles " + settles);
    }
}
