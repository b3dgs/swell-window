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
package com.b3dgs.swellwindow.weather;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Swell;

/**
 * Test {@link Conditions}.
 */
final class ConditionsTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-9;
    /** The wind sea. */
    private static final Swell WIND_SEA = new Swell(1.0, 5.0, 0.0);
    /** The wind. */
    private static final Wind WIND = new Wind(0.0, 15.0);

    /**
     * Create conditions.
     * 
     * @param primary The height of the primary swell, in meters.
     * @param others The other swells.
     * @return The conditions.
     */
    private static Conditions create(double primary, List<Swell> others)
    {
        return new Conditions(new Swell(primary, 12.0, 0.0), others, WIND_SEA, WIND, 15.0, 16.0);
    }

    /**
     * Test the combined height of the swells and the power of all the waves.
     */
    @Test
    void testCombined()
    {
        final Conditions alone = create(3.0, List.of());
        final Swell other = new Swell(4.0, 6.0, 20.0);
        final Conditions both = create(3.0, List.of(other));

        assertEquals(3.0, alone.height(), PRECISION);
        assertEquals(alone.primary().power() + WIND_SEA.power(), alone.power(), PRECISION);
        assertEquals(5.0, both.height(), PRECISION);
        assertEquals(alone.power() + other.power(), both.power(), PRECISION);
    }

    /**
     * Test the flat sea on both sides of its bound.
     */
    @Test
    void testFlat()
    {
        assertTrue(create(Tuning.SWELL_FLAT_HEIGHT - PRECISION, List.of()).isFlat());
        assertFalse(create(Tuning.SWELL_FLAT_HEIGHT + PRECISION, List.of()).isFlat());
    }

    /**
     * Test that the conditions keep their own list of swells.
     */
    @Test
    void testOthersCopied()
    {
        final List<Swell> others = new ArrayList<>();
        final Conditions conditions = create(1.0, others);
        others.add(WIND_SEA);

        assertTrue(conditions.others().isEmpty());
    }

    /**
     * Test that the temperatures that are not finite are refused.
     */
    @Test
    void testRefused()
    {
        final Swell swell = new Swell(1.0, 10.0, 0.0);
        final List<Swell> none = List.of();
        assertThrows(IllegalArgumentException.class,
                     () -> new Conditions(swell, none, WIND_SEA, WIND, Double.NaN, 16.0));
        assertThrows(IllegalArgumentException.class,
                     () -> new Conditions(swell, none, WIND_SEA, WIND, 15.0, Double.NaN));
    }
}
