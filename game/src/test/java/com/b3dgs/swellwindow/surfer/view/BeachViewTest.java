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
package com.b3dgs.swellwindow.surfer.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.Current;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.paddle.PaddleInput;
import com.b3dgs.swellwindow.paddle.PaddleMeetingTest;
import com.b3dgs.swellwindow.paddle.PaddleWaves;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.SurferWater;

/**
 * Test {@link BeachView} with a player that walks on the sand and paddles.
 */
final class BeachViewTest
{
    /** Duration of a step, in seconds. */
    private static final double STEP = 1.0 / Game.RATE;
    /** Precision of the places, in meters. */
    private static final double PRECISION = 1.0E-6;
    /** Length of the beach, in meters. */
    private static final double LENGTH = 1875.0;
    /** The outer limit of the beach, in meters. */
    private static final double OUTER = SeaTuning.SEA_OUT;
    /** Width of the view on the sand, in meters. */
    private static final double WIDTH = Tuning.VIEW_WIDTH / (double) Tuning.VIEW_SCALE;
    /** Place of the player at the start, in meters. */
    private static final double START = 900.0;
    /** Largest change of the speed of the view in a step, in pixels of the frame. */
    private static final double CALM = 0.8;
    /** Sand under the shoreline, then water deeper and deeper without any current. */
    private static final SurferWater SLOPE = new SurferWater()
    {
        @Override
        public double depth(double x, double y)
        {
            return y / 30.0;
        }

        @Override
        public Current current(double x, double y)
        {
            return Current.NONE;
        }
    };

    /** The player. */
    private Surfer surfer;
    /** The view. */
    private BeachView view;

    /**
     * Place the player, and the view on it.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     */
    private void place(double x, double y)
    {
        surfer = new Surfer(LENGTH, x, y);
        view = new BeachView(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, LENGTH, surfer);
    }

    /**
     * Play a step.
     * 
     * @param moveX The move alongshore.
     * @param moveY The move across the shore.
     */
    private void advance(double moveX, double moveY)
    {
        view.capture();
        surfer.update(STEP, moveX, moveY, SLOPE);
        view.update(STEP);
    }

    /**
     * Play, the view being checked at each step to stay in the limits of the beach.
     * 
     * @param seconds The duration, in seconds.
     * @param moveX The move alongshore.
     * @param moveY The move across the shore.
     */
    private void play(double seconds, double moveX, double moveY)
    {
        final long steps = Math.round(seconds / STEP);
        for (int step = 0; step < steps; step++)
        {
            advance(moveX, moveY);
            assertInside();
        }
    }

    /**
     * Assert that the view shows nothing out of the limits of the beach.
     */
    private void assertInside()
    {
        assertTrue(view.toX(0.0) >= -PRECISION, "left " + view.toX(0.0));
        assertTrue(view.toX((double) Tuning.VIEW_WIDTH) <= LENGTH + PRECISION, "right " + view.toX((double) Tuning.VIEW_WIDTH));
        assertTrue(view.toY((double) Tuning.VIEW_HEIGHT) >= -Tuning.VIEW_LAND - PRECISION, "land");
        assertTrue(view.toY(0.0) <= OUTER + PRECISION, "outer " + view.toY(0.0));
    }

    /**
     * Get the place of the player in the frame.
     * 
     * @return The part of the width from the left.
     */
    private double getPart()
    {
        return view.toScreenX(surfer.getX()) / Tuning.VIEW_WIDTH;
    }

    /**
     * Test that the view starts centered on the player, and that places and pixels are the reverse of each other.
     */
    @Test
    void testStart()
    {
        place(START, -40.0);

        assertEquals(START, view.getX(), PRECISION);
        assertEquals(1.0, view.getZoom());
        assertEquals((int) ((START - WIDTH / 2.0) * Tuning.VIEW_SCALE), view.look(1.0).getLeft());
        assertEquals(SeaTuning.SEA_ROWS - Tuning.VIEW_HEIGHT, view.getWindow().getTop());
        assertEquals(Tuning.VIEW_WIDTH / 2.0, view.toScreenX(START), PRECISION);
        assertEquals(Tuning.VIEW_HEIGHT, view.toScreenY(-Tuning.VIEW_LAND), PRECISION);
        assertEquals(812.0, view.toX(view.toScreenX(812.0)), PRECISION);
        assertEquals(33.0, view.toY(view.toScreenY(33.0)), PRECISION);
    }

    /**
     * Test that the view settles ahead of a player that walks, to the right or to the left, the player a quarter of
     * the view behind its middle, and comes back over it at rest.
     */
    @Test
    void testLookAhead()
    {
        for (final double way : new double[] {1.0, -1.0})
        {
            place(START, -40.0);
            play(6.0, way, 0.0);
            assertEquals(0.5 - way * Tuning.VIEW_LEAD, getPart(), 0.03);
            assertEquals(1.0, view.getZoom());
            assertEquals(-Tuning.VIEW_LAND, view.toY((double) Tuning.VIEW_HEIGHT), PRECISION);

            play(8.0, 0.0, 0.0);
            assertEquals(surfer.getX(), view.getX(), 1.0);
        }
    }

    /**
     * Test that the view changes its speed little by little when the player starts, turns back and stops, and that it
     * never goes past the place it comes to.
     */
    @Test
    void testCalm()
    {
        place(START, -40.0);
        double last = view.getX();
        double lastSpeed = 0.0;
        for (int step = 0; step < 14 * Game.RATE; step++)
        {
            final double way = step < 4 * Game.RATE ? 1.0 : -1.0;
            advance(step < 9 * Game.RATE ? way : 0.0, 0.0);
            final double speed = (view.getX() - last) * Tuning.VIEW_SCALE;
            assertTrue(Math.abs(speed - lastSpeed) < CALM, "step " + step + ": " + lastSpeed + " to " + speed);
            assertTrue(Math.abs(getPart() - 0.5) < Tuning.VIEW_LEAD, "step " + step + ": " + getPart());
            last = view.getX();
            lastSpeed = speed;
        }
        view.capture();
        surfer.update(STEP, 1.0, 0.0, SLOPE);
        view.update(STEP);
        assertEquals((view.look(0.0).getLeft() + view.look(1.0).getLeft()) / 2.0, view.look(0.5).getLeft(), 1.0);
    }

    /**
     * Assert that the player is at an end of the beach: the last sand, or where the water holds it.
     * 
     * @param left The way left to the end, in meters.
     * @param water If the player is afloat.
     */
    private static void assertEnd(double left, boolean water)
    {
        if (water)
        {
            assertTrue(left > Tuning.PLAYER_MARGIN && left < SeaTuning.SEA_SIDE, "left " + left);
        }
        else
        {
            assertEquals(Tuning.PLAYER_MARGIN, left, PRECISION);
        }
    }

    /**
     * Test that the view stops at both ends of the beach, where the player goes on, on the sand and in the water.
     */
    @Test
    void testEnds()
    {
        for (final boolean water : new boolean[] {false, true})
        {
            place(START, water ? 100.0 : -40.0);
            // the whole beach, then the time for the view to stop
            final double way = LENGTH / (water ? Tuning.PLAYER_PADDLE_SPEED : Tuning.PLAYER_WALK_SPEED) + 40.0;
            play(way, 1.0, 0.0);
            assertEquals(LENGTH, view.toX((double) Tuning.VIEW_WIDTH), 0.1);
            assertEnd(LENGTH - surfer.getX(), water);
            play(way, -1.0, 0.0);
            assertEquals(0.0, view.toX(0.0), 0.1);
            assertEquals(0, view.look(1.0).getLeft());
            assertEnd(surfer.getX(), water);
        }
        assertEquals(Tuning.VIEW_WATER_ZOOM, view.getZoom());
    }

    /**
     * Test that the view stops at the outer limit and at the land limit in the water.
     */
    @Test
    void testLimitsAcross()
    {
        place(START, 280.0);
        play(60.0, 0.0, 1.0);
        assertEquals(Tuning.VIEW_WATER_ZOOM, view.getZoom());
        assertTrue(surfer.getY() > SeaTuning.SEA_LIMIT);
        assertEquals(OUTER, view.toY(0.0), 0.01);

        // afloat behind the lowest place of the view, as at the highest tides
        surfer = new Surfer(LENGTH, START, -100.0);
        view = new BeachView(Tuning.VIEW_WIDTH, Tuning.VIEW_HEIGHT, LENGTH, surfer);
        for (int step = 0; step < 3 * Game.RATE; step++)
        {
            view.capture();
            surfer.update(STEP, 0.0, 0.0, new Flood());
            view.update(STEP);
            assertInside();
        }
        assertSame(SurferState.FLOATING, surfer.getState());
        assertEquals(-Tuning.VIEW_LAND, view.toY((double) Tuning.VIEW_HEIGHT), 0.01);
    }

    /**
     * Test that the zoom goes from the sand to the water and back in its time, always the same way, without moving the
     * player much in the frame.
     */
    @Test
    void testZoom()
    {
        place(START, 0.0);
        while (surfer.getState() != SurferState.ENTERING)
        {
            assertEquals(1.0, view.getZoom());
            advance(0.0, 1.0);
        }
        assertChange(1.0, Tuning.VIEW_WATER_ZOOM);
        play(2.0, 0.0, 1.0);
        assertSame(SurferState.PADDLING, surfer.getState());

        while (surfer.getState() != SurferState.EXITING)
        {
            assertEquals(Tuning.VIEW_WATER_ZOOM, view.getZoom());
            advance(0.0, -1.0);
        }
        assertChange(Tuning.VIEW_WATER_ZOOM, 1.0);
        play(1.0, 0.0, -1.0);
        assertSame(SurferState.WALKING, surfer.getState());
        assertEquals(1.0, view.getZoom());
        play(3.0, 0.0, 0.0);
        assertEquals(-Tuning.VIEW_LAND, view.toY((double) Tuning.VIEW_HEIGHT), 0.01);
    }

    /**
     * Assert that the zoom changes in its time, the first step being done.
     * 
     * @param from The zoom before.
     * @param to The zoom after.
     */
    private void assertChange(double from, double to)
    {
        final double way = Math.signum(to - from);
        final double row = view.toScreenY(surfer.getY());
        double last = from;
        final long steps = Math.round(Tuning.VIEW_ZOOM_SECONDS / STEP);
        for (int step = 1; step < steps; step++)
        {
            assertTrue((view.getZoom() - last) * way >= 0.0, last + " to " + view.getZoom());
            assertTrue((to - view.getZoom()) * way > 0.0, "too early: " + step);
            last = view.getZoom();
            advance(0.0, way);
            assertInside();
            assertEquals(row, view.toScreenY(surfer.getY()), 40.0);
        }
        advance(0.0, way);
        assertEquals(to, view.getZoom(), PRECISION);
    }

    /**
     * Test that afloat the player rests in the lower third of the view, over 100 meters of ocean in sight.
     */
    @Test
    void testAfloat()
    {
        place(START, 60.0);
        play(3.0, 0.0, 0.0);

        assertSame(SurferState.FLOATING, surfer.getState());
        assertEquals(START, view.getX(), PRECISION);
        assertTrue(view.toScreenY(surfer.getY()) > Tuning.VIEW_HEIGHT * 2.0 / 3.0);
        assertTrue(view.toY(0.0) - surfer.getY() > 100.0);
        assertEquals(view.getY() + Tuning.VIEW_HEIGHT / 4.0 / Tuning.VIEW_SCALE, view.toY(0.0), PRECISION);
    }

    /**
     * Test the far view of a player that floats: twice as far as the view of the water, with the player at its place in
     * the frame on the whole way, then as before; places and pixels stay the reverse of each other at each scale.
     */
    @Test
    void testFar()
    {
        place(START, 150.0);
        play(8.0, 0.0, 0.0);
        final double column = view.toScreenX(surfer.getX());
        final double row = view.toScreenY(surfer.getY());
        final double near = view.toY(0.0) - surfer.getY();
        view.lookFar();
        double last = view.getZoom();
        for (int step = 0; step < FarTuning.FAR_OPEN_SECONDS * Game.RATE; step++)
        {
            advance(0.0, 0.0);
            assertTrue(view.getZoom() <= last, "zoom " + view.getZoom());
            last = view.getZoom();
            assertEquals(column, view.toScreenX(surfer.getX()), 0.1);
            assertEquals(row, view.toScreenY(surfer.getY()), 0.1);
            assertEquals(300.0, view.toScreenY(view.toY(300.0)), PRECISION);
            assertEquals(surfer.getX() + 40.0, view.toX(view.toScreenX(surfer.getX() + 40.0)), PRECISION);
        }
        assertEquals(FarTuning.FAR_ZOOM, view.getZoom(), PRECISION);
        assertEquals(2.0 * near, view.toY(0.0) - surfer.getY(), 1.0);
        assertEquals(1.0, view.getFar().getPart());

        advance(FarTuning.FAR_HOLD_SECONDS + FarTuning.FAR_CLOSE_SECONDS + 0.1);
        assertEquals(Tuning.VIEW_WATER_ZOOM, view.getZoom(), PRECISION);
        assertEquals(row, view.toScreenY(surfer.getY()), 1.0);
        assertInside();
    }

    /**
     * Go on without any move.
     * 
     * @param seconds The time, in seconds.
     */
    private void advance(double seconds)
    {
        for (int step = 0; step < seconds * Game.RATE; step++)
        {
            advance(0.0, 0.0);
        }
    }

    /**
     * Test the far view from the limit of the sea: the player comes down in the frame to show the ocean beyond what the
     * view of the water ever shows, by a move without jump, and the view comes back in its limits.
     */
    @Test
    void testFarOut()
    {
        place(START, SeaTuning.SEA_LIMIT);
        play(3.0, 0.0, 0.0);
        final double row = view.toScreenY(surfer.getY());
        assertTrue(row < Tuning.VIEW_HEIGHT / 3.0);
        view.lookFar();
        double last = row;
        for (int step = 0; step < 3 * Game.RATE; step++)
        {
            advance(0.0, 0.0);
            final double now = view.toScreenY(surfer.getY());
            assertEquals(last, now, 14.0, "a jump at step " + step);
            last = now;
        }
        assertTrue(last > Tuning.VIEW_HEIGHT / 2.0);
        assertTrue(view.toY(0.0) - surfer.getY() > 200.0);
        assertTrue(view.toY(0.0) <= SeaTuning.SEA_FAR + PRECISION);
        advance(FarTuning.FAR_HOLD_SECONDS + FarTuning.FAR_CLOSE_SECONDS + 3.0);
        assertInside();
        assertEquals(row, view.toScreenY(surfer.getY()), 1.0);
    }

    /**
     * Test that nothing opens from the sand, whose view is as far, and that the player comes back as soon as it asks,
     * or as it leaves the water.
     */
    @Test
    void testFarAsked()
    {
        place(START, -40.0);
        advance(0.0, 0.0);
        view.lookFar();
        advance(0.5);
        assertEquals(0.0, view.getFar().getPart());

        place(START, 60.0);
        advance(3.0);
        view.lookFar();
        advance(1.5);
        view.lookNear();
        advance(FarTuning.FAR_CLOSE_SECONDS + 0.05);
        assertEquals(Tuning.VIEW_WATER_ZOOM, view.getZoom(), PRECISION);
    }

    /**
     * Test that a wave that takes the player back does not bring the view back to the sand, nor make it jump.
     */
    @Test
    void testTumble()
    {
        place(START, 100.0);
        final PaddleWaves waves = PaddleMeetingTest.Fronts.of(PaddleMeetingTest.Front.at(4.0, 100.0, 2.5));
        double last = 0.0;
        boolean taken = false;
        for (int step = 1; step < 10 * Game.RATE; step++)
        {
            view.capture();
            surfer.update(STEP, new PaddleInput(0.0, 0.0, false, false, waves, step * STEP, 1.0), new Flood());
            view.update(STEP);
            if (surfer.getState() == SurferState.TUMBLING)
            {
                taken = true;
                assertEquals(Tuning.VIEW_WATER_ZOOM, view.getZoom());
                assertEquals(last, view.getY(), 0.2);
                assertInside();
            }
            last = view.getY();
        }
        assertTrue(taken);
        assertTrue(surfer.getY() < 90.0);
    }

    /**
     * Water deep enough to float everywhere.
     */
    private static final class Flood implements SurferWater
    {
        @Override
        public double depth(double x, double y)
        {
            return 2.0;
        }

        @Override
        public Current current(double x, double y)
        {
            return Current.NONE;
        }
    }
}
