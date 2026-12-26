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
package com.b3dgs.swellwindow.scene;

import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.TimedAction;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.hud.action.HudAction;
import com.b3dgs.swellwindow.hud.action.HudPass;
import com.b3dgs.swellwindow.hud.action.HudResult;
import com.b3dgs.swellwindow.hud.action.HudRide;
import com.b3dgs.swellwindow.input.TouchButton;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.TakeOff;
import com.b3dgs.swellwindow.surfer.view.BeachView;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenPlaces;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * The gauge of a timed action as it is drawn, in pixels.
 * 
 * @param panel The place of its panel in the frame.
 * @param action What the press does.
 * @param pace The pace of the paddling for a wave, {@link Pace#NONE} without it.
 * @param start The start of the window on the bar.
 * @param best The best moment on the bar.
 * @param end The end of the window on the bar.
 * @param cursor The cursor on the bar, {@link #NOT_YET} before the start.
 * @param result How the action ended, <code>null</code> while it runs.
 */
public record HudGauge(ScreenArea panel,
                       HudAction action,
                       Pace pace,
                       int start,
                       int best,
                       int end,
                       int cursor,
                       HudResult result)
{
    /** Space between the panel and what it holds. */
    public static final int PADDING = 12;
    /** Width of the panel. */
    public static final int WIDTH = ScreenTuning.HUD_GAUGE_WIDTH + 2 * PADDING;
    /** Height of the panel. */
    public static final int HEIGHT = 84;
    /** The cursor of an action that has not started: its bar is empty. */
    public static final int NOT_YET = -1;
    /** Height the pace adds to the panel. */
    public static final int PACE_HEIGHT = 22;

    /**
     * Get the gauge to draw for an action.
     * 
     * @param panel The place of the panel.
     * @param pass The action.
     * @param gauge Its gauge.
     * @return The gauge.
     */
    public static HudGauge of(ScreenArea panel, HudPass pass, TimedAction gauge)
    {
        return new HudGauge(panel,
                            pass.getAction(),
                            Pace.NONE,
                            toBar(gauge.getStart()),
                            toBar(gauge.getBest()),
                            toBar(gauge.getEnd()),
                            toBar(gauge.getCursor()),
                            pass.getResult().orElse(null));
    }

    /**
     * Get the gauge to draw for an action on a wave.
     * 
     * @param panel The place of the panel, without the pace.
     * @param ride The action, there.
     * @return The gauge.
     */
    public static HudGauge of(ScreenArea panel, HudRide ride)
    {
        final Pace pace = ride.getTakeOff().map(Pace::of).orElse(Pace.NONE);
        final int more = pace.equals(Pace.NONE) ? 0 : PACE_HEIGHT;
        final ScreenArea whole = new ScreenArea(panel.x(), panel.y(), panel.width(), panel.height() + more);
        final HudAction action = ride.getAction().orElseThrow();
        final HudResult result = ride.getResult().orElse(null);
        return ride.getGauge()
                   .map(gauge -> new HudGauge(whole,
                                              action,
                                              pace,
                                              toBar(gauge.getStart()),
                                              toBar(gauge.getBest()),
                                              toBar(gauge.getEnd()),
                                              toBar(gauge.getCursor()),
                                              result))
                   .orElseGet(() -> new HudGauge(whole, action, pace, 0, 0, 0, NOT_YET, result));
    }

    /**
     * Get the place of a moment on the bar.
     * 
     * @param moment The moment, from 0 to 1.
     * @return The place.
     */
    private static int toBar(double moment)
    {
        return (int) Math.round(moment * ScreenTuning.HUD_GAUGE_WIDTH);
    }

    /**
     * Get the panel of the gauge in a scene: beside the player, or on the water in front of the wave of a ride seen
     * from the front.
     * 
     * @param scene The scene.
     * @return The place of the panel.
     */
    public static ScreenArea place(FirstScene scene)
    {
        final ScreenArea panel;
        if (scene.isFront())
        {
            panel = scene.getPlayer().getFront().getView().getGauge();
        }
        else
        {
            final Surfer surfer = scene.getSurfer();
            final BeachView view = scene.getView();
            final double column = view.toScreenX(surfer.getX());
            final double row = view.toScreenY(surfer.getY());
            panel = scene.getButtons().isShown() ? placeTouch(column, row) : place(column, row);
        }
        return panel;
    }

    /**
     * Get the panel of the gauge of a player without a touch screen: under it, where it does not hide the wave that
     * comes, or over it if there is no room: at the bottom of the frame, on the gauges of the body or on the
     * conditions.
     * 
     * @param column The column of the middle of the player in the frame.
     * @param row The row of the middle of the player in the frame.
     * @return The place of the panel.
     */
    public static ScreenArea place(double column, double row)
    {
        return place(column, row, ScreenPlaces.CONDITIONS);
    }

    /**
     * Get the panel of the gauge of a player with a touch screen, whose buttons are in the place of the conditions.
     * 
     * @param column The column of the middle of the player in the frame.
     * @param row The row of the middle of the player in the frame.
     * @return The place of the panel.
     */
    public static ScreenArea placeTouch(double column, double row)
    {
        return place(column, row, TouchButton.ACT.getArea());
    }

    /**
     * Get the panel of the gauge of a player: under it, or over it if there is no room.
     * 
     * @param column The column of the middle of the player in the frame.
     * @param row The row of the middle of the player in the frame.
     * @param right What is at the bottom right of the frame.
     * @return The place of the panel.
     */
    private static ScreenArea place(double column, double row, ScreenArea right)
    {
        final double last = Tuning.VIEW_WIDTH - ScreenTuning.HUD_MARGIN - (double) WIDTH;
        final long left = Math.round(Curve.clamp(column - WIDTH / 2.0, ScreenTuning.HUD_MARGIN, last));
        final long middle = Math.round(row);
        final long under = middle + ScreenTuning.HUD_GAUGE_AWAY;
        // the pace makes it higher once it is there
        final ScreenArea whole = new ScreenArea((int) left, (int) under, WIDTH, HEIGHT + PACE_HEIGHT);
        final boolean covers = whole.overlaps(ScreenPlaces.RINGS_AREA.inset(-ScreenTuning.HUD_MARGIN))
                               || whole.overlaps(right.inset(-ScreenTuning.HUD_MARGIN));
        final boolean fits = under + HEIGHT <= Tuning.VIEW_HEIGHT - ScreenTuning.HUD_MARGIN;
        final long top = fits && !covers ? under : middle - ScreenTuning.HUD_GAUGE_AWAY - HEIGHT;
        return new ScreenArea((int) left, (int) top, WIDTH, HEIGHT);
    }

    /**
     * The pace of the paddling for a wave, under the bar.
     * 
     * @param width The width of the pace, in pixels.
     * @param asked The place of the pace the wave asks, in pixels.
     */
    public record Pace(int width, int asked)
    {
        /** No pace to show. */
        public static final Pace NONE = new Pace(0, 0);

        /**
         * Get the pace of a take-off.
         * 
         * @param takeOff The take-off.
         * @return The pace.
         */
        private static Pace of(TakeOff takeOff)
        {
            return new Pace(toBar(Math.min(1.0, takeOff.getPace() / RideTuning.TAKEOFF_PADDLE_MAX)),
                            toBar(takeOff.getAskedPace() / RideTuning.TAKEOFF_PADDLE_MAX));
        }

        /**
         * Check if the pace is enough for the wave.
         * 
         * @return <code>true</code> if so.
         */
        public boolean isEnough()
        {
            return width >= asked;
        }
    }
}
