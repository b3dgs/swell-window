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
package com.b3dgs.swellwindow.hud;

import com.b3dgs.swellwindow.scene.HudGauge;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenLayout;

/**
 * What the parts of the interface of the session have in common: their colors, their spaces and their cursor.
 */
final class HudStyle
{
    /** Color of a bar without anything. */
    static final int EMPTY = 0xFF0F2C50;
    /** Color of the edges. */
    static final int EDGE = ScreenLayout.INK;
    /** Color of the texts, of the cursor and of the flashes. */
    static final int BRIGHT = ScreenLayout.LIGHT;
    /** Color of what goes well: a window, a good result. */
    static final int GOOD = 0xFF7BE08A;
    /** Color of the best moment, and of the burst. */
    static final int BEST = 0xFFFFCF4D;
    /** Color of a wave too strong. */
    static final int STRONG = 0xFFF0943F;
    /** Color of what goes wrong: a wave missed, little endurance, no burst. */
    static final int BAD = 0xFFF26158;
    /** Color of a text that warns, paler than its bars: 4.5 is the least contrast of a text with its panel. */
    static final int STRONG_TEXT = 0xFFFFB061;
    /** Color of a text of what goes wrong, paler than its bars for the same reason. */
    static final int BAD_TEXT = 0xFFFFA8A0;
    /** Space between a panel and what it holds. */
    static final int PADDING = HudGauge.PADDING;
    /** Space over what a panel holds. Its lower edge is larger. */
    static final int TOP = 8;
    /** Height of a bar. */
    static final int BAR = 20;
    /** Height of the cursor and of the best moment over a bar, and under it. */
    static final int OVER = 4;
    /** Icon of the sprint. */
    static final String PADDLE = "paddle";
    /** Half of the width of the cursor. */
    private static final int CURSOR = 5;

    /**
     * Get the place of a notch over a bar: thin, and a little out of it on both sides.
     * 
     * @param place The middle of the notch, in the frame.
     * @param top The top of the bar.
     * @param height The height of the bar.
     * @return The place of the notch.
     */
    static ScreenArea getNotch(int place, int top, int height)
    {
        return new ScreenArea(place - OVER / 2, top - OVER, OVER, height + 2 * OVER);
    }

    /**
     * Compose the cursor of a bar.
     * 
     * @param target What is drawn.
     * @param place The middle of the cursor, in the frame.
     * @param top The top of the bar.
     */
    static void composeCursor(ScreenCanvas target, int place, int top)
    {
        final ScreenArea cursor = new ScreenArea(place - CURSOR, top - OVER, 2 * CURSOR, BAR + 2 * OVER);
        target.fill(cursor, EDGE);
        target.fill(cursor.inset(2), BRIGHT);
    }

    /**
     * Private constructor.
     */
    private HudStyle()
    {
        throw new UnsupportedOperationException();
    }
}
