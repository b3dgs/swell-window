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
package com.b3dgs.swellwindow;

/**
 * The gauge of a timed action as it is drawn, in pixels.
 * 
 * @param panel The place of its panel in the frame.
 * @param strong <code>true</code> if the press throws the board away.
 * @param start The start of the window on the bar.
 * @param best The best moment on the bar.
 * @param end The end of the window on the bar.
 * @param cursor The cursor on the bar.
 * @param result How the action ended, <code>null</code> while it runs.
 */
record HudGauge(ScreenArea panel, boolean strong, int start, int best, int end, int cursor, HudResult result)
{
    /** Space between the panel and what it holds. */
    static final int PADDING = 12;
    /** Width of the panel. */
    static final int WIDTH = Tuning.HUD_GAUGE_WIDTH + 2 * PADDING;
    /** Height of the panel. */
    static final int HEIGHT = 84;

    /**
     * Get the gauge to draw for an action.
     * 
     * @param panel The place of the panel.
     * @param pass The action.
     * @param gauge Its gauge.
     * @return The gauge.
     */
    static HudGauge of(ScreenArea panel, HudPass pass, TimedAction gauge)
    {
        return new HudGauge(panel,
                            pass.isStrong(),
                            toBar(gauge.getStart()),
                            toBar(gauge.getBest()),
                            toBar(gauge.getEnd()),
                            toBar(gauge.getCursor()),
                            pass.getResult().orElse(null));
    }

    /**
     * Get the place of a moment on the bar.
     * 
     * @param moment The moment, from 0 to 1.
     * @return The place.
     */
    private static int toBar(double moment)
    {
        return (int) Math.round(moment * Tuning.HUD_GAUGE_WIDTH);
    }

    /**
     * Get the panel of the gauge of a player: under it, where it does not hide the wave that comes, or over it if there
     * is no room.
     * 
     * @param column The column of the middle of the player in the frame.
     * @param row The row of the middle of the player in the frame.
     * @param buttons <code>true</code> if the buttons of the touch screen are there, which it does not cover.
     * @return The place of the panel.
     */
    static ScreenArea place(double column, double row, boolean buttons)
    {
        final double right = Tuning.VIEW_WIDTH - Tuning.HUD_MARGIN - (double) WIDTH;
        final long left = Math.round(Curve.clamp(column - WIDTH / 2.0, Tuning.HUD_MARGIN, right));
        final long middle = Math.round(row);
        final long under = middle + Tuning.HUD_GAUGE_AWAY;
        final ScreenArea button = TouchButton.ACT.getArea();
        final boolean covers = buttons && left + WIDTH > button.x() - Tuning.HUD_MARGIN && under + HEIGHT > button.y();
        final boolean fits = under + HEIGHT <= Tuning.VIEW_HEIGHT - Tuning.HUD_MARGIN;
        final long top = fits && !covers ? under : middle - Tuning.HUD_GAUGE_AWAY - HEIGHT;
        return new ScreenArea((int) left, (int) top, WIDTH, HEIGHT);
    }
}
