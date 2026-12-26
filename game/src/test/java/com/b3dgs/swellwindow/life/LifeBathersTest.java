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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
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
import com.b3dgs.swellwindow.crowd.CrowdTuning;
import com.b3dgs.swellwindow.scenery.SceneryPlan;

/**
 * Test {@link LifeBathers}, {@link LifeBather}, {@link LifeFamily} and {@link LifeTide}: how many bathers there are by
 * month and hour, where they may be, and that a day is always the same.
 */
final class LifeBathersTest
{
    /** First day of June. */
    private static final int SUMMER = 150;
    /** First day of September. */
    private static final int AUTUMN = 240;
    /** Day of the summer holidays with a crowd and sand in the afternoon. */
    private static final int CROWD_DAY = 187;
    /** Day with waves over the red flag and many bathers. */
    private static final int RED_DAY = 229;
    /** Day whose high tide is in the evening, with many bathers. */
    private static final int HIGH_DAY = 181;
    /** Half of the length of a towel, in meters. */
    private static final double TOWEL = 7.0;
    /** Way on both sides of the start of a session nobody is in, in meters. */
    private static final double START = 20.0;
    /** The middle of the town, where a session starts. */
    private static final double MIDDLE = Spot.TOWN.getStart();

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
     * Get the bathers of the day.
     * 
     * @return The bathers.
     */
    private List<LifeBather> getAll()
    {
        return beach.getLife().getPeople().getBathers().getBathers();
    }

    /**
     * Get those that are on the beach or in the water.
     * 
     * @return The bathers.
     */
    private List<LifeBather> getThere()
    {
        return getAll().stream().filter(LifeBather::isThere).toList();
    }

    /**
     * Get the edge of the water in front of a bather.
     * 
     * @param bather The bather.
     * @return The way from it to the bather, in meters, under 0 on the sand.
     */
    private double getWay(LifeBather bather)
    {
        final LifeBody body = bather.getBody();
        return body.getY() - beach.getLife().getShoreline().getWater(body.getX());
    }

    /**
     * Count the bathers at the start of a slot over the summer.
     * 
     * @param slot The slot.
     * @return The mean number of them on the beach.
     */
    private double getMean(Slot slot)
    {
        int count = 0;
        for (int day = SUMMER; day < AUTUMN; day++)
        {
            beach.enter(day, slot);
            count += getThere().size();
        }
        return count / (double) (AUTUMN - SUMMER);
    }

    /**
     * Test that nobody bathes out of June, July and August, whatever the slot.
     */
    @Test
    void testSeason()
    {
        for (int day = 0; day < Calendar.DAYS_PER_YEAR; day += 3)
        {
            for (final Slot slot : Slot.values())
            {
                beach.enter(day, slot);
                final boolean summer = day >= SUMMER && day < AUTUMN;
                assertTrue(summer || getThere().isEmpty(), "day " + day);
            }
        }
    }

    /**
     * Test that there are many bathers in the afternoon, fewer in the morning, hardly any at dawn, never more than the
     * rule says and all of them when there is sand.
     */
    @Test
    void testHours()
    {
        final double afternoon = getMean(Slot.AFTERNOON);
        assertTrue(afternoon > 15.0, "afternoon " + afternoon);
        assertTrue(getMean(Slot.MORNING) < afternoon / 3.0);
        assertTrue(getMean(Slot.DAWN) < 1.0);
        for (int day = SUMMER; day < AUTUMN; day++)
        {
            beach.enter(day, Slot.AFTERNOON);
            final int asked = CrowdRule.at(Tuning.VIEW_SEED,
                                           beach.getWeather(),
                                           beach.getBeach(day),
                                           Spot.TOWN,
                                           beach.getTime())
                                       .bathers();
            final boolean sand = getAll().stream().allMatch(bather -> bather.getFamily().isOpen());
            assertTrue(getThere().size() <= asked, "day " + day);
            assertTrue(!sand || getThere().size() == asked, "day " + day);
        }
    }

    /**
     * Test that there is a place for all the bathers the rule may bring, each day.
     */
    @Test
    void testPlan()
    {
        for (int day = SUMMER; day < AUTUMN; day++)
        {
            beach.enter(day, Slot.DAWN);
            assertEquals(CrowdTuning.BATHERS, getAll().size(), "day " + day);
        }
    }

    /**
     * Test that the towels are on the sand of the town out of the water, clear of the start of a session, of the planks
     * and of the post of the lifeguards, and that no group is on another one.
     */
    @Test
    void testTowels()
    {
        int laid = 0;
        for (int day = SUMMER; day < AUTUMN; day++)
        {
            for (final Slot slot : List.of(Slot.MORNING, Slot.AFTERNOON, Slot.EVENING))
            {
                beach.enter(day, slot);
                for (final LifeBather bather : getThere())
                {
                    final double x = bather.getTowelX();
                    final double y = bather.getTowelY();
                    assertTrue(y - TOWEL >= -62.0, "day " + day);
                    assertTrue(beach.getLife().getShoreline().getWater(x) > y + TOWEL, "day " + day);
                    assertTrue(Math.abs(x - MIDDLE) > START + TOWEL);
                    assertClear(x, y);
                    laid++;
                }
                assertApart();
            }
        }
        assertTrue(laid > 2000, "laid " + laid);
    }

    /**
     * Assert that a towel is not on the planks nor on the post of the lifeguards.
     * 
     * @param x Its place alongshore, in meters.
     * @param y Its distance from the shoreline, in meters.
     */
    private static void assertClear(double x, double y)
    {
        for (final var thing : new SceneryPlan().getThings())
        {
            final double way = Math.abs(thing.x() - x);
            assertFalse("planks".equals(thing.name()) && way < 10.0);
            assertFalse("post".equals(thing.name()) && way < 14.0 && y - TOWEL < thing.y() + 12.0);
        }
    }

    /**
     * Assert that two groups are never at the same place.
     */
    private void assertApart()
    {
        final List<LifeFamily> families = beach.getLife().getPeople().getBathers().getFamilies();
        for (final LifeFamily one : families)
        {
            for (final LifeFamily other : families)
            {
                assertTrue(one == other || Math.abs(one.getX() - other.getX()) > 20.0);
            }
        }
    }

    /**
     * Test that the bathers stay close to the edge of the water, on their side of the start of a session, and swim only
     * in front of the lifeguards.
     */
    @Test
    void testWater()
    {
        beach.enter(CROWD_DAY, Slot.AFTERNOON);
        final double flag = beach.getLife().getPeople().getBathers().getTide().getFlag();
        int wet = 0;
        int swims = 0;
        for (int step = 0; step < 180 * Game.RATE; step++)
        {
            beach.step();
            for (final LifeBather bather : getThere())
            {
                final double way = getWay(bather);
                final double x = bather.getBody().getX();
                assertTrue(way < LifePeopleTuning.SWIM_MAX + 3.0, "way " + way);
                assertTrue(Math.abs(x - MIDDLE) > START, "place " + x);
                wet += way > 0.0 ? 1 : 0;
                if (bather.getPose() == LifePose.SWIM)
                {
                    swims++;
                    assertTrue(bather.isSwimmer());
                    assertTrue(Math.abs(x - flag) < LifePeopleTuning.SWIM_SIDE + 40.0);
                }
            }
        }
        final double mean = wet / (180.0 * Game.RATE);
        assertTrue(mean > 3.0 && mean < 20.0, "in the water " + mean);
        assertTrue(swims > 0);
    }

    /**
     * Test that under the red flag nobody goes farther than the edge of the water.
     */
    @Test
    void testRedFlag()
    {
        beach.enter(RED_DAY, Slot.AFTERNOON);
        assertTrue(beach.getShore().breakingHeight() >= LifePeopleTuning.SWIM_HEIGHT);
        assertTrue(getThere().size() > 20);
        for (int step = 0; step < 90 * Game.RATE; step++)
        {
            beach.step();
            for (final LifeBather bather : getThere())
            {
                // on its way back over a bay it may have more water than where it bathes
                final double most = bather.getState() == LifeBatherState.BATHING ? LifePeopleTuning.EDGE_MAX + 6.0
                                                                                 : LifePeopleTuning.SWIM_MAX;
                assertTrue(getWay(bather) < most, "way " + getWay(bather));
            }
        }
    }

    /**
     * Test that no towel is left when the highest tide takes the sand, however many bathers the hour brings.
     */
    @Test
    void testHighTide()
    {
        beach.enter(HIGH_DAY, Slot.EVENING);
        assertTrue(beach.getLife().getPeople().getCrowd().getBathers() > 10);
        assertTrue(getThere().isEmpty());
    }

    /**
     * Test that the bathers go back and forth with the hour: they come in the morning and leave in the evening, on
     * their feet, by the planks.
     */
    @Test
    void testComeAndLeave()
    {
        beach.enter(CROWD_DAY, Slot.MORNING);
        final int morning = getThere().size();
        beach.play(650.0);
        assertTrue(getThere().size() > morning + 3, getThere().size() + " after " + morning);

        beach.enter(CROWD_DAY + 24, Slot.EVENING);
        beach.enter(CROWD_DAY, Slot.EVENING);
        final int evening = getThere().size();
        final Set<LifeBatherState> states = EnumSet.noneOf(LifeBatherState.class);
        for (int step = 0; step < 650 * Game.RATE; step++)
        {
            beach.step();
            for (final LifeBather bather : getAll())
            {
                states.add(bather.getState());
            }
        }
        assertEquals(EnumSet.allOf(LifeBatherState.class), states);
        assertTrue(getThere().size() < evening / 2, getThere().size() + " after " + evening);
    }

    /**
     * Test that the towel of who bathes stays on the sand until it is back.
     */
    @Test
    void testTowelStays()
    {
        beach.enter(CROWD_DAY, Slot.AFTERNOON);
        final Set<LifeBather> bathed = new HashSet<>();
        int back = 0;
        for (int step = 0; step < 90 * Game.RATE; step++)
        {
            beach.step();
            for (final LifeBather bather : getThere())
            {
                if (bather.getState() == LifeBatherState.BATHING && !bather.getKind().child())
                {
                    bathed.add(bather);
                }
                else if (bather.getState() == LifeBatherState.LEAVING)
                {
                    bathed.remove(bather);
                }
                if (bathed.contains(bather))
                {
                    assertEquals(1.0, bather.getTowelShown(), "step " + step);
                    back += bather.getState() == LifeBatherState.RETURNING ? 1 : 0;
                }
            }
        }
        assertTrue(back > 0);
    }

    /**
     * Test that a group goes back before the water, or leaves: no towel is ever in it.
     */
    @Test
    void testRisingTide()
    {
        // from the low water of the afternoon to the high one of the evening
        beach.enter(SUMMER + 1, Slot.MORNING);
        for (int step = 0; step < 700 * Game.RATE; step++)
        {
            beach.step();
            if (step % Game.RATE == 0)
            {
                for (final LifeBather bather : getAll())
                {
                    final double water = beach.getLife().getShoreline().getWater(bather.getTowelX());
                    assertTrue(bather.getTowelShown() < 1.0 || water > bather.getTowelY(), "step " + step);
                }
            }
        }
    }

    /**
     * Get what is seen of the bathers.
     * 
     * @param from The beach.
     * @return Their places and their cells.
     */
    private static List<String> look(LifeBeach from)
    {
        final List<String> seen = new ArrayList<>();
        for (final LifeBather bather : from.getLife().getPeople().getBathers().getBathers())
        {
            final LifeBody body = bather.getBody();
            seen.add(bather.isThere() + " " + body.getX() + ' ' + body.getY() + ' ' + body.getCell());
        }
        return seen;
    }

    /**
     * Test that the same seed gives the same beach on the same day, then the same moves, and other groups the next day.
     */
    @Test
    void testSeed()
    {
        try (LifeBeach other = new LifeBeach(Tuning.VIEW_SEED))
        {
            // whatever was seen before
            other.enter(CROWD_DAY + 3, Slot.AFTERNOON);
            other.play(5.0);
            other.enter(CROWD_DAY, Slot.AFTERNOON);
            beach.enter(CROWD_DAY, Slot.AFTERNOON);
            assertEquals(look(beach), look(other));
            beach.play(30.0);
            other.play(30.0);
            assertEquals(look(beach), look(other));

            final double place = getAll().get(0).getTowelX();
            beach.enter(CROWD_DAY, Slot.MORNING);
            assertEquals(place, getAll().get(0).getTowelX());
            other.enter(CROWD_DAY + 1, Slot.MORNING);
            assertNotEquals(look(beach), look(other));
        }
    }

    /**
     * Test that a crowded beach lives: every pose is seen in a few minutes.
     */
    @Test
    void testPoses()
    {
        beach.enter(CROWD_DAY, Slot.AFTERNOON);
        final Set<LifePose> poses = EnumSet.noneOf(LifePose.class);
        for (int step = 0; step < 120 * Game.RATE; step++)
        {
            beach.step();
            getThere().forEach(bather -> poses.add(bather.getPose()));
        }
        assertEquals(EnumSet.allOf(LifePose.class), poses);
    }

    /**
     * Count the times the gulls have flown away.
     * 
     * @param gulls The gulls.
     * @return The number of times, of all the groups.
     */
    private static int countFlights(LifeGulls gulls)
    {
        int flights = 0;
        for (int rank = 0; rank < gulls.getCount(); rank++)
        {
            flights += gulls.getFlock(rank).getFlights();
        }
        return flights;
    }

    /**
     * Test that no gull stands among the bathers at the start of a slot, and that they scare those they walk to.
     */
    @Test
    void testGulls()
    {
        int flights = 0;
        for (int day = SUMMER; day < AUTUMN; day++)
        {
            beach.enter(day, Slot.AFTERNOON);
            final LifeGulls gulls = beach.getLife().getGulls();
            for (int rank = 0; rank < gulls.getCount(); rank++)
            {
                for (final LifeBather bather : getThere())
                {
                    assertFalse(gulls.getFlock(rank)
                                     .isDisturbed(bather.getBody().getX(),
                                                  bather.getBody().getY(),
                                                  LifePeopleTuning.GULL_ROOM));
                }
            }
            flights -= countFlights(gulls);
            beach.play(20.0);
            flights += countFlights(gulls);
        }
        assertTrue(flights > 0);
    }

    /**
     * Test that the bathers come by the planks of the town, and that the flag they swim at is the one of the scenery.
     */
    @Test
    void testPlanks()
    {
        for (final double side : new double[] {-1.0, 1.0})
        {
            final double x = MIDDLE + side * LifeBather.PLANKS;
            assertTrue(new SceneryPlan().getThings()
                                        .stream()
                                        .anyMatch(thing -> "planks".equals(thing.name())
                                                           && Math.abs(thing.x() - x) < 1.0));
        }
        assertEquals(MIDDLE - 159.0, beach.getLife().getPeople().getBathers().getTide().getFlag());
        assertEquals(CROWD_DAY, Calendar.day(Calendar.time(CROWD_DAY, Slot.AFTERNOON)));
    }
}
