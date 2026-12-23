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

import java.util.List;

/**
 * The totals of several sessions (REQ-18).
 * 
 * @param sessions The number of sessions.
 * @param seconds The time in the water, in seconds as played.
 * @param waves The waves ridden.
 */
public record LogTotal(int sessions, double seconds, LogWaves waves)
{
    /**
     * Get the totals of sessions.
     * 
     * @param entries The sessions.
     * @return The totals.
     */
    static LogTotal of(List<LogEntry> entries)
    {
        double seconds = 0.0;
        LogWaves waves = LogWaves.NONE;
        for (final LogEntry entry : entries)
        {
            seconds += entry.count().seconds();
            waves = waves.plus(entry.count().waves());
        }
        return new LogTotal(entries.size(), seconds, waves);
    }
}
