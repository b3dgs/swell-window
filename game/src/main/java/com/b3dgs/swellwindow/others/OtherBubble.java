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
package com.b3dgs.swellwindow.others;

import java.util.Optional;

/**
 * The bubble over a surfer: what it cries, for as long as it lasts. A new cry takes the place of the last one.
 */
public final class OtherBubble
{
    /** What it cries, <code>null</code> for nothing. */
    private OtherCry cry;
    /** The time since the start of the cry, in seconds. */
    private double time;

    /**
     * Create without any cry.
     */
    OtherBubble()
    {
        super();
    }

    /**
     * Start a cry.
     * 
     * @param next What the surfer cries.
     */
    void start(OtherCry next)
    {
        cry = next;
        time = 0.0;
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void update(double stepSeconds)
    {
        time += stepSeconds;
        if (cry != null && time >= cry.getSeconds())
        {
            cry = null;
        }
    }

    /**
     * Get what the surfer cries.
     * 
     * @return The cry, empty for nothing.
     */
    public Optional<OtherCry> getCry()
    {
        return Optional.ofNullable(cry);
    }

    /**
     * Get the time since the start of the cry.
     * 
     * @return The time, in seconds.
     */
    public double getTime()
    {
        return time;
    }
}
