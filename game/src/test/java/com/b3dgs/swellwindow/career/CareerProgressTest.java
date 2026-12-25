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
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.body.Character;
import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.body.ProgressTuning;
import com.b3dgs.swellwindow.body.Skill;
import com.b3dgs.swellwindow.body.Skills;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.log.LogCount;
import com.b3dgs.swellwindow.log.LogScript;
import com.b3dgs.swellwindow.ride.Manoeuvre;
import com.b3dgs.swellwindow.ride.RideRecord;

/**
 * Test {@link CareerProgress} and the progress of a {@link Career}, session after session.
 */
final class CareerProgressTest
{
    /** Precision of the skills. */
    private static final double PRECISION = 1.0e-9;

    /**
     * Create an ordinary session: 12 waves, 9 manoeuvres and 10 minutes in the water.
     * 
     * @return What was counted.
     */
    private static LogCount createSession()
    {
        final RideRecord[] rides = new RideRecord[12];
        Arrays.setAll(rides, rank -> LogScript.ride(1.2, 40.0, rank < 9 ? 1 : 0));
        return LogScript.count(600.0, rides);
    }

    /**
     * Test the pace: the floater after 10 ordinary sessions, the tube after 21, the aerial after 50, each told once by
     * the session that opens it.
     */
    @Test
    void testPace()
    {
        final Career career = new Career(Tuning.CAREER_SEED);
        assertEquals(Optional.empty(), career.getProgress());
        assertEquals(Optional.of(Manoeuvre.FLOATER), CareerProgress.getNext(career.getCharacter().skills()));
        final int[] sessions = new int[Manoeuvre.values().length];
        double lastLevel = career.getCharacter().skills().getLevel();
        for (int session = 1; session <= 60; session++)
        {
            LogScript.surf(career, Slot.DAWN, createSession());
            final CareerProgress progress = career.getProgress().orElseThrow();
            assertTrue(progress.level() > 0.0);
            assertTrue(progress.getGain(Skill.ENDURANCE) > 0.0);
            assertTrue(career.getCharacter().skills().getLevel() > lastLevel - 8 * ProgressTuning.FADE_DAY);
            lastLevel = career.getCharacter().skills().getLevel();
            final int now = session;
            progress.getOpened().forEach(manoeuvre -> sessions[manoeuvre.ordinal()] = now);
        }
        assertEquals(10, sessions[Manoeuvre.FLOATER.ordinal()], 1.0);
        assertEquals(21, sessions[Manoeuvre.TUBE.ordinal()], 2.0);
        assertEquals(50, sessions[Manoeuvre.AERIAL.ordinal()], 4.0);
        assertEquals(0, sessions[Manoeuvre.SNAP.ordinal()]);
        assertEquals(Optional.empty(), CareerProgress.getNext(career.getCharacter().skills()));
        assertEquals(0.6, career.getCharacter().skills().get(Skill.ENDURANCE), 0.05);
    }

    /**
     * Test what a session changed: the character before it and after it, and the manoeuvres it opened.
     */
    @Test
    void testProgress()
    {
        final Career career = new Career(Tuning.CAREER_SEED);
        final Character start = career.getCharacter();
        LogScript.surf(career, Slot.DAWN, createSession());
        final CareerProgress progress = career.getProgress().orElseThrow();
        assertEquals(start.skills(), progress.before());
        assertEquals(career.getCharacter().skills(), progress.after());
        assertEquals(career.getCharacter().skills().getLevel() - start.skills().getLevel(),
                     progress.level(),
                     PRECISION);
        assertEquals(career.getCharacter().skills().get(Skill.ENDURANCE) - start.skills().get(Skill.ENDURANCE),
                     progress.getGain(Skill.ENDURANCE),
                     PRECISION);
        assertEquals(List.of(), progress.getOpened());
        final Skills better = Skills.of(0.3);
        assertEquals(List.of(Manoeuvre.FLOATER, Manoeuvre.TUBE),
                     new CareerProgress(start.skills(), better).getOpened());
        assertEquals(Optional.of(Manoeuvre.AERIAL), CareerProgress.getNext(better));
        career.nextDay();
        assertEquals(Optional.empty(), career.getProgress());
    }

    /**
     * Test that a session of less than a minute without a ride teaches nothing, and that the skills fade only after a
     * week without a session, down to those of a new game.
     */
    @Test
    void testShortAndFading()
    {
        final Career career = new Career(Tuning.CAREER_SEED);
        final Character start = career.getCharacter();
        LogScript.surf(career, Slot.DAWN, LogScript.count(59.0));
        assertEquals(start, career.getCharacter());
        assertEquals(Optional.empty(), career.getProgress());
        assertEquals(0, career.getIdleDays());

        LogScript.surf(career, Slot.DAWN, createSession());
        final Character trained = career.getCharacter();
        for (int day = 0; day <= ProgressTuning.FADE_DAYS; day++)
        {
            assertFalse(career.isFading());
            career.nextDay();
            assertEquals(trained.skills().getLevel(), career.getCharacter().skills().getLevel());
        }
        assertTrue(career.isFading());
        career.nextDay();
        assertEquals(trained.skills().getLevel() - ProgressTuning.FADE_DAY, career.getCharacter().skills().getLevel(), PRECISION);
        for (int day = 0; day < 60; day++)
        {
            career.nextDay();
        }
        assertEquals(start.skills().getLevel(), career.getCharacter().skills().getLevel());
        assertEquals(start.skills(), career.getCharacter().skills());
    }

    /**
     * Test the skills that rose, the most first, without those that did not.
     */
    @Test
    void testRisen()
    {
        final Skills start = Skills.INITIAL;
        final Skills learned = start.with(Skill.PADDLING, 0.12).with(Skill.SNAP, 0.15).with(Skill.BREATH, 0.11);
        final CareerProgress progress = new CareerProgress(start, learned);
        assertEquals(List.of(Skill.SNAP, Skill.PADDLING, Skill.BREATH), progress.getRisen());
        assertEquals(0.05, progress.getGain(Skill.SNAP), PRECISION);
        assertEquals(0.05 / 4.0, progress.level(), PRECISION);
        assertEquals(List.of(), new CareerProgress(start, start).getRisen());
    }

    /**
     * Test that the skills learned in a session are those of the character after it, unless it is too short to count.
     */
    @Test
    void testLearned()
    {
        final Career career = new Career(Tuning.CAREER_SEED);
        final Skills learned = Skills.INITIAL.with(Skill.TUBE, 0.2);
        for (final double seconds : new double[]
        {
            10.0, 600.0
        })
        {
            LogScript.reachOpen(career);
            career.startSession(Slot.DAWN, Difficulty.REAL);
            career.endSession(new CareerCost(seconds, 0.1),
                              LogScript.count(seconds),
                              career.getGear().getSet(),
                              learned);
            assertEquals(seconds > 60.0 ? learned : Skills.INITIAL, career.getCharacter().skills());
        }
        assertEquals(List.of(Skill.TUBE), career.getProgress().orElseThrow().getRisen());
    }
}
