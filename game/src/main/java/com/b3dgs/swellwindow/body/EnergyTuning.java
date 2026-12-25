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

import com.b3dgs.swellwindow.common.Tuning;

/**
 * The numbers of the two energies and of the difficulties (REQ-16, REQ-17), in the form of {@link Tuning}. They are
 * those of {@link Difficulty#REAL}; the other difficulty multiplies them.
 */
public final class EnergyTuning
{
    /** Size of the endurance of the reference surfer, in points (REQ-17; added by the paddle-out run, PROPOSED). */
    public static final double ENERGY_TANK = 100.0;
    /** Its first highest value, the form, from 0 to 1 (REQ-17; added by the paddle-out run, PROPOSED). */
    public static final double ENERGY_FORM = 1.0;
    /**
     * Endurance spent by the paddling at a full move, sprint or not, in points per second (REQ-17; set by the energy
     * run from measures, PROPOSED).
     */
    public static final double ENERGY_PADDLE = 0.3;
    /**
     * Part added to the energy of the paddling by an opposite current as fast as the surfer, without unit (REQ-17;
     * added by the paddle-out run, PROPOSED).
     */
    public static final double ENERGY_CURRENT = 1.5;
    /**
     * Endurance back while floating, in points per second (REQ-17; owner for a faster recovery, set by the energy run
     * from measures, PROPOSED; it was 0.3). A minute gives the reference surfer half of its tank back.
     */
    public static final double ENERGY_FLOAT = 1.0;
    /** Endurance back while standing on the feet, in points per second (REQ-17; set by the energy run, PROPOSED). */
    public static final double ENERGY_STAND = 4.0;
    /**
     * Endurance back while walking, in points per second (REQ-17; added by the polish run, PROPOSED): half of what
     * standing gives, for a surfer that goes along the beach to another peak.
     */
    public static final double ENERGY_WALK = 2.0;
    /** Energy of a tumble in the smallest wave, in points (REQ-17; set by the paddle-out run, PROPOSED). */
    public static final double ENERGY_TUMBLE_MIN = 2.0;
    /**
     * Energy of a tumble in a wave of {@link Tuning#PASS_HEIGHT_FULL}, in points (REQ-17; added by the paddle-out run,
     * PROPOSED). Three empty the tank.
     */
    public static final double ENERGY_TUMBLE_MAX = 35.0;
    /**
     * Power of the strength of a wave that its tumble costs between {@link #ENERGY_TUMBLE_MIN} and
     * {@link #ENERGY_TUMBLE_MAX}, without unit (REQ-17; set by the first session batch of the paddle-out run from
     * measures, PROPOSED). Over 1 the small waves forgive: 4 points at 1 meter, 9 at 1.5, 19 at 2, all at 2.5.
     */
    public static final double ENERGY_TUMBLE_POWER = 3.0;
    /**
     * Energy of the best duck dive over the one of a tumble in the same wave, without unit (REQ-17; added by the
     * paddle-out run, PROPOSED).
     */
    public static final double ENERGY_DIVE_BEST = 0.1;
    /**
     * Energy of the poorest duck dive over the one of a tumble in the same wave, without unit (REQ-17; added by the
     * paddle-out run, PROPOSED).
     */
    public static final double ENERGY_DIVE_POOR = 0.4;
    /**
     * Energy of a thrown board over the one of a tumble in the same wave, without unit (REQ-17; added by the paddle-out
     * run, PROPOSED).
     */
    public static final double ENERGY_BAIL = 0.5;
    /**
     * Part of its mark from which the endurance of an exhausted surfer is back, from 0 to 1 (REQ-17; added by the
     * paddle-out run, PROPOSED).
     */
    public static final double ENERGY_BACK = 0.25;
    /**
     * Paddling speed of an exhausted surfer over the normal one, without unit (REQ-17; added by the paddle-out run,
     * PROPOSED). Slower than the strongest rip, that takes it out.
     */
    public static final double ENERGY_EXHAUSTED_SPEED = 0.6;
    /**
     * Part of its size the mark of the endurance, its highest value of the moment, loses in a minute in the water,
     * without unit (REQ-17; owner for the rule, added by the energy run, PROPOSED).
     */
    public static final double ENERGY_WEAR_MINUTE = 0.01;
    /**
     * Points the mark of the endurance loses for each point spent, without unit (REQ-17; owner for the rule, added by
     * the energy run, PROPOSED).
     */
    public static final double ENERGY_WEAR = 0.08;
    /**
     * Points the mark of the endurance loses for each point spent in a tumble, without unit (REQ-17; added by the
     * energy run, PROPOSED). Three times the usual one: a tumble is the only cost that is felt until the end of the
     * session.
     */
    public static final double ENERGY_WEAR_TUMBLE = 0.25;

    /**
     * Size of the burst, in points (REQ-17; owner for the rule, added by the energy run, PROPOSED). The same for every
     * surfer.
     */
    public static final double BURST_TANK = 20.0;
    /**
     * Burst spent by a press of the sprint, in points (REQ-16, REQ-17; added by the energy run, PROPOSED). The full
     * sprint empties the burst in eight seconds.
     */
    public static final double BURST_PRESS = 0.5;
    /**
     * Burst spent by a press of the paddle for a wave, in points (REQ-14, REQ-17; added by the energy run, PROPOSED).
     * Half of a sprint press, so that a burst full up to its lowest mark is always enough for a wave.
     */
    public static final double BURST_CHASE = 0.25;
    /** Burst spent by the jump on the feet, in points (REQ-14, REQ-17; added by the energy run, PROPOSED). */
    public static final double BURST_STAND = 2.0;
    /**
     * Burst back while paddling slowly, in points per second (REQ-17; added by the energy run, PROPOSED). Full again in
     * eight seconds.
     */
    public static final double BURST_EASY = 2.5;
    /**
     * Burst back on the feet on a wave, in points per second (REQ-15, REQ-17; added by the sea run of 2026-12-25,
     * PROPOSED; it was {@link #BURST_EASY}). Slower than manoeuvres in a row cost: a long ride has to choose them.
     */
    public static final double BURST_RIDE = 1.0;
    /**
     * Burst back at rest, afloat or on the feet, in points per second (REQ-17; added by the energy run, PROPOSED). Full
     * again in four seconds.
     */
    public static final double BURST_REST = 5.0;
    /**
     * Time after a press before the burst comes back, in seconds (REQ-17; added by the energy run, PROPOSED). Over the
     * time between two presses of the full sprint.
     */
    public static final double BURST_PAUSE_SECONDS = 0.5;
    /**
     * Part of its mark from which an empty burst can be used again, from 0 to 1 (REQ-17; added by the energy run,
     * PROPOSED). Without it, the presses would spend it one by one as it comes back.
     */
    public static final double BURST_BACK = 0.2;
    /**
     * Part of its size the mark of the burst loses in a minute in the water, without unit (REQ-17; added by the energy
     * run, PROPOSED).
     */
    public static final double BURST_WEAR_MINUTE = 0.005;
    /**
     * Points the mark of the burst loses for each point spent, without unit (REQ-17; owner for the rule, added by the
     * energy run, PROPOSED). A sprint that empties it takes one fortieth of it.
     */
    public static final double BURST_WEAR = 0.025;
    /**
     * Lowest mark of the burst, as a part of its size, from 0 to 1 (REQ-17; added by the energy run, PROPOSED). The end
     * of a long session keeps short sprints, and enough for a wave.
     */
    public static final double BURST_FLOOR = 0.5;

    /**
     * Factor of all that is spent, of both energies, in the arcade difficulty, without unit (REQ-16; owner for the
     * rule, set by the energy run from measures, PROPOSED).
     */
    public static final double ARCADE_COST = 0.6;
    /**
     * Factor of all that comes back, of both energies, in the arcade difficulty, without unit (REQ-16; owner for the
     * rule, set by the energy run from measures, PROPOSED).
     */
    public static final double ARCADE_REST = 1.5;
    /**
     * Factor of the speed of the paddling and of the sprint in the arcade difficulty, without unit (REQ-16; owner for
     * the rule, set by the energy run from measures, PROPOSED).
     */
    public static final double ARCADE_SPEED = 1.2;

    /**
     * Part of its size the mark of the endurance has to lose before a hint tells about it, without unit (REQ-17; added
     * by the energy run, PROPOSED).
     */
    public static final double HUD_WORN = 0.12;

    /**
     * Private constructor.
     */
    private EnergyTuning()
    {
        throw new UnsupportedOperationException();
    }
}
