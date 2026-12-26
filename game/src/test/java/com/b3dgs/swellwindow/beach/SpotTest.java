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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * Test {@link Spot}, {@link Landmark} and {@link Coast}: the coast and its spots.
 */
final class SpotTest
{
    /** The seed. */
    private static final long SEED = 7L;

    /**
     * Test that the spots and what stands between them cover the coast, without any gap nor any unit in two of them.
     */
    @Test
    void testUnits()
    {
        final int[] uses = new int[Tuning.BEACH_UNITS];
        for (final Spot spot : Spot.values())
        {
            for (int bank = 0; bank < spot.getBanks(); bank++)
            {
                uses[spot.getFirst() + bank]++;
            }
        }
        for (final Landmark landmark : Landmark.values())
        {
            uses[landmark.getUnit()]++;
            assertTrue(Landmark.isAt(landmark.getUnit()));
            assertEquals(Optional.empty(), Spot.at(landmark.getX()));
        }
        assertTrue(Arrays.stream(uses).allMatch(use -> use == 1), Arrays.toString(uses));
    }

    /**
     * Test that the town is alone in the middle of the coast, the best known, and that two to four others are around.
     */
    @Test
    void testTown()
    {
        assertEquals(1L, Arrays.stream(Spot.values()).filter(Spot::isTown).count());
        assertTrue(Spot.values().length >= 3 && Spot.values().length <= 5);
        assertEquals(Tuning.BEACH_UNITS * Tuning.BEACH_UNIT_WIDTH / 2.0, Spot.TOWN.getStart());
        assertEquals(SeaTuning.SEA_START, Spot.TOWN.getStart());
        for (final Spot spot : Spot.values())
        {
            assertEquals("spot." + spot.name().toLowerCase(Locale.ROOT), spot.getKey());
            assertTrue(spot.isTown() || spot.getFame() < Spot.TOWN.getFame());
            assertTrue(spot.isTown() || spot.getBanks() < Spot.TOWN.getBanks());
        }
    }

    /**
     * Test the spot of a place, and the closest one.
     */
    @Test
    void testPlace()
    {
        for (final Spot spot : Spot.values())
        {
            assertEquals(Optional.of(spot), Spot.at(spot.getStart()));
            assertEquals(Optional.of(spot), Spot.at(spot.getLeft()));
            assertSame(spot, Spot.nearest(spot.getStart()));
        }
        assertSame(Spot.STREAM, Spot.nearest(-100.0));
        assertSame(Spot.BUNKERS, Spot.nearest(1.0E6));
        assertSame(Spot.TOWN, Spot.nearest(Landmark.GROYNE_END.getX() - 10.0));
        assertSame(Spot.DUNES, Spot.nearest(Landmark.GROYNE_END.getX() + 10.0));
        assertThrows(IllegalArgumentException.class, () -> Spot.at(Double.NaN));
    }

    /**
     * Test that a unit is drawn once, the banks of the town before all the others, and its turns with it.
     */
    @Test
    void testOrder()
    {
        final int units = Coast.UNITS;
        assertEquals(units, IntStream.range(0, units).map(rank -> Coast.getUnit(units, rank)).distinct().count());
        for (int bank = 0; bank < Spot.TOWN.getBanks(); bank++)
        {
            assertEquals(Spot.TOWN.getFirst() + bank, Coast.getUnit(units, bank));
        }
        final int turns = units * Tuning.SHORE_WANDER_TURNS;
        assertEquals(turns, IntStream.range(0, turns).map(rank -> Coast.getTurn(turns, rank)).distinct().count());
        // a beach that is not the coast has no spot
        assertEquals(3, Coast.getUnit(5, 3));
        assertEquals(3, Coast.getTurn(5 * Tuning.SHORE_WANDER_TURNS, 3));
        assertFalse(Beach.first(SEED, 5, Tuning.BEACH_FACE_SLOPE).isCoast());
    }

    /**
     * Test that the bar in front of each landmark stays straight, day after day, and has no peak, and that the banks of
     * the spots have one.
     */
    @Test
    void testStraight()
    {
        Beach beach = Beach.first(SEED, Tuning.BEACH_UNITS, Tuning.BEACH_FACE_SLOPE);
        for (int day = 0; day < 30; day++)
        {
            for (int unit = 0; unit < Tuning.BEACH_UNITS; unit++)
            {
                final Bank bank = beach.getBanks().get(unit);
                assertEquals(Landmark.isAt(unit), bank.shape() == 0.0);
                assertEquals(!Landmark.isAt(unit), beach.hasPeak(unit));
            }
            beach = beach.next(SEED, day, 2.0 * Tuning.BANK_POWER_CALM);
        }
    }

    /**
     * Test that the wall of the town is in front of the town only, and comes smoothly.
     */
    @Test
    void testWall()
    {
        final Beach beach = Beach.first(SEED, Tuning.BEACH_UNITS, Tuning.BEACH_FACE_SLOPE);
        assertEquals(Spot.TOWN.getStart(), beach.getStart());
        assertEquals(1.0, beach.getTown(Spot.TOWN.getLeft()));
        assertEquals(1.0, beach.getTown(Spot.TOWN.getRight()));
        assertEquals(0.0, beach.getTown(Landmark.GROYNE_START.getX()));
        assertEquals(0.0, beach.getTown(Spot.DUNES.getStart()));
        final double beside = beach.getTown(Spot.TOWN.getRight() + 20.0);
        assertTrue(beside > 0.0 && beside < 1.0);
    }
}
