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
package com.b3dgs.swellwindow.waves;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Profile;
import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.common.SeaTuning;
import com.b3dgs.swellwindow.common.Tuning;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.sea.Swell;
import com.b3dgs.swellwindow.sea.Wave;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.weather.Conditions;
import com.b3dgs.swellwindow.weather.WaveFace;

/**
 * The waves of a session between the outer line and the shore, cut in columns alongshore over the whole beach, so that
 * they do not depend on the part in view. The time a wave takes to each place comes from the depth and the tide, so its
 * crest bends over the bars and the channels; an oblique swell crosses the outer line later on the side it goes to. All
 * is a function of the played time: nothing is moved step by step.
 */
public final class WaveField
{
    /** Water under which a wave has reached the edge, in meters: more than that behind the foam lets it go on. */
    private static final double EDGE_WATER = 0.1;

    /** The place alongshore of the middle of each column, in meters. */
    private final double[] places;
    /** The width of a column, in meters. */
    private final double columnSize;
    /** The times from the outer line to the places toward the land, by column, in seconds. */
    private final double[][] times;
    /** The delay of the crossing of the outer line in each column, in seconds. */
    private final double[] delays;
    /** The bed of each column. */
    private final Profile[] profiles;
    /** The time from the outer line to the edge of the water in each column, in seconds. */
    private final double[] edges;
    /** The break of a wave in each column, in meters, reused. */
    private final double[] breaks;
    /** The end of the foam of a wave in each column, in meters, reused. */
    private final double[] ends;
    /** The waves on their way, by growing time. */
    private final List<Breaker> breakers = new ArrayList<>();
    /** The beach. */
    private Beach beach;
    /** The waves of the session. */
    private WaveSets sets;
    /** If the sea is flat. */
    private boolean flat;
    /** The largest delay of a column, in seconds. */
    private double delay;
    /** The level of the tide, in meters. */
    private double level;
    /** The factor of the breaking depth, without unit. */
    private double depthFactor;
    /** The time since the start of the session as played, in seconds. */
    private double played;
    /** The time as played up to which the waves have been taken, in seconds. */
    private double taken;
    /** The number of waves taken. */
    private int count;

    /**
     * Create a field without waves.
     * 
     * @param left The place alongshore of the left of the first column, in meters.
     * @param columnSize The width of a column, in meters.
     * @param columns The number of columns.
     * @param bottom The distance from the shoreline of the lowest place in view, in meters.
     */
    WaveField(double left, double columnSize, int columns, double bottom)
    {
        this.columnSize = columnSize;
        places = new double[columns];
        delays = new double[columns];
        profiles = new Profile[columns];
        edges = new double[columns];
        breaks = new double[columns];
        ends = new double[columns];
        for (int column = 0; column < columns; column++)
        {
            places[column] = left + (column + 1.0 / 2.0) * columnSize;
        }
        final double way = Tuning.BEACH_OUTER_LINE - Math.min(bottom, 0.0);
        times = new double[columns][(int) Math.ceil(way / Profile.TRAVEL_STEP) + 1];
    }

    /**
     * Create a field without waves over a whole beach, in columns of {@link Tuning#VIEW_WAVE_COLUMN}.
     * 
     * @param length The length of the beach, in meters.
     * @return The field.
     */
    public static WaveField of(double length)
    {
        final double column = Tuning.VIEW_WAVE_COLUMN / (double) Tuning.VIEW_SCALE;
        return new WaveField(0.0,
                             column,
                             (int) Math.ceil(length / column),
                             -Tuning.VIEW_LAND);
    }

    /**
     * Start a session, the waves that crossed the outer line before it on their way.
     * 
     * @param beach The beach.
     * @param sets The waves of the session.
     * @param conditions The conditions they come with. A flat sea has no wave.
     * @param level The level of the tide, in meters.
     * @param depthFactor The factor of the breaking depth with the wind, as {@link WaveFace#depthFactor()}.
     */
    public void enter(Beach beach, WaveSets sets, Conditions conditions, double level, double depthFactor)
    {
        this.beach = beach;
        this.sets = sets;
        flat = conditions.isFlat();
        breakers.clear();
        count = 0;
        delay = 0.0;
        final Swell swell = conditions.primary();
        // the crest keeps along the shore the speed it has in deep water
        final double speed = WaveMath.wavelength(swell.period()) / swell.period();
        final double slowness = -StrictMath.sin(Math.toRadians(swell.direction())) / speed;
        final double middle = Math.min((places[0] + places[places.length - 1]) / 2.0, SeaTuning.SEA_MIDDLE);
        for (int column = 0; column < delays.length; column++)
        {
            delays[column] = (places[column] - middle) * slowness;
            delay = Math.max(delay, delays[column]);
            profiles[column] = beach.profile(places[column]);
        }
        settle(level, depthFactor);
        taken = -getLongest();
        advance(0.0);
    }

    /**
     * Get the longest time from the crossing of the middle of the outer line by a wave to the end of all it leaves.
     * 
     * @return The time, in seconds.
     */
    double getLongest()
    {
        double longest = 0.0;
        for (int column = 0; column < places.length; column++)
        {
            longest = Math.max(longest, delays[column] + edges[column]);
        }
        return longest + Math.max(Breaker.FOAM_LONGEST * Tuning.VIEW_FOAM_SECONDS, Tuning.VIEW_SWASH_SECONDS);
    }

    /**
     * Follow the tide and the wind, that change the speed of the waves and where they break.
     * 
     * @param newLevel The level of the tide, in meters.
     * @param newFactor The factor of the breaking depth with the wind.
     */
    public void settle(double newLevel, double newFactor)
    {
        level = newLevel;
        depthFactor = newFactor;
        for (int column = 0; column < places.length; column++)
        {
            profiles[column].travels(level, times[column]);
            edges[column] = getTime(column, profiles[column].fromLand(-level));
        }
        breakers.forEach(this::settle);
    }

    /**
     * Find where a wave breaks.
     * 
     * @param breaker The wave.
     */
    private void settle(Breaker breaker)
    {
        final double depth = WaveMath.breakingDepth(breaker.getWave().height()) * depthFactor;
        for (int column = 0; column < places.length; column++)
        {
            final Profile profile = profiles[column];
            breaks[column] = profile.fromOcean(depth - level);
            ends[column] = getFoamEnd(profile, depth, breaks[column]);
            final boolean again = profile.crest() + level >= Tuning.VIEW_BAR_WATER
                                  && profile.depth(ends[column]) + level > EDGE_WATER;
            final double endAt = getTime(column, ends[column]);
            breaker.set(column,
                        getTime(column, breaks[column]),
                        endAt,
                        again ? Math.max(endAt, edges[column]) : endAt);
        }
        breaker.findSides(breaks, ends, columnSize);
    }

    /**
     * Get the place a wave breaks at in a column by the depth alone, the same as
     * {@link Beach#breakLine(double, double, double)}.
     * 
     * @param column The column.
     * @param depth The breaking depth, in meters, positive.
     * @return The distance from the shoreline, in meters.
     */
    public double getBreakLine(int column, double depth)
    {
        return profiles[column].fromOcean(depth - level);
    }

    /**
     * Get the end of the foam of a wave. A bar nearly dry stops it as the shore does.
     * 
     * @param profile The bed of the column.
     * @param depth The breaking depth, in meters.
     * @param place The distance of the break from the shoreline, in meters.
     * @return The distance from the shoreline, in meters.
     */
    private double getFoamEnd(Profile profile, double depth, double place)
    {
        final double end;
        if (profile.crest() + level < Tuning.VIEW_BAR_WATER)
        {
            end = profile.fromOcean(Tuning.VIEW_BAR_WATER - level);
        }
        else
        {
            end = profile.foamEnd(depth - level, -level);
        }
        return Math.min(place, end);
    }

    /**
     * Go on to a time.
     * 
     * @param time The time since the start of the session as played, in seconds, never before the last one.
     */
    public void advance(double time)
    {
        played = time;
        final double to = played + delay + SeaTuning.SEA_AHEAD;
        if (to > taken && !flat)
        {
            for (final Wave wave : sets.between(taken, to))
            {
                final Breaker breaker = new Breaker(wave, count, places.length);
                settle(breaker);
                breakers.add(breaker);
                count++;
            }
            taken = to;
        }
        breakers.removeIf(this::isOver);
    }

    /**
     * Check if nothing is left of a wave.
     * 
     * @param breaker The wave.
     * @return <code>true</code> if its foam and its swash are gone in every column.
     */
    private boolean isOver(Breaker breaker)
    {
        final double foam = breaker.getFoamSeconds();
        boolean over = true;
        for (int column = 0; column < places.length && over; column++)
        {
            final double end = Math.max(breaker.getEndAt(column) + foam,
                                        breaker.getEdgeAt(column) + Tuning.VIEW_SWASH_SECONDS);
            over = getSince(breaker, column) > end;
        }
        return over;
    }

    /**
     * Get the waves on their way.
     * 
     * @return The waves, the closest to the land first.
     */
    public List<Breaker> getBreakers()
    {
        return Collections.unmodifiableList(breakers);
    }

    /**
     * Get the beach the waves come to.
     * 
     * @return The beach.
     */
    public Beach getBeach()
    {
        return beach;
    }

    /**
     * Get the level of the tide the waves follow.
     * 
     * @return The level, in meters.
     */
    public double getLevel()
    {
        return level;
    }

    /**
     * Get the factor of the breaking depth with the wind the waves follow.
     * 
     * @return The factor, without unit.
     */
    public double getDepthFactor()
    {
        return depthFactor;
    }

    /**
     * Get the place of the middle of a column.
     * 
     * @param column The column.
     * @return The place alongshore, in meters.
     */
    public double getX(int column)
    {
        return places[column];
    }

    /**
     * Get the time since the start of the session as played.
     * 
     * @return The time of the last advance, in seconds.
     */
    public double getPlayed()
    {
        return played;
    }

    /**
     * Get the number of columns.
     * 
     * @return The number of columns.
     */
    public int getColumns()
    {
        return places.length;
    }

    /**
     * Get the time since a wave crossed the outer line in a column.
     * 
     * @param breaker The wave.
     * @param column The column.
     * @return The time, in seconds, negative when it has not yet.
     */
    public double getSince(Breaker breaker, int column)
    {
        return played - breaker.getWave().played() - delays[column];
    }

    /**
     * Get the place of a wave in a column.
     * 
     * @param column The column.
     * @param since The time since it crossed the outer line, in seconds.
     * @return The distance from the shoreline, in meters, always falling with the time.
     */
    public double getPlace(int column, double since)
    {
        final double[] line = times[column];
        int low = 0;
        int high = line.length - 1;
        while (high - low > 1)
        {
            final int middle = (low + high) / 2;
            if (line[middle] <= since)
            {
                low = middle;
            }
            else
            {
                high = middle;
            }
        }
        final double part = Curve.clamp((since - line[low]) / (line[high] - line[low]), 0.0, 1.0);
        return Tuning.BEACH_OUTER_LINE - (low + part) * Profile.TRAVEL_STEP;
    }

    /**
     * Get the time a wave takes to a place in a column, the reverse of {@link #getPlace(int, double)}.
     * 
     * @param column The column.
     * @param place The distance from the shoreline, in meters.
     * @return The time, in seconds, 0 from the outer line on.
     */
    public double getTime(int column, double place)
    {
        final double[] line = times[column];
        final double index = Curve.clamp((Tuning.BEACH_OUTER_LINE - place) / Profile.TRAVEL_STEP,
                                         0.0,
                                         line.length - 1.0);
        final int low = Math.min((int) index, line.length - 2);
        return Curve.mix(line[low], line[low + 1], index - low);
    }

    /**
     * Count the waves that show a line without foam in the view.
     * 
     * @param from The first column in the view.
     * @param end The column after the last one.
     * @param low The distance from the shoreline of the bottom of the view, in meters.
     * @param high The distance from the shoreline of the top of the view, in meters.
     * @return The number of waves.
     */
    int countLines(int from, int end, double low, double high)
    {
        return (int) breakers.stream().filter(breaker -> isSeen(breaker, false, from, end, low, high)).count();
    }

    /**
     * Count the waves that have a broken part in the view.
     * 
     * @param from The first column in the view.
     * @param end The column after the last one.
     * @param low The distance from the shoreline of the bottom of the view, in meters.
     * @param high The distance from the shoreline of the top of the view, in meters.
     * @return The number of waves.
     */
    int countBroken(int from, int end, double low, double high)
    {
        return (int) breakers.stream().filter(breaker -> isSeen(breaker, true, from, end, low, high)).count();
    }

    /**
     * Check if a part of a wave is in the view.
     * 
     * @param breaker The wave.
     * @param broken <code>true</code> for its broken part, <code>false</code> for the other one.
     * @param from The first column in the view.
     * @param end The column after the last one.
     * @param low The distance from the shoreline of the bottom of the view, in meters.
     * @param high The distance from the shoreline of the top of the view, in meters.
     * @return <code>true</code> if in the view in a column at least.
     */
    private boolean isSeen(Breaker breaker, boolean broken, int from, int end, double low, double high)
    {
        boolean seen = false;
        for (int column = from; column < end && !seen; column++)
        {
            final double since = getSince(breaker, column);
            if (broken ? breaker.isBroken(column, since) : breaker.isLine(column, since))
            {
                final double place = getPlace(column, since);
                seen = place >= low && place <= high;
            }
        }
        return seen;
    }
}
