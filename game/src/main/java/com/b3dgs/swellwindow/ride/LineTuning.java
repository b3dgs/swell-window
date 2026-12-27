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
package com.b3dgs.swellwindow.ride;

/**
 * The numbers of the line of a surfer on a face (REQ-15): the pocket that holds it by the foam, the brake, and the
 * pumping. The owner asked for the three on 2026-12-26, and for the part of the brake; every other number is
 * {@code PROPOSED}.
 */
public final class LineTuning
{
    /** Time left before the wave breaks where the pocket holds a surfer that asks nothing, in seconds. */
    public static final double POCKET_SECONDS = 0.45;
    /** Time in which the surfer comes back to the pocket, in seconds. */
    static final double POCKET_BACK = 1.5;
    /** Slowest a surfer ahead of the pocket goes back to it, over the speed of the foam, from 0 to 1. */
    static final double POCKET_WAIT = 0.6;
    /** Way ahead on which the surfer reads how fast the wave breaks, in meters. */
    static final double POCKET_LOOK = 4.0;
    /** Way ahead on which the surfer sees a faster section come, to be ahead of it in time, in meters. */
    static final double POCKET_AHEAD = 16.0;
    /** Fastest foam the line is reckoned with, in meters per second: a section that breaks at once. */
    static final double POCKET_FASTEST = 60.0;
    /**
     * Part of the speed along the wave a full move back toward the foam takes: 40 % of what it took before, which was
     * all of it (asked by the owner on 2026-12-26: "reduce by 60% the maximum speed reduction").
     */
    public static final double BRAKE = 0.4;
    /** Way up or down the face from which a change of side gives a push, as a part of the face. */
    public static final double PUMP_LEAST = 0.12;
    /** Way up or down the face from which it gives a whole push. */
    public static final double PUMP_FULL = 0.4;
    /** Way back from the farthest place of a stroke from which the surfer changed side, as a part of the face. */
    static final double PUMP_TURN = 0.03;
    /** Time from a change of side to the next one up to which the push is whole, in seconds. */
    public static final double PUMP_QUICK = 0.8;
    /** Time from which it gives nothing: too slow, in seconds. */
    public static final double PUMP_SLOW = 1.4;
    /** Speed a whole push gives, over the one held in the pocket. */
    static final double PUMP_PUSH = 0.12;
    /** Part of the run ahead of the pocket a whole push gives, from 0 to 1. */
    static final double PUMP_RUN = 0.5;
    /** Push from which it is seen and heard, from 0 to 1. */
    static final double PUMP_SEEN = 0.5;
    /** Time in which a whole run fades, in seconds. */
    static final double PUMP_SECONDS = 2.0;
    /** Largest speed the pumping gives, over the one held in the pocket. */
    static final double PUMP_MOST = 1.4;
    /** Burst of a whole push, in points of the tank of 20 (REQ-17). */
    public static final double PUMP_BURST = 0.3;
    /** Part of a push left without any burst, from 0 to 1. */
    static final double PUMP_WEAK = 0.4;

    /**
     * Private constructor.
     */
    private LineTuning()
    {
        throw new UnsupportedOperationException();
    }
}
