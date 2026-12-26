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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.beach.Spot;
import com.b3dgs.swellwindow.common.Utility;

/**
 * Test {@link Regulars}: who the surfers of the beach are.
 */
final class RegularsTest
{
    /** The seed. */
    private static final long SEED = 5L;

    /**
     * Test the constructor of what only has functions.
     * 
     * @throws ReflectiveOperationException If error.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        Utility.assertConstructorPrivate(Regulars.class);
        Utility.assertConstructorPrivate(GrudgeTuning.class);
    }

    /**
     * Test that a game always has the same surfers, another game other ones, each with its number and of all skills.
     */
    @Test
    void testSame()
    {
        final List<Regular> all = Regulars.of(SEED);
        assertEquals(all, Regulars.of(SEED));
        assertNotEquals(all, Regulars.of(SEED + 1L));
        assertEquals(CrowdTuning.REGULARS, all.size());
        for (int id = 0; id < all.size(); id++)
        {
            assertEquals(id, all.get(id).id());
        }
        assertTrue(all.stream().anyMatch(regular -> regular.skill() < 0.35));
        assertTrue(all.stream().anyMatch(regular -> regular.skill() > 0.7));
        assertTrue(new HashSet<>(all.stream().map(Regular::board).toList()).size() > 3);
    }

    /**
     * Test the order in which they come: all of them, the same one for the same day, another one the next day, those of
     * the spot more often first.
     */
    @Test
    void testRank()
    {
        final Crowd crowd = new Crowd(Spot.TOWN, 8, 0.6, 0.7, 0);
        final List<Regular> ranked = Regulars.rank(SEED, 12, crowd);
        assertEquals(ranked, Regulars.rank(SEED, 12, crowd));
        assertEquals(new HashSet<>(Regulars.of(SEED)), new HashSet<>(ranked));
        assertNotEquals(ranked, Regulars.rank(SEED, 13, crowd));
        long home = 0L;
        for (int day = 0; day < 50; day++)
        {
            home += Regulars.rank(SEED, day, crowd)
                            .stream()
                            .limit(8L)
                            .filter(regular -> regular.home() == Spot.TOWN)
                            .count();
        }
        assertTrue(home > 200L, "home " + home);
    }
}
