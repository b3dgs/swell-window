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

import java.util.List;

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.swellwindow.career.CareerDay;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.forecast.BreezeWindow;
import com.b3dgs.swellwindow.forecast.Forecast;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenLayout;
import com.b3dgs.swellwindow.ui.ScreenSheet;

/**
 * Shows today and the days ahead, a cell each: the day of the week and of the month, the availability, the best slot of
 * the day, and the mark of a forecast that is only a trend.
 */
public final class CalendarScreenDays
{
    /** Left of the first cell. */
    private static final int LEFT = 49;
    /** Top of the cells. */
    private static final int TOP = 380;
    /** Space from a cell to the next. */
    private static final int PITCH = 109;
    /** Width of a cell. */
    private static final int WIDTH = 92;
    /** Height of a cell. */
    private static final int HEIGHT = 140;
    /** Space on the left of what a cell holds. */
    private static final int MARGIN = 6;
    /** Width of the day of the week and of the height of the swell. */
    private static final int TEXT_WIDTH = 50;
    /** Width of the day of the month. */
    private static final int DATE_WIDTH = 48;
    /** Scale of the day of the month. */
    private static final int DATE_SCALE = 3;
    /** Top of the day of the month in a cell. */
    private static final int DATE_TOP = 34;
    /** Height of the day of the month. */
    private static final int DATE_HEIGHT = 36;
    /** Top of the swell in a cell. */
    private static final int SWELL_TOP = 77;
    /** Left of the side of the wind in a cell. */
    private static final int WIND_LEFT = 55;
    /** Top of the rating in a cell. */
    private static final int RATING_TOP = 116;
    /** Left of the mark of a trend in a cell. */
    private static final int TREND_LEFT = 70;
    /** Top of the mark of a trend in a cell. */
    private static final int TREND_TOP = 7;

    /** The texts. */
    private final ScreenTexts texts;

    /**
     * Create the view.
     * 
     * @param texts The texts.
     */
    public CalendarScreenDays(ScreenTexts texts)
    {
        super();
        this.texts = texts;
    }

    /**
     * Get the place of a day.
     * 
     * @param rank The rank of the day, 0 for today.
     * @return The place.
     */
    public static ScreenArea area(int rank)
    {
        return new ScreenArea(LEFT + rank * PITCH, TOP, WIDTH, HEIGHT);
    }

    /**
     * Compose the days.
     * 
     * @param target What is shown.
     * @param days The days, today first.
     * @param focused The rank of the day that has the focus, -1 if none.
     */
    public void compose(ScreenCanvas target, List<CareerDay> days, int focused)
    {
        for (int rank = 0; rank < days.size(); rank++)
        {
            composeDay(target, days.get(rank), rank, rank == focused);
        }
    }

    /**
     * Compose the hours the sea breeze of a day starts between, on the right of a title.
     * 
     * @param target What is shown.
     * @param breeze The hours, as they are forecast: the wind turns between them.
     * @param top The top of the title.
     */
    public void composeBreeze(ScreenCanvas target, BreezeWindow breeze, int top)
    {
        final double earliest = Calendar.timeOfDay(breeze.earliest()) / Calendar.SECONDS_PER_HOUR;
        final double latest = Calendar.timeOfDay(breeze.latest()) / Calendar.SECONDS_PER_HOUR;
        final String text = texts.get("calendar.breeze",
                                      texts.number(Math.floor(earliest), 0),
                                      texts.number(Math.ceil(latest), 0));
        final int right = ScreenLayout.RIGHT - ScreenLayout.PADDING;
        final int width = text.length() * ScreenLayout.FONT_WIDTH * ScreenLayout.SCALE;
        target.icon("wind-onshore",
                    right - width - ScreenLayout.GAP - ScreenLayout.ICON,
                    top + (ScreenLayout.TITLE_HEIGHT - ScreenLayout.ICON) / 2);
        target.text(text,
                    new ScreenArea(right - width, top, width, ScreenLayout.TITLE_HEIGHT),
                    TextAlign.RIGHT,
                    ScreenLayout.LIGHT);
    }

    /**
     * Compose a day.
     * 
     * @param target What is shown.
     * @param day The day.
     * @param rank Its rank.
     * @param focused <code>true</code> if it has the focus.
     */
    private void composeDay(ScreenCanvas target, CareerDay day, int rank, boolean focused)
    {
        final int left = area(rank).x();
        final int start = left + MARGIN;
        final String cell = ScreenTexts.id(day.availability())
                            + (rank == 0 ? "-today" : "")
                            + (focused ? "-selected" : "");
        target.picture(ScreenSheet.DAYS, cell, left, TOP, 1.0F);
        target.text(texts.get("weekday.short." + day.weekday()),
                    new ScreenArea(start, TOP + 2, TEXT_WIDTH, ScreenLayout.LINE),
                    TextAlign.LEFT,
                    ScreenLayout.LIGHT);
        target.text(Integer.toString(day.dayOfMonth()),
                    new ScreenArea(start, TOP + DATE_TOP, DATE_WIDTH, DATE_HEIGHT),
                    TextAlign.LEFT,
                    ScreenLayout.INK,
                    DATE_SCALE);
        final Forecast best = day.best().forecast();
        target.text(texts.heightNumber(best.swell().height()),
                    new ScreenArea(start, TOP + SWELL_TOP, TEXT_WIDTH, ScreenLayout.ICON),
                    TextAlign.LEFT,
                    ScreenLayout.INK);
        target.icon("wind-" + ScreenTexts.id(best.wind().side()), left + WIND_LEFT, TOP + SWELL_TOP);
        if (day.best().tooBig())
        {
            target.picture(ScreenSheet.SMALL_ICONS, CalendarScreenSlots.TOO_BIG, start, TOP + RATING_TOP, 1.0);
        }
        else
        {
            target.rating(ScreenSheet.SMALL_ICONS, best.rating(), start, TOP + RATING_TOP, ScreenLayout.ICON_SMALL);
        }
        if (rank > Tuning.SCREEN_FAIR_DAYS)
        {
            target.picture(ScreenSheet.SMALL_ICONS, "forecast-uncertain", left + TREND_LEFT, TOP + TREND_TOP, 1.0F);
        }
    }
}
