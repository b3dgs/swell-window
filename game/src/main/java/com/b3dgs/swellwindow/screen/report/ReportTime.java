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
package com.b3dgs.swellwindow.screen.report;

import com.b3dgs.swellwindow.common.Curve;

/**
 * The time of the sum-up of a session: which part of each number is there. A press goes to its end at once.
 */
final class ReportTime
{
    /** The time from which all is there, in seconds. */
    private final double ready;
    /** The time after which nothing moves, in seconds. */
    private final double still;
    /** Time since the start, in seconds. */
    private double time;
    /** Time before the last step, in seconds. */
    private double before;

    /**
     * Create the time at its start.
     * 
     * @param gains The number of skills told.
     * @param flourish <code>true</code> if pieces fall once all is there.
     */
    ReportTime(int gains, boolean flourish)
    {
        super();
        final double facts = ReportTuning.CARD_START
                             + 2.0 * ReportTuning.CARD_PITCH
                             + ReportTuning.CARD_SECONDS
                             + ReportTuning.POP_SECONDS;
        final double last = getGainStart(gains - 1) + ReportTuning.GAIN_SECONDS;
        ready = (gains == 0 ? Math.max(facts, ReportTuning.GAIN_START) : last) + ReportTuning.READY_SECONDS;
        still = ready + (flourish ? ReportTuning.SPARK_SECONDS : 0.0);
    }

    /**
     * Get when a skill starts to count.
     * 
     * @param rank Its rank.
     * @return The time, in seconds.
     */
    static double getGainStart(int rank)
    {
        return ReportTuning.GAIN_START + rank * ReportTuning.GAIN_PITCH;
    }

    /**
     * Get when a large number starts to count.
     * 
     * @param rank Its rank.
     * @return The time, in seconds.
     */
    static double getCardStart(int rank)
    {
        return ReportTuning.CARD_START + rank * ReportTuning.CARD_PITCH;
    }

    /**
     * Go on.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        before = time;
        time += stepSeconds;
    }

    /**
     * Go to the time when all is there.
     */
    void skip()
    {
        before = time;
        time = Math.max(time, ready);
    }

    /**
     * Get the part of what goes from nothing to its end.
     * 
     * @param start When it starts, in seconds.
     * @param seconds How long it takes, in seconds.
     * @return The part, from 0 to 1, slower at its end.
     */
    double getPart(double start, double seconds)
    {
        return StrictMath.sin(Math.PI / 2.0 * Curve.clamp((time - start) / seconds, 0.0, 1.0));
    }

    /**
     * Check if a time was passed in the last step.
     * 
     * @param moment The time, in seconds.
     * @return <code>true</code> in one step only.
     */
    boolean isPassing(double moment)
    {
        return before < moment && time >= moment;
    }

    /**
     * Check if a time was passed.
     * 
     * @param moment The time, in seconds.
     * @return <code>true</code> from that time on.
     */
    boolean isPast(double moment)
    {
        return time >= moment;
    }

    /**
     * Check if all became complete in the last step.
     * 
     * @return <code>true</code> in one step only.
     */
    boolean isCompleting()
    {
        return isPassing(ready);
    }

    /**
     * Check if all is there.
     * 
     * @return <code>true</code> if the next press goes on.
     */
    boolean isReady()
    {
        return time >= ready;
    }

    /**
     * Check if something moved in the last step.
     * 
     * @return <code>true</code> if the page has to be composed again.
     */
    boolean isMoving()
    {
        return before <= still;
    }

    /**
     * Get the time since all is there.
     * 
     * @return The time, in seconds, under 0 before.
     */
    double getAfter()
    {
        return time - ready;
    }
}
