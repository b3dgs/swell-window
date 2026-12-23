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
package com.b3dgs.swellwindow.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

/**
 * Test {@link Facing}.
 */
final class FacingTest
{
    /**
     * Test the eight directions of the axes and the diagonals.
     */
    @Test
    void testDirections()
    {
        assertSame(Facing.RIGHT, Facing.of(1.0, 0.0));
        assertSame(Facing.UP_RIGHT, Facing.of(1.0, 1.0));
        assertSame(Facing.UP, Facing.of(0.0, 1.0));
        assertSame(Facing.UP_LEFT, Facing.of(-1.0, 1.0));
        assertSame(Facing.LEFT, Facing.of(-1.0, 0.0));
        assertSame(Facing.LEFT, Facing.of(-1.0, -0.0));
        assertSame(Facing.DOWN_LEFT, Facing.of(-1.0, -1.0));
        assertSame(Facing.DOWN, Facing.of(0.0, -1.0));
        assertSame(Facing.DOWN_RIGHT, Facing.of(1.0, -1.0));
    }

    /**
     * Test that a vector takes the closest direction, whatever its length.
     */
    @Test
    void testClosest()
    {
        for (final Facing facing : Facing.values())
        {
            for (final double away : new double[] {-22.0, 0.0, 22.0})
            {
                final double angle = StrictMath.toRadians(facing.getAngle() + away);
                assertSame(facing, Facing.of(0.01 * StrictMath.cos(angle), 0.01 * StrictMath.sin(angle)));
            }
        }
    }

    /**
     * Test the angles, counter-clockwise from the right.
     */
    @Test
    void testAngle()
    {
        assertEquals(0.0, Facing.RIGHT.getAngle());
        assertEquals(90.0, Facing.UP.getAngle());
        assertEquals(180.0, Facing.LEFT.getAngle());
        assertEquals(315.0, Facing.DOWN_RIGHT.getAngle());
    }

    /**
     * Test that a turn goes by the shorter way, one direction at a time, to its end.
     */
    @Test
    void testTurn()
    {
        assertSame(Facing.UP_RIGHT, Facing.RIGHT.turn(Facing.UP));
        assertSame(Facing.DOWN_RIGHT, Facing.RIGHT.turn(Facing.DOWN));
        assertSame(Facing.RIGHT, Facing.DOWN_RIGHT.turn(Facing.UP));
        assertSame(Facing.UP_RIGHT, Facing.RIGHT.turn(Facing.LEFT));
        for (final Facing from : Facing.values())
        {
            for (final Facing to : Facing.values())
            {
                final int turns = Math.abs(from.ordinal() - to.ordinal());
                Facing facing = from;
                for (int turn = 0; turn < Math.min(turns, Facing.values().length - turns); turn++)
                {
                    assertNotSame(to, facing);
                    facing = facing.turn(to);
                }
                assertSame(to, facing);
                assertSame(to, facing.turn(to));
            }
        }
    }

    /**
     * Test the vectors without direction.
     */
    @Test
    void testInvalid()
    {
        assertThrows(IllegalArgumentException.class, () -> Facing.of(0.0, -0.0));
        assertThrows(IllegalArgumentException.class, () -> Facing.of(Double.NaN, 1.0));
        assertThrows(IllegalArgumentException.class, () -> Facing.of(1.0, Double.POSITIVE_INFINITY));
    }
}
