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
 * The screens of the {@link Flow}.
 */
public enum FlowScreen
{
    /** The menu. */
    MENU,
    /** The question asked in the menu before a new game replaces the one in progress. */
    CONFIRM,
    /** The options. */
    OPTIONS,
    /** What the player sets before a quick session. */
    QUICK_SESSION,
    /** Preparation: the character. */
    CHARACTER,
    /** Preparation: the skills of the character by field, beside it. */
    SKILLS,
    /** Preparation: the calendar. */
    CALENDAR,
    /** Preparation: the equipment taken to the next session. */
    EQUIPMENT,
    /** Preparation: all the equipment owned, beside the one taken. */
    INVENTORY,
    /** Preparation: the surf shop, beside the equipment. */
    SHOP,
    /** Preparation: the log of the sessions. */
    LOG,
    /** The session. */
    SESSION;

    /**
     * Check if the screen is one of the preparation, which all have the same moves.
     * 
     * @return <code>true</code> for the character, its skills, the calendar, the equipment, the inventory, the surf
     *         shop and the log.
     */
    public boolean isPreparation()
    {
        return switch (this)
        {
            case CHARACTER, SKILLS, CALENDAR, EQUIPMENT, INVENTORY, SHOP, LOG -> true;
            default -> false;
        };
    }
}
