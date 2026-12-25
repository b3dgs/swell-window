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
package com.b3dgs.swellwindow.body;

/**
 * The numbers of the breath (REQ-13, REQ-17), in the form of {@code Tuning}. The breath itself was asked by the owner
 * on 2026-12-25; all the numbers were added by the sea run of that day and are PROPOSED. They are those of
 * {@link Difficulty#REAL}; the other difficulty multiplies them.
 */
public final class BreathTuning
{
    /** Size of the breath in a new game, in points. {@link SkillTuning#BREATH} says how it grows. */
    public static final double BREATH_TANK = 100.0;
    /**
     * Breath lost in the foam, in points per second. A tumble holds the surfer 3.7 seconds in a wave of 1 meter, 4.8 at
     * 1.5 and 7 from 2.5 on: more than two fifths, almost three fifths and more than four fifths of the breath.
     */
    public static final double BREATH_FOAM = 12.0;
    /** Breath lost beside a board thrown away, in points per second: under the wave, but not rolled by it. */
    public static final double BREATH_BAIL = 8.0;
    /** Breath lost by the poorest duck dive, in points. The best one costs nothing. */
    public static final double BREATH_DIVE = 12.0;
    /** Breath back at the surface while paddling or on a wave, in points per second. */
    public static final double BREATH_EASY = 3.0;
    /** Breath back at rest, afloat or on the feet, in points per second. Full again in 17 seconds. */
    public static final double BREATH_REST = 6.0;
    /** Part of the breath under which the game warns that it gets short, from 0 to 1. One tumble goes there. */
    public static final double BREATH_SHORT = 0.6;
    /**
     * Part of the breath under which the endurance falls, the danger zone, from 0 to 1. Two tumbles in a row go there.
     */
    public static final double BREATH_DANGER = 0.3;
    /**
     * Endurance the danger zone takes, in points per second. Eight times what the paddling takes, and the mark goes
     * down as in a tumble.
     */
    public static final double BREATH_DRAIN = 2.5;

    /**
     * Private constructor.
     */
    private BreathTuning()
    {
        throw new UnsupportedOperationException();
    }
}
