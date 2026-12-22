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

import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;

/**
 * The sheets of the screens, whose pictures have a name.
 */
enum ScreenSheet
{
    /** The icons. */
    ICONS("icons-32"),
    /** The small icons, of the same names. */
    SMALL_ICONS("icons-16"),
    /** The tabs. */
    TABS("tabs"),
    /** The days of the calendar. */
    DAYS("days"),
    /** The boards. */
    BOARDS("boards"),
    /** The suits. */
    SUITS("wetsuits");

    /** The definition file. */
    private final ResourceKey key;

    /**
     * Create a sheet.
     * 
     * @param name The name of its file, without its folder nor its extension.
     */
    ScreenSheet(String name)
    {
        key = new ResourceKey("ui/" + name + ".json");
    }

    /**
     * Load the sheet.
     * 
     * @param resources The resources of the game.
     * @param group The group that owns the image.
     * @return The sheet.
     */
    SpriteSheet load(Resources resources, SheetGroup group)
    {
        return new SheetLoader(resources).load(group, key);
    }
}
