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

import java.util.EnumMap;
import java.util.Map;

import com.b3dgs.swellwindow.common.Check;

/**
 * The skills of the surfer in a session (REQ-04): those it came with, which it plays with until the end, and what its
 * practice teaches it for the next one. Each try raises its skill, a missed one too but less, and each effort does.
 */
public final class Training
{
    /** The skills at the start of the session. */
    private final Skills skills;
    /** The practice of each skill since. */
    private final Map<Skill, Double> practice = new EnumMap<>(Skill.class);

    /**
     * Start a session.
     * 
     * @param skills The skills of the surfer.
     */
    public Training(Skills skills)
    {
        super();
        this.skills = skills;
    }

    /**
     * Count a try that was done.
     * 
     * @param skill The skill tried.
     */
    public void succeed(Skill skill)
    {
        practice(skill, 1.0);
    }

    /**
     * Count a try that was missed: it teaches too, less.
     * 
     * @param skill The skill tried.
     */
    public void miss(Skill skill)
    {
        practice(skill, ProgressTuning.PRACTICE_MISSED);
    }

    /**
     * Count an effort.
     * 
     * @param skill The skill it trains.
     * @param amount How much, in what the skill is trained by: tries, seconds or points of energy.
     * @throws IllegalArgumentException If the amount is negative or not finite.
     */
    public void practice(Skill skill, double amount)
    {
        final double part = skill.getPractice() * Check.positive(amount, "amount");
        practice.merge(skill, Double.valueOf(part), Double::sum);
    }

    /**
     * Get the skills the surfer plays with.
     * 
     * @return The skills at the start of the session.
     */
    public Skills getSkills()
    {
        return skills;
    }

    /**
     * Get the skills the surfer has learned so far, for the next session.
     * 
     * @return The skills.
     */
    public Skills getLearned()
    {
        return skills.trained(skill -> practice.getOrDefault(skill, Double.valueOf(0.0)).doubleValue());
    }
}
