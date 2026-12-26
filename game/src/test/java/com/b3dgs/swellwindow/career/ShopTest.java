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
package com.b3dgs.swellwindow.career;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.body.Character;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.gear.Gear;
import com.b3dgs.swellwindow.gear.GearItem;
import com.b3dgs.swellwindow.gear.GearKind;
import com.b3dgs.swellwindow.gear.GearModel;
import com.b3dgs.swellwindow.gear.GearPiece;
import com.b3dgs.swellwindow.gear.Leash;
import com.b3dgs.swellwindow.gear.Wetsuit;

/**
 * Test the purchases of a {@link Career} in the surf shop (REQ-11).
 */
final class ShopTest
{
    /**
     * Get all that the shop sells.
     * 
     * @return The pieces.
     */
    private static List<GearPiece> getPieces()
    {
        final List<GearPiece> pieces = new ArrayList<>();
        for (final GearKind kind : GearKind.values())
        {
            kind.getModels().forEach(model -> pieces.add(GearPiece.of(model)));
        }
        return pieces;
    }

    /**
     * Let the days pass until a piece can be paid.
     * 
     * @param career The game.
     * @param piece The piece.
     */
    private static void save(Career career, GearPiece piece)
    {
        while (career.getCharacter().money() < piece.getPrice())
        {
            career.nextDay();
        }
    }

    /**
     * Test the prices: one for each piece, some within the money of a new game and some over it.
     */
    @Test
    void testPrices()
    {
        final Career career = new Career(Tuning.CAREER_SEED);
        int cheap = 0;
        int dear = 0;
        for (final GearPiece piece : getPieces())
        {
            assertTrue(piece.getPrice() > 0, piece.toString());
            if (piece.getPrice() > career.getCharacter().money())
            {
                dear++;
            }
            else if (!career.getGear().find(piece.model()).isPresent())
            {
                cheap++;
            }
        }
        assertTrue(cheap > 0);
        assertTrue(dear > 0);
    }

    /**
     * Test a purchase: the money goes, the piece is owned, as many times as it is bought, and a
     * board is the one of the next sessions.
     */
    @Test
    void testBuy()
    {
        final Career career = new Career(Tuning.CAREER_SEED);
        final int money = career.getCharacter().money();
        final GearPiece board = GearPiece.of(Board.SOFT_TOP);
        assertFalse(career.getGear().find(board.model()).isPresent());
        assertThrows(IllegalArgumentException.class, () -> career.choose(Board.SOFT_TOP));
        assertEquals(Optional.empty(), career.buyRefusal(board));
        assertEquals(Optional.empty(), career.buy(board));
        assertTrue(career.getGear().find(board.model()).isPresent());
        assertEquals(Board.SOFT_TOP, career.getGear().getSet().getBoard().orElseThrow());
        assertEquals(money - board.getPrice(), career.getCharacter().money());

        // the same one again
        assertEquals(Optional.empty(), career.buy(board));
        assertEquals(2, career.getGear().count(board));

        career.choose(Board.FUNBOARD);
        assertEquals(Board.FUNBOARD, career.getGear().getSet().getBoard().orElseThrow());
    }

    /**
     * Test that a piece over the money is refused and changes nothing, until the days at work pay it.
     */
    @Test
    void testNotAffordable()
    {
        final Career career = new Career(Tuning.CAREER_SEED);
        final CareerState state = career.getState();
        assertEquals(Optional.of(FlowRefusal.NOT_ENOUGH_MONEY), career.buy(GearPiece.of(Board.LONGBOARD)));
        assertEquals(state, career.getState());
        save(career, GearPiece.of(Board.LONGBOARD));
        assertEquals(Optional.empty(), career.buy(GearPiece.of(Board.LONGBOARD)));
        assertTrue(career.getGear().find(Board.LONGBOARD).isPresent());
        final Character character = career.getCharacter();
        final int tooMuch = character.money() + 1;
        assertThrows(IllegalArgumentException.class, () -> character.spent(tooMuch));
        assertThrows(IllegalArgumentException.class, () -> character.spent(-1));
        assertEquals(0, character.spent(character.money()).money());
    }

    /**
     * Test that a suit is worn at once when it is the one of the water, and only then, and that the next
     * days keep it.
     */
    @Test
    void testSuit()
    {
        final Career career = new Career(Tuning.CAREER_SEED);
        final Wetsuit worn = career.getGear().getSet().getSuit().orElseThrow();
        assertEquals(Wetsuit.forWater(career.getWater()), worn);
        assertEquals(Optional.empty(), career.buy(GearPiece.of(Wetsuit.SUIT_2_2)));
        assertEquals(worn, career.getGear().getSet().getSuit().orElseThrow());

        while (Wetsuit.forWater(career.getWater()) != Wetsuit.SUIT_5_4
               || career.getCharacter().money() < Wetsuit.SUIT_5_4.getPrice())
        {
            career.nextDay();
        }
        assertNotEquals(Wetsuit.SUIT_5_4, career.getGear().getSet().getSuit().orElseThrow());
        assertEquals(Optional.empty(), career.buy(GearPiece.of(Wetsuit.SUIT_5_4)));
        assertEquals(Wetsuit.SUIT_5_4, career.getGear().getSet().getSuit().orElseThrow());
        while (Wetsuit.forWater(career.getWater()) != Wetsuit.SUIT_2_2)
        {
            career.nextDay();
        }
        assertEquals(Wetsuit.SUIT_5_4, career.getGear().getSet().getSuit().orElseThrow());
    }

    /**
     * Test that everything can be bought with time.
     */
    @Test
    void testAll()
    {
        final Career career = new Career(Tuning.CAREER_SEED);
        for (final GearPiece piece : getPieces())
        {
            if (!career.getGear().find(piece.model()).isPresent())
            {
                save(career, piece);
                assertEquals(Optional.empty(), career.buy(piece), piece.toString());
            }
        }
        for (final GearKind kind : GearKind.values())
        {
            assertTrue(kind.getModels().stream().allMatch(model -> career.getGear().find(model).isPresent()));
        }
    }

    /**
     * Create a game with a second board, worn, and other worn pieces.
     * 
     * @param money The money spent before.
     * @return The game.
     */
    private static Career createWorn(int money)
    {
        final Career career = new Career(Tuning.CAREER_SEED);
        final List<GearItem> items = new ArrayList<>(career.getGear().items());
        for (final GearModel model : List.of(Board.EGG, Leash.STANDARD, Wetsuit.SUIT_2_2))
        {
            items.add(new GearItem(items.size() + 1, GearPiece.of(model), 0.5));
        }
        final CareerState state = career.getState();
        return new Career(new CareerState(state.seed(),
                                          state.day(),
                                          state.timeOfDay(),
                                          state.sessions(),
                                          state.fatigue(),
                                          state.character().spent(money),
                                          state.before(),
                                          state.leaves(),
                                          new Gear(items, career.getGear().chosen()),
                                          state.log(),
                                          state.grudges()));
    }

    /**
     * Test the repairs: a worn board and a worn suit come back at 90% for a part of their price, never as new; a leash
     * is not repaired, nor a piece in a good state, nor without the money.
     */
    @Test
    void testRepair()
    {
        final Career career = createWorn(0);
        final int money = career.getCharacter().money();
        final GearItem egg = career.getGear().find(Board.EGG).orElseThrow();
        assertEquals(100, egg.getRepairPrice());
        assertEquals(Optional.empty(), career.repair(egg));
        assertEquals(money - 100, career.getCharacter().money());
        final GearItem repaired = career.getGear().find(Board.EGG).orElseThrow();
        assertEquals(0.9, repaired.state());
        assertEquals(egg.id(), repaired.id());
        assertEquals(Board.FUNBOARD, career.getGear().getSet().getBoard().orElseThrow());
        assertEquals(Optional.of(FlowRefusal.NO_REPAIR), career.repair(repaired));
        assertEquals(0, repaired.getRepairPrice());
        assertEquals(Optional.empty(), career.repair(career.getGear().find(Wetsuit.SUIT_2_2).orElseThrow()));
        final GearItem leash = career.getGear().items().get(career.getGear().items().size() - 2);
        assertEquals(Leash.STANDARD, leash.getModel());
        assertEquals(Optional.of(FlowRefusal.NO_REPAIR), career.repairRefusal(leash));

        final Career poor = createWorn(money - 99);
        assertEquals(Optional.of(FlowRefusal.NOT_ENOUGH_MONEY), poor.repair(egg));
        assertEquals(99, poor.getCharacter().money());
        assertEquals(0.5, poor.getGear().find(Board.EGG).orElseThrow().state());
    }

    /**
     * Test the sales: a part of the price by the state, never what a repair or a purchase cost; the nearest piece left
     * is chosen, none for what a session can do without; the last board and the last suit stay.
     */
    @Test
    void testSell()
    {
        final Career career = createWorn(0);
        final int money = career.getCharacter().money();
        final GearItem funboard = career.getGear().find(Board.FUNBOARD).orElseThrow();
        assertEquals(180, funboard.getResalePrice());
        assertEquals(Optional.empty(), career.sell(funboard));
        assertEquals(money + 180, career.getCharacter().money());
        final GearItem egg = career.getGear().getSet().get(GearKind.BOARD).orElseThrow();
        assertEquals(Board.EGG, egg.getModel());
        assertEquals(Optional.of(FlowRefusal.LAST_PIECE), career.sell(egg));
        assertEquals(1, career.getGear().getItems(GearKind.BOARD).size());
        assertThrows(IllegalArgumentException.class, () -> career.sell(funboard));

        career.getGear().getItems(GearKind.LEASH).forEach(career::sell);
        assertFalse(career.getGear().getSet().has(GearKind.LEASH));
        final int suits = career.getGear().getItems(GearKind.SUIT).size();
        final List<Optional<FlowRefusal>> refusals = new ArrayList<>();
        career.getGear().getItems(GearKind.SUIT).forEach(suit -> refusals.add(career.sell(suit)));
        assertEquals(suits - 1L, refusals.stream().filter(Optional::isEmpty).count());

        for (final GearPiece piece : getPieces())
        {
            final GearItem worn = new GearItem(1, piece, 0.5);
            final GearItem repaired = worn.repaired();
            assertTrue(new GearItem(1, piece, 1.0).getResalePrice() < piece.getPrice());
            assertTrue(repaired.getResalePrice() - worn.getResalePrice() <= worn.getRepairPrice());
        }
    }
}
