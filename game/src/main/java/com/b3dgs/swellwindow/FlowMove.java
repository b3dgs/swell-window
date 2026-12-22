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
package com.b3dgs.swellwindow;

/**
 * The moves the player asks to the {@link Flow}. The end of a session is not one of them, since it brings what the
 * session cost: see {@link Flow#endSession(CareerCost)}.
 */
public enum FlowMove
{
    /** From the menu, resume the saved game on its calendar. */
    CONTINUE(true),
    /** From the menu, start a new game on its calendar. */
    NEW_GAME(true),
    /** From the menu, play a session without a game. */
    QUICK_SESSION(true),
    /** From the menu, show the options. */
    OPTIONS(true),
    /** From the preparation, show the character. */
    CHARACTER(false),
    /** From the preparation, show the calendar. */
    CALENDAR(false),
    /** From the preparation, show the equipment. */
    EQUIPMENT(false),
    /** From the preparation, play the session of the slot chosen. */
    GO_SURFING(false),
    /** From the preparation, let the day pass and show the calendar. */
    NEXT_DAY(false),
    /** From the preparation or from the options, go back to the menu. */
    MENU(false);

    /** <code>true</code> for a move of the menu, <code>false</code> for one of the preparation. */
    private final boolean menu;

    /**
     * Create a move.
     * 
     * @param menu <code>true</code> for a move of the menu, <code>false</code> for one of the preparation.
     */
    FlowMove(boolean menu)
    {
        this.menu = menu;
    }

    /**
     * Check if the move is one of a screen.
     * 
     * @param screen The screen.
     * @return <code>true</code> if the screen has the move, even when a rule refuses it.
     */
    public boolean isFrom(FlowScreen screen)
    {
        final boolean from;
        if (menu)
        {
            from = screen == FlowScreen.MENU;
        }
        else
        {
            from = screen.isPreparation() || this == MENU && screen == FlowScreen.OPTIONS;
        }
        return from;
    }
}
