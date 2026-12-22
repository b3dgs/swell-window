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
 * What the tide and the waves have done to the shore at a time.
 * 
 * @param level The level of the tide, in meters.
 * @param highest The highest level of the tide in the last {@link Tuning#VIEW_WET_HOURS}, in meters.
 * @param runUp The distance the waves have wet the sand beyond the highest waterline, in meters.
 */
record Shore(double level, double highest, double runUp)
{
    /**
     * Get the shore at a time.
     * 
     * @param time The time of the {@link Calendar}, in seconds.
     * @param breakingHeight The breaking height of the waves, in meters.
     * @return The shore.
     */
    static Shore at(double time, double breakingHeight)
    {
        final double level = Tide.level(time);
        final double sinceHigh = Tide.hoursSinceHigh(time);
        // the tide only falls then rises between two high waters: its highest level is at an end or at a high water
        final double before = Math.min(sinceHigh, Tuning.VIEW_WET_HOURS) * Calendar.SECONDS_PER_HOUR;
        return new Shore(level,
                         Math.max(level, Tide.level(Math.max(0.0, time - before))),
                         Tuning.VIEW_RUN_UP + Tuning.VIEW_RUN_UP_HEIGHT * breakingHeight);
    }

    /**
     * Check if the shore has moved enough to be drawn again.
     * 
     * @param other The shore drawn.
     * @return <code>true</code> if a level is {@link Tuning#VIEW_TIDE_STEP} away or more, or the waves differ.
     */
    boolean isAway(Shore other)
    {
        return Math.abs(level - other.level) >= Tuning.VIEW_TIDE_STEP
               || Math.abs(highest - other.highest) >= Tuning.VIEW_TIDE_STEP
               || Double.compare(runUp, other.runUp) != 0;
    }

    /**
     * Get the lines of the shore at a place.
     * 
     * @param beach The beach.
     * @param x The place alongshore, in meters.
     * @param dune The distance of the foot of the dune from the shoreline there, in meters.
     * @param reach The distance the waves wet the sand farther there, in meters.
     * @return The lines.
     */
    Terrain.Lines lines(Beach beach, double x, double dune, double reach)
    {
        return new Terrain.Lines(dune, beach.waterline(x, highest) - runUp - reach, beach.waterline(x, level));
    }
}
