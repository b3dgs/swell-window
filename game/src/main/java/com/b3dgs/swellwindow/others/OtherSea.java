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
package com.b3dgs.swellwindow.others;

import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.ride.RideWave;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.solid.Solids;
import com.b3dgs.swellwindow.surfer.SlotWaves;

/**
 * The sea the other surfers are in, at a step.
 * 
 * @param waves The waves of the slot.
 * @param beach The beach.
 * @param level The level of the tide, in meters.
 * @param solids What stands in their way.
 */
record OtherSea(SlotWaves waves, Beach beach, double level, Solids solids)
{
    /**
     * Read the sea at this step.
     * 
     * @param waves The waves of the slot.
     * @param beach The beach.
     * @param solids What stands in their way.
     * @return The sea.
     */
    static OtherSea of(SlotWaves waves, Beach beach, Solids solids)
    {
        return new OtherSea(waves, beach, Tide.level(waves.getTideDate()), solids);
    }

    /**
     * Get the depth of the water.
     * 
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @return The depth, 0 or less on the sand, in meters.
     */
    double getDepth(double x, double y)
    {
        return beach.depth(x, y) + level;
    }

    /**
     * Get a wave as surfers ride it.
     * 
     * @param breaker The wave.
     * @return The wave.
     */
    RideWave read(Breaker breaker)
    {
        return new RideWave(waves.getField(), breaker, waves.getConditions().wind());
    }

    /**
     * Get where surfers wait without any wave in sight.
     * 
     * @param x The place alongshore, in meters.
     * @return The distance from the shoreline, in meters.
     */
    double getLine(double x)
    {
        return waves.getBreakLine(x) + RideTuning.LINEUP_RUN;
    }

    /**
     * Check if the waves are known at a place.
     * 
     * @param x The place alongshore, in meters.
     * @return <code>true</code> if so.
     */
    boolean isFollowed(double x)
    {
        return waves.getField().isFollowed(x, OthersTuning.SEAT_CLEAR);
    }
}
