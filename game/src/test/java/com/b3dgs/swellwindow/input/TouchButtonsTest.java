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
package com.b3dgs.swellwindow.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.body.SurferState;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.hud.HudCorner;
import com.b3dgs.swellwindow.hud.action.HudAction;
import com.b3dgs.swellwindow.scene.PaddleRobot;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.ui.ScreenArea;
import com.b3dgs.swellwindow.ui.ScreenTuning;

/**
 * Test {@link TouchButtons}, alone then in the scene.
 */
final class TouchButtonsTest
{
    /** A column of the sea, far from the buttons. */
    private static final double SEA_X = 400.0;
    /** A row of the sea. */
    private static final double SEA_Y = 200.0;

    /** The input. */
    private final InputState input = Controls.create(Game.createResources());
    /** The screen. */
    private final TouchScreen screen = new TouchScreen(input);
    /** The buttons. */
    private final TouchButtons buttons = new TouchButtons(input);

    /**
     * Create the buttons of a player with fingers.
     */
    TouchButtonsTest()
    {
        super();
        buttons.setTouch(() -> true);
    }

    /**
     * Play a step in the water.
     */
    private void step()
    {
        input.advance();
        buttons.update(true);
    }

    /**
     * Assert what a button does.
     * 
     * @param button The button.
     * @param pressed If it went down in the step.
     * @param held If it is held.
     */
    private void assertButton(TouchButton button, boolean pressed, boolean held)
    {
        assertEquals(Boolean.valueOf(pressed), Boolean.valueOf(buttons.wasPressed(button)));
        assertEquals(Boolean.valueOf(held), Boolean.valueOf(buttons.isHeld(button)));
    }

    /**
     * Test that each button is pressed once by a finger that stays, even when it slides out, which never leads.
     */
    @Test
    void testPress()
    {
        for (final TouchButton button : TouchButton.values())
        {
            for (final int finger : new int[] {0, 1})
            {
                screen.touch(finger, button);
                step();
                assertButton(button, true, true);
                assertEquals(TouchButtons.NONE, buttons.getLeader());
                step();
                assertButton(button, false, true);

                screen.touch(finger, SEA_X, SEA_Y);
                step();
                assertButton(button, false, true);
                assertEquals(TouchButtons.NONE, buttons.getLeader());

                screen.lift(finger);
                step();
                assertButton(button, false, false);
            }
        }
    }

    /**
     * Test a tap shorter than a step, and one that starts again within a step: the engine tells them for the first
     * finger.
     */
    @Test
    void testTap()
    {
        screen.touch(0, TouchButton.PADDLE);
        screen.lift(0);
        step();
        assertButton(TouchButton.PADDLE, true, false);
        step();
        assertButton(TouchButton.PADDLE, false, false);

        screen.touch(0, TouchButton.PADDLE);
        step();
        screen.lift(0);
        screen.touch(0, TouchButton.PADDLE);
        step();
        assertButton(TouchButton.PADDLE, true, true);
    }

    /**
     * Test one finger that leads and others that press, whichever comes first, and that a finger that slides on a
     * button does not press it.
     */
    @Test
    void testFingers()
    {
        screen.touch(0, SEA_X, SEA_Y);
        step();
        assertEquals(0, buttons.getLeader());
        screen.touch(1, TouchButton.ACT);
        screen.touch(2, TouchButton.PADDLE);
        step();
        assertEquals(0, buttons.getLeader());
        assertButton(TouchButton.ACT, true, true);
        assertButton(TouchButton.PADDLE, true, true);

        screen.lift(0);
        step();
        assertEquals(TouchButtons.NONE, buttons.getLeader());
        screen.lift(1);
        screen.touch(3, SEA_X, SEA_Y);
        step();
        assertEquals(3, buttons.getLeader());
        screen.touch(0, SEA_Y, SEA_X);
        step();
        assertEquals(3, buttons.getLeader());

        screen.touch(3, TouchButton.ACT);
        step();
        assertButton(TouchButton.ACT, false, false);
        assertEquals(3, buttons.getLeader());
    }

    /**
     * Test the stick under the thumb that leads: nothing where it lands, the way from there when it slides, and back at
     * once after a long slide, beside the picture too.
     */
    @Test
    void testStick()
    {
        final ThumbStick stick = buttons.getStick();
        for (final int finger : new int[] {0, 1})
        {
            screen.touch(finger, -40.0, SEA_Y);
            step();
            assertTrue(stick.isHeld());
            assertEquals(-40.0, stick.getX());
            assertEquals(SEA_Y, stick.getY());
            assertEquals(0.0, stick.getMoveX());
            screen.touch(finger, -40.0 + ThumbStick.FULL / 2.0, SEA_Y);
            step();
            assertEquals(0.5, stick.getMoveX(), 1.0E-9);
            assertEquals(0.0, stick.getMoveY());
            screen.touch(finger, -40.0, SEA_Y - ThumbStick.FULL);
            step();
            assertEquals(1.0, stick.getMoveY(), 1.0E-9);

            screen.touch(finger, SEA_X, SEA_Y);
            step();
            assertEquals(SEA_X - ThumbStick.RADIUS, stick.getX(), 1.0E-9);
            screen.touch(finger, SEA_X - 2.0 * ThumbStick.RADIUS, SEA_Y);
            step();
            assertEquals(-1.0, stick.getMoveX(), 1.0E-9);

            screen.lift(finger);
            step();
            assertFalse(stick.isHeld());
            assertEquals(0.0, stick.getMoveX());
        }
    }

    /**
     * Put two fingers on the sea, on both sides of a place.
     * 
     * @param half Half of the way between them, in pixels.
     */
    private void pinch(double half)
    {
        screen.touch(0, SEA_X - half, SEA_Y);
        screen.touch(1, SEA_X + half, SEA_Y);
        step();
    }

    /**
     * Test two fingers brought closer: they ask for the far view once, again when they come closer still, and lead no
     * more until they are lifted.
     */
    @Test
    void testPinch()
    {
        pinch(150.0);
        assertEquals(0, buttons.getLeader());
        pinch(130.0);
        assertFalse(buttons.wasFarAsked());
        assertEquals(0, buttons.getLeader());
        pinch(110.0);
        assertTrue(buttons.wasFarAsked());
        assertFalse(buttons.wasNearAsked());
        assertEquals(TouchButtons.NONE, buttons.getLeader());
        step();
        assertFalse(buttons.wasFarAsked());
        pinch(80.0);
        assertTrue(buttons.wasFarAsked());

        screen.lift(1);
        step();
        assertEquals(TouchButtons.NONE, buttons.getLeader());
        screen.lift(0);
        step();
        screen.touch(0, SEA_X, SEA_Y);
        step();
        assertEquals(0, buttons.getLeader());
    }

    /**
     * Test two fingers that spread, and what is no pinch: a finger that moves while the other rests, one on a button,
     * and two on the sand.
     */
    @Test
    void testSpread()
    {
        pinch(60.0);
        pinch(110.0);
        assertTrue(buttons.wasNearAsked());
        assertFalse(buttons.wasFarAsked());
        screen.lift(0);
        screen.lift(1);
        step();

        pinch(150.0);
        screen.touch(0, SEA_X, SEA_Y);
        step();
        assertFalse(buttons.wasFarAsked());
        assertEquals(0, buttons.getLeader());
        screen.lift(1);
        screen.touch(1, TouchButton.PADDLE);
        step();
        screen.touch(0, SEA_X + 200.0, SEA_Y + 200.0);
        step();
        assertFalse(buttons.wasFarAsked() || buttons.wasNearAsked());
        screen.lift(1);
        screen.lift(0);
        step();

        pinch(150.0);
        screen.touch(0, SEA_X - 60.0, SEA_Y);
        screen.touch(1, SEA_X + 60.0, SEA_Y);
        input.advance();
        buttons.update(false);
        assertFalse(buttons.wasFarAsked());
    }

    /**
     * Test the edges of a button: a finger beside it presses it, closer to it than to the other one.
     */
    @Test
    void testEdges()
    {
        final ScreenArea act = TouchButton.ACT.getArea();
        final ScreenArea paddle = TouchButton.PADDLE.getArea();
        assertEquals(ScreenTuning.HUD_BUTTON_GAP, paddle.x() - act.x() - act.width());
        final double y = act.y() + 1.0;
        final double half = ScreenTuning.HUD_BUTTON_GAP / 2.0;
        assertTrue(TouchButton.ACT.isAt(paddle.x() - half - 1.0, y));
        assertFalse(TouchButton.PADDLE.isAt(paddle.x() - half - 1.0, y));
        assertTrue(TouchButton.PADDLE.isAt(paddle.x() - half, y));
        assertFalse(TouchButton.ACT.isAt(paddle.x() - half, y));
        // around them too, and beside the picture from the last one
        assertTrue(TouchButton.ACT.isAt(act.x() - TouchButton.REACH, act.y() - TouchButton.REACH));
        assertFalse(TouchButton.ACT.isAt(act.x() - TouchButton.REACH - 1.0, y));
        assertFalse(TouchButton.ACT.isAt(act.x() + 1.0, act.y() - TouchButton.REACH - 1.0));
        assertTrue(TouchButton.PADDLE.isAt(Tuning.VIEW_WIDTH + 200.0, Tuning.VIEW_HEIGHT + 10.0));
    }

    /**
     * Test that on the sand the buttons are not there: a finger at their place leads.
     */
    @Test
    void testSand()
    {
        screen.touch(0, TouchButton.ACT);
        input.advance();
        buttons.update(false);
        assertFalse(buttons.isShown());
        assertButton(TouchButton.ACT, false, false);
        assertEquals(0, buttons.getLeader());

        // it goes on leading when they appear under it
        step();
        assertTrue(buttons.isShown());
        assertButton(TouchButton.ACT, false, false);
        assertEquals(0, buttons.getLeader());
    }

    /**
     * Test that with a keyboard there is no button, and that the mouse leads while its button is held.
     */
    @Test
    void testMouse()
    {
        buttons.setTouch(() -> false);
        final ScreenArea area = TouchButton.ACT.getArea();
        input.setPointer(0, area.x() + 1.0, area.y() + 1.0, true);
        step();
        assertFalse(buttons.isShown());
        assertEquals(TouchButtons.NONE, buttons.getLeader());
        input.press(PointerButton.LEFT);
        step();
        assertButton(TouchButton.ACT, false, false);
        assertEquals(0, buttons.getLeader());
        input.release(PointerButton.LEFT);
        step();
        assertEquals(TouchButtons.NONE, buttons.getLeader());
    }

    /**
     * Test the button that pauses the session: once allowed, on the sand, and in the water for who plays with the
     * fingers or the mouse; pressed once by a finger that never leads, even beside the button, and by the mouse.
     */
    @Test
    void testPause()
    {
        final double x = TouchButtons.PAUSE.x() + 1.0;
        final double y = TouchButtons.PAUSE.y() + 1.0;
        screen.touch(0, x, y);
        input.advance();
        buttons.update(false);
        assertFalse(buttons.isPauseShown());
        assertFalse(buttons.wasPausePressed());
        assertEquals(0, buttons.getLeader());
        screen.lift(0);
        buttons.allowPause();
        step();
        assertTrue(buttons.isPauseShown());
        buttons.setTouch(() -> false);
        step();
        assertFalse(buttons.isPauseShown());
        buttons.setMouse(true);
        step();
        assertTrue(buttons.isPauseShown());
        buttons.setMouse(false);

        for (final boolean fingers : new boolean[] {true, false})
        {
            buttons.setTouch(() -> fingers);
            // just beside it
            screen.touch(0, x - 5.0, y);
            input.advance();
            buttons.update(false);
            assertTrue(buttons.isPauseShown());
            assertTrue(buttons.wasPausePressed());
            assertEquals(TouchButtons.NONE, buttons.getLeader());
            screen.touch(0, SEA_X, SEA_Y);
            input.advance();
            buttons.update(false);
            assertFalse(buttons.wasPausePressed());
            assertEquals(TouchButtons.NONE, buttons.getLeader());
            screen.lift(0);
            input.advance();
            buttons.update(false);
            screen.touch(0, SEA_X, SEA_Y);
            input.advance();
            buttons.update(false);
            assertFalse(buttons.wasPausePressed());
            assertEquals(0, buttons.getLeader());
            screen.lift(0);
            step();
        }
    }

    /**
     * Test the button that looks at the sea: with the one that pauses, but on the sand only, pressed once by a finger
     * that never leads.
     */
    @Test
    void testLook()
    {
        final double x = TouchButtons.LOOK.x() + 1.0;
        final double y = TouchButtons.LOOK.y() + 1.0;
        input.advance();
        buttons.update(false);
        assertFalse(buttons.isLookShown());
        buttons.allowPause();
        buttons.update(false);
        assertTrue(buttons.isLookShown());
        step();
        assertFalse(buttons.isLookShown());

        screen.touch(0, x, y);
        input.advance();
        buttons.update(false);
        assertTrue(buttons.wasLookPressed());
        assertFalse(buttons.wasPausePressed());
        assertEquals(TouchButtons.NONE, buttons.getLeader());
        input.advance();
        buttons.update(false);
        assertFalse(buttons.wasLookPressed());
        assertEquals(TouchButtons.NONE, buttons.getLeader());
    }

    /**
     * Test a paddle-out with two fingers: one leads the player toward the ocean, the other one presses the buttons at
     * the right time, without turning it.
     */
    @Test
    void testScene()
    {
        try (PaddleRobot robot = new PaddleRobot(PaddleRobot.BIG_DAY, PaddleRobot.BIG_SLOT, "fr", () -> true))
        {
            final InputState state = robot.getInput();
            final Surfer surfer = robot.getSurfer();
            final double middle = Tuning.VIEW_WIDTH / 2.0;
            final TouchScreen fingers = new TouchScreen(state);
            fingers.touch(0, middle, SEA_Y);
            robot.advance();
            fingers.touch(0, middle, SEA_Y - ThumbStick.FULL);
            while (surfer.getSprintRate() < 3.0)
            {
                final long rest = robot.getScene().getSteps() % 12;
                if (rest == 0)
                {
                    fingers.touch(1, TouchButton.PADDLE);
                }
                else if (rest == 6)
                {
                    fingers.lift(1);
                }
                robot.advance();
            }
            final HudCorner corner = robot.getHud().getCorner().orElseThrow();
            assertTrue(corner.burst().rate() >= 3);
            assertEquals(new HudCorner.Touch(robot.getScene().getButtons().isHeld(TouchButton.ACT),
                                             robot.getScene().getButtons().isHeld(TouchButton.PADDLE),
                                             HudAction.DIVE,
                                             false),
                         corner.touch());
            fingers.lift(1);
            while (surfer.getState() != SurferState.DIVING)
            {
                if (robot.isBest())
                {
                    fingers.touch(1, TouchButton.ACT);
                }
                robot.advance();
                assertEquals(Facing.UP, surfer.getFacing());
            }
            assertTrue(robot.getHud().getCorner().orElseThrow().touch().isHeld(TouchButton.ACT));
            assertTrue(robot.getMet().get(0).quality() > 0.9);
        }
    }
}
