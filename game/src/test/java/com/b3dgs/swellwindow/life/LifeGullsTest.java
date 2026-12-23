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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * Test {@link LifeGulls}, {@link LifeFlock}, {@link LifeGull}, {@link LifeRoute} and {@link LifeBody}.
 */
final class LifeGullsTest
{
    /** Slots looked at to count. */
    private static final int MANY = 1000;
    /** Slots played. */
    private static final int SOME = 30;
    /** Longest flight, in seconds. */
    private static final double FLIGHT = 40.0;

    /** The beach. */
    private final LifeBeach beach = new LifeBeach(Tuning.VIEW_SEED);

    /**
     * Get the closest group of a slot.
     * 
     * @return The group, without gulls in a slot without any.
     */
    private LifeFlock getFlock()
    {
        return beach.getLife().getGulls().getFlock(0);
    }

    /**
     * Get the gulls of the closest group.
     * 
     * @return The gulls.
     */
    private List<LifeGull> getGulls()
    {
        final List<LifeGull> gulls = new ArrayList<>();
        for (int rank = 0; rank < getFlock().getSize(); rank++)
        {
            gulls.add(getFlock().getGull(rank));
        }
        return gulls;
    }

    /**
     * Take the next slot with gulls.
     * 
     * @param rank The rank of the first slot to look at, since day 0.
     * @return The rank of the slot taken.
     */
    private int enterNext(int rank)
    {
        int next = rank;
        beach.enter(next);
        while (getFlock().getSize() == 0)
        {
            next++;
            beach.enter(next);
        }
        return next;
    }

    /**
     * Get the distance from the player to the closest gull of the group.
     * 
     * @param x The place alongshore of the player, in meters.
     * @param y The distance from the shoreline of the player, in meters.
     * @return The distance, in meters.
     */
    private double getClosest(double x, double y)
    {
        return getGulls().stream().mapToDouble(gull -> gull.getBody().getDistance(x, y)).min().orElseThrow();
    }

    /**
     * Get the distance from a gull to the edge of the water.
     * 
     * @param gull The gull.
     * @return The distance, in meters, negative in the water.
     */
    private double getEdge(LifeGull gull)
    {
        return beach.getLife().getShoreline().getWater(gull.getBody().getX()) - gull.getBody().getY();
    }

    /**
     * Put the player on the group until it flies.
     */
    private void scare()
    {
        final LifeBody body = getGulls().get(0).getBody();
        beach.putPlayer(body.getX(), body.getY());
        beach.step();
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
     * Test how many slots have gulls, their numbers, and that no group is close to where a session starts.
     */
    @Test
    void testChance()
    {
        int slots = 0;
        final Set<Integer> sizes = new TreeSet<>();
        for (int rank = 0; rank < MANY; rank++)
        {
            beach.enter(rank);
            if (getFlock().getSize() > 0)
            {
                slots++;
                sizes.add(Integer.valueOf(getFlock().getSize()));
                final double y = beach.getLife().getShoreline().getWater(LifeBeach.getMiddle())
                                 - Tuning.PLAYER_START_SAND;
                assertTrue(getClosest(LifeBeach.getMiddle(), y) > LifeTuning.GULL_FLEE);
            }
        }
        assertEquals(LifeTuning.GULL_CHANCE, slots / (double) MANY, 0.05);
        assertEquals(LifeTuning.GULL_MAX - LifeTuning.GULL_MIN + 1, sizes.size());
        assertTrue(sizes.contains(Integer.valueOf(LifeTuning.GULL_MIN)));
        assertTrue(sizes.contains(Integer.valueOf(LifeTuning.GULL_MAX)));
    }

    /**
     * Test that gulls without anybody stand, walk and peck for minutes, each on its own, following the edge of the
     * water both ways, never in it, and never fly.
     */
    @Test
    void testOnSand()
    {
        int rank = 0;
        for (int slot = 0; slot < SOME / 3; slot++)
        {
            rank = enterNext(rank + 1);
            final Set<LifeMove> moves = EnumSet.noneOf(LifeMove.class);
            boolean apart = false;
            for (int step = 0; step < 180 * Game.RATE; step++)
            {
                beach.step();
                for (final LifeGull gull : getGulls())
                {
                    moves.add(gull.getMove());
                    assertTrue(getEdge(gull) > LifeTuning.GULL_EDGE_MIN - 1.0, "slot " + rank);
                    assertTrue(getEdge(gull) < LifeTuning.GULL_EDGE_MAX + 1.0, "slot " + rank);
                    apart |= gull.getMove() != getGulls().get(0).getMove();
                }
            }
            assertEquals(EnumSet.of(LifeMove.STAND, LifeMove.WALK, LifeMove.PECK), moves);
            assertTrue(apart);
            assertEquals(0, getFlock().getFlights());
        }
    }

    /**
     * Test that a group flies when the player comes within the distance and not before, one gull after another.
     */
    @Test
    void testScared()
    {
        enterNext(0);
        final double y = getGulls().get(0).getBody().getY();
        double x = getGulls().get(0).getBody().getX() + 300.0;
        while (getClosest(x, y) > LifeTuning.GULL_FLEE + 1.0)
        {
            beach.putPlayer(x, y);
            beach.step();
            assertEquals(0, getFlock().getFlights());
            x -= 0.5;
        }
        beach.putPlayer(x - 2.0, y);
        beach.step();
        assertEquals(1, getFlock().getFlights());
        final List<Integer> starts = new ArrayList<>();
        for (int step = 0; step < LifeTuning.GULL_DELAY * Game.RATE + 2; step++)
        {
            final long grounded = getGulls().stream().filter(gull -> gull.getMove().isOnFeet()).count();
            beach.step();
            if (getGulls().stream().filter(gull -> gull.getMove().isOnFeet()).count() < grounded)
            {
                starts.add(Integer.valueOf(step));
            }
        }
        assertTrue(starts.size() > 1);
        assertTrue(getGulls().stream().noneMatch(gull -> gull.getMove().isOnFeet()));
        assertEquals(1, getFlock().getFlights());
    }

    /**
     * Test that a group that flies climbs, its shadow farther and farther, over the sea and away from the player, then
     * lands farther along the shore on the wet sand and lives there, or leaves the beach for good.
     */
    @Test
    void testFlight()
    {
        int rank = 0;
        int landed = 0;
        int gone = 0;
        for (int slot = 0; slot < SOME; slot++)
        {
            rank = enterNext(rank + 1);
            final double from = getGulls().get(0).getBody().getX();
            scare();
            double height = 0.0;
            double sea = 0.0;
            for (int step = 0; step < FLIGHT * Game.RATE; step++)
            {
                beach.step();
                height = Math.max(height, getGulls().get(0).getHeight());
                sea = Math.max(sea, -getEdge(getGulls().get(0)));
            }
            assertTrue(height > 3.0 && height <= LifeTuning.GULL_HIGH, "slot " + rank + " " + height);
            assertTrue(sea > 20.0, "slot " + rank + " " + sea);
            if (getGulls().get(0).isThere())
            {
                landed++;
                assertTrue(getGulls().stream().allMatch(gull -> gull.getMove().isOnFeet()), "slot " + rank);
                assertTrue(getGulls().stream().allMatch(gull -> getEdge(gull) > LifeTuning.GULL_EDGE_MIN - 1.0));
                assertTrue(Math.abs(getGulls().get(0).getBody().getX() - from) > LifeTuning.GULL_AWAY_MIN - 80.0);
            }
            else
            {
                gone++;
                assertTrue(getGulls().stream().noneMatch(LifeGull::isThere), "slot " + rank);
                final int flights = getFlock().getFlights();
                scare();
                assertEquals(flights, getFlock().getFlights());
            }
        }
        assertEquals(SOME, landed + gone);
        assertTrue(landed > gone, landed + " " + gone);
        assertTrue(gone > 2, landed + " " + gone);
    }

    /**
     * Test that a gull takes off, flies, holds its wings and lands in this order, and moves without any jump.
     */
    @Test
    void testMoves()
    {
        int rank = enterNext(0);
        LifeGull gull = getGulls().get(0);
        while (true)
        {
            scare();
            final Set<LifeMove> moves = new LinkedHashSet<>();
            double x = gull.getBody().getX();
            double y = gull.getBody().getY();
            for (int step = 0; step < FLIGHT * Game.RATE; step++)
            {
                beach.step();
                assertTrue(gull.getBody().getDistance(x, y) <= 1.5 * LifeTuning.GULL_SPEED / Game.RATE);
                x = gull.getBody().getX();
                y = gull.getBody().getY();
                if (!gull.getMove().isOnFeet())
                {
                    moves.add(gull.getMove());
                }
            }
            if (gull.isThere())
            {
                assertEquals(List.of(LifeMove.TAKE_OFF, LifeMove.FLY, LifeMove.GLIDE, LifeMove.LAND),
                             List.copyOf(moves));
                return;
            }
            rank = enterNext(rank + 1);
            gull = getGulls().get(0);
        }
    }

    /**
     * Test that the same slot with the same player is the same again, and that a new slot puts back all the gulls.
     */
    @Test
    void testReplay()
    {
        final int rank = enterNext(8);
        final List<List<Object>> first = replay(rank);
        assertEquals(first, replay(rank));
        assertFalse(first.isEmpty());
    }

    /**
     * Play a slot, somebody near the group after some seconds.
     * 
     * @param rank The slot.
     * @return What the gulls do at each step.
     */
    private List<List<Object>> replay(int rank)
    {
        beach.enter(rank);
        final List<List<Object>> steps = new ArrayList<>();
        for (int step = 0; step < 20 * Game.RATE; step++)
        {
            if (step == 5 * Game.RATE)
            {
                scare();
            }
            beach.step();
            for (final LifeGull gull : getGulls())
            {
                steps.add(List.of(gull.getMove(),
                                  Double.valueOf(gull.getBody().getX()),
                                  Double.valueOf(gull.getBody().getY()),
                                  Integer.valueOf(gull.getBody().getCell())));
            }
        }
        return steps;
    }

    /**
     * Test the turns of a body: by the shorter side, and the direction drawn held between two directions.
     */
    @Test
    void testBody()
    {
        final LifeBody body = new LifeBody();
        assertEquals(20.0, LifeBody.angle(350.0, 10.0), 1.0E-9);
        assertEquals(-20.0, LifeBody.angle(10.0, 350.0), 1.0E-9);
        body.face(0.0);
        body.turn(25.0, 90.0);
        assertSame(Facing.RIGHT, body.getFacing());
        body.turn(30.0, 90.0);
        assertSame(Facing.UP_RIGHT, body.getFacing());
        body.turn(20.0, 90.0);
        assertSame(Facing.UP_RIGHT, body.getFacing());
        body.turn(110.0, 10.0);
        assertEquals(30.0, body.getHeading(), 1.0E-9);
        body.place(1.0, 2.0);
        body.moveTo(3.0, 6.0);
        assertEquals(2.0, body.getX(0.5), 1.0E-9);
        assertEquals(5.0, body.getY(0.75), 1.0E-9);
        final LifeBody other = new LifeBody();
        other.place(3.0, 6.0);
        body.leave(other, 1.0);
        assertEquals(2.0, body.getDistance(other.getX(), other.getY()), 1.0E-9);
        body.leave(other, 1.0);
        assertEquals(4.0, body.getDistance(other.getX(), other.getY()), 1.0E-9);
    }
}
