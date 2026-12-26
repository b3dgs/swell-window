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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.beach.Spot;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Randomness;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.crowd.CrowdTuning;
import com.b3dgs.swellwindow.scenery.SceneryPlan;
import com.b3dgs.swellwindow.scenery.SceneryThing;

/**
 * The bathers of the town: the groups of a day, each at its own place along the beach, the ones close to the lifeguards
 * and to the middle of the town first. The hour tells how many of them are there, always the same ones first.
 */
final class LifeBathers
{
    /** The name of the post of the lifeguards among the things of the coast. */
    private static final String POST = "post";
    /** Most adults, most children in a group. */
    private static final int PAIR = 2;
    /** Chance of a single adult, from 0 to 1. */
    private static final double ALONE = 0.4;
    /** Chance of children, from 0 to 1. */
    private static final double CHILDREN = 0.4;
    /** How much the way to the middle of the town counts in who settles first, beside the luck. */
    private static final double NEAR = 0.8;
    /** Way from the middle of a group of two adults to each towel, in meters. */
    private static final double TOWEL_WAY = 7.0;
    /** Way from the middle of a group of two children to each, in meters. */
    private static final double CHILD_WAY = 6.5;
    /** Way from the middle of a group to its children, toward the ocean, in meters. */
    private static final double CHILD_AHEAD = 13.0;
    /** What a group has beside its towels. */
    private static final List<String> BAGS = List.of("bag", "cooler", "ball");
    /** Way from the post of the lifeguards to its flag, in meters. */
    private static final double FLAG_WAY = 17.0;

    /** The seed of the game. */
    private final long seed;
    /** The animations. */
    private final LifePeopleSheets sheets;
    /** The places of the groups alongshore, each with its lowest one across the shore, in meters. */
    private final List<double[]> places = new ArrayList<>();
    /** The groups of the day. */
    private final List<LifeFamily> families = new ArrayList<>();
    /** The bathers of the day, those there first at first. */
    private final List<LifeBather> bathers = new ArrayList<>();
    /** The water. */
    private final LifeTide tide;
    /** The day of the groups. */
    private int planned = -1;
    /** The stream of the slot. */
    private RandomSource random;

    /**
     * Create without anybody, to give a day.
     * 
     * @param seed The seed of the game.
     * @param sheets The animations.
     * @param shoreline The lines of the shore.
     */
    LifeBathers(long seed, LifePeopleSheets sheets, LifeShoreline shoreline)
    {
        super();
        this.seed = seed;
        this.sheets = sheets;
        final List<SceneryThing> things = new SceneryPlan().getThings();
        tide = new LifeTide(shoreline, findPost(things) + FLAG_WAY);
        for (double way = -LifePeopleTuning.SIDE; way <= LifePeopleTuning.SIDE; way += LifePeopleTuning.GROUP_WAY)
        {
            final double x = Spot.TOWN.getStart() + way;
            if (Math.abs(way) >= LifePeopleTuning.START_ROOM
                && !isNear(things, "planks", x, LifePeopleTuning.PLANKS_ROOM))
            {
                final boolean post = isNear(things, POST, x, LifePeopleTuning.POST_ROOM);
                places.add(new double[] {x, post ? LifePeopleTuning.LOW_POST : LifePeopleTuning.LOW});
            }
        }
    }

    /**
     * Find the post of the lifeguards the closest to the middle of the town.
     * 
     * @param things The things of the coast.
     * @return Its place alongshore, in meters.
     */
    private static double findPost(List<SceneryThing> things)
    {
        return things.stream()
                     .filter(thing -> POST.equals(thing.name()))
                     .mapToDouble(SceneryThing::x)
                     .boxed()
                     .min(Comparator.comparingDouble(x -> Math.abs(x - Spot.TOWN.getStart())))
                     .orElse(Spot.TOWN.getStart());
    }

    /**
     * Check if a thing of the coast is close alongshore.
     * 
     * @param things The things of the coast.
     * @param name The name of the thing.
     * @param x The place alongshore, in meters.
     * @param room The way under which it is close, in meters.
     * @return <code>true</code> if so.
     */
    private static boolean isNear(List<SceneryThing> things, String name, double x, double room)
    {
        return things.stream().anyMatch(thing -> name.equals(thing.name()) && Math.abs(thing.x() - x) < room);
    }

    /**
     * Take a slot, those of its start already there.
     * 
     * @param day The day index, from 0.
     * @param slot The slot.
     * @param count The number of bathers.
     */
    void enter(int day, Slot slot, int count)
    {
        if (day != planned)
        {
            planned = day;
            plan(LifeCrowd.stream(seed, day, 0));
        }
        random = LifeCrowd.stream(seed, day, 1 + slot.ordinal());
        for (final LifeFamily family : families)
        {
            family.enter(tide.getShoreline());
        }
        for (int rank = 0; rank < bathers.size(); rank++)
        {
            final LifeBather bather = bathers.get(rank);
            if (rank < count && bather.getFamily().isOpen())
            {
                bather.enterThere(random, tide);
            }
            else
            {
                bather.enterAway();
            }
        }
    }

    /**
     * Draw the groups of a day and their places.
     * 
     * @param day The stream of the day.
     */
    private void plan(RandomSource day)
    {
        families.clear();
        bathers.clear();
        int left = places.size();
        for (final double[] place : sortPlaces(day))
        {
            // there is a place for all who may come
            final double need = (CrowdTuning.BATHERS - bathers.size()) / (double) left;
            left--;
            final int adults = day.nextDouble() < ALONE && need < PAIR ? 1 : PAIR;
            final int young = day.nextDouble() < CHILDREN ? 1 + day.nextInt(PAIR) : 0;
            final int children = Math.max(young, (int) Math.ceil(need) - PAIR);
            final int lean = day.nextInt(LifePeopleSheets.LEANS);
            final boolean covered = day.nextDouble() < LifePeopleTuning.PARASOL_CHANCE;
            final int parasol = sheets.getParasol(day.nextInt(LifePeopleSheets.PARASOLS));
            final String bag = children > 0 ? "castle" : BAGS.get(day.nextInt(BAGS.size()));
            final LifeFamily family = new LifeFamily(new LifeFamily.Kind(adults,
                                                                         children,
                                                                         lean,
                                                                         covered ? parasol : -1,
                                                                         sheets.getCell(bag)),
                                                     place[0] + 2.0 * Randomness.even(day),
                                                     place[1],
                                                     day.nextDouble());
            families.add(family);
            addPeople(day, family);
        }
    }

    /**
     * Get the places in the order they are taken.
     * 
     * @param day The stream of the day.
     * @return The places.
     */
    private List<double[]> sortPlaces(RandomSource day)
    {
        final List<double[]> drawn = new ArrayList<>();
        for (final double[] place : places)
        {
            final double way = Math.abs(place[0] - Spot.TOWN.getStart()) / LifePeopleTuning.SIDE;
            drawn.add(new double[] {place[0], place[1], day.nextDouble() + NEAR * way});
        }
        drawn.sort(Comparator.comparingDouble(place -> place[2]));
        return drawn;
    }

    /**
     * Add the people of a group, as long as there is a need for more.
     * 
     * @param day The stream of the day.
     * @param family The group.
     */
    private void addPeople(RandomSource day, LifeFamily family)
    {
        final LifeFamily.Kind kind = family.getKind();
        final double start = Spot.TOWN.getStart();
        final double side = Math.signum(family.getX() - start);
        final int look = day.nextInt(LifePeopleSheets.ADULTS);
        final int other = 1 + day.nextInt(LifePeopleSheets.ADULTS - 1);
        for (int adult = 0; adult < kind.adults(); adult++)
        {
            final int paint = day.nextInt(LifePeopleSheets.TOWELS);
            add(new LifeBather(family,
                               new LifeBather.Kind(false,
                                                   spread(adult, kind.adults(), TOWEL_WAY),
                                                   0.0,
                                                   start,
                                                   side,
                                                   sheets.getTowel(paint, kind.lean())),
                               sheets.findAdult((look + adult * other) % LifePeopleSheets.ADULTS, kind.lean())));
        }
        for (int child = 0; child < kind.children(); child++)
        {
            add(new LifeBather(family,
                               new LifeBather.Kind(true,
                                                   spread(child, kind.children(), CHILD_WAY),
                                                   CHILD_AHEAD,
                                                   start,
                                                   side,
                                                   0),
                               sheets.findChild((look + child) % LifePeopleSheets.CHILDREN)));
        }
    }

    /**
     * Add a bather, if there are not enough of them.
     * 
     * @param bather The bather.
     */
    private void add(LifeBather bather)
    {
        if (bathers.size() < CrowdTuning.BATHERS)
        {
            bathers.add(bather);
        }
    }

    /**
     * Get the place of one of two people side by side.
     * 
     * @param rank The rank, 0 or 1.
     * @param count The number of people, 1 or 2.
     * @param way The way from the middle, in meters.
     * @return The way to the right of the middle, in meters.
     */
    private static double spread(int rank, int count, double way)
    {
        return count < PAIR ? 0.0 : Curve.mix(-way, way, rank);
    }

    /**
     * Follow the waves.
     * 
     * @param height The breaking height, in meters.
     */
    void follow(double height)
    {
        tide.follow(height);
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param count The number of bathers of the hour.
     */
    void update(double stepSeconds, int count)
    {
        for (int rank = 0; rank < bathers.size(); rank++)
        {
            bathers.get(rank).update(stepSeconds, rank < count, random, tide);
        }
        for (int rank = 0; rank < families.size(); rank++)
        {
            families.get(rank).update(stepSeconds, tide.getShoreline());
        }
    }

    /**
     * Get the bathers of the day.
     * 
     * @return The bathers, those away included, to read only.
     */
    List<LifeBather> getBathers()
    {
        return bathers;
    }

    /**
     * Get the groups of the day.
     * 
     * @return The groups, to read only.
     */
    List<LifeFamily> getFamilies()
    {
        return families;
    }

    /**
     * Get the water.
     * 
     * @return The water, to read only.
     */
    LifeTide getTide()
    {
        return tide;
    }
}
