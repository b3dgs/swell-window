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

import com.b3dgs.lionengine.graphics.AtlasLoader;
import com.b3dgs.lionengine.graphics.ImageAtlas;
import com.b3dgs.lionengine.graphics.ImageCache;
import com.b3dgs.lionengine.graphics.SheetGroup;
import com.b3dgs.lionengine.graphics.SheetLoader;
import com.b3dgs.lionengine.graphics.SpriteSheet;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;

/**
 * The sheets of the screens, whose pictures have a name.
 */
public enum ScreenSheet
{
    /** The icons. */
    ICONS("ui/icons-32"),
    /** The small icons, of the same names. */
    SMALL_ICONS("ui/icons-16"),
    /** The tabs. */
    TABS("ui/tabs"),
    /** The days of the calendar. */
    DAYS("ui/days"),
    /** The boards. */
    BOARDS("ui/boards"),
    /** The small pictures of all the pieces of equipment. */
    GEAR("ui/gear"),
    /** The pieces of equipment that are not boards, as they are drawn to be shown at the scale of the frames. */
    GEAR_LARGE("ui/gear-large"),
    /** The clock of the day that passes, without its hands. */
    CLOCK("ui/clock"),
    /** The hands of the clock, for each step of their turn. */
    CLOCK_HANDS("ui/clock-hands"),
    /** The parts of the round gauges of a session. */
    RINGS("ui/rings"),
    /** The dial of the compass of a session, by the side of the wind. */
    COMPASS("ui/compass"),
    /** The marks of the compass, by the direction of the wind and of the waves. */
    COMPASS_MARKS("ui/compass-marks"),
    /** The take-off and the manoeuvres. */
    RIDE("ride/manoeuvres");

    /** The images of the sheets, packed. */
    private static final ResourceKey ATLAS = new ResourceKey("atlas/ui.json");

    /** The definition file. */
    private final ResourceKey key;

    /**
     * Create a sheet.
     * 
     * @param name The name of its file, with its folder and without its extension.
     */
    ScreenSheet(String name)
    {
        key = new ResourceKey(name + ".json");
    }

    /**
     * Get the sheet to draw from at a scale: a picture made larger has the pixels of the others, it is another drawing.
     * 
     * @param scale The scale asked.
     * @return The sheet, with cells of the same size.
     */
    ScreenSheet at(float scale)
    {
        return this == GEAR && scale > 1.0F ? GEAR_LARGE : this;
    }

    /**
     * Load the images of all the sheets, packed, before the sheets.
     * 
     * @param resources The resources of the game.
     * @param images The images of the screens.
     * @return The images, to release.
     */
    static ImageAtlas loadAtlas(Resources resources, ImageCache images)
    {
        return new AtlasLoader(resources).load(images, ATLAS);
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
