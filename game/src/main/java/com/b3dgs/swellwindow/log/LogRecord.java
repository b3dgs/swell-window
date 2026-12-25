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

/**
 * The personal records (REQ-18): each is the best session for something.
 */
public enum LogRecord
{
    /** The largest wave ridden, in meters. */
    LARGEST_WAVE,
    /** The longest ride over the ground, in meters. */
    LONGEST_RIDE,
    /** The ride that lasted most, in seconds. */
    LONGEST_TIME,
    /** The most waves caught in a session. */
    MOST_WAVES,
    /** The longest time in the water in a session, in seconds. */
    LONGEST_SESSION,
    /** The most days surfed in a row. */
    DAYS_IN_A_ROW;

    /**
     * Get what a session is worth.
     * 
     * @param count What was counted in it.
     * @param days The days surfed in a row up to its own.
     * @return The value, 0 for what is no record.
     */
    double getValue(LogCount count, int days)
    {
        final LogWaves waves = count.waves();
        return switch (this)
        {
            case LARGEST_WAVE -> waves.largest();
            case LONGEST_RIDE -> waves.longest();
            case LONGEST_TIME -> waves.lasting();
            case MOST_WAVES -> waves.count();
            case LONGEST_SESSION -> count.seconds() < LogTuning.LOG_SECONDS_MIN ? 0.0 : count.seconds();
            case DAYS_IN_A_ROW -> days < LogTuning.LOG_DAYS_MIN ? 0.0 : days;
        };
    }
}
