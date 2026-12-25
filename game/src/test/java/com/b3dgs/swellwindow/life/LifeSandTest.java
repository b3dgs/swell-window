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
package com.b3dgs.swellwindow.life;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.shore.Shore;

/**
 * Test {@link LifeSand}, {@link LifeThing} and {@link LifeShoreline}.
 */
final class LifeSandTest
{
    /** First day looked at. */
    private static final int FIRST = 60;
    /** Day after the last one. */
    private static final int END = 84;

    /** The beach. */
    private final LifeBeach beach = new LifeBeach(Tuning.VIEW_SEED);

    /**
     * Lay the things of a day for a power of the last days.
     * 
     * @param storm The power, from 0 to 1.
     * @return The things.
     */
    private LifeSand lay(double storm)
    {
        return new LifeSand(new RandomSource(5L),
                            beach.getBeach(FIRST),
                            LifeSand.getHighest(beach.getWeather(), FIRST),
                            beach.getLife().getShoreline(),
                            storm);
    }

    /**
     * Count the pieces of the line of seaweed.
     * 
     * @param sand The things.
     * @return The number of pieces, without the gaps.
     */
    private static int countPieces(LifeSand sand)
    {
        int count = 0;
        for (int piece = 0; piece < sand.getPieces(); piece++)
        {
            if (sand.getShape(piece) != LifeSand.NONE)
            {
                count++;
            }
        }
        return count;
    }

    /**
     * Release the images.
     */
    @AfterEach
    void close()
    {
        beach.close();
    }

    /**
     * Test that a day has the same things in all its slots and in any game of the same seed, and others the next day.
     */
    @Test
    void testSeed()
    {
        beach.enter(FIRST, Slot.DAWN);
        final List<LifeThing> things = beach.getLife().getSand().getThings();
        assertTrue(things.size() >= LifeTuning.WEED_CALM);
        beach.enter(FIRST, Slot.EVENING);
        assertEquals(things, beach.getLife().getSand().getThings());
        beach.enter(FIRST + 1, Slot.DAWN);
        assertNotEquals(things, beach.getLife().getSand().getThings());
        try (LifeBeach other = new LifeBeach(Tuning.VIEW_SEED))
        {
            other.enter(FIRST, Slot.MORNING);
            assertEquals(things, other.getLife().getSand().getThings());
        }
        try (LifeBeach other = new LifeBeach(Tuning.VIEW_SEED + 1L))
        {
            other.enter(FIRST, Slot.MORNING);
            assertNotEquals(things, other.getLife().getSand().getThings());
        }
    }

    /**
     * Test that what shows lies on the sand of the tide, between the dune and the water, a clump covered by a tide
     * being there again at another one.
     */
    @Test
    void testOnSand()
    {
        int covered = 0;
        int shown = 0;
        for (int day = FIRST; day < END; day++)
        {
            for (final Slot slot : Slot.values())
            {
                beach.enter(day, slot);
                final LifeShoreline shoreline = beach.getLife().getShoreline();
                for (final LifeThing thing : beach.getLife().getSand().getThings())
                {
                    if (thing.shown(shoreline) > 0.0)
                    {
                        shown++;
                        assertTrue(thing.y() + thing.halfHeight() < shoreline.getWater(thing.x()), thing.toString());
                        assertTrue(thing.y() - thing.halfHeight() >= shoreline.getDune(thing.x()), thing.toString());
                    }
                    else
                    {
                        covered++;
                    }
                }
            }
        }
        assertTrue(shown > covered, shown + " " + covered);
        assertTrue(covered > 0);
    }

    /**
     * Test that the line of seaweed is where the highest tide of the day ran up, within two pixels in each column,
     * without any step, over the water and the dune.
     */
    @Test
    void testLine()
    {
        for (int day = FIRST; day < END; day++)
        {
            beach.enter(day, Slot.DAWN);
            final LifeSand sand = beach.getLife().getSand();
            final Shore high = LifeSand.getHighest(beach.getWeather(), day);
            int last = sand.getRow(0);
            for (int column = 0; column < sand.getPieces() * LifeSand.PIECE; column++)
            {
                final double x = column / (double) Tuning.VIEW_SCALE;
                final double water = beach.getBeach(day).waterline(x, high.highest());
                final double y = sand.getRow(column) / (double) Tuning.VIEW_SCALE - Tuning.VIEW_LAND;
                final double reached = water - LifeTuning.WRACK_PART * high.runUp(beach.getBeach(day), x);
                final double foot = beach.getLife().getShoreline().getFoot(x);
                final double dune = high.lines(beach.getBeach(day), x, foot).dune() + LifeTuning.DUNE_GAP;
                assertEquals(Math.max(reached, dune), y, 1.0, "day " + day + " column " + column);
                assertTrue(Math.abs(sand.getRow(column) - last) <= 1, "day " + day + " column " + column);
                assertTrue(y < water, "day " + day + " column " + column);
                last = sand.getRow(column);
            }
        }
    }

    /**
     * Test that a storm leaves more of all, and that the weather gives storms and calms.
     */
    @Test
    void testStorm()
    {
        beach.enter(FIRST, Slot.DAWN);
        final LifeSand calm = lay(0.0);
        final LifeSand storm = lay(1.0);
        assertTrue(calm.getThings().size() <= LifeTuning.WEED_CALM + LifeTuning.WOOD_CALM);
        assertTrue(storm.getThings().size() > calm.getThings().size() * 3 / 2);
        assertTrue(countPieces(storm) > countPieces(calm) * 3 / 2);
        double least = 1.0;
        double most = 0.0;
        for (int day = 0; day < 120; day++)
        {
            final double power = LifeSand.getStorm(beach.getWeather(), day);
            least = Math.min(least, power);
            most = Math.max(most, power);
        }
        assertEquals(0.0, least);
        assertEquals(1.0, most);
    }

    /**
     * Test that nothing lies on another thing, that the large pieces of wood are rare, and that two of them close to
     * each other are not the same.
     */
    @Test
    void testPieces()
    {
        final int[] sizes = new int[LifeTuning.WOOD_SHARES.size()];
        for (int day = FIRST; day < END; day++)
        {
            beach.enter(day, Slot.DAWN);
            final List<LifeThing> things = beach.getLife().getSand().getThings();
            for (final LifeThing thing : things)
            {
                assertEquals(1L, things.stream().filter(thing::isOver).count(), thing.toString());
                if (!thing.weed())
                {
                    sizes[thing.cell()]++;
                }
            }
            assertTrue(things.stream()
                             .filter(thing -> !thing.weed() && thing.cell() == sizes.length - 1)
                             .count() <= 1L + (long) (LifeBeach.getMiddle() * 2.0 / 300.0));
        }
        assertTrue(sizes[0] > 3 * sizes[sizes.length - 1], sizes[0] + " " + sizes[sizes.length - 1]);
        assertTrue(sizes[sizes.length - 1] > 0);
    }

    /**
     * Test that the line of seaweed shows all its shapes, and never the same one twice side by side.
     */
    @Test
    void testShapes()
    {
        final Set<Integer> shapes = new HashSet<>();
        for (int day = FIRST; day < END; day++)
        {
            beach.enter(day, Slot.DAWN);
            final LifeSand sand = beach.getLife().getSand();
            for (int piece = 0; piece < sand.getPieces(); piece++)
            {
                final int shape = sand.getShape(piece);
                shapes.add(Integer.valueOf(shape));
                assertTrue(shape == LifeSand.NONE || piece == 0 || shape != sand.getShape(piece - 1));
            }
        }
        // six shapes, and the gaps
        assertEquals(7, shapes.size());
    }

    /**
     * Test that nothing lies where a session starts, in the middle of the beach, whatever the storm.
     */
    @Test
    void testStart()
    {
        for (int day = FIRST; day < END; day++)
        {
            beach.enter(day, Slot.DAWN);
            final LifeSand sand = beach.getLife().getSand();
            final double middle = beach.getLife().getShoreline().getLength() / 2.0;
            final double least = LifeTuning.START_CLEAR;
            for (final LifeThing thing : sand.getThings())
            {
                assertTrue(Math.abs(thing.x() - middle) >= least + thing.halfWidth(), thing.toString());
            }
            final int first = (int) ((middle - least) * Tuning.VIEW_SCALE) / LifeSand.PIECE;
            final int last = (int) ((middle + least) * Tuning.VIEW_SCALE) / LifeSand.PIECE;
            for (int piece = first; piece <= last; piece++)
            {
                assertEquals(LifeSand.NONE, sand.getShape(piece));
            }
        }
    }
}
