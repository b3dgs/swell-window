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
package com.b3dgs.swellwindow.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

/**
 * Test {@link Board}.
 */
final class BoardTest
{
    /**
     * Test that a board that paddles faster is always harder to dive, from the shortboard to the longboard.
     */
    @Test
    void testFactors()
    {
        assertEquals(1.0, Board.SHORTBOARD.getPaddle());
        assertEquals(1.0, Board.SHORTBOARD.getDive());
        for (final Board board : Board.values())
        {
            assertTrue(board.getPaddle() >= Board.SHORTBOARD.getPaddle());
            assertTrue(board.getPaddle() <= Board.LONGBOARD.getPaddle());
            for (final Board other : Board.values())
            {
                assertEquals(Double.compare(board.getPaddle(), other.getPaddle()),
                             Double.compare(board.getDive(), other.getDive()),
                             board + " " + other);
            }
        }
    }

    /**
     * Test that the nine boards of the design are there.
     */
    @Test
    void testCount()
    {
        assertEquals(9, Board.values().length);
    }

    /**
     * Test that the surfer rolls with the boards too long to be pushed under a wave: those as long as the funboard.
     */
    @Test
    void testRolled()
    {
        final Set<Board> rolled = EnumSet.allOf(Board.class);
        rolled.removeIf(board -> !board.isRolled());
        assertEquals(EnumSet.of(Board.FUNBOARD, Board.SOFT_TOP, Board.GUN, Board.LONGBOARD), rolled);
    }
}
