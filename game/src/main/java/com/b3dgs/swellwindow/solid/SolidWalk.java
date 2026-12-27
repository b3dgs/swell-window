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

import java.util.List;

/**
 * The way of a surfer among what stands in its way. It slides along what it touches, and goes round a thing it walks
 * straight into by the closest side, as long as it walks to it. In a corner between two things it tries the other side
 * once, then stays still until it is asked another way.
 */
public final class SolidWalk
{
    /** The most things that push in a step. */
    private static final int PUSHES = 6;
    /** Under it no side is chosen yet: a side is 1 or -1. */
    private static final double HALF = 0.5;
    /** Way under which nothing is touched, in meters: over the rounding. */
    private static final double NOTHING = 1.0E-9;

    /** Half of the room it takes, in meters. */
    private final double radius;
    /** The contact looked at. */
    private final SolidContact look = new SolidContact();
    /** The deepest contact found. */
    private final SolidContact deepest = new SolidContact();
    /** The contact that turns the way. */
    private final SolidContact hit = new SolidContact();
    /** What is touched in the deepest contact, <code>null</code> for nothing. */
    private Solid found;
    /** What it walks into, <code>null</code> for nothing. */
    private Solid touched;
    /** The place alongshore, in meters. */
    private double x;
    /** The distance from the shoreline, in meters. */
    private double y;
    /** The move asked alongshore, in meters for a step. */
    private double wishX;
    /** The move asked across the shore, in meters for a step. */
    private double wishY;
    /** The length of the move asked, in meters for a step. */
    private double wish;
    /** The side by which it goes round: 1 with the thing on its right, -1 on its left, 0 for none yet. */
    private double side;
    /** Time left before the side is forgotten, in seconds. */
    private double kept;
    /** Time it has been stopped, in seconds. */
    private double stopped;
    /** If the other side was tried. */
    private boolean tried;
    /** If it stays still in a corner. */
    private boolean cornered;

    /**
     * Create a way.
     * 
     * @param radius Half of the room it takes, in meters.
     */
    public SolidWalk(double radius)
    {
        super();
        this.radius = radius;
    }

    /**
     * Go for a step: along what it touches, and round it.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param solids What stands in the way.
     * @param self The room it takes itself, that is not in its way.
     * @param move The move.
     */
    public void go(double stepSeconds, Solids solids, Solid self, Move move)
    {
        ask(move);
        final double most = wish + SolidTuning.OUT_SPEED * stepSeconds;
        push(solids, self, most);
        kept = Math.max(0.0, kept - stepSeconds);
        if (touched == null || wish <= 0.0)
        {
            stopped = 0.0;
            cornered = false;
            if (kept <= 0.0)
            {
                side = 0.0;
                tried = false;
            }
        }
        else if (touched.getKind() == SolidKind.THING || touched.getKind() == SolidKind.PERSON)
        {
            round(solids, self, move, most);
            rest(stepSeconds, move);
        }
    }

    /**
     * Go for a step among the things alone, that stop it: a wave leads it, it does not go round them.
     * 
     * @param solids What stands in the way.
     * @param move The move.
     */
    public void follow(Solids solids, Move move)
    {
        ask(move);
        touched = null;
        for (int count = 0; count < PUSHES && find(solids.getThings(x), null); count++)
        {
            touched = found;
            hit.set(deepest);
            x -= deepest.getOutX() * deepest.getGap();
            y -= deepest.getOutY() * deepest.getGap();
        }
    }

    /**
     * Take the move asked. One in another direction forgets the way round.
     * 
     * @param move The move.
     */
    private void ask(Move move)
    {
        final double nextX = move.toX() - move.fromX();
        final double nextY = move.toY() - move.fromY();
        final double next = Math.sqrt(nextX * nextX + nextY * nextY);
        if (nextX * wishX + nextY * wishY < SolidTuning.TURNED * next * wish)
        {
            side = 0.0;
            tried = false;
            cornered = false;
            stopped = 0.0;
        }
        wishX = nextX;
        wishY = nextY;
        wish = next;
        x = move.toX();
        y = move.toY();
    }

    /**
     * Get out of all it is in, the deepest first.
     * 
     * @param solids What stands in the way.
     * @param self The room it takes itself.
     * @param most The farthest it is pushed, in meters.
     */
    private void push(Solids solids, Solid self, double most)
    {
        touched = null;
        double left = most;
        for (int count = 0; count < PUSHES && left > 0.0 && findAny(solids, self); count++)
        {
            if (touched == null)
            {
                touched = found;
                hit.set(deepest);
            }
            final double way = Math.min(left, give());
            left -= way;
            x += deepest.getOutX() * way;
            y += deepest.getOutY() * way;
        }
    }

    /**
     * Have somebody give way: a little for who moves, all round for who stays where it is.
     * 
     * @return The way left to get out of it, in meters.
     */
    private double give()
    {
        final double depth = -deepest.getGap();
        if (found.getKind() == SolidKind.PERSON)
        {
            final double part = wish > 0.0 ? SolidTuning.GIVE * depth : depth;
            found.push(-deepest.getOutX() * part,
                       -deepest.getOutY() * part,
                       wish > 0.0 ? SolidTuning.GIVE_MOST : SolidTuning.GIVE_ROUND);
            found.look(x, y, deepest);
            deepest.set(deepest.getGap() - radius, deepest.getOutX(), deepest.getOutY());
        }
        return Math.max(0.0, -deepest.getGap());
    }

    /**
     * Find the deepest contact with anything.
     * 
     * @param solids What stands in the way.
     * @param self The room it takes itself.
     * @return <code>true</code> if there is one.
     */
    private boolean findAny(Solids solids, Solid self)
    {
        deepest.set(-NOTHING, 0.0, 0.0);
        found = null;
        search(solids.getThings(x), self);
        search(solids.getPeople(), self);
        search(solids.getSurfers(), self);
        return found != null;
    }

    /**
     * Find the deepest contact with one of some solids.
     * 
     * @param all The solids.
     * @param self The room it takes itself, <code>null</code> when it is not among them.
     * @return <code>true</code> if there is one.
     */
    private boolean find(List<Solid> all, Solid self)
    {
        deepest.set(-NOTHING, 0.0, 0.0);
        found = null;
        search(all, self);
        return found != null;
    }

    /**
     * Search a contact deeper than the one found.
     * 
     * @param all The solids.
     * @param self The room it takes itself.
     */
    private void search(List<Solid> all, Solid self)
    {
        // no iterator: it is done for each surfer at each step
        for (int rank = 0; rank < all.size(); rank++)
        {
            final Solid solid = all.get(rank);
            if (solid != self && Math.abs(solid.getX() - x) < radius + solid.getReach())
            {
                solid.look(x, y, look);
                if (look.getGap() - radius < deepest.getGap())
                {
                    deepest.set(look.getGap() - radius, look.getOutX(), look.getOutY());
                    found = solid;
                }
            }
        }
    }

    /**
     * Go round what it walks into, when it hardly goes along it.
     * 
     * @param solids What stands in the way.
     * @param self The room it takes itself.
     * @param move The move.
     * @param most The farthest it is pushed, in meters.
     */
    private void round(Solids solids, Solid self, Move move, double most)
    {
        final double alongX = -hit.getOutY();
        final double alongY = hit.getOutX();
        if (Math.abs(side) < HALF)
        {
            final double slide = wishX * alongX + wishY * alongY;
            final double aside = (move.fromX() - touched.getX()) * alongX + (move.fromY() - touched.getY()) * alongY;
            final double way = Math.abs(slide) > SolidTuning.SIDE * wish ? slide : aside;
            side = way < 0.0 ? -1.0 : 1.0;
        }
        kept = SolidTuning.SIDE_SECONDS;
        final double done = side * ((x - move.fromX()) * alongX + (y - move.fromY()) * alongY);
        final double least = SolidTuning.ROUND * wish;
        if (cornered)
        {
            x = move.fromX();
            y = move.fromY();
        }
        else if (done < least)
        {
            x = move.fromX() + side * least * alongX;
            y = move.fromY() + side * least * alongY;
            final Solid first = touched;
            push(solids, self, most);
            touched = first;
        }
    }

    /**
     * Try the other side once when it is stopped, unless that goes back, then stay still.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param move The move.
     */
    private void rest(double stepSeconds, Move move)
    {
        final double wayX = x - move.fromX();
        final double wayY = y - move.fromY();
        final double least = SolidTuning.STOPPED * wish;
        stopped = wayX * wayX + wayY * wayY < least * least ? stopped + stepSeconds : 0.0;
        if (stopped > SolidTuning.STOPPED_SECONDS && !cornered)
        {
            stopped = 0.0;
            final double slide = side * (wishY * hit.getOutX() - wishX * hit.getOutY());
            cornered = tried || slide > SolidTuning.BACK * wish;
            side = -side;
            tried = true;
        }
    }

    /**
     * Come out of the things at a place where one starts: the closest free place, else one closer to the ocean.
     * 
     * @param solids What stands in the way.
     * @param startX The place alongshore, in meters.
     * @param startY The distance from the shoreline, in meters.
     */
    public void start(Solids solids, double startX, double startY)
    {
        final Move move = new Move(startX, startY, startX, startY);
        double out = 0.0;
        do
        {
            follow(solids, new Move(move.fromX(), move.fromY() + out, move.toX(), move.toY() + out));
            out += radius;
        }
        while (find(solids.getThings(x), null));
    }

    /**
     * Check if it is stopped by something of a kind: it walks into it and does not go along it.
     * 
     * @param kind The kind.
     * @return <code>true</code> if so in the last step.
     */
    public boolean isStoppedBy(SolidKind kind)
    {
        final boolean against = touched != null && touched.getKind() == kind && wish > 0.0;
        final double slide = hit.getOutX() * wishY - hit.getOutY() * wishX;
        return against && Math.abs(slide) < SolidTuning.STOPPED * wish;
    }

    /**
     * Check if a place is in the room of what it touches, so that it cannot come closer to it.
     * 
     * @param placeX The place alongshore, in meters.
     * @param placeY The distance from the shoreline, in meters.
     * @return <code>true</code> if so.
     */
    public boolean isTaken(double placeX, double placeY)
    {
        return touched != null && touched.getGap(placeX, placeY) < radius;
    }

    /**
     * Get the place alongshore after the step.
     * 
     * @return The place, in meters.
     */
    public double getX()
    {
        return x;
    }

    /**
     * Get the distance from the shoreline after the step.
     * 
     * @return The distance, in meters.
     */
    public double getY()
    {
        return y;
    }

    /**
     * A move asked for a step.
     * 
     * @param fromX The place alongshore, in meters.
     * @param fromY The distance from the shoreline, in meters.
     * @param toX The place asked alongshore, in meters.
     * @param toY The distance asked from the shoreline, in meters.
     */
    public record Move(double fromX, double fromY, double toX, double toY)
    {
        // Values only.
    }
}
