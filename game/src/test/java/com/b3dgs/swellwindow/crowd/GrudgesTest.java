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
package com.b3dgs.swellwindow.crowd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

/**
 * Test {@link Grudges}: what the surfers hold against the player.
 */
final class GrudgesTest
{
    /** The surfers. */
    private final List<Regular> regulars = Regulars.of(5L);

    /**
     * Test that a wave stolen is minded by its surfer only, more by a hot blood, and that more of them lead to a wave
     * spoilt on purpose.
     */
    @Test
    void testRobbed()
    {
        final Regular one = regulars.get(3);
        final Regular other = regulars.get(4);
        final Grudges once = Grudges.NONE.robbed(one);
        assertEquals(0.0, once.get(other));
        assertTrue(once.get(one) > 0.2 && once.get(one) < GrudgeTuning.SPOIL, "once " + once.get(one));
        assertEquals(0.0, once.getSpoilChance(one));
        final Grudges often = once.robbed(one).robbed(one).robbed(one).robbed(one);
        assertEquals(1.0, often.get(one));
        assertEquals(1.0, often.getSpoilChance(one));
        assertEquals(once.get(one) > Grudges.NONE.robbed(other).get(other), one.temper() > other.temper());
    }

    /**
     * Test that a surfer forgives with the days and with the waves left to it, down to nothing.
     */
    @Test
    void testEased()
    {
        final Regular one = regulars.get(3);
        final Grudges held = new Grudges(Map.of(Integer.valueOf(3), Double.valueOf(0.5)));
        assertEquals(0.5 - GrudgeTuning.DAY, held.faded().get(one), 1.0E-9);
        assertEquals(0.5 - GrudgeTuning.GIVEN, held.eased(one, GrudgeTuning.GIVEN).get(one), 1.0E-9);
        assertEquals(Grudges.NONE, held.eased(one, 1.0));
        Grudges left = held;
        for (int day = 0; day < 20; day++)
        {
            left = left.faded();
        }
        assertEquals(Grudges.NONE, left);
        assertEquals(Grudges.NONE, Grudges.NONE.faded());
    }

    /**
     * Test the values refused.
     */
    @Test
    void testInvalid()
    {
        final Map<Integer, Double> nobody = Map.of(Integer.valueOf(CrowdTuning.REGULARS), Double.valueOf(0.5));
        final Map<Integer, Double> large = Map.of(Integer.valueOf(0), Double.valueOf(1.1));
        assertThrows(IllegalArgumentException.class, () -> new Grudges(nobody));
        assertThrows(IllegalArgumentException.class, () -> new Grudges(large));
    }
}
