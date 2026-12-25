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
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.RandomSource;

/**
 * Test {@link GearUse}: the wear of the equipment in a session, and its accidents.
 */
final class GearUseTest
{
    /** Water of the 4/3 mm suit and of the cool wax, in degrees Celsius. */
    private static final double WATER = 15.0;
    /** Water where nothing hits the sand, in meters. */
    private static final double DEEP = 3.0;
    /** Water of the shore break, in meters. */
    private static final double SHALLOW = 0.3;
    /** Number of equipments of a measure. */
    private static final int MANY = 2000;
    /** A usual equipment. */
    private static final GearSet SET = GearSet.complete(Board.FUNBOARD, Wetsuit.SUIT_4_3, WATER);

    /**
     * Take an equipment to a session of the real difficulty.
     * 
     * @param set The equipment.
     * @param seed The seed of the chances.
     * @return The equipment.
     */
    private static GearUse take(GearSet set, long seed)
    {
        return new GearUse(set, WATER, 1.0, new RandomSource(seed));
    }

    /**
     * Get the state of a piece.
     * 
     * @param gear The equipment.
     * @param kind The kind.
     * @return The state, 0 without one.
     */
    private static double getState(GearUse gear, GearKind kind)
    {
        return gear.getSet().get(kind).map(GearItem::state).orElse(0.0).doubleValue();
    }

    /**
     * Get the equipment of the test with another piece.
     * 
     * @param piece The piece.
     * @param state Its state.
     * @return The equipment.
     */
    private static GearSet with(GearPiece piece, double state)
    {
        return SET.with(new GearItem(9, piece, state));
    }

    /**
     * Count the equipments something happens to in one tumble.
     * 
     * @param set The equipment.
     * @param strength The strength of the wave.
     * @param depth The depth of the water, in meters.
     * @param event What happens.
     * @return The number of them, of {@link #MANY}.
     */
    private static int count(GearSet set, double strength, double depth, GearEvent event)
    {
        int count = 0;
        for (int seed = 0; seed < MANY; seed++)
        {
            final GearUse gear = take(set, seed);
            gear.tumble(strength, depth);
            count += gear.getEvents().contains(event) ? 1 : 0;
        }
        return count;
    }

    /**
     * Test that a suit wears with the time in the water, and that a bar of wax lasts its number of sessions.
     */
    @Test
    void testSoak()
    {
        final GearUse gear = take(SET, 1L);
        gear.soak(600.0);
        final double left = getState(gear, GearKind.SUIT);
        assertEquals(1.0 - 10.0 * GearTuning.SUIT_WEAR, left, 1.0E-9);
        gear.soak(600.0);
        assertTrue(getState(gear, GearKind.SUIT) < left);
        assertEquals(1.0 - 1.0 / GearTuning.WAX_SESSIONS, getState(gear, GearKind.WAX), 1.0E-9);

        GearSet set = SET;
        int sessions = 0;
        while (!set.get(GearKind.WAX).orElseThrow().isGone())
        {
            final GearUse session = take(set, sessions);
            session.soak(1.0);
            assertEquals(1.0, session.getEffect().grip());
            set = session.getSet();
            sessions++;
        }
        assertEquals(GearTuning.WAX_SESSIONS, sessions);
        assertThrows(IllegalArgumentException.class, () -> gear.soak(-1.0));
    }

    /**
     * Test that the time in the water step by step wears the same as at once, and that only a wave changes the looks.
     */
    @Test
    void testSteps()
    {
        final GearUse once = take(SET, 1L);
        once.soak(600.0);
        final GearUse steps = take(SET, 1L);
        for (int step = 0; step < 600 * 60; step++)
        {
            steps.soak(1.0 / 60.0);
        }
        assertEquals(0, steps.getHits());
        assertEquals(getState(once, GearKind.SUIT), getState(steps, GearKind.SUIT), 1.0E-9);
        assertSame(steps.getSet(), steps.getSet());

        steps.soak(600.0);
        steps.tumble(1.0, 3.0);
        assertEquals(1, steps.getHits());
        once.soak(600.0);
        assertEquals(getState(once, GearKind.SUIT), getState(steps, GearKind.SUIT), 1.0E-9);
    }

    /**
     * Test the way to the beach: a cover takes a part of its knocks, the better the more, and it never breaks a board.
     */
    @Test
    void testWay()
    {
        double before = getState(take(SET, 1L), GearKind.BOARD);
        assertTrue(before < 1.0 && before >= 1.0 - GearTuning.BOARD_WAY);
        for (final Cover cover : Cover.values())
        {
            final double left = getState(take(with(GearPiece.of(cover), 1.0), 1L), GearKind.BOARD);
            assertTrue(left > before, cover.name());
            before = left;
        }
        final GearUse last = take(with(GearPiece.of(Board.FUNBOARD), 0.001), 1L);
        assertEquals(0.001, getState(last, GearKind.BOARD));
        assertFalse(last.isBroken());
    }

    /**
     * Test the damage of a tumble: none away from the sand in a wave the board can take, more in a stronger one, and more
     * in the shore break; a tough material takes less.
     */
    @Test
    void testDamage()
    {
        final GearUse gear = take(SET, 1L);
        final double start = getState(gear, GearKind.BOARD);
        gear.tumble(GearTuning.BOARD_SAFE, DEEP);
        assertEquals(start, getState(gear, GearKind.BOARD));
        gear.tumble(GearTuning.BOARD_SAFE, SHALLOW);
        final double shore = getState(gear, GearKind.BOARD);
        assertTrue(shore < start);
        gear.tumble(0.95, DEEP);
        final double strong = getState(gear, GearKind.BOARD);
        assertTrue(strong < shore);
        gear.bail(0.95, DEEP);
        assertTrue(strong - getState(gear, GearKind.BOARD) < shore - strong);

        final GearUse plastic = take(with(GearPiece.of(Board.FUNBOARD, GearMaterial.PLASTIC), 1.0), 1L);
        final double before = getState(plastic, GearKind.BOARD);
        plastic.tumble(1.0, SHALLOW);
        final GearUse glass = take(SET, 1L);
        glass.tumble(1.0, SHALLOW);
        assertTrue(before - getState(plastic, GearKind.BOARD) < (start - getState(glass, GearKind.BOARD)) / 2.0);
        assertEquals(List.of(GearEvent.BOARD_DAMAGED), glass.getEvents());
        assertThrows(IllegalArgumentException.class, () -> glass.tumble(-1.0, DEEP));
        assertThrows(IllegalArgumentException.class, () -> glass.bail(1.0, Double.NaN));
    }

    /**
     * Test that a board can break in a strong wave or in the shore break, never in a small wave, more when it is
     * damaged, and always once worn out; the surfer swims then, for good.
     */
    @Test
    void testBreak()
    {
        final GearSet old = with(GearPiece.of(Board.FUNBOARD), 0.3);
        assertEquals(0, count(SET, 0.5, DEEP, GearEvent.BOARD_BROKEN));
        final int strong = count(SET, 1.0, DEEP, GearEvent.BOARD_BROKEN);
        final int shore = count(SET, 1.0, SHALLOW, GearEvent.BOARD_BROKEN);
        assertTrue(strong > 0 && strong < MANY / 20, "strong " + strong);
        assertTrue(shore > strong && shore < MANY / 5, "shore " + shore);
        assertTrue(count(old, 1.0, DEEP, GearEvent.BOARD_BROKEN) > strong);

        final GearUse gear = take(with(GearPiece.of(Board.FUNBOARD), 0.03), 1L);
        gear.tumble(1.0, SHALLOW);
        assertEquals(List.of(GearEvent.BOARD_BROKEN), gear.getEvents());
        assertTrue(gear.isBroken());
        assertFalse(gear.hasBoard());
        assertFalse(gear.getSet().has(GearKind.BOARD));
        assertTrue(gear.getSet().has(GearKind.FINS));
        assertEquals(GearEffect.SWIM, gear.getEffect());
        gear.land();
        gear.tumble(1.0, DEEP);
        assertFalse(gear.hasBoard());
        assertEquals(1, gear.getEvents().size());
    }

    /**
     * Test that a fin can be lost, more on the sand, less in carbon, one at a time until none is left.
     */
    @Test
    void testFins()
    {
        final int deep = count(SET, 0.6, DEEP, GearEvent.FIN_LOST);
        final int shore = count(SET, 0.6, SHALLOW, GearEvent.FIN_LOST);
        assertTrue(deep > 0 && deep < MANY / 20, "deep " + deep);
        assertTrue(shore > deep, "shore " + shore);
        assertTrue(count(with(GearPiece.of(FinSetup.THRUSTER, GearMaterial.CARBON), 1.0),
                         0.6,
                         SHALLOW,
                         GearEvent.FIN_LOST) < shore);

        final GearUse gear = take(SET.with(new GearItem(9, GearPiece.of(Board.FUNBOARD, GearMaterial.PLASTIC), 1.0)), 5L);
        final double full = gear.getEffect().hold();
        int lost = 0;
        while (gear.getSet().has(GearKind.FINS))
        {
            gear.tumble(0.5, DEEP);
            gear.land();
            final int now = (int) gear.getEvents().stream().filter(GearEvent.FIN_LOST::equals).count();
            assertTrue(now - lost <= 1);
            assertEquals(full * (3 - now) / 3.0, gear.getEffect().hold(), 1.0E-9);
            lost = now;
        }
        assertEquals(3, lost);
    }

    /**
     * Test that a new leash holds the waves of its quality, that a worn one snaps, and that the board then waits on the
     * sand.
     */
    @Test
    void testLeash()
    {
        assertEquals(0, count(SET, 0.8, DEEP, GearEvent.LEASH_SNAPPED));
        assertTrue(count(with(GearPiece.of(Leash.BASIC), 1.0), 0.8, DEEP, GearEvent.LEASH_SNAPPED) > 0);
        assertEquals(0, count(with(GearPiece.of(Leash.BIG_WAVE), 1.0), 1.0, DEEP, GearEvent.LEASH_SNAPPED));

        final GearUse gear = take(with(GearPiece.of(Leash.STANDARD), 0.01), 1L);
        assertTrue(gear.hasBoard());
        while (gear.hasBoard())
        {
            gear.tumble(0.5, DEEP);
        }
        assertEquals(GearEvent.LEASH_SNAPPED, gear.getEvents().get(gear.getEvents().size() - 1));
        assertFalse(gear.isBroken());
        assertFalse(gear.getSet().has(GearKind.LEASH));
        assertTrue(gear.getSet().has(GearKind.BOARD));
        assertEquals(GearEffect.SWIM, gear.getEffect());
        final GearSet waiting = gear.getSet();
        gear.tumble(1.0, DEEP);
        assertEquals(waiting, gear.getSet());

        gear.land();
        assertTrue(gear.hasBoard());
        assertEquals(GearEvent.BOARD_BACK, gear.getEvents().get(gear.getEvents().size() - 1));
        assertNotEquals(GearEffect.SWIM, gear.getEffect());
        // without leash from there, the next tumble sends it again
        gear.tumble(0.1, DEEP);
        assertEquals(GearEvent.BOARD_GONE, gear.getEvents().get(gear.getEvents().size() - 1));
        assertFalse(gear.hasBoard());
    }

    /**
     * Test that the same session does the same to the equipment, that another one does not, that the arcade difficulty
     * wears less, and that an equipment for nobody never wears.
     */
    @Test
    void testDeterminism()
    {
        final GearUse[] all = {take(SET, 7L), take(SET, 7L), take(SET, 8L),
            new GearUse(SET, WATER, GearTuning.WEAR_ARCADE, new RandomSource(7L)), GearUse.of(Board.FUNBOARD)};
        for (final GearUse gear : all)
        {
            for (int hit = 0; hit < 10; hit++)
            {
                gear.tumble(0.7, SHALLOW + hit / 10.0);
                gear.soak(60.0);
                gear.land();
            }
        }
        assertEquals(all[0].getSet(), all[1].getSet());
        assertEquals(all[0].getEvents(), all[1].getEvents());
        assertNotEquals(all[0].getSet(), all[2].getSet());
        assertTrue(getState(all[3], GearKind.BOARD) > getState(all[0], GearKind.BOARD));
        assertTrue(getState(all[3], GearKind.LEASH) > getState(all[0], GearKind.LEASH));
        assertTrue(all[4].getSet().items().values().stream().allMatch(item -> item.state() == 1.0));
        assertEquals(List.of(), all[4].getEvents());
    }
}
