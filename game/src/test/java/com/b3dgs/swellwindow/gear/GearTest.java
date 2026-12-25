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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

/**
 * Test {@link Gear}, the equipment owned and the one chosen.
 */
final class GearTest
{
    /** Water of the 4/3 mm suit and of the cool wax, in degrees Celsius. */
    private static final double COOL = 15.0;
    /** Water of the 2/2 mm suit and of the tropical wax, in degrees Celsius. */
    private static final double WARM = 23.0;

    /**
     * Get the models chosen.
     * 
     * @param gear The equipment.
     * @param kind The kind.
     * @return The model chosen of the kind.
     */
    private static GearModel getChosen(Gear gear, GearKind kind)
    {
        return gear.getSet().get(kind).orElseThrow().getModel();
    }

    /**
     * Test the equipment of a new game: complete, new and right for the water, without a warning.
     */
    @Test
    void testInitial()
    {
        final Gear gear = Gear.initial(COOL);
        assertEquals(List.of(Board.FUNBOARD), gear.getItems(GearKind.BOARD).stream().map(GearItem::getModel).toList());
        assertEquals(List.of(Wetsuit.SUIT_3_2, Wetsuit.SUIT_4_3),
                     gear.getItems(GearKind.SUIT).stream().map(GearItem::getModel).toList());
        assertEquals(GearTuning.WAX_START, gear.count(GearPiece.of(Wax.COOL)));
        assertTrue(gear.items().stream().allMatch(item -> item.state() == 1.0));
        assertEquals(Wetsuit.SUIT_4_3, getChosen(gear, GearKind.SUIT));
        assertEquals(Leash.STANDARD, getChosen(gear, GearKind.LEASH));
        assertEquals(FinSetup.THRUSTER, getChosen(gear, GearKind.FINS));
        assertFalse(gear.getSet().has(GearKind.COVER));
        assertEquals(List.of(), GearWarning.of(gear.getSet(), COOL));
    }

    /**
     * Get the suit owned nearest to the one of a water.
     * 
     * @param gear The equipment.
     * @param water The water temperature, in degrees Celsius.
     * @return The suit.
     */
    private static GearItem suitFor(Gear gear, double water)
    {
        return Gear.getNearest(gear.getItems(GearKind.SUIT), water).orElseThrow();
    }

    /**
     * Test that the suit is the one of the table when owned, else the nearest, else the thicker, the newest of two.
     */
    @Test
    void testSuit()
    {
        final List<Board> boards = List.of(Board.EGG);
        final Gear middle = Gear.of(boards, List.of(Wetsuit.SUIT_3_2, Wetsuit.SUIT_4_3), COOL);
        assertEquals(Wetsuit.SUIT_3_2, suitFor(middle, Wetsuit.WATER_2_2).getModel());
        assertEquals(Wetsuit.SUIT_3_2, suitFor(middle, Wetsuit.WATER_3_2).getModel());
        assertEquals(Wetsuit.SUIT_4_3, suitFor(middle, Wetsuit.WATER_4_3).getModel());
        assertEquals(Wetsuit.SUIT_4_3, suitFor(middle, 0.0).getModel());

        final Gear apart = Gear.of(boards, List.of(Wetsuit.SUIT_2_2, Wetsuit.SUIT_4_3), COOL);
        assertEquals(Wetsuit.SUIT_4_3, suitFor(apart, Wetsuit.WATER_3_2).getModel());
        assertEquals(Wetsuit.SUIT_2_2, suitFor(apart, Wetsuit.WATER_2_2).getModel());

        final GearItem worn = suitFor(middle, COOL).worn(0.5);
        final Gear twice = middle.after(middle.getSet().with(worn)).with(GearPiece.of(Wetsuit.SUIT_4_3), WARM);
        assertEquals(1.0, suitFor(twice, COOL).state());
    }

    /**
     * Test that several of a kind are owned, each with its number, and that what is bought is chosen at once unless it
     * does not fit the water better.
     */
    @Test
    void testBuy()
    {
        final Gear gear = Gear.initial(COOL);
        final GearPiece fish = new GearPiece(Board.FISH, GearMaterial.CARBON, GearColor.RED);
        final Gear more = gear.with(fish, COOL).with(fish, COOL);
        assertEquals(2, more.count(fish));
        assertEquals(gear.items().size() + 2, more.items().stream().map(GearItem::id).distinct().count());
        assertEquals(fish, more.getSet().get(GearKind.BOARD).orElseThrow().piece());
        assertEquals(Leash.BIG_WAVE, getChosen(gear.with(GearPiece.of(Leash.BIG_WAVE), COOL), GearKind.LEASH));
        assertEquals(Cover.SOCK, getChosen(gear.with(GearPiece.of(Cover.SOCK), COOL), GearKind.COVER));

        assertEquals(Wetsuit.SUIT_4_3, getChosen(gear.with(GearPiece.of(Wetsuit.SUIT_2_2), COOL), GearKind.SUIT));
        assertEquals(Wetsuit.SUIT_2_2, getChosen(gear.with(GearPiece.of(Wetsuit.SUIT_2_2), WARM), GearKind.SUIT));
        assertEquals(Wax.COOL, getChosen(gear.with(GearPiece.of(Wax.TROPICAL), COOL), GearKind.WAX));
        assertEquals(Wax.TROPICAL, getChosen(gear.with(GearPiece.of(Wax.TROPICAL), WARM), GearKind.WAX));
        assertEquals(gear.getSet().get(GearKind.WAX),
                     gear.with(GearPiece.of(Wax.COOL), COOL).getSet().get(GearKind.WAX));
        assertEquals(Wax.COLD, getChosen(gear.leave(GearKind.WAX).with(GearPiece.of(Wax.COLD), COOL), GearKind.WAX));
    }

    /**
     * Test the choice: a piece takes the place of the one of its kind only, and some kinds can be left.
     */
    @Test
    void testChoose()
    {
        final Gear gear = Gear.initial(COOL).with(GearPiece.of(FinSetup.TWIN), COOL);
        final GearItem thruster = gear.find(FinSetup.THRUSTER).orElseThrow();
        final Gear changed = gear.choose(thruster);
        assertTrue(changed.isChosen(thruster));
        assertFalse(changed.isChosen(gear.find(FinSetup.TWIN).orElseThrow()));
        assertEquals(gear.getSet().with(thruster), changed.getSet());

        final Gear bare = changed.leave(GearKind.LEASH);
        assertEquals(changed.getSet().without(GearKind.LEASH), bare.getSet());
        assertEquals(bare, bare.leave(GearKind.LEASH));
        assertTrue(bare.find(Leash.STANDARD).isPresent());
        assertThrows(IllegalArgumentException.class, () -> gear.leave(GearKind.BOARD));
        assertThrows(IllegalArgumentException.class, () -> gear.leave(GearKind.SUIT));
        final GearItem other = new GearItem(99, GearPiece.of(Board.GUN), 1.0);
        assertThrows(IllegalArgumentException.class, () -> gear.choose(other));
        assertEquals(Optional.empty(), gear.find(Board.GUN));
    }

    /**
     * Test the way back from a session: the pieces keep their new state and their choice, and the nearest one left takes
     * the place of what was lost or used.
     */
    @Test
    void testAfter()
    {
        final Gear gear = Gear.initial(COOL)
                              .with(GearPiece.of(FinSetup.SINGLE), COOL)
                              .with(GearPiece.of(FinSetup.QUAD), COOL)
                              .with(GearPiece.of(Board.SOFT_TOP), COOL);
        final GearSet taken = gear.getSet();
        assertEquals(gear, gear.after(taken));

        final GearItem worn = taken.get(GearKind.BOARD).orElseThrow().worn(0.25);
        final Gear used = gear.after(taken.with(worn));
        assertEquals(0.75, used.getSet().get(GearKind.BOARD).orElseThrow().state());
        assertEquals(gear.chosen(), used.chosen());

        final Gear lost = gear.after(taken.without(GearKind.BOARD).without(GearKind.FINS).without(GearKind.LEASH));
        assertEquals(gear.items().size() - 3, lost.items().size());
        assertEquals(Board.FUNBOARD, getChosen(lost, GearKind.BOARD));
        assertEquals(FinSetup.THRUSTER, getChosen(lost, GearKind.FINS));
        assertFalse(lost.getSet().has(GearKind.LEASH));

        // the nearest board by its size, not by its place in the list
        final Gear quiver = Gear.initial(COOL)
                               .with(GearPiece.of(Board.GUN), COOL)
                               .with(GearPiece.of(Board.SOFT_TOP), COOL)
                               .with(GearPiece.of(Board.LONGBOARD), COOL);
        assertEquals(Board.LONGBOARD, getChosen(quiver, GearKind.BOARD));
        assertEquals(Board.SOFT_TOP, getChosen(quiver.after(quiver.getSet().without(GearKind.BOARD)), GearKind.BOARD));

        // the next bar of the same wax
        final GearItem bar = taken.get(GearKind.WAX).orElseThrow();
        final Gear waxed = gear.after(taken.with(bar.worn(1.0)));
        assertEquals(GearTuning.WAX_START - 1, waxed.getItems(GearKind.WAX).size());
        assertEquals(Wax.COOL, getChosen(waxed, GearKind.WAX));
        assertFalse(waxed.isChosen(bar));

        // without any board left there is nothing to choose
        final Gear bare = Gear.initial(COOL);
        assertFalse(bare.after(bare.getSet().without(GearKind.BOARD)).getSet().has(GearKind.BOARD));
        // a suit worn out is still there
        final GearItem suit = taken.get(GearKind.SUIT).orElseThrow().worn(1.0);
        assertEquals(Optional.of(suit), gear.after(taken.with(suit)).getSet().get(GearKind.SUIT));
    }

    /**
     * Test the equipments refused.
     */
    @Test
    void testInvalid()
    {
        final List<Board> boards = List.of(Board.EGG);
        final List<Wetsuit> bare = List.of();
        assertThrows(IllegalArgumentException.class, () -> Gear.of(boards, bare, COOL));
        final GearItem suit = new GearItem(1, GearPiece.of(Wetsuit.SUIT_2_2), 1.0);
        final GearItem board = new GearItem(2, GearPiece.of(Board.EGG), 1.0);
        final List<GearItem> both = List.of(suit, board);
        assertEquals(both, new Gear(both, Set.of(1, 2)).items());
        for (final Set<Integer> chosen : List.of(Set.of(1), Set.of(2), Set.of(1, 2, 3)))
        {
            assertThrows(IllegalArgumentException.class, () -> new Gear(both, chosen));
        }
        final Set<Integer> first = Set.of(1);
        final List<GearItem> same = List.of(suit, new GearItem(1, GearPiece.of(Board.EGG), 1.0));
        assertThrows(IllegalArgumentException.class, () -> new Gear(same, first));
        final Set<Integer> all = Set.of(1, 2, 3);
        final List<GearItem> two = List.of(suit, board, new GearItem(3, GearPiece.of(Board.GUN), 1.0));
        assertThrows(IllegalArgumentException.class, () -> new Gear(two, all));
    }

    /**
     * Test that the same pieces in the same state are together, the one chosen standing for them.
     */
    @Test
    void testStacks()
    {
        final GearPiece blue = new GearPiece(Leash.BASIC, GearMaterial.PLAIN, GearColor.BLUE);
        Gear gear = Gear.initial(15.0);
        for (final GearPiece piece : List.of(blue, GearPiece.of(Leash.BASIC), blue))
        {
            gear = gear.with(piece, 15.0);
        }
        final List<GearStack> stacks = gear.getStacks(GearKind.LEASH);
        assertEquals(3, stacks.size());
        assertEquals(new GearStack(gear.getSet().get(GearKind.LEASH).orElseThrow(), 2), stacks.get(0));
        assertEquals(blue, stacks.get(0).item().piece());
        assertEquals(Leash.STANDARD, stacks.get(2).item().getModel());
        assertEquals(1, stacks.get(2).count());

        final GearItem worn = new GearItem(stacks.get(0).item().id(), blue, 0.5);
        final List<GearStack> after = gear.after(gear.getSet().with(worn)).getStacks(GearKind.LEASH);
        assertEquals(4, after.size());
        assertEquals(1, after.get(0).count());
        assertEquals(new GearStack(worn, 1), after.get(2));
        assertEquals(List.of(), gear.getStacks(GearKind.COVER));
    }

    /**
     * Test the nearest piece of another model, in the materials and the colors it is made in.
     */
    @Test
    void testAs()
    {
        final GearPiece wood = new GearPiece(Board.FISH, GearMaterial.WOOD, GearColor.BLUE);
        assertEquals(new GearPiece(Board.GUN, GearMaterial.WOOD, GearColor.BLUE), wood.as(Board.GUN));
        assertEquals(new GearPiece(Board.SOFT_TOP, GearMaterial.PLASTIC, GearColor.BLUE), wood.as(Board.SOFT_TOP));
        assertEquals(GearPiece.of(Wax.COLD), wood.as(Wax.COLD));
    }
}
