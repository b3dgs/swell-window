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

import com.b3dgs.swellwindow.common.Tuning;

/**
 * The places of what always shows in a session, in pixels of the logical frame, for the parts that come and go to stay
 * clear of them: the gauges at the bottom left, the compass at the top right with the button that pauses on its left,
 * and the conditions at the bottom right, where a touch screen has its buttons instead (REQ-17; chosen by the owner).
 */
public final class ScreenPlaces
{
    /** Size of a cell of the gauges. */
    private static final int RING = 72;
    /** Space from a gauge to the next one. */
    public static final int RING_PITCH = 76;
    /** Number of gauges. */
    private static final int RINGS = 4;
    /** The gauges of the body. They take no touch: a finger on them leads the player. */
    public static final ScreenArea RINGS_AREA =
            new ScreenArea(ScreenTuning.HUD_MARGIN,
                           Tuning.VIEW_HEIGHT - ScreenTuning.HUD_MARGIN - RING,
                           (RINGS - 1) * RING_PITCH + RING,
                           RING);
    /** Diameter of the dial of the compass. */
    private static final int DIAL = 132;
    /** Top of the dial: the mark of the waves is over it. */
    private static final int DIAL_TOP = 48;
    /** The dial of the compass. */
    public static final ScreenArea COMPASS =
            new ScreenArea(Tuning.VIEW_WIDTH - ScreenTuning.HUD_MARGIN - DIAL, DIAL_TOP, DIAL, DIAL);
    /** The button that pauses the session. */
    public static final ScreenArea PAUSE =
            new ScreenArea(COMPASS.x() - ScreenTuning.HUD_MARGIN - ScreenTuning.SCREEN_PAUSE_BUTTON,
                           ScreenTuning.HUD_MARGIN,
                           ScreenTuning.SCREEN_PAUSE_BUTTON,
                           ScreenTuning.SCREEN_PAUSE_BUTTON);
    /** The button that looks at the sea from the sand. */
    public static final ScreenArea LOOK =
            new ScreenArea(PAUSE.x() - ScreenTuning.HUD_BUTTON_GAP - ScreenTuning.SCREEN_PAUSE_BUTTON,
                           ScreenTuning.HUD_MARGIN,
                           ScreenTuning.SCREEN_PAUSE_BUTTON,
                           ScreenTuning.SCREEN_PAUSE_BUTTON);
    /** Height of the panel of the conditions. */
    public static final int CONDITIONS_HEIGHT = 84;
    /** Width of that panel with the longest texts, a wind of two digits in kilometers per hour. */
    private static final int CONDITIONS_WIDTH = 296;
    /** The most the conditions cover, from the right. */
    public static final ScreenArea CONDITIONS =
            new ScreenArea(Tuning.VIEW_WIDTH - ScreenTuning.HUD_MARGIN - CONDITIONS_WIDTH,
                           Tuning.VIEW_HEIGHT - ScreenTuning.HUD_MARGIN - CONDITIONS_HEIGHT,
                           CONDITIONS_WIDTH,
                           CONDITIONS_HEIGHT);

    /**
     * Private constructor.
     */
    private ScreenPlaces()
    {
        throw new UnsupportedOperationException();
    }
}
