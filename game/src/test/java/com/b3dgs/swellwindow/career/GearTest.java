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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.common.Board;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.common.Wetsuit;

/**
 * Test {@link Gear}.
 */
final class GearTest
{
    /**
     * Test the gear of a new game.
     */
    @Test
    void testInitial()
    {
        assertEquals(Tuning.GEAR_BOARDS, Gear.initial().boards());
        assertEquals(Tuning.GEAR_SUITS, Gear.initial().suits());
    }

    /**
     * Test that the pieces are in order, each once.
     */
    @Test
    void testOrder()
    {
        final Gear gear = new Gear(List.of(Board.GUN, Board.FISH, Board.GUN),
                                   List.of(Wetsuit.SUIT_5_4, Wetsuit.SUIT_2_2, Wetsuit.SUIT_5_4));
        assertEquals(List.of(Board.FISH, Board.GUN), gear.boards());
        assertEquals(List.of(Wetsuit.SUIT_2_2, Wetsuit.SUIT_5_4), gear.suits());
    }

    /**
     * Test that the suit is the one of the table when owned, else the nearest, else the thicker.
     */
    @Test
    void testSuit()
    {
        final List<Board> boards = List.of(Board.EGG);
        final Gear middle = new Gear(boards, List.of(Wetsuit.SUIT_3_2, Wetsuit.SUIT_4_3));
        assertEquals(Wetsuit.SUIT_3_2, middle.suitFor(Wetsuit.WATER_2_2));
        assertEquals(Wetsuit.SUIT_3_2, middle.suitFor(Wetsuit.WATER_3_2));
        assertEquals(Wetsuit.SUIT_4_3, middle.suitFor(Wetsuit.WATER_4_3));
        assertEquals(Wetsuit.SUIT_4_3, middle.suitFor(0.0));

        final Gear apart = new Gear(boards, List.of(Wetsuit.SUIT_2_2, Wetsuit.SUIT_4_3));
        assertEquals(Wetsuit.SUIT_4_3, apart.suitFor(Wetsuit.WATER_3_2));
        assertEquals(Wetsuit.SUIT_2_2, apart.suitFor(Wetsuit.WATER_2_2));
    }

    /**
     * Test that a board and a suit are needed.
     */
    @Test
    void testInvalid()
    {
        final List<Board> boards = List.of(Board.EGG);
        final List<Wetsuit> suits = List.of(Wetsuit.SUIT_2_2);
        final List<Board> noBoard = List.of();
        final List<Wetsuit> noSuit = List.of();
        assertThrows(IllegalArgumentException.class, () -> new Gear(noBoard, suits));
        assertThrows(IllegalArgumentException.class, () -> new Gear(boards, noSuit));
    }

    /**
     * Test a piece more: owned from then on, in order, once, and the gear before is not changed.
     */
    @Test
    void testWith()
    {
        final Gear gear = new Gear(List.of(Board.EGG), List.of(Wetsuit.SUIT_3_2));
        assertTrue(gear.owns(Board.EGG));
        assertFalse(gear.owns(Board.FISH));
        assertFalse(gear.owns(Wetsuit.SUIT_2_2));
        final Gear more = gear.with(Board.FISH).with(Wetsuit.SUIT_2_2);
        assertEquals(List.of(Board.FISH, Board.EGG), more.boards());
        assertEquals(List.of(Wetsuit.SUIT_2_2, Wetsuit.SUIT_3_2), more.suits());
        assertEquals(more, more.with(Board.FISH).with(Wetsuit.SUIT_2_2));
        assertFalse(gear.owns(Board.FISH));
    }
}
