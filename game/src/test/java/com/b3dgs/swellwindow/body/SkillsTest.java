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
package com.b3dgs.swellwindow.body;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.swellwindow.common.Tuning;

/**
 * Test {@link Skills} and {@link Training}.
 */
final class SkillsTest
{
    /** Precision of the values. */
    private static final double PRECISION = 1.0e-9;
    /** The best skills. */
    private static final Skills MASTER = Skills.of(1.0);

    /**
     * Test the skills of a new game: they change nothing.
     */
    @Test
    void testInitial()
    {
        final Skills skills = Skills.INITIAL;
        assertEquals(Skills.of(Tuning.CAREER_LEVEL), skills);
        assertEquals(Tuning.CAREER_LEVEL, skills.getLevel());
        assertEquals(Tuning.CAREER_ENDURANCE, skills.get(Skill.ENDURANCE));
        for (final Skill skill : Skill.values())
        {
            assertEquals(1.0, skills.getWindow(skill));
            assertEquals(1.0, skills.getEffort(skill));
            assertEquals(1.0, skills.getWidth(skill));
        }
        assertEquals(1.0, skills.getPaddle());
        assertEquals(1.0, skills.getSide());
        assertEquals(0.0, skills.getPatience());
        assertEquals(BreathTuning.BREATH_TANK, skills.getBreath());
        assertEquals(80.0, skills.getTank(), PRECISION);
    }

    /**
     * Test that each skill makes its own field easier up to the best one, half of it half way, and no other.
     * 
     * @param skill The skill.
     */
    @ParameterizedTest
    @EnumSource(Skill.class)
    void testGiven(Skill skill)
    {
        final Skills skills = Skills.INITIAL.with(skill, 1.0);
        final Skills half = Skills.INITIAL.with(skill, (1.0 + skill.getStart()) / 2.0);
        for (final Skill other : Skill.values())
        {
            assertEquals(other == skill ? SkillTuning.WINDOW : 1.0, skills.getWindow(other), PRECISION);
            assertEquals(other == skill ? skill.getEffort() : 1.0, skills.getEffort(other), PRECISION);
            assertEquals(other == skill ? SkillTuning.WIDTH : 1.0, skills.getWidth(other), PRECISION);
        }
        assertEquals((1.0 + SkillTuning.WINDOW) / 2.0, half.getWindow(skill), PRECISION);
        assertEquals(skill == Skill.PADDLING ? SkillTuning.PADDLE : 1.0, skills.getPaddle(), PRECISION);
        assertEquals(skill == Skill.RIDING ? SkillTuning.SIDE : 1.0, skills.getSide(), PRECISION);
        assertEquals(skill == Skill.TAKE_OFF ? SkillTuning.PATIENCE_SECONDS : 0.0, skills.getPatience(), PRECISION);
        assertEquals(skill == Skill.BREATH ? SkillTuning.BREATH * BreathTuning.BREATH_TANK : BreathTuning.BREATH_TANK,
                     skills.getBreath(),
                     PRECISION);
        assertEquals(skill == Skill.ENDURANCE ? Tuning.CAREER_TANK_MAX : 80.0, skills.getTank(), PRECISION);
    }

    /**
     * Test the technical level: the mean of the take-off, of the riding and of the two best turns, exact when they
     * are the same.
     * 
     * @param level The level.
     */
    @ParameterizedTest
    @ValueSource(doubles =
    {
        0.0, 0.1, 0.2, 0.3, 0.5, 1.0
    })
    void testLevel(double level)
    {
        assertEquals(level, Skills.of(level).getLevel());
        assertEquals(level, Skills.of(level).with(Skill.AERIAL, 0.9).with(Skill.PADDLING, 0.9).getLevel());
        final double turns = 0.7 + Math.max(level, 0.6);
        final Skills some = Skills.of(level).with(Skill.SNAP, 0.6).with(Skill.CARVE, 0.7).with(Skill.CUTBACK, 0.0);
        assertEquals((2.0 * level + turns) / 4.0, some.getLevel(), PRECISION);
        assertEquals((3.0 * level + 1.0) / 4.0, Skills.of(level).with(Skill.RIDING, 1.0).getLevel(), PRECISION);
        assertEquals(Math.max(level, Tuning.CAREER_ENDURANCE), some.get(Skill.ENDURANCE));
    }

    /**
     * Test that a try raises its skill alone, a missed one too but less, less and less as the skill gets high and never
     * over 1, whatever comes first.
     * 
     * @param skill The skill.
     */
    @ParameterizedTest
    @EnumSource(Skill.class)
    void testTraining(Skill skill)
    {
        final Training training = new Training(Skills.INITIAL);
        assertEquals(Skills.INITIAL, training.getLearned());
        training.attempt(skill, false);
        final double missed = training.getLearned().get(skill) - skill.getStart();
        assertTrue(missed > 0.0);
        training.attempt(skill, true);
        final double done = training.getLearned().get(skill) - skill.getStart() - missed;
        assertEquals(ProgressTuning.PRACTICE_MISSED, missed / done, 0.01);
        assertEquals(Skills.INITIAL, training.getSkills());
        assertEquals(Skills.INITIAL, training.getLearned().with(skill, skill.getStart()));

        final Training better = new Training(Skills.INITIAL.with(skill, 0.8));
        better.attempt(skill, true);
        assertTrue(better.getLearned().get(skill) - 0.8 < done / 2.0);
        better.practice(skill, 1.0e9);
        assertEquals(1.0, better.getLearned().get(skill));
        assertThrows(IllegalArgumentException.class, () -> better.practice(skill, -1.0));
    }

    /**
     * Test that the skills fade by the same part each day, never under those of a new game, nor up to them.
     */
    @Test
    void testFaded()
    {
        assertEquals(Skills.INITIAL, Skills.INITIAL.faded());
        final Skills skills = Skills.of(0.4);
        for (final Skill skill : Skill.values())
        {
            assertEquals(0.4 - ProgressTuning.FADE_DAY, skills.faded().get(skill), PRECISION);
        }
        Skills idle = skills;
        for (int day = 0; day < 1000; day++)
        {
            idle = idle.faded();
        }
        assertEquals(Skills.INITIAL, idle);
        final Skills poor = Skills.create(skill -> 0.0);
        assertEquals(poor, poor.faded());
        assertEquals(1.0 - ProgressTuning.FADE_DAY, MASTER.faded().getLevel(), PRECISION);
    }

    /**
     * Test the values refused: one missing, or out of its bounds.
     */
    @Test
    void testInvalid()
    {
        final Map<Skill, Double> none = Map.of();
        assertThrows(IllegalArgumentException.class, () -> new Skills(none));
        assertThrows(IllegalArgumentException.class, () -> Skills.INITIAL.with(Skill.TUBE, 1.1));
        assertThrows(IllegalArgumentException.class, () -> Skills.INITIAL.with(Skill.TUBE, -0.1));
        assertThrows(IllegalArgumentException.class, () -> Skills.INITIAL.with(Skill.TUBE, Double.NaN));
    }
}
