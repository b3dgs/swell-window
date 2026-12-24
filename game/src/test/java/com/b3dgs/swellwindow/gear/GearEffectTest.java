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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/**
 * Test {@link GearEffect} and {@link GearWarning}: what each piece and its state change.
 */
final class GearEffectTest
{
    /** Water of the 4/3 mm suit and of the cool wax, in degrees Celsius. */
    private static final double WATER = 15.0;
    /** The reference: a new shortboard with all that is usual. */
    private static final GearSet SET = GearSet.complete(Board.SHORTBOARD, Wetsuit.SUIT_4_3, WATER);

    /**
     * Get what an equipment changes in the water of the test.
     * 
     * @param set The equipment.
     * @return What it changes.
     */
    private static GearEffect of(GearSet set)
    {
        return GearEffect.of(set, WATER);
    }

    /**
     * Get the reference with another piece.
     * 
     * @param piece The piece.
     * @param state The state of the piece.
     * @return What it changes.
     */
    private static GearEffect with(GearPiece piece, double state)
    {
        return of(SET.with(new GearItem(9, piece, state)));
    }

    /**
     * Test that a new and usual equipment changes nothing over the numbers of its board, to the last digit: the rules are
     * those of before the wear.
     * 
     * @param board The board.
     */
    @ParameterizedTest
    @EnumSource(Board.class)
    void testReference(Board board)
    {
        final GearEffect effect = GearEffect.of(board);
        assertEquals(new GearEffect(board.getPaddle(),
                                    board.getDive(),
                                    board.getTurn(),
                                    1.0,
                                    1.0,
                                    1.0,
                                    board.getHeight()),
                     effect);
        assertEquals(effect, of(GearSet.complete(board, Wetsuit.SUIT_4_3, WATER)));
    }

    /**
     * Test the fins: two are lively and loose, one is steady, four are fast and hold, and none barely hold.
     */
    @Test
    void testFins()
    {
        final GearEffect three = of(SET);
        final GearEffect one = with(GearPiece.of(FinSetup.SINGLE), 1.0);
        final GearEffect two = with(GearPiece.of(FinSetup.TWIN), 1.0);
        final GearEffect four = with(GearPiece.of(FinSetup.QUAD), 1.0);
        final GearEffect none = of(SET.without(GearKind.FINS));
        assertTrue(two.turn() > three.turn() && three.turn() > four.turn() && four.turn() > one.turn());
        assertTrue(four.speed() > two.speed() && two.speed() > three.speed() && three.speed() > one.speed());
        assertTrue(four.hold() > three.hold() && three.hold() > one.hold() && one.hold() > two.hold());
        assertEquals(0.0, none.hold());
        assertTrue(none.turn() < one.turn() / 2.0);
        assertTrue(none.speed() < one.speed());
        assertTrue(with(GearPiece.of(FinSetup.QUAD, GearMaterial.CARBON), 1.0).hold() > four.hold());

        // a fin lost of three
        final GearEffect left = with(GearPiece.of(FinSetup.THRUSTER), 2.0 / 3.0);
        assertTrue(left.hold() < three.hold() && left.hold() > none.hold());
        assertTrue(left.turn() < three.turn() && left.turn() > none.turn());
        assertTrue(left.speed() < three.speed() && left.speed() > none.speed());
    }

    /**
     * Test the board: its first marks are not felt, then it is slower and slower in everything.
     */
    @Test
    void testBoard()
    {
        final GearPiece board = GearPiece.of(Board.SHORTBOARD);
        assertEquals(of(SET), with(board, GearTuning.BOARD_SOUND));
        final GearEffect half = with(board, 0.4);
        final GearEffect last = with(board, 0.0);
        assertTrue(half.paddle() < of(SET).paddle() && half.speed() < of(SET).speed() && half.turn() < of(SET).turn());
        assertTrue(last.paddle() < half.paddle() && last.speed() < half.speed() && last.turn() < half.turn());
        assertEquals(1.0 - GearTuning.BOARD_LOSS_PADDLE, last.paddle(), 1.0E-9);
        final GearEffect carbon = with(GearPiece.of(Board.SHORTBOARD, GearMaterial.CARBON), 1.0);
        assertTrue(carbon.paddle() > 1.0 && carbon.speed() > 1.0 && carbon.turn() > 1.0);

        final GearEffect swim = of(SET.without(GearKind.BOARD));
        assertEquals(GearEffect.SWIM, swim);
        assertTrue(swim.paddle() < last.paddle());
    }

    /**
     * Test the grip: right with the wax of the water, less with another, none without, and the color changes nothing.
     */
    @Test
    void testGrip()
    {
        final double wrong = with(GearPiece.of(Wax.TROPICAL), 1.0).grip();
        assertEquals(1.0, with(GearPiece.of(Wax.COOL), 0.01).grip());
        assertTrue(wrong > 0.0 && wrong < 1.0);
        assertEquals(0.0, of(SET.without(GearKind.WAX)).grip());
        assertEquals(of(SET), with(new GearPiece(Board.SHORTBOARD, GearMaterial.FIBERGLASS, GearColor.GREEN), 1.0));
        assertTrue(with(GearPiece.of(Leash.BIG_WAVE), 1.0).paddle() < of(SET).paddle());
    }

    /**
     * Test that a worn suit is as if thinner, by one step of the table at least once worn out.
     */
    @Test
    void testSuit()
    {
        assertEquals(0.0, Wetsuit.getLoss(1.0));
        assertTrue(Wetsuit.getLoss(0.5) > 0.0);
        assertTrue(Wetsuit.getLoss(0.0) >= 1.0);
    }

    /**
     * Test the warnings, the worst first.
     */
    @Test
    void testWarnings()
    {
        assertEquals(List.of(), GearWarning.of(SET, WATER));
        assertEquals(List.of(GearWarning.NO_BOARD, GearWarning.NO_FINS, GearWarning.NO_LEASH, GearWarning.NO_WAX),
                     GearWarning.of(SET.without(GearKind.BOARD)
                                       .without(GearKind.FINS)
                                       .without(GearKind.LEASH)
                                       .without(GearKind.WAX),
                                    WATER));
        GearSet worn = SET;
        for (final GearItem item : SET.items().values())
        {
            worn = worn.with(item.worn(0.9));
        }
        assertEquals(List.of(GearWarning.BOARD_DAMAGED,
                             GearWarning.FIN_MISSING,
                             GearWarning.LEASH_WORN,
                             GearWarning.SUIT_WORN),
                     GearWarning.of(worn, WATER));
        assertEquals(List.of(GearWarning.WAX_UNFIT, GearWarning.SUIT_THICK), GearWarning.of(SET, 24.0));
        assertEquals(List.of(GearWarning.WAX_UNFIT, GearWarning.SUIT_THIN), GearWarning.of(SET, 10.0));
    }
}
