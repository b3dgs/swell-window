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
package com.b3dgs.swellwindow.log;

import com.b3dgs.swellwindow.body.Difficulty;
import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.common.Slot;

/**
 * A row of the log: a session (REQ-18).
 * 
 * @param day The day index, from 0.
 * @param slot The slot.
 * @param difficulty The difficulty it was played in.
 * @param conditions The conditions.
 * @param count What was counted.
 */
public record LogEntry(int day, Slot slot, Difficulty difficulty, LogConditions conditions, LogCount count)
{
    /**
     * Create a row.
     * 
     * @throws IllegalArgumentException If the day is negative.
     */
    public LogEntry
    {
        Check.range(day, 0, Integer.MAX_VALUE, "day");
    }
}
