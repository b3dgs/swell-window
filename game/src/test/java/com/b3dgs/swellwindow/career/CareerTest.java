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
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.body.Character;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Season;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.Gear;
import com.b3dgs.swellwindow.gear.GearTuning;
import com.b3dgs.swellwindow.gear.Wetsuit;
import com.b3dgs.swellwindow.log.LogCount;
import com.b3dgs.swellwindow.log.LogRecord;
import com.b3dgs.swellwindow.log.LogScript;
import com.b3dgs.swellwindow.log.LogTuning;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.weather.Weather;

/**
 * Test {@link Career}, {@link CareerCost} and {@link CareerSession}.
 */
final class CareerTest
{
    /** Seed of the tests. */
    private static final long SEED = 5L;
    /** Precision of the form and of the energy. */
    private static final double PRECISION = 1.0e-9;
    /** A tiring session. */
    private static final CareerCost COST = new CareerCost(720.0, 0.8);

    /**
     * Create a career on the first day of an availability.
     * 
     * @param availability The availability.
     * @return The career.
     */
    private static Career on(Availability availability)
    {
        final Agenda agenda = new Agenda(SEED);
        int day = Tuning.CAREER_START_DAY;
        while (agenda.at(day) != availability)
        {
            day++;
        }
        return new Career(SEED, day);
    }

    /**
     * Play days as a stream of numbers decides.
     * 
     * @param seed The seed of the game.
     * @param choices The seed of the choices.
     * @return What the career shows after each day.
     */
    private static List<Object> play(long seed, long choices)
    {
        final RandomSource random = new RandomSource(choices);
        final Career career = new Career(seed);
        final List<Object> states = new ArrayList<>();
        for (int i = 0; i < Calendar.DAYS_PER_YEAR; i++)
        {
            final Slot slot = Slot.values()[random.nextInt(Slot.values().length)];
            if (random.nextDouble() < 0.1)
            {
                states.add(career.takeLeave());
            }
            if (!career.sessionRefusal(slot).isPresent())
            {
                states.add(career.startSession(slot, Difficulty.REAL));
                career.endSession(new CareerCost(1000.0 * random.nextDouble(), random.nextDouble()),
                                  LogScript.count(600.0));
            }
            states.add(career.getCharacter());
            states.add(career.availability(career.getDay()));
            career.nextDay();
            assertTrue(career.getCharacter().form() >= Tuning.CAREER_FORM_FLOOR);
            assertTrue(career.getCharacter().form() <= 1.0);
        }
        states.add(career.calendar());
        return states;
    }

    /**
     * Test the start of a new game.
     */
    @Test
    void testStart()
    {
        final Career career = new Career(SEED);
        assertEquals(SEED, career.getSeed());
        assertEquals(Tuning.CAREER_START_DAY, career.getDay());
        assertEquals(Season.SPRING, Calendar.season(career.getDay()));
        assertEquals(Availability.FREE, career.availability(career.getDay()));
        assertEquals(Character.initial(), career.getCharacter());
        assertEquals(Gear.initial(career.getWater()), career.getGear());
        assertEquals(GearTuning.GEAR_BOARDS.get(0), career.getGear().getSet().getBoard().orElseThrow());
        assertEquals(new Agenda(SEED).at(career.getDay()), career.availability(career.getDay()));
        assertEquals(new Weather(SEED).at(career.getDay(), Slot.MORNING).water(), career.getWater());
        assertEquals(career.getWater(), career.getWeather().at(career.getDay(), Slot.MORNING).water());
        assertEquals(0.0, career.getTimeOfDay());
        assertFalse(career.isSessionDone());
        assertEquals(Optional.empty(), career.getSession());
        assertThrows(IllegalArgumentException.class, () -> new Career(SEED, -1));
    }

    /**
     * Test that a leave day turns a work day free once, and that the other days refuse it.
     */
    @Test
    void testLeave()
    {
        final Career career = on(Availability.WORK);
        assertEquals(Optional.of(FlowRefusal.WORK_DAY), career.sessionRefusal(Slot.DAWN));
        assertEquals(Optional.empty(), career.takeLeave());
        assertEquals(Availability.LEAVE, career.availability(career.getDay()));
        assertEquals(Tuning.CAREER_LEAVE_START - 1, career.getCharacter().leaveDays());
        assertEquals(Optional.empty(), career.sessionRefusal(Slot.DAWN));
        assertEquals(Optional.of(FlowRefusal.ALREADY_FREE), career.takeLeave());
        assertEquals(Tuning.CAREER_LEAVE_START - 1, career.getCharacter().leaveDays());

        assertEquals(Optional.of(FlowRefusal.ALREADY_FREE), on(Availability.FREE).takeLeave());
        assertEquals(Optional.of(FlowRefusal.BLOCKED_DAY), on(Availability.BLOCKED).takeLeave());

        final int day = career.getDay();
        career.nextDay();
        assertEquals(Availability.LEAVE, career.availability(day));
        assertEquals(Tuning.CAREER_MONEY, career.getCharacter().money());
    }

    /**
     * Test that the stock of leave days runs out, and that a new year renews it.
     */
    @Test
    void testLeaveStock()
    {
        final Career career = new Career(SEED, 0);
        int taken = 0;
        while (career.getCharacter().leaveDays() > 0)
        {
            taken += career.takeLeave().isPresent() ? 0 : 1;
            career.nextDay();
        }
        assertEquals(Tuning.CAREER_LEAVE_START, taken);
        while (career.availability(career.getDay()) != Availability.WORK)
        {
            career.nextDay();
        }
        assertEquals(Optional.of(FlowRefusal.NO_LEAVE_LEFT), career.takeLeave());
        assertEquals(Availability.WORK, career.availability(career.getDay()));

        while (Calendar.year(career.getDay()) == 1)
        {
            assertEquals(0, career.getCharacter().leaveDays());
            career.nextDay();
        }
        assertEquals(Calendar.DAYS_PER_YEAR, career.getDay());
        assertEquals(Tuning.CAREER_LEAVE_YEAR, career.getCharacter().leaveDays());
    }

    /**
     * Test the days that refuse a session.
     */
    @Test
    void testSessionRefused()
    {
        for (final Slot slot : Slot.values())
        {
            assertEquals(Optional.of(FlowRefusal.WORK_DAY), on(Availability.WORK).sessionRefusal(slot));
            assertEquals(Optional.of(FlowRefusal.BLOCKED_DAY), on(Availability.BLOCKED).sessionRefusal(slot));
            assertEquals(Optional.empty(), on(Availability.FREE).sessionRefusal(slot));
        }
        final Career career = on(Availability.WORK);
        assertThrows(IllegalStateException.class, () -> career.startSession(Slot.DAWN, Difficulty.REAL));
        final LogCount count = LogScript.count(600.0);
        assertThrows(IllegalStateException.class, () -> career.endSession(COST, count));
    }

    /**
     * Test that a session takes its slot, once in the day, and that the day cannot pass during it.
     */
    @Test
    void testSessionOnce()
    {
        assertEquals(1, Tuning.CAREER_SESSIONS);
        final Career career = on(Availability.FREE);
        final CareerSession session = career.startSession(Slot.MORNING, Difficulty.REAL);
        assertEquals(Optional.of(session), career.getSession());
        assertEquals(Optional.of(FlowRefusal.SESSION_RUNNING), career.sessionRefusal(Slot.EVENING));
        assertThrows(IllegalStateException.class, career::nextDay);
        assertFalse(career.isSessionDone());

        career.endSession(COST, LogScript.count(600.0));
        assertEquals(Optional.empty(), career.getSession());
        assertTrue(career.isSessionDone());
        assertEquals(Slot.MORNING.getStart() + Slot.MORNING.getDuration(), career.getTimeOfDay());
        assertEquals(Optional.of(FlowRefusal.SESSION_DONE), career.sessionRefusal(Slot.DAWN));
        assertEquals(Optional.of(FlowRefusal.SESSION_DONE), career.sessionRefusal(Slot.MORNING));
        assertEquals(Optional.of(FlowRefusal.SESSION_DONE), career.sessionRefusal(Slot.AFTERNOON));
        assertEquals(Optional.of(FlowRefusal.SESSION_DONE), career.sessionRefusal(Slot.EVENING));

        career.nextDay();
        assertFalse(career.isSessionDone());
        assertEquals(0.0, career.getTimeOfDay());
    }

    /**
     * Test the description of the session, with a form that is not the best.
     */
    @Test
    void testSessionDescription()
    {
        final Career career = on(Availability.FREE);
        career.startSession(Slot.DAWN, Difficulty.REAL);
        career.endSession(COST, LogScript.count(600.0));
        do
        {
            career.nextDay();
            career.takeLeave();
        }
        while (!career.availability(career.getDay()).isOpen());

        career.choose(Wetsuit.SUIT_4_3);
        final CareerSession session = career.startSession(Slot.EVENING, Difficulty.REAL);
        final Character character = career.getCharacter();
        final double water = new Weather(SEED).at(career.getDay(), Slot.EVENING).water();
        assertTrue(character.form() < 1.0);
        assertEquals(SEED, session.seed());
        assertEquals(career.getDay(), session.day());
        assertEquals(Slot.EVENING, session.slot());
        assertEquals(career.getGear().getSet().getBoard().orElseThrow(), session.gear().getBoard().orElseThrow());
        assertEquals(Wetsuit.SUIT_4_3, session.gear().getSuit().orElseThrow());
        assertEquals(character.skills().getTank(), session.tank());
        assertEquals(character.skills().getTank() * character.form(), session.energy(), PRECISION);
        assertEquals(water, session.water());
    }

    /**
     * Test the quick session: that of the first scene, with the gear and the character of a new game.
     */
    @Test
    void testSessionQuick()
    {
        final CareerSession session = CareerSession.quick(Difficulty.ARCADE);
        final Character character = Character.initial();
        final double water = new Weather(Tuning.VIEW_SEED).at(Tuning.VIEW_DAY, Tuning.VIEW_SLOT).water();
        assertEquals(Tuning.VIEW_SEED, session.seed());
        assertEquals(Tuning.VIEW_DAY, session.day());
        assertEquals(Tuning.VIEW_SLOT, session.slot());
        assertEquals(GearTuning.GEAR_BOARDS.get(0), session.gear().getBoard().orElseThrow());
        assertEquals(Gear.initial(water).getSet(), session.gear());
        assertEquals(water, session.water());
        assertEquals(character.skills().getTank() * character.form(), session.energy(), PRECISION);
        assertEquals(session, CareerSession.quick(Difficulty.ARCADE));
    }

    /**
     * Test that the fatigue grows with the energy and the time, and that a cost out of its bounds is refused.
     */
    @Test
    void testCost()
    {
        assertEquals(0.0, new CareerCost(0.0, 0.0).fatigue());
        assertEquals(Tuning.CAREER_FATIGUE_ENERGY, new CareerCost(0.0, 1.0).fatigue(), PRECISION);
        assertEquals(Tuning.CAREER_FATIGUE_MINUTE, new CareerCost(60.0, 0.0).fatigue(), PRECISION);
        assertThrows(IllegalArgumentException.class, () -> new CareerCost(-1.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new CareerCost(0.0, -0.1));
        assertThrows(IllegalArgumentException.class, () -> new CareerCost(0.0, 1.1));
    }

    /**
     * Test that a session lowers the form of the next day only, and that the days of rest bring it back to the best.
     */
    @Test
    void testForm()
    {
        final Career career = on(Availability.FREE);
        career.startSession(Slot.DAWN, Difficulty.REAL);
        career.endSession(COST, LogScript.count(600.0));
        assertEquals(1.0, career.getCharacter().form());
        career.nextDay();
        final double tired = career.getCharacter().form();
        assertEquals(1.0 - COST.fatigue(), tired, PRECISION);
        career.nextDay();
        assertEquals(Math.min(1.0, tired + Tuning.CAREER_REST), career.getCharacter().form(), PRECISION);
        for (double form = tired; form < 1.0; form += Tuning.CAREER_REST)
        {
            career.nextDay();
        }
        assertEquals(1.0, career.getCharacter().form());
    }

    /**
     * Test that only a day at work pays.
     */
    @Test
    void testPay()
    {
        final Career career = new Career(SEED);
        for (int i = 0; i < Calendar.DAYS_PER_YEAR; i++)
        {
            final int money = career.getCharacter().money();
            final int pay = career.availability(career.getDay()) == Availability.WORK ? Tuning.CAREER_PAY : 0;
            career.nextDay();
            assertEquals(money + pay, career.getCharacter().money());
        }
    }

    /**
     * Test the choice of the equipment: among what is owned, and the same day after day until another one, whatever the
     * water.
     */
    @Test
    void testGear()
    {
        final Career career = new Career(SEED);
        career.choose(Wetsuit.SUIT_4_3);
        for (int i = 0; i < Calendar.DAYS_PER_YEAR; i++)
        {
            assertEquals(Wetsuit.SUIT_4_3, career.getGear().getSet().getSuit().orElseThrow());
            career.nextDay();
        }
        career.choose(Board.FUNBOARD);
        assertEquals(Board.FUNBOARD, career.getGear().getSet().getBoard().orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> career.choose(Board.GUN));
        assertEquals(Board.FUNBOARD, career.getGear().getSet().getBoard().orElseThrow());

        final Gear two = Gear.of(List.of(Board.FUNBOARD),
                                 List.of(Wetsuit.SUIT_3_2, Wetsuit.SUIT_4_3),
                                 Wetsuit.WATER_4_3);
        final Career other = new Career(SEED, Tuning.CAREER_START_DAY, two);
        assertEquals(two, other.getGear());
        other.choose(Wetsuit.SUIT_3_2);
        assertEquals(Wetsuit.SUIT_3_2, other.getGear().getSet().getSuit().orElseThrow());
        assertThrows(IllegalArgumentException.class, () -> other.choose(Wetsuit.SUIT_5_4));
        assertEquals(Wetsuit.SUIT_3_2, other.getGear().getSet().getSuit().orElseThrow());
    }

    /**
     * Test that the same calls give the same career, and others another one.
     */
    @Test
    void testDeterminism()
    {
        final List<Object> expected = play(SEED, 1L);
        assertEquals(expected, play(SEED, 1L));
        assertNotEquals(expected, play(SEED, 2L));
        assertNotEquals(expected, play(SEED + 1L, 1L));
    }

    /**
     * Test that a session of less than a minute in the water, without any ride, gives the day back and leaves no row,
     * and that a ride is enough for it to count.
     */
    @Test
    void testShort()
    {
        final Career career = on(Availability.FREE);
        career.startSession(Slot.MORNING, Difficulty.REAL);
        career.endSession(COST, LogScript.count(LogTuning.LOG_SECONDS_MIN - 1.0));
        assertEquals(Optional.empty(), career.getSession());
        assertFalse(career.isSessionDone());
        assertEquals(Optional.empty(), career.sessionRefusal(Slot.DAWN));
        assertEquals(0, career.getLog().entries().size());
        final double form = career.getCharacter().form();

        career.startSession(Slot.MORNING, Difficulty.REAL);
        career.endSession(new CareerCost(10.0, 0.0), LogScript.count(10.0, LogScript.ride(1.0, 20.0, 0)));
        assertTrue(career.isSessionDone());
        // too short for a record of time, not for the others
        assertEquals(EnumSet.of(LogRecord.LARGEST_WAVE,
                                LogRecord.LONGEST_RIDE,
                                LogRecord.LONGEST_TIME,
                                LogRecord.MOST_WAVES),
                     career.getLog().getRecords().getBroken(0));
        assertEquals(form, career.getCharacter().form());
    }

    /**
     * Test that the slot chosen first is the best one still open, by its pips then by its wind, and one in reach before
     * any other.
     */
    @Test
    void testBestSlot()
    {
        final Career career = new Career(Tuning.CAREER_SEED);
        assertEquals(Slot.AFTERNOON, career.getBestSlot());
        int late = 0;
        for (int count = 0; count < Calendar.DAYS_PER_YEAR; count++)
        {
            final List<CareerSlot> slots = career.calendar().get(0).slots();
            final CareerSlot best = slots.get(career.getBestSlot().ordinal());
            for (final CareerSlot slot : slots)
            {
                assertTrue(best.tooBig() ? slot.tooBig()
                                         : slot.tooBig() || slot.forecast().getPips() <= best.forecast().getPips());
            }
            late += best.slot() == Slot.DAWN ? 0 : 1;
            career.nextDay();
        }
        assertTrue(late > 0 && late < Calendar.DAYS_PER_YEAR);
    }

    /**
     * Test the days told too big by their swell and their tide alone, whatever the banks of the day: those of the winter
     * mostly, never a small one.
     */
    @Test
    void testTooBig()
    {
        final Career career = new Career(Tuning.CAREER_SEED);
        int big = 0;
        for (int count = 0; count < Calendar.DAYS_PER_YEAR; count++)
        {
            for (final CareerSlot slot : career.calendar().get(0).slots())
            {
                final Swell swell = slot.forecast().swell();
                final double height = WaveMath.breakingHeight(swell.height(), swell.period());
                big += slot.tooBig() ? 1 : 0;
                assertTrue(height > 3.0 || !slot.tooBig(), "height " + height);
                assertTrue(height < 6.5 || slot.tooBig(), "height " + height);
                assertTrue(height < Tuning.RATING_LARGE_FULL || slot.forecast().getPips() <= 2, "height " + height);
            }
            career.nextDay();
        }
        assertTrue(big > 0);
    }
}
