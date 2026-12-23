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
package com.b3dgs.swellwindow.sea;

import com.b3dgs.swellwindow.common.Tuning;

/**
 * A wave of a session, when it crosses the outer line, {@link Tuning#BEACH_OUTER_LINE}.
 * 
 * @param time The time since the start of the session, in seconds of session time, negative before it.
 * @param played The time since the start of the session as it is played, in seconds: the lulls are compressed.
 * @param swell The wave in deep water, for {@code Beach.report(int, Swell, double, Wind, double)}.
 * @param height The breaking height, in meters.
 * @param set The number of its set, from 0, or -1 for a small wave of a lull; the sets before the session count down
 *            from -2.
 */
public record Wave(double time, double played, Swell swell, double height, int set)
{
    /** Number of the waves of the lulls. */
    public static final int LULL = -1;
    /** Number of the last set before the session, those before it counting down. */
    public static final int BEFORE = -2;

    /**
     * Check if the wave is one of a set.
     * 
     * @return <code>true</code> if in a set, <code>false</code> if in a lull.
     */
    public boolean isInSet()
    {
        return set != LULL;
    }
}
