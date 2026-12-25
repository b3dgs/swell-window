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
package com.b3dgs.swellwindow.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.common.AidTuning;
import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.common.TimingAid;
import com.b3dgs.swellwindow.gear.Board;

/**
 * Test {@link Manoeuvre}, {@link ManoeuvreSection} and {@link ManoeuvreRun}.
 */
final class ManoeuvreTest
{
    /** Precision. */
    private static final double PRECISION = 1.0E-9;
    /** Duration of a step, in seconds. */
    private static final double STEP = RideSea.STEP;
    /** A steep face, hollow. */
    private static final RideFace HOLLOW = new RideFace(1.5, 1.0, 1.0, 1.0);
    /** A steep face, soft. */
    private static final RideFace SOFT = new RideFace(1.5, 1.0, 0.0, 1.0);
    /** A flat shoulder. */
    private static final RideFace FLAT = new RideFace(1.5, 0.5, 0.0, 1.0);
    /** An expert. */
    private static final Rider EXPERT = new Rider(1.0, Board.SHORTBOARD, 0.0);

    /**
     * Get a section.
     * 
     * @param height The height on the face.
     * @param breakIn The time before the break, in seconds.
     * @param speed The speed over the one held.
     * @param face The face.
     * @return The section, that does not close.
     */
    private static ManoeuvreSection section(double height, double breakIn, double speed, RideFace face)
    {
        return new ManoeuvreSection(height, breakIn, speed, face, false);
    }

    /**
     * Test the manoeuvre each section offers to an expert.
     */
    @Test
    void testSections()
    {
        assertEquals(Optional.of(Manoeuvre.BOTTOM_TURN), section(0.1, 1.5, 0.7, SOFT).find(1.0, null));
        assertEquals(Optional.of(Manoeuvre.CUTBACK), section(0.5, 3.0, 0.7, FLAT).find(1.0, null));
        assertEquals(Optional.of(Manoeuvre.CARVE), section(0.5, 1.5, 0.9, SOFT).find(1.0, null));
        assertEquals(Optional.of(Manoeuvre.SNAP), section(0.8, 1.5, 0.7, SOFT).find(1.0, null));
        assertEquals(Optional.of(Manoeuvre.TUBE), section(0.5, 0.5, 0.9, HOLLOW).find(1.0, null));
        assertEquals(Optional.of(Manoeuvre.AERIAL), section(0.95, 0.5, 0.9, SOFT).find(1.0, null));
        final ManoeuvreSection closing = new ManoeuvreSection(0.5, 0.5, 0.9, HOLLOW, true);
        assertEquals(Optional.of(Manoeuvre.FLOATER), closing.find(1.0, null));
    }

    /**
     * Test what a section does not offer: without speed, on a wave too small or a face too flat, twice in a row, or to
     * a surfer of too low a level.
     */
    @Test
    void testRefused()
    {
        assertTrue(section(0.1, 1.5, 0.5, SOFT).find(1.0, null).isEmpty());
        assertTrue(section(0.8, 1.0, 0.7, FLAT).find(1.0, null).isEmpty());
        assertFalse(section(0.5, 0.5, 0.9, new RideFace(0.8, 1.0, 1.0, 1.0)).isTube());
        assertTrue(section(0.1, 1.5, 0.7, SOFT).find(1.0, Manoeuvre.BOTTOM_TURN).isEmpty());
        for (final Manoeuvre manoeuvre : Manoeuvre.values())
        {
            if (manoeuvre.getLevel() > 0.0)
            {
                final ManoeuvreSection best = new ManoeuvreSection(manoeuvre == Manoeuvre.SNAP ? 0.8 : 0.5,
                                                                   0.5,
                                                                   1.0,
                                                                   HOLLOW,
                                                                   manoeuvre == Manoeuvre.FLOATER);
                final double under = manoeuvre.getLevel() - 0.01;
                assertNotEquals(Optional.of(manoeuvre), best.find(under, null));
            }
        }
    }

    /**
     * Test the way of each manoeuvre on the face, from the line to its end, and its speed.
     */
    @Test
    void testWay()
    {
        for (final Manoeuvre manoeuvre : Manoeuvre.values())
        {
            assertEquals(0.3, manoeuvre.getHeight(0.3, 0.0, 1.0), PRECISION);
            assertEquals(0.85, manoeuvre.getHeading(0.85, 0.0, 1.0), PRECISION);
            final double end = manoeuvre.getHeight(0.3, 1.0, 1.0);
            assertTrue(end > 0.0 && end < 1.0);
            // as wide as it is, it ends at the same place
            assertEquals(end, manoeuvre.getHeight(0.3, 1.0, 0.5), PRECISION);
            for (final Double part : RideTuning.MANOEUVRE_PARTS.get(manoeuvre.ordinal()))
            {
                assertEquals(manoeuvre.getHeight(0.3, part - PRECISION, 1.0),
                             manoeuvre.getHeight(0.3, part, 1.0),
                             1.0E-6);
                assertEquals(manoeuvre.getHeading(0.3, part - PRECISION, 1.0),
                             manoeuvre.getHeading(0.3, part, 1.0),
                             1.0E-6);
                // without any width it goes straight with the peel
                assertTrue(manoeuvre.getHeading(0.85, part, 0.0) > 0.85);
            }
            assertTrue(manoeuvre.getSpeed(0.1) < manoeuvre.getSpeed(1.0));
            assertTrue(manoeuvre.getSeconds() > 0.0);
        }
        assertTrue(Manoeuvre.AERIAL.getHeight(0.9, 0.5, 1.0) > 1.0);
        assertTrue(Manoeuvre.TUBE.isOverFoam());
        assertFalse(Manoeuvre.SNAP.isOverFoam());
    }

    /**
     * Get a run with an offer.
     * 
     * @return The run.
     */
    private static ManoeuvreRun offered()
    {
        return offered(TimingAid.NORMAL);
    }

    /**
     * Get a run with an offer.
     * 
     * @param aid The help the player asks.
     * @return The run.
     */
    private static ManoeuvreRun offered(TimingAid aid)
    {
        final RideSea sea = RideSea.open(PeelSide.LEFT);
        final RideWave wave = new RideWave(sea.getField(), sea.getField().getBreakers().get(0), RideSea.GLASSY);
        final ManoeuvreRun run = new ManoeuvreRun();
        final ManoeuvreSection section = section(0.1, 1.5, 0.7, SOFT);
        run.offer(section, EXPERT, wave, aid);
        assertTrue(run.getOffer().isEmpty());
        assertEquals(ManoeuvreEvent.NONE, run.update(RideTuning.MANOEUVRE_REST_SECONDS, false));
        run.offer(section, EXPERT, wave, aid);
        assertEquals(Optional.of(Manoeuvre.BOTTOM_TURN), run.getOffer());
        return run;
    }

    /**
     * Go on without a press until a time before the best moment.
     * 
     * @param run The run.
     * @param left The time, in seconds.
     */
    private static void waitGauge(ManoeuvreRun run, double left)
    {
        while (run.getGauge().orElseThrow().getLeft() > left + STEP / 2.0)
        {
            assertEquals(ManoeuvreEvent.NONE, run.update(STEP, false));
        }
    }

    /**
     * Test a press at the best moment: the manoeuvre runs to its end, then an offer comes after the rest.
     */
    @Test
    void testDone()
    {
        final ManoeuvreRun run = offered();
        waitGauge(run, STEP);
        assertEquals(ManoeuvreEvent.STARTED, run.update(STEP, true));
        assertTrue(run.getQuality() > 0.9);
        assertEquals(Optional.of(Manoeuvre.BOTTOM_TURN), run.getCurrent());
        assertTrue(run.getOffer().isEmpty());
        assertTrue(run.getGauge().isEmpty());
        assertEquals(ManoeuvreEvent.NONE, run.update(STEP, true));
        assertTrue(run.getProgress() > 0.0);
        assertEquals(ManoeuvreEvent.ENDED, run.update(Manoeuvre.BOTTOM_TURN.getSeconds(), false));
        assertTrue(run.getCurrent().isEmpty());
        assertEquals(0.0, run.getProgress());
    }

    /**
     * Test the other presses: just out of the window only a miss, far from it a fall, none lets the offer go.
     */
    @Test
    void testMissed()
    {
        final ManoeuvreRun fall = offered();
        assertEquals(ManoeuvreEvent.FELL, fall.update(STEP, true));

        final ManoeuvreRun miss = offered();
        final TimedAction gauge = miss.getGauge().orElseThrow();
        while (gauge.getCursor() < gauge.getStart() - 0.05)
        {
            miss.update(STEP, false);
        }
        assertEquals(ManoeuvreEvent.MISSED, miss.update(STEP, true));
        assertTrue(miss.getOffer().isEmpty());

        final ManoeuvreRun none = offered();
        while (none.getOffer().isPresent())
        {
            assertEquals(ManoeuvreEvent.NONE, none.update(STEP, false));
        }
        assertTrue(none.getCurrent().isEmpty());
    }

    /**
     * Test the aid: the same press, a little early, is a miss without it and a manoeuvre with it, and the gauge gives
     * more time.
     */
    @Test
    void testAid()
    {
        final double early = 0.6;
        final ManoeuvreRun plain = offered();
        final double left = plain.getGauge().orElseThrow().getLeft();
        waitGauge(plain, early);
        assertEquals(ManoeuvreEvent.MISSED, plain.update(STEP, true));
        final ManoeuvreRun wide = offered(TimingAid.WIDE);
        assertEquals(AidTuning.AID_SLOW * left, wide.getGauge().orElseThrow().getLeft(), 1.0E-6);
        waitGauge(wide, early);
        assertEquals(ManoeuvreEvent.STARTED, wide.update(STEP, true));
    }
}
