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
package com.b3dgs.swellwindow.screen.calendar;

import java.util.Optional;

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.swellwindow.career.CareerDay;
import com.b3dgs.swellwindow.career.CareerSlot;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.forecast.Forecast;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenFrame;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenSheet;
import com.b3dgs.swellwindow.ui.ScreenTuning;
import com.b3dgs.swellwindow.weather.Weather;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * Shows the four slots of a day of the calendar, a row each: the swell, the wind, the temperatures, the tide, whether
 * a session can start, and the rating.
 */
public final class CalendarScreenSlots
{
    /** The icon of waves that break farther out than the player can go, in place of the rating. */
    public static final String TOO_BIG = "warning";
    /** Start of the names of the icons of the wind. */
    private static final String WIND = "wind-";
    /** Top of the icons over the columns. */
    private static final int HEADER_TOP = 118;
    /** Top of the first row. */
    private static final int ROW_TOP = 156;
    /** Space from a row to the next. */
    private static final int ROW_PITCH = 43;
    /** Height of a row. */
    private static final int ROW_HEIGHT = 42;
    /** Left of the icon of the slot. */
    private static final int SLOT_LEFT = 52;
    /** Width of the name of the slot. */
    private static final int NAME_WIDTH = 170;
    /** Left of the height of the swell. */
    private static final int HEIGHT_LEFT = CalendarScreenColumn.SWELL_HEIGHT.getLeft();
    /** Left of the period of the swell. */
    private static final int PERIOD_LEFT = CalendarScreenColumn.SWELL_PERIOD.getLeft();
    /** Left of the direction of the swell. */
    private static final int SWELL_LEFT = CalendarScreenColumn.SWELL_DIRECTION.getLeft();
    /** Left of the strength of the wind. */
    private static final int STRENGTH_LEFT = CalendarScreenColumn.WIND.getLeft();
    /** Left of the direction of the wind. */
    private static final int WIND_LEFT = 522;
    /** Left of the side of the wind. */
    private static final int SIDE_LEFT = 558;
    /** Left of the speed of the wind. */
    private static final int SPEED_LEFT = 598;
    /** Left of the temperature of the air. */
    private static final int AIR_LEFT = CalendarScreenColumn.AIR_TEMPERATURE.getLeft();
    /** Left of the temperature of the water. */
    private static final int WATER_LEFT = CalendarScreenColumn.WATER_TEMPERATURE.getLeft();
    /** Left of the way of the tide. */
    private static final int TIDE_LEFT = CalendarScreenColumn.TIDE_LEVEL.getLeft();
    /** Left of the height of the tide. */
    private static final int LEVEL_LEFT = 936;
    /** Left of the mark of a session allowed or refused, or of an uncertain forecast. */
    private static final int MARK_LEFT = CalendarScreenColumn.SESSION.getLeft();
    /** Left of the rating. */
    private static final int RATING_LEFT = CalendarScreenColumn.RATING.getLeft();
    /** Space from a pip to the next. */
    private static final int RATING_PITCH = 28;
    /** Width of the rating. */
    private static final int RATING_WIDTH = 148;
    /** Width of a number of up to four characters with its unit. */
    private static final int WIDE = 84;
    /** Width of a number of up to four characters. */
    private static final int NARROW = 68;
    /** A wind faster than any of the model, in knots: its text gives the width of the speeds in each unit. */
    private static final double SPEED_MAX = 99.0;
    /** The directions an arrow points to, clockwise from the ocean. */
    private static final String[] ARROWS =
    {
        "north", "north-east", "east", "south-east", "south", "south-west", "west", "north-west"
    };
    /** Angle from an arrow to the next, in degrees. */
    private static final double ARROW_ANGLE = 45.0;

    /** The texts. */
    private final ScreenTexts texts;

    /**
     * Create the view.
     * 
     * @param texts The texts.
     */
    public CalendarScreenSlots(ScreenTexts texts)
    {
        super();
        this.texts = texts;
    }

    /**
     * Get the place of a slot.
     * 
     * @param rank The rank of the slot.
     * @return The place.
     */
    public static ScreenArea area(int rank)
    {
        return new ScreenArea(ScreenLayout.LEFT, ROW_TOP + rank * ROW_PITCH, ScreenLayout.WIDTH, ROW_HEIGHT);
    }

    /**
     * Find the column whose icon is at a place.
     * 
     * @param x The horizontal place.
     * @param y The vertical place.
     * @return The column, empty out of the line of the icons.
     */
    public static Optional<CalendarScreenColumn> column(double x, double y)
    {
        return y >= HEADER_TOP && y < ROW_TOP ? CalendarScreenColumn.at(x) : Optional.empty();
    }

    /**
     * Get the time of the conditions of a forecast.
     * 
     * @param forecast The forecast.
     * @return The middle of its slot, in seconds.
     */
    private static double getTime(Forecast forecast)
    {
        return Weather.middle(forecast.day(), forecast.slot());
    }

    /**
     * Check if the tide rises during the slot of a forecast.
     * 
     * @param forecast The forecast.
     * @return <code>true</code> if it rises in the middle of the slot.
     */
    public static boolean isRising(Forecast forecast)
    {
        return Tide.isRising(getTime(forecast));
    }

    /**
     * Get the arrow of what comes from a direction.
     * 
     * @param direction The direction it comes from, in degrees from the ocean, positive to the right.
     * @return The name of the icon, that points to where it goes.
     */
    public static String arrow(double direction)
    {
        final int rank = (int) Math.round(direction / ARROW_ANGLE) + ARROWS.length / 2;
        return "arrow-" + ARROWS[Math.floorMod(rank, ARROWS.length)];
    }

    /**
     * Compose the slots of a day.
     * 
     * @param target What is shown.
     * @param day The day.
     * @param chosen The slot chosen, <code>null</code> to show a forecast.
     */
    public void compose(ScreenCanvas target, CareerDay day, Slot chosen)
    {
        target.text(texts.get(chosen == null ? "calendar.forecast" : "calendar.today"),
                    new ScreenArea(SLOT_LEFT,
                                   HEADER_TOP,
                                   ScreenLayout.ICON + ScreenLayout.GAP + NAME_WIDTH,
                                   ScreenLayout.ICON),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
        header(target, CalendarScreenColumn.SWELL_HEIGHT, HEIGHT_LEFT, WIDE);
        header(target, CalendarScreenColumn.SWELL_PERIOD, PERIOD_LEFT, NARROW);
        header(target, CalendarScreenColumn.SWELL_DIRECTION, SWELL_LEFT, ScreenLayout.ICON);
        header(target, CalendarScreenColumn.WIND, WIND_LEFT, ScreenLayout.ICON);
        header(target, CalendarScreenColumn.AIR_TEMPERATURE, AIR_LEFT, NARROW);
        header(target, CalendarScreenColumn.WATER_TEMPERATURE, WATER_LEFT, NARROW);
        header(target, CalendarScreenColumn.TIDE_LEVEL, TIDE_LEFT, LEVEL_LEFT + WIDE - TIDE_LEFT);
        header(target, CalendarScreenColumn.SESSION, MARK_LEFT, ScreenLayout.ICON);
        header(target, CalendarScreenColumn.RATING, RATING_LEFT, RATING_WIDTH);
        for (final CareerSlot slot : day.slots())
        {
            composeSlot(target, slot, chosen);
        }
    }

    /**
     * Compose the icon over a column.
     * 
     * @param target What is shown.
     * @param column The column.
     * @param left The left of what the icon is over.
     * @param width The width of what the icon is over.
     */
    private static void header(ScreenCanvas target, CalendarScreenColumn column, int left, int width)
    {
        target.icon(column.getIcon(), left + (width - ScreenLayout.ICON) / 2, HEADER_TOP);
    }

    /**
     * Compose a slot.
     * 
     * @param target What is shown.
     * @param slot The slot.
     * @param chosen The slot chosen, <code>null</code> to show a forecast.
     */
    private void composeSlot(ScreenCanvas target, CareerSlot slot, Slot chosen)
    {
        final Forecast forecast = slot.forecast();
        final ScreenArea area = area(slot.slot().ordinal());
        final int top = area.y();
        final int tint = slot.past() ? ScreenLayout.FAINT : ScreenLayout.INK;
        target.frame(getFrame(slot, chosen), area);
        icon(target, "slot-" + ScreenTexts.id(slot.slot()), SLOT_LEFT, slot);
        target.text(texts.get("slot", slot.slot()),
                    new ScreenArea(SLOT_LEFT + ScreenLayout.ICON + ScreenLayout.GAP, top, NAME_WIDTH, ROW_HEIGHT),
                    TextAlign.LEFT,
                    tint);
        final Swell swell = forecast.swell();
        value(target, texts.height(swell.height()), new ScreenArea(HEIGHT_LEFT, top, WIDE, 0), tint);
        value(target, texts.unit("seconds", swell.period(), 0), new ScreenArea(PERIOD_LEFT, top, NARROW, 0), tint);
        icon(target, arrow(swell.direction()), SWELL_LEFT, slot);
        final Wind wind = forecast.wind();
        icon(target, WIND + ScreenTexts.id(wind.strength()), STRENGTH_LEFT, slot);
        icon(target, arrow(wind.direction()), WIND_LEFT, slot);
        icon(target, WIND + ScreenTexts.id(wind.side()), SIDE_LEFT, slot);
        value(target, texts.wind(wind.speed()), new ScreenArea(SPEED_LEFT, top, getSpeedWidth(), 0), tint);
        value(target, texts.temperature(forecast.air()), new ScreenArea(AIR_LEFT, top, NARROW, 0), tint);
        value(target, texts.temperature(forecast.water()), new ScreenArea(WATER_LEFT, top, NARROW, 0), tint);
        icon(target, isRising(forecast) ? "tide-rising" : "tide-falling", TIDE_LEFT, slot);
        value(target,
              texts.height(Tide.height(Tide.level(getTime(forecast)))),
              new ScreenArea(LEVEL_LEFT, top, WIDE, 0),
              tint);
        composeState(target, slot, chosen == null);
    }

    /**
     * Get the width of the speeds, so that they stay beside the icons of the wind in every unit.
     * 
     * @return The width of the longest, in pixels.
     */
    private int getSpeedWidth()
    {
        return texts.wind(SPEED_MAX).length() * ScreenLayout.FONT_WIDTH * ScreenLayout.SCALE;
    }

    /**
     * Compose the end of a row: whether a session can start, or how sure the forecast is, then the rating. The word of
     * a past slot takes the place of its rating.
     * 
     * @param target What is shown.
     * @param slot The slot.
     * @param ahead <code>true</code> for a day ahead.
     */
    private void composeState(ScreenCanvas target, CareerSlot slot, boolean ahead)
    {
        final int top = area(slot.slot().ordinal()).y();
        if (slot.past())
        {
            target.text(texts.get("slot.past"),
                        new ScreenArea(RATING_LEFT, top, RATING_WIDTH, ROW_HEIGHT),
                        TextAlign.LEFT,
                        ScreenLayout.FAINT);
        }
        else
        {
            composeRating(target, slot, top);
            if (!ahead)
            {
                icon(target, slot.allowed() ? "day-free" : "day-blocked", MARK_LEFT, slot);
            }
            else if (slot.forecast().lead() > Tuning.SCREEN_FAIR_DAYS)
            {
                icon(target, "forecast-uncertain", MARK_LEFT, slot);
            }
        }
    }

    /**
     * Compose the rating of a slot, or the sign of waves too big for the player.
     * 
     * @param target What is shown.
     * @param slot The slot.
     * @param top The top of its row.
     */
    private static void composeRating(ScreenCanvas target, CareerSlot slot, int top)
    {
        if (slot.tooBig())
        {
            icon(target, TOO_BIG, RATING_LEFT, slot);
        }
        else
        {
            target.rating(ScreenSheet.ICONS, slot.forecast().rating(), RATING_LEFT, top + iconMargin(), RATING_PITCH);
        }
    }

    /**
     * Get the frame of a slot.
     * 
     * @param slot The slot.
     * @param chosen The slot chosen, <code>null</code> to show a forecast.
     * @return The frame.
     */
    private static ScreenFrame getFrame(CareerSlot slot, Slot chosen)
    {
        final ScreenFrame frame;
        if (slot.past())
        {
            frame = ScreenFrame.BUTTON_DISABLED;
        }
        else if (slot.slot() == chosen)
        {
            frame = ScreenFrame.SELECTED;
        }
        else
        {
            frame = ScreenFrame.INSET;
        }
        return frame;
    }

    /**
     * Get the space over an icon in a row.
     * 
     * @return The space, in pixels.
     */
    private static int iconMargin()
    {
        return (ROW_HEIGHT - ScreenLayout.ICON) / 2;
    }

    /**
     * Compose an icon of a row, faint in a past slot.
     * 
     * @param target What is shown.
     * @param name The name of the icon.
     * @param left The left.
     * @param slot The slot.
     */
    private static void icon(ScreenCanvas target, String name, int left, CareerSlot slot)
    {
        target.picture(ScreenSheet.ICONS,
                       name,
                       left,
                       area(slot.slot().ordinal()).y() + iconMargin(),
                       slot.past() ? ScreenTuning.SCREEN_FAINT : 1.0F);
    }

    /**
     * Compose a number of a row, on the right of its column.
     * 
     * @param target What is shown.
     * @param text The number.
     * @param column The left, the top and the width.
     * @param tint The color.
     */
    private static void value(ScreenCanvas target, String text, ScreenArea column, int tint)
    {
        target.text(text,
                    new ScreenArea(column.x(), column.y(), column.width(), ROW_HEIGHT),
                    TextAlign.RIGHT,
                    tint);
    }
}
