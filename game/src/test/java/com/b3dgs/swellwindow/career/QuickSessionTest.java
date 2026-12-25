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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.b3dgs.swellwindow.body.Character;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.body.Skill;
import com.b3dgs.swellwindow.body.Skills;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.ride.Manoeuvre;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.Sky;
import com.b3dgs.swellwindow.weather.SkyKind;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Test {@link QuickSession}, {@link QuickSetting} and {@link QuickTuning}.
 */
final class QuickSessionTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-9;
    /** Sessions drawn at random. */
    private static final int DRAWS = 200;

    /** The quick session. */
    private final QuickSession quick = new QuickSession();

    /**
     * Get the conditions of the session set, in the middle of its slot.
     * 
     * @return The conditions.
     */
    private Conditions getConditions()
    {
        final CareerSession session = quick.create(Difficulty.REAL);
        return session.createWeather().at(session.day(), session.slot());
    }

    /**
     * Get the ranks chosen.
     * 
     * @param session The quick session.
     * @return The ranks, by setting.
     */
    private static List<Integer> getRanks(QuickSession session)
    {
        final List<Integer> ranks = new ArrayList<>();
        for (final QuickSetting setting : QuickSetting.values())
        {
            ranks.add(Integer.valueOf(session.getRank(setting)));
        }
        return ranks;
    }

    /**
     * Test that the first choices are the quick session as it always was, exactly, and that its waves are in reach.
     */
    @Test
    void testDefault()
    {
        assertTrue(quick.isNatural());
        for (final Difficulty difficulty : Difficulty.values())
        {
            assertEquals(CareerSession.quick(difficulty), quick.create(difficulty));
        }
        final CareerSession session = quick.create(Difficulty.REAL);
        final Weather seed = new Weather(Tuning.VIEW_SEED);
        final Conditions conditions = seed.at(Tuning.VIEW_DAY, Tuning.VIEW_SLOT);
        assertEquals(conditions, getConditions());
        assertEquals(seed.wind(0.0), session.createWeather().wind(0.0));
        assertEquals(seed.sky(Tuning.VIEW_DAY, Tuning.VIEW_SLOT),
                     session.createWeather().sky(Tuning.VIEW_DAY, Tuning.VIEW_SLOT));
        assertEquals(0.0, session.createWeather().getTideShift());
        assertEquals(session.gear().getSuit().orElseThrow(), quick.getSuit());
        assertEquals(conditions.wind(), quick.getWind());
        assertFalse(quick.isTooBig());
    }

    /**
     * Test that what is not changed stays as it was shown when something else is: the swell, the wind, the sky, the
     * water and the tide of the first slot, in another one.
     */
    @Test
    void testKept()
    {
        final Conditions first = getConditions();
        quick.choose(QuickSetting.SLOT, Slot.EVENING.ordinal());
        assertFalse(quick.isNatural());
        final CareerSession session = quick.create(Difficulty.REAL);
        assertEquals(Slot.EVENING, session.slot());
        final Conditions conditions = getConditions();
        assertEquals(first.primary(), conditions.primary());
        assertEquals(List.of(), conditions.others());
        assertEquals(first.wind(), conditions.wind());
        assertEquals(first.windSea(), conditions.windSea());
        assertEquals(first.water(), conditions.water());
        assertEquals(Sky.CLEAR, session.createWeather().sky(session.day(), session.slot()));
        assertEquals(Tide.hoursSinceHigh(Weather.middle(Tuning.VIEW_DAY, Tuning.VIEW_SLOT)),
                     Tide.hoursSinceHigh(Weather.middle(session.day(), session.slot())
                                         + session.createWeather().getTideShift()),
                     PRECISION);

        quick.reset();
        assertTrue(quick.isNatural());
        assertEquals(first, getConditions());
    }

    /**
     * Test that each value of each setting reaches the conditions, and that it is kept as long as the session lasts.
     */
    @Test
    void testSwellAndWind()
    {
        for (int rank = 0; rank < QuickSetting.SWELL_HEIGHT.getCount(); rank++)
        {
            quick.choose(QuickSetting.SWELL_HEIGHT, rank);
            assertEquals(quick.getValue(QuickSetting.SWELL_HEIGHT, rank), getConditions().primary().height());
            assertFalse(getConditions().isFlat());
        }
        quick.choose(QuickSetting.SWELL_PERIOD, 10);
        assertEquals(16.0, getConditions().primary().period());
        quick.choose(QuickSetting.SWELL_DIRECTION, 0);
        assertEquals(-40.0, getConditions().primary().direction());
        quick.choose(QuickSetting.WIND_SPEED, 5);
        quick.choose(QuickSetting.WIND_DIRECTION, 2);
        assertEquals(15.0, getConditions().wind().speed());
        assertEquals(90.0, getConditions().wind().direction());
        assertEquals(getConditions().wind(), quick.getWind());

        final Weather weather = quick.create(Difficulty.REAL).createWeather();
        final double evening = Calendar.time(Tuning.VIEW_DAY, Slot.EVENING);
        assertEquals(getConditions().wind(), weather.wind(evening));
        assertEquals(getConditions().primary(), weather.at(evening).primary());
        // the beach of the day is made by the past, that nobody chooses
        assertEquals(new Weather(Tuning.VIEW_SEED).power(Tuning.VIEW_DAY - 1), weather.power(Tuning.VIEW_DAY - 1));
    }

    /**
     * Test the board, the water with its suit, and the four tides.
     */
    @Test
    void testGearAndTide()
    {
        quick.choose(QuickSetting.BOARD, Board.LONGBOARD.ordinal());
        assertEquals(Optional.of(Board.LONGBOARD), quick.create(Difficulty.REAL).gear().getBoard());
        for (int rank = 0; rank < QuickSetting.WATER.getCount(); rank++)
        {
            quick.choose(QuickSetting.WATER, rank);
            final CareerSession session = quick.create(Difficulty.REAL);
            assertEquals(quick.getValue(QuickSetting.WATER, rank), session.water());
            assertEquals(session.water(), getConditions().water());
            assertEquals(Wetsuit.forWater(session.water()), session.gear().getSuit().orElseThrow());
        }
        final List<Double> levels = new ArrayList<>();
        for (int rank = 0; rank < QuickSetting.TIDE.getCount(); rank++)
        {
            quick.choose(QuickSetting.TIDE, rank);
            final double shift = quick.create(Difficulty.REAL).createWeather().getTideShift();
            assertTrue(Math.abs(shift) <= Tuning.TIDE_PERIOD_HOURS / 2.0 * Calendar.SECONDS_PER_HOUR);
            levels.add(Double.valueOf(Tide.level(Weather.middle(Tuning.VIEW_DAY, Tuning.VIEW_SLOT) + shift)));
        }
        assertTrue(levels.get(0) > 1.0);
        assertTrue(levels.get(1) < levels.get(0) && levels.get(1) > levels.get(2));
        assertTrue(levels.get(2) < -1.0);
        assertEquals(0.0, levels.get(3), 0.1);
    }

    /**
     * Test that each sky is the one of its name.
     * 
     * @param kind The sky.
     */
    @ParameterizedTest
    @EnumSource
    void testSky(SkyKind kind)
    {
        assertEquals(kind, QuickSession.getSky(kind).kind());
        quick.choose(QuickSetting.SKY, kind.ordinal());
        final CareerSession session = quick.create(Difficulty.REAL);
        assertEquals(kind, session.createWeather().sky(session.day(), session.slot()).kind());
    }

    /**
     * Test the waves out of reach: the biggest swell at low tide in the strongest wind from the sea, and not the first
     * choices.
     */
    @Test
    void testTooBig()
    {
        quick.choose(QuickSetting.SWELL_HEIGHT, QuickSetting.SWELL_HEIGHT.getCount() - 1);
        quick.choose(QuickSetting.SWELL_PERIOD, QuickSetting.SWELL_PERIOD.getCount() - 1);
        quick.choose(QuickSetting.TIDE, 2);
        assertFalse(quick.isTooBig());
        quick.choose(QuickSetting.WIND_DIRECTION, 0);
        quick.choose(QuickSetting.WIND_SPEED, QuickSetting.WIND_SPEED.getCount() - 1);
        assertTrue(quick.isTooBig());
        quick.choose(QuickSetting.SWELL_HEIGHT, 0);
        assertFalse(quick.isTooBig());
    }

    /**
     * Test the levels of the surfer: the one of a new game first, and every manoeuvre within reach at the third one, with
     * every skill at that level.
     */
    @Test
    void testLevel()
    {
        assertEquals(Skills.INITIAL, quick.create(Difficulty.REAL).skills());
        quick.choose(QuickSetting.LEVEL, 2);
        final CareerSession session = quick.create(Difficulty.REAL);
        assertTrue(session.skills().getLevel() >= Manoeuvre.AERIAL.getLevel());
        for (final Skill skill : Skill.values())
        {
            assertEquals(0.5, session.skills().get(skill));
        }
        assertTrue(session.tank() > Skills.INITIAL.getTank());
    }

    /**
     * Test the sessions drawn at random: the same from the same seed, others from another, each choice of each setting
     * met, and the waves always in reach.
     */
    @Test
    void testRandom()
    {
        final QuickSession same = new QuickSession();
        final QuickSession other = new QuickSession();
        other.seed(Tuning.VIEW_SEED + 1L);
        final List<List<Integer>> drawn = new ArrayList<>();
        final List<List<Integer>> others = new ArrayList<>();
        for (int draw = 0; draw < DRAWS; draw++)
        {
            quick.draw();
            same.draw();
            other.draw();
            assertEquals(getRanks(quick), getRanks(same));
            assertFalse(quick.isTooBig());
            drawn.add(getRanks(quick));
            others.add(getRanks(other));
        }
        assertNotEquals(drawn, others);
        for (final QuickSetting setting : QuickSetting.values())
        {
            final long met = drawn.stream().map(ranks -> ranks.get(setting.ordinal())).distinct().count();
            assertEquals(setting.getCount(), met, setting.name());
        }
    }

    /**
     * Test that only the ranks of a setting can be chosen, and that its values grow within the bounds of the rules.
     */
    @Test
    void testRange()
    {
        for (final QuickSetting setting : QuickSetting.values())
        {
            final int count = setting.getCount();
            assertTrue(count > 1);
            assertThrows(IllegalArgumentException.class, () -> quick.choose(setting, count));
            assertThrows(IllegalArgumentException.class, () -> quick.choose(setting, -1));
            for (int rank = 1; rank < count; rank++)
            {
                assertTrue(quick.getValue(setting, rank) > quick.getValue(setting, rank - 1), setting.name());
            }
        }
        final int last = QuickSetting.SWELL_PERIOD.getCount() - 1;
        assertEquals(Tuning.SWELL_PERIOD_MIN, quick.getValue(QuickSetting.SWELL_PERIOD, 0));
        assertEquals(Tuning.SWELL_PERIOD_MAX, quick.getValue(QuickSetting.SWELL_PERIOD, last));
        assertTrue(quick.getValue(QuickSetting.SWELL_HEIGHT, 0) > Tuning.SWELL_FLAT_HEIGHT);
    }
}
