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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import com.b3dgs.swellwindow.common.Utility;

/**
 * Test the models of the equipment, their pieces and their numbers.
 */
final class GearModelTest
{
    /**
     * Test the constructors of the utility classes.
     * 
     * @throws ReflectiveOperationException If a constructor is not found.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        Utility.assertConstructorPrivate(GearTuning.class);
        Utility.assertConstructorPrivate(ShopTuning.class);
    }

    /**
     * Test that every piece of a kind can be made, has a price, the one of its model in its usual material, and that its
     * color changes neither its price nor what it does.
     * 
     * @param kind The kind.
     */
    @ParameterizedTest
    @EnumSource(GearKind.class)
    void testPieces(GearKind kind)
    {
        final Set<GearPiece> pieces = new HashSet<>();
        for (final GearModel model : kind.getModels())
        {
            assertSame(kind, model.getKind());
            assertEquals(model.getPrice(), GearPiece.of(model).getPrice());
            for (final GearMaterial material : model.getMaterials())
            {
                final int price = GearPiece.of(model, material).getPrice();
                assertTrue(price > 0);
                assertEquals(0, price % ShopTuning.PRICE_STEP);
                final long same = model.getColors()
                                       .stream()
                                       .map(color -> new GearPiece(model, material, color))
                                       .filter(pieces::add)
                                       .filter(piece -> piece.getPrice() == price)
                                       .count();
                assertEquals(model.getColors().size(), same);
            }
        }
        assertFalse(pieces.isEmpty());
    }

    /**
     * Test the materials and the colors a model is not made in.
     */
    @Test
    void testNotMade()
    {
        assertEquals(List.of(GearMaterial.PLASTIC), Board.SOFT_TOP.getMaterials());
        assertThrows(IllegalArgumentException.class, () -> GearPiece.of(Board.SOFT_TOP, GearMaterial.CARBON));
        assertThrows(IllegalArgumentException.class, () -> GearPiece.of(Leash.BASIC, GearMaterial.WOOD));
        assertThrows(IllegalArgumentException.class,
                     () -> new GearPiece(Wax.COLD, GearMaterial.PLAIN, GearColor.RED));
    }

    /**
     * Test the trade of the materials: the dearer ones take less damage than fiber glass, and so does the cheap plastic,
     * which is slower.
     */
    @Test
    void testMaterials()
    {
        assertEquals(1.0, GearMaterial.FIBERGLASS.getDamage());
        for (final GearMaterial material : GearMaterial.MANY.subList(1, GearMaterial.MANY.size()))
        {
            assertTrue(material.getDamage() < 1.0, material.name());
        }
        assertTrue(GearMaterial.PLASTIC.getPrice() < 1.0);
        assertTrue(GearMaterial.PLASTIC.getPaddle() < 1.0);
        assertTrue(GearMaterial.PLASTIC.getHold() < 1.0);
        assertTrue(GearMaterial.CARBON.getPrice() > GearMaterial.WOOD.getPrice());
        assertTrue(GearMaterial.CARBON.getTurn() > GearMaterial.WOOD.getTurn());
        assertTrue(GearMaterial.CARBON.getLoss() < GearMaterial.PLASTIC.getLoss());
    }

    /**
     * Test the wax of each water: the whole range of the game has one, and a shared degree has two.
     * 
     * @param water The water temperature, in degrees Celsius.
     * @param expected The wax.
     * @param others The number of waxes made for it.
     */
    @ParameterizedTest
    @CsvSource({"8.0,COLD,1", "13.2,COLD,2", "13.8,COOL,2", "16.0,COOL,1", "19.0,WARM,1", "20.9,TROPICAL,2",
        "28.0,TROPICAL,1"})
    void testWax(double water, Wax expected, int others)
    {
        assertSame(expected, Wax.forWater(water));
        assertTrue(expected.isFor(water));
        assertEquals(1.0, expected.getGrip(water));
        assertEquals(others, List.of(Wax.values()).stream().filter(wax -> wax.isFor(water)).count());
    }

    /**
     * Test that a wax grips less and less out of its range, but always more than none.
     */
    @Test
    void testGrip()
    {
        assertEquals(1.0 - GearTuning.WAX_DEGREE, Wax.COOL.getGrip(Wax.COOL.getWarmest() + 1.0), 1.0E-9);
        assertEquals(1.0 - GearTuning.WAX_DEGREE, Wax.COOL.getGrip(Wax.COOL.getColdest() - 1.0), 1.0E-9);
        assertEquals(GearTuning.WAX_WRONG, Wax.TROPICAL.getGrip(5.0));
        assertTrue(GearTuning.WAX_WRONG > 0.0);
        final double unknown = Double.NaN;
        assertThrows(IllegalArgumentException.class, () -> Wax.forWater(unknown));
    }

    /**
     * Test that the leashes hold more with their price, and less with their wear.
     */
    @Test
    void testLeash()
    {
        Leash before = Leash.BASIC;
        for (final Leash leash : List.of(Leash.STANDARD, Leash.PREMIUM, Leash.BIG_WAVE))
        {
            assertTrue(leash.getHold(1.0) > before.getHold(1.0));
            assertTrue(leash.getPrice() > before.getPrice());
            assertTrue(leash.getHold(0.5) < leash.getHold(1.0));
            assertTrue(leash.getHold(0.0) > 0.0);
            before = leash;
        }
        assertTrue(Leash.BIG_WAVE.getHold(1.0) > 1.0);
    }

    /**
     * Test the states and the sets refused.
     */
    @Test
    void testInvalid()
    {
        final GearPiece piece = GearPiece.of(Board.EGG);
        assertThrows(IllegalArgumentException.class, () -> new GearItem(1, piece, 1.1));
        assertThrows(IllegalArgumentException.class, () -> new GearItem(1, piece, -0.1));
        final Map<GearKind, GearItem> mixed = Map.of(GearKind.LEASH, new GearItem(1, piece, 1.0));
        assertThrows(IllegalArgumentException.class, () -> new GearSet(mixed));
        assertTrue(new GearItem(1, piece, 0.0).isGone());
        assertFalse(new GearItem(1, GearPiece.of(Wetsuit.SUIT_2_2), 0.0).isGone());
    }
}
