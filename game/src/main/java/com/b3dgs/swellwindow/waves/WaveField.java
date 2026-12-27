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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.beach.Profile;
import com.b3dgs.swellwindow.common.CoastTuning;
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
 * they do not depend on the part in view. On a coast longer than {@link CoastTuning#WAVE_UNITS} banks on each side of
 * the surfer, only the columns around it are followed ({@link #watch(double)}), and the waves are the same there as if
 * all were: a longer coast costs nothing more. There is no wave in the others. The time a wave takes to each place
 * comes from the depth and the tide, so its crest bends over the bars and the channels; an oblique swell crosses the
 * outer line later on the side it goes to. All is a function of the played time: nothing is moved step by step.
 */
public final class WaveField
{
    /** Water under which a wave has reached the edge, in meters: more than that behind the foam lets it go on. */
    private static final double EDGE_WATER = 0.1;

    /** The place alongshore of the middle of each column, in meters. */
    private final double[] places;
    /** The width of a column, in meters. */
    private final double columnSize;
    /** The width followed on each side of a bank unit, in units, 0 for the whole beach. */
    private final int around;
    /** The first column followed. */
    private int from;
    /** The column after the last one followed. */
    private int end;
    /** The bank unit the columns followed are around. */
    private int unit;
    /** The times from the outer line to the places toward the land, by column, in seconds, none where not followed. */
    private final double[][] times;
    /** The number of times of a column. */
    private final int steps;
    /** The delay of the crossing of the outer line in each column, in seconds. */
    private final double[] delays;
    /** The bed of each column followed. */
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
    /** The longest time a wave crosses the outer line in a column before it does in the middle, in seconds. */
    private double lead;
    /** The longest time a wave crosses the outer line in a column after it does in the middle, in seconds. */
    private double lag;
    /** The level of the tide, in meters. */
    private double level;
    /** The factor of the breaking depth, without unit. */
    private double depthFactor;
    /** The time since the start of the session as played, in seconds. */
    private double played;
    /** The time as played up to which the waves have been taken, in seconds. */
    private double taken;
    /** The number of times where the waves break was found again. */
    private int changes;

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
        this(left, columnSize, columns, bottom, 0);
    }

    /**
     * Create a field without waves, followed around its middle first.
     * 
     * @param left The place alongshore of the left of the first column, in meters.
     * @param columnSize The width of a column, in meters.
     * @param columns The number of columns.
     * @param bottom The distance from the shoreline of the lowest place in view, in meters.
     * @param around The bank units followed on each side of one, 0 for the whole beach.
     */
    private WaveField(double left, double columnSize, int columns, double bottom, int around)
    {
        this.columnSize = columnSize;
        this.around = around;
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
        steps = (int) Math.ceil(way / Profile.TRAVEL_STEP) + 1;
        times = new double[columns][];
        aim(getUnit(places[columns / 2]));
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
        final boolean whole = length <= (2 * CoastTuning.WAVE_UNITS + 1) * Tuning.BEACH_UNIT_WIDTH;
        return new WaveField(0.0,
                             column,
                             (int) Math.ceil(length / column),
                             -Tuning.VIEW_LAND,
                             whole ? 0 : CoastTuning.WAVE_UNITS);
    }

    /**
     * Get the bank unit of a place.
     * 
     * @param x The place alongshore, in meters.
     * @return The unit, from 0.
     */
    private static int getUnit(double x)
    {
        return (int) Math.floor(x / Tuning.BEACH_UNIT_WIDTH);
    }

    /**
     * Follow the columns around a bank unit. The rows of the times that are not any more serve again.
     * 
     * @param next The unit.
     */
    private void aim(int next)
    {
        unit = next;
        from = 0;
        end = places.length;
        if (around > 0)
        {
            final double unitColumns = Tuning.BEACH_UNIT_WIDTH / columnSize;
            from = Math.max(0, (int) ((next - around) * unitColumns));
            end = Math.min(places.length, (int) ((next + around + 1) * unitColumns));
        }
        final Deque<double[]> free = new ArrayDeque<>();
        for (int column = 0; column < times.length; column++)
        {
            if (times[column] != null && !isFollowed(column))
            {
                free.add(times[column]);
                times[column] = null;
                profiles[column] = null;
            }
        }
        for (int column = from; column < end; column++)
        {
            if (times[column] == null)
            {
                times[column] = free.isEmpty() ? new double[steps] : free.remove();
            }
        }
    }

    /**
     * Check if a column is followed.
     * 
     * @param column The column.
     * @return <code>true</code> if the waves are known there.
     */
    private boolean isFollowed(int column)
    {
        return column >= from && column < end;
    }

    /**
     * Check if the waves are followed at a place: it is so far around the surfer, on both sides of the view.
     * 
     * @param x The place alongshore, in meters.
     * @param margin The way on each side of the place that must be too, in meters.
     * @return <code>true</code> if so, <code>false</code> where there is no wave.
     */
    public boolean isFollowed(double x, double margin)
    {
        return x - margin >= places[from] && x + margin <= places[end - 1];
    }

    /**
     * Follow the waves around a surfer: when it goes to another bank, those of the banks it comes to are found, those
     * of the banks it leaves are forgotten, and nothing changes for the others.
     * 
     * @param x The place of the surfer alongshore, in meters.
     */
    public void watch(double x)
    {
        final double left = unit * Tuning.BEACH_UNIT_WIDTH - CoastTuning.WAVE_SLIDE;
        final double right = (unit + 1) * Tuning.BEACH_UNIT_WIDTH + CoastTuning.WAVE_SLIDE;
        if (around > 0 && (x < left || x > right))
        {
            aim(getUnit(x));
            if (beach != null)
            {
                slide();
            }
        }
    }

    /**
     * Find the waves of the columns followed from now on.
     */
    private void slide()
    {
        for (int column = from; column < end; column++)
        {
            if (profiles[column] == null)
            {
                profiles[column] = beach.profile(places[column]);
                travel(column);
            }
        }
        findLead();
        if (!flat)
        {
            // some have left the banks followed before, and are still on their way in the others
            final List<Breaker> known = new ArrayList<>(breakers);
            final double first = played - getLongest();
            breakers.clear();
            take(Math.min(first, taken), taken, known);
        }
        changes++;
    }

    /**
     * Take the waves between two times.
     * 
     * @param first The first time, in seconds as played.
     * @param last The last one, excluded, in seconds as played.
     * @param known The waves already on their way, that stay the same.
     */
    private void take(double first, double last, List<Breaker> known)
    {
        int rank = sets.count(first);
        for (final Wave wave : sets.between(first, last))
        {
            final int number = rank;
            final Breaker breaker = known.stream()
                                         .filter(other -> other.getRank() == number)
                                         .findFirst()
                                         .orElseGet(() -> new Breaker(wave, number, places.length));
            breaker.clear();
            settle(breaker);
            breakers.add(breaker);
            rank++;
        }
    }

    /**
     * Find how long before and after the middle a wave crosses the outer line, in the columns followed.
     */
    private void findLead()
    {
        lead = 0.0;
        lag = 0.0;
        for (int column = from; column < end; column++)
        {
            lead = Math.max(lead, -delays[column]);
            lag = Math.max(lag, delays[column]);
        }
    }

    /**
     * Find the times to the places of a column.
     * 
     * @param column The column.
     */
    private void travel(int column)
    {
        profiles[column].travels(level, times[column]);
        edges[column] = getTime(column, profiles[column].fromLand(-level));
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
        final Swell swell = conditions.primary();
        // the crest keeps along the shore the speed it has in deep water
        final double speed = WaveMath.wavelength(swell.period()) / swell.period();
        final double slowness = -StrictMath.sin(Math.toRadians(swell.direction())) / speed;
        final double middle = Math.min((places[0] + places[places.length - 1]) / 2.0, SeaTuning.SEA_MIDDLE);
        for (int column = 0; column < delays.length; column++)
        {
            delays[column] = (places[column] - middle) * slowness;
        }
        for (int column = from; column < end; column++)
        {
            profiles[column] = beach.profile(places[column]);
        }
        findLead();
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
        for (int column = from; column < end; column++)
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
        for (int column = from; column < end; column++)
        {
            travel(column);
        }
        breakers.forEach(this::settle);
        changes++;
    }

    /**
     * Get how many times where the waves break was found again: what was worked out from it before is to do again.
     * 
     * @return The number of times.
     */
    public int getChanges()
    {
        return changes;
    }

    /**
     * Find where a wave breaks.
     * 
     * @param breaker The wave.
     */
    private void settle(Breaker breaker)
    {
        final double depth = WaveMath.breakingDepth(breaker.getWave().height()) * depthFactor;
        for (int column = from; column < end; column++)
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
        breaker.findSides(breaks, ends, columnSize, from, end);
    }

    /**
     * Get the place a wave breaks at in a column by the depth alone, the same as
     * {@link Beach#breakLine(double, double, double)}.
     * 
     * @param column The column, one followed.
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
        final double stop;
        if (profile.crest() + level < Tuning.VIEW_BAR_WATER)
        {
            stop = profile.fromOcean(Tuning.VIEW_BAR_WATER - level);
        }
        else
        {
            stop = profile.foamEnd(depth - level, -level);
        }
        return Math.min(place, stop);
    }

    /**
     * Go on to a time.
     * 
     * @param time The time since the start of the session as played, in seconds, never before the last one.
     */
    public void advance(double time)
    {
        played = time;
        final double to = played + lead + SeaTuning.SEA_AHEAD;
        if (to > taken && !flat)
        {
            take(taken, to, List.of());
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
        for (int column = from; column < end && over; column++)
        {
            final double last = Math.max(breaker.getEndAt(column) + foam,
                                        breaker.getEdgeAt(column) + Tuning.VIEW_SWASH_SECONDS);
            over = getSince(breaker, column) > last;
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
     * Get the waves that are still beyond the outer line in a column at least, for who looks far out. The rules only
     * know those of {@link #getBreakers()}.
     * 
     * @param seconds The longest time before they cross it, in seconds.
     * @return The waves, the closest to the land first.
     */
    public List<Wave> getOutside(double seconds)
    {
        return flat || sets == null ? List.of() : sets.between(played - lag, played + lead + seconds);
    }

    /**
     * Get the speed of the waves beyond the outer line, the one they cross it with.
     * 
     * @return The speed, in meters per second.
     */
    public double getOuterSpeed()
    {
        return WaveMath.shallowSpeed(Tuning.BEACH_OUTER_SLOPE * Tuning.BEACH_OUTER_LINE + level);
    }

    /**
     * Get the rank of a wave of the session.
     * 
     * @param wave The wave.
     * @return The rank, the one of its {@link Breaker}.
     */
    public int getRank(Wave wave)
    {
        return sets.count(wave.played());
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
     * @return The number of columns, followed or not.
     */
    public int getColumns()
    {
        return places.length;
    }

    /**
     * Get the first column followed.
     * 
     * @return The column.
     */
    public int getFrom()
    {
        return from;
    }

    /**
     * Get the end of the columns followed.
     * 
     * @return The column after the last one.
     */
    public int getEnd()
    {
        return end;
    }

    /**
     * Get the times of a column.
     * 
     * @param column The column.
     * @return The times, those of the closest column followed where there are none.
     */
    private double[] getTimes(int column)
    {
        return times[Curve.clamp(column, from, end - 1)];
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
        return getSince(breaker.getWave(), column);
    }

    /**
     * Get the time since a wave crossed the outer line in a column.
     * 
     * @param wave The wave.
     * @param column The column.
     * @return The time, in seconds, negative when it has not yet.
     */
    public double getSince(Wave wave, int column)
    {
        return played - wave.played() - delays[column];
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
        final double[] line = getTimes(column);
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
        final double[] line = getTimes(column);
        final double index = Curve.clamp((Tuning.BEACH_OUTER_LINE - place) / Profile.TRAVEL_STEP,
                                         0.0,
                                         line.length - 1.0);
        final int low = Math.min((int) index, line.length - 2);
        return Values.lerp(line[low], line[low + 1], index - low);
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
