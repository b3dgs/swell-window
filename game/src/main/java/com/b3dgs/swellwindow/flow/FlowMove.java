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
package com.b3dgs.swellwindow.flow;

/**
 * The moves the player asks to the {@link Flow}. The end of a session is not one of them, since it brings what the
 * session cost: see {@link Flow#endSession}.
 */
public enum FlowMove
{
    /** From the menu, resume the saved game on its calendar. */
    CONTINUE,
    /** From the menu, start a new game on its calendar, or ask first if it replaces one. */
    NEW_GAME,
    /** From the menu, set a session without a game. */
    QUICK_SESSION,
    /** From what is set before it, play the session without a game. */
    QUICK_START,
    /** From the menu, show the options. */
    OPTIONS,
    /** From the question of the menu, start a new game that replaces the one in progress. */
    REPLACE_GAME,
    /** From the preparation, show the character. */
    CHARACTER,
    /** From the preparation, show the skills of the character. */
    SKILLS,
    /** From the preparation, show the calendar. */
    CALENDAR,
    /** From the preparation, show the equipment. */
    EQUIPMENT,
    /** From the preparation, show all the equipment owned. */
    INVENTORY,
    /** From the preparation, show the surf shop. */
    SHOP,
    /** From the preparation, show the log. */
    LOG,
    /** From the preparation, play the session of the slot chosen. */
    GO_SURFING,
    /** From the preparation, let the day pass and show the calendar. */
    NEXT_DAY,
    /** From the preparation, or from what the menu opens, go back to the menu. */
    MENU;

    /**
     * Check if the move is one of a screen.
     * 
     * @param screen The screen.
     * @return <code>true</code> if the screen has the move, even when a rule refuses it.
     */
    public boolean isFrom(FlowScreen screen)
    {
        return switch (this)
        {
            case CONTINUE, NEW_GAME, QUICK_SESSION, OPTIONS -> screen == FlowScreen.MENU;
            case REPLACE_GAME -> screen == FlowScreen.CONFIRM;
            case QUICK_START -> screen == FlowScreen.QUICK_SESSION;
            case MENU -> screen != FlowScreen.MENU && screen != FlowScreen.SESSION;
            default -> screen.isPreparation();
        };
    }
}
