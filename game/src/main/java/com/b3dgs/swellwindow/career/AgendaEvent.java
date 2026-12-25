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

import java.util.ArrayList;
import java.util.List;

/**
 * The random events of the {@link Agenda}, each with a name for the player (REQ-04). The list is PROPOSED, by the
 * polish run of 2026-12-24.
 */
public enum AgendaEvent
{
    /** A meal with the family. */
    FAMILY(true),
    /** A friend that moves and asks for help. */
    MOVING(true),
    /** A leak of water at home. */
    LEAK(true),
    /** A cold. */
    ILLNESS(true),
    /** The work place is closed. */
    CLOSED(false),
    /** A power cut at work. */
    POWER_CUT(false),
    /** A day given by the boss. */
    GIFT(false);

    /** If it blocks a free day. */
    private final boolean blocking;

    /**
     * Create an event.
     * 
     * @param blocking <code>true</code> if it blocks a free day, <code>false</code> if it frees a work day.
     */
    AgendaEvent(boolean blocking)
    {
        this.blocking = blocking;
    }

    /**
     * Check what it changes.
     * 
     * @return <code>true</code> if it blocks a free day, <code>false</code> if it frees a work day.
     */
    public boolean isBlocking()
    {
        return blocking;
    }

    /**
     * Get the events that change a day the same way.
     * 
     * @param blocking <code>true</code> for those that block a free day.
     * @return The events.
     */
    static List<AgendaEvent> getAll(boolean blocking)
    {
        final List<AgendaEvent> events = new ArrayList<>(List.of(values()));
        events.removeIf(event -> event.blocking != blocking);
        return events;
    }
}
