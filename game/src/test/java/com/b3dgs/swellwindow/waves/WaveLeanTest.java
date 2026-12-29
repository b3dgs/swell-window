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
package com.b3dgs.swellwindow.waves;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Test {@link WaveLean}.
 */
final class WaveLeanTest
{
    /** The line. */
    private final WaveLean lean = new WaveLean();

    /**
     * Test that a line that rises by the same rows goes on, whatever its rise, and that a bend ends it.
     */
    @Test
    void testStraight()
    {
        lean.start(10.0);
        assertTrue(lean.isStraight(30.0, 4.0));
        lean.extend(30.0, 4.0);
        assertTrue(lean.isStraight(50.0, 8.0));
        lean.extend(50.0, 8.0);

        assertFalse(lean.isStraight(50.0, 12.0));
        assertEquals(10.0, lean.getFrom());
        assertEquals(50.0, lean.getTo());
    }

    /**
     * Test that a slow bend ends the line before a row is farther from it than the largest gap.
     */
    @Test
    void testGap()
    {
        final double bend = 0.01;
        lean.start(0.0);
        int end = 0;
        while (lean.isStraight(bend * (end + 1) * (end + 1), end + 1.0))
        {
            end++;
            lean.extend(bend * end * end, end);
        }

        assertTrue(end > 1);
        for (int place = 0; place <= end; place++)
        {
            final double line = lean.getTo() * place / end;
            assertTrue(Math.abs(line - bend * place * place) <= WaveLean.LARGEST_GAP + 1.0E-9, "place " + place);
        }
    }

    /**
     * Test that a new start forgets the line before.
     */
    @Test
    void testStart()
    {
        lean.start(0.0);
        lean.extend(0.0, 4.0);
        lean.extend(0.0, 8.0);
        lean.start(5.0);

        assertTrue(lean.isStraight(90.0, 4.0));
        assertEquals(5.0, lean.getTo());
    }
}
