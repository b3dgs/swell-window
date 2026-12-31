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
package com.b3dgs.swellwindow.solid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.Game;

/**
 * Test {@link SolidWalk}, {@link Solid} and {@link Solids}: one slides along what stands in its way, goes round it, and
 * is never trapped.
 */
final class SolidWalkTest
{
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;
    /** Speed of a walk, in meters per second. */
    private static final double SPEED = 48.0;
    /** Precision of the places, in meters. */
    private static final double PRECISION = 1.0E-6;
    /** Half of a diagonal move. */
    private static final double DIAGONAL = Math.sqrt(0.5);
    /** The room of the walker. */
    private static final double ROOM = SolidTuning.SURFER;

    /** The room of who walks. */
    private final Solid self = Solid.disc(SolidKind.PERSON, 0.0, 0.0, ROOM);
    /** The way. */
    private final SolidWalk walk = new SolidWalk(ROOM);
    /** The place alongshore, in meters. */
    private double x;
    /** The distance from the shoreline, in meters. */
    private double y;

    /**
     * Start at a place.
     * 
     * @param startX The place alongshore, in meters.
     * @param startY The distance from the shoreline, in meters.
     */
    private void start(double startX, double startY)
    {
        x = startX;
        y = startY;
        self.place(x, y);
    }

    /**
     * Walk a way, never in anything.
     * 
     * @param solids What stands there.
     * @param along The part of the speed alongshore.
     * @param out The part of the speed toward the ocean.
     * @param seconds The time, in seconds.
     */
    private void go(Solids solids, double along, double out, double seconds)
    {
        for (int step = 0; step < Math.round(seconds / STEP); step++)
        {
            walk.go(STEP,
                    solids,
                    self,
                    new SolidWalk.Move(x, y, x + along * SPEED * STEP, y + out * SPEED * STEP));
            x = walk.getX();
            y = walk.getY();
            self.place(x, y);
            for (final Solid solid : solids.getThings(x))
            {
                assertTrue(solid.getGap(x, y) >= ROOM - 0.02, "in it at " + x + " " + y);
            }
        }
    }

    /**
     * Create a thing.
     * 
     * @param placeX The place alongshore, in meters.
     * @param placeY The distance from the shoreline, in meters.
     * @param halfX Half of its width, in meters.
     * @param halfY Half of its height, in meters.
     * @return The thing.
     */
    private static Solid thing(double placeX, double placeY, double halfX, double halfY)
    {
        return Solid.box(SolidKind.THING, placeX, placeY, new Solid.Size(halfX, halfY, 1.0));
    }

    /**
     * Test the way to the edge of a turned box and of a disc.
     */
    @Test
    void testGap()
    {
        final Solid box = Solid.box(SolidKind.THING, 100.0, 50.0, new Solid.Size(10.0, 2.0, 1.0, 90.0));
        assertEquals(5.0, box.getGap(100.0, 65.0), PRECISION);
        assertEquals(5.0, box.getGap(107.0, 50.0), PRECISION);
        assertEquals(-2.0, box.getGap(100.0, 50.0), PRECISION);
        assertEquals(2.0, box.getReach(), PRECISION);
        final Solid disc = Solid.disc(SolidKind.PERSON, 100.0, 50.0, 3.0);
        assertEquals(2.0, disc.getGap(103.0, 54.0), PRECISION);
        assertEquals(SolidKind.PERSON, disc.getKind());
    }

    /**
     * Test that a wall is slid along at an angle, at the speed left, and stops who walks straight into it.
     */
    @Test
    void testWall()
    {
        final Solid wall = Solid.box(SolidKind.WALL, 200.0, 0.0, new Solid.Size(150.0, 1.5, 1.0));
        final Solids solids = new Solids(List.of(wall), new double[] {40.0, 360.0});
        start(100.0, 10.0);
        go(solids, DIAGONAL, -DIAGONAL, 2.0);
        assertEquals(100.0 + DIAGONAL * SPEED * 2.0, x, 0.01);
        assertEquals(1.5 + ROOM, y, 0.01);
        assertFalse(walk.isStoppedBy(SolidKind.WALL));

        final double stopped = x;
        go(solids, 0.0, -1.0, 1.0);
        assertEquals(stopped, x, PRECISION);
        assertTrue(walk.isStoppedBy(SolidKind.WALL));
        assertFalse(walk.isStoppedBy(SolidKind.THING));
        go(solids, 0.0, 1.0, STEP);
        assertFalse(walk.isStoppedBy(SolidKind.WALL));

        assertEquals(40.0, solids.getDoor(180.0));
        assertEquals(360.0, solids.getDoor(220.0));
        assertEquals(20.0, solids.getDoor(20.0));
    }

    /**
     * Test that who walks straight into a thing goes round it by its closest side, and on its way behind it.
     */
    @Test
    void testRound()
    {
        final Solids solids = new Solids(List.of(thing(100.0, 0.0, 7.0, 8.0)), new double[0]);
        start(98.0, 30.0);
        double least = x;
        for (int step = 0; step < 2 * Game.RATE; step++)
        {
            go(solids, 0.0, -1.0, STEP);
            least = Math.min(least, x);
        }
        assertEquals(100.0 - 7.0 - ROOM, least, 0.1);
        assertTrue(y < -20.0, "behind " + y);

        // the very middle has a side too
        start(100.0, 30.0);
        go(solids, 0.0, -1.0, 2.0);
        assertNotEquals(100.0, x);
        assertTrue(y < -20.0, "behind " + y);
    }

    /**
     * Test that a corner between two things holds without a shake, and lets go at once.
     */
    @Test
    void testCorner()
    {
        final Solids solids = new Solids(List.of(thing(100.0, 0.0, 30.0, 3.0),
                                                 thing(75.0, 15.0, 3.0, 15.0),
                                                 thing(125.0, 15.0, 3.0, 15.0)),
                                         new double[0]);
        start(95.0, 20.0);
        go(solids, 0.0, -1.0, 4.0);
        final double heldX = x;
        final double heldY = y;
        for (int step = 0; step < Game.RATE; step++)
        {
            go(solids, 0.0, -1.0, STEP);
            assertEquals(heldX, x, 0.01);
            assertEquals(heldY, y, 0.01);
        }
        go(solids, 0.0, 1.0, 1.0);
        assertTrue(y > heldY + SPEED / 2.0, "held at " + y);

        // aslant, the way round is told: it comes out by the side it walks to
        for (final double side : new double[] {-1.0, 1.0})
        {
            start(95.0, 20.0);
            go(solids, side * DIAGONAL, -DIAGONAL, 4.0);
            assertTrue(side * (x - 100.0) > 30.0 + ROOM && y < 0.0, "held at " + x + " " + y);
        }
    }

    /**
     * Test that somebody walked into gives way a little, that who walks goes round it, and that it comes back.
     */
    @Test
    void testPerson()
    {
        final Solid person = Solid.disc(SolidKind.PERSON, 100.0, 0.0, SolidTuning.PERSON);
        final Solids solids = new Solids();
        solids.getPeople().add(person);
        start(100.5, 20.0);
        double most = 0.0;
        for (int step = 0; step < Game.RATE; step++)
        {
            person.update(STEP);
            go(solids, 0.0, -1.0, STEP);
            most = Math.max(most, Math.hypot(person.getX() - 100.0, person.getY()));
            assertTrue(person.getGap(x, y) > ROOM - 0.1, "over it");
        }
        assertTrue(y < -20.0, "behind " + y);
        assertEquals(SolidTuning.GIVE_MOST, most, 0.01);
        assertNotEquals(0.0, person.getGiveX(1.0) + person.getGiveX(0.0));
        for (int step = 0; step < Game.RATE; step++)
        {
            person.update(STEP);
        }
        assertEquals(100.0, person.getX());
        assertEquals(0.0, person.getY());
    }

    /**
     * Test that somebody who walks into one that stays where it is goes round it.
     */
    @Test
    void testStill()
    {
        final Solid person = Solid.disc(SolidKind.PERSON, 0.0, 0.0, SolidTuning.PERSON);
        final Solids solids = new Solids();
        solids.getPeople().add(person);
        start(100.0, 0.0);
        for (int step = 0; step < 4 * Game.RATE; step++)
        {
            person.place(100.1, 22.0 - 11.0 * step * STEP);
            person.update(STEP);
            go(solids, 0.0, 0.0, STEP);
        }
        assertEquals(100.0, x, 0.5);
        assertEquals(0.0, y, 0.5);
        assertEquals(100.1, person.getX(), PRECISION);
    }

    /**
     * Test that somebody a surfer comes over at once, as at the end of a ride, is pushed aside little by little.
     */
    @Test
    void testSudden()
    {
        final Solid person = Solid.disc(SolidKind.PERSON, 100.0, 0.0, SolidTuning.AFLOAT);
        final Solids solids = new Solids();
        solids.getPeople().add(person);
        start(101.0, 1.0);
        double lastX = person.getX();
        double lastY = person.getY();
        for (int step = 0; step < Game.RATE; step++)
        {
            person.update(STEP);
            go(solids, step % 2, 0.0, STEP);
            final double way = Math.hypot(person.getX() - lastX, person.getY() - lastY);
            assertTrue(way <= SolidTuning.OUT_SPEED * STEP + PRECISION, "jumped " + way + " at " + step);
            lastX = person.getX();
            lastY = person.getY();
        }
        assertTrue(person.getGap(x, y) >= ROOM - 0.1, "over it");
    }

    /**
     * Test that one never starts in a thing.
     */
    @Test
    void testStart()
    {
        final Solids solids = new Solids(List.of(thing(100.0, 0.0, 7.0, 8.0), thing(112.0, 0.0, 3.0, 8.0)), new double[0]);
        for (double startX = 85.0; startX < 125.0; startX += 1.7)
        {
            walk.start(solids, startX, 1.0);
            for (final Solid solid : solids.getThings(startX))
            {
                assertTrue(solid.getGap(walk.getX(), walk.getY()) >= ROOM - 0.01, "in it from " + startX);
            }
        }
        walk.start(solids, 60.0, 1.0);
        assertEquals(60.0, walk.getX());
        assertEquals(1.0, walk.getY());
    }

    /**
     * Test that who a wave leads is stopped by a thing, without going round it, and only by things.
     */
    @Test
    void testFollow()
    {
        final Solids solids = new Solids(List.of(thing(100.0, 0.0, 7.0, 8.0)), new double[0]);
        solids.getPeople().add(Solid.disc(SolidKind.PERSON, 101.0, 30.0, SolidTuning.PERSON));
        start(101.0, 40.0);
        for (int step = 0; step < 2 * Game.RATE; step++)
        {
            walk.follow(solids, new SolidWalk.Move(x, y, x, y - SPEED * STEP));
            x = walk.getX();
            y = walk.getY();
        }
        assertEquals(101.0, x, PRECISION);
        assertEquals(8.0 + ROOM, y, PRECISION);
        assertTrue(walk.isTaken(100.0, 2.0));
        assertFalse(walk.isTaken(100.0, 20.0));
    }
}
