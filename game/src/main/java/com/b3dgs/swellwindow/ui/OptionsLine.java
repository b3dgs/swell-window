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
package com.b3dgs.swellwindow.ui;

import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/**
 * A line of the {@code OptionsScreen}: something to choose among a few names.
 * 
 * @param id The identifier of its widget, and the end of the key of its name.
 * @param icon The name of its icon.
 * @param names The names of the choices, in the language of the player.
 * @param chosen Gives the rank of the current choice.
 * @param choose Chooses a rank.
 */
public record OptionsLine(String id, String icon, List<String> names, IntSupplier chosen, IntConsumer choose)
{
    /**
     * Get the current choice.
     * 
     * @return Its name.
     */
    public String getName()
    {
        return names.get(chosen.getAsInt());
    }
}
