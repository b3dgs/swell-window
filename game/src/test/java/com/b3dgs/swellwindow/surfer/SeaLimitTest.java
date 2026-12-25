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

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Current;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * Test {@link SeaLimit}: how far a surfer goes, and what brings it back.
 */
final class SeaLimitTest
{
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;
    /** Length of the beach, in meters. */
    private static final double LENGTH = Tuning.BEACH_UNITS * Tuning.BEACH_UNIT_WIDTH;
    /** Place far from both ends, in meters. */
    private static final double MIDDLE = LENGTH / 2.0;

    /**
     * Still water or sand everywhere.
     * 
     * @param level The depth, in meters.
     */
    private record Flat(double level) implements SurferWater
    {
        @Override
        public double depth(double x, double y)
        {
            return level;
        }

        @Override
        public Current current(double x, double y)
        {
            return Current.NONE;
        }
    }

    /**
     * Create a surfer afloat.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @return The surfer.
     */
    private static Surfer create(double x, double y)
    {
        final Surfer surfer = new Surfer(LENGTH, x, y);
        while (!surfer.getState().isAfloat())
        {
            surfer.update(STEP, 0.0, 0.0, new Flat(5.0));
        }
        return surfer;
    }

    /**
     * Hold a move.
     * 
     * @param surfer The surfer.
     * @param seconds The time, in seconds.
     * @param moveX The move alongshore.
     * @param moveY The move toward the ocean.
     */
    private static void play(Surfer surfer, double seconds, double moveX, double moveY)
    {
        for (int step = 0; step < seconds * Game.RATE; step++)
        {
            surfer.update(STEP, moveX, moveY, new Flat(5.0));
        }
    }

    /**
     * Test that nothing holds a surfer within the limits, farther out than the old view went.
     */
    @Test
    void testFree()
    {
        assertEquals(Current.NONE.out(), SeaLimit.getBack(MIDDLE, SeaTuning.SEA_LIMIT, LENGTH).out(), 0.0);
        final Surfer surfer = create(MIDDLE, 200.0);
        play(surfer, 30.0, 0.0, 1.0);
        assertEquals(200.0 + 30.0 * Tuning.PLAYER_PADDLE_SPEED, surfer.getY(), 1.0E-6);
        assertFalse(SeaLimit.isOut(surfer));
        assertFalse(SeaLimit.isAside(surfer));
    }

    /**
     * Test that the open sea slows a surfer down little by little, tells it, holds it before the farthest water, and
     * brings it back when it lets go.
     */
    @Test
    void testOut()
    {
        final Surfer surfer = create(MIDDLE, SeaTuning.SEA_LIMIT + 1.0);
        assertTrue(SeaLimit.isOut(surfer));
        play(surfer, 1.0, 0.0, 1.0);
        assertTrue(surfer.getSpeed() > Tuning.PLAYER_PADDLE_SPEED / 2.0, "a wall at once");
        play(surfer, 60.0, 0.0, 1.0);
        final double far = surfer.getY();
        assertTrue(far > SeaTuning.SEA_LIMIT && far < SeaTuning.SEA_LIMIT + SeaTuning.SEA_LIMIT_WAY, "far " + far);
        assertTrue(surfer.getSpeed() < 0.1);
        play(surfer, 60.0, 0.0, 0.0);
        assertTrue(surfer.getY() < far - 5.0);
        assertTrue(surfer.getY() >= SeaTuning.SEA_LIMIT);
    }

    /**
     * Test that no surfer paddles against the farthest water, even with the fastest sprint on the longest board.
     */
    @Test
    void testStrongest()
    {
        final double way = SeaTuning.SEA_LIMIT + SeaTuning.SEA_LIMIT_WAY;
        assertTrue(way < SeaTuning.SEA_OUT);
        assertTrue(SeaTuning.SEA_OUT < Tuning.BEACH_OUTER_LINE);
        final double fastest = 1.2 * 1.4 * Tuning.SPRINT_FACTOR * Tuning.PLAYER_PADDLE_SPEED;
        assertTrue(-SeaLimit.getBack(MIDDLE, way, LENGTH).out() > fastest);
    }

    /**
     * Test both ends of the beach on the water, and that they never push toward the ocean.
     */
    @Test
    void testAside()
    {
        for (final double side : new double[] {-1.0, 1.0})
        {
            final double end = side < 0.0 ? 0.0 : LENGTH;
            final Surfer surfer = create(end - side * (SeaTuning.SEA_SIDE + 5.0), 200.0);
            assertFalse(SeaLimit.isAside(surfer));
            play(surfer, 60.0, side, 0.0);
            assertTrue(SeaLimit.isAside(surfer));
            final double left = Math.abs(end - surfer.getX());
            assertTrue(left > Tuning.PLAYER_MARGIN && left < SeaTuning.SEA_SIDE, "left " + left);
            assertEquals(200.0, surfer.getY(), 1.0E-6);
            play(surfer, 60.0, 0.0, 0.0);
            assertTrue(Math.abs(end - surfer.getX()) > left + 5.0);
        }
    }

    /**
     * Test that a surfer that walks to the end of the beach is told, and that no water pushes it.
     */
    @Test
    void testSand()
    {
        final Surfer surfer = new Surfer(LENGTH, 100.0, 0.0);
        assertFalse(SeaLimit.isAside(surfer));
        for (int step = 0; step < 5 * Game.RATE; step++)
        {
            surfer.update(STEP, -1.0, 0.0, new Flat(-1.0));
        }
        assertEquals(Tuning.PLAYER_MARGIN, surfer.getX());
        assertTrue(SeaLimit.isAside(surfer));
        assertFalse(SeaLimit.isOut(surfer));
    }
}
