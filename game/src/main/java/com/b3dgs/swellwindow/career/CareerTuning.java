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

import com.b3dgs.swellwindow.common.Tuning;

/**
 * The numbers of the days of a game, beside those of {@link Tuning}. The design states none of them: all were added by
 * the polish run of 2026-12-24 and are {@code PROPOSED}.
 */
final class CareerTuning
{
    /**
     * Distance from the shore of the straight sandbank an ordinary day has for the forecast, in meters (REQ-10; added
     * by the polish run from measures, PROPOSED): the mean of the first year. Of its 432 free slots, 105 are told too
     * big, and an average player rides no wave in 95 of them.
     */
    static final double REACH_BANK_DISTANCE = 150.0;
    /** Depth of its crest, in meters: the mean of the first year (REQ-10; added by the polish run, PROPOSED). */
    static final double REACH_BANK_CREST = 1.2;

    /**
     * Weeks looked at before and after {@link com.b3dgs.swellwindow.common.Tuning#CAREER_START_DAY} for the first week
     * end of a new game (REQ-05; added by the polish run, PROPOSED): from the last days of March to the middle of June.
     */
    static final int START_WEEKS = 5;
    /**
     * Years drawn at most for a new game (REQ-05; added by the polish run, PROPOSED). One year in eleven has
     * a week end as kind as that.
     */
    static final int START_YEARS = 1000;
    /** Lowest waves of the first day, at their breaking, in meters (REQ-05; from measures, PROPOSED). */
    static final double START_HEIGHT_MIN = 0.9;
    /** Highest waves of the first day, at their breaking, in meters (REQ-05; from measures, PROPOSED). */
    static final double START_HEIGHT_MAX = 1.55;
    /** Least rating of the slots of the first day, out of 5 (REQ-05; from measures, PROPOSED). */
    static final int START_PIPS = 3;
    /** Lowest waves of the second day, at their breaking, in meters (REQ-05; from measures, PROPOSED). */
    static final double START_NEXT_HEIGHT_MIN = 0.7;
    /** Highest waves of the second day, at their breaking, in meters (REQ-05; from measures, PROPOSED). */
    static final double START_NEXT_HEIGHT_MAX = 1.7;
    /** Least rating of the slots of the second day, out of 5 (REQ-05; from measures, PROPOSED). */
    static final int START_NEXT_PIPS = 2;
    /**
     * Part of the sandbanks where the waves open in the slot offered first, from 0 to 1 (REQ-05; added by the polish
     * run, PROPOSED): elsewhere they close out, and a first session is made of short rides.
     */
    static final double START_OPEN = 0.8;

    /**
     * Private constructor.
     */
    private CareerTuning()
    {
        throw new UnsupportedOperationException();
    }
}
