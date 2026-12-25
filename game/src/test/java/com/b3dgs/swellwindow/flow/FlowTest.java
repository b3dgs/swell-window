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
package com.b3dgs.swellwindow.flow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.career.Availability;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.career.CareerCost;
import com.b3dgs.swellwindow.career.CareerState;
import com.b3dgs.swellwindow.career.CareerSession;
import com.b3dgs.swellwindow.career.FlowRefusal;
import com.b3dgs.swellwindow.career.QuickSetting;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearPiece;
import com.b3dgs.swellwindow.log.LogScript;
import com.b3dgs.swellwindow.settings.Settings;

/**
 * Test {@link Flow}, {@link FlowMove}, {@link FlowScreen} and {@link FlowRefusal}.
 */
final class FlowTest
{
    /** What a session costs. */
    private static final CareerCost COST = new CareerCost(600.0, 0.5);
    /** The screens of the preparation. */
    private static final Set<FlowScreen> PREPARATION = EnumSet.of(FlowScreen.CHARACTER,
                                                                  FlowScreen.CALENDAR,
                                                                  FlowScreen.EQUIPMENT,
                                                                  FlowScreen.SKILLS,
                                                                  FlowScreen.INVENTORY,
                                                                  FlowScreen.SHOP,
                                                                  FlowScreen.LOG);
    /** The moves of the menu. */
    private static final Set<FlowMove> MENU = EnumSet.of(FlowMove.CONTINUE,
                                                         FlowMove.NEW_GAME,
                                                         FlowMove.QUICK_SESSION,
                                                         FlowMove.OPTIONS);

    /**
     * Assert that a move is done and shows a screen.
     * 
     * @param flow The flow.
     * @param move The move.
     * @param screen The screen expected.
     */
    private static void assertMove(Flow flow, FlowMove move, FlowScreen screen)
    {
        assertEquals(Optional.empty(), flow.refusal(move));
        assertEquals(Optional.empty(), flow.ask(move));
        assertEquals(screen, flow.getScreen());
    }

    /**
     * Assert that a move is refused and that the screen stays.
     * 
     * @param flow The flow.
     * @param move The move.
     * @param refusal The reason expected.
     */
    private static void assertRefused(Flow flow, FlowMove move, FlowRefusal refusal)
    {
        final FlowScreen screen = flow.getScreen();
        assertEquals(Optional.of(refusal), flow.refusal(move));
        assertEquals(Optional.of(refusal), flow.ask(move));
        assertEquals(screen, flow.getScreen());
    }

    /**
     * Let the days pass until one of an availability.
     * 
     * @param flow The flow, in the preparation.
     * @param availability The availability.
     * @return The game in progress.
     */
    private static Career reach(Flow flow, Availability availability)
    {
        final Career career = flow.getCareer().orElseThrow();
        while (career.availability(career.getDay()) != availability)
        {
            assertMove(flow, FlowMove.NEXT_DAY, FlowScreen.CALENDAR);
        }
        return career;
    }

    /**
     * Create a flow with a new game.
     * 
     * @return The flow, on the calendar.
     */
    private static Flow started()
    {
        final Flow flow = new Flow();
        assertMove(flow, FlowMove.NEW_GAME, FlowScreen.CALENDAR);
        return flow;
    }

    /**
     * Start the quick session from the menu, as it is set.
     * 
     * @param flow The flow, on the menu.
     */
    private static void startQuick(Flow flow)
    {
        assertMove(flow, FlowMove.QUICK_SESSION, FlowScreen.QUICK_SESSION);
        assertMove(flow, FlowMove.QUICK_START, FlowScreen.SESSION);
    }

    /**
     * Test that each new game has a year of its own, one after the other and from a seed to another, and that the same
     * seed gives the same years.
     */
    @Test
    void testYears()
    {
        final List<CareerState> games = new ArrayList<>();
        for (final long seed : new long[]
        {
            7L, 7L, 8L
        })
        {
            final Flow flow = new Flow();
            flow.seed(seed);
            assertMove(flow, FlowMove.NEW_GAME, FlowScreen.CALENDAR);
            games.add(flow.getCareer().orElseThrow().getState());
            assertMove(flow, FlowMove.MENU, FlowScreen.MENU);
            assertMove(flow, FlowMove.NEW_GAME, FlowScreen.CONFIRM);
            assertMove(flow, FlowMove.REPLACE_GAME, FlowScreen.CALENDAR);
            games.add(flow.getCareer().orElseThrow().getState());
        }
        assertEquals(games.subList(0, 2), games.subList(2, 4));
        assertEquals(4, games.stream().map(CareerState::seed).distinct().count());
    }

    /**
     * Test the walk of the design: from the menu to a session and back to the calendar, then the next day.
     */
    @Test
    void testWalk()
    {
        final Flow flow = new Flow();
        assertEquals(FlowScreen.MENU, flow.getScreen());
        assertEquals(Optional.empty(), flow.getCareer());
        assertMove(flow, FlowMove.NEW_GAME, FlowScreen.CALENDAR);
        final Career career = reach(flow, Availability.FREE);
        final int day = career.getDay();
        assertEquals(Tuning.CAREER_SEED, career.getSeed());
        assertMove(flow, FlowMove.CHARACTER, FlowScreen.CHARACTER);
        assertMove(flow, FlowMove.INVENTORY, FlowScreen.INVENTORY);
        assertEquals(Optional.empty(), flow.getItem());
        flow.setItem(career.getGear().items().get(0));
        assertEquals(career.getGear().items().get(0), flow.getItem().orElseThrow());
        assertMove(flow, FlowMove.INVENTORY, FlowScreen.INVENTORY);
        assertEquals(Optional.empty(), flow.getItem());
        assertMove(flow, FlowMove.EQUIPMENT, FlowScreen.EQUIPMENT);
        flow.setSlot(Slot.MORNING);
        assertMove(flow, FlowMove.GO_SURFING, FlowScreen.SESSION);
        assertEquals(career.getSession(), flow.getSession());
        assertEquals(Slot.MORNING, flow.getSession().orElseThrow().slot());
        assertEquals(day, flow.getSession().orElseThrow().day());

        assertEquals(Optional.empty(), flow.endSession(COST, LogScript.count(600.0)));
        assertEquals(FlowScreen.CALENDAR, flow.getScreen());
        assertEquals(Optional.empty(), flow.getSession());
        assertEquals(day, career.getDay());
        assertTrue(career.isSessionDone());

        assertMove(flow, FlowMove.NEXT_DAY, FlowScreen.CALENDAR);
        assertEquals(day + 1, career.getDay());
        assertEquals(career.getBestSlot(), flow.getSlot());
        assertEquals(1.0 - COST.fatigue(), career.getCharacter().form(), 1.0e-9);
    }

    /**
     * Tell if a move is one of a screen.
     * 
     * @param move The move.
     * @param screen The screen.
     * @return <code>true</code> if it is.
     */
    private static boolean isExpected(FlowMove move, FlowScreen screen)
    {
        final boolean expected;
        if (MENU.contains(move))
        {
            expected = screen == FlowScreen.MENU;
        }
        else if (screen == FlowScreen.CONFIRM)
        {
            expected = move == FlowMove.REPLACE_GAME || move == FlowMove.MENU;
        }
        else if (screen == FlowScreen.QUICK_SESSION)
        {
            expected = move == FlowMove.QUICK_START || move == FlowMove.MENU;
        }
        else if (screen == FlowScreen.OPTIONS)
        {
            expected = move == FlowMove.MENU;
        }
        else
        {
            expected = screen.isPreparation() && move != FlowMove.REPLACE_GAME && move != FlowMove.QUICK_START;
        }
        return expected;
    }

    /**
     * Test that every screen refuses the moves of the others.
     */
    @Test
    void testNotFromHere()
    {
        for (final FlowScreen screen : FlowScreen.values())
        {
            assertEquals(PREPARATION.contains(screen), screen.isPreparation());
            for (final FlowMove move : FlowMove.values())
            {
                assertEquals(isExpected(move, screen), move.isFrom(screen), screen + " " + move);
            }
        }

        final Flow menu = new Flow();
        final Flow preparation = started();
        final Flow session = new Flow();
        startQuick(session);
        for (final FlowMove move : FlowMove.values())
        {
            assertRefused(MENU.contains(move) ? preparation : menu, move, FlowRefusal.NOT_FROM_HERE);
            assertRefused(session, move, FlowRefusal.NOT_FROM_HERE);
        }
        assertEquals(Optional.of(FlowRefusal.NOT_FROM_HERE), menu.endSession(COST, LogScript.count(600.0)));
        assertEquals(Optional.of(FlowRefusal.NOT_FROM_HERE), preparation.endSession(COST, LogScript.count(600.0)));
    }

    /**
     * Test that each screen of the preparation leads to all of them, to the next day and to the menu.
     */
    @Test
    void testPreparation()
    {
        final Flow flow = started();
        for (final FlowScreen from : PREPARATION)
        {
            final FlowMove back = FlowMove.valueOf(from.name());
            for (final FlowScreen to : PREPARATION)
            {
                assertMove(flow, back, from);
                assertMove(flow, FlowMove.valueOf(to.name()), to);
            }
            assertMove(flow, back, from);
            assertMove(flow, FlowMove.NEXT_DAY, FlowScreen.CALENDAR);
            assertMove(flow, back, from);
            assertMove(flow, FlowMove.MENU, FlowScreen.MENU);
            assertMove(flow, FlowMove.CONTINUE, FlowScreen.CALENDAR);
        }
    }

    /**
     * Test that the options lead only back to the menu, the game in progress as it was, and that the settings are those
     * given.
     */
    @Test
    void testOptions()
    {
        final Settings settings = new Settings();
        final Flow flow = new Flow(settings);
        assertSame(settings, flow.getSettings());
        assertMove(flow, FlowMove.NEW_GAME, FlowScreen.CALENDAR);
        final Career career = flow.getCareer().orElseThrow();
        assertMove(flow, FlowMove.MENU, FlowScreen.MENU);
        assertMove(flow, FlowMove.OPTIONS, FlowScreen.OPTIONS);
        for (final FlowMove move : EnumSet.complementOf(EnumSet.of(FlowMove.MENU)))
        {
            assertRefused(flow, move, FlowRefusal.NOT_FROM_HERE);
        }
        assertEquals(Optional.of(FlowRefusal.NOT_FROM_HERE), flow.endSession(COST, LogScript.count(600.0)));
        assertMove(flow, FlowMove.MENU, FlowScreen.MENU);
        assertSame(career, flow.getCareer().orElseThrow());
        assertSame(settings, flow.getSettings());
    }

    /**
     * Test that a session is refused with the reason of the career.
     */
    @Test
    void testGoSurfingRefused()
    {
        final Flow flow = started();
        reach(flow, Availability.WORK);
        assertRefused(flow, FlowMove.GO_SURFING, FlowRefusal.WORK_DAY);
        reach(flow, Availability.BLOCKED);
        assertRefused(flow, FlowMove.GO_SURFING, FlowRefusal.BLOCKED_DAY);
        reach(flow, Availability.FREE);
        assertMove(flow, FlowMove.GO_SURFING, FlowScreen.SESSION);
        flow.endSession(COST, LogScript.count(600.0));
        assertRefused(flow, FlowMove.GO_SURFING, FlowRefusal.SESSION_DONE);
        flow.setSlot(Slot.EVENING);
        assertRefused(flow, FlowMove.GO_SURFING, FlowRefusal.SESSION_DONE);
    }

    /**
     * Test that a leave day opens the session of a work day.
     */
    @Test
    void testLeave()
    {
        final Flow flow = started();
        assertEquals(Optional.empty(), reach(flow, Availability.WORK).takeLeave());
        assertMove(flow, FlowMove.GO_SURFING, FlowScreen.SESSION);
    }

    /**
     * Test that a quick session goes back to the menu and leaves the game in progress as it was.
     */
    @Test
    void testQuickSession()
    {
        final Flow flow = new Flow();
        startQuick(flow);
        assertEquals(Optional.of(CareerSession.quick(Difficulty.ARCADE)), flow.getSession());
        assertEquals(Optional.empty(), flow.getCareer());
        assertEquals(Optional.empty(), flow.endSession(COST, LogScript.count(600.0)));
        assertEquals(FlowScreen.MENU, flow.getScreen());

        assertMove(flow, FlowMove.NEW_GAME, FlowScreen.CALENDAR);
        final Career career = flow.getCareer().orElseThrow();
        assertMove(flow, FlowMove.MENU, FlowScreen.MENU);
        startQuick(flow);
        assertEquals(Optional.empty(), flow.endSession(COST, LogScript.count(600.0)));
        assertEquals(FlowScreen.MENU, flow.getScreen());
        assertSame(career, flow.getCareer().orElseThrow());
        assertFalse(career.isSessionDone());
    }

    /**
     * Test that a game is resumed once started, and that a new game replaces it only once confirmed.
     */
    @Test
    void testContinue()
    {
        final Flow flow = new Flow();
        assertRefused(flow, FlowMove.CONTINUE, FlowRefusal.NO_SAVED_GAME);

        assertMove(flow, FlowMove.NEW_GAME, FlowScreen.CALENDAR);
        final Career career = flow.getCareer().orElseThrow();
        assertMove(flow, FlowMove.MENU, FlowScreen.MENU);
        assertMove(flow, FlowMove.CONTINUE, FlowScreen.CALENDAR);
        assertSame(career, flow.getCareer().orElseThrow());

        assertMove(flow, FlowMove.MENU, FlowScreen.MENU);
        assertMove(flow, FlowMove.NEW_GAME, FlowScreen.CONFIRM);
        assertSame(career, flow.getCareer().orElseThrow());
        assertMove(flow, FlowMove.MENU, FlowScreen.MENU);
        assertSame(career, flow.getCareer().orElseThrow());
        assertMove(flow, FlowMove.NEW_GAME, FlowScreen.CONFIRM);
        assertMove(flow, FlowMove.REPLACE_GAME, FlowScreen.CALENDAR);
        assertNotSame(career, flow.getCareer().orElseThrow());
    }

    /**
     * Test that the piece chosen in the surf shop stays while the player is there, and is forgotten the next time.
     */
    @Test
    void testPiece()
    {
        final Flow flow = started();
        assertMove(flow, FlowMove.SHOP, FlowScreen.SHOP);
        assertEquals(Optional.empty(), flow.getPiece());
        assertEquals(Optional.of(FlowRefusal.NOT_FROM_HERE), flow.buy());
        flow.setPiece(GearPiece.of(Board.FISH));
        assertEquals(Optional.of(GearPiece.of(Board.FISH)), flow.getPiece());
        assertEquals(Optional.empty(), flow.buy());
        assertEquals(Optional.of(FlowRefusal.NOT_FROM_HERE), flow.buy());
        assertEquals(2, flow.getCareer().orElseThrow().getGear().getItems(GearKind.BOARD).size());
        assertMove(flow, FlowMove.EQUIPMENT, FlowScreen.EQUIPMENT);
        assertMove(flow, FlowMove.SHOP, FlowScreen.SHOP);
        assertEquals(Optional.empty(), flow.getPiece());
    }

    /**
     * Test that what the player sets is the session played, that going back starts none, and that it is still set when
     * the player comes again.
     */
    @Test
    void testQuickChosen()
    {
        final Flow flow = new Flow();
        assertMove(flow, FlowMove.QUICK_SESSION, FlowScreen.QUICK_SESSION);
        flow.getQuick().choose(QuickSetting.SLOT, Slot.EVENING.ordinal());
        assertMove(flow, FlowMove.MENU, FlowScreen.MENU);
        assertEquals(Optional.empty(), flow.getSession());
        startQuick(flow);
        final CareerSession session = flow.getSession().orElseThrow();
        assertEquals(Slot.EVENING, session.slot());
        assertEquals(flow.getQuick().create(Difficulty.ARCADE), session);
        flow.endSession(COST, LogScript.count(600.0));
        assertEquals(Slot.EVENING.ordinal(), flow.getQuick().getRank(QuickSetting.SLOT));
    }
}
