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

import java.util.Optional;

import com.b3dgs.swellwindow.common.Curve;

/**
 * What an equipment changes for the surfer. A new shortboard of fiber glass with three fins, a leash and the right wax
 * is the reference: 1 everywhere.
 * 
 * @param paddle The factor of the speed of the paddling.
 * @param dive The factor of the effort of a duck dive.
 * @param turn How fast the board turns.
 * @param speed The factor of the speed held on a wave.
 * @param hold The hold on the face of the wave, 0 without fins.
 * @param grip The grip of the feet, from 0, without wax, to 1.
 * @param height The height of the waves the board suits the most, in meters.
 */
public record GearEffect(double paddle,
                         double dive,
                         double turn,
                         double speed,
                         double hold,
                         double grip,
                         double height)
{
    /** A surfer that swims without board. */
    static final GearEffect SWIM = new GearEffect(GearTuning.SWIM_PADDLE,
                                                  GearTuning.SWIM_DIVE,
                                                  0.0,
                                                  0.0,
                                                  0.0,
                                                  0.0,
                                                  0.0);

    /**
     * Get what an equipment changes.
     * 
     * @param set The equipment, one without board is a surfer that swims.
     * @param water The water temperature, in degrees Celsius.
     * @return What it changes.
     */
    public static GearEffect of(GearSet set, double water)
    {
        return set.get(GearKind.BOARD).map(board -> of(board, set, water)).orElse(SWIM);
    }

    /**
     * Get what a board changes in a new state, with three fins, a leash and the right wax.
     * 
     * @param board The board.
     * @return What it changes.
     */
    public static GearEffect of(Board board)
    {
        return of(GearSet.complete(board, Wetsuit.SUIT_2_2, Wetsuit.WATER_2_2), Wetsuit.WATER_2_2);
    }

    /**
     * Get what an equipment changes.
     * 
     * @param item The board of the equipment.
     * @param set The equipment.
     * @param water The water temperature, in degrees Celsius.
     * @return What it changes.
     */
    private static GearEffect of(GearItem item, GearSet set, double water)
    {
        final Board board = (Board) item.getModel();
        final GearPiece piece = item.piece();
        // the first marks of a board are not felt
        final double sound = Math.min(1.0, item.state() / GearTuning.BOARD_SOUND);
        final Optional<GearItem> fins = set.get(GearKind.FINS);
        final double left = fins.map(GearItem::state).orElse(Double.valueOf(0.0)).doubleValue();
        final FinSetup setup = set.getModel(GearKind.FINS, FinSetup.class).orElse(FinSetup.THRUSTER);
        final double fast = piece.getRatio(GearMaterial::getSpeed)
                            * fall(1.0, 1.0 - GearTuning.BOARD_LOSS_SPEED, sound);
        final double turn = piece.getRatio(GearMaterial::getTurn)
                            * fall(1.0, 1.0 - GearTuning.BOARD_LOSS_TURN, sound);
        final double hold = fins.map(owned -> Double.valueOf(owned.piece().getRatio(GearMaterial::getHold)))
                                .orElse(Double.valueOf(1.0))
                                .doubleValue();
        return new GearEffect(board.getPaddle()
                              * piece.getRatio(GearMaterial::getPaddle)
                              * fall(1.0, 1.0 - GearTuning.BOARD_LOSS_PADDLE, sound)
                              * getLeash(set),
                              board.getDive(),
                              board.getTurn() * turn * fall(setup.getTurn(), GearTuning.FIN_NONE_TURN, left),
                              fast * fall(setup.getSpeed(), GearTuning.FIN_NONE_SPEED, left),
                              fall(setup.getHold() * hold, 0.0, left),
                              getGrip(set, water),
                              board.getHeight());
    }

    /**
     * Get what the leash changes to the paddling.
     * 
     * @param set The equipment.
     * @return The factor of the speed.
     */
    private static double getLeash(GearSet set)
    {
        return set.getModel(GearKind.LEASH, Leash.class)
                  .map(Leash::getPaddle)
                  .orElse(Double.valueOf(1.0))
                  .doubleValue();
    }

    /**
     * Get the grip of the wax.
     * 
     * @param set The equipment.
     * @param water The water temperature, in degrees Celsius.
     * @return The grip, 0 without wax.
     */
    private static double getGrip(GearSet set, double water)
    {
        return set.getModel(GearKind.WAX, Wax.class)
                  .map(wax -> Double.valueOf(wax.getGrip(water)))
                  .orElse(Double.valueOf(0.0))
                  .doubleValue();
    }

    /**
     * Go from the value of a new piece to the one of a piece worn out.
     * 
     * @param full The value of a new piece, given exactly in a new state.
     * @param least The value worn out.
     * @param state The state, from 0, worn out, to 1, new.
     * @return The value.
     */
    static double fall(double full, double least, double state)
    {
        return full - (full - least) * (1.0 - Curve.clamp(state, 0.0, 1.0));
    }
}
