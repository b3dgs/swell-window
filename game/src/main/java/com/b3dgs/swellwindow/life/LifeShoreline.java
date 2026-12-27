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

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Profile;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.shore.Shore;
import com.b3dgs.swellwindow.shore.ShoreLines;

/**
 * The lines the life of the beach follows, kept at places close to each other so that asking them costs nothing: the
 * edge of the water, the foot of the dune as it is drawn, and the line beyond which no wave of the slot breaks. They
 * change with the tide and with the day.
 */
final class LifeShoreline
{
    /** Distance between two places, in meters. */
    static final double SPACING = 8.0;
    /** Places on each side among which the farthest break is taken. */
    private static final int AROUND = 8;

    /** The seed of the game, for the foot of the dune. */
    private final long seed;
    /** The foot of the dune of the day, without the tides, in meters. */
    private final double[] foot;
    /** The foot of the dune drawn, in meters. */
    private final double[] dune;
    /** The edge of the water, in meters. */
    private final double[] water;
    /** The break of the largest waves, in meters. */
    private final double[] breaks;
    /** The farthest break around each place, in meters. */
    private final double[] outer;
    /** The length of the beach, in meters. */
    private final double length;
    /** The bed at each place: long to find, and the same all day. */
    private final Profile[] profiles;
    /** The beach. */
    private Beach beach;

    /**
     * Create the lines, to give a beach.
     * 
     * @param length The length of the beach, in meters.
     * @param seed The seed of the game.
     */
    LifeShoreline(double length, long seed)
    {
        super();
        this.length = length;
        this.seed = seed;
        final int places = (int) Math.ceil(length / SPACING) + 1;
        profiles = new Profile[places];
        foot = new double[places];
        dune = new double[places];
        water = new double[places];
        breaks = new double[places];
        outer = new double[places];
    }

    /**
     * Get a line at a place.
     * 
     * @param line The line.
     * @param x The place alongshore, in meters, held in the beach.
     * @return The distance from the shoreline, in meters.
     */
    private static double get(double[] line, double x)
    {
        final double place = Curve.clamp(x / SPACING, 0.0, line.length - 1.0);
        final int before = Math.min((int) place, line.length - 2);
        return Values.lerp(line[before], line[before + 1], place - before);
    }

    /**
     * Take the beach of a day.
     * 
     * @param newBeach The beach.
     */
    void enter(Beach newBeach)
    {
        beach = newBeach;
        for (int place = 0; place < foot.length; place++)
        {
            profiles[place] = beach.profile(place * SPACING);
            foot[place] = ShoreLines.findDune(beach, seed, place * SPACING);
        }
    }

    /**
     * Follow the tide and the waves.
     * 
     * @param shore What they have done to the shore.
     */
    void follow(Shore shore)
    {
        // the largest wave of a set, that the wind breaks as early as it can
        final double depth = WaveMath.breakingDepth(shore.breakingHeight() * Tuning.SET_LARGEST_MAX)
                             * (1.0 + Tuning.FACE_EARLY);
        for (int place = 0; place < water.length; place++)
        {
            final Profile profile = profiles[place];
            water[place] = profile.fromLand(-shore.level());
            dune[place] = shore.lines(profile, foot[place]).dune();
            breaks[place] = profile.fromOcean(depth - shore.level());
        }
        for (int place = 0; place < outer.length; place++)
        {
            outer[place] = findOuter(place);
        }
    }

    /**
     * Find the farthest break around a place.
     * 
     * @param place The place.
     * @return The distance from the shoreline, in meters.
     */
    private double findOuter(int place)
    {
        double farthest = breaks[place];
        for (int near = Math.max(0, place - AROUND); near <= Math.min(breaks.length - 1, place + AROUND); near++)
        {
            farthest = Math.max(farthest, breaks[near]);
        }
        return farthest;
    }

    /**
     * Get the foot of the dune of the day when the tide has not been over a shore.
     * 
     * @param x The place alongshore, in meters.
     * @return The distance from the shoreline, in meters.
     */
    double getFoot(double x)
    {
        return get(foot, x);
    }

    /**
     * Get the foot of the dune drawn.
     * 
     * @param x The place alongshore, in meters.
     * @return The distance from the shoreline, in meters.
     */
    double getDune(double x)
    {
        return get(dune, x);
    }

    /**
     * Get the edge of the water.
     * 
     * @param x The place alongshore, in meters.
     * @return The distance from the shoreline, in meters.
     */
    double getWater(double x)
    {
        return get(water, x);
    }

    /**
     * Get the line no wave of the slot breaks beyond, around a place.
     * 
     * @param x The place alongshore, in meters.
     * @return The distance from the shoreline, in meters.
     */
    double getBreak(double x)
    {
        return get(outer, x);
    }

    /**
     * Get the place where a session starts.
     * 
     * @return The place alongshore, in meters.
     */
    double getStart()
    {
        return beach.getStart();
    }

    /**
     * Get the length of the beach.
     * 
     * @return The length, in meters.
     */
    double getLength()
    {
        return length;
    }
}
