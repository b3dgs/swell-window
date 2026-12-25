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
import com.b3dgs.swellwindow.surfer.TakeOffMiss;
import com.b3dgs.swellwindow.ui.ScreenTuning;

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
    /** The wave passed under the surfer: not pressed in the window. */
    UNDER(false),
    /** The wave broke on the surfer: not pressed in the window. */
    BROKE(false),
    /** Pressed in the window, but the surfer paddled too slowly for the wave. */
    SLOW(false),
    /** Pressed in the window, but the wave is too flat at that place. */
    FLAT(false),
    /** Pressed in the window, but the wave only lifts a board that floats more. */
    BOARD(false),
    /** The wave already breaks at that place: no press can catch it. */
    BREAKING(false);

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
        else if (gauge.getQuality() >= ScreenTuning.HUD_GOOD)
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
     * Get the result of a take-off that a good press does not save.
     * 
     * @param miss Why.
     * @return The result.
     */
    static HudResult of(TakeOffMiss miss)
    {
        return switch (miss)
        {
            case SLOW -> SLOW;
            case FLAT -> FLAT;
            case BOARD -> BOARD;
            case BREAKING -> BREAKING;
        };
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
