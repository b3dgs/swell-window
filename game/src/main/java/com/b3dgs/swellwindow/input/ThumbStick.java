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
import com.b3dgs.swellwindow.common.Curve;

/**
 * The stick under the thumb that leads: it is where the thumb lands, anywhere, so that the thumb never has to be over
 * the surfer. The way from there is the move asked; past the edge of the stick, the stick follows the thumb, so that
 * turning back is at once.
 */
public final class ThumbStick
{
    /** The radius of the stick, in pixels. */
    public static final double RADIUS = 72.0;
    /** The way that asks for the whole move, in pixels. */
    static final double FULL = 48.0;
    /** The way that asks for nothing yet, in pixels: a thumb at rest shakes. */
    static final double REST = 12.0;

    /** The thumb on it. */
    private int finger = TouchButtons.NONE;
    /** The column of its middle, in pixels. */
    private double x;
    /** The row of its middle, in pixels. */
    private double y;
    /** The move to the right. */
    private double moveX;
    /** The move up. */
    private double moveY;

    /**
     * Create without any thumb.
     */
    ThumbStick()
    {
        super();
    }

    /**
     * Follow the thumb that leads.
     * 
     * @param input The input of the player.
     * @param leader The thumb, {@link TouchButtons#NONE} for none.
     */
    void update(InputState input, int leader)
    {
        if (leader == TouchButtons.NONE)
        {
            moveX = 0.0;
            moveY = 0.0;
        }
        else
        {
            final boolean landed = input.wasPointerLanded(leader);
            final double column = input.getPointerX(leader);
            final double row = input.getPointerY(leader);
            if (landed || leader != finger)
            {
                x = landed ? input.getLandingX(leader) : column;
                y = landed ? input.getLandingY(leader) : row;
            }
            lead(column - x, row - y);
        }
        finger = leader;
    }

    /**
     * Ask the move of the way from the middle to the thumb, and follow it past the edge.
     * 
     * @param right The way to the right, in pixels.
     * @param down The way down, in pixels.
     */
    private void lead(double right, double down)
    {
        final double way = StrictMath.hypot(right, down);
        final double part = way < REST ? 0.0 : Curve.clamp(way / FULL, 0.0, 1.0) / way;
        moveX = right * part;
        moveY = 0.0 - down * part;
        if (way > RADIUS)
        {
            final double over = 1.0 - RADIUS / way;
            x += right * over;
            y += down * over;
        }
    }

    /**
     * Check if a thumb leads.
     * 
     * @return <code>true</code> if so.
     */
    public boolean isHeld()
    {
        return finger != TouchButtons.NONE;
    }

    /**
     * Get the column of the middle.
     * 
     * @return The column, in pixels.
     */
    public double getX()
    {
        return x;
    }

    /**
     * Get the row of the middle.
     * 
     * @return The row, in pixels.
     */
    public double getY()
    {
        return y;
    }

    /**
     * Get the move to the right.
     * 
     * @return The move, from -1 to 1.
     */
    public double getMoveX()
    {
        return moveX;
    }

    /**
     * Get the move up, to the ocean or to the lip.
     * 
     * @return The move, from -1 to 1.
     */
    public double getMoveY()
    {
        return moveY;
    }
}
