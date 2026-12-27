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

import java.util.ArrayList;
import java.util.List;

/**
 * All that stands in the way on a coast: the things that never move, found by their place so that a long coast costs
 * nothing more, and the people, written again at each step.
 */
public final class Solids
{
    /** The width of a part of the coast, in meters. */
    private static final double PART = 32.0;
    /** The room around a thing in which it is looked at, in meters: more than anybody takes. */
    private static final double ROOM = 8.0;

    /** The things in each part of the coast. */
    private final List<List<Solid>> parts = new ArrayList<>();
    /** The people of the beach. */
    private final List<Solid> people = new ArrayList<>();
    /** The surfers. */
    private final List<Solid> surfers = new ArrayList<>();
    /** The ways through the wall alongshore, in meters. */
    private final double[] doors;
    /** The start of the wall alongshore, in meters. */
    private double wallStart = Double.POSITIVE_INFINITY;
    /** The end of the wall alongshore, in meters. */
    private double wallEnd = Double.NEGATIVE_INFINITY;

    /**
     * Create without anything in the way.
     */
    public Solids()
    {
        this(List.of(), new double[0]);
    }

    /**
     * Create the things of a coast.
     * 
     * @param things The things.
     * @param doors The ways through the wall alongshore, in meters.
     */
    public Solids(List<Solid> things, double[] doors)
    {
        super();
        this.doors = doors.clone();
        things.forEach(this::lay);
    }

    /**
     * Lay a thing in all the parts it is in.
     * 
     * @param thing The thing.
     */
    private void lay(Solid thing)
    {
        final double reach = thing.getReach();
        final int last = getPart(thing.getX() + reach + ROOM);
        for (int part = getPart(thing.getX() - reach - ROOM); part <= last; part++)
        {
            while (parts.size() <= part)
            {
                parts.add(new ArrayList<>());
            }
            parts.get(part).add(thing);
        }
        if (thing.getKind() == SolidKind.WALL)
        {
            wallStart = Math.min(wallStart, thing.getX() - reach);
            wallEnd = Math.max(wallEnd, thing.getX() + reach);
        }
    }

    /**
     * Get the part of the coast of a place.
     * 
     * @param x The place alongshore, in meters.
     * @return The part, from 0.
     */
    private static int getPart(double x)
    {
        return Math.max(0, (int) (x / PART));
    }

    /**
     * Get the things around a place.
     * 
     * @param x The place alongshore, in meters.
     * @return The things, to read only.
     */
    public List<Solid> getThings(double x)
    {
        final int part = getPart(x);
        return part < parts.size() ? parts.get(part) : List.of();
    }

    /**
     * Get the people of the beach, to write again at each step.
     * 
     * @return The people.
     */
    public List<Solid> getPeople()
    {
        return people;
    }

    /**
     * Get the surfers, the player among them, to write again at each step.
     * 
     * @return The surfers.
     */
    public List<Solid> getSurfers()
    {
        return surfers;
    }

    /**
     * Get the place alongshore where one goes through the wall.
     * 
     * @param x The place alongshore, in meters.
     * @return The closest steps, in meters, the place itself without any wall there.
     */
    public double getDoor(double x)
    {
        double closest = x;
        double way = Double.POSITIVE_INFINITY;
        if (x > wallStart && x < wallEnd)
        {
            for (final double door : doors)
            {
                if (Math.abs(door - x) < way)
                {
                    way = Math.abs(door - x);
                    closest = door;
                }
            }
        }
        return closest;
    }
}
