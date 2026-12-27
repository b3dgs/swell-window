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
package com.b3dgs.swellwindow.waves;

/**
 * The numbers of what an unbroken wave does to a board it passes under. The owner asked for it on 2026-12-26: "when
 * paddling over a swell without foam, add a small ripple effect (wave amplitude must affect the player position when
 * crossing over it)"; the numbers are {@code PROPOSED}.
 */
public final class RippleTuning
{
    /** Part of the period of a wave from which its trough is felt before its crest, and until which after it. */
    static final double PERIOD = 0.36;
    /** Longest time of the same, in seconds: a long swell is not felt for longer. */
    static final double LONGEST = 4.5;
    /** Way a wave of a meter moves the board, on each side of its place, in meters. */
    static final double SWAY = 0.8;
    /** Farthest a wave moves the board on each side of its place, in meters. */
    static final double SWAY_MOST = 1.6;
    /** Time before a wave breaks in which it lifts the board less and less, in seconds: its foam has its rules. */
    static final double BREAK = 0.8;
    /** Fastest the board follows the water, in meters per second: how it takes a wave already there. */
    public static final double SPEED = 3.0;

    /**
     * Private constructor.
     */
    private RippleTuning()
    {
        throw new UnsupportedOperationException();
    }
}
