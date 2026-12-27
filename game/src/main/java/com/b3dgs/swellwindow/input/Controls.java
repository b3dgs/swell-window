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

import java.util.List;

import com.b3dgs.lionengine.input.Action;
import com.b3dgs.lionengine.input.ActionKind;
import com.b3dgs.lionengine.input.BindingsLoader;
import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.lionengine.resources.ResourceKey;
import com.b3dgs.lionengine.resources.Resources;

/**
 * The actions of the player (REQ-16) and the file that binds them to the keys, the gamepad and the pointer. The rules
 * of the game read the actions only.
 */
public final class Controls
{
    /** The move alongshore, from -1 to 1, positive to the right. */
    public static final Action MOVE_X = new Action(0, "move_x", ActionKind.ANALOG);
    /** The move across the shore, from -1 to 1, positive toward the ocean. */
    public static final Action MOVE_Y = new Action(1, "move_y", ActionKind.ANALOG);
    /** Held to go toward the point of the beach under the finger or the mouse. */
    public static final Action POINT = new Action(2, "point", ActionKind.DIGITAL);
    /** Pressed to leave the game from the menu, to go back from a screen, or to ask for the end of a session. */
    public static final Action QUIT = new Action(3, "quit", ActionKind.DIGITAL);
    /** Pressed to confirm, and at the best moment of a timed action. */
    public static final Action ACT = new Action(4, "act", ActionKind.DIGITAL);
    /** Pressed again and again to paddle faster. */
    public static final Action PADDLE = new Action(5, "paddle", ActionKind.DIGITAL);
    /** Pressed in a ride to see it from the front, or from above again. */
    public static final Action VIEW = new Action(6, "view", ActionKind.DIGITAL);
    /** Pressed in the water to see the open sea from farther for a while. */
    public static final Action FAR = new Action(7, "far", ActionKind.DIGITAL);
    /** Pressed to come back from the far view at once. */
    public static final Action NEAR = new Action(8, "near", ActionKind.DIGITAL);
    /** The actions, by id. */
    public static final List<Action> ACTIONS = List.of(MOVE_X, MOVE_Y, POINT, QUIT, ACT, PADDLE, VIEW, FAR, NEAR);

    /** The bindings of the actions. */
    static final ResourceKey BINDINGS = new ResourceKey("input/controls.json");

    /**
     * Create the input of the player with the bindings of the game, without any device yet.
     * 
     * @param resources The resources of the game.
     * @return The input.
     */
    public static InputState create(Resources resources)
    {
        return new InputState(new BindingsLoader(resources).load(BINDINGS, ACTIONS));
    }

    /**
     * Private constructor.
     */
    private Controls()
    {
        throw new UnsupportedOperationException();
    }
}
