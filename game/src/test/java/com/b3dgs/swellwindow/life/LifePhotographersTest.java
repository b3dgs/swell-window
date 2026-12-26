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

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Spot;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.crowd.CrowdRule;

/**
 * Test {@link LifePhotographers}, {@link LifePhotographer} and {@link LifeCrowd}: a photographer is on the sand of a
 * spot when its session is worth pictures, and only then.
 */
final class LifePhotographersTest
{
    /** Day of a good morning at the town. */
    private static final int SHOW_DAY = 110;

    /** Time after which a session may have become worth pictures, in seconds. */
    private static final double LATER = 3600.0;

    /** The beach. */
    private final LifeBeach beach = new LifeBeach(Tuning.VIEW_SEED);

    /**
     * Close the beach.
     */
    @AfterEach
    void close()
    {
        beach.close();
    }

    /**
     * Get the photographers of a spot that are on the beach.
     * 
     * @param spot The spot.
     * @return The photographers.
     */
    private List<LifePhotographer> getThere(Spot spot)
    {
        return Arrays.stream(beach.getLife().getPeople().getPhotographers().getSpot(spot))
                     .filter(photographer -> photographer.getState() != LifePhotographerState.AWAY)
                     .toList();
    }

    /**
     * Check if the session of a spot is worth pictures now.
     * 
     * @param day The day.
     * @param spot The spot.
     * @return <code>true</code> if so.
     */
    private boolean isShow(int day, Spot spot)
    {
        return isShow(day, spot, beach.getTime());
    }

    /**
     * Check if the session of a spot is worth pictures at a time.
     * 
     * @param day The day.
     * @param spot The spot.
     * @param time The time of the day, in seconds.
     * @return <code>true</code> if so.
     */
    private boolean isShow(int day, Spot spot, double time)
    {
        return CrowdRule.at(Tuning.VIEW_SEED, beach.getWeather(), beach.getBeach(day), spot, time).isShow();
    }

    /**
     * Test over a year that a photographer is there when the session is worth it, one or two of them, on the sand
     * beside the start of the spot, and nobody else.
     */
    @Test
    void testShow()
    {
        int shows = 0;
        int two = 0;
        for (int day = 0; day < Calendar.DAYS_PER_YEAR; day++)
        {
            for (final Slot slot : Slot.values())
            {
                beach.enter(day, slot);
                for (final Spot spot : Spot.values())
                {
                    final List<LifePhotographer> there = getThere(spot);
                    assertTrue(there.isEmpty() || isShow(day, spot), spot + " on day " + day);
                    shows += there.isEmpty() ? 0 : 1;
                    two += there.size() > 1 ? 1 : 0;
                    there.forEach(photographer -> assertPlace(photographer, spot));
                }
            }
        }
        assertTrue(shows > 80, "shows " + shows);
        assertEquals(LifePeopleTuning.PHOTO_TWO, two / (double) shows, 0.12);
    }

    /**
     * Assert that a photographer is beside the start of its spot, on the sand.
     * 
     * @param photographer The photographer.
     * @param spot The spot.
     */
    private void assertPlace(LifePhotographer photographer, Spot spot)
    {
        final LifeBody body = photographer.getBody();
        assertEquals(LifePeopleTuning.PHOTO_SIDE, Math.abs(body.getX() - spot.getStart()), 0.001);
        assertTrue(beach.getLife().getShoreline().getWater(body.getX()) - body.getY() >= LifePeopleTuning.PHOTO_NEAR);
        assertTrue(body.getY() > beach.getLife().getShoreline().getDune(body.getX()));
        assertTrue(photographer.getState().isAtWork());
    }

    /**
     * Test that it follows the sea slowly, takes pictures, and looks over its camera now and then, without a move of
     * its feet.
     */
    @Test
    void testWork()
    {
        beach.enter(SHOW_DAY, Slot.MORNING);
        final LifePhotographer photographer = getThere(Spot.TOWN).get(0);
        final double x = photographer.getBody().getX();
        final Set<LifePhotographerState> states = EnumSet.noneOf(LifePhotographerState.class);
        int turn = photographer.getTurn();
        int turns = 0;
        for (int step = 0; step < 120 * Game.RATE; step++)
        {
            beach.getLife().update(LifeBeach.STEP, LifeBeach.getMiddle(), Life.NOBODY, 0.0);
            states.add(photographer.getState());
            assertTrue(Math.abs(photographer.getTurn() - turn) <= 1);
            turns += Math.abs(photographer.getTurn() - turn);
            turn = photographer.getTurn();
        }
        assertEquals(EnumSet.of(LifePhotographerState.AIMING,
                                LifePhotographerState.SHOOTING,
                                LifePhotographerState.JUMPING,
                                LifePhotographerState.LOOKING),
                     states);
        assertTrue(turns > 10, "turns " + turns);
        assertTrue(photographer.getPictures() > 12 && photographer.getPictures() < 90,
                   "pictures " + photographer.getPictures());
        assertEquals(x, photographer.getBody().getX());
    }

    /**
     * Find a slot whose session of the town becomes worth pictures after its start, with sand for a photographer.
     * 
     * @return The day.
     */
    private int findLater()
    {
        for (int day = 0; day < Calendar.DAYS_PER_YEAR; day++)
        {
            final double time = Calendar.time(day, Slot.MORNING);
            if (!isShow(day, Spot.TOWN, time) && isShow(day, Spot.TOWN, time + LATER))
            {
                return day;
            }
        }
        throw new AssertionError("no such day");
    }

    /**
     * Test that a photographer walks to its place when the session becomes worth it, and stays there until the end of
     * the slot.
     */
    @Test
    void testComes()
    {
        final int day = findLater();
        beach.enter(day, Slot.MORNING);
        assertTrue(getThere(Spot.TOWN).isEmpty());
        for (int step = 0; step < LATER * Game.RATE && getThere(Spot.TOWN).isEmpty(); step++)
        {
            beach.step();
        }
        assertEquals(LifePhotographerState.WALKING, getThere(Spot.TOWN).get(0).getState());
        beach.play(30.0);
        getThere(Spot.TOWN).forEach(photographer -> assertPlace(photographer, Spot.TOWN));
        beach.play(300.0);
        assertNotEquals(0, getThere(Spot.TOWN).size());
    }

    /**
     * Test that the water never catches a photographer: it goes back with its camera, or leaves.
     */
    @Test
    void testTide()
    {
        for (int day = 0; day < Calendar.DAYS_PER_YEAR; day += 3)
        {
            beach.enter(day, Slot.AFTERNOON);
            for (int second = 0; second < 600 && !getThere(Spot.TOWN).isEmpty(); second++)
            {
                beach.play(1.0);
                for (final LifePhotographer photographer : getThere(Spot.TOWN))
                {
                    final LifeBody body = photographer.getBody();
                    assertTrue(!photographer.getState().isAtWork()
                               || beach.getLife().getShoreline().getWater(body.getX()) > body.getY() + 4.0,
                               "day " + day);
                }
            }
        }
    }
}
