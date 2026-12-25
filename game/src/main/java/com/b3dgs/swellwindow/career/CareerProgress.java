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
import java.util.List;
import java.util.Optional;

import com.b3dgs.swellwindow.body.Character;
import com.b3dgs.swellwindow.log.LogCount;
import com.b3dgs.swellwindow.ride.Manoeuvre;

/**
 * What a session changed in the skills of the character (REQ-04), for the player to be told.
 * 
 * @param before The character before it.
 * @param after The character after it.
 */
public record CareerProgress(Character before, Character after)
{
    /**
     * Get what the last session of a character changed, from what was counted in it.
     * 
     * @param now The character since.
     * @param count What was counted.
     * @return The progress.
     */
    static CareerProgress of(Character now, LogCount count)
    {
        return new CareerProgress(now.untrained(count.waves().count(), count.waves().manoeuvres(), count.seconds()),
                                  now);
    }

    /**
     * Get the next manoeuvre a character has to learn.
     * 
     * @param character The character.
     * @return The manoeuvre, empty if it can try all of them.
     */
    public static Optional<Manoeuvre> getNext(Character character)
    {
        for (final Manoeuvre manoeuvre : Manoeuvre.values())
        {
            if (character.level() < manoeuvre.getLevel())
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
        return after.level() - before.level();
    }

    /**
     * Get what the endurance gained.
     * 
     * @return The gain, from 0 to 1.
     */
    public double endurance()
    {
        return after.endurance() - before.endurance();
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
            if (before.level() < manoeuvre.getLevel() && after.level() >= manoeuvre.getLevel())
            {
                opened.add(manoeuvre);
            }
        }
        return Collections.unmodifiableList(opened);
    }
}
