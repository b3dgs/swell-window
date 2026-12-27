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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Bank;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.Wave;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * Test {@link Ripple}: an unbroken wave lifts the water by its height and lets it down where it was.
 */
final class RippleTest
{
    /** Period of the swell, in seconds. */
    private static final double PERIOD = 12.0;
    /** A beach with a well-formed shoal in its middle and a deep channel. */
    private static final Beach BEACH = new Beach(List.of(new Bank(150.0, 1.1, 0.9, PeelSide.LEFT, 3.0, 0.0)),
                                                 Tuning.BEACH_FACE_SLOPE);
    /** The place alongshore. */
    private static final double X = BEACH.shoal(0);
    /** Longest look, in steps. */
    private static final int LONGEST = 600 * Game.RATE;

    /** The highest of the water, in meters. */
    private double high;
    /** The lowest of it, in meters. */
    private double low;
    /** The farthest toward the ocean, in meters. */
    private double out;
    /** The farthest toward the shore, in meters. */
    private double in;

    /**
     * Follow the water at a place under the first wave of a set.
     * 
     * @param height The height of the swell in deep water, in meters.
     * @param y The distance from the shoreline, in meters.
     * @return The height of the wave where it breaks, in meters.
     */
    private double follow(double height, double y)
    {
        final Swell swell = new Swell(height, PERIOD, 0.0);
        final WaveSets sets = new WaveSets(1L, 0, Slot.DAWN, swell, 3.0E6);
        final WaveField field = WaveField.of(BEACH.getLength());
        field.enter(BEACH,
                    sets,
                    new Conditions(swell,
                                   List.of(),
                                   new Swell(0.0, 4.0, 0.0),
                                   new Wind(0.0, 0.0),
                                   15.0,
                                   15.0),
                    0.0,
                    1.0);
        final Wave first = sets.getWaves().stream().filter(wave -> wave.set() != Wave.LULL).findFirst().orElseThrow();
        final int column = (int) (X / (field.getX(1) - field.getX(0)));
        final double crest = first.played() + field.getTime(column, y);
        final Ripple ripple = new Ripple();
        high = 0.0;
        low = 0.0;
        out = 0.0;
        in = 0.0;
        double last = 0.0;
        for (int step = 0; step < LONGEST && field.getPlayed() < crest + PERIOD / 2.0; step++)
        {
            field.advance(field.getPlayed() + 1.0 / Game.RATE);
            if (field.getPlayed() > crest - PERIOD / 2.0)
            {
                ripple.look(field, X, y);
                high = Math.max(high, ripple.getLift());
                low = Math.min(low, ripple.getLift());
                out = Math.max(out, ripple.getSway());
                in = Math.min(in, ripple.getSway());
                assertTrue(field.getPlayed() < crest - 5.0 || Math.abs(ripple.getSway() - last) < 0.05, "a jump");
                last = ripple.getSway();
            }
        }
        return first.height();
    }

    /**
     * Test that the crest lifts the water and the troughs let it down, both by the height of the wave, that it goes to
     * the ocean before the crest and to the shore after it by as much, and that it is a small way.
     */
    @Test
    void testHeight()
    {
        final double small = follow(0.5, 260.0);
        assertTrue(high > 0.2 * small && high < small, "high " + high + " of " + small);
        assertTrue(low < -0.1 * small && low > -high, "low " + low);
        assertEquals(out, -in, 0.1);
        assertTrue(out > 0.1 && out < RippleTuning.SWAY_MOST, "out " + out);
        final double lifted = high;
        final double moved = out;
        final double large = follow(1.5, 330.0);
        assertTrue(large > small);
        assertTrue(high > 1.5 * lifted, "high " + high);
        assertTrue(out > moved && out <= RippleTuning.SWAY_MOST, "out " + out);
    }

    /**
     * Test that a wave does nothing to the water where it comes broken: its foam has its own rules.
     */
    @Test
    void testBroken()
    {
        final double depth = 1.2;
        follow(1.5, BEACH.breakLine(X, depth, 0.0));
        assertEquals(0.0, high, 1.0E-9);
        assertEquals(0.0, low, 1.0E-9);
        assertEquals(0.0, in, 1.0E-9);
    }

    /**
     * Test that the water at rest is at its place.
     */
    @Test
    void testRest()
    {
        final Ripple ripple = new Ripple();
        ripple.rest();
        assertEquals(0.0, ripple.getLift());
        assertEquals(0.0, ripple.getSway());
    }
}
