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
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Tuning;

/**
 * Test {@link TideWindow}.
 */
final class TideWindowTest
{
    /** Precision of the factors. */
    private static final double PRECISION = 1.0E-9;

    /**
     * Test the levels in the window and their factor, whole in the middle.
     */
    @Test
    void testWindow()
    {
        final TideWindow window = new TideWindow(-1.0, 1.0);

        assertTrue(window.contains(-1.0));
        assertTrue(window.contains(1.0));
        assertFalse(window.contains(-1.1));
        assertFalse(window.contains(1.1));
        assertEquals(1.0, window.rate(0.0), PRECISION);
        assertEquals(Tuning.RATING_EDGE, window.rate(-1.0), PRECISION);
        assertEquals(Tuning.RATING_EDGE, window.rate(1.0), PRECISION);
        assertEquals(Tuning.RATING_OFF_BAR, window.rate(1.1));
        assertEquals(Tuning.RATING_OFF_BAR, window.rate(-1.1));
    }

    /**
     * Test that a window without any level is worth nothing on the bar.
     */
    @Test
    void testEmpty()
    {
        assertEquals(Tuning.RATING_OFF_BAR, new TideWindow(1.0, 1.0).rate(1.0));
    }
}
