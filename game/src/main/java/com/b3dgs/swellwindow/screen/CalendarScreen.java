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
package com.b3dgs.swellwindow.screen;

import java.util.List;
import java.util.Optional;

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.lionengine.ui.UiInput;
import com.b3dgs.swellwindow.career.Career;
import com.b3dgs.swellwindow.career.CareerDay;
import com.b3dgs.swellwindow.career.CareerSlot;
import com.b3dgs.swellwindow.career.FlowRefusal;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.flow.Flow;
import com.b3dgs.swellwindow.flow.FlowMove;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.forecast.Forecast;
import com.b3dgs.swellwindow.screen.calendar.CalendarScreenColumn;
import com.b3dgs.swellwindow.screen.calendar.CalendarScreenDays;
import com.b3dgs.swellwindow.screen.calendar.CalendarScreenSlots;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.settings.ScreenTexts;
import com.b3dgs.swellwindow.settings.TextFormat;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenArt;
import com.b3dgs.swellwindow.ui.ScreenCanvas;
import com.b3dgs.swellwindow.ui.ScreenLayout;

/**
 * The calendar: the slots of today with their conditions, today and the days ahead, the tides, and the leave. While the
 * focus is on a day ahead, its forecast takes the place of today. The pointer over the icons of the columns gives their
 * name, that is told in turn too as long as the game is new. Once the session of the day is done, its {@link
 * LogSummary} takes the place of the slots of today. The sandbanks are never shown.
 */
final class CalendarScreen extends PreparationScreen
{
    /** Start of the identifier of a slot. */
    private static final String SLOT = "slot-";
    /** Start of the identifier of a day. */
    private static final String DAY = "day-";
    /** Key of the text of the waves too big for the player. */
    private static final String TOO_BIG = "calendar.too-big";
    /** Identifier of the button that takes a leave day. */
    private static final String TAKE_LEAVE = "take-leave";
    /** Top of the title of the days. */
    private static final int DAYS_TITLE_TOP = 334;
    /** Top of the line of the day or of the slot. */
    private static final int LINE_TOP = 536;
    /** Width of the date. */
    private static final int DATE_WIDTH = 480;
    /** Left of the high waters. */
    private static final int HIGH_LEFT = 540;
    /** Left of the low waters. */
    private static final int LOW_LEFT = 800;
    /** Width of the times of two waters. */
    private static final int WATERS_WIDTH = 190;
    /** Width of the coefficient. */
    private static final int COEFFICIENT_WIDTH = 170;

    /** The days, today first. */
    private final List<CareerDay> days;
    /** Shows the slots. */
    private final CalendarScreenSlots slotsView;
    /** Shows the session of the day, empty before it is done. */
    private final Optional<LogSummary> summary;
    /** Shows the days. */
    private final CalendarScreenDays daysView;
    /** The column under the pointer. */
    private Optional<CalendarScreenColumn> column = Optional.empty();

    /**
     * Create the calendar.
     * 
     * @param art What to draw with.
     * @param flow The flow, with a game in progress.
     */
    CalendarScreen(ScreenArt art, Flow flow)
    {
        super(art, flow, FlowScreen.CALENDAR);
        days = career.calendar();
        slotsView = new CalendarScreenSlots(texts);
        daysView = new CalendarScreenDays(texts);
        summary = Optional.of(career).filter(Career::isSessionDone).map(game -> new LogSummary(texts, game));
        if (!summary.isPresent())
        {
            addSlots();
            tellNames(CalendarScreenColumn.values().length);
        }
        for (int rank = 0; rank < days.size(); rank++)
        {
            page.addCell(ROW_CONTENT + Slot.values().length, DAY + rank, CalendarScreenDays.area(rank), true, () ->
            {
                // the focus is enough to show a day
            });
        }
        final Optional<FlowRefusal> refusal = career.leaveRefusal();
        if (summary.isPresent())
        {
            // what the session taught, in the place of a leave day it leaves no use for
            addMove(CharacterScreen.SKILLS, OWN_BUTTON, FlowMove.SKILLS);
        }
        else if (!refusal.filter(reason -> reason == FlowRefusal.ALREADY_FREE).isPresent())
        {
            page.addButton(ROW_BUTTONS,
                           TAKE_LEAVE,
                           OWN_BUTTON,
                           texts.get("action." + TAKE_LEAVE),
                           !refusal.isPresent(),
                           career::takeLeave);
        }
    }

    /**
     * Add the slots of today.
     */
    private void addSlots()
    {
        for (final CareerSlot slot : days.get(0).slots())
        {
            final int rank = slot.slot().ordinal();
            page.addCell(ROW_CONTENT + rank,
                         SLOT + rank,
                         CalendarScreenSlots.area(rank),
                         !slot.past(),
                         () -> flow.setSlot(slot.slot()));
        }
    }

    /**
     * Get the summary of the session of the day, if it is shown.
     * 
     * @return The summary, empty before the session or for a day ahead.
     */
    private Optional<LogSummary> getSummary()
    {
        return getRank(DAY) > 0 ? Optional.empty() : summary;
    }

    @Override
    String getFirstFocus()
    {
        return SLOT + flow.getSlot().ordinal();
    }

    /**
     * Get the widget that takes the focus without any slot to choose. Back from a session, a press too many must not
     * let the day pass before its summary is read.
     * 
     * @return Its identifier.
     */
    @Override
    String getOtherFocus()
    {
        return career.isSessionDone() ? tab(FlowScreen.CALENDAR) : super.getOtherFocus();
    }

    @Override
    boolean point(UiInput input)
    {
        final Optional<CalendarScreenColumn> last = column;
        column = input.isPointerInside() && !getSummary().isPresent()
                                                                      ? CalendarScreenSlots.column(input.getPointerX(),
                                                                                                   input.getPointerY())
                                                                      : Optional.empty();
        return !column.equals(last);
    }

    @Override
    void composeContent(ScreenCanvas target)
    {
        final int focused = getRank(DAY);
        final CareerDay day = days.get(Math.max(0, focused));
        composeDate(target, day);
        getSummary().ifPresentOrElse(done -> done.compose(target),
                                     () -> slotsView.compose(target, day, focused > 0 ? null : flow.getSlot()));
        composeTitle(target, DAYS_TITLE_TOP, texts.get("calendar.days"));
        daysView.compose(target, days, focused);
        if (day.breeze() != null)
        {
            daysView.composeBreeze(target, day.breeze(), DAYS_TITLE_TOP);
        }
        final CareerSlot slot = day.slots().get(getRank(SLOT) < 0 ? flow.getSlot().ordinal() : getRank(SLOT));
        final CalendarScreenColumn[] all = CalendarScreenColumn.values();
        final CalendarScreenColumn named = column.orElseGet(() -> getTold() < 0 ? null : all[getTold()]);
        if (named != null)
        {
            composeLine(target, LINE_TOP, named.getIcon(), texts.get("column", named));
        }
        else if (focused >= 0 || slot.past())
        {
            composeLine(target, LINE_TOP, DAY + ScreenTexts.id(day.availability()), getDayText(day));
        }
        else
        {
            composeConditions(target, slot);
        }
    }

    /**
     * Compose the line of a slot: its conditions in words, or that its waves are too big for the player.
     * 
     * @param target What is shown.
     * @param slot The slot.
     */
    private void composeConditions(ScreenCanvas target, CareerSlot slot)
    {
        final Forecast forecast = slot.forecast();
        if (slot.tooBig())
        {
            composeLine(target, LINE_TOP, CalendarScreenSlots.TOO_BIG, texts.get(TOO_BIG));
        }
        else
        {
            composeLine(target,
                        LINE_TOP,
                        SLOT + ScreenTexts.id(forecast.slot()),
                        texts.conditions(forecast,
                                         CalendarScreenSlots.isRising(forecast),
                                         career.getWeather().sky(forecast.day(), forecast.slot()).kind()));
        }
    }

    /**
     * Compose the title: the date, the high and low waters and the coefficient of the tide.
     * 
     * @param target What is shown.
     * @param day The day.
     */
    private void composeDate(ScreenCanvas target, CareerDay day)
    {
        composeTitle(target, ScreenLayout.TITLE_TOP, "");
        composeText(target,
                    texts.date(day.day()),
                    ScreenLayout.LEFT + ScreenLayout.PADDING,
                    DATE_WIDTH,
                    TextAlign.LEFT);
        composeWaters(target, day, true, HIGH_LEFT);
        composeWaters(target, day, false, LOW_LEFT);
        composeText(target,
                    texts.get("calendar.coefficient",
                              texts.number(day.slots().get(0).forecast().coefficient(), 0)),
                    ScreenLayout.RIGHT - ScreenLayout.PADDING - COEFFICIENT_WIDTH,
                    COEFFICIENT_WIDTH,
                    TextAlign.RIGHT);
    }

    /**
     * Compose the times of the high or of the low waters.
     * 
     * @param target What is shown.
     * @param day The day.
     * @param high <code>true</code> for the high waters.
     * @param left The left.
     */
    private static void composeWaters(ScreenCanvas target, CareerDay day, boolean high, int left)
    {
        final StringBuilder times = new StringBuilder();
        for (final Tide.Water water : day.tides())
        {
            if (water.high() == high)
            {
                times.append(TextFormat.clock(Calendar.timeOfDay(water.time()))).append(' ');
            }
        }
        target.icon(high ? "tide-high" : "tide-low", left, ScreenLayout.TITLE_TOP + 2);
        composeText(target,
                    times.toString().trim(),
                    left + ScreenLayout.ICON + ScreenLayout.GAP,
                    WATERS_WIDTH,
                    TextAlign.LEFT);
    }

    /**
     * Compose a text of the title.
     * 
     * @param target What is shown.
     * @param text The text.
     * @param left The left.
     * @param width The width.
     * @param align The side it starts from.
     */
    private static void composeText(ScreenCanvas target, String text, int left, int width, TextAlign align)
    {
        target.text(text,
                    new ScreenArea(left, ScreenLayout.TITLE_TOP, width, ScreenLayout.TITLE_HEIGHT),
                    align,
                    ScreenLayout.LIGHT);
    }

    /**
     * Get what the character can do with a day, or the event that changes it, and what its forecast is worth; or that
     * its waves are too big.
     * 
     * @param day The day.
     * @return The text.
     */
    private String getDayText(CareerDay day)
    {
        final int lead = day.day() - career.getDay();
        final String text;
        if (day.best().tooBig())
        {
            text = texts.get("availability", day.availability()) + ' ' + texts.get(TOO_BIG);
        }
        else if (lead > 0)
        {
            text = getAvailabilityText(day.day()) + ' ' + texts.forecast(lead);
        }
        else
        {
            text = getAvailabilityText(day.day());
        }
        return text;
    }

    /**
     * Get the rank of the slot or of the day that has the focus.
     * 
     * @param prefix The start of the identifiers.
     * @return The rank, -1 if the focus is elsewhere.
     */
    private int getRank(String prefix)
    {
        final String id = page.getFocus().orElse("");
        return id.startsWith(prefix) ? Integer.parseInt(id.substring(prefix.length())) : -1;
    }
}
