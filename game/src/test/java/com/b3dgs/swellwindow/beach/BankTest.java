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
package com.b3dgs.swellwindow.beach;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * Test {@link Bank}.
 */
final class BankTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-9;
    /** A formed bank. */
    private static final Bank FORMED = new Bank(130.0, 1.0, 0.8, PeelSide.LEFT, 2.4, 10.0);
    /** A straight bank far out. */
    private static final Bank STRAIGHT = new Bank(240.0, 2.4, 0.0, PeelSide.LEFT, 2.4, 0.0);
    /** A day without chance, but for the side. */
    private static final Bank.Chance NONE = new Bank.Chance(0.0, 0.0, 0.0, 0.0, PeelSide.RIGHT);
    /** Power of a storm day, in kilowatts per meter. */
    private static final double STORM = 2.0 * Tuning.BANK_POWER_FULL;
    /** Power of a day of moderate swell, in kilowatts per meter. */
    private static final double MODERATE = (2.0 * Tuning.BANK_POWER_CALM + Tuning.BANK_POWER_STORM / 2.0) / 2.0;

    /**
     * Get a day with a drift only.
     * 
     * @param drift The draw of the drift.
     * @return The random part of the day.
     */
    private static Bank.Chance drift(double drift)
    {
        return new Bank.Chance(drift, 0.0, 0.0, 0.0, PeelSide.RIGHT);
    }

    /**
     * Get a bank after days of the same power, without drift.
     * 
     * @param first The first bank.
     * @param power The power, in kilowatts per meter.
     * @param days The number of days.
     * @return The last bank.
     */
    private static Bank run(Bank first, double power, int days)
    {
        Bank bank = first;
        for (int day = 0; day < days; day++)
        {
            bank = bank.next(power, NONE);
        }
        return bank;
    }

    /**
     * Test that a storm moves the bar out, deepens and straightens it, faster when it is stronger.
     */
    @Test
    void testStorm()
    {
        final Bank weak = FORMED.next(Curve.mix(Tuning.BANK_POWER_STORM, Tuning.BANK_POWER_FULL, 0.5), NONE);
        final Bank strong = FORMED.next(STORM, NONE);

        assertTrue(weak.distance() > FORMED.distance() && strong.distance() > weak.distance());
        assertTrue(weak.crest() > FORMED.crest() && strong.crest() > weak.crest());
        assertTrue(weak.shape() < FORMED.shape() && strong.shape() < weak.shape());
        assertEquals(FORMED.shape(), FORMED.next(Tuning.BANK_POWER_STORM, NONE).shape(), PRECISION);
    }

    /**
     * Test that a moderate steady swell forms the shape and the channel, and brings the bar in, and that the bar takes
     * its drawn side when it rebuilds.
     */
    @Test
    void testBuild()
    {
        final Bank built = run(STRAIGHT, MODERATE, 60);

        assertTrue(built.shape() > 0.9);
        assertTrue(built.distance() < STRAIGHT.distance() && built.distance() > Tuning.BANK_DISTANCE_BUILT);
        assertTrue(built.crest() < STRAIGHT.crest() && built.crest() > Tuning.BANK_CREST_BUILT);
        assertTrue(built.channel() - built.crest() > 1.0);
        assertSame(PeelSide.RIGHT, built.side());
        assertSame(PeelSide.LEFT, run(FORMED, MODERATE, 60).side());
    }

    /**
     * Test that a calm welds the bar to the beach and fills the channel.
     */
    @Test
    void testCalm()
    {
        final Bank welded = run(FORMED, 0.0, 120);

        assertEquals(Tuning.BANK_DISTANCE_MIN, welded.distance(), 1.0);
        assertEquals(Tuning.BANK_CREST_MIN, welded.crest(), 0.01);
        assertTrue(welded.shape() < 0.01);
        assertEquals(welded.crest(), welded.channel(), 0.05);
    }

    /**
     * Test that the shoal drifts with the draw, in its bounds.
     */
    @Test
    void testDrift()
    {
        assertEquals(FORMED.shoal() + Tuning.BANK_DRIFT, FORMED.next(MODERATE, drift(1.0)).shoal(), PRECISION);
        assertEquals(Tuning.BANK_DRIFT_MAX, FORMED.next(MODERATE, drift(1000.0)).shoal());
        assertEquals(-Tuning.BANK_DRIFT_MAX, FORMED.next(MODERATE, drift(-1000.0)).shoal());
        assertNotEquals(FORMED, FORMED.next(MODERATE, NONE));
    }

    /**
     * Test that a bar moves on its own, within the bounds of the bars.
     */
    @Test
    void testChance()
    {
        final double much = 1000.0;
        final Bank still = FORMED.next(MODERATE, NONE);
        final Bank moved = FORMED.next(MODERATE, new Bank.Chance(0.0, 1.0, 1.0, 1.0, PeelSide.LEFT));
        final Bank most = FORMED.next(MODERATE, new Bank.Chance(0.0, much, much, much, PeelSide.LEFT));
        final Bank least = FORMED.next(MODERATE, new Bank.Chance(0.0, -much, -much, -much, PeelSide.LEFT));

        assertEquals(still.distance() + Tuning.BANK_CHANCE_DISTANCE, moved.distance(), PRECISION);
        assertEquals(still.crest() + Tuning.BANK_CHANCE_CREST, moved.crest(), PRECISION);
        assertEquals(still.shape() + Tuning.BANK_CHANCE_SHAPE, moved.shape(), PRECISION);
        assertEquals(Tuning.BANK_DISTANCE_MAX, most.distance());
        assertEquals(Tuning.BANK_CREST_MAX, most.crest());
        assertEquals(1.0, most.shape());
        assertEquals(Tuning.BANK_DISTANCE_MIN, least.distance());
        assertEquals(Tuning.BANK_CREST_MIN, least.crest());
        assertEquals(0.0, least.shape());
    }

    /**
     * Test that the values without physical meaning are refused.
     */
    @Test
    void testRefused()
    {
        final PeelSide side = PeelSide.BOTH;
        assertThrows(IllegalArgumentException.class, () -> new Bank(0.0, 1.0, 0.5, side, 1.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new Bank(100.0, -1.0, 0.5, side, 1.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new Bank(100.0, 2.1, 0.5, side, 2.1, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new Bank(100.0, 1.0, -0.1, side, 1.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new Bank(100.0, 1.0, 1.1, side, 1.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new Bank(100.0, 1.0, 0.5, side, 0.9, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new Bank(100.0, 1.0, 0.5, side, 1.0, Double.NaN));
        assertThrows(NullPointerException.class, () -> new Bank(100.0, 1.0, 0.5, null, 1.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> FORMED.next(-1.0, NONE));
        assertThrows(IllegalArgumentException.class, () -> FORMED.next(Double.NaN, NONE));
    }
}
