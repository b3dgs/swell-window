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

import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.input.TouchScreen;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.view.BeachView;
import com.b3dgs.swellwindow.surfer.view.FarTuning;

/**
 * Test the far view in a session: what opens it, and that it changes nothing but what is seen.
 */
final class SceneFarTest
{
    /** Distance from the shoreline of a player who waits for the waves, in meters. */
    private static final double LINEUP = 190.0;
    /** Time on the sand before the player leaves it, in seconds: a wave then breaks before it. */
    private static final double WAIT = 48.0;
    /** Precision of a zoom. */
    private static final double PRECISION = 1.0E-9;

    /**
     * Paddle out to the lineup as the best player does, and wait there until no wave is met.
     * 
     * @param robot The player.
     */
    private static void goOut(PaddleRobot robot)
    {
        while (robot.getSurfer().getY() < LINEUP)
        {
            robot.playBest();
        }
        robot.step(0.0, false, false);
    }

    /**
     * Wait.
     * 
     * @param robot The player.
     * @param seconds The time, in seconds.
     */
    private static void rest(PaddleRobot robot, double seconds)
    {
        for (int step = 0; step < seconds * Game.RATE; step++)
        {
            robot.step(0.0, false, false);
        }
    }

    /**
     * Turn the wheel by a notch, as a device tells it.
     * 
     * @param robot The player.
     * @param notch The way.
     */
    private static void turn(PaddleRobot robot, int notch)
    {
        robot.getInput().press(notch);
        robot.getInput().release(notch);
        robot.advance();
    }

    /**
     * Test the wheel of the mouse and the key in the lineup: back to look far, forward to come back, and that the turn
     * neither paddles nor is a mouse in the hand.
     */
    @Test
    void testWheel()
    {
        try (PaddleRobot robot = new PaddleRobot())
        {
            goOut(robot);
            final BeachView view = robot.getScene().getView();
            assertEquals(Tuning.VIEW_WATER_ZOOM, view.getZoom(), PRECISION);
            turn(robot, PointerButton.WHEEL_DOWN);
            assertTrue(view.getFar().isAsked());
            assertFalse(robot.getScene().getPlayer().isMouse());
            assertEquals(SurferState.FLOATING, robot.getSurfer().getState());
            rest(robot, FarTuning.FAR_OPEN_SECONDS);
            assertEquals(FarTuning.FAR_ZOOM, view.getZoom(), PRECISION);
            turn(robot, PointerButton.WHEEL_UP);
            assertFalse(view.getFar().isAsked());
            rest(robot, FarTuning.FAR_CLOSE_SECONDS);
            assertEquals(Tuning.VIEW_WATER_ZOOM, view.getZoom(), PRECISION);

            robot.getInput().press(Key.C);
            robot.advance();
            assertTrue(view.getFar().isAsked());
        }
    }

    /**
     * Test two fingers brought closer on a touch screen, and spread again.
     */
    @Test
    void testPinch()
    {
        try (PaddleRobot robot = new PaddleRobot(PaddleRobot.CALM_DAY,
                                                 PaddleRobot.CALM_SLOT,
                                                 Strings.REFERENCE,
                                                 () -> true))
        {
            goOut(robot);
            final TouchScreen screen = new TouchScreen(robot.getInput());
            for (final double half : new double[] {150.0, 100.0})
            {
                screen.touch(0, 500.0 - half, 300.0);
                screen.touch(1, 500.0 + half, 300.0);
                robot.advance();
            }
            assertTrue(robot.getScene().getView().getFar().isAsked());
            screen.touch(0, 350.0, 300.0);
            screen.touch(1, 650.0, 300.0);
            robot.advance();
            assertFalse(robot.getScene().getView().getFar().isAsked());
        }
    }

    /**
     * Get what the rules know of a session.
     * 
     * @param robot The player.
     * @return The state, the place, the energies, the waves and the others.
     */
    private static List<Object> getState(PaddleRobot robot)
    {
        final Surfer surfer = robot.getSurfer();
        return List.of(surfer.getState(),
                       Double.valueOf(surfer.getX()),
                       Double.valueOf(surfer.getY()),
                       Double.valueOf(surfer.getEnergy().getEndurance().getLevel()),
                       robot.getMet(),
                       robot.getScene().getField().getBreakers().stream().map(Breaker::getWave).toList(),
                       robot.getScene()
                            .getPlayer()
                            .getOthers()
                            .getAll()
                            .stream()
                            .map(other -> List.of(Double.valueOf(other.getX()), Double.valueOf(other.getY())))
                            .toList());
    }

    /**
     * Test that a session is the same for a player who looks far all the time as for one who never does.
     */
    @Test
    void testNothingChanges()
    {
        try (PaddleRobot near = new PaddleRobot(); PaddleRobot far = new PaddleRobot())
        {
            rest(near, WAIT);
            rest(far, WAIT);
            boolean looked = false;
            for (int step = 0; step < 90 * Game.RATE; step++)
            {
                far.getScene().getView().lookFar();
                near.playBest();
                far.playBest();
                looked |= far.getScene().getView().getFar().getPart() >= 1.0;
                assertEquals(near.getSurfer().getY(), far.getSurfer().getY());
            }
            assertTrue(looked);
            assertFalse(near.getMet().isEmpty());
            assertEquals(getState(near), getState(far));
        }
    }

    /**
     * Test that a point held leads to the place it shows, at the far scale too.
     */
    @Test
    void testPoint()
    {
        try (PaddleRobot robot = new PaddleRobot())
        {
            goOut(robot);
            final BeachView view = robot.getScene().getView();
            view.lookFar();
            rest(robot, 2.0);
            final double x = robot.getSurfer().getX() + 14.0;
            final double y = robot.getSurfer().getY() + 9.0;
            robot.getInput().setPointer(0, view.toScreenX(x), view.toScreenY(y), true);
            robot.getInput().press(PointerButton.LEFT);
            for (int step = 0; step < 10 * Game.RATE; step++)
            {
                robot.advance();
            }
            assertEquals(x, robot.getSurfer().getX(), Tuning.PLAYER_POINT_LEAVE);
            assertEquals(y, robot.getSurfer().getY(), Tuning.PLAYER_POINT_LEAVE);
        }
    }

    /**
     * Test that a wave to answer closes the far view before its press is due, and that it does not open meanwhile.
     */
    @Test
    void testWave()
    {
        try (PaddleRobot robot = new PaddleRobot())
        {
            final BeachView view = robot.getScene().getView();
            rest(robot, WAIT);
            while (robot.getMet().isEmpty())
            {
                view.lookFar();
                final boolean press = robot.isBest();
                robot.step(1.0, press, false);
                assertTrue(!press || view.getFar().getPart() < 0.05, "part " + view.getFar().getPart());
            }
            assertFalse(view.isFarOffered());
        }
    }

    /**
     * Test that the far view is drawn to its top, beyond the sea of the other views, with the lines of the waves there.
     */
    @Test
    void testDraw()
    {
        try (PaddleRobot robot = PaddleRobot.big())
        {
            goOut(robot);
            final int lines = robot.getScene().getSwellLines();
            robot.getScene().getView().lookFar();
            rest(robot, 1.5);
            final double top = robot.getScene().getView().toY(0.0);
            assertTrue(top > SeaTuning.SEA_OUT + 20.0, "top " + top);
            assertTrue(robot.getScene().getSwellLines() > lines, "lines " + lines);
            assertTrue(robot.draw()
                            .stream()
                            .anyMatch(command -> command.getSourceWidth() == command.getSourceHeight()
                                                 && command.getY() <= 0.0F));
        }
    }
}
