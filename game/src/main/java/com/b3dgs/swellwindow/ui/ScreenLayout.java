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

/**
 * The places and the sizes of the screens of the menu and of the preparation, in pixels of the logical frame, and their
 * colors. An image of a sheet is drawn at its size, a frame and a text at {@link #SCALE}.
 */
public final class ScreenLayout
{
    /** Scale of the texts and of the frames. */
    public static final int SCALE = 2;
    /** Width of a character of the font image. */
    public static final int FONT_WIDTH = 8;
    /** Height of a character of the font image. */
    static final int FONT_HEIGHT = 12;
    /** Height of a line of text. */
    public static final int LINE = FONT_HEIGHT * SCALE;
    /** Side of an icon. */
    public static final int ICON = 32;
    /** Side of a small icon. */
    public static final int ICON_SMALL = 16;
    /** Space between an icon and its text. */
    public static final int GAP = 10;
    /** Space between the edge of a bar and what it holds. */
    public static final int PADDING = 12;
    /** Space between a widget and the edge of the frame that shows it has the focus. */
    public static final int FOCUS_MARGIN = 6;

    /** Color of the shade over the beach. */
    static final int SHADE = 0xFF0F2C50;
    /** Color of a text on a light ground. */
    public static final int INK = 0xFF222C4E;
    /** Color of a text on a dark ground. */
    public static final int LIGHT = 0xFFFAFDFC;
    /** Color of a text of what is refused or past, 4.5 times apart from a button that is off as any text is. */
    public static final int FAINT = 0xFF5E4838;
    /** Color of a text that warns, on a panel or on an area of it, never on a button. */
    public static final int WARNING = 0xFFB03432;
    /** Color of the edge of a gauge. */
    public static final int GAUGE_EDGE = 0xFF584236;
    /** Color of the empty part of a gauge. */
    public static final int GAUGE_EMPTY = 0xFFDBC18D;
    /** Color of the full part of a gauge. */
    static final int GAUGE_FULL = 0xFF3EA9A5;

    /** Left of what the panel of the preparation holds. */
    public static final int LEFT = 40;
    /** Width of what the panel of the preparation holds. */
    public static final int WIDTH = 1200;
    /** Right of what the panel of the preparation holds. */
    public static final int RIGHT = LEFT + WIDTH;
    /** Top of the first title of the preparation. */
    public static final int TITLE_TOP = 80;
    /** Height of a title. */
    public static final int TITLE_HEIGHT = 38;
    /** Top of the line that says what the session is or why it is refused. */
    public static final int STATUS_TOP = 584;
    /** Height of a line of information. */
    public static final int STATUS_HEIGHT = 42;
    /** Top of the buttons of the preparation. */
    public static final int BUTTON_TOP = 638;
    /** Height of the buttons of the preparation. */
    public static final int BUTTON_HEIGHT = 48;

    /**
     * Private constructor.
     */
    private ScreenLayout()
    {
        throw new UnsupportedOperationException();
    }
}
