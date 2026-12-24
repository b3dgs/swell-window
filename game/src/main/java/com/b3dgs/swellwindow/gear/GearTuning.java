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
package com.b3dgs.swellwindow.gear;

import java.util.List;

/**
 * The numbers of the equipment (REQ-11): what each piece changes, how it wears and what it is worth. Those of the gear
 * run of 2026-12-24 are all PROPOSED, for the owner asked for the pieces and not for their values. The prices of the
 * models are in {@link ShopTuning}.
 */
public final class GearTuning
{
    /**
     * Boards owned at the start (REQ-11; added by the calendar run, PROPOSED; working value, the decision stays TO BE
     * DEFINED).
     */
    public static final List<Board> GEAR_BOARDS = List.of(Board.FUNBOARD);
    /**
     * Suits owned at the start (REQ-11; added by the calendar run, PROPOSED; working value, the decision stays TO BE
     * DEFINED). The two of the middle of the table since the surf shop sells the others (screens run): the suit of the
     * first day is among them, the warmest and the coldest waters of the year ask for one to buy.
     */
    public static final List<Wetsuit> GEAR_SUITS = List.of(Wetsuit.SUIT_3_2, Wetsuit.SUIT_4_3);
    /**
     * Factor of the energy of each stroke in a 2/2 mm suit, without unit (REQ-11; added by the calendar run, PROPOSED).
     */
    static final double GEAR_SUIT_2_2_ENERGY = 1.0;
    /**
     * Factor of the energy of each stroke in a 3/2 mm suit, without unit (REQ-11; added by the calendar run, PROPOSED).
     */
    static final double GEAR_SUIT_3_2_ENERGY = 1.06;
    /**
     * Factor of the energy of each stroke in a 4/3 mm suit, without unit (REQ-11; added by the calendar run, PROPOSED).
     */
    static final double GEAR_SUIT_4_3_ENERGY = 1.12;
    /**
     * Factor of the energy of each stroke in a 5/4 mm suit, without unit (REQ-11; added by the calendar run, PROPOSED).
     */
    static final double GEAR_SUIT_5_4_ENERGY = 1.2;
    /**
     * Factor of the paddling speed of a shortboard, the reference, without unit (REQ-11; added by the calendar run,
     * PROPOSED).
     */
    static final double GEAR_SHORTBOARD_PADDLE = 1.0;
    /**
     * Factor of the effort of a duck dive with a shortboard, the reference, without unit (REQ-11; added by the calendar
     * run, PROPOSED).
     */
    static final double GEAR_SHORTBOARD_DIVE = 1.0;
    /**
     * Factor of the paddling speed of a fish, 1 for the shortboard, without unit (REQ-11; added by the calendar run,
     * PROPOSED).
     */
    static final double GEAR_FISH_PADDLE = 1.04;
    /**
     * Factor of the effort of a duck dive with a fish, 1 for the shortboard, without unit (REQ-11; added by the
     * calendar run, PROPOSED).
     */
    static final double GEAR_FISH_DIVE = 1.1;
    /**
     * Factor of the paddling speed of a hybrid, 1 for the shortboard, without unit (REQ-11; added by the calendar run,
     * PROPOSED).
     */
    static final double GEAR_HYBRID_PADDLE = 1.08;
    /**
     * Factor of the effort of a duck dive with a hybrid, 1 for the shortboard, without unit (REQ-11; added by the
     * calendar run, PROPOSED).
     */
    static final double GEAR_HYBRID_DIVE = 1.2;
    /**
     * Factor of the paddling speed of a funboard, 1 for the shortboard, without unit (REQ-11; added by the calendar
     * run, PROPOSED).
     */
    static final double GEAR_FUNBOARD_PADDLE = 1.18;
    /**
     * Factor of the effort of a duck dive with a funboard, 1 for the shortboard, without unit (REQ-11; added by the
     * calendar run, PROPOSED).
     */
    static final double GEAR_FUNBOARD_DIVE = 1.5;
    /**
     * Factor of the paddling speed of an egg, 1 for the shortboard, without unit (REQ-11; added by the calendar run,
     * PROPOSED).
     */
    static final double GEAR_EGG_PADDLE = 1.15;
    /**
     * Factor of the effort of a duck dive with an egg, 1 for the shortboard, without unit (REQ-11; added by the
     * calendar run, PROPOSED).
     */
    static final double GEAR_EGG_DIVE = 1.4;
    /**
     * Factor of the paddling speed of a longboard, 1 for the shortboard, without unit (REQ-11; added by the calendar
     * run, PROPOSED).
     */
    static final double GEAR_LONGBOARD_PADDLE = 1.3;
    /**
     * Factor of the effort of a duck dive with a longboard, 1 for the shortboard, without unit (REQ-11; added by the
     * calendar run, PROPOSED).
     */
    static final double GEAR_LONGBOARD_DIVE = 2.0;
    /**
     * Factor of the paddling speed of a gun, 1 for the shortboard, without unit (REQ-11; added by the calendar run,
     * PROPOSED).
     */
    static final double GEAR_GUN_PADDLE = 1.12;
    /**
     * Factor of the effort of a duck dive with a gun, 1 for the shortboard, without unit (REQ-11; added by the calendar
     * run, PROPOSED).
     */
    static final double GEAR_GUN_DIVE = 1.25;
    /**
     * Factor of the paddling speed of a soft top, 1 for the shortboard, without unit (REQ-11; added by the calendar
     * run, PROPOSED).
     */
    static final double GEAR_SOFT_TOP_PADDLE = 1.22;
    /**
     * Factor of the effort of a duck dive with a soft top, 1 for the shortboard, without unit (REQ-11; added by the
     * calendar run, PROPOSED).
     */
    static final double GEAR_SOFT_TOP_DIVE = 1.8;
    /**
     * Factor of the paddling speed of a retro, 1 for the shortboard, without unit (REQ-11; added by the calendar run,
     * PROPOSED).
     */
    static final double GEAR_RETRO_PADDLE = 1.06;
    /**
     * Factor of the effort of a duck dive with a retro, 1 for the shortboard, without unit (REQ-11; added by the
     * calendar run, PROPOSED).
     */
    static final double GEAR_RETRO_DIVE = 1.15;

    /** Height of the waves each board suits the most, in meters, in the order of {@link Board} (REQ-11, REQ-15). */
    static final List<Double> BOARD_HEIGHTS = List.of(1.8, 1.1, 1.4, 1.2, 1.1, 0.8, 3.0, 0.9, 1.3);
    /** How fast each board turns over a shortboard, in the order of {@link Board} (REQ-11, REQ-15). */
    static final List<Double> BOARD_TURNS = List.of(1.0, 1.0, 0.95, 0.8, 0.85, 0.65, 0.75, 0.7, 0.9);

    /** Price of a board or of fins over one of fiber glass, in the order of {@link GearMaterial} (REQ-11). */
    static final List<Double> MATERIAL_PRICES = List.of(1.0, 0.7, 1.0, 1.35, 1.7);
    /** Speed of the paddling over a board of fiber glass, in the order of {@link GearMaterial} (REQ-11, REQ-13). */
    static final List<Double> MATERIAL_PADDLES = List.of(1.0, 0.97, 1.0, 0.98, 1.03);
    /** How fast the board turns over one of fiber glass, in the order of {@link GearMaterial} (REQ-11, REQ-15). */
    static final List<Double> MATERIAL_TURNS = List.of(1.0, 0.92, 1.0, 0.94, 1.05);
    /** Speed held on a wave over a board of fiber glass, in the order of {@link GearMaterial} (REQ-11, REQ-15). */
    static final List<Double> MATERIAL_SPEEDS = List.of(1.0, 0.96, 1.0, 1.02, 1.03);
    /** Damage a board takes over one of fiber glass, in the order of {@link GearMaterial} (REQ-11). */
    static final List<Double> MATERIAL_DAMAGES = List.of(1.0, 0.45, 1.0, 0.75, 0.6);
    /** Hold of fins over fins of fiber glass, in the order of {@link GearMaterial} (REQ-11, REQ-15). */
    static final List<Double> MATERIAL_HOLDS = List.of(1.0, 0.9, 1.0, 0.95, 1.06);
    /** Chance to lose a fin over fins of fiber glass, in the order of {@link GearMaterial} (REQ-11). */
    static final List<Double> MATERIAL_LOSSES = List.of(1.0, 1.4, 1.0, 0.9, 0.6);

    /** How fast the board turns with all its fins over three, in the order of {@link FinSetup} (REQ-11, REQ-15). */
    static final List<Double> FIN_TURNS = List.of(0.88, 1.12, 1.0, 0.95);
    /** Speed held on a wave with all the fins over three, in the order of {@link FinSetup} (REQ-11, REQ-15). */
    static final List<Double> FIN_SPEEDS = List.of(0.98, 1.03, 1.0, 1.05);
    /** Hold of all the fins on the face over three, in the order of {@link FinSetup} (REQ-11, REQ-15). */
    static final List<Double> FIN_HOLDS = List.of(0.9, 0.8, 1.0, 1.1);
    /** How fast a board without fins turns, over one with three (REQ-11, REQ-15). */
    static final double FIN_NONE_TURN = 0.4;
    /** Speed held on a wave by a board without fins, over one with three (REQ-11, REQ-15). */
    static final double FIN_NONE_SPEED = 0.75;
    /**
     * Chance to lose or to break a fin in a tumble as strong as a wave of 2.5 meters, from 0 to 1 (REQ-11): it goes
     * down with the square of the strength.
     */
    static final double FIN_LOSS = 0.025;
    /** Chance added when the board hits the sand under such a tumble, from 0 to 1 (REQ-11). */
    static final double FIN_LOSS_SHORE = 0.06;

    /** Strongest pull a new leash always holds, 1 for a wave of 2.5 meters, in the order of {@link Leash} (REQ-11). */
    static final List<Double> LEASH_HOLDS = List.of(0.75, 0.95, 1.15, 1.4);
    /** Speed of the paddling with each leash that trails in the water, in the order of {@link Leash} (REQ-11). */
    static final List<Double> LEASH_PADDLES = List.of(1.0, 1.0, 1.0, 0.98);
    /** Part of its pull a leash still holds once worn out, from 0 to 1 (REQ-11). */
    static final double LEASH_OLD = 0.4;
    /** Chance that a leash snaps, for a pull beyond the one it holds by as much as a wave of 2.5 meters (REQ-11). */
    static final double LEASH_SNAP = 2.0;
    /** State a leash loses in a tumble as strong as a wave of 2.5 meters, from 0 to 1 (REQ-11). */
    static final double LEASH_WEAR = 0.004;
    /** State under which a leash is worn: the player is warned (REQ-11). */
    static final double LEASH_WORN = 0.35;

    /** Part of the damage of the way to the beach each cover takes, in the order of {@link Cover} (REQ-11). */
    static final List<Double> COVER_PARTS = List.of(0.5, 0.75, 0.95);

    /** Degrees shared by a wax and the next one, in degrees Celsius: both grip there (REQ-11). */
    static final double WAX_SHARED = 1.0;
    /** Warmest water of the wax for cold water, in degrees Celsius (REQ-11). */
    static final double WAX_COLD = 14.0;
    /** Warmest water of the wax for cool water, in degrees Celsius (REQ-11). */
    static final double WAX_COOL = 18.0;
    /** Warmest water of the wax for warm water, in degrees Celsius (REQ-11). */
    static final double WAX_WARM = 21.0;
    /** Grip lost by a wax for each degree out of its range, from 0 to 1 (REQ-11, REQ-16). */
    static final double WAX_DEGREE = 0.15;
    /** Lowest grip of a wax made for another water, from 0 to 1; without wax it is 0 (REQ-11, REQ-16). */
    static final double WAX_WRONG = 0.4;
    /** Number of sessions a bar of wax lasts (REQ-11). */
    static final int WAX_SESSIONS = 5;
    /** Number of bars of the right wax a new game has (REQ-11). */
    static final int WAX_START = 2;

    /** State a suit loses in a minute in the water, from 0 to 1 (REQ-11). */
    static final double SUIT_WEAR = 0.0025;
    /** Steps of the table of the suits, toward the thinner ones, a suit loses once worn out (REQ-11). */
    static final double SUIT_LOSS = 1.2;
    /** State under which a suit is worn: the player is warned (REQ-11). */
    static final double SUIT_WORN = 0.5;

    /** State under which the damage of a board is felt, from 0 to 1 (REQ-11). */
    static final double BOARD_SOUND = 0.7;
    /** Speed of the paddling lost by a board about to break, from 0 to 1 (REQ-11, REQ-13). */
    static final double BOARD_LOSS_PADDLE = 0.2;
    /** Part of its turns lost by a board about to break, from 0 to 1 (REQ-11, REQ-15). */
    static final double BOARD_LOSS_TURN = 0.2;
    /** Speed held on a wave lost by a board about to break, from 0 to 1 (REQ-11, REQ-15). */
    static final double BOARD_LOSS_SPEED = 0.15;
    /**
     * Strength of a wave too strong for a board, from 0 to 1, 1 for 2.5 meters (REQ-11): up to it, 1.4 meters, the
     * water alone does nothing to it.
     */
    static final double BOARD_SAFE = 0.55;
    /** State a board loses to the strongest wave, away from the sand, from 0 to 1 (REQ-11). */
    static final double BOARD_DAMAGE = 0.013;
    /** Blow of the shore break over the one of the strongest wave in deep water, for the same strength (REQ-11). */
    static final double BOARD_SHORE = 2.0;
    /** Strength from which a wave in the shore break hurts a board, from 0 to 1: the last foam does not (REQ-11). */
    static final double BOARD_SHORE_SAFE = 0.25;
    /** Depth under which a tumble throws the board on the sand, in meters (REQ-11). */
    static final double BOARD_SHORE_DEPTH = 1.2;
    /** Chance that the blow of the strongest wave breaks a new board, from 0 to 1 (REQ-11): the square of the blow. */
    static final double BOARD_BREAK = 0.02;
    /** How much more a board about to break does it than a new one, without unit (REQ-11). */
    static final double BOARD_BREAK_OLD = 4.0;
    /** Largest state lost by a board on the way to the beach and back without cover, from 0 to 1 (REQ-11). */
    static final double BOARD_WAY = 0.02;
    /** Lowest state the way to the beach leaves to a board: it never breaks there (REQ-11). */
    static final double BOARD_WAY_LEAST = 0.02;
    /** State lost by a board washed to the shore alone, from 0 to 1 (REQ-11). */
    static final double BOARD_WASHED = 0.02;
    /** State lost at once from which the player is told, from 0 to 1 (REQ-11). */
    static final double BOARD_TOLD = 0.02;
    /** Part of a wave a board thrown away by its surfer takes, over a tumble, from 0 to 1 (REQ-11, REQ-13). */
    static final double THROWN_PART = 0.6;

    /** Speed of a surfer that swims without board, over the paddling of a shortboard (REQ-11, REQ-13). */
    static final double SWIM_PADDLE = 0.45;
    /** Effort of a surfer without board to pass under a wave, over a shortboard (REQ-11, REQ-13). */
    static final double SWIM_DIVE = 0.7;

    /** How fast the equipment wears in the arcade difficulty, over the real one (REQ-11, REQ-16). */
    public static final double WEAR_ARCADE = 0.6;
    /** Time the player is told what happened to the equipment, in seconds (REQ-11). */
    public static final double TOLD_SECONDS = 4.0;

    /**
     * Private constructor.
     */
    private GearTuning()
    {
        throw new UnsupportedOperationException();
    }
}
