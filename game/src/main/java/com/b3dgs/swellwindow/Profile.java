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
package com.b3dgs.swellwindow;

/**
 * The sea bed along a line across the beach, from the dry sand to the open sea: the beach face, of constant slope, down
 * to the trough; the back of the bar, smooth, from the trough to the crest; the seaward face of the bar, down to the
 * outer bed. The depth goes one way only in each part. It takes the opposite of the level of the tide for the depth of
 * the edge of the water.
 * 
 * @param face The slope of the beach face, over the one of the outer bed, without unit.
 * @param trough The depth of the trough under mean sea level, in meters.
 * @param distance The distance of the crest from the shoreline, in meters.
 * @param crest The depth of the crest under mean sea level, the one of the outer bed at most, in meters.
 * @param bar The slope of the seaward face of the bar, over the one of the outer bed, without unit.
 */
record Profile(double face, double trough, double distance, double crest, double bar)
{
    /** Steps of a search by halves: far under a millimeter on any beach. */
    private static final int SEARCH_STEPS = 24;
    /** Step along the way of a wave, in meters. */
    static final double TRAVEL_STEP = 2.0;
    /** Least water that carries the foam of a wave, in meters. */
    private static final double TRAVEL_WATER = 0.1;

    /**
     * Get the depth at a point.
     * 
     * @param y The distance from the shoreline, positive toward the ocean, in meters.
     * @return The depth under mean sea level, in meters, negative over it.
     */
    double depth(double y)
    {
        final double depth;
        if (y <= foot())
        {
            depth = face * y;
        }
        else if (y < distance)
        {
            depth = Curve.mix(trough, crest, Curve.smooth((y - foot()) / (distance - foot())));
        }
        else
        {
            depth = Math.min(crest + bar * (y - distance), Bank.bed(y));
        }
        return depth;
    }

    /**
     * Get the slope at a point.
     * 
     * @param y The distance from the shoreline, in meters.
     * @return The slope, positive where the bed goes down toward the ocean, without unit.
     */
    double slope(double y)
    {
        final double slope;
        if (y <= foot())
        {
            slope = face;
        }
        else if (y < distance)
        {
            slope = Curve.smoothSlope((y - foot()) / (distance - foot())) * (crest - trough) / (distance - foot());
        }
        else if (crest + bar * (y - distance) <= Bank.bed(y))
        {
            slope = bar;
        }
        else
        {
            slope = Tuning.BEACH_OUTER_SLOPE;
        }
        return slope;
    }

    /**
     * Get the first point from the land with a depth.
     * 
     * @param depth The depth under mean sea level, in meters.
     * @return The distance from the shoreline, in meters.
     */
    double fromLand(double depth)
    {
        final double y;
        if (depth <= trough)
        {
            y = depth / face;
        }
        else if (depth < crest)
        {
            y = back(depth);
        }
        else
        {
            y = seaward(depth);
        }
        return y;
    }

    /**
     * Get the first point from the ocean with a depth.
     * 
     * @param depth The depth under mean sea level, in meters.
     * @return The distance from the shoreline, in meters.
     */
    double fromOcean(double depth)
    {
        final double y;
        if (depth >= crest)
        {
            y = seaward(depth);
        }
        else if (depth > trough)
        {
            y = back(depth);
        }
        else
        {
            y = depth / face;
        }
        return y;
    }

    /**
     * Get the point where the foam of a wave ends.
     * 
     * @param depth The depth under mean sea level where the wave breaks, in meters.
     * @param edge The depth under mean sea level of the edge of the water, in meters.
     * @return The distance from the shoreline, in meters: in the trough when the wave broke on the bar and finds there
     *         deeper water, or else at the edge of the water.
     */
    double foamEnd(double depth, double edge)
    {
        final boolean reformed = edge < crest && depth >= crest && depth < trough;
        return reformed ? back(depth) : fromOcean(edge);
    }

    /**
     * Get the depth of the foot of the seaward face of the bar, where it meets the outer bed.
     * 
     * @return The depth under mean sea level, in meters.
     */
    double outer()
    {
        return Bank.bed(distance + (Bank.bed(distance) - crest) / (bar - Tuning.BEACH_OUTER_SLOPE));
    }

    /**
     * Get the time a wave takes from the outer line to a point, at the speed of shallow water.
     * 
     * @param y The distance from the shoreline, in meters.
     * @param level The level of the tide, in meters.
     * @return The time, in seconds, 0 from the outer line on.
     */
    double travel(double y, double level)
    {
        final double way = Math.max(0.0, Tuning.BEACH_OUTER_LINE - y);
        final int steps = (int) Math.ceil(way / TRAVEL_STEP);
        double time = 0.0;
        for (int i = 0; i < steps; i++)
        {
            final double water = depth(y + (i + 1.0 / 2.0) * way / steps) + level;
            time += way / steps / WaveMath.shallowSpeed(Math.max(TRAVEL_WATER, water));
        }
        return time;
    }

    /**
     * Get the times a wave takes from the outer line to each place {@link #TRAVEL_STEP} nearer to the land, the same as
     * {@link #travel(double, double)} at each.
     * 
     * @param level The level of the tide, in meters.
     * @param times The times to fill, in seconds, the first one at the outer line.
     */
    void travels(double level, double[] times)
    {
        times[0] = 0.0;
        for (int i = 1; i < times.length; i++)
        {
            final double water = depth(Tuning.BEACH_OUTER_LINE - (i - 1.0 / 2.0) * TRAVEL_STEP) + level;
            times[i] = times[i - 1] + TRAVEL_STEP / WaveMath.shallowSpeed(Math.max(TRAVEL_WATER, water));
        }
    }

    /**
     * Get the end of the beach face, where the trough starts.
     * 
     * @return The distance from the shoreline, in meters.
     */
    private double foot()
    {
        return trough / face;
    }

    /**
     * Get the point of a depth on the back of the bar.
     * 
     * @param depth The depth, between the ones of the trough and the crest, in meters.
     * @return The distance from the shoreline, in meters.
     */
    private double back(double depth)
    {
        final boolean down = trough < crest;
        double low = foot();
        double high = distance;
        for (int i = 0; i < SEARCH_STEPS; i++)
        {
            final double middle = (low + high) / 2.0;
            final boolean before = depth(middle) < depth;
            if (before == down)
            {
                low = middle;
            }
            else
            {
                high = middle;
            }
        }
        return (low + high) / 2.0;
    }

    /**
     * Get the point of a depth from the crest to the open sea.
     * 
     * @param depth The depth, the one of the crest at least, in meters.
     * @return The distance from the shoreline, in meters.
     */
    private double seaward(double depth)
    {
        return Math.max(distance + (depth - crest) / bar, depth / Tuning.BEACH_OUTER_SLOPE);
    }
}
