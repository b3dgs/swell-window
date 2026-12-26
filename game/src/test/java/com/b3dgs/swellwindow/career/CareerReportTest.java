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
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.log.LogCount;
import com.b3dgs.swellwindow.log.LogRecord;
import com.b3dgs.swellwindow.log.LogScript;
import com.b3dgs.swellwindow.ride.Manoeuvre;

/**
 * Test {@link CareerReport}: what the player is told of a session just over.
 */
final class CareerReportTest
{
    /** Some manoeuvres. */
    private static final Map<Manoeuvre, Integer> MOVES = Map.of(Manoeuvre.CARVE, Integer.valueOf(2));

    /**
     * Surf a session of a game and get its report.
     * 
     * @param career The game.
     * @param count What was counted.
     * @return The report.
     */
    private static CareerReport surf(Career career, LogCount count)
    {
        LogScript.surf(career, Slot.DAWN, count);
        return CareerReport.of(career, count, MOVES);
    }

    /**
     * Test the first wave of a game, a record, then a smaller one, that is not.
     */
    @Test
    void testRecords()
    {
        final Career career = new Career(Tuning.CAREER_SEED);
        final LogCount first = LogScript.count(600.0, LogScript.ride(1.5, 80.0, 1), LogScript.ride(1.2, 60.0, 1));
        final CareerReport report = surf(career, first);
        assertEquals(first, report.count());
        assertEquals(MOVES, report.moves());
        assertTrue(report.records().contains(LogRecord.LONGEST_RIDE));
        assertEquals(career.getProgress().orElseThrow(), report.progress());
        assertTrue(report.isBest());
        assertFalse(report.quick());
        final CareerReport next = surf(career, LogScript.count(300.0, LogScript.ride(1.0, 40.0, 1)));
        assertFalse(next.isBest());
    }

    /**
     * Test that a session without a wave is not one to celebrate, even the first, whose time is a record.
     */
    @Test
    void testNoWave()
    {
        final CareerReport report = surf(new Career(Tuning.CAREER_SEED), LogScript.count(600.0));
        assertTrue(report.records().contains(LogRecord.LONGEST_SESSION));
        assertFalse(report.isBest());
        assertEquals(List.of(), report.getOpened());
    }

    /**
     * Test that neither a session too short nor a quick one has any record or progress.
     */
    @Test
    void testNothingKept()
    {
        final Career career = new Career(Tuning.CAREER_SEED);
        for (final CareerReport report : List.of(surf(career, LogScript.count(59.0)),
                                                 CareerReport.ofQuick(LogScript.count(600.0), MOVES)))
        {
            assertNull(report.progress());
            assertEquals(Set.of(), report.records());
            assertFalse(report.isBest());
        }
    }
}
