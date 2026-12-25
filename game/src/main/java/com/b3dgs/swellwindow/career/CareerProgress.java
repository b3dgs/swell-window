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

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import com.b3dgs.swellwindow.body.Skill;
import com.b3dgs.swellwindow.body.Skills;
import com.b3dgs.swellwindow.ride.Manoeuvre;

/**
 * What a session changed in the skills of the character (REQ-04), for the player to be told.
 * 
 * @param before The skills before it.
 * @param after The skills after it.
 */
public record CareerProgress(Skills before, Skills after)
{
    /**
     * Get the next manoeuvre some skills open.
     * 
     * @param skills The skills.
     * @return The manoeuvre, empty if it can try all of them.
     */
    public static Optional<Manoeuvre> getNext(Skills skills)
    {
        for (final Manoeuvre manoeuvre : Manoeuvre.values())
        {
            if (skills.getLevel() < manoeuvre.getLevel())
            {
                return Optional.of(manoeuvre);
            }
        }
        return Optional.empty();
    }

    /**
     * Get what the level gained.
     * 
     * @return The gain, from 0 to 1.
     */
    public double level()
    {
        return after.getLevel() - before.getLevel();
    }

    /**
     * Get what a skill gained.
     * 
     * @param skill The skill.
     * @return The gain, from 0 to 1.
     */
    public double getGain(Skill skill)
    {
        return after.get(skill) - before.get(skill);
    }

    /**
     * Get the skills that rose.
     * 
     * @return The skills, the one that gained most first.
     */
    public List<Skill> getRisen()
    {
        final List<Skill> risen = new ArrayList<>();
        for (final Skill skill : Skill.values())
        {
            if (getGain(skill) > 0.0)
            {
                risen.add(skill);
            }
        }
        risen.sort(Comparator.comparingDouble(skill -> -getGain(skill)));
        return Collections.unmodifiableList(risen);
    }

    /**
     * Get the manoeuvres the character can try since the session, that it could not before.
     * 
     * @return The manoeuvres, from the easiest one.
     */
    public List<Manoeuvre> getOpened()
    {
        final List<Manoeuvre> opened = new ArrayList<>();
        for (final Manoeuvre manoeuvre : Manoeuvre.values())
        {
            if (before.getLevel() < manoeuvre.getLevel() && after.getLevel() >= manoeuvre.getLevel())
            {
                opened.add(manoeuvre);
            }
        }
        return Collections.unmodifiableList(opened);
    }
}
