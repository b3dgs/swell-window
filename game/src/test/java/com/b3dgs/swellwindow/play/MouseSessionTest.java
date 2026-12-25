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
package com.b3dgs.swellwindow.play;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.flow.FlowScreen;
import com.b3dgs.swellwindow.input.TouchButtons;
import com.b3dgs.swellwindow.scene.FirstScene;
import com.b3dgs.swellwindow.scene.SurfRobot;
import com.b3dgs.swellwindow.surfer.Surfer;

/**
 * Test that the mouse alone plays the whole game (REQ-16), from the menu to the ride of a wave and back to the menu.
 */
final class MouseSessionTest
{
    /** Way from the player to the pointer, in pixels. */
    private static final double WAY = 160.0;
    /** Longest run, in seconds. */
    private static final double LONGEST = 240.0;

    /**
     * Hold a button of the mouse or let it go.
     * 
     * @param robot The game.
     * @param button The button.
     * @param down If it is held.
     */
    private static void set(PlayRobot robot, int button, boolean down)
    {
        if (down)
        {
            robot.input.press(button);
        }
        else
        {
            robot.input.release(button);
        }
    }

    /**
     * Play a step: the left button held toward where to go, the right one for the timed press, the wheel to paddle.
     * 
     * @param robot The game.
     * @param along The move alongshore.
     * @param out The move toward the ocean.
     * @param act If the timed press is down.
     * @param paddle If the repeated press is down.
     */
    private static void step(PlayRobot robot, double along, double out, boolean act, boolean paddle)
    {
        final FirstScene scene = robot.getScene();
        final Surfer surfer = scene.getSurfer();
        final double x = scene.getView().toScreenX(surfer.getX()) + WAY * along;
        final double y = scene.getView().toScreenY(surfer.getY()) - WAY * out;
        robot.input.setPointer(0,
                               Curve.clamp(x, 1.0, Tuning.VIEW_WIDTH - 1.0),
                               Curve.clamp(y, 1.0, Tuning.VIEW_HEIGHT - 1.0),
                               true);
        set(robot, PointerButton.LEFT, Math.hypot(along, out) > 0.0);
        set(robot, PointerButton.RIGHT, act);
        set(robot, PointerButton.MIDDLE, paddle);
        robot.step(1);
    }

    /**
     * Test a quick session: the way out through the broken waves, a wave paddled for and ridden, then the pause and the
     * end, asked in the water with the button that shows for the mouse.
     */
    @Test
    void testSession()
    {
        try (PlayRobot robot = new PlayRobot())
        {
            robot.quick();
            final FirstScene scene = robot.getScene();
            assertFalse(robot.play.isPointing());
            try (SurfRobot surf = new SurfRobot(scene, (along, out, act, paddle) ->
            {
                step(robot, along, out, act, paddle);
            }))
            {
                while (scene.getSurfer().getRides().getRecords().isEmpty())
                {
                    surf.play();
                    assertTrue(scene.getTime() < LONGEST, "no ride");
                }
            }
            assertTrue(scene.isInWater());
            assertTrue(robot.play.isPointing());
            assertTrue(scene.getButtons().isPauseShown());
            set(robot, PointerButton.LEFT, false);
            robot.step(1);
            robot.click(TouchButtons.PAUSE);
            final PlayPause pause = robot.getSession().getPause().orElseThrow();
            robot.click(pause.getPage().getArea(PlayPause.END).orElseThrow());
            robot.arrive();
            assertEquals(FlowScreen.MENU, robot.flow.getScreen());
        }
    }
}
