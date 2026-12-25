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

import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * The numbers of the session log and of the save, beside those of {@link Tuning}, whose file is full. The design
 * states none of them: all are added by the log run, {@code PROPOSED}.
 */
public final class LogTuning
{
    /** Days surfed in a row from which they are a record (REQ-18): one alone is not in a row. */
    public static final int LOG_DAYS_MIN = 2;
    /**
     * Time in the water under which a session without any ride does not count, and under which no time is a record, in
     * seconds (REQ-18; added by the polish run, PROPOSED). The texts say a minute.
     */
    public static final double LOG_SECONDS_MIN = 60.0;
    /** Last day index a saved game can be on, a hundred years: one beyond is damaged (REQ-19). */
    public static final int SAVE_DAY_MAX = 100 * Calendar.DAYS_PER_YEAR;

    /**
     * Private constructor.
     */
    private LogTuning()
    {
        throw new UnsupportedOperationException();
    }
}
