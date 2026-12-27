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
package com.b3dgs.swellwindow.lookout;

/**
 * The time and the place of the eye of a frame.
 * 
 * @param alpha The part of the last step to draw, from 0 to 1.
 * @param time The time in the picture, in seconds.
 * @param side The way of the eye along the coast from the place it opened at, in meters.
 */
record LookoutMoment(double alpha, double time, double side)
{
    /**
     * Create a moment.
     * 
     * @param alpha The part of the last step to draw, from 0 to 1.
     * @param time The time in the picture, in seconds.
     * @param side The way of the eye along the coast from the place it opened at, in meters.
     * @return The moment.
     */
    static LookoutMoment at(double alpha, double time, double side)
    {
        return new LookoutMoment(alpha, time, side);
    }
}
