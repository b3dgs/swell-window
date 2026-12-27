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
package com.b3dgs.swellwindow.scenery;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Landmark;
import com.b3dgs.swellwindow.beach.Spot;
import com.b3dgs.swellwindow.common.CoastTuning;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.solid.Solid;
import com.b3dgs.swellwindow.solid.SolidKind;
import com.b3dgs.swellwindow.solid.SolidTuning;
import com.b3dgs.swellwindow.solid.SolidWalk;
import com.b3dgs.swellwindow.solid.Solids;
import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * Test {@link SceneryGround}: what stands on the coast stops a surfer, and leaves it a way to everywhere.
 */
final class SceneryGroundTest
{
    /** The walk of a step, in meters. */
    private static final double WALK = Tuning.PLAYER_WALK_SPEED / Game.RATE;
    /** Things that one walks over. */
    private static final Set<String> FLAT = Set.of("planks", "stairs");
    /** The lowest place, in meters. */
    private static final double LOWEST = Surfer.limitAcross(Double.NEGATIVE_INFINITY);
    /** Distance from there on the dune, in meters. */
    private static final double DUNE = 10.0;
    /** The length of the coast, in meters. */
    private static final double LENGTH = Tuning.BEACH_UNITS * Tuning.BEACH_UNIT_WIDTH;

    /** The plan. */
    private final SceneryPlan plan = new SceneryPlan();
    /** The solids. */
    private final Solids solids = SceneryGround.of(plan);
    /** The room of who walks. */
    private final Solid self = Solid.disc(SolidKind.PERSON, 0.0, 0.0, SolidTuning.SURFER);
    /** The way. */
    private final SolidWalk walk = new SolidWalk(SolidTuning.SURFER);
    /** The place alongshore, in meters. */
    private double x;
    /** The distance from the shoreline, in meters. */
    private double y;

    /**
     * Walk for a step, in the limits of the coast.
     * 
     * @param along The part of the speed alongshore.
     * @param out The part of the speed toward the ocean.
     */
    private void step(double along, double out)
    {
        walk.go(1.0 / Game.RATE,
                solids,
                self,
                new SolidWalk.Move(x, y, x + along * WALK, Surfer.limitAcross(y + out * WALK)));
        x = Math.min(LENGTH - Tuning.PLAYER_MARGIN, Math.max(Tuning.PLAYER_MARGIN, walk.getX()));
        y = Surfer.limitAcross(walk.getY());
    }

    /**
     * Start at a free place.
     * 
     * @param startX The place alongshore, in meters.
     * @param startY The distance from the shoreline, in meters.
     */
    private void start(double startX, double startY)
    {
        walk.start(solids, startX, startY);
        x = walk.getX();
        y = walk.getY();
    }

    /**
     * Get the way to the closest thing.
     * 
     * @return The way, in meters, under 0 in a thing.
     */
    private double getGap()
    {
        return solids.getThings(x).stream().mapToDouble(solid -> solid.getGap(x, y)).min().orElse(Tuning.VIEW_LAND);
    }

    /**
     * Check that a session starts where asked at a place alongshore, whatever the tide.
     * 
     * @param along The place alongshore, in meters.
     */
    private void checkStart(double along)
    {
        for (double startY = CoastTuning.WALL + 20.0; startY < 80.0; startY += 1.0)
        {
            start(along, startY);
            assertEquals(along, x);
            assertEquals(startY, y);
        }
    }

    /**
     * Test that every thing takes the middle of its picture, but those one walks over.
     */
    @Test
    void testThings()
    {
        for (final SceneryThing thing : plan.getThings())
        {
            x = thing.x();
            y = thing.y();
            assertEquals(!FLAT.contains(thing.name()), getGap() < 0.0, thing.toString());
        }
        for (final double flag : SceneryPlan.getFlags())
        {
            x = flag;
            y = SceneryPlan.getFlagY();
            assertTrue(getGap() < 0.0);
        }
    }

    /**
     * Test that the place where a session starts is free at every tide, and that the steps are the way through the
     * wall from there.
     */
    @Test
    void testStart()
    {
        final double middle = Spot.TOWN.getStart();
        for (final Spot spot : Spot.values())
        {
            checkStart(spot.getStart());
        }
        start(middle, -40.0);
        for (int step = 0; step < 2 * Game.RATE; step++)
        {
            step(0.0, -1.0);
        }
        assertEquals(middle, x);
        assertEquals(LOWEST, y);
        assertFalse(walk.isStoppedBy(SolidKind.WALL));
        assertEquals(middle, solids.getDoor(middle + 50.0));
        assertNotEquals(middle, solids.getDoor(middle + 200.0));
        assertEquals(Spot.DUNES.getStart(), solids.getDoor(Spot.DUNES.getStart()));
    }

    /**
     * Test that who walks to the land from anywhere comes to the dune, or to the wall of the town, that both end a
     * session.
     */
    @Test
    void testLeave()
    {
        for (double startX = Tuning.PLAYER_MARGIN; startX < LENGTH; startX += 6.5)
        {
            start(startX, -30.0);
            int steps = 0;
            while (y > LOWEST + DUNE && !walk.isStoppedBy(SolidKind.WALL))
            {
                step(0.0, -1.0);
                steps++;
                assertTrue(steps < 6 * Game.RATE, "held at " + x + " " + y);
            }
        }
    }

    /**
     * Test that nobody is trapped: after any walk among the things, one comes back to the sea, and is never in one of
     * them.
     */
    @Test
    void testFree()
    {
        final RandomSource random = new RandomSource(1L);
        for (int walker = 0; walker < 400; walker++)
        {
            final boolean town = walker % 2 == 0;
            start(town ? random.nextDouble(Spot.TOWN.getLeft() - 200.0, Spot.TOWN.getRight() + 200.0)
                       : random.nextDouble(0.0, LENGTH),
                  random.nextDouble(-80.0, 40.0));
            for (int turn = 0; turn < 6; turn++)
            {
                final double angle = Math.PI / 4.0 * random.nextInt(8);
                for (int step = 0; step < Game.RATE / 2; step++)
                {
                    step(Math.cos(angle), Math.sin(angle));
                    assertTrue(getGap() > SolidTuning.SURFER - 0.3, "in it at " + x + " " + y);
                }
            }
            // from behind the wall, back by the steps
            final double door = y < CoastTuning.WALL ? solids.getDoor(x) : x;
            for (int step = 0; step < 6 * Game.RATE && Math.abs(door - x) > 1.0; step++)
            {
                step(Math.signum(door - x), 0.0);
            }
            for (int step = 0; step < 6 * Game.RATE; step++)
            {
                step(0.0, 1.0);
            }
            assertTrue(y > 60.0, "held at " + x + " " + y);
        }
    }

    /**
     * Test that a groyne is slid along, on the sand and in the water, and that the dune goes round it.
     */
    @Test
    void testGroyne()
    {
        for (final Landmark mark : List.of(Landmark.GROYNE_START, Landmark.GROYNE_END))
        {
            start(mark.getX() - 13.0, -60.0);
            for (int step = 0; step < Game.RATE; step++)
            {
                step(Math.sqrt(0.5), Math.sqrt(0.5));
                assertEquals(mark.getX() - 13.0, x, 0.01);
            }
            assertTrue(y > -40.0, "held at " + y);
            for (final double from : new double[] {-60.0, 10.0})
            {
                start(mark.getX() - 60.0, from);
                int dune = 0;
                for (int step = 0; step < 6 * Game.RATE; step++)
                {
                    step(1.0, 0.0);
                    dune += y <= LOWEST + DUNE ? 1 : 0;
                }
                assertTrue(x > mark.getX() + 13.0, "not round it: " + x);
                assertEquals(from > 0.0, y > 0.0);
                // not as long on the dune as to leave the beach
                assertTrue(dune < Game.RATE, "on the dune for " + dune);
            }
        }
    }
}
