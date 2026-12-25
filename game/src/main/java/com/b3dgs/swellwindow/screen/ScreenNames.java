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
package com.b3dgs.swellwindow.screen;

import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * Tells names on a line in turn, for a player on the keys that no pointer tells them to: first what the line says by
 * itself, long enough to be read, then each name.
 */
final class ScreenNames
{
    /** The rank of what the line says by itself. */
    static final int NONE = -1;

    /** The number of names. */
    private final int count;
    /** The time since the line says something by itself, in seconds. */
    private double time;

    /**
     * Create the turn.
     * 
     * @param count The number of names.
     */
    private ScreenNames(int count)
    {
        super();
        this.count = count;
    }

    /**
     * Get the turn of some names.
     * 
     * @param count The number of names, 0 to tell none.
     * @return The turn, at its start.
     */
    static ScreenNames of(int count)
    {
        return new ScreenNames(count);
    }

    /**
     * Go on for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @return <code>true</code> if the line changes.
     */
    boolean update(double stepSeconds)
    {
        final int last = getRank();
        time += stepSeconds;
        if (time >= ScreenTuning.SCREEN_NAMES_WAIT + count * ScreenTuning.SCREEN_NAMES_SECONDS)
        {
            time = 0.0;
        }
        return getRank() != last;
    }

    /**
     * Start again with what the line says by itself: it is new.
     */
    void reset()
    {
        time = 0.0;
    }

    /**
     * Get the rank of the name to tell.
     * 
     * @return The rank, {@link #NONE} for what the line says by itself.
     */
    int getRank()
    {
        final double told = time - ScreenTuning.SCREEN_NAMES_WAIT;
        return told < 0.0 || count == 0 ? NONE
                                        : Math.min(count - 1, (int) (told / ScreenTuning.SCREEN_NAMES_SECONDS));
    }
}
