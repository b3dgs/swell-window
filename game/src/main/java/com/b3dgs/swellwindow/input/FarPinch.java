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

import java.util.Arrays;

import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.input.PinchGesture;
import com.b3dgs.lionengine.input.PointerFilter;

/**
 * Two fingers brought closer on the sea ask for the far view, spread they come back from it. Both have to go some way
 * before they ask: one that leads while the other rests is no pinch. From then on they lead nothing until they are
 * lifted.
 */
final class FarPinch
{
    /** The distance between the fingers that asks to look far, as a part of the one they started with. */
    static final double CLOSER = 0.75;
    /** The one that asks to come back. */
    static final double WIDER = 1.0 / CLOSER;
    /** The least way of each finger, in pixels. */
    static final double WAY = 24.0;

    /** The fingers. */
    private final PinchGesture gesture = new PinchGesture();
    /** The fingers that asked for something, by pointer. */
    private final boolean[] used = new boolean[InputState.POINTERS];
    /** The distance between the fingers, as a part of the one at the start or at the last thing asked. */
    private double spread = 1.0;
    /** The columns of the two fingers at the start or at the last thing asked, in pixels. */
    private final double[] columns = new double[2];
    /** Their rows, in pixels. */
    private final double[] rows = new double[2];
    /** If the far view is asked for in the step. */
    private boolean far;
    /** If the player comes back from it in the step. */
    private boolean near;

    /**
     * Create without any finger.
     */
    FarPinch()
    {
        super();
    }

    /**
     * Read the fingers of a step.
     * 
     * @param input The input of the player.
     * @param free The fingers that are on the screen and on no button.
     */
    void update(InputState input, PointerFilter free)
    {
        gesture.update(input, free);
        for (int pointer = 0; pointer < used.length; pointer++)
        {
            used[pointer] = used[pointer] && free.accept(pointer);
        }
        far = false;
        near = false;
        if (gesture.wasStarted())
        {
            start(input);
        }
        else if (gesture.isActive())
        {
            spread *= gesture.getScale();
            if (hasMoved(input, 0, gesture.getFirst()) && hasMoved(input, 1, gesture.getSecond()))
            {
                ask(input);
            }
        }
    }

    /**
     * Take the fingers where they are.
     * 
     * @param input The input of the player.
     */
    private void start(InputState input)
    {
        spread = 1.0;
        columns[0] = input.getPointerX(gesture.getFirst());
        rows[0] = input.getPointerY(gesture.getFirst());
        columns[1] = input.getPointerX(gesture.getSecond());
        rows[1] = input.getPointerY(gesture.getSecond());
    }

    /**
     * Check if a finger went some way.
     * 
     * @param input The input of the player.
     * @param rank The rank of the finger, 0 or 1.
     * @param pointer The finger.
     * @return <code>true</code> if so.
     */
    private boolean hasMoved(InputState input, int rank, int pointer)
    {
        return StrictMath.hypot(input.getPointerX(pointer) - columns[rank],
                                input.getPointerY(pointer) - rows[rank]) >= WAY;
    }

    /**
     * Ask for what the fingers do, once they did it enough. They have to do it again to ask again.
     * 
     * @param input The input of the player.
     */
    private void ask(InputState input)
    {
        far = spread <= CLOSER;
        near = spread >= WIDER;
        if (far || near)
        {
            used[gesture.getFirst()] = true;
            used[gesture.getSecond()] = true;
            start(input);
        }
    }

    /**
     * Forget the fingers.
     */
    void clear()
    {
        gesture.reset();
        spread = 1.0;
        far = false;
        near = false;
        Arrays.fill(used, false);
    }

    /**
     * Check if a finger has asked for something, and is still on the screen.
     * 
     * @param pointer The finger.
     * @return <code>true</code> if it leads nothing.
     */
    boolean isUsed(int pointer)
    {
        return used[pointer];
    }

    /**
     * Check if the far view is asked for in the step.
     * 
     * @return <code>true</code> if the fingers came closer enough.
     */
    boolean isFar()
    {
        return far;
    }

    /**
     * Check if the player comes back from the far view in the step.
     * 
     * @return <code>true</code> if the fingers spread enough.
     */
    boolean isNear()
    {
        return near;
    }
}
