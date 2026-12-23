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
package com.b3dgs.swellwindow.sea;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * Test {@link SwellEvent}.
 */
final class SwellEventTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-6;
    /** Distance of the storm, in meters. */
    private static final double DISTANCE = 3.0E6;
    /** Time of the arrival, in seconds. */
    private static final double ARRIVAL = 1.0E6;
    /** Duration of the storm, in seconds. */
    private static final double STORM = 1.0E5;
    /** Swell at the peak. */
    private static final Swell PEAK = new Swell(3.0, 14.0, 12.0);
    /** Steps of a walk. */
    private static final int STEPS = 50;

    /**
     * Create the event.
     * 
     * @return The event.
     */
    private static SwellEvent create()
    {
        return SwellEvent.of(7L, DISTANCE, PEAK, ARRIVAL, STORM);
    }

    /**
     * Test the swell at the arrival, the peak and the end, and out of the event.
     */
    @Test
    void testStages()
    {
        final SwellEvent event = create();

        assertEquals(7L, event.id());
        assertEquals(DISTANCE, event.distance());
        assertEquals(new Swell(0.0, PEAK.period() * Tuning.SWELL_FORERUNNER, PEAK.direction()), event.at(ARRIVAL));
        assertEquals(PEAK, event.at(event.peak()));
        assertEquals(0.0, event.at(event.end()).height());
        assertEquals(PEAK.period() * Tuning.SWELL_TAIL, event.at(event.end()).period(), PRECISION);
        assertEquals(0.0, event.at(0.0).height());
        assertEquals(0.0, event.at(2.0 * event.end()).height());

        assertFalse(event.isActive(Math.nextDown(ARRIVAL)));
        assertTrue(event.isActive(ARRIVAL));
        assertTrue(event.isActive(event.peak()));
        assertFalse(event.isActive(event.end()));
        assertThrows(IllegalArgumentException.class, () -> event.at(Double.NaN));
    }

    /**
     * Test that the period always falls, while the height rises to the peak then fades.
     */
    @Test
    void testShape()
    {
        final SwellEvent event = create();
        Swell previous = event.at(ARRIVAL);
        for (int i = 1; i <= STEPS; i++)
        {
            final Swell swell = event.at(Curve.mix(ARRIVAL, event.peak(), (double) i / STEPS));
            assertTrue(swell.period() < previous.period());
            assertTrue(swell.height() > previous.height());
            previous = swell;
        }
        for (int i = 1; i <= STEPS; i++)
        {
            final Swell swell = event.at(Curve.mix(event.peak(), event.end(), (double) i / STEPS));
            assertTrue(swell.period() < previous.period());
            assertTrue(swell.height() < previous.height());
            previous = swell;
        }
    }

    /**
     * Test that, until the peak, each period arrives at the time its waves need to cover the distance, so that the
     * 16 s waves come before the 14 s ones, and that the storm lengthens the fade.
     */
    @Test
    void testTravel()
    {
        final SwellEvent event = create();
        final double storm = event.peak() - DISTANCE / WaveMath.groupSpeed(PEAK.period());
        final double early = storm + DISTANCE / WaveMath.groupSpeed(16.0);

        assertTrue(early > ARRIVAL && early < event.peak());
        assertEquals(16.0, event.at(early).period(), PRECISION);
        assertEquals(ARRIVAL,
                     storm + DISTANCE / WaveMath.groupSpeed(PEAK.period() * Tuning.SWELL_FORERUNNER),
                     PRECISION);
        assertEquals(event.end() + STORM, SwellEvent.of(7L, DISTANCE, PEAK, ARRIVAL, 2.0 * STORM).end(), PRECISION);
    }

    /**
     * Test the ground swell on both sides of its bound.
     */
    @Test
    void testGround()
    {
        final double bound = Tuning.PERIOD_GROUND;

        assertTrue(SwellEvent.of(0L, DISTANCE, new Swell(1.0, bound, 0.0), ARRIVAL, STORM).isGround());
        assertFalse(SwellEvent.of(0L, DISTANCE, new Swell(1.0, Math.nextDown(bound), 0.0), ARRIVAL, STORM).isGround());
    }
}
