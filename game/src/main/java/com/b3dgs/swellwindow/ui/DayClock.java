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

import com.b3dgs.lionengine.graphics.TextAlign;
import com.b3dgs.lionengine.render.CommandBuffer;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Slot;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * The day that passes (REQ-05): a big clock over the beach, whose hands turn from the dawn of the day left to that of
 * the next one, while the sun then the moon go around it and the sky follows the hour. Its date changes at midnight. It
 * is only seen: the new day is already there, and saved. It ends by itself, or when it is skipped.
 */
public final class DayClock
{
    /** Start of the names of the pictures of the hand of the hours. */
    private static final String HOURS = "hour-";
    /** Start of the names of the pictures of the hand of the minutes. */
    private static final String MINUTES = "minute-";
    /** The steps of a turn of a hand: it has a picture for each one. */
    static final int HAND_STEPS = 60;
    /** Hours in a day. */
    private static final double DAY_HOURS = (double) Calendar.SECONDS_PER_DAY / Calendar.SECONDS_PER_HOUR;
    /** Hours of a turn of the hour hand. */
    private static final double HALF_DAY = DAY_HOURS / 2.0;
    /** Horizontal middle of the clock. */
    private static final int MIDDLE_X = Tuning.VIEW_WIDTH / 2;
    /** Vertical middle of the clock. */
    private static final int MIDDLE_Y = 330;
    /** Width of the date. */
    private static final int DATE_WIDTH = 560;
    /** The date. */
    private static final ScreenArea DATE = new ScreenArea(MIDDLE_X - DATE_WIDTH / 2,
                                                          606,
                                                          DATE_WIDTH,
                                                          ScreenLayout.TITLE_HEIGHT);
    /** The opacity of an opaque color. */
    private static final int OPAQUE = 0xFF000000;

    /** The texts and the pictures. */
    private final ScreenArt art;
    /** What is shown. */
    private final ScreenCanvas canvas;
    /** The new day index. */
    private final int day;
    /** Time since the start, in seconds. */
    private double time;

    /**
     * Start the clock.
     * 
     * @param art What to draw with.
     * @param day The index of the new day, from 1.
     */
    public DayClock(ScreenArt art, int day)
    {
        super();
        this.art = art;
        this.day = day;
        canvas = new ScreenCanvas(art);
        compose();
    }

    /**
     * Go on.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    public void update(double stepSeconds)
    {
        time += stepSeconds;
        compose();
    }

    /**
     * End the clock now.
     */
    public void skip()
    {
        time = ClockTuning.CLOCK_SECONDS + ClockTuning.CLOCK_REST;
        compose();
    }

    /**
     * Check if the day has passed.
     * 
     * @return <code>true</code> once nothing is left to show.
     */
    public boolean isOver()
    {
        return time >= ClockTuning.CLOCK_SECONDS + ClockTuning.CLOCK_REST;
    }

    /**
     * Get the hour shown.
     * 
     * @return The hours since the midnight before the day left, a day more once midnight has passed.
     */
    public double getHour()
    {
        return getHour(time);
    }

    /**
     * Get what is shown.
     * 
     * @return What is shown.
     */
    public ScreenCanvas getCanvas()
    {
        return canvas;
    }

    /**
     * Draw the clock.
     * 
     * @param commands The frame to fill.
     */
    public void render(CommandBuffer commands)
    {
        canvas.render(commands);
    }

    /**
     * Get the hour shown at a time: slow at both ends, fast in the night.
     * 
     * @param seconds The time since the start, in seconds.
     * @return The hour.
     */
    private static double getHour(double seconds)
    {
        final double start = Slot.DAWN.getStart() / Calendar.SECONDS_PER_HOUR;
        return start + DAY_HOURS * Curve.smooth(seconds / ClockTuning.CLOCK_SECONDS);
    }

    /**
     * Get the picture of a hand.
     * 
     * @param turns How much it turned from noon, clockwise, in turns.
     * @return The step of its turn, from 0 to {@link #HAND_STEPS} excluded.
     */
    static int getHandStep(double turns)
    {
        return Math.floorMod(Math.round(turns * HAND_STEPS), HAND_STEPS);
    }

    /**
     * Compose what is shown.
     */
    private void compose()
    {
        final double hour = getHour();
        canvas.clear();
        composeSky(hour % DAY_HOURS);
        composeLight("sun", hour - HALF_DAY);
        composeLight("moon", hour);
        canvas.around(ScreenSheet.CLOCK, "face", MIDDLE_X, MIDDLE_Y, 1.0);
        for (int hand = ClockTuning.TRAIL_HANDS; hand > 0; hand--)
        {
            final double part = (double) hand / ClockTuning.TRAIL_HANDS;
            turn(MINUTES,
                 getHour(time - part * ClockTuning.TRAIL_SECONDS),
                 ClockTuning.TRAIL_ALPHA * (1.0 - part / 2.0));
        }
        turn(HOURS, hour / HALF_DAY, 1.0);
        turn(MINUTES, hour, 1.0);
        canvas.frame(ScreenFrame.TITLE, DATE);
        canvas.text(art.getTexts().date(hour < DAY_HOURS ? day - 1 : day), DATE, TextAlign.CENTER, ScreenLayout.LIGHT);
    }

    /**
     * Add a hand of the clock.
     * 
     * @param name The start of the names of its pictures.
     * @param turns How much it turned from noon, clockwise, in turns.
     * @param alpha The opacity, from 0 to 1.
     */
    private void turn(String name, double turns, double alpha)
    {
        canvas.around(ScreenSheet.CLOCK_HANDS, name + getHandStep(turns), MIDDLE_X, MIDDLE_Y, alpha);
    }

    /**
     * Add the sun or the moon, that fades under the horizon.
     * 
     * @param name The name of its picture.
     * @param hours The hours since it was at its highest.
     */
    private void composeLight(String name, double hours)
    {
        final double angle = 2.0 * Math.PI * hours / DAY_HOURS;
        final double height = StrictMath.cos(angle);
        final double alpha = Curve.clamp(height * ClockTuning.HORIZON, 0.0, 1.0);
        if (alpha > 0.0)
        {
            canvas.around(ScreenSheet.CLOCK,
                          name,
                          MIDDLE_X + (int) Math.round(ClockTuning.ORBIT * StrictMath.sin(angle)),
                          MIDDLE_Y - (int) Math.round(ClockTuning.ORBIT * height),
                          alpha);
        }
    }

    /**
     * Add the sky of an hour over the beach.
     * 
     * @param hour The hour, from midnight.
     */
    private void composeSky(double hour)
    {
        int next = 1;
        while (ClockTuning.SKIES.get(next).hour() < hour)
        {
            next++;
        }
        final ClockTuning.Sky from = ClockTuning.SKIES.get(next - 1);
        final ClockTuning.Sky to = ClockTuning.SKIES.get(next);
        final double part = (hour - from.hour()) / (to.hour() - from.hour());
        final int color = OPAQUE | Curve.mixColor(from.color(), to.color(), part);
        canvas.veil(color, Curve.mix(from.opacity(), to.opacity(), part));
    }
}
