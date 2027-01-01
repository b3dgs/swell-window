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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.b3dgs.lionengine.input.Action;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.input.TouchButtons;
import com.b3dgs.swellwindow.input.TouchScreen;
import com.b3dgs.swellwindow.lookout.LookoutTuning;
import com.b3dgs.swellwindow.others.Other;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.settings.Strings;
import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * Test {@link LookoutStage}: what opens and closes the lookout, and that it changes nothing of the session.
 */
final class LookoutStageTest
{
    /** The longest wait for the picture, the first time, in steps. */
    private static final int OPENING = 2 * Game.RATE;
    /** The columns of the image of the ripples, in pixels. */
    private static final int WIDEST = 1280;
    /** Precision of a place, in meters. */
    private static final double PRECISION = 1.0E-9;

    /**
     * Press a key and release it.
     * 
     * @param robot The player.
     * @param key The key.
     */
    private static void press(PaddleRobot robot, int key)
    {
        robot.getInput().press(key);
        robot.advance();
        robot.getInput().release(key);
        robot.advance();
    }

    /**
     * Wait with no key held.
     * 
     * @param robot The player.
     * @param steps The number of steps.
     */
    private static void rest(PaddleRobot robot, int steps)
    {
        for (int step = 0; step < steps; step++)
        {
            robot.advance();
        }
    }

    /**
     * Open the lookout with the key and wait for the picture.
     * 
     * @param robot The player, on the sand.
     * @return The lookout.
     */
    private static LookoutStage open(PaddleRobot robot)
    {
        final LookoutStage lookout = robot.getScene().getLookout();
        press(robot, Key.V);
        assertTrue(lookout.isOpen());
        rest(robot, OPENING);
        assertTrue(lookout.isShown());
        return lookout;
    }

    /**
     * Test the keys and the buttons that open it on the sand: nothing is loaded nor shown before, and the picture
     * comes behind the mist.
     * 
     * @param key The key or the button.
     */
    @ParameterizedTest
    @ValueSource(ints = {Key.V, Key.C, PointerButton.WHEEL_DOWN})
    void testOpen(int key)
    {
        try (PaddleRobot robot = new PaddleRobot())
        {
            final LookoutStage lookout = robot.getScene().getLookout();
            rest(robot, Game.RATE);
            assertFalse(lookout.isOpen());
            assertFalse(lookout.isUsed());
            assertFalse(lookout.getPicture().isReady());
            press(robot, key);
            assertTrue(lookout.isOpen());
            assertTrue(lookout.isUsed());
            assertFalse(lookout.isShown());
            rest(robot, OPENING);
            assertTrue(lookout.isShown());
            assertFalse(robot.draw().isEmpty());
        }
    }

    /**
     * Test what closes it: the key that opened it, the wheel turned forward, the action, and a step toward the sea or
     * back; then nothing of the picture is left in the memory.
     */
    @Test
    void testClose()
    {
        try (PaddleRobot robot = new PaddleRobot())
        {
            for (final Action action : List.of(Controls.VIEW, Controls.NEAR, Controls.ACT, Controls.MOVE_Y))
            {
                final LookoutStage lookout = open(robot);
                // the textures of the picture, under the interface and the light
                final List<Integer> drawn = getSea(robot);
                final int key = action == Controls.NEAR ? PointerButton.WHEEL_UP : getKey(action);
                press(robot, key);
                assertFalse(lookout.isOpen(), action.toString());
                rest(robot, Game.RATE);
                assertFalse(lookout.isShown(), action.toString());
                assertFalse(lookout.getPicture().isReady(), action.toString());
                assertTrue(drawn.stream().noneMatch(robot.getBackend()::isAlive), action.toString());
            }
        }
    }

    /**
     * Get the textures of the rows of water and sand of the picture.
     * 
     * @param robot The player.
     * @return The textures.
     */
    private static List<Integer> getSea(PaddleRobot robot)
    {
        final List<Integer> found = robot.draw()
                                         .stream()
                                         .map(command -> Integer.valueOf(command.getTexture()))
                                         .distinct()
                                         .filter(texture -> robot.getBackend().getTextureWidth(texture) == WIDEST)
                                         .toList();
        assertFalse(found.isEmpty());
        return found;
    }

    /**
     * Get the key of an action.
     * 
     * @param action The action.
     * @return Its key.
     */
    private static int getKey(Action action)
    {
        final int key;
        if (action == Controls.VIEW)
        {
            key = Key.V;
        }
        else
        {
            key = action == Controls.ACT ? Key.SPACE : Key.UP;
        }
        return key;
    }

    /**
     * Test a key held while it opens: it does not close it until it has been released and pressed again.
     */
    @Test
    void testHeld()
    {
        try (PaddleRobot robot = new PaddleRobot())
        {
            robot.getInput().press(Key.UP);
            rest(robot, 2);
            final LookoutStage lookout = open(robot);
            assertTrue(lookout.isOpen());
            robot.getInput().release(Key.UP);
            rest(robot, 2);
            assertTrue(lookout.isOpen());
            press(robot, Key.UP);
            assertFalse(lookout.isOpen());
        }
    }

    /**
     * Test that it is not offered in the water, where the same keys do what they did.
     */
    @Test
    void testWater()
    {
        try (PaddleRobot robot = new PaddleRobot())
        {
            while (!robot.getScene().isInWater())
            {
                robot.step(1.0, false, false);
            }
            robot.step(0.0, false, false);
            press(robot, Key.V);
            press(robot, Key.C);
            assertFalse(robot.getScene().getLookout().isOpen());
            assertFalse(robot.getScene().getLookout().isUsed());
            assertTrue(robot.getScene().getView().getFar().isAsked());
        }
    }

    /**
     * Test the eye along the coast: the keys and a finger held on a side move it, not the player, up to the next bank.
     */
    @Test
    void testSide()
    {
        try (PaddleRobot robot = new PaddleRobot(PaddleRobot.CALM_DAY,
                                                 PaddleRobot.CALM_SLOT,
                                                 Strings.REFERENCE,
                                                 () -> true))
        {
            final double x = robot.getSurfer().getX();
            final LookoutStage lookout = open(robot);
            robot.getInput().press(Key.RIGHT);
            rest(robot, Game.RATE);
            assertTrue(lookout.getSide() > LookoutTuning.SIDE_SPEED / 2.0);
            rest(robot, 5 * Game.RATE);
            assertEquals(LookoutTuning.SIDE_MOST, lookout.getSide(), PRECISION);
            robot.getInput().release(Key.RIGHT);

            final TouchScreen fingers = new TouchScreen(robot.getInput());
            fingers.touch(0, Tuning.VIEW_WIDTH / 8.0, Tuning.VIEW_HEIGHT / 2.0);
            rest(robot, 8 * Game.RATE);
            assertEquals(-LookoutTuning.SIDE_MOST, lookout.getSide(), PRECISION);
            fingers.touch(0, Tuning.VIEW_WIDTH / 2.0, Tuning.VIEW_HEIGHT / 2.0);
            rest(robot, Game.RATE);
            assertEquals(-LookoutTuning.SIDE_MOST, lookout.getSide(), PRECISION);
            assertEquals(x, robot.getSurfer().getX(), PRECISION);
            assertTrue(lookout.isOpen());
        }
    }

    /**
     * Test the button of the screen: it opens and closes the lookout, for the fingers and for the mouse.
     */
    @Test
    void testButton()
    {
        for (final boolean fingers : new boolean[] {true, false})
        {
            try (PaddleRobot robot = new PaddleRobot(PaddleRobot.CALM_DAY,
                                                     PaddleRobot.CALM_SLOT,
                                                     Strings.REFERENCE,
                                                     () -> fingers))
            {
                final TouchScreen screen = new TouchScreen(robot.getInput());
                robot.getScene().getButtons().allowPause();
                for (final Boolean opened : List.of(Boolean.TRUE, Boolean.FALSE))
                {
                    screen.touch(0, TouchButtons.LOOK.x() + 1.0, TouchButtons.LOOK.y() + 1.0);
                    robot.advance();
                    screen.lift(0);
                    rest(robot, OPENING);
                    assertEquals(opened, Boolean.valueOf(robot.getScene().getLookout().isOpen()));
                }
            }
        }
    }

    /**
     * Test that looking changes nothing: after the same time, a session in which the player looked is the same as one in
     * which it stood there.
     */
    @Test
    void testSame()
    {
        try (PaddleRobot robot = PaddleRobot.big(); PaddleRobot other = PaddleRobot.big())
        {
            open(robot);
            robot.getInput().press(Key.LEFT);
            rest(robot, 20 * Game.RATE);
            robot.getInput().release(Key.LEFT);
            press(robot, Key.V);
            rest(robot, 10 * Game.RATE);
            while (other.getScene().getSteps() < robot.getScene().getSteps())
            {
                other.advance();
            }
            assertFalse(robot.getScene().getLookout().isShown());
            assertEquals(tell(other), tell(robot));
            assertEquals(other.draw().size(), robot.draw().size());
        }
    }

    /**
     * Get what there is in a session.
     * 
     * @param robot The player.
     * @return Its time, its player, its waves, its other surfers and its life.
     */
    private static String tell(PaddleRobot robot)
    {
        final FirstScene scene = robot.getScene();
        final Surfer surfer = robot.getSurfer();
        final StringBuilder text = new StringBuilder();
        text.append(scene.getDate()).append(' ').append(scene.getTide()).append(' ').append(surfer.getState());
        text.append(' ').append(surfer.getX()).append(' ').append(surfer.getY());
        text.append(' ').append(surfer.getEnergy().getFatigue());
        text.append(' ').append(scene.getGulls()).append(' ').append(scene.getBirds());
        text.append(' ').append(scene.getSwellLines()).append(' ').append(scene.getBreaking());
        for (final Breaker breaker : scene.getField().getBreakers())
        {
            text.append(' ').append(breaker.getRank());
        }
        for (final Other other : scene.getPlayer().getOthers().getAll())
        {
            text.append(' ').append(other.getState()).append(other.getX()).append(' ').append(other.getY());
        }
        return text.toString();
    }
}
