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
package com.b3dgs.swellwindow.scene;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Current;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.input.TouchButtons;
import com.b3dgs.swellwindow.solid.Solid;
import com.b3dgs.swellwindow.solid.SolidKind;
import com.b3dgs.swellwindow.solid.SolidTuning;
import com.b3dgs.swellwindow.solid.Solids;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.SurferWater;
import com.b3dgs.swellwindow.surfer.view.BeachView;

/**
 * Test {@link Steering} with a player on the sand and in the water.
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
    /** The fingers and the mouse. */
    private final TouchButtons buttons = new TouchButtons(input);
    /** The player. */
    private final Surfer surfer = new Surfer(LENGTH, START, -40.0);
    /** The view. */
    private final BeachView view = new BeachView(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, LENGTH, surfer);
    /** The steering. */
    private final Steering steering = new Steering(input, buttons, view, surfer);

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
            buttons.update(false);
            steering.update(false);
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
     * Test that a held pointer leads the player to its place, where it stops, and that a small move of the finger does
     * not start it again.
     */
    @Test
    void testPoint()
    {
        final double x = START + 20.0;
        final double y = -70.0;
        hold(view.toScreenX(x), view.toScreenY(y));
        play(0.2);
        assertTrue(surfer.getX() > START && surfer.getY() < -40.0);
        play(8.0);
        final double column = view.toScreenX(surfer.getX());
        assertEquals(x, surfer.getX(), Tuning.PLAYER_POINT_REACH);
        assertEquals(y, surfer.getY(), Tuning.PLAYER_POINT_REACH);
        assertFalse(surfer.isMoving());

        final double reached = surfer.getX();
        hold(column + 6.0, view.toScreenY(surfer.getY()));
        play(1.0);
        assertEquals(reached, surfer.getX(), PRECISION);
        hold(column + 40.0, view.toScreenY(surfer.getY()));
        play(1.0);
        assertTrue(surfer.getX() > reached + 10.0);

        input.release(PointerButton.LEFT);
        play(STEP);
        assertFalse(surfer.isMoving());
    }

    /**
     * Test that a held pointer leads round what stands in the way, and beside it when it is on it.
     */
    @Test
    void testPointRound()
    {
        final Solid hut = Solid.box(SolidKind.THING, START + 40.0, -40.0, new Solid.Size(7.0, 8.0, 1.0));
        surfer.getPlace().enter(new Solids(List.of(hut), new double[0]), surfer.getX(), surfer.getY());
        hold(view.toScreenX(START + 80.0), view.toScreenY(-40.0));
        play(6.0);
        assertEquals(START + 80.0, surfer.getX(), Tuning.PLAYER_POINT_REACH);
        assertEquals(-40.0, surfer.getY(), Tuning.PLAYER_POINT_REACH);
        assertFalse(surfer.isMoving());

        hold(view.toScreenX(START + 40.0), view.toScreenY(-40.0));
        play(6.0);
        assertEquals(SolidTuning.SURFER, hut.getGap(surfer.getX(), surfer.getY()), Tuning.PLAYER_POINT_REACH);
        assertFalse(surfer.isMoving());
    }

    /**
     * Test that the point held stays at its place of the beach while the view follows the player to it.
     */
    @Test
    void testPointFar()
    {
        hold(Tuning.VIEW_WIDTH - 40.0, view.toScreenY(-40.0));
        play(15.0);

        assertEquals(START + HALF_VIEW - 20.0, surfer.getX(), Tuning.PLAYER_POINT_REACH);
        assertEquals(SurferState.STANDING, surfer.getState());
        assertEquals(surfer.getX(), view.getX(), 2.0);
    }

    /**
     * Test that in the water, the world twice as large, the player goes to the place pressed.
     */
    @Test
    void testPointInWater()
    {
        final Surfer afloat = new Surfer(LENGTH, START, 60.0);
        final BeachView closer = new BeachView(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, LENGTH, afloat);
        final Steering led = new Steering(input, buttons, closer, afloat);
        final double column = 880.0;
        final double row = 200.0;
        double x = 0.0;
        double y = 0.0;
        for (int step = 0; step < 45 * Game.RATE; step++)
        {
            if (step == 3 * Game.RATE)
            {
                assertEquals(Tuning.VIEW_WATER_ZOOM, closer.getZoom());
                // from the player at rest, four pixels in a meter
                final double scale = Tuning.VIEW_SCALE * Tuning.VIEW_WATER_ZOOM;
                x = START + (column - Tuning.VIEW_WIDTH / 2.0) / scale;
                y = 60.0 + (closer.toScreenY(60.0) - row) / scale;
                hold(column, row);
            }
            input.advance();
            closer.capture();
            buttons.update(true);
            led.update(false);
            afloat.update(STEP, led.getMoveX(), led.getMoveY(), new Deep());
            closer.update(STEP);
        }
        assertEquals(960.0, x, PRECISION);
        assertEquals(x, afloat.getX(), Tuning.PLAYER_POINT_REACH);
        assertEquals(y, afloat.getY(), Tuning.PLAYER_POINT_REACH);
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
    /**
     * Deep water everywhere, without any current.
     */
    private static final class Deep implements SurferWater
    {
        @Override
        public double depth(double x, double y)
        {
            return 3.0;
        }

        @Override
        public Current current(double x, double y)
        {
            return Current.NONE;
        }
    }
}
