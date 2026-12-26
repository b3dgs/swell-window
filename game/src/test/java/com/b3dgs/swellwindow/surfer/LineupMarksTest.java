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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Sandbanks;
import com.b3dgs.swellwindow.beach.Spot;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.lineup.LineupPeak;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Test {@link LineupMarks} and {@link LineupMark}: the peaks marked along the beach.
 */
final class LineupMarksTest
{
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;
    /** Time for all the banks to be looked at and their marks to show, in seconds. */
    private static final double SETTLED = 4.0;
    /** Days looked at. */
    private static final int DAYS = 40;

    /** The weather. */
    private final Weather weather = new Weather(Tuning.VIEW_SEED);
    /** The banks. */
    private final Sandbanks banks = new Sandbanks(weather,
                                                  Tuning.VIEW_SEED,
                                                  Tuning.BEACH_UNITS,
                                                  Tuning.BEACH_FACE_SLOPE);

    /**
     * Enter a slot.
     * 
     * @param day The day.
     * @return Its waves.
     */
    private SlotWaves enter(int day)
    {
        final Beach beach = banks.at(day);
        final SlotWaves waves = SlotWaves.of(Tuning.VIEW_SEED, weather, beach.getLength());
        waves.enter(beach, day, Slot.AFTERNOON);
        return waves;
    }

    /**
     * Follow the waves from a place.
     * 
     * @param spot The marks.
     * @param waves The waves.
     * @param surfer The surfer, that stays where it is.
     * @param seconds The time, in seconds.
     */
    private static void play(LineupSpot spot, SlotWaves waves, Surfer surfer, double seconds)
    {
        for (int step = 0; step < seconds * Game.RATE; step++)
        {
            waves.advance(STEP);
            waves.follow();
            spot.update(STEP, waves, surfer);
        }
    }

    /**
     * Test that each bank whose waves open has its mark, seen from the sand, beyond its break, within reach and on its
     * shoal; that one that closes out has none; and that there are several on most days, never a crowd.
     */
    @Test
    void testPeaks()
    {
        int several = 0;
        int surfed = 0;
        for (int day = Tuning.VIEW_DAY; day < Tuning.VIEW_DAY + DAYS; day++)
        {
            final SlotWaves waves = enter(day);
            final Beach beach = banks.at(day);
            final Surfer surfer = new Surfer(beach.getLength(), beach.getStart(), -60.0);
            final LineupSpot spot = new LineupSpot();
            play(spot, waves, surfer, SETTLED);
            // one that has just closed out still fades
            final List<LineupMark> seen = spot.getMarks()
                                              .getSeen()
                                              .stream()
                                              .filter(mark -> mark.getPeak().isPresent())
                                              .toList();
            assertTrue(seen.size() <= beach.getBanks().size());
            for (final LineupMark mark : seen)
            {
                final LineupPeak peak = mark.getPeak().orElseThrow();
                assertTrue(peak.open());
                assertEquals(RideTuning.LINEUP_SHOULDER, Math.abs(mark.getX() - peak.x()), 6.0);
                assertTrue(mark.getY() < SeaTuning.SEA_LIMIT + RideTuning.LINEUP_ACROSS, "y " + mark.getY());
                assertTrue(mark.getY() > beach.waterline(mark.getX(), waves.getField().getLevel()));
                assertTrue(mark.getOpacity() <= RideTuning.LINEUP_OTHER);
            }
            surfed += seen.isEmpty() ? 0 : 1;
            several += seen.size() > 1 ? 1 : 0;
        }
        assertTrue(surfed > DAYS / 3, "surfed " + surfed);
        assertTrue(several > surfed / 2, "several " + several + " of " + surfed);
    }

    /**
     * Test that the bank of the player has one mark only, the bright one, that the marks stay between two waves, go on
     * a wave, and that the ones of a slot are forgotten in the next one.
     */
    @Test
    void testChoice()
    {
        final int day = findDay();
        final SlotWaves waves = enter(day);
        final Beach beach = banks.at(day);
        final LineupSpot spot = new LineupSpot();
        final Surfer sand = new Surfer(beach.getLength(), beach.getStart(), -60.0);
        play(spot, waves, sand, SETTLED);
        final LineupMark first = spot.getMarks().getSeen().get(0);
        final Surfer surfer = new Surfer(beach.getLength(), first.getX() + 60.0, first.getY() + 5.0);
        final SurferSea sea = new SurferSea(beach, waves.getDate(), waves.getConditions());
        while (!surfer.getState().isAfloat())
        {
            surfer.update(STEP, 0.0, 0.0, sea);
        }
        while (spot.getPeak().isEmpty())
        {
            play(spot, waves, surfer, STEP);
        }
        play(spot, waves, surfer, SETTLED);
        final List<LineupMark> others = spot.getMarks().getSeen();
        assertFalse(others.isEmpty());
        assertTrue(spot.getMark().isSeen());
        assertTrue(others.stream().noneMatch(mark -> Math.abs(mark.getX() - spot.getX()) < RideTuning.LINEUP_SHOAL));

        // all the marks of the beach are there again whatever wave comes, then none in a flat sea
        play(spot, waves, sand, 60.0);
        assertFalse(spot.getMarks().getSeen().isEmpty());
        waves.enter(banks.at(findFlat()), findFlat(), Slot.AFTERNOON);
        play(spot, waves, sand, SETTLED);
        assertTrue(spot.getMarks().getSeen().isEmpty());
    }

    /**
     * Find a day with several peaks.
     * 
     * @return The day.
     */
    private int findDay()
    {
        int day = Tuning.VIEW_DAY;
        while (count(day) < 3)
        {
            day++;
        }
        return day;
    }

    /**
     * Find a day with a flat sea.
     * 
     * @return The day.
     */
    private int findFlat()
    {
        int day = 0;
        while (!weather.at(day, Slot.AFTERNOON).isFlat())
        {
            day++;
        }
        return day;
    }

    /**
     * Count the peaks of a day.
     * 
     * @param day The day.
     * @return The number of marks.
     */
    private int count(int day)
    {
        final Beach beach = banks.at(day);
        final LineupSpot spot = new LineupSpot();
        play(spot, enter(day), new Surfer(beach.getLength(), beach.getStart(), -60.0), SETTLED);
        return spot.getMarks().getSeen().size();
    }

    /**
     * Test that the peaks go with a surfer to another spot: those around it are marked, those too far are not any more.
     */
    @Test
    void testCoast()
    {
        int marked = 0;
        for (int day = Tuning.VIEW_DAY; day < Tuning.VIEW_DAY + DAYS; day += 4)
        {
            final SlotWaves waves = enter(day);
            final Beach beach = banks.at(day);
            final LineupSpot spot = new LineupSpot();
            play(spot, waves, new Surfer(beach.getLength(), beach.getStart(), -60.0), SETTLED);
            final double x = Spot.BUNKERS.getStart();
            play(spot, waves, new Surfer(beach.getLength(), x, -60.0), SETTLED);
            for (final LineupMark mark : spot.getMarks().getSeen())
            {
                assertTrue(Math.abs(mark.getX() - x) < 4.0 * Tuning.BEACH_UNIT_WIDTH, day + ": " + mark.getX());
                marked++;
            }
        }
        assertTrue(marked > 0, "no mark");
    }
}
