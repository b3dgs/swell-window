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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.weather.SeaBreeze;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Test {@link BreezeWindow}.
 */
final class BreezeWindowTest
{
    /** Seed of the game. */
    private static final long SEED = 5L;
    /** Precision of the times, in seconds. */
    private static final double PRECISION = 1.0E-3;

    /**
     * Test that the window holds the true start, never at its ends nor always at its middle, that it closes as the day
     * comes and never fully, and that the days without breeze have none.
     */
    @Test
    void testWindow()
    {
        final Weather weather = new Weather(SEED);
        int early = 0;
        int breezes = 0;
        for (int day = Tuning.FORECAST_HORIZON; day < Calendar.DAYS_PER_YEAR; day++)
        {
            final Optional<SeaBreeze> breeze = weather.seaBreeze(day);
            BreezeWindow previous = new BreezeWindow(Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);
            for (int lead = Tuning.FORECAST_HORIZON; lead >= 0; lead--)
            {
                final Optional<BreezeWindow> found = BreezeWindow.of(SEED, weather, day - lead, day);
                assertEquals(breeze.isPresent(), found.isPresent());
                if (found.isPresent())
                {
                    final BreezeWindow window = found.get();
                    final double start = breeze.orElseThrow().start();
                    assertTrue(window.earliest() < start && start < window.latest());
                    assertTrue(window.earliest() > previous.earliest() && window.latest() < previous.latest());
                    previous = window;
                }
            }
            if (breeze.isPresent())
            {
                breezes++;
                assertEquals(Tuning.FORECAST_BREEZE_MIN * Calendar.SECONDS_PER_HOUR,
                             previous.latest() - previous.earliest(),
                             PRECISION);
                early += breeze.get().start() < (previous.earliest() + previous.latest()) / 2.0 ? 1 : 0;
            }
        }
        assertTrue(early > breezes / 4 && early < breezes * 3 / 4);
    }

    /**
     * Test that the days out of the horizon are refused.
     */
    @Test
    void testRefused()
    {
        final Weather weather = new Weather(SEED);
        assertThrows(IllegalArgumentException.class, () -> BreezeWindow.of(SEED, weather, 5, 4));
        assertThrows(IllegalArgumentException.class,
                     () -> BreezeWindow.of(SEED, weather, 0, Tuning.FORECAST_HORIZON + 1));
    }
}
