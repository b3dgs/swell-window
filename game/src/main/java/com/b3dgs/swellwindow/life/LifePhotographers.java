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
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.beach.Spot;
import com.b3dgs.swellwindow.common.Slot;

/**
 * The photographers of the coast: one, sometimes two, on the sand of each spot whose session is worth pictures, on each
 * side of the place where a session starts.
 */
final class LifePhotographers
{
    /** The spots. */
    private static final Spot[] ALL_SPOTS = Spot.values();

    /** The seed of the game. */
    private final long seed;
    /** The lines of the shore. */
    private final LifeShoreline shoreline;
    /** The photographers of each spot: at the left of its start, then at its right. */
    private final Map<Spot, LifePhotographer[]> spots = new EnumMap<>(Spot.class);
    /** All of them. */
    private final List<LifePhotographer> all = new ArrayList<>();
    /** Those that come if their session is worth it, by rank among all. */
    private final boolean[] willing;
    /** The stream of the slot. */
    private RandomSource random;

    /**
     * Create without anybody, to give a slot.
     * 
     * @param seed The seed of the game.
     * @param sheets The animations.
     * @param shoreline The lines of the shore.
     */
    LifePhotographers(long seed, LifePeopleSheets sheets, LifeShoreline shoreline)
    {
        super();
        this.seed = seed;
        this.shoreline = shoreline;
        for (final Spot spot : Spot.values())
        {
            final LifePhotographer[] both = new LifePhotographer[LifePeopleSheets.PHOTOGRAPHERS];
            for (int look = 0; look < both.length; look++)
            {
                final double x = spot.getStart() + (look == 0 ? -1.0 : 1.0) * LifePeopleTuning.PHOTO_SIDE;
                both[look] = new LifePhotographer(look,
                                                  x,
                                                  spot.isTown() ? spot.getStart() : x,
                                                  sheets.findPhotographer(look));
                all.add(both[look]);
            }
            spots.put(spot, both);
        }
        willing = new boolean[all.size()];
    }

    /**
     * Take a slot, those whose session is worth pictures already at work.
     * 
     * @param day The day index, from 0.
     * @param slot The slot.
     * @param crowd Who comes.
     */
    void enter(int day, Slot slot, LifeCrowd crowd)
    {
        random = LifeCrowd.stream(seed, day, 1 + Slot.values().length + slot.ordinal());
        for (final Spot spot : Spot.values())
        {
            final int first = random.nextInt(LifePeopleSheets.PHOTOGRAPHERS);
            final boolean two = random.nextDouble() < LifePeopleTuning.PHOTO_TWO;
            for (int look = 0; look < LifePeopleSheets.PHOTOGRAPHERS; look++)
            {
                enter(spot, look, two || look == first, crowd);
            }
        }
    }

    /**
     * Take a slot for a photographer.
     * 
     * @param spot The spot.
     * @param look Its look.
     * @param comes If it comes when the session is worth it.
     * @param crowd Who comes.
     */
    private void enter(Spot spot, int look, boolean comes, LifeCrowd crowd)
    {
        willing[spot.ordinal() * LifePeopleSheets.PHOTOGRAPHERS + look] = comes;
        final LifePhotographer photographer = spots.get(spot)[look];
        if (comes && crowd.isShow(spot))
        {
            photographer.enterThere(random, shoreline);
        }
        else
        {
            photographer.enterAway(shoreline);
        }
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param crowd Who comes.
     */
    void update(double stepSeconds, LifeCrowd crowd)
    {
        for (int rank = 0; rank < willing.length; rank++)
        {
            final boolean asked = willing[rank] && crowd.isShow(ALL_SPOTS[rank / LifePeopleSheets.PHOTOGRAPHERS]);
            all.get(rank).update(stepSeconds, asked, random, shoreline);
        }
    }

    /**
     * Get the photographers of all the spots.
     * 
     * @return The photographers, those away included, to read only.
     */
    List<LifePhotographer> getAll()
    {
        return all;
    }

    /**
     * Get the photographers of a spot.
     * 
     * @param spot The spot.
     * @return Those at the left of its start, then at its right, those away included, to read only.
     */
    LifePhotographer[] getSpot(Spot spot)
    {
        return spots.get(spot);
    }
}
