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
package com.b3dgs.swellwindow.career;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.GearTuning;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.WaveMath;

/**
 * Test {@link CareerStart}.
 */
final class CareerStartTest
{
    /** Games looked at. */
    private static final int GAMES = 200;

    /**
     * Check the slots of a day.
     * 
     * @param day The day.
     * @param min The lowest breaking height, in meters.
     * @param max The highest breaking height, in meters.
     * @param pips The least rating.
     */
    private static void assertKind(CareerDay day, double min, double max, int pips)
    {
        assertEquals(Availability.FREE, day.availability());
        for (final CareerSlot slot : day.slots())
        {
            final Swell swell = slot.forecast().swell();
            final double height = WaveMath.breakingHeight(swell.height(), swell.period());
            assertTrue(height >= min && height <= max, "height " + height);
            assertTrue(slot.forecast().getPips() >= pips);
        }
    }

    /**
     * Test that the seed of the measures keeps its year and its first day, and that a seed always gives the same start.
     */
    @Test
    void testSame()
    {
        assertEquals(new CareerStart(Tuning.CAREER_SEED, Tuning.CAREER_START_DAY),
                     CareerStart.find(Tuning.CAREER_SEED));
        assertEquals(CareerStart.find(-5L), CareerStart.find(-5L));
        assertNotEquals(CareerStart.getNext(1L), CareerStart.getNext(2L));
    }

    /**
     * Test that games have years of their own, and that each starts on a free week end of the spring, with waves for a
     * beginner, a good rating in every slot and a suit for the water.
     */
    @Test
    void testKind()
    {
        final Set<Long> years = new HashSet<>();
        final Set<Integer> days = new HashSet<>();
        for (long seed = 0L; seed < GAMES; seed++)
        {
            final CareerStart start = CareerStart.find(seed);
            years.add(Long.valueOf(start.seed()));
            days.add(Integer.valueOf(start.day()));
            final Career career = new Career(start.seed(), start.day());
            assertEquals(Tuning.AGENDA_WORK_DAYS + 1, Agenda.weekday(start.day()));
            assertKind(career.calendar().get(0),
                       CareerTuning.START_HEIGHT_MIN,
                       CareerTuning.START_HEIGHT_MAX,
                       CareerTuning.START_PIPS);
            assertEquals(Availability.FREE, career.availability(start.day() + 1));
            assertTrue(GearTuning.GEAR_SUITS.contains(Wetsuit.forWater(career.getWater())));
        }
        assertTrue(years.size() > 9 * GAMES / 10, "years " + years.size());
        assertTrue(days.size() > CareerTuning.START_WEEKS, "days " + days.size());
    }
}
