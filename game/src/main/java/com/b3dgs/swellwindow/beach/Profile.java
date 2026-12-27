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
package com.b3dgs.swellwindow.beach;

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.WaveMath;

/**
 * The sea bed along a line across the beach, from the dry sand to the open sea: the beach face, of constant slope under
 * mean sea level and of another one over it, down to the trough; the back of the bar, smooth, from the trough to the
 * crest; the seaward face of the bar, down to the outer bed. The beach face ends flat and the seaward face starts flat,
 * so the bed has no edge. The depth goes one way only in each part. It takes the opposite of the level of the tide for
 * the depth of the edge of the water.
 * 
 * @param face The slope of the beach face, over the one of the outer bed, without unit.
 * @param trough The depth of the trough under mean sea level, in meters.
 * @param distance The distance of the crest from the shoreline, in meters.
 * @param crest The depth of the crest under mean sea level, the one of the outer bed at most, in meters.
 * @param bar The slope of the seaward face of the bar, over the one of the outer bed, without unit.
 * @param shore The distance of the edge of the water at mean sea level from the shoreline of a straight beach, in
 *            meters, positive toward the ocean. The beach comes back to the straight one {@link Tuning#SHORE_BACK}
 *            behind it.
 * @param outer The same distance for the outer bed, in meters: the one of a plane that comes out at sea level.
 */
public record Profile(double face, double trough, double distance, double crest, double bar, double shore, double outer)
{
    /** Steps of a search by halves: far under a millimeter on any beach. */
    private static final int SEARCH_STEPS = 24;
    /** Step along the way of a wave, in meters. */
    public static final double TRAVEL_STEP = 2.0;
    /** Least water that carries the foam of a wave, in meters. */
    private static final double TRAVEL_WATER = 0.1;

    /**
     * Create the bed of a straight beach.
     * 
     * @param face The slope of the beach face.
     * @param trough The depth of the trough, in meters.
     * @param distance The distance of the crest, in meters.
     * @param crest The depth of the crest, in meters.
     * @param bar The slope of the seaward face of the bar.
     */
    Profile(double face, double trough, double distance, double crest, double bar)
    {
        this(face, trough, distance, crest, bar, 0.0, 0.0);
    }

    /**
     * Get the depth at a point.
     * 
     * @param y The distance from the shoreline, positive toward the ocean, in meters.
     * @return The depth under mean sea level, in meters, negative over it.
     */
    public double depth(double y)
    {
        return depth(y, foot());
    }

    /**
     * Get the depth at a point, for a caller that looks at many of them.
     * 
     * @param y The distance from the shoreline, positive toward the ocean, in meters.
     * @param foot The end of the beach face, as {@link #foot()}, in meters.
     * @return The depth under mean sea level, in meters, negative over it.
     */
    public double depth(double y, double foot)
    {
        final double depth;
        if (y <= shore)
        {
            depth = back() * (y - shore);
        }
        else if (y <= foot)
        {
            depth = trough - fall(foot - y, face, footRound());
        }
        else if (y < distance)
        {
            depth = Values.lerp(trough, crest, Curve.smooth((y - foot) / (distance - foot)));
        }
        else
        {
            depth = Math.min(crest + fall(y - distance, bar, Tuning.SHORE_ROUND), Bank.bed(y - outer));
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
        if (y <= shore)
        {
            slope = back();
        }
        else if (y <= foot())
        {
            slope = face * Math.min(1.0, (foot() - y) / footRound());
        }
        else if (y < distance)
        {
            slope = Curve.smoothSlope((y - foot()) / (distance - foot())) * (crest - trough) / (distance - foot());
        }
        else if (crest + fall(y - distance, bar, Tuning.SHORE_ROUND) <= Bank.bed(y - outer))
        {
            slope = bar * Math.min(1.0, (y - distance) / Tuning.SHORE_ROUND);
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
    public double fromLand(double depth)
    {
        final double y;
        if (depth <= trough)
        {
            y = fromFace(depth);
        }
        else if (depth < crest)
        {
            y = behind(depth);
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
    public double fromOcean(double depth)
    {
        final double y;
        if (depth >= crest)
        {
            y = seaward(depth);
        }
        else if (depth > trough)
        {
            y = behind(depth);
        }
        else
        {
            y = fromFace(depth);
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
    public double foamEnd(double depth, double edge)
    {
        final boolean reformed = edge < crest && depth >= crest && depth < trough;
        return reformed ? behind(depth) : fromOcean(edge);
    }

    /**
     * Get the depth of the foot of the seaward face of the bar, where it meets the outer bed.
     * 
     * @return The depth under mean sea level, in meters.
     */
    double barFoot()
    {
        final double bed = Bank.bed(distance - outer);
        final double start = Tuning.SHORE_ROUND * bar / 2.0;
        return bed + Tuning.BEACH_OUTER_SLOPE * (bed - crest + start) / (bar - Tuning.BEACH_OUTER_SLOPE);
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
        final int steps = (int) (way / TRAVEL_STEP);
        final double foot = foot();
        double time = 0.0;
        for (int i = 0; i < steps; i++)
        {
            time += TRAVEL_STEP / speed(i, level, foot);
        }
        time += (way - steps * TRAVEL_STEP) / speed(steps, level, foot);
        return time;
    }

    /**
     * Get the times a wave takes from the outer line to each place {@link #TRAVEL_STEP} nearer to the land, the same as
     * {@link #travel(double, double)} at each.
     * 
     * @param level The level of the tide, in meters.
     * @param times The times to fill, in seconds, the first one at the outer line.
     */
    public void travels(double level, double[] times)
    {
        final double foot = foot();
        times[0] = 0.0;
        for (int i = 1; i < times.length; i++)
        {
            times[i] = times[i - 1] + TRAVEL_STEP / speed(i - 1, level, foot);
        }
    }

    /**
     * Get the speed of a wave in a step of its way: the one in the middle of the step.
     * 
     * @param step The step, from 0 at the outer line.
     * @param level The level of the tide, in meters.
     * @param foot The end of the beach face, in meters.
     * @return The speed, in meters per second.
     */
    private double speed(int step, double level, double foot)
    {
        final double water = depth(Tuning.BEACH_OUTER_LINE - (step + 1.0 / 2.0) * TRAVEL_STEP, foot) + level;
        return WaveMath.shallowSpeed(Math.max(TRAVEL_WATER, water));
    }

    /**
     * Get how much a slope that starts flat goes down.
     * 
     * @param way The distance from its start, in meters, 0 at least.
     * @param slope The slope once it is whole, without unit.
     * @param round The way it takes to be whole, in meters.
     * @return The height, in meters.
     */
    private static double fall(double way, double slope, double round)
    {
        return way < round ? slope * way * way / (2.0 * round) : slope * (way - round / 2.0);
    }

    /**
     * Get the distance from the start of a slope that starts flat to a height: the opposite of
     * {@link #fall(double, double, double)}.
     * 
     * @param height The height, in meters, 0 at least.
     * @param slope The slope once it is whole, without unit.
     * @param round The way it takes to be whole, in meters.
     * @return The distance, in meters.
     */
    private static double way(double height, double slope, double round)
    {
        final double way = height / slope;
        return way < round / 2.0 ? Math.sqrt(2.0 * round * way) : way + round / 2.0;
    }

    /**
     * Get the way the beach face takes to become flat at its foot.
     * 
     * @return The way, in meters: it starts under mean sea level.
     */
    private double footRound()
    {
        return Math.min(Tuning.SHORE_ROUND, trough / face);
    }

    /**
     * Get the slope of the beach over mean sea level: steeper behind a bay, gentler behind a horn.
     * 
     * @return The slope, without unit.
     */
    private double back()
    {
        return face * Tuning.SHORE_BACK / (Tuning.SHORE_BACK + shore);
    }

    /**
     * Get the point of a depth on the beach face.
     * 
     * @param depth The depth, the one of the trough at most, in meters, negative over mean sea level.
     * @return The distance from the shoreline, in meters.
     */
    private double fromFace(double depth)
    {
        return depth < 0.0 ? shore + depth / back() : foot() - way(trough - depth, face, footRound());
    }

    /**
     * Get the end of the beach face, where the trough starts.
     * 
     * @return The distance from the shoreline, in meters.
     */
    public double foot()
    {
        return shore + way(trough, face, footRound());
    }

    /**
     * Get the point of a depth on the back of the bar.
     * 
     * @param depth The depth, between the ones of the trough and the crest, in meters.
     * @return The distance from the shoreline, in meters.
     */
    private double behind(double depth)
    {
        final boolean down = trough < crest;
        final double foot = foot();
        double low = foot;
        double high = distance;
        for (int i = 0; i < SEARCH_STEPS; i++)
        {
            final double middle = (low + high) / 2.0;
            final boolean before = depth(middle, foot) < depth;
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
        return Math.max(distance + way(depth - crest, bar, Tuning.SHORE_ROUND),
                        outer + depth / Tuning.BEACH_OUTER_SLOPE);
    }
}
