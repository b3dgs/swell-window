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

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.input.Key;
import com.b3dgs.lionengine.input.PointerButton;
import com.b3dgs.swellwindow.Game;
import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.common.Utility;
import com.b3dgs.swellwindow.front.FrontTuning;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.input.TouchButtons;
import com.b3dgs.swellwindow.ride.RideInput;
import com.b3dgs.swellwindow.ride.RidePilot;

/**
 * Test {@link FrontInput}.
 */
final class FrontInputTest
{
    /** The input. */
    private final InputState input = Controls.create(Game.createResources());
    /** The fingers. */
    private final TouchButtons buttons = new TouchButtons(input);

    /**
     * Read the input of a step.
     * 
     * @param view The view.
     * @return What the player asks.
     */
    private RideInput read(FrontView view)
    {
        input.advance();
        buttons.update(true);
        return new FrontInput(input, buttons).read(view);
    }

    /**
     * Test the constructor.
     * 
     * @throws ReflectiveOperationException If error.
     */
    @Test
    void testConstructorPrivate() throws ReflectiveOperationException
    {
        Utility.assertConstructorPrivate(FrontTuning.class);
    }

    /**
     * Test the keys: right is the right of the picture and up is the lip, for both sides ridden, as from above.
     * 
     * @param side The side ridden.
     */
    @ParameterizedTest
    @EnumSource(names =
    {
        "LEFT", "RIGHT"
    })
    void testKeys(PeelSide side)
    {
        try (FrontScript script = new FrontScript(side, FrontScript.TYPICAL, 0.0))
        {
            assertEquals(RideInput.NONE, read(script.view));
            input.press(Key.RIGHT);
            input.press(Key.UP);
            // the timed press is read with the one of the view from above
            input.press(Key.SPACE);
            assertEquals(new RideInput(1.0, 1.0, false, false), read(script.view));
            assertEquals(new RideInput(1.0, 1.0, false, false), read(script.view));
            input.release(Key.RIGHT);
            input.release(Key.UP);
            input.press(Key.LEFT);
            input.press(Key.DOWN);
            final RideInput back = read(script.view);
            assertEquals(new RideInput(-1.0, -1.0, false, false), back);
            // the left of the picture is the way of a ride to the left of it, and the one of the foam for the other
            script.play(0.2, ride -> back);
            assertEquals(side == PeelSide.LEFT, script.ride.getPace().isSlowing());
            assertTrue(script.ride.getClimb() < 0.0);
        }
    }

    /**
     * Test a finger: the surfer goes to its height on the face, and along the wave to its side.
     * 
     * @param side The side ridden.
     */
    @ParameterizedTest
    @EnumSource(names =
    {
        "LEFT", "RIGHT"
    })
    void testPointer(PeelSide side)
    {
        try (FrontScript script = new FrontScript(side, FrontScript.TYPICAL, 0.0))
        {
            script.render(1.0);
            final double x = script.view.getColumn();
            final double y = script.view.getRow();
            input.setPointer(0, x + FrontTuning.POINT_ALONG / 2.0, y - 2.0 * FrontTuning.POINT_UP, true);
            input.press(PointerButton.LEFT);
            final RideInput up = read(script.view);
            assertEquals(0.5, up.moveX(), 1.0E-6);
            assertEquals(1.0, up.moveY());
            assertFalse(up.act());
            input.setPointer(0, x - 2.0 * FrontTuning.POINT_ALONG, y + FrontTuning.POINT_REST / 2.0, true);
            final RideInput back = read(script.view);
            assertEquals(-1.0, back.moveX());
            assertEquals(0.0, back.moveY());
        }
    }

    /**
     * Test a finger or the mouse that goes over then under the surfer in a quick rhythm: it pumps, and runs ahead of the
     * foam.
     */
    @Test
    void testPointerPump()
    {
        try (FrontScript script = new FrontScript(PeelSide.LEFT, FrontScript.TYPICAL, 0.0))
        {
            input.press(PointerButton.LEFT);
            script.play(4.0, ride ->
            {
                final double away = RidePilot.stroke(ride, RidePilot.STROKE) * FrontTuning.POINT_UP;
                script.render(1.0);
                input.setPointer(0, script.view.getColumn(), script.view.getRow() - away, true);
                return read(script.view);
            });
            assertTrue(script.ride.getPace().getRun() > 0.5, "run " + script.ride.getPace().getRun());
            assertTrue(script.ride.getPace().getPushes() > 3, "pushes " + script.ride.getPace().getPushes());
        }
    }

    /**
     * Test the switch of the view: a key at any time, the wheel button of the mouse once the last taps of the paddle are
     * over, never the key of the paddle.
     */
    @Test
    void testSwitch()
    {
        try (FrontScript script = new FrontScript(PeelSide.LEFT, FrontScript.TYPICAL, 0.0))
        {
            assertTrue(script.ride.getTime() < FrontTuning.SWITCH_SECONDS);
            assertTrue(isSwitching(script, Key.V));
            assertFalse(isSwitching(script, PointerButton.MIDDLE));
            while (script.ride.getTime() <= FrontTuning.SWITCH_SECONDS)
            {
                script.play(0.1, ride -> RideInput.NONE);
            }
            assertTrue(isSwitching(script, Key.V));
            assertTrue(isSwitching(script, PointerButton.MIDDLE));
            assertFalse(isSwitching(script, Key.F));
        }
    }

    /**
     * Press a button for a step.
     * 
     * @param script The ride.
     * @param code The button.
     * @return <code>true</code> if it switches the view.
     */
    private boolean isSwitching(FrontScript script, int code)
    {
        input.press(code);
        read(script.view);
        final boolean switching = new FrontInput(input, buttons).isSwitching(script.ride);
        input.release(code);
        read(script.view);
        return switching;
    }
}
