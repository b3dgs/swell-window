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

import com.b3dgs.lionengine.input.InputState;
import com.b3dgs.swellwindow.common.Facing;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.input.Controls;
import com.b3dgs.swellwindow.input.TouchButtons;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.view.BeachView;

/**
 * The move the player asks: the one of the keys and of the stick, of a gamepad or under a thumb, else toward the point
 * of the beach held by the mouse, until it is reached. The point is a place of the beach: it stays there when the view
 * follows the player, until the pointer moves on the screen. On a wave it shows the way from the player instead.
 */
final class Steering
{
    /** The input of the player. */
    private final InputState input;
    /** The fingers and the mouse, which give the one that leads. */
    private final TouchButtons buttons;
    /** The view, which gives the place under the pointer. */
    private final BeachView view;
    /** The player. */
    private final Surfer surfer;
    /** The move alongshore. */
    private double moveX;
    /** The move across the shore. */
    private double moveY;
    /** If a pointer leads. */
    private boolean led;
    /** The column of the pointer when the point was taken, in pixels. */
    private double column;
    /** The row of the pointer when the point was taken, in pixels. */
    private double row;
    /** The place alongshore of the point held, in meters. */
    private double pointX;
    /** The distance of the point held from the shoreline, in meters. */
    private double pointY;
    /** If the point held has been reached. */
    private boolean reached;
    /** If something stands on the point held, and the player is against it. */
    private boolean taken;

    /**
     * Create the steering, without any move.
     * 
     * @param input The input of the player, advanced at each step before {@link #update()}.
     * @param buttons The fingers and the mouse, read at each step before {@link #update()}.
     * @param view The view.
     * @param surfer The player.
     */
    Steering(InputState input, TouchButtons buttons, BeachView view, Surfer surfer)
    {
        super();
        this.input = input;
        this.buttons = buttons;
        this.view = view;
        this.surfer = surfer;
    }

    /**
     * Read the move of the step.
     * 
     * @param still <code>true</code> if the player looks at the sea from the sand: it stands there, whatever is asked.
     */
    void update(boolean still)
    {
        moveX = still ? 0.0 : input.getValue(Controls.MOVE_X);
        moveY = still ? 0.0 : input.getValue(Controls.MOVE_Y);
        if (!still && Facing.isZero(moveX, moveY))
        {
            moveX = buttons.getStick().getMoveX();
            moveY = buttons.getStick().getMoveY();
        }
        final int pointer = still || buttons.isTouch() ? TouchButtons.NONE : buttons.getLeader();
        final boolean leads = Facing.isZero(moveX, moveY) && pointer != TouchButtons.NONE;
        if (leads)
        {
            take(input.getPointerX(pointer), input.getPointerY(pointer));
            approach();
        }
        else
        {
            reached = false;
            taken = false;
        }
        led = leads;
    }

    /**
     * Take the place under the pointer, when it is pressed and each time it moves.
     * 
     * @param screenX The column of the pointer, in pixels.
     * @param screenY The row of the pointer, in pixels.
     */
    private void take(double screenX, double screenY)
    {
        // on a wave the mouse shows the way from the player, wherever the wave takes it
        final boolean kept = led && !surfer.getState().isOnWave();
        if (!kept || Double.compare(screenX, column) != 0 || Double.compare(screenY, row) != 0)
        {
            taken = false;
            column = screenX;
            row = screenY;
            pointX = surfer.limitAlong(view.toX(screenX));
            pointY = Surfer.limitAcross(view.toY(screenY));
        }
    }

    /**
     * Go toward the point held. Once reached, it has to be farther to go again, so the player does not start and stop
     * when the current or a hand that shakes changes the distance. A point in a hut or on somebody is reached at its
     * edge.
     */
    private void approach()
    {
        final double along = pointX - surfer.getX();
        final double out = pointY - surfer.getY();
        final double distance = StrictMath.hypot(along, out);
        taken = taken || surfer.getPlace().isTaken(pointX, pointY);
        reached = taken || distance <= (reached ? Tuning.PLAYER_POINT_LEAVE : Tuning.PLAYER_POINT_REACH);
        if (!reached)
        {
            moveX = along / distance;
            moveY = out / distance;
        }
    }

    /**
     * Get the move alongshore.
     * 
     * @return The move, from -1 to 1, positive to the right.
     */
    double getMoveX()
    {
        return moveX;
    }

    /**
     * Get the move across the shore.
     * 
     * @return The move, from -1 to 1, positive toward the ocean.
     */
    double getMoveY()
    {
        return moveY;
    }
}
