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
package com.b3dgs.swellwindow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Test {@link Energy}.
 */
final class EnergyTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-6;

    /**
     * Test the numbers: each cost over zero and in order, the rest on the feet faster than afloat.
     */
    @Test
    void testTuning()
    {
        assertTrue(Tuning.ENERGY_FORM > 0.0 && Tuning.ENERGY_FORM <= 1.0);
        assertTrue(Tuning.ENERGY_BACK > 0.0 && Tuning.ENERGY_BACK < 1.0);
        assertTrue(Tuning.ENERGY_STAND > Tuning.ENERGY_FLOAT && Tuning.ENERGY_FLOAT > 0.0);
        assertTrue(Tuning.ENERGY_TUMBLE_MAX > Tuning.ENERGY_TUMBLE_MIN && Tuning.ENERGY_TUMBLE_MIN > 0.0);
        assertTrue(Tuning.ENERGY_DIVE_POOR > Tuning.ENERGY_DIVE_BEST && Tuning.ENERGY_DIVE_POOR < 1.0);
        assertTrue(Tuning.ENERGY_BAIL > 0.0 && Tuning.ENERGY_BAIL < 1.0);
        assertTrue(Tuning.ENERGY_EXHAUSTED_SPEED > 0.0 && Tuning.ENERGY_EXHAUSTED_SPEED < 1.0);
    }

    /**
     * Test the size and the level at the start.
     */
    @Test
    void testStart()
    {
        final Energy usual = new Energy();
        assertEquals(Tuning.ENERGY_TANK, usual.getSize());
        assertEquals(Tuning.ENERGY_TANK * Tuning.ENERGY_FORM, usual.getLevel(), PRECISION);
        final Energy tired = new Energy(80.0, 0.25);
        assertEquals(20.0, tired.getLevel(), PRECISION);
        assertEquals(0.75, tired.getFatigue(), PRECISION);
        assertFalse(tired.isExhausted());
    }

    /**
     * Test the limits of the tank, and the exhaustion that lasts until the level is back.
     */
    @Test
    void testExhaustion()
    {
        final Energy energy = new Energy(40.0, 1.0);
        energy.spend(39.0);
        assertFalse(energy.isExhausted());
        energy.spend(2.0);
        assertEquals(0.0, energy.getLevel());
        assertEquals(1.0, energy.getFatigue());
        assertTrue(energy.isExhausted());

        energy.recover(40.0 * Tuning.ENERGY_BACK - 1.0);
        assertTrue(energy.isExhausted());
        energy.recover(1.0);
        assertFalse(energy.isExhausted());
        energy.recover(100.0);
        assertEquals(40.0, energy.getLevel());
    }

    /**
     * Test the values refused.
     */
    @Test
    void testInvalid()
    {
        final Energy energy = new Energy();
        assertThrows(IllegalArgumentException.class, () -> new Energy(0.0, 1.0));
        assertThrows(IllegalArgumentException.class, () -> new Energy(1.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new Energy(1.0, 1.1));
        assertThrows(IllegalArgumentException.class, () -> energy.spend(-1.0));
        assertThrows(IllegalArgumentException.class, () -> energy.recover(Double.NaN));
    }
}
