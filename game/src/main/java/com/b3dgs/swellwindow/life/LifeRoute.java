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
package com.b3dgs.swellwindow.life;

import com.b3dgs.lionengine.RandomSource;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;

/**
 * The way of a group of gulls that flies: out over the sea, along the beach away from who made it fly, then back on the
 * sand, or out of the beach. Drawn again at each flight.
 */
final class LifeRoute
{
    /** Number of places of a way, the last one included. */
    static final int LEGS = 3;
    /** Distance from the limits of the beach at which nothing is in any view, in meters. */
    static final double OUT = 30.0;
    /** Distance from the shoreline over which nothing is in any view, in meters. */
    static final double BEYOND = Tuning.VIEW_HEIGHT / (double) Tuning.VIEW_SCALE - Tuning.VIEW_LAND + OUT;
    /** Distance kept from the ends of the beach by a group on the sand, in meters. */
    private static final double MARGIN = 60.0;
    /** Parts of the way along the beach of the places over the sea. */
    private static final double[] PARTS = {0.35, 0.8};
    /** Least distance from the edge of the water of the places over the sea, in meters. */
    private static final double SEA_MIN = 45.0;
    /** Largest distance from the edge of the water of the places over the sea, in meters. */
    private static final double SEA_MAX = 120.0;

    /** The places alongshore, in meters. */
    private final double[] xs = new double[LEGS];
    /** The distances from the shoreline, in meters. */
    private final double[] ys = new double[LEGS];
    /** If the group leaves the beach. */
    private boolean leaving;

    /**
     * Create a way, to draw.
     */
    LifeRoute()
    {
        super();
    }

    /**
     * Draw a way.
     * 
     * @param random The stream of the group.
     * @param from The place alongshore of the group, in meters.
     * @param side The way along the beach: 1 to the right, -1 to the left.
     * @param shoreline The edge of the water.
     */
    void draw(RandomSource random, double from, double side, LifeShoreline shoreline)
    {
        final double away = Curve.mix(LifeTuning.GULL_AWAY_MIN, LifeTuning.GULL_AWAY_MAX, random.nextDouble());
        final double end = from + side * away;
        final boolean left = random.nextDouble() < LifeTuning.GULL_LEAVE;
        leaving = left || end < MARGIN || end > shoreline.getLength() - MARGIN;
        for (int leg = 0; leg < PARTS.length; leg++)
        {
            xs[leg] = from + side * away * PARTS[leg];
            ys[leg] = shoreline.getWater(xs[leg]) + Curve.mix(SEA_MIN, SEA_MAX, random.nextDouble());
        }
        xs[LEGS - 1] = end;
        // far enough to be out of the view before it gets there
        ys[LEGS - 1] = leaving ? 2.0 * BEYOND : shoreline.getWater(end);
    }

    /**
     * Check if the way goes out of the beach.
     * 
     * @return <code>true</code> if so, <code>false</code> if it comes back on the sand.
     */
    boolean isLeaving()
    {
        return leaving;
    }

    /**
     * Get a place of the way.
     * 
     * @param leg The rank of the place, from 0.
     * @return The place alongshore, in meters.
     */
    double getX(int leg)
    {
        return xs[leg];
    }

    /**
     * Get a place of the way.
     * 
     * @param leg The rank of the place, from 0.
     * @return The distance from the shoreline, in meters.
     */
    double getY(int leg)
    {
        return ys[leg];
    }

    /**
     * Get the place alongshore where the way ends.
     * 
     * @return The place, in meters.
     */
    double getEnd()
    {
        return xs[LEGS - 1];
    }
}
