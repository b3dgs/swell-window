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

/**
 * The random events of the {@link Agenda}. Their list is TO BE DEFINED: a single one for now, that stands for any.
 */
public enum AgendaEvent
{
    /** Something unexpected: it blocks a free day, or frees a work day. */
    UNEXPECTED("unexpected");

    /** The identifier. */
    private final String id;

    /**
     * Create an event.
     * 
     * @param id The identifier.
     */
    AgendaEvent(String id)
    {
        this.id = id;
    }

    /**
     * Get the identifier, for the screens to name the event.
     * 
     * @return The identifier, in lower case.
     */
    public String getId()
    {
        return id;
    }
}
