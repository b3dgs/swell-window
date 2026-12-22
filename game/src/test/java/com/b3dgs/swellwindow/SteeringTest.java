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
package com.b3dgs.swellwindow;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.input.PointerButton;

/**
 * Test {@link BeachView} and {@link Steering} with a player on the sand.
 */
final class SteeringTest
{
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;
    /** Precision of the places, in meters. */
    private static final double PRECISION = 1.0E-6;
    /** Length of the beach, in meters. */
    private static final double LENGTH = 1875.0;
    /** Half of the width of the view, in meters. */
    private static final double HALF_VIEW = Tuning.VIEW_WIDTH / 2.0 / Tuning.VIEW_SCALE;
    /** Place of the player at the start, in meters. */
    private static final double START = 900.0;
    /** Sand everywhere. */
    private static final SurferWater SAND = new SurferWater()
    {
        @Override
        public double depth(double x, double y)
        {
            return -1.0;
        }

        @Override
        public Current current(double x, double y)
        {
            return Current.NONE;
        }
    };

    /** The input. */
    private final InputState input = Controls.create(Game.createResources());
    /** The player. */
    private final Surfer surfer = new Surfer(LENGTH, START, -40.0);
    /** The view. */
    private final BeachView view = new BeachView(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, LENGTH, surfer);
    /** The steering. */
    private final Steering steering = new Steering(input, view, surfer);

    /**
     * Play.
     * 
     * @param seconds The duration, in seconds.
     */
    private void play(double seconds)
    {
        final long steps = Math.round(seconds / STEP);
        for (int step = 0; step < steps; step++)
        {
            input.advance();
            view.capture();
            steering.update();
            surfer.update(STEP, steering.getMoveX(), steering.getMoveY(), SAND);
            view.update(STEP);
        }
    }

    /**
     * Hold the pointer on a place of the frame.
     * 
     * @param column The column, in pixels.
     * @param row The row, in pixels.
     */
    private void hold(double column, double row)
    {
        input.setPointer(0, column, row, true);
        input.press(PointerButton.LEFT);
    }

    /**
     * Test that the view starts centered on the player, and that places and pixels are the reverse of each other.
     */
    @Test
    void testStart()
    {
        assertEquals(START, view.getX(), PRECISION);
        assertEquals((int) ((START - HALF_VIEW) * Tuning.VIEW_SCALE), view.getLeft(1.0));
        assertEquals(Tuning.VIEW_WIDTH / 2.0, view.toScreenX(START, 1.0), PRECISION);
        assertEquals(Tuning.VIEW_HEIGHT, view.toScreenY(-Tuning.VIEW_LAND, 1.0), PRECISION);
        assertEquals(812.0, view.toX(view.toScreenX(812.0, 1.0)), PRECISION);
        assertEquals(33.0, view.toY(view.toScreenY(33.0, 1.0)), PRECISION);
    }

    /**
     * Test that the view does not move for a few steps of the player, then follows, never across the shore, and stops
     * at both ends of the beach where the player goes on.
     */
    @Test
    void testFollow()
    {
        input.press(Key.RIGHT);
        play(0.2);
        assertEquals(START, view.getX(), PRECISION);
        play(2.0);
        assertTrue(view.getX() > START + 40.0);
        assertTrue(surfer.getX() > view.getX());
        assertTrue(surfer.getX() - view.getX() < HALF_VIEW / 4.0);

        play(30.0);
        assertEquals(LENGTH - HALF_VIEW, view.getX(), PRECISION);
        assertEquals(LENGTH - Tuning.PLAYER_MARGIN, surfer.getX(), PRECISION);

        input.release(Key.RIGHT);
        input.press(Key.LEFT);
        input.press(Key.DOWN);
        play(60.0);
        assertEquals(HALF_VIEW, view.getX(), PRECISION);
        assertEquals(0, view.getLeft(1.0));
        assertEquals(Tuning.PLAYER_MARGIN, surfer.getX(), PRECISION);
        assertEquals(Tuning.VIEW_HEIGHT, view.toScreenY(-Tuning.VIEW_LAND, 1.0), PRECISION);
    }

    /**
     * Test that the view moves smoothly: a step never moves it more than the player.
     */
    @Test
    void testSmooth()
    {
        input.press(Key.RIGHT);
        double last = view.getX();
        for (int step = 0; step < 300; step++)
        {
            play(STEP);
            final double move = view.getX() - last;
            assertTrue(move >= 0.0 && move <= Tuning.PLAYER_WALK_SPEED * STEP + PRECISION, "move " + move);
            last = view.getX();
        }
        assertEquals((view.getLeft(0.0) + view.getLeft(1.0)) / 2.0, view.getLeft(0.5), 1.0);
    }

    /**
     * Test that a held pointer leads the player to its place, where it stops, and that a small move of the finger does
     * not start it again.
     */
    @Test
    void testPoint()
    {
        final double x = START + 20.0;
        final double y = -70.0;
        hold(view.toScreenX(x, 1.0), view.toScreenY(y, 1.0));
        play(0.2);
        assertTrue(surfer.getX() > START && surfer.getY() < -40.0);
        play(3.0);
        final double column = view.toScreenX(surfer.getX(), 1.0);
        assertEquals(input.getPointerX(0), column, Tuning.PLAYER_POINT_REACH * Tuning.VIEW_SCALE);
        assertEquals(y, surfer.getY(), Tuning.PLAYER_POINT_REACH);
        assertFalse(surfer.isMoving());

        final double reached = surfer.getX();
        hold(column + 6.0, view.toScreenY(surfer.getY(), 1.0));
        play(1.0);
        assertEquals(reached, surfer.getX(), PRECISION);
        hold(column + 40.0, view.toScreenY(surfer.getY(), 1.0));
        play(1.0);
        assertTrue(surfer.getX() > reached + 10.0);

        input.release(PointerButton.LEFT);
        play(STEP);
        assertFalse(surfer.isMoving());
    }

    /**
     * Test that the point held stays at its place of the beach while the view follows the player to it.
     */
    @Test
    void testPointFar()
    {
        hold(Tuning.VIEW_WIDTH - 40.0, view.toScreenY(-40.0, 1.0));
        play(10.0);

        assertEquals(START + HALF_VIEW - 20.0, surfer.getX(), Tuning.PLAYER_POINT_REACH);
        assertEquals(SurferState.STANDING, surfer.getState());
        assertTrue(view.getX() > START + HALF_VIEW / 2.0);
    }

    /**
     * Test that a point out of the limits of the player leads to the closest place, where it stands.
     */
    @Test
    void testPointLimit()
    {
        hold(Tuning.VIEW_WIDTH / 2.0, Tuning.VIEW_HEIGHT - 1.0);
        play(4.0);

        assertEquals(Tuning.PLAYER_MARGIN - Tuning.VIEW_LAND, surfer.getY(), Tuning.PLAYER_POINT_REACH);
        assertEquals(SurferState.STANDING, surfer.getState());
    }

    /**
     * Test that the keys win over the pointer, and that a pointer out of the frame does not lead.
     */
    @Test
    void testPointIgnored()
    {
        hold(0.0, Tuning.VIEW_HEIGHT / 2.0);
        input.press(Key.RIGHT);
        play(0.5);
        assertTrue(surfer.getX() > START);
        assertEquals(-40.0, surfer.getY(), PRECISION);

        input.release(Key.RIGHT);
        input.setPointer(0, 0.0, 0.0, false);
        play(0.5);
        assertFalse(surfer.isMoving());
    }
}
