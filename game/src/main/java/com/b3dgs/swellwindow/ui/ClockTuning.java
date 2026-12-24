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

import java.util.List;

/**
 * The numbers of the clock shown while a day passes (REQ-05). All were added by the screens run of 2026-12-23 and are
 * PROPOSED.
 */
final class ClockTuning
{
    /** Time the hands take to go through a whole day, in seconds (added by the screens run, PROPOSED). */
    static final double CLOCK_SECONDS = 1.8;
    /** Time the clock then stays on the new day, in seconds (added by the screens run, PROPOSED). */
    static final double CLOCK_REST = 0.4;
    /** Time the trail of the minute hand goes back, in seconds (added by the screens run, PROPOSED). */
    static final double TRAIL_SECONDS = 0.03;
    /** Number of hands in this trail (added by the screens run, PROPOSED). */
    static final int TRAIL_HANDS = 6;
    /** Opacity of the first hand of the trail, from 0 to 1 (added by the screens run, PROPOSED). */
    static final double TRAIL_ALPHA = 0.35;
    /** Distance of the sun and of the moon from the middle of the clock, in pixels (screens run, PROPOSED). */
    static final int ORBIT = 236;
    /** How fast the sun and the moon fade near the horizon, the full height being 1 (screens run, PROPOSED). */
    static final double HORIZON = 2.0;

    /** The night over the beach (added by the screens run, PROPOSED). */
    private static final int NIGHT = 0x0A1433;
    /** The low sun over the beach (added by the screens run, PROPOSED). */
    private static final int GOLD = 0xD9824A;
    /** The day over the beach (added by the screens run, PROPOSED). */
    private static final int DAY = 0x4FA6CF;
    /** The skies of a day by growing hour, from midnight to midnight (added by the screens run, PROPOSED). */
    static final List<Sky> SKIES = List.of(new Sky(0.0, NIGHT, 0.86),
                                           new Sky(4.5, NIGHT, 0.86),
                                           new Sky(6.5, GOLD, 0.6),
                                           new Sky(9.0, DAY, 0.45),
                                           new Sky(17.0, DAY, 0.45),
                                           new Sky(19.5, GOLD, 0.6),
                                           new Sky(21.5, NIGHT, 0.86),
                                           new Sky(24.0, NIGHT, 0.86));

    /**
     * Private constructor.
     */
    private ClockTuning()
    {
        throw new UnsupportedOperationException();
    }

    /**
     * The sky behind the clock at an hour.
     * 
     * @param hour The hour, from midnight.
     * @param color Its color, without opacity.
     * @param opacity Its opacity over the beach, from 0 to 1.
     */
    record Sky(double hour, int color, double opacity)
    {
        // Values only
    }
}
