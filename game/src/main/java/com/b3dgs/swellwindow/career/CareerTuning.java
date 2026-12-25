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
     * Private constructor.
     */
    private CareerTuning()
    {
        throw new UnsupportedOperationException();
    }
}
