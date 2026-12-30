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
package com.b3dgs.swellwindow.ride;

import java.util.List;

import com.b3dgs.lionengine.Values;
import com.b3dgs.swellwindow.common.Curve;

/**
 * The line of a manoeuvre on a wave: the places of the manoeuvre, joined without any jump of the speed. It starts at
 * the place and with the climb of the surfer, and each way between two places takes the time the board needs for it, so
 * a long way or a long board makes the manoeuvre longer, never quicker.
 */
final class ManoeuvreLine
{
    /** The fastest speed of a way that starts and ends at rest, over its mean one. */
    private static final double PEAK = 1.5;
    /** The most places of a line, with its start. */
    private static final int PLACES = 1 + RideTuning.MANOEUVRE_PARTS.stream().mapToInt(List::size).max().orElseThrow();

    /** The number of places, 0 before the first manoeuvre. */
    private int count;
    /** The time at each place, in seconds. */
    private final double[] times = new double[PLACES];
    /** The part of the manoeuvre done at each place, from 0 to 1. */
    private final double[] parts = new double[PLACES];
    /** The height at each place. */
    private final double[] heights = new double[PLACES];
    /** The climb at each place, in faces per second. */
    private final double[] climbs = new double[PLACES];
    /** The part of the speed along the wave at each place. */
    private final double[] headings = new double[PLACES];
    /** Its change at each place, per second. */
    private final double[] turns = new double[PLACES];

    /**
     * Create without any manoeuvre.
     */
    ManoeuvreLine()
    {
        super();
    }

    /**
     * Take the line of a manoeuvre.
     * 
     * @param manoeuvre The manoeuvre.
     * @param from Where and how the surfer starts it.
     * @param face How wide it is on the face, 1 for a shortboard: how far it goes from the straight way to its end.
     * @param along How wide it is along the wave, from 0 for a line straight with the peel, 1 for a shortboard.
     * @param quick How quick the board is, 1 for a shortboard.
     */
    void start(Manoeuvre manoeuvre, Start from, double face, double along, double quick)
    {
        final List<Double> places = manoeuvre.getParts();
        final double last = manoeuvre.getHeights().get(places.size() - 1).doubleValue();
        count = places.size() + 1;
        times[0] = 0.0;
        parts[0] = 0.0;
        heights[0] = from.height;
        headings[0] = from.heading;
        for (int i = 1; i < count; i++)
        {
            final double part = places.get(i - 1).doubleValue();
            final double straight = Values.lerp(from.heading,
                                                1.0,
                                                Curve.smooth(part / RideTuning.MANOEUVRE_DRIVE_PART));
            parts[i] = part;
            heights[i] = Values.lerp(Values.lerp(from.height, last, part),
                                     manoeuvre.getHeights().get(i - 1).doubleValue(),
                                     face);
            headings[i] = Curve.clamp(Values.lerp(straight, manoeuvre.getHeadings().get(i - 1).doubleValue(), along),
                                      -1.0,
                                      1.0);
            final double least = (part - parts[i - 1]) * manoeuvre.getSeconds();
            final double up = Math.abs(heights[i] - heights[i - 1]) / (manoeuvre.getClimb() * quick);
            final double turn = Math.abs(headings[i] - headings[i - 1]) / (RideTuning.MANOEUVRE_TURN * quick);
            times[i] = times[i - 1] + Math.max(least, PEAK * Math.max(up, turn));
        }
        join(heights, climbs, from.climb);
        join(headings, turns, 0.0);
    }

    /**
     * Find the speeds at the places that join them without any jump nor going past them: at rest where the way changes
     * side and at the end.
     * 
     * @param values The values at the places.
     * @param speeds The speeds to fill.
     * @param first The speed at the start.
     */
    private void join(double[] values, double[] speeds, double first)
    {
        speeds[0] = first;
        speeds[count - 1] = 0.0;
        for (int i = 1; i < count - 1; i++)
        {
            final double before = (values[i] - values[i - 1]) / (times[i] - times[i - 1]);
            final double after = (values[i + 1] - values[i]) / (times[i + 1] - times[i]);
            speeds[i] = before * after > 0.0 ? 2.0 * before * after / (before + after) : 0.0;
        }
    }

    /**
     * Get the place reached last.
     * 
     * @param time The time since the start, in seconds.
     * @return Its rank, but never the last one.
     */
    private int find(double time)
    {
        int place = 0;
        while (place < count - 2 && time >= times[place + 1])
        {
            place++;
        }
        return place;
    }

    /**
     * Read a value on the line.
     * 
     * @param values The values at the places.
     * @param speeds The speeds at the places.
     * @param time The time since the start, in seconds.
     * @return The value.
     */
    private double read(double[] values, double[] speeds, double time)
    {
        final int i = find(time);
        final double seconds = times[i + 1] - times[i];
        final double part = Curve.clamp((time - times[i]) / seconds, 0.0, 1.0);
        final double left = 1.0 - part;
        return Values.lerp(values[i], values[i + 1], Curve.smooth(part))
               + seconds * part * left * (left * speeds[i] - part * speeds[i + 1]);
    }

    /**
     * Get the time the manoeuvre lasts.
     * 
     * @return The time, in seconds.
     */
    double getSeconds()
    {
        return times[count - 1];
    }

    /**
     * Get the part of the manoeuvre done, that goes by its places whatever the time to each.
     * 
     * @param time The time since the start, in seconds.
     * @return The part, from 0 to 1.
     */
    double getPart(double time)
    {
        final int i = find(time);
        return Math.min(1.0,
                        Values.lerp(parts[i], parts[i + 1], (time - times[i]) / (times[i + 1] - times[i])));
    }

    /**
     * Get the height on the face.
     * 
     * @param time The time since the start, in seconds.
     * @return The height: 0 at the bottom, under it on the flat water, 1 at the lip, over it in the air.
     */
    double getHeight(double time)
    {
        return read(heights, climbs, time);
    }

    /**
     * Get the part of the speed that goes along the wave.
     * 
     * @param time The time since the start, in seconds.
     * @return The part, negative back toward the foam.
     */
    double getHeading(double time)
    {
        return read(headings, turns, time);
    }

    /**
     * How a surfer starts a manoeuvre.
     * 
     * @param height The height on the face, from 0 to 1.
     * @param climb The change of the height, in faces per second.
     * @param heading The part of the speed that goes along the wave.
     */
    record Start(double height, double climb, double heading)
    {
        // Values only.
    }
}
