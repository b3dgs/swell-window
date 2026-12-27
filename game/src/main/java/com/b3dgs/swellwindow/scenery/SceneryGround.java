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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;

import com.b3dgs.swellwindow.beach.Landmark;
import com.b3dgs.swellwindow.common.CoastTuning;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.solid.Solid;
import com.b3dgs.swellwindow.solid.SolidKind;
import com.b3dgs.swellwindow.solid.SolidTuning;
import com.b3dgs.swellwindow.solid.Solids;

/**
 * The room the things of the coast take, in the shape of their pictures: what a surfer goes round. The planks, the
 * steps and the stream are walked over. In the dune, only the trunk of a pine and the posts of a fence stop: one can
 * leave the beach there everywhere.
 */
final class SceneryGround
{
    /** Half of the thickness of the wall, in meters. */
    private static final double WALL = 1.5;
    /** Half of the width of the steps through it, in meters. */
    private static final double STEPS = 6.0;
    /** How round the end of a thing is, in meters. */
    private static final double ROUND = 1.0;
    /** The trunk of a pine. */
    private static final List<Shape> TRUNK = List.of(new Shape(0.0, new Solid.Size(3.0, 3.0, 3.0)));
    /** The rounded corner of the wall at both ends of the sea front: its way from the end, in meters. */
    private static final double CORNER = 6.0;
    /** The angle of that corner, in degrees. */
    private static final double SLANT = 45.0;
    /** The racks of boards. */
    private static final String RACK = "rack";
    /** Half of the width of a hut, in meters. */
    private static final double HUT_HALF = 7.0;
    /** Half of the width of a rack of boards, in meters. */
    private static final double RACK_HALF = 11.5;
    /** Way from the wall to the middle of the huts, in meters. */
    private static final double ROW_OUT = 9.5;
    /** Half of the height of the huts, in meters. */
    private static final double ROW_HALF = 8.0;
    /** Half of the width of a groyne, in meters: some of its rocks go a little farther, some less. */
    private static final double GROYNE = 10.0;
    /** The end of a groyne on the sand, under the middle of its first rock, in meters: one goes round it there. */
    private static final double GROYNE_LOW = 4.0;
    /** The end of a groyne in the sea, over the middle of its last rock, in meters. */
    private static final double GROYNE_HIGH = 6.0;
    /** The radius of the mast of a flag, in meters. */
    private static final double MAST = 1.0;
    /** Half of the way from the post of the lifeguards to the mast of its flag, in meters. */
    private static final double MAST_HALF = 4.0;
    /** Way between two huts under which nobody goes through, in meters. */
    private static final double TIGHT = 7.0;

    /** The shapes of the things, by their names. */
    private static final Map<String, List<Shape>> THINGS =
        Map.ofEntries(Map.entry("post", List.of(new Shape(-1.5, new Solid.Size(10.5, 7.5, ROUND)),
                                          new Shape(8.0, new Solid.Size(3.0, 4.0, ROUND)))),
                      Map.entry("boat", List.of(new Shape(0.0, new Solid.Size(11.0, 3.5, 3.5)))),
                      Map.entry("sign", List.of(new Shape(-1.0, new Solid.Size(6.5, 3.5, ROUND)))),
                      Map.entry("fence", List.of(new Shape(0.0, new Solid.Size(13.5, 1.0, ROUND)))),
                      Map.entry("bunker-1", List.of(new Shape(-1.0, new Solid.Size(12.0, 7.0, 3.0, -17.7)))),
                      Map.entry("bunker-2", List.of(new Shape(0.0, new Solid.Size(9.5, 8.0, 3.0, 29.3)))),
                      Map.entry("bunker-3", List.of(new Shape(0.0, new Solid.Size(12.5, 6.5, 3.0, -6.5)))),
                      Map.entry("pine-1", TRUNK),
                      Map.entry("pine-2", TRUNK),
                      Map.entry("pine-3", TRUNK));
    /** The shapes of what stands on the paving, from the wall. The road is out of reach. */
    private static final Map<SceneryFront, List<Shape>> PAVING =
        Map.of(SceneryFront.KIOSK, List.of(new Shape(-9.0, new Solid.Size(7.0, 5.5, ROUND))),
               SceneryFront.BIKES, List.of(new Shape(-9.5, new Solid.Size(7.5, 4.5, ROUND))),
               SceneryFront.BENCH, List.of(new Shape(-6.5, new Solid.Size(5.0, 1.8, ROUND))),
               SceneryFront.TREE, List.of(new Shape(-8.5, new Solid.Size(4.5, 4.5, 4.5))),
               SceneryFront.LAMP, List.of(new Shape(-5.5, new Solid.Size(ROUND, ROUND, ROUND))));

    /** The rooms. */
    private final List<Solid> solids = new ArrayList<>();
    /** The ways through the wall alongshore, in meters. */
    private final List<Double> doors = new ArrayList<>();

    /**
     * Take the room of the things of a plan.
     * 
     * @param plan The plan.
     */
    private SceneryGround(SceneryPlan plan)
    {
        super();
        layWall(plan.getFront());
        final List<SceneryThing> row = new ArrayList<>();
        final List<SceneryThing> rocks = new ArrayList<>();
        for (final SceneryThing thing : plan.getThings())
        {
            if (thing.name().startsWith("hut-") || RACK.equals(thing.name()))
            {
                row.add(thing);
            }
            else if (thing.isRock())
            {
                rocks.add(thing);
            }
            else
            {
                lay(THINGS.getOrDefault(thing.name(), List.of()), thing.x(), thing.y());
            }
        }
        layRows(row);
        layGroyne(rocks, Landmark.GROYNE_START.getX());
        layGroyne(rocks, Landmark.GROYNE_END.getX());
        for (final double x : SceneryPlan.getFlags())
        {
            // nobody goes between the mast and the post
            lay(x + MAST - MAST_HALF, SceneryPlan.getFlagY(), new Solid.Size(MAST_HALF, MAST, MAST));
        }
    }

    /**
     * Get the room of the things of a coast.
     * 
     * @param plan Where the things are.
     * @return What stands in the way there, the people to come.
     */
    static Solids of(SceneryPlan plan)
    {
        final SceneryGround ground = new SceneryGround(plan);
        return new Solids(ground.solids, ground.doors.stream().mapToDouble(Double::doubleValue).toArray());
    }

    /**
     * Lay a box. One too close to the end of the dune to go behind it goes on to there.
     * 
     * @param x The place alongshore of its middle, in meters.
     * @param y The distance of its middle from the shoreline, in meters.
     * @param size Its size.
     */
    private void lay(double x, double y, Solid.Size size)
    {
        final double low = y - size.halfY();
        final boolean tight = low - 2.0 * SolidTuning.SURFER < Tuning.PLAYER_MARGIN - Tuning.VIEW_LAND;
        final boolean straight = Math.abs(size.angle()) < Double.MIN_NORMAL;
        final double down = tight && straight ? Math.max(0.0, low + Tuning.VIEW_LAND) : 0.0;
        final Solid.Size whole = new Solid.Size(size.halfX(), size.halfY() + down / 2.0, size.border(), size.angle());
        solids.add(Solid.box(SolidKind.THING, x, y - down / 2.0, whole));
    }

    /**
     * Lay what one goes round in a thing.
     * 
     * @param shapes The shapes of the thing.
     * @param x The place alongshore of its middle, in meters.
     * @param y The distance of its middle from the shoreline, in meters.
     */
    private void lay(List<Shape> shapes, double x, double y)
    {
        for (final Shape shape : shapes)
        {
            lay(x, y + shape.up, shape.size);
        }
    }

    /**
     * Lay the huts and the racks of boards: a row of them is one thing, as nobody goes between two of them.
     * 
     * @param row The huts and the racks.
     */
    private void layRows(List<SceneryThing> row)
    {
        row.sort(Comparator.comparingDouble(SceneryThing::x));
        double left = getLeft(row.get(0));
        double right = left;
        for (final SceneryThing thing : row)
        {
            if (getLeft(thing) - right > TIGHT)
            {
                layRow(left, right);
                left = getLeft(thing);
            }
            right = 2.0 * thing.x() - getLeft(thing);
        }
        layRow(left, right);
    }

    /**
     * Get the left of a hut or of a rack.
     * 
     * @param thing The thing.
     * @return The place alongshore, in meters.
     */
    private static double getLeft(SceneryThing thing)
    {
        return thing.x() - (RACK.equals(thing.name()) ? RACK_HALF : HUT_HALF);
    }

    /**
     * Lay a row of huts.
     * 
     * @param left Its left alongshore, in meters.
     * @param right Its right alongshore, in meters.
     */
    private void layRow(double left, double right)
    {
        lay((left + right) / 2.0, CoastTuning.WALL + ROW_OUT, new Solid.Size((right - left) / 2.0, ROW_HALF, ROUND));
    }

    /**
     * Lay a groyne, one long thing along its rocks: one goes round it by the top of the sand or by the sea.
     * 
     * @param rocks The rocks of all the groynes.
     * @param x The place alongshore of the groyne, in meters.
     */
    private void layGroyne(List<SceneryThing> rocks, double x)
    {
        final DoubleSummaryStatistics ends = rocks.stream().mapToDouble(SceneryThing::y).summaryStatistics();
        final double low = ends.getMin() - GROYNE_LOW;
        final double high = ends.getMax() + GROYNE_HIGH;
        solids.add(Solid.box(SolidKind.THING,
                             x,
                             (low + high) / 2.0,
                             new Solid.Size(GROYNE, (high - low) / 2.0, GROYNE - 1.0)));
    }

    /**
     * Lay the wall of the sea front, open at its steps, closed at both ends, and what stands on its paving.
     * 
     * @param front The lengths of the sea front.
     */
    private void layWall(List<SceneryFront> front)
    {
        final double half = SceneryPlan.FRONT / 2.0;
        final double left = SceneryPlan.getFrontX(0) - half;
        final double right = SceneryPlan.getFrontX(front.size() - 1) + half;
        double from = left + CORNER;
        for (int length = 0; length < front.size(); length++)
        {
            final double x = SceneryPlan.getFrontX(length);
            if (front.get(length) == SceneryFront.STEPS)
            {
                layWall(from, x - STEPS);
                from = x + STEPS;
                doors.add(Double.valueOf(x));
            }
            lay(PAVING.getOrDefault(front.get(length), List.of()), x, CoastTuning.WALL);
        }
        layWall(from, right - CORNER);
        layEnd(left, 1.0);
        layEnd(right, -1.0);
    }

    /**
     * Lay a part of the wall.
     * 
     * @param from Its left alongshore, in meters.
     * @param to Its right alongshore, in meters.
     */
    private void layWall(double from, double to)
    {
        solids.add(Solid.box(SolidKind.WALL,
                             (from + to) / 2.0,
                             CoastTuning.WALL - WALL,
                             new Solid.Size((to - from) / 2.0, WALL, ROUND)));
    }

    /**
     * Lay an end of the wall: its corner, then down to the road.
     * 
     * @param end The end alongshore, in meters.
     * @param way The way to the rest of the wall, 1 to the right, -1 to the left.
     */
    private void layEnd(double end, double way)
    {
        solids.add(Solid.box(SolidKind.WALL,
                             end + way * CORNER / 2.0,
                             CoastTuning.WALL - CORNER / 2.0,
                             new Solid.Size(CORNER * Math.sqrt(2.0) / 2.0, WALL, ROUND, way * SLANT)));
        final double low = -Tuning.VIEW_LAND;
        final double high = CoastTuning.WALL - CORNER;
        solids.add(Solid.box(SolidKind.WALL,
                             end + way * WALL,
                             (low + high) / 2.0,
                             new Solid.Size(WALL, (high - low) / 2.0, ROUND)));
    }

    /**
     * A box in a thing.
     * 
     * @param up The way from the middle of the picture to its middle, toward the ocean, in meters.
     * @param size Its size.
     */
    private record Shape(double up, Solid.Size size)
    {
        // Values only.
    }
}
