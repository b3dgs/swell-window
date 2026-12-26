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

import java.time.LocalTime;

import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.input.TouchButtons;
import com.b3dgs.swellwindow.settings.TextFormat;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * The two times of a session, as they are drawn beside the button that pauses it: the time spent in it, and the time of
 * the device of the player, for who plays to know what time it is. The second one is only shown: no rule reads it. The
 * hour of the day of the game is told by its light alone.
 * 
 * @param seconds The time played since the start of the session, in whole seconds.
 * @param minutes The time of the device, in whole minutes since midnight.
 */
public record HudClock(int seconds, int minutes)
{
    /** Characters of the longest time: an hour or more. */
    private static final int LONGEST = 7;
    /** Space from a time to the next one under it. */
    static final int PITCH = 34;
    /** Width of the panel. */
    private static final int WIDTH = 2 * HudStyle.PADDING
                                     + ScreenLayout.ICON
                                     + ScreenLayout.GAP
                                     + LONGEST * ScreenLayout.FONT_WIDTH * ScreenLayout.SCALE;
    /** The panel, between the hints and the button that pauses. */
    static final ScreenArea PANEL = new ScreenArea(TouchButtons.PAUSE.x() - ScreenTuning.HUD_MARGIN - WIDTH,
                                                   ScreenTuning.HUD_MARGIN,
                                                   WIDTH,
                                                   2 * HudStyle.TOP + ScreenLayout.ICON + PITCH + 2);
    /** Seconds in a minute, and minutes in an hour. */
    private static final int SIXTY = 60;
    /** Least value written with two digits without a zero before it. */
    private static final int TWO_DIGITS = 10;

    /**
     * Get the times.
     * 
     * @param played The time played since the start of the session, in seconds.
     * @param now The time of the device.
     * @return The times.
     */
    static HudClock of(double played, LocalTime now)
    {
        return new HudClock((int) played, now.getHour() * SIXTY + now.getMinute());
    }

    /**
     * Get the time spent in the session.
     * 
     * @return The minutes and the seconds, after the hours once there is one.
     */
    public String getSpent()
    {
        final int hours = seconds / Calendar.SECONDS_PER_HOUR;
        final int left = seconds / SIXTY % SIXTY;
        final String start = hours == 0 ? Integer.toString(left) : hours + ":" + pad(left);
        return start + ':' + pad(seconds % SIXTY);
    }

    /**
     * Get the time of the device.
     * 
     * @return The hours and the minutes, on 24 hours in every language, as in the calendar.
     */
    public String getNow()
    {
        return TextFormat.clock((double) minutes * SIXTY);
    }

    /**
     * Write a number with two digits.
     * 
     * @param value The number, from 0 to 59.
     * @return The text.
     */
    private static String pad(int value)
    {
        return value < TWO_DIGITS ? "0" + value : Integer.toString(value);
    }
}
