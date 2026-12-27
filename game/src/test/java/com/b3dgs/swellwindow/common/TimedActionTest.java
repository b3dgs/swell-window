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
package com.b3dgs.swellwindow.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.Game;

/**
 * Test {@link TimedAction} on a clock moved by the test.
 */
final class TimedActionTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0E-6;
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;

    /**
     * Press an easy action with its cursor at a place.
     * 
     * @param cursor The place, under 1.
     * @return The action.
     */
    private static TimedAction press(double cursor)
    {
        final TimedAction action = TimedAction.of(0.0);
        action.update(cursor * Tuning.TIMED_SECONDS_EASY);
        action.press();
        return action;
    }

    /**
     * Test the numbers: the harder, the faster and the narrower, and every window within the gauge.
     */
    @Test
    void testTuning()
    {
        assertTrue(Tuning.TIMED_SECONDS_HARD > 0.0 && Tuning.TIMED_SECONDS_HARD < Tuning.TIMED_SECONDS_EASY);
        assertTrue(Tuning.TIMED_WINDOW_HARD > 0.0 && Tuning.TIMED_WINDOW_HARD < Tuning.TIMED_WINDOW_EASY);
        assertTrue(Tuning.TIMED_QUALITY_EDGE > 0.0 && Tuning.TIMED_QUALITY_EDGE < 1.0);
        for (int i = 0; i <= 10; i++)
        {
            final TimedAction action = TimedAction.of(i / 10.0);
            assertTrue(action.getStart() > 0.0);
            assertTrue(action.getEnd() < 1.0);
        }
    }

    /**
     * Test that the cursor runs once from 0 to 1 in the duration of the difficulty, then the action fails.
     */
    @Test
    void testCursor()
    {
        for (final double difficulty : new double[] {0.0, 0.5, 1.0})
        {
            final TimedAction action = TimedAction.of(difficulty);
            final double duration = Values.lerp(Tuning.TIMED_SECONDS_EASY, Tuning.TIMED_SECONDS_HARD, difficulty);
            assertEquals(0.0, action.getCursor());
            assertEquals(TimedAction.lead(difficulty), action.getLeft(), PRECISION);
            action.update(duration / 4.0);
            assertEquals(1.0 / 4.0, action.getCursor(), PRECISION);
            assertEquals((Tuning.TIMED_BEST - 1.0 / 4.0) * duration, action.getLeft(), PRECISION);
            assertSame(TimedState.RUNNING, action.getState());

            action.update(duration);
            assertEquals(1.0, action.getCursor());
            assertEquals(0.0, action.getLeft());
            assertSame(TimedState.FAILED, action.getState());
            assertSame(TimedState.FAILED, action.press());
            assertEquals(0.0, action.getQuality());
        }
    }

    /**
     * Test the window: centered on the best moment, as wide as the difficulty says.
     */
    @Test
    void testWindow()
    {
        final TimedAction easy = TimedAction.of(0.0);
        final TimedAction hard = TimedAction.of(1.0);
        assertEquals(Tuning.TIMED_BEST, easy.getBest());
        assertEquals(Tuning.TIMED_BEST, (easy.getStart() + easy.getEnd()) / 2.0, PRECISION);
        assertEquals(Tuning.TIMED_WINDOW_EASY,
                     (easy.getEnd() - easy.getStart()) * Tuning.TIMED_SECONDS_EASY,
                     PRECISION);
        assertEquals(Tuning.TIMED_WINDOW_HARD,
                     (hard.getEnd() - hard.getStart()) * Tuning.TIMED_SECONDS_HARD,
                     PRECISION);
    }

    /**
     * Test the quality: the best in the middle of the window, falling to the same at both edges.
     */
    @Test
    void testQuality()
    {
        final TimedAction window = TimedAction.of(0.0);
        final double half = window.getEnd() - window.getBest();
        assertEquals(1.0, press(window.getBest()).getQuality(), PRECISION);
        assertEquals(Tuning.TIMED_QUALITY_EDGE, press(window.getStart()).getQuality(), PRECISION);
        assertEquals(Tuning.TIMED_QUALITY_EDGE, press(window.getEnd()).getQuality(), PRECISION);

        double previous = 1.1;
        for (int i = 0; i <= 10; i++)
        {
            final double away = i / 10.0 * half;
            final TimedAction early = press(window.getBest() - away);
            final TimedAction late = press(window.getBest() + away);
            assertSame(TimedState.SUCCEEDED, early.getState());
            assertEquals(early.getQuality(), late.getQuality(), PRECISION);
            assertTrue(early.getQuality() < previous);
            assertFalse(early.isLost());
            previous = early.getQuality();
        }
    }

    /**
     * Test that a press before the window or after it fails, and that nothing can pass once the window is behind.
     */
    @Test
    void testFailure()
    {
        final TimedAction window = TimedAction.of(0.0);
        for (final double cursor : new double[] {0.0, window.getStart() - 0.01, window.getEnd() + 0.01})
        {
            final TimedAction action = press(cursor);
            assertSame(TimedState.FAILED, action.getState());
            assertEquals(0.0, action.getQuality());
            assertTrue(action.isLost());
        }
        window.update(window.getLeft());
        assertFalse(window.isLost());
        window.update(Tuning.TIMED_WINDOW_EASY / 2.0 + STEP);
        assertSame(TimedState.RUNNING, window.getState());
        assertTrue(window.isLost());
    }

    /**
     * Test that the first press only counts, and that it stops the cursor.
     */
    @Test
    void testPressOnce()
    {
        final TimedAction early = press(0.1);
        early.update(Tuning.TIMED_SECONDS_EASY / 2.0);
        assertEquals(0.1, early.getCursor(), PRECISION);
        assertSame(TimedState.FAILED, early.press());

        final TimedAction good = press(Tuning.TIMED_BEST);
        good.update(Tuning.TIMED_SECONDS_EASY);
        assertSame(TimedState.SUCCEEDED, good.press());
        assertEquals(1.0, good.getQuality(), PRECISION);
    }

    /**
     * Test the action that any press before the best moment passes.
     */
    @Test
    void testBefore()
    {
        final TimedAction first = TimedAction.before(0.0);
        assertEquals(0.0, first.getStart());
        assertEquals(first.getBest(), first.getEnd());
        assertSame(TimedState.SUCCEEDED, first.press());
        assertEquals(Tuning.TIMED_QUALITY_EDGE, first.getQuality(), PRECISION);

        final TimedAction last = TimedAction.before(1.0);
        last.update(TimedAction.lead(1.0));
        assertSame(TimedState.SUCCEEDED, last.press());
        assertEquals(1.0, last.getQuality(), PRECISION);

        final TimedAction late = TimedAction.before(1.0);
        late.update(TimedAction.lead(1.0) + STEP);
        assertTrue(late.isLost());
        assertSame(TimedState.FAILED, late.press());
    }

    /**
     * Test the values refused.
     */
    @Test
    void testInvalid()
    {
        final TimedAction action = TimedAction.of(0.0);
        assertThrows(IllegalArgumentException.class, () -> TimedAction.of(-0.1));
        assertThrows(IllegalArgumentException.class, () -> TimedAction.of(1.1));
        assertThrows(IllegalArgumentException.class, () -> TimedAction.before(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> TimedAction.of(0.5, 0.0));
        final TimedAction narrow = TimedAction.of(0.5, 0.25);
        final TimedAction whole = TimedAction.of(0.5);
        assertEquals(whole.getBest(), narrow.getBest());
        assertEquals((whole.getEnd() - whole.getStart()) / 4.0, narrow.getEnd() - narrow.getStart(), PRECISION);
        assertThrows(IllegalArgumentException.class, () -> action.update(-STEP));
        assertThrows(IllegalArgumentException.class, () -> action.update(Double.NaN));
    }

    /**
     * Test the aid: the window is twice as wide on the gauge and always within it, never wider after the best moment
     * than before it, and the cursor is slower. A dive is not slowed.
     */
    @Test
    void testAid()
    {
        assertEquals(1.0, TimingAid.NORMAL.getWindow());
        assertEquals(1.0, TimingAid.NORMAL.getSlow());
        assertFalse(TimingAid.WIDE.isDiving());
        assertTrue(TimingAid.AUTOMATIC.isDiving());
        final TimingAid aid = TimingAid.WIDE;
        for (int i = 0; i <= 10; i++)
        {
            final double difficulty = i / 10.0;
            final TimedAction plain = TimedAction.of(difficulty);
            final TimedAction wide = TimedAction.of(difficulty, aid.getWindow(), aid.getSlow());
            assertEquals(AidTuning.AID_WINDOW * (plain.getEnd() - plain.getStart()),
                         wide.getEnd() - wide.getStart(),
                         PRECISION);
            assertTrue(wide.getStart() > 0.0 && wide.getEnd() <= 1.0, "within at " + difficulty);
            assertTrue(wide.getBest() - wide.getStart() >= wide.getEnd() - wide.getBest() - PRECISION);
            assertEquals(AidTuning.AID_SLOW * plain.getLeft(), wide.getLeft(), PRECISION);
        }
    }

    /**
     * Test the constructor of the numbers.
     * 
     * @throws ReflectiveOperationException If the constructor is not found.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        Utility.assertConstructorPrivate(AidTuning.class);
    }
}
