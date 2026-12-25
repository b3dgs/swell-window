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

import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.ui.Direction;
import com.b3dgs.lionengine.ui.UiInput;

/**
 * Gives the actions of the player to the widgets. A mouse moves the focus over them, a finger does not: a pointer that
 * moves without being pressed is a mouse.
 */
public final class ScreenInput
{
    /** Least value of a move that asks for a direction. */
    private static final double THRESHOLD = 0.5;
    /** The pointer that plays. */
    private static final int POINTER = 0;

    /** The input of the player. */
    private final InputState input;
    /** The input of the widgets. */
    private final UiInput widgets = new UiInput();
    /** Last horizontal place of the pointer. */
    private double lastX;
    /** Last vertical place of the pointer. */
    private double lastY;
    /** <code>true</code> once the pointer is known to be a mouse. */
    private boolean mouse;
    /** <code>true</code> once the pointer was used on the screen shown. */
    private boolean used;
    /** The horizontal way held when the screen came, -1, 0 or 1, ignored until it is let go. */
    private int oldX;
    /** The vertical way held when the screen came, -1, 0 or 1, ignored until it is let go. */
    private int oldY;

    /**
     * Create the input.
     * 
     * @param input The input of the player.
     */
    public ScreenInput(InputState input)
    {
        super();
        this.input = input;
        lastX = input.getPointerX(POINTER);
        lastY = input.getPointerY(POINTER);
        oldX = getWay(input.getValue(Controls.MOVE_X));
        oldY = getWay(input.getValue(Controls.MOVE_Y));
    }

    /**
     * Get the way a move asks for.
     * 
     * @param move The move, from -1 to 1.
     * @return -1, 1, or 0 for none.
     */
    private static int getWay(double move)
    {
        return Math.abs(move) >= THRESHOLD ? (int) Math.signum(move) : 0;
    }

    /**
     * Ignore the pointer until it is used again: at rest, it does not take the focus of a new screen, wherever it went
     * while no screen was there. A direction held is ignored too until it is let go: it was for what was there before.
     */
    public void reset()
    {
        used = false;
        lastX = input.getPointerX(POINTER);
        lastY = input.getPointerY(POINTER);
        oldX = getWay(input.getValue(Controls.MOVE_X));
        oldY = getWay(input.getValue(Controls.MOVE_Y));
    }

    /**
     * Read the actions of the step.
     * 
     * @return The input of the widgets.
     */
    public UiInput read()
    {
        final double moveX = input.getValue(Controls.MOVE_X);
        final double moveY = input.getValue(Controls.MOVE_Y);
        oldX = getWay(moveX) == oldX ? oldX : 0;
        oldY = getWay(moveY) == oldY ? oldY : 0;
        final double x = oldX == 0 ? moveX : 0.0;
        final double y = oldY == 0 ? moveY : 0.0;
        final boolean across = Math.abs(x) >= Math.abs(y);
        widgets.setHeld(Direction.LEFT, across && x <= -THRESHOLD);
        widgets.setHeld(Direction.RIGHT, across && x >= THRESHOLD);
        widgets.setHeld(Direction.DOWN, !across && y <= -THRESHOLD);
        widgets.setHeld(Direction.UP, !across && y >= THRESHOLD);
        // the right button of the mouse is an act on the waves only: here, it is on no widget
        widgets.setConfirmPressed(input.wasPressed(Controls.ACT) && !MouseWatch.isPressed(input));
        widgets.setBackPressed(input.wasPressed(Controls.QUIT));
        readPointer();
        return widgets;
    }

    /**
     * Check if the pointer is on the screen. A finger is out of it from the step it is lifted in, at the place it left:
     * it still is there for what it pressed.
     * 
     * @return <code>true</code> if inside.
     */
    private boolean isInside()
    {
        return input.isPointerInside(POINTER)
               || input.wasPressed(Controls.POINT)
               || input.wasReleased(Controls.POINT);
    }

    /**
     * Read the pointer.
     */
    private void readPointer()
    {
        final double x = input.getPointerX(POINTER);
        final double y = input.getPointerY(POINTER);
        final boolean moved = Double.compare(x, lastX) != 0 || Double.compare(y, lastY) != 0;
        final boolean down = input.isDown(Controls.POINT);
        final boolean pressed = input.wasPressed(Controls.POINT);
        final boolean released = input.wasReleased(Controls.POINT);
        lastX = x;
        lastY = y;
        if (moved && !down && !pressed && !released)
        {
            mouse = true;
        }
        used = used || moved || pressed;
        widgets.setPointer(x, y, used && isInside(), mouse);
        widgets.setPrimary(pressed, down, released);
    }
}
