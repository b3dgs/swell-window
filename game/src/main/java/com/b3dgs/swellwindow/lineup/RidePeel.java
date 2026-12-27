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
package com.b3dgs.swellwindow.lineup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

import com.b3dgs.swellwindow.beach.Beach;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.sea.WaveMath;
import com.b3dgs.swellwindow.waves.WaveField;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * Makes the waves of a {@link WaveField} peel (REQ-08): the break runs from the peak of each shoal along the crest at
 * the peel speed of the bank, and not faster. The field alone breaks a wave in each column as soon as its water is
 * shallow enough, which the bent crest finds almost at once all along a bank: no wave would open. Held up by its peel,
 * a wave goes on unbroken in shallower water, down to {@link RideTuning#RIDE_PEEL_DEPTH} of its breaking depth, and
 * always leaves {@link RideTuning#RIDE_PEEL_FOAM_SECONDS} of foam before the place where the foam ends. A straight bank
 * still closes out, since its peel is faster than any surfer.
 * 
 * <p>
 * The times are written in the {@link Breaker} of the field, so that what is drawn, heard and ridden is the same. The
 * field writes them again when the tide or the wind changes, or the surfer goes to other banks:
 * {@link #follow(WaveField, Wind)} is called after each of its steps, and does nothing for a wave already done.
 * </p>
 */
public final class RidePeel
{
    /** The waves done. */
    private final Set<Breaker> done = Collections.newSetFromMap(new IdentityHashMap<>());
    /** The changes of the field they were done after. */
    private int changes = -1;
    /** The place of the break in each column of the wave being done, in meters. */
    private double[] breaks = new double[0];
    /** The place of the end of the foam in each column of the wave being done, in meters. */
    private double[] ends = new double[0];

    /**
     * Create without any wave done.
     */
    public RidePeel()
    {
        super();
    }

    /**
     * Make the waves peel that do not yet.
     * 
     * @param field The waves, at the present step.
     * @param wind The local wind.
     */
    public void follow(WaveField field, Wind wind)
    {
        if (changes != field.getChanges())
        {
            changes = field.getChanges();
            done.clear();
        }
        done.retainAll(field.getBreakers());
        for (final Breaker breaker : field.getBreakers())
        {
            if (done.add(breaker))
            {
                open(field, breaker, wind);
            }
        }
    }

    /**
     * Make a wave peel. Done twice, it changes nothing more.
     * 
     * @param field The waves.
     * @param breaker The wave.
     * @param wind The local wind.
     */
    private void open(WaveField field, Breaker breaker, Wind wind)
    {
        final Beach beach = field.getBeach();
        final List<LineupPeak> peaks = new ArrayList<>();
        for (int unit = 0; unit < beach.getBanks().size(); unit++)
        {
            // a straight bar has none, or its waves would close out over the banks next to it too
            if (beach.hasPeak(unit) && field.isFollowed(beach.shoal(unit), 0.0))
            {
                peaks.add(LineupPeak.of(field, breaker, unit, wind));
            }
        }
        final double depth = RideTuning.RIDE_PEEL_DEPTH
                             * WaveMath.breakingDepth(breaker.getWave().height())
                             * field.getDepthFactor();
        if (breaks.length != field.getColumns())
        {
            breaks = new double[field.getColumns()];
            ends = new double[field.getColumns()];
        }
        for (int column = field.getFrom(); column < field.getEnd(); column++)
        {
            final double x = field.getX(column);
            final double since = field.getSince(breaker, column);
            final double endAt = breaker.getEndAt(column);
            double breakAt = breaker.getBreakAt(column);
            final double peel = Math.min(getPeel(peaks, x) + since, endAt - RideTuning.RIDE_PEEL_FOAM_SECONDS);
            if (peel > breakAt)
            {
                final double shallow = field.getTime(column, field.getBreakLine(column, depth));
                final double held = Math.min(peel, shallow);
                breakAt = Math.max(breakAt, held);
                breaker.set(column, breakAt, endAt, breaker.getEdgeAt(column));
            }
            breaks[column] = field.getPlace(column, breakAt);
            ends[column] = field.getPlace(column, endAt);
        }
        breaker.findSides(breaks, ends, field.getX(1) - field.getX(0), field.getFrom(), field.getEnd());
    }

    /**
     * Get the time left before the peel of the first peak comes to a place.
     * 
     * @param peaks The peaks.
     * @param x The place alongshore, in meters.
     * @return The time, in seconds, negative once it came.
     */
    private static double getPeel(List<LineupPeak> peaks, double x)
    {
        double first = Double.POSITIVE_INFINITY;
        for (final LineupPeak peak : peaks)
        {
            first = Math.min(first, peak.seconds() + peak.getPeelSeconds(x));
        }
        return first;
    }
}
