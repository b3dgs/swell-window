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
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Test {@link ManoeuvreLine}: every manoeuvre goes by its places, without any jump and never too quickly.
 */
final class ManoeuvreLineTest
{
    /** Duration of a step, in seconds. */
    private static final double STEP = 0.0005;
    /** Precision of the places. */
    private static final double PRECISION = 1.0E-9;
    /** How much faster than its limit a way may go: it can start with a climb and does not stop at each place. */
    private static final double MARGIN = 1.35;
    /** How quick a longboard is. */
    private static final double LONG = 0.7;

    /**
     * Get the line of a manoeuvre.
     * 
     * @param manoeuvre The manoeuvre.
     * @param climb The climb at its start, in faces per second.
     * @param along How wide it is along the wave.
     * @param quick How quick the board is.
     * @return The line, from the middle of the face.
     */
    private static ManoeuvreLine line(Manoeuvre manoeuvre, double climb, double along, double quick)
    {
        final ManoeuvreLine line = new ManoeuvreLine();
        line.start(manoeuvre, new ManoeuvreLine.Start(0.5, climb, 0.4), 1.0, along, quick);
        return line;
    }

    /**
     * Test the places: the line starts where the surfer is, goes by each of them and ends at the last one.
     * 
     * @param manoeuvre The manoeuvre.
     */
    @ParameterizedTest
    @EnumSource
    void testPlaces(Manoeuvre manoeuvre)
    {
        final ManoeuvreLine line = line(manoeuvre, 0.0, 1.0, 1.0);
        assertEquals(0.5, line.getHeight(0.0), PRECISION);
        assertEquals(0.4, line.getHeading(0.0), PRECISION);
        assertEquals(0.0, line.getPart(0.0), PRECISION);
        assertTrue(line.getSeconds() >= manoeuvre.getSeconds() - PRECISION);
        int place = 0;
        for (double time = 0.0; time < line.getSeconds() + STEP; time += STEP)
        {
            if (place < manoeuvre.getParts().size()
                && line.getPart(time) >= manoeuvre.getParts().get(place).doubleValue())
            {
                assertEquals(manoeuvre.getHeights().get(place).doubleValue(), line.getHeight(time), 0.01);
                assertEquals(manoeuvre.getHeadings().get(place).doubleValue(), line.getHeading(time), 0.01);
                place++;
            }
        }
        assertEquals(manoeuvre.getParts().size(), place);
        assertEquals(1.0, line.getPart(2.0 * line.getSeconds()));
        // without any width it goes straight with the peel
        final ManoeuvreLine straight = line(manoeuvre, 0.0, 0.0, 1.0);
        assertTrue(straight.getHeading(straight.getSeconds() / 2.0) > 0.4);
    }

    /**
     * Test the speed: it starts with the climb of the surfer, ends at rest, never jumps and stays under its limit, lower
     * for a longboard, that takes longer.
     * 
     * @param manoeuvre The manoeuvre.
     */
    @ParameterizedTest
    @EnumSource
    void testSmooth(Manoeuvre manoeuvre)
    {
        for (final double quick : new double[] {1.0, LONG})
        {
            final double start = 0.5 * quick;
            final ManoeuvreLine line = line(manoeuvre, start, 1.0, quick);
            double climb = start;
            double turn = 0.0;
            for (double time = STEP; time < line.getSeconds(); time += STEP)
            {
                final double up = (line.getHeight(time) - line.getHeight(time - STEP)) / STEP;
                final double side = (line.getHeading(time) - line.getHeading(time - STEP)) / STEP;
                assertEquals(climb, up, 0.05, manoeuvre + " climbs at once at " + time);
                assertEquals(turn, side, 0.05, manoeuvre + " turns at once at " + time);
                assertTrue(Math.abs(up) <= MARGIN * quick * manoeuvre.getClimb(), manoeuvre + " climbs at " + up);
                assertTrue(Math.abs(side) <= MARGIN * quick * RideTuning.MANOEUVRE_TURN, manoeuvre + " turns at " + side);
                climb = up;
                turn = side;
            }
            assertEquals(0.0, climb, 0.05);
            assertEquals(0.0, turn, 0.05);
        }
        assertTrue(line(manoeuvre, 0.0, 1.0, LONG).getSeconds() >= line(manoeuvre, 0.0, 1.0, 1.0).getSeconds());
    }
}
