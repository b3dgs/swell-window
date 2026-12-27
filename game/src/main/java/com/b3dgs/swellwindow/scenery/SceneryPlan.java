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
import java.util.List;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.beach.Landmark;
import com.b3dgs.swellwindow.beach.Spot;
import com.b3dgs.swellwindow.common.CoastTuning;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * Where the things of the coast stand: the same in every game, as the town is.
 */
public final class SceneryPlan
{
    /** Width of a length of the sea front, in meters. */
    public static final double FRONT = 32.0 / Tuning.VIEW_SCALE;
    /** Height of the sea front, from the wall to the land limit, in meters. */
    static final double FRONT_TALL = 48.0 / Tuning.VIEW_SCALE;
    /** Lengths of the sea front on each side of the middle of the town. */
    static final int FRONT_SIDE = (int) ((Spot.TOWN.getRight() - Spot.TOWN.getStart() - FRONT / 2.0) / FRONT);

    /** The flags of the bathing, one by lifeguard post. */
    private static final double[] POSTS = {-176.0, 560.0};
    /** Way from a lifeguard post to its flag, in meters. */
    private static final double FLAG_WAY = 17.0;
    /** Distance of the lifeguard posts from the wall, in meters. */
    private static final double POST_OUT = 21.0;
    /** Lengths of the sea front from steps to the next ones. */
    private static final int STEPS_EACH = 15;
    /** The sea front around the middle of the town: what the start of a session shows. */
    private static final List<SceneryFront> MIDDLE = List.of(SceneryFront.LAMP,
                                                             SceneryFront.KIOSK,
                                                             SceneryFront.BENCH,
                                                             SceneryFront.TREE,
                                                             SceneryFront.BIKES,
                                                             SceneryFront.STEPS,
                                                             SceneryFront.BIKES,
                                                             SceneryFront.BENCH,
                                                             SceneryFront.LAMP,
                                                             SceneryFront.TREE,
                                                             SceneryFront.VAN);
    /** What the rest of the sea front is drawn from. */
    private static final List<SceneryFront> OTHERS = List.of(SceneryFront.PLAIN,
                                                             SceneryFront.JOINT,
                                                             SceneryFront.BENCH,
                                                             SceneryFront.TREE,
                                                             SceneryFront.BIKES,
                                                             SceneryFront.CAR,
                                                             SceneryFront.TREE,
                                                             SceneryFront.VAN,
                                                             SceneryFront.KIOSK,
                                                             SceneryFront.BENCH);
    /** Lengths of the sea front from a lamp to the next one. */
    private static final int LAMP_EACH = 5;

    /** Huts in a row. */
    private static final int HUTS = 6;
    /** Kinds of huts, of rocks. */
    private static final int KINDS = 4;
    /** Way from a hut to the next one, in meters. */
    private static final double HUT_WAY = 16.0;
    /** Distance of the huts from the wall, in meters. */
    private static final double HUT_OUT = 8.5;
    /** Middles of the rows of huts, from the middle of the town, in meters. */
    private static final double[] HUT_ROWS = {-800.0, -600.0, -370.0, -100.0, 100.0, 370.0, 640.0, 800.0};
    /** Racks of surfboards: their way from the middle of the town, and their distance from the wall, in meters. */
    private static final double[][] RACKS = {{36.0, 12.0}, {-500.0, 13.0}};
    /** Boats: their way from the middle of the town, and their distance from the wall, in meters. */
    private static final double[][] BOATS = {{178.0, 21.0}, {203.0, 15.0}, {-286.0, 18.0}};
    /** Bunkers: their way from the middle of their landmark, and their distance from the shoreline, in meters. */
    private static final double[][] BUNKERS = {{-24.0, -72.0}, {20.0, -52.0}, {32.0, -84.0}};
    /** Way of the sign of a spot from its middle, in meters. */
    private static final double SIGN_WAY = 24.0;
    /** Distance of the signs of the spots from the shoreline, in meters. */
    private static final double SIGN = -82.0;
    /** Part of the way between two things of the dune that one may be off its place, from 0 to 1. */
    private static final double DUNE_PART = 0.3;
    /** Distance of the stairs from the wall, in meters. */
    private static final double STAIRS_OUT = 1.0;
    /** Distance of the way of planks from the wall, in meters. */
    private static final double PLANKS_OUT = 16.0;

    /** Way from a rock to the next one, in meters. */
    private static final double ROCK_WAY = 9.5;
    /** Way of the rocks on each side of their groyne, in meters. */
    private static final double ROCK_SIDE = 3.4;
    /** Rocks left out of a groyne at the top of the sand, the way between it and the dune. */
    private static final int ROCKS_OUT = 2;
    /** Where the groynes end in the sea, in meters from the shoreline. */
    private static final double GROYNE_END = 45.0;
    /** Mean way from a pine to the next one, in meters. */
    private static final double PINE_WAY = 14.0;
    /** Kinds of pines. */
    private static final int PINES = 3;
    /** Mean way from a fence to the next one, in meters. */
    private static final double FENCE_WAY = 62.0;
    /** Mean distance of what stands in the dune from the shoreline, in meters. */
    private static final double DUNE = -101.0;
    /** How much it changes, in meters. */
    private static final double DUNE_SPREAD = 4.0;
    /** The seed of the drawings. */
    private static final long SEED = 20_261_226L;

    /** The things, the farthest from the land first. */
    private final List<SceneryThing> things = new ArrayList<>();
    /** The lengths of the sea front, from the left. */
    private final List<SceneryFront> lengths = new ArrayList<>();

    /**
     * Lay the coast.
     */
    public SceneryPlan()
    {
        super();
        final RandomSource random = new RandomSource(SEED);
        layFront(random);
        layTown(random);
        layGroyne(random, Landmark.GROYNE_START.getX());
        layGroyne(random, Landmark.GROYNE_END.getX());
        layBunkers();
        layPines(random);
        layFences(random, Spot.STREAM);
        layFences(random, Spot.DUNES);
        layFences(random, Spot.BUNKERS);
        for (final Spot spot : Spot.values())
        {
            if (!spot.isTown())
            {
                things.add(new SceneryThing("sign", spot.getStart() + SIGN_WAY, SIGN));
            }
        }
        things.sort(Comparator.comparingDouble(SceneryThing::y).reversed());
    }

    /**
     * Get the place of a flag of the bathing.
     * 
     * @return The places alongshore, in meters, one by lifeguard post.
     */
    public static double[] getFlags()
    {
        final double[] flags = new double[POSTS.length];
        for (int post = 0; post < flags.length; post++)
        {
            flags[post] = Spot.TOWN.getStart() + POSTS[post] + FLAG_WAY;
        }
        return flags;
    }

    /**
     * Get the distance of the flags of the bathing from the shoreline.
     * 
     * @return The distance, in meters.
     */
    public static double getFlagY()
    {
        return CoastTuning.WALL + POST_OUT;
    }

    /**
     * Get a name of a kind.
     * 
     * @param start The start of the name.
     * @param kind The kind, from 0.
     * @return The name.
     */
    private static String name(String start, int kind)
    {
        return start + (kind + 1);
    }

    /**
     * Draw a number around 0.
     * 
     * @param random The stream.
     * @param most The most, on both sides.
     * @return The number.
     */
    private static double spread(RandomSource random, double most)
    {
        return Curve.mix(-most, most, random.nextDouble());
    }

    /**
     * Lay the sea front, from one end of the town to the other: steps at the middle, where a session starts.
     * 
     * @param random The stream.
     */
    private void layFront(RandomSource random)
    {
        final int side = MIDDLE.size() / 2;
        lengths.add(SceneryFront.LEFT);
        for (int place = 1 - FRONT_SIDE; place < FRONT_SIDE; place++)
        {
            final SceneryFront next;
            if (Math.abs(place) <= side)
            {
                next = MIDDLE.get(place + side);
            }
            else if (place % STEPS_EACH == 0)
            {
                next = SceneryFront.STEPS;
            }
            else if (Math.floorMod(place, LAMP_EACH) == 2)
            {
                next = SceneryFront.LAMP;
            }
            else
            {
                next = drawFront(random, lengths.get(lengths.size() - 1));
            }
            lengths.add(next);
        }
        lengths.add(SceneryFront.RIGHT);
    }

    /**
     * Draw a length of the sea front, never the one of the length before.
     * 
     * @param random The stream.
     * @param before The one before.
     * @return The length.
     */
    private static SceneryFront drawFront(RandomSource random, SceneryFront before)
    {
        final int drawn = random.nextInt(OTHERS.size());
        final SceneryFront next = OTHERS.get(drawn);
        return next == before ? OTHERS.get((drawn + 1) % OTHERS.size()) : next;
    }

    /**
     * Lay what is on the sand in front of the town.
     * 
     * @param random The stream.
     */
    private void layTown(RandomSource random)
    {
        final double middle = Spot.TOWN.getStart();
        for (int length = 0; length < lengths.size(); length++)
        {
            if (lengths.get(length) == SceneryFront.STEPS)
            {
                final double x = getFrontX(length);
                things.add(new SceneryThing("planks", x, CoastTuning.WALL + PLANKS_OUT));
                things.add(new SceneryThing("stairs", x, CoastTuning.WALL + STAIRS_OUT));
            }
        }
        for (final double row : HUT_ROWS)
        {
            layHuts(middle + row, random.nextInt(KINDS));
        }
        for (final double post : POSTS)
        {
            things.add(new SceneryThing("post", middle + post, CoastTuning.WALL + POST_OUT));
        }
        for (final double[] rack : RACKS)
        {
            things.add(new SceneryThing("rack", middle + rack[0], CoastTuning.WALL + rack[1]));
        }
        for (final double[] boat : BOATS)
        {
            things.add(new SceneryThing("boat", middle + boat[0], CoastTuning.WALL + boat[1]));
        }
    }

    /**
     * Lay a row of huts.
     * 
     * @param middle The middle of the row alongshore, in meters.
     * @param first The kind of the first one.
     */
    private void layHuts(double middle, int first)
    {
        for (int hut = 0; hut < HUTS; hut++)
        {
            things.add(new SceneryThing(name("hut-", (first + hut) % KINDS),
                                        middle + (hut - (HUTS - 1) / 2.0) * HUT_WAY,
                                        CoastTuning.WALL + HUT_OUT));
        }
    }

    /**
     * Lay a groyne, from the top of the sand to the sea: one walks between it and the dune or the wall.
     * 
     * @param random The stream.
     * @param x The place alongshore, in meters.
     */
    private void layGroyne(RandomSource random, double x)
    {
        final int rocks = (int) ((GROYNE_END - Tuning.VIEW_DUNE_FOOT) / ROCK_WAY);
        for (int rock = 0; rock < rocks; rock++)
        {
            final double side = rock % 2 == 0 ? -ROCK_SIDE : ROCK_SIDE;
            // drawn for those left out too, so that the rest of the coast stays as it is
            final SceneryThing thing = new SceneryThing(name(SceneryThing.ROCK, random.nextInt(KINDS)),
                                                        x + side + spread(random, 1.0),
                                                        Tuning.VIEW_DUNE_FOOT + rock * ROCK_WAY);
            if (rock >= ROCKS_OUT)
            {
                things.add(thing);
            }
        }
    }

    /**
     * Lay the bunkers that have come down from the dune.
     */
    private void layBunkers()
    {
        final double x = Landmark.BUNKERS.getX();
        for (int bunker = 0; bunker < BUNKERS.length; bunker++)
        {
            things.add(new SceneryThing(name("bunker-", bunker), x + BUNKERS[bunker][0], BUNKERS[bunker][1]));
        }
    }

    /**
     * Lay the pines of their spot.
     * 
     * @param random The stream.
     */
    private void layPines(RandomSource random)
    {
        final double end = Spot.PINES.getRight();
        for (double x = Spot.PINES.getLeft(); x < end; x += PINE_WAY)
        {
            things.add(new SceneryThing(name("pine-", random.nextInt(PINES)),
                                        x + spread(random, PINE_WAY * DUNE_PART),
                                        DUNE + spread(random, DUNE_SPREAD)));
        }
    }

    /**
     * Lay the fences that hold the dune of a spot.
     * 
     * @param random The stream.
     * @param spot The spot.
     */
    private void layFences(RandomSource random, Spot spot)
    {
        for (double x = spot.getLeft() + FENCE_WAY / 2.0; x < spot.getRight(); x += FENCE_WAY)
        {
            things.add(new SceneryThing("fence",
                                        x + spread(random, FENCE_WAY * DUNE_PART),
                                        DUNE + spread(random, DUNE_SPREAD)));
        }
    }

    /**
     * Get the middle of a length of the sea front.
     * 
     * @param length The rank of the length, from the left.
     * @return The place alongshore, in meters.
     */
    static double getFrontX(int length)
    {
        return Spot.TOWN.getStart() + (length - FRONT_SIDE) * FRONT;
    }

    /**
     * Get the lengths of the sea front.
     * 
     * @return The lengths, from the left, to read only.
     */
    List<SceneryFront> getFront()
    {
        return List.copyOf(lengths);
    }

    /**
     * Get what stands on the coast.
     * 
     * @return The things, the farthest from the land first, to read only.
     */
    public List<SceneryThing> getThings()
    {
        return List.copyOf(things);
    }
}
