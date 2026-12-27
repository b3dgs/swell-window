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
package com.b3dgs.swellwindow.paddle;

import java.util.Optional;

import com.b3dgs.swellwindow.lineup.LineupReading;
import com.b3dgs.swellwindow.waves.PaddleWave;
import com.b3dgs.swellwindow.waves.Ripple;

/**
 * The broken waves that come to a surfer. A wave that is not broken where the surfer is passes under it: it is none of
 * them.
 */
@FunctionalInterface
public interface PaddleWaves
{
    /** No wave at all. */
    PaddleWaves NONE = (x, y, played) -> Optional.empty();

    /**
     * Get the next broken wave whose front reaches a place.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters, positive toward the ocean.
     * @param played The time after which the front reaches it, excluded, in seconds as played since the start of the
     *            session.
     * @return The wave, empty if none is broken there soon.
     */
    Optional<PaddleWave> next(double x, double y, double played);

    /**
     * Read the next wave that comes to a surfer without foam, to paddle for it.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters, positive toward the ocean.
     * @return The reading, empty if none comes soon, or if these waves cannot be ridden.
     */
    default Optional<LineupReading> lineup(double x, double y)
    {
        return Optional.empty();
    }

    /**
     * Read the next broken wave that comes to a surfer, to ride its foam.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters, positive toward the ocean.
     * @param played The time after which the front reaches the place, excluded, in seconds as played.
     * @return The reading, empty if none comes soon, or if these waves cannot be ridden.
     */
    default Optional<FoamReading> foam(double x, double y, double played)
    {
        return Optional.empty();
    }

    /**
     * Read how the waves that are not broken move the water at a place, now.
     * 
     * @param ripple Where to write it.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters, positive toward the ocean.
     */
    default void look(Ripple ripple, double x, double y)
    {
        ripple.rest();
    }
}
