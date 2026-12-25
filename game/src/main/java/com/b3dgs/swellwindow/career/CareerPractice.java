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

import java.util.List;

import com.b3dgs.swellwindow.body.Skill;
import com.b3dgs.swellwindow.body.Skills;
import com.b3dgs.swellwindow.body.Training;
import com.b3dgs.swellwindow.log.LogBook;
import com.b3dgs.swellwindow.log.LogCount;
import com.b3dgs.swellwindow.log.LogEntry;
import com.b3dgs.swellwindow.ride.Manoeuvre;

/**
 * What sessions taught, worked out from what the log keeps of them (REQ-04, REQ-19): for the games saved before the
 * skills by field, and for a session known by its count only.
 */
public final class CareerPractice
{
    /** Time of a ride the log does not tell, in seconds. */
    private static final double RIDE_SECONDS = 8.0;
    /** Part of the time in the water spent paddling. */
    private static final double PADDLE_PART = 0.5;
    /** Energy of the efforts of a second in the water, in points. */
    private static final double EFFORT = 0.28;
    /** Time under a broken wave that is dived, in seconds. */
    private static final double DIVE_SECONDS = 0.8;
    /** Time under a broken wave that takes the surfer, in seconds. */
    private static final double TUMBLE_SECONDS = 4.0;
    /** Part of each manoeuvre of a new game in those done, which the log does not tell: as a simulated player does. */
    private static final List<Double> TURNS = List.of(0.6, 0.12, 0.16, 0.12);

    /**
     * Get the skills after a session.
     * 
     * @param skills The skills before it.
     * @param count What was counted in it.
     * @return The skills.
     */
    public static Skills learn(Skills skills, LogCount count)
    {
        final Training training = new Training(skills);
        final int waves = count.waves().count();
        training.practice(Skill.TAKE_OFF, waves);
        training.practice(Skill.RIDING, waves * RIDE_SECONDS);
        for (int rank = 0; rank < TURNS.size(); rank++)
        {
            training.practice(Manoeuvre.values()[rank].getSkill(),
                              count.waves().manoeuvres() * TURNS.get(rank).doubleValue());
        }
        training.practice(Skill.ENDURANCE, EFFORT * count.seconds());
        practice(training, count);
        return training.getLearned();
    }

    /**
     * Practice what the technical level and the endurance never told.
     * 
     * @param training The training.
     * @param count What was counted in a session.
     */
    private static void practice(Training training, LogCount count)
    {
        training.practice(Skill.PADDLING, PADDLE_PART * count.seconds());
        training.practice(Skill.DUCK_DIVE, count.passes());
        for (int tumble = 0; tumble < count.tumbles(); tumble++)
        {
            training.attempt(Skill.DUCK_DIVE, false);
        }
        training.practice(Skill.BREATH, DIVE_SECONDS * count.passes() + TUMBLE_SECONDS * count.tumbles());
    }

    /**
     * Get the skills of a game from before the skills by field. The technical level is the one of the take-off, of the
     * riding, of the turns and of the manoeuvres it had opened, so that nothing is closed again nor harder; the
     * endurance stays; the log gives the rest.
     * 
     * @param level The technical level, from 0 to 1.
     * @param endurance The endurance, from 0 to 1.
     * @param log The log of the game.
     * @return The skills.
     * @throws IllegalArgumentException If a value is not from 0 to 1.
     */
    public static Skills deduce(double level, double endurance, LogBook log)
    {
        final Training training = new Training(Skills.INITIAL);
        for (final LogEntry entry : log.entries())
        {
            practice(training, entry.count());
        }
        Skills skills = training.getLearned()
                                .with(Skill.ENDURANCE, endurance)
                                .with(Skill.TAKE_OFF, level)
                                .with(Skill.RIDING, level);
        for (final Manoeuvre manoeuvre : Manoeuvre.values())
        {
            if (level >= manoeuvre.getLevel() || manoeuvre.getSkill().isTurn())
            {
                skills = skills.with(manoeuvre.getSkill(), level);
            }
        }
        return skills;
    }

    /**
     * Private constructor.
     */
    private CareerPractice()
    {
        throw new UnsupportedOperationException();
    }
}
