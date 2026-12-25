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

import com.b3dgs.swellwindow.body.Character;
import com.b3dgs.swellwindow.common.Check;

/**
 * What was counted in a session (REQ-18), by a {@link LogTally}.
 * 
 * @param seconds The time in the water, in seconds as played.
 * @param waves The waves ridden.
 * @param passes The broken waves passed on the way out.
 * @param tumbles The broken waves that took the surfer on the way out.
 * @param energy The endurance left at the end, as a part of the tank, from 0 to 1.
 * @param end How the session ended.
 */
public record LogCount(double seconds, LogWaves waves, int passes, int tumbles, double energy, LogEnd end)
{
    /** A session where nothing was done. */
    public static final LogCount NONE = new LogCount(0.0, LogWaves.NONE, 0, 0, 0.0, LogEnd.ASKED);

    /**
     * Create a count.
     * 
     * @throws IllegalArgumentException If a number is negative or not finite, or the energy over the tank.
     */
    public LogCount
    {
        Check.positive(seconds, "seconds");
        Check.range(passes, 0, Integer.MAX_VALUE, "passes");
        Check.range(tumbles, 0, Integer.MAX_VALUE, "tumbles");
        Character.checkPart(energy, 0.0, "energy");
    }

    /**
     * Check if the session is too short to count: a look at the water, no more.
     * 
     * @return <code>true</code> without any ride nor {@link LogTuning#LOG_SECONDS_MIN} in the water.
     */
    public boolean isShort()
    {
        return waves.count() == 0 && seconds < LogTuning.LOG_SECONDS_MIN;
    }
}
