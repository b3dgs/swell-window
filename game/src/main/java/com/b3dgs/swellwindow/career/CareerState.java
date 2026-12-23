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

import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

import com.b3dgs.swellwindow.body.Character;
import com.b3dgs.swellwindow.common.Board;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Wetsuit;
import com.b3dgs.swellwindow.log.LogBook;
import com.b3dgs.swellwindow.log.LogTuning;

/**
 * All that makes a {@link Career} the same game again between two sessions, for the save (REQ-19). The weather, the
 * agenda with its events and the sandbanks are not here: the seed gives them again.
 * 
 * @param seed The seed of the game.
 * @param day The day index, from 0.
 * @param timeOfDay The time of the day, in seconds from midnight.
 * @param sessions The sessions done that day.
 * @param fatigue The fatigue of these sessions, as a part of the best form.
 * @param character The character.
 * @param leaves The days taken as leave.
 * @param gear The gear owned.
 * @param board The board chosen, one of the gear.
 * @param suit The suit chosen, one of the gear.
 * @param log The log.
 */
public record CareerState(long seed,
                          int day,
                          double timeOfDay,
                          int sessions,
                          double fatigue,
                          Character character,
                          Set<Integer> leaves,
                          Gear gear,
                          Board board,
                          Wetsuit suit,
                          LogBook log)
{
    /**
     * Create a state.
     * 
     * @throws IllegalArgumentException If a value is none a game can have.
     */
    public CareerState
    {
        Check.range(day, 0, LogTuning.SAVE_DAY_MAX, "day");
        if (Check.positive(timeOfDay, "timeOfDay") > Calendar.SECONDS_PER_DAY)
        {
            throw new IllegalArgumentException("timeOfDay is after the end of the day: " + timeOfDay);
        }
        Check.range(sessions, 0, Integer.MAX_VALUE, "sessions");
        Check.positive(fatigue, "fatigue");
        // in order, so that the same leaves are always written the same
        leaves = Collections.unmodifiableSet(new TreeSet<>(leaves));
        if (!gear.boards().contains(board) || !gear.suits().contains(suit))
        {
            throw new IllegalArgumentException("gear chosen is not owned: " + board + ", " + suit);
        }
        final int today = day;
        log.getLast().ifPresent(entry -> Check.range(entry.day(), 0, today, "day of the last session"));
        if (log.entries().stream().filter(entry -> entry.day() == today).count() != sessions)
        {
            throw new IllegalArgumentException("sessions of the day are not those of the log: " + sessions);
        }
    }
}
