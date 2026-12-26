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
package com.b3dgs.swellwindow.screen.report;

import java.util.List;

import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenCanvas;

/**
 * The flourish of a session to celebrate: pieces of paper that fall over the page, under its texts. Their way follows
 * the time alone, so it is always the same.
 */
final class ReportSparks
{
    /** Number of pieces. */
    private static final int PIECES = 56;
    /** Side of the smallest piece, in pixels. */
    private static final int SIDE = 8;
    /** Colors of the pieces. */
    private static final List<Integer> COLORS = List.of(Integer.valueOf(0xFFFFCF4D),
                                                        Integer.valueOf(0xFFF26158),
                                                        Integer.valueOf(0xFF3EA9A5),
                                                        Integer.valueOf(0xFF5AA9F5),
                                                        Integer.valueOf(0xFFFAFDFC));
    /** Spreads the pieces over the width without any order seen. */
    private static final double SPREAD = 0.618034;
    /** Spreads their starts. */
    private static final double DELAY = 0.754878;
    /** Part of the time in which the pieces start. */
    private static final double STARTS = 0.35;
    /** How far a piece goes to a side, in pixels. */
    private static final double SWAY = 22.0;
    /** Times a piece goes from side to side. */
    private static final double SWAYS = 2.5;

    /**
     * Private constructor.
     */
    private ReportSparks()
    {
        throw new UnsupportedOperationException();
    }

    /**
     * Compose the pieces.
     * 
     * @param target What is shown.
     * @param seconds The time since the flourish started, in seconds.
     */
    static void compose(ScreenCanvas target, double seconds)
    {
        final double part = seconds / ReportTuning.SPARK_SECONDS;
        for (int piece = 0; piece < PIECES; piece++)
        {
            final double own = (part - STARTS * (piece * DELAY % 1.0)) / (1.0 - STARTS);
            if (own > 0.0 && own < 1.0)
            {
                final int side = SIDE + piece % 3 * 2;
                final double sway = SWAY * StrictMath.sin(2.0 * Math.PI * (SWAYS * own + piece * SPREAD));
                final double x = piece * SPREAD % 1.0 * Tuning.VIEW_WIDTH + sway;
                final double y = own * (Tuning.VIEW_HEIGHT + side) - side;
                // a piece that turns shows its edge
                final double turned = Math.abs(StrictMath.cos(Math.PI * (own * 6.0 + piece * DELAY)));
                target.fill(new ScreenArea((int) Math.round(x),
                                           (int) Math.round(y),
                                           side,
                                           Math.max(2, (int) Math.round(side * turned))),
                            COLORS.get(piece % COLORS.size()).intValue());
            }
        }
    }
}
