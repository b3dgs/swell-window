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
package com.b3dgs.swellwindow.front;

import com.b3dgs.swellwindow.ride.Ride;

/**
 * The spray of the turns seen from the front: thrown once by each turn at the top, by each flight and by each good push
 * of the pumping, from the tail of the board, it stays on the wave where it was thrown.
 */
final class FrontSpray
{
    /** Foot of the spray from the left of its cell, in pixels. */
    private static final int LEFT = 83;
    /** Foot of the spray from the top of its cell, in pixels. */
    private static final int TOP = 83;
    /** Way of its foot behind the middle of the board, in pixels. */
    private static final int BEHIND = 20;
    /** Rows of its foot under the middle of the board. */
    private static final int UNDER = 6;

    /** The time since the last one, in seconds. */
    private double time = Double.POSITIVE_INFINITY;
    /** The way of the surfer along the wave at the last one, in pixels. */
    private double place;
    /** The height on the face of the last one. */
    private double height;
    /** If the manoeuvre that is on has thrown it. */
    private boolean thrown;
    /** The pushes of the pumping seen. */
    private int pushes;

    /**
     * Create without any spray.
     */
    FrontSpray()
    {
        super();
    }

    /**
     * Start to show a ride, without any spray.
     * 
     * @param pushed The pushes of the pumping it already had.
     */
    void start(int pushed)
    {
        time = Double.POSITIVE_INFINITY;
        thrown = false;
        pushes = pushed;
    }

    /**
     * Follow the ride for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param pose The pose of the surfer.
     * @param ride The ride.
     * @param scroll The way of the surfer along the wave, in pixels.
     */
    void update(double stepSeconds, FrontPose pose, Ride ride, double scroll)
    {
        time += stepSeconds;
        final boolean throwing = switch (pose)
        {
            case TOP_TURN -> ride.getProgress() >= FrontTuning.SPRAY_TURN;
            case AIR -> ride.getProgress() >= FrontTuning.SPRAY_AIR;
            default -> false;
        };
        if (throwing && !thrown || ride.getPace().getPushes() > pushes)
        {
            time = 0.0;
            place = scroll;
            height = Math.min(1.0, ride.getHeight());
        }
        thrown = throwing;
        pushes = ride.getPace().getPushes();
    }

    /**
     * Go on for a step once the ride is over.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     */
    void finish(double stepSeconds)
    {
        time += stepSeconds;
    }

    /**
     * Draw the spray, if there is any.
     * 
     * @param piece Its cells.
     * @param pen What lays them.
     * @param shape The lines of the wave.
     * @param scroll The way of the surfer along the wave, in pixels.
     */
    void render(FrontPiece piece, FrontPen pen, FrontShape shape, double scroll)
    {
        if (time < piece.getSeconds())
        {
            final int x = FrontTuning.SURFER - BEHIND - (int) Math.round(scroll - place);
            pen.take(piece, time);
            pen.lay(x - LEFT, Math.rint(shape.getSpot(x, height)) + UNDER - TOP);
        }
    }
}
