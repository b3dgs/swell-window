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
package com.b3dgs.swellwindow.settings;

import java.util.Locale;

/**
 * The language of the texts, chosen in the options: the one of the system, or one of {@link Strings#LANGUAGES}, in
 * their order.
 */
public enum Language
{
    /** The one of the system, or the reference one when the game does not have it. */
    SYSTEM,
    /** English. */
    EN,
    /** French. */
    FR,
    /** Spanish. */
    ES,
    /** German. */
    DE,
    /** Portuguese. */
    PT,
    /** Italian. */
    IT;

    /**
     * Get the code of the language to load.
     * 
     * @param system The code of the language of the system.
     * @return The code, for {@link Strings#load}.
     */
    public String getCode(String system)
    {
        return this == SYSTEM ? system : name().toLowerCase(Locale.ROOT);
    }
}
