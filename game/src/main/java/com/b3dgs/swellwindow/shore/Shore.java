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
package com.b3dgs.swellwindow.shore;

import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Profile;
import com.b3dgs.swellwindow.common.Calendar;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Tide;
import com.b3dgs.swellwindow.sea.WaveMath;

/**
 * What the tide and the waves have done to the shore at a time.
 * 
 * @param level The level of the tide, in meters.
 * @param highest The highest level of the tide in the last {@link Tuning#VIEW_WET_HOURS}, in meters.
 * @param breakingHeight The breaking height of the waves, in meters.
 */
public record Shore(double level, double highest, double breakingHeight)
{
    /**
     * Get the shore at a time.
     * 
     * @param time The time of the {@link Calendar}, in seconds.
     * @param breakingHeight The breaking height of the waves, in meters.
     * @return The shore.
     */
    public static Shore at(double time, double breakingHeight)
    {
        final double level = Tide.level(time);
        final double sinceHigh = Tide.hoursSinceHigh(time);
        // the tide only falls then rises between two high waters: its highest level is at an end or at a high water
        final double before = Math.min(sinceHigh, Tuning.VIEW_WET_HOURS) * Calendar.SECONDS_PER_HOUR;
        return new Shore(level,
                         Math.max(level, Tide.level(Math.max(0.0, time - before))),
                         breakingHeight);
    }

    /**
     * Check if the shore has moved enough to be drawn again.
     * 
     * @param other The shore drawn.
     * @return <code>true</code> if a level is {@link Tuning#VIEW_TIDE_STEP} away or more, or the waves differ.
     */
    public boolean isAway(Shore other)
    {
        return Math.abs(level - other.level) >= Tuning.VIEW_TIDE_STEP
               || Math.abs(highest - other.highest) >= Tuning.VIEW_TIDE_STEP
               || Double.compare(breakingHeight, other.breakingHeight) != 0;
    }

    /**
     * Check if a drawing of this shore can stand for another one for a few steps.
     * 
     * @param other The other shore.
     * @return <code>true</code> if no level is over two {@link Tuning#VIEW_TIDE_STEP} away, and the waves are the same.
     */
    boolean isNear(Shore other)
    {
        final double most = 2.5 * Tuning.VIEW_TIDE_STEP;
        return Math.abs(level - other.level) < most
               && Math.abs(highest - other.highest) < most
               && Double.compare(breakingHeight, other.breakingHeight) == 0;
    }

    /**
     * Get the distance the waves have wet the sand beyond the highest waterline: farther in line with a channel, that
     * lets them come unbroken, than behind a bar that holds only a part of their height.
     * 
     * @param beach The beach.
     * @param x The place alongshore, in meters.
     * @return The distance, in meters.
     */
    public double runUp(Beach beach, double x)
    {
        return runUp(beach.profile(x));
    }

    /**
     * Get the distance the waves have wet the sand beyond the highest waterline.
     * 
     * @param profile The bed at the place.
     * @return The distance, in meters.
     */
    private double runUp(Profile profile)
    {
        final double held = WaveMath.heldHeight(Math.max(0.0, profile.crest() + highest));
        return Tuning.VIEW_RUN_UP + Tuning.VIEW_RUN_UP_HEIGHT * Math.min(breakingHeight, held);
    }

    /**
     * Get the lines of the sand at a place. The dune gives way to the highest tides, so that wet sand always lies
     * along the water.
     * 
     * @param beach The beach.
     * @param x The place alongshore, in meters.
     * @param dune The distance of the foot of the dune from the shoreline there, in meters.
     * @return The lines.
     */
    public Terrain.Lines lines(Beach beach, double x, double dune)
    {
        return lines(beach.profile(x), dune);
    }

    /**
     * Get the lines of the sand at a place.
     * 
     * @param profile The bed at the place.
     * @param dune The distance of the foot of the dune from the shoreline there, in meters.
     * @return The lines.
     */
    public Terrain.Lines lines(Profile profile, double dune)
    {
        final double high = profile.fromLand(-highest);
        return new Terrain.Lines(Math.min(dune, high - Tuning.VIEW_RUN_UP),
                                 high - runUp(profile));
    }
}
