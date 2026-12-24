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
package com.b3dgs.swellwindow.ride;

import java.util.List;

import com.b3dgs.swellwindow.beach.PeelSide;

/**
 * What the log keeps of a ride (REQ-15, REQ-18): facts, no score.
 * 
 * @param height The height of the wave where it breaks, or of the foam where it took the surfer, in meters.
 * @param side The side ridden, left or right.
 * @param duration The time from the take-off to the end, in seconds.
 * @param length The way over the ground, in meters.
 * @param topSpeed The largest speed over the ground, in meters per second.
 * @param manoeuvres The manoeuvres done, in order.
 * @param end How it ended.
 */
public record RideRecord(double height,
                         PeelSide side,
                         double duration,
                         double length,
                         double topSpeed,
                         List<RideMove> manoeuvres,
                         RideEnd end)
{
    /**
     * Create a record.
     */
    public RideRecord
    {
        manoeuvres = List.copyOf(manoeuvres);
    }
}
