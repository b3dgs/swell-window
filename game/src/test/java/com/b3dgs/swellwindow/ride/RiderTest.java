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
package com.b3dgs.swellwindow.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.gear.Board;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * Test {@link Rider}.
 */
final class RiderTest
{
    /** Precision. */
    private static final double PRECISION = 1.0E-9;
    /** A beginner. */
    private static final Rider RIDER = new Rider(0.1, Board.FUNBOARD, 0.0);

    /**
     * Get a wave.
     * 
     * @param height The height in deep water, in meters.
     * @param wind The wind.
     * @return The wave.
     */
    private static RideWave wave(double height, Wind wind)
    {
        final RideSea sea = new RideSea(0.9, PeelSide.LEFT, new Swell(height, 11.0, 0.0));
        sea.advance(1.0);
        return new RideWave(sea.getField(), sea.getField().getBreakers().get(0), wind);
    }

    /**
     * Test the bounds.
     */
    @Test
    void testBounds()
    {
        assertThrows(IllegalArgumentException.class, () -> new Rider(1.1, Board.FISH, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new Rider(-0.1, Board.FISH, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new Rider(0.5, Board.FISH, 1.1));
        assertThrows(IllegalArgumentException.class, () -> new Rider(Double.NaN, Board.FISH, 0.0));
    }

    /**
     * Test that a board suits its waves.
     */
    @Test
    void testSuit()
    {
        assertEquals(1.0, RIDER.getSuit(Board.FUNBOARD.getHeight()), PRECISION);
        assertEquals(0.0, RIDER.getSuit(9.0), PRECISION);
        final Rider longboard = new Rider(0.1, Board.LONGBOARD, 0.0);
        final Rider gun = new Rider(0.1, Board.GUN, 0.0);
        assertTrue(longboard.getSuit(0.7) > gun.getSuit(0.7));
        assertTrue(longboard.getSuit(3.0) < gun.getSuit(3.0));
        assertTrue(longboard.getTurn() < new Rider(0.1, Board.SHORTBOARD, 0.0).getTurn());
    }

    /**
     * Test the paddling: faster with the presses and the board, slower with the fatigue, never as fast as the wave.
     */
    @Test
    void testPaddle()
    {
        final Rider shortboard = new Rider(0.1, Board.SHORTBOARD, 0.0);
        assertEquals(RideTuning.TAKEOFF_PADDLE_SLOW, shortboard.getPaddle(0.0), PRECISION);
        assertEquals(RideTuning.TAKEOFF_PADDLE_FAST, shortboard.getPaddle(Tuning.SPRINT_RATE), PRECISION);
        assertEquals(shortboard.getPaddle(Tuning.SPRINT_RATE), shortboard.getPaddle(100.0), PRECISION);
        assertTrue(RIDER.getPaddle(3.0) > shortboard.getPaddle(3.0));
        assertTrue(new Rider(0.1, Board.FUNBOARD, 1.0).getPaddle(3.0) < RIDER.getPaddle(3.0));
        assertTrue(new Rider(0.1, Board.LONGBOARD, 0.0).getPaddle(100.0) <= RideTuning.TAKEOFF_PADDLE_MAX);
    }

    /**
     * Test what a longer board changes: it glides on a wave sooner and stands up easier, and its turns are narrower and
     * harder.
     */
    @Test
    void testLength()
    {
        final Rider shortboard = new Rider(0.1, Board.SHORTBOARD, 0.0);
        final Rider longboard = new Rider(0.1, Board.LONGBOARD, 0.0);
        final RideWave wave = wave(0.6, RideSea.GLASSY);
        assertEquals(0.0, shortboard.getGlide());
        assertEquals(1.0, shortboard.getWidth(), PRECISION);
        assertEquals(shortboard.getDifficulty(0.3, wave), shortboard.getTurnDifficulty(0.3, wave), PRECISION);
        assertEquals(shortboard.getDifficulty(0.3, wave),
                     shortboard.getStandDifficulty(0.3, wave, wave.getHeight()),
                     PRECISION);
        assertTrue(longboard.getGlide() > 0.1);
        assertTrue(longboard.getWidth() < 0.8);
        assertTrue(longboard.getTurnDifficulty(0.3, wave) > longboard.getDifficulty(0.3, wave) + 0.1);
        assertTrue(longboard.getStandDifficulty(0.3, wave, wave.getHeight()) < longboard.getDifficulty(0.3, wave) - 0.1);
        // a wave taken lower is easier
        assertTrue(shortboard.getStandDifficulty(0.3, wave, 0.3) < shortboard.getStandDifficulty(0.3, wave, 0.9));
    }

    /**
     * Test the speed held: with the height, the level and the wind, up to a bound.
     */
    @Test
    void testHeldSpeed()
    {
        final Rider expert = new Rider(1.0, Board.FUNBOARD, 0.0);
        assertEquals(Tuning.SURFER_SPEED * RideTuning.RIDE_SPEED_EXPERT,
                     expert.getHeldSpeed(RideTuning.RIDE_SPEED_HEIGHT, 1.0),
                     PRECISION);
        assertTrue(RIDER.getHeldSpeed(1.0, 1.0) < RIDER.getHeldSpeed(2.0, 1.0));
        assertTrue(RIDER.getHeldSpeed(1.0, 0.0) < RIDER.getHeldSpeed(1.0, 1.0));
        assertTrue(RIDER.getHeldSpeed(1.0, 1.0) < expert.getHeldSpeed(1.0, 1.0));
        assertEquals(RideTuning.RIDE_SPEED_MAX, expert.getHeldSpeed(9.0, 1.0), PRECISION);
    }

    /**
     * Test the difficulty: more with the wave, the wind, the fatigue and a wrong board, less with the level.
     */
    @Test
    void testDifficulty()
    {
        final RideWave small = wave(0.6, RideSea.GLASSY);
        final double base = RIDER.getDifficulty(0.1, small);
        assertTrue(base < RIDER.getDifficulty(0.2, small));
        assertTrue(base < RIDER.getDifficulty(0.1, wave(1.5, RideSea.GLASSY)));
        assertTrue(base < RIDER.getDifficulty(0.1, wave(0.6, new Wind(0.0, 20.0))));
        assertTrue(base < new Rider(0.1, Board.FUNBOARD, 1.0).getDifficulty(0.1, small));
        assertTrue(base < new Rider(0.1, Board.GUN, 0.0).getDifficulty(0.1, small));
        assertTrue(base > new Rider(0.8, Board.FUNBOARD, 0.0).getDifficulty(0.1, small));
        assertEquals(1.0, RIDER.getDifficulty(1.0, wave(3.0, new Wind(0.0, 30.0))));
        assertEquals(0.0, new Rider(1.0, Board.FUNBOARD, 0.0).getDifficulty(0.0, small));
    }
}
