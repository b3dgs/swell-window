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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.Utility;

/**
 * Test {@link RidePump}: what is a stroke, its rhythm and its push.
 */
final class RidePumpTest
{
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;
    /** Height where the strokes start. */
    private static final double LOW = 0.3;

    /**
     * Go up and down for ten seconds, with a rest before each change of side.
     * 
     * @param pump The pump.
     * @param way The way of each stroke, from 0 to 1.
     * @param seconds The time of a stroke with its rest, in seconds.
     * @param wide The factor of the time a stroke may take.
     * @return The sum of the pushes.
     */
    private static double play(RidePump pump, double way, double seconds, double wide)
    {
        double sum = 0.0;
        for (int step = 1; step <= 10 * Game.RATE; step++)
        {
            final double time = step * STEP / seconds;
            final double part = Math.min(1.0, 2.0 * (time % 1.0));
            final double height = LOW + way * ((int) time % 2 == 0 ? part : 1.0 - part);
            sum += pump.update(STEP, height, wide);
        }
        return sum;
    }

    /**
     * Test the constructor of the tuning.
     * 
     * @throws ReflectiveOperationException If error.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        Utility.assertConstructorPrivate(LineTuning.class);
    }

    /**
     * Test the push of a stroke: more with its way, less with its time.
     * 
     * @param way The way on the face.
     * @param seconds The time, in seconds.
     * @param push The push.
     */
    @ParameterizedTest
    @CsvSource({"0.4,0.5,1.0", "0.8,0.8,1.0", "0.12,0.3,0.0", "0.26,0.5,0.5", "0.4,1.1,0.5", "0.6,1.4,0.0", "1.0,5.0,0.0"})
    void testPush(double way, double seconds, double push)
    {
        assertEquals(push, RidePump.getPush(way, seconds), 1.0E-6);
    }

    /**
     * Test the rhythm: each quick change of side gives a push but the first one, slow or short ones give none, and the
     * wide timing takes slower ones.
     */
    @Test
    void testRhythm()
    {
        final double quick = play(new RidePump(LOW), 0.45, 0.6, 1.0);
        assertTrue(quick > 14.0 && quick <= 16.0, "quick " + quick);
        assertEquals(0.0, play(new RidePump(LOW), 0.45, 2.5, 1.0));
        assertEquals(0.0, play(new RidePump(LOW), 0.1, 0.3, 1.0));
        assertTrue(play(new RidePump(LOW), 0.45, 1.5, 1.0) < 0.1);
        assertTrue(play(new RidePump(LOW), 0.45, 1.5, 2.0) > 4.0);
    }

    /**
     * Test the run: the pushes fill it, it fades alone, and a manoeuvre ends it.
     */
    @Test
    void testRun()
    {
        final RidePump pump = new RidePump(LOW);
        assertEquals(0.0, pump.getRun());
        pump.add(1.0);
        assertEquals(LineTuning.PUMP_RUN, pump.getRun());
        pump.add(1.0);
        pump.add(1.0);
        assertEquals(1.0, pump.getRun());
        for (int step = 0; step < LineTuning.PUMP_SECONDS / 2.0 * Game.RATE; step++)
        {
            assertEquals(0.0, pump.update(STEP, LOW, 1.0));
        }
        assertEquals(0.5, pump.getRun(), 1.0E-6);
        pump.reset(1.0);
        assertEquals(0.0, pump.getRun());
        assertEquals(0.0, pump.update(STEP, LOW, 1.0));
    }
}
