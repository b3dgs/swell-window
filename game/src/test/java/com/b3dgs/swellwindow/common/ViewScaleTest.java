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

import org.junit.jupiter.api.Test;

/**
 * Test {@link ViewScale}.
 */
final class ViewScaleTest
{
    /** Precision of the places. */
    private static final double PRECISION = 1.0E-9;

    /**
     * Test the constructor.
     * 
     * @throws ReflectiveOperationException If error.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        Utility.assertConstructorPrivate(ViewScale.class);
    }

    /**
     * Test the bottom of the view, the shoreline and the outer limit, and that each way is the reverse of the other.
     */
    @Test
    void testRows()
    {
        final int height = Tuning.VIEW_HEIGHT;
        assertEquals(height, ViewScale.toRow(-Tuning.VIEW_LAND, height), PRECISION);
        assertEquals(height - Tuning.VIEW_LAND * Tuning.VIEW_SCALE, ViewScale.toRow(0.0, height), PRECISION);
        assertEquals(0.0, ViewScale.toRow(ViewScale.fromHeight(height), height), PRECISION);
        for (double place = -Tuning.VIEW_LAND; place < Tuning.BEACH_OUTER_LINE; place += 1.5)
        {
            assertEquals(place, ViewScale.toPlace(ViewScale.toRow(place, height), height), PRECISION);
            assertEquals(place, ViewScale.fromHeight(ViewScale.toHeight(place)), PRECISION);
        }
    }
}
