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

import com.b3dgs.lionengine.Values;

/**
 * A timed action (REQ-16): a gauge whose cursor runs once from 0 to 1, with a window around the best moment. A press
 * inside the window succeeds, the better the closer to the best moment; a press outside it, or none before the end,
 * fails. The harder the action, the faster the cursor and the narrower the window. Its clock is the one of the caller:
 * it knows nothing of what it times.
 */
public final class TimedAction
{
    /** Precision of the cursor at the edges of the window. */
    private static final double EDGE = 1.0E-9;

    /** The time of the cursor from 0 to 1, in seconds. */
    private final double duration;
    /** The start of the window. */
    private final double start;
    /** The best moment. */
    private final double best;
    /** The end of the window. */
    private final double end;
    /** The cursor. */
    private double cursor;
    /** The state. */
    private TimedState state = TimedState.RUNNING;
    /** The quality of the press. */
    private double quality;

    /**
     * Create an action, its cursor at 0.
     * 
     * @param duration The time of the cursor from 0 to 1, in seconds.
     * @param before The part of the cursor from the start of the window to the best moment.
     * @param after The part of the cursor from the best moment to the end of the window.
     */
    private TimedAction(double duration, double before, double after)
    {
        this.duration = duration;
        best = Tuning.TIMED_BEST;
        start = best - before;
        end = best + after;
    }

    /**
     * Create an action with a window centered on the best moment.
     * 
     * @param difficulty The difficulty, from 0 to 1.
     * @return The action, its cursor at 0.
     * @throws IllegalArgumentException If the difficulty is out of its range.
     */
    public static TimedAction of(double difficulty)
    {
        return of(difficulty, 1.0);
    }

    /**
     * Create an action with a window of another width, centered on the best moment.
     * 
     * @param difficulty The difficulty, from 0 to 1.
     * @param width The width of the window over the one of the difficulty.
     * @return The action, its cursor at 0.
     * @throws IllegalArgumentException If the difficulty is out of its range or the width not strictly positive.
     */
    public static TimedAction of(double difficulty, double width)
    {
        return of(difficulty, width, 1.0);
    }

    /**
     * Create an action with a window of another width and another time. The window is centered on the best moment, but
     * for what would be over the end of the gauge, that goes before it.
     * 
     * @param difficulty The difficulty, from 0 to 1.
     * @param width The width of the window on the gauge over the one of the difficulty.
     * @param slow The time of the cursor over the one of the difficulty.
     * @return The action, its cursor at 0.
     * @throws IllegalArgumentException If the difficulty is out of its range or a factor not strictly positive.
     */
    public static TimedAction of(double difficulty, double width, double slow)
    {
        final double window = Values.lerp(Tuning.TIMED_WINDOW_EASY, Tuning.TIMED_WINDOW_HARD, check(difficulty))
                              / duration(difficulty)
                              * Check.strictlyPositive(width, "width");
        final double after = Math.min(window / 2.0, 1.0 - Tuning.TIMED_BEST);
        final double before = Math.min(window - after, Tuning.TIMED_BEST);
        return new TimedAction(duration(difficulty) * Check.strictlyPositive(slow, "slow"), before, after);
    }

    /**
     * Create an action that any press before the best moment passes: the window goes from the start to it.
     * 
     * @param difficulty The difficulty, from 0 to 1, for the speed of the cursor only.
     * @return The action, its cursor at 0.
     * @throws IllegalArgumentException If the difficulty is out of its range.
     */
    public static TimedAction before(double difficulty)
    {
        return new TimedAction(duration(check(difficulty)), Tuning.TIMED_BEST, 0.0);
    }

    /**
     * Get the time from the start to the best moment.
     * 
     * @param difficulty The difficulty, from 0 to 1.
     * @return The time, in seconds.
     * @throws IllegalArgumentException If the difficulty is out of its range.
     */
    public static double lead(double difficulty)
    {
        return duration(check(difficulty)) * Tuning.TIMED_BEST;
    }

    /**
     * Get the time of the cursor from 0 to 1.
     * 
     * @param difficulty The difficulty, from 0 to 1.
     * @return The time, in seconds.
     */
    private static double duration(double difficulty)
    {
        return Values.lerp(Tuning.TIMED_SECONDS_EASY, Tuning.TIMED_SECONDS_HARD, difficulty);
    }

    /**
     * Check a difficulty.
     * 
     * @param difficulty The difficulty.
     * @return The difficulty.
     * @throws IllegalArgumentException If it is not from 0 to 1.
     */
    private static double check(double difficulty)
    {
        if (Check.positive(difficulty, "difficulty") > 1.0)
        {
            throw new IllegalArgumentException("difficulty is over 1: " + difficulty);
        }
        return difficulty;
    }

    /**
     * Move the cursor. Once the action has succeeded or failed, it stays where it is.
     * 
     * @param stepSeconds The time to add, in seconds.
     * @throws IllegalArgumentException If the time is negative or not finite.
     */
    public void update(double stepSeconds)
    {
        Check.positive(stepSeconds, "stepSeconds");
        if (state == TimedState.RUNNING)
        {
            cursor = Math.min(1.0, cursor + stepSeconds / duration);
            if (cursor >= 1.0)
            {
                state = TimedState.FAILED;
            }
        }
    }

    /**
     * Press, at the present place of the cursor. Only the first press counts.
     * 
     * @return The state: succeeded or failed.
     */
    public TimedState press()
    {
        if (state == TimedState.RUNNING)
        {
            if (cursor >= start - EDGE && cursor <= end + EDGE)
            {
                // the window is never narrower before the best moment than after it
                final double away = Math.min(1.0, Math.abs(cursor - best) / (best - start));
                quality = Values.lerp(1.0, Tuning.TIMED_QUALITY_EDGE, away);
                state = TimedState.SUCCEEDED;
            }
            else
            {
                state = TimedState.FAILED;
            }
        }
        return state;
    }

    /**
     * Get the state.
     * 
     * @return The state.
     */
    public TimedState getState()
    {
        return state;
    }

    /**
     * Get the quality of the press.
     * 
     * @return The quality, from {@link Tuning#TIMED_QUALITY_EDGE} at the edge of the window to 1 at the best moment, 0
     *         without success.
     */
    public double getQuality()
    {
        return quality;
    }

    /**
     * Get the cursor.
     * 
     * @return The cursor, from 0 to 1.
     */
    public double getCursor()
    {
        return cursor;
    }

    /**
     * Get the start of the window.
     * 
     * @return The place on the gauge, from 0 to 1.
     */
    public double getStart()
    {
        return start;
    }

    /**
     * Get the best moment.
     * 
     * @return The place on the gauge, from 0 to 1.
     */
    public double getBest()
    {
        return best;
    }

    /**
     * Get the end of the window.
     * 
     * @return The place on the gauge, from 0 to 1.
     */
    public double getEnd()
    {
        return end;
    }

    /**
     * Get the time left before the best moment.
     * 
     * @return The time, in seconds, 0 once past.
     */
    public double getLeft()
    {
        return Math.max(0.0, best - cursor) * duration;
    }

    /**
     * Check if no press can succeed any more: failed, or running with the window behind the cursor.
     * 
     * @return <code>true</code> if lost, <code>false</code> else.
     */
    public boolean isLost()
    {
        return state == TimedState.FAILED || state == TimedState.RUNNING && cursor > end + EDGE;
    }
}
