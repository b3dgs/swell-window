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
package com.b3dgs.swellwindow.hud.action;

import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * How a timed action ended, as it is told to the player.
 */
public enum HudResult
{
    /** Close to the best moment. */
    GOOD(true),
    /** In the window, well before the best moment. */
    EARLY(true),
    /** In the window, well after the best moment. */
    LATE(true),
    /** The board thrown away. */
    THROWN(true),
    /** Pressed before the window: the wave is not there yet, but it is lost. */
    TOO_EARLY(false),
    /** Not pressed at all, or a manoeuvre pressed out of its window. */
    MISSED(false),
    /** The wave passed under the surfer: too slow, too far out or up too early. */
    UNDER(false),
    /** The wave broke on the surfer: too late, or too far inside. */
    BROKE(false);

    /** If the wave is passed. */
    private final boolean passed;

    /**
     * Create a result.
     * 
     * @param passed <code>true</code> if the wave is passed.
     */
    HudResult(boolean passed)
    {
        this.passed = passed;
    }

    /**
     * Get the result of a press in its window.
     * 
     * @param gauge The gauge, pressed.
     * @param strong <code>true</code> if the wave was too strong for a duck dive.
     * @return The result.
     */
    static HudResult of(TimedAction gauge, boolean strong)
    {
        final HudResult result;
        if (strong)
        {
            result = THROWN;
        }
        else if (gauge.getQuality() >= Tuning.HUD_GOOD)
        {
            result = GOOD;
        }
        else
        {
            result = gauge.getCursor() < gauge.getBest() ? EARLY : LATE;
        }
        return result;
    }

    /**
     * Check if the wave is passed, or the action done.
     * 
     * @return <code>true</code> if passed, <code>false</code> if it takes the surfer.
     */
    public boolean isPassed()
    {
        return passed;
    }
}
