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

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.lineup.Lineup;
import com.b3dgs.swellwindow.lineup.LineupReading;
import com.b3dgs.swellwindow.paddle.PaddleInput;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Test {@link LineupSpot}.
 */
final class LineupSpotTest
{
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;
    /** Way beyond the break where the surfer waits, in meters. */
    private static final double OUT = 15.0;
    /** Days looked at. */
    private static final int DAYS = 60;

    /**
     * Create a surfer afloat beyond the break.
     * 
     * @param waves The waves.
     * @param beach The beach.
     * @param x The place alongshore, in meters.
     * @return The surfer.
     */
    private static Surfer settle(SlotWaves waves, Beach beach, double x)
    {
        final Surfer surfer = new Surfer(beach.getLength(), x, waves.getBreakLine(x) + OUT);
        final SurferSea sea = new SurferSea(beach, waves.getDate(), waves.getConditions());
        while (!surfer.getState().isAfloat())
        {
            surfer.update(STEP, PaddleInput.move(0.0, 0.0), sea);
        }
        return surfer;
    }

    /**
     * Read the next wave from the place of a surfer.
     * 
     * @param waves The waves.
     * @param surfer The surfer.
     * @param open If it has to open.
     * @return The reading, empty without any.
     */
    private static Optional<LineupReading> read(SlotWaves waves, Surfer surfer, boolean open)
    {
        final double part = open ? RideTuning.LINEUP_WORTH_OPEN : RideTuning.LINEUP_WORTH;
        final double height = part * waves.getBreakingHeight();
        final Optional<LineupReading> next = Lineup.next(waves.getField(),
                                                         waves.getConditions().wind(),
                                                         surfer.getX(),
                                                         surfer.getY(),
                                                         height);
        return open ? Lineup.nextOpen(waves.getField(),
                                      waves.getConditions().wind(),
                                      surfer.getX(),
                                      surfer.getY(),
                                      height)
                    : next;
    }

    /**
     * Test that the ring goes to a wave that opens when one comes, even a little smaller and after one that closes out,
     * and to the next one worth it when they all close out.
     */
    @Test
    void testOpen()
    {
        final Weather weather = new Weather(Tuning.VIEW_SEED);
        final Sandbanks banks = new Sandbanks(weather,
                                              Tuning.VIEW_SEED,
                                              Tuning.BEACH_UNITS,
                                              Tuning.BEACH_FACE_SLOPE);
        int let = 0;
        int closed = 0;
        for (int day = 0; day < DAYS; day++)
        {
            final Beach beach = banks.at(Tuning.VIEW_DAY + day);
            final SlotWaves waves = SlotWaves.of(Tuning.VIEW_SEED, weather, beach.getLength());
            waves.enter(beach, Tuning.VIEW_DAY + day, Slot.AFTERNOON);
            for (int unit = 0; unit < Tuning.BEACH_UNITS; unit++)
            {
                final double x = beach.shoal(unit);
                final Surfer surfer = settle(waves, beach, x);
                final LineupSpot spot = new LineupSpot();
                spot.update(STEP, waves, surfer);
                if (spot.isOutside())
                {
                    final Optional<LineupReading> next = read(waves, surfer, false);
                    final Optional<LineupReading> open = read(waves, surfer, true);
                    final Optional<LineupReading> wanted = next.filter(reading -> !reading.peak().open())
                                                               .flatMap(reading -> open)
                                                               .or(() -> next);
                    assertEquals(wanted.map(LineupReading::peak), spot.getPeak());
                    let += next.isPresent() && open.isPresent() && !next.get().peak().open() ? 1 : 0;
                    closed += next.filter(reading -> !reading.peak().open()).isPresent() && open.isEmpty() ? 1 : 0;
                }
            }
        }
        assertTrue(let > 0, "none let go");
        assertTrue(closed > 0, "none closes out");
    }
}
