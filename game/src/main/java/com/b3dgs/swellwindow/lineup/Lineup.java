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

import java.util.Optional;
import java.util.function.Predicate;

import com.b3dgs.swellwindow.common.Check;
import com.b3dgs.swellwindow.ride.RideTuning;
import com.b3dgs.swellwindow.ride.RideWave;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.waves.WaveField;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * The lineup (REQ-14): the waves that come, their peaks, and where a surfer is for them.
 */
public final class Lineup
{
    /**
     * Read a wave for a surfer.
     * 
     * @param field The waves, that peel as {@link RidePeel} makes them.
     * @param breaker The wave.
     * @param wind The local wind.
     * @param x The place of the surfer alongshore, in meters.
     * @param y The distance of the surfer from the shoreline, in meters.
     * @return The reading.
     * @throws IllegalArgumentException If the place is not finite.
     */
    public static LineupReading read(WaveField field, Breaker breaker, Wind wind, double x, double y)
    {
        final RideWave wave = new RideWave(field, breaker, wind);
        final LineupPeak peak = LineupPeak.of(field, breaker, field.getBeach().unit(x), wind);
        final double place = peak.getPlace(x);
        return new LineupReading(wave,
                                 peak,
                                 x - peak.x(),
                                 Check.finite(y, "y") - wave.getBreakPlace(x, 0.0),
                                 wave.getArrival(x, y),
                                 place - x,
                                 wave.getBreakPlace(place, RideTuning.LINEUP_EARLY) + RideTuning.LINEUP_RUN - y);
    }

    /**
     * Read the next wave that comes to a surfer without foam.
     * 
     * @param field The waves, that peel as {@link RidePeel} makes them.
     * @param wind The local wind.
     * @param x The place of the surfer alongshore, in meters.
     * @param y The distance of the surfer from the shoreline, in meters.
     * @return The reading, empty if no wave comes within {@link RideTuning#LINEUP_SECONDS}.
     * @throws IllegalArgumentException If the place is not finite.
     */
    public static Optional<LineupReading> next(WaveField field, Wind wind, double x, double y)
    {
        return next(field, wind, x, y, 0.0);
    }

    /**
     * Read the next wave that comes to a surfer without foam and is large enough.
     * 
     * @param field The waves, that peel as {@link RidePeel} makes them.
     * @param wind The local wind.
     * @param x The place of the surfer alongshore, in meters.
     * @param y The distance of the surfer from the shoreline, in meters.
     * @param height The lowest height, in meters.
     * @return The reading, empty if no such wave comes within {@link RideTuning#LINEUP_SECONDS}.
     * @throws IllegalArgumentException If the place is not finite.
     */
    public static Optional<LineupReading> next(WaveField field, Wind wind, double x, double y, double height)
    {
        return next(field, wind, x, y, height, reading -> true);
    }

    /**
     * Read the next wave that comes to a surfer without foam, is large enough and opens: a surfer can hold its peel.
     * 
     * @param field The waves, that peel as {@link RidePeel} makes them.
     * @param wind The local wind.
     * @param x The place of the surfer alongshore, in meters.
     * @param y The distance of the surfer from the shoreline, in meters.
     * @param height The lowest height, in meters.
     * @return The reading, empty if no such wave comes within {@link RideTuning#LINEUP_SECONDS}.
     * @throws IllegalArgumentException If the place is not finite.
     */
    public static Optional<LineupReading> nextOpen(WaveField field, Wind wind, double x, double y, double height)
    {
        return next(field, wind, x, y, height, reading -> reading.peak().open());
    }

    /**
     * Read the next wave worth it from a place: one that opens if any comes, even a little smaller, as a surfer lets
     * those that close out go.
     * 
     * @param field The waves, that {@link RidePeel} makes peel.
     * @param wind The wind.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @param height The breaking height of the slot, in meters.
     * @return The reading, empty without a wave.
     */
    public static Optional<LineupReading> look(WaveField field, Wind wind, double x, double y, double height)
    {
        return next(field, wind, x, y, RideTuning.LINEUP_WORTH * height)
                 .map(next -> next.peak().open() ? next
                                                 : nextOpen(field, wind, x, y, RideTuning.LINEUP_WORTH_OPEN * height)
                                                     .orElse(next));
    }

    /**
     * Read the next wave that comes to a surfer without foam, is large enough and is wanted.
     * 
     * @param field The waves, that peel as {@link RidePeel} makes them.
     * @param wind The local wind.
     * @param x The place of the surfer alongshore, in meters.
     * @param y The distance of the surfer from the shoreline, in meters.
     * @param height The lowest height, in meters.
     * @param wanted What the wave has to be.
     * @return The reading, empty if no such wave comes within {@link RideTuning#LINEUP_SECONDS}.
     */
    private static Optional<LineupReading> next(WaveField field,
                                                Wind wind,
                                                double x,
                                                double y,
                                                double height,
                                                Predicate<LineupReading> wanted)
    {
        Optional<LineupReading> next = Optional.empty();
        // the closest to the land first
        for (final Breaker breaker : field.getBreakers())
        {
            if (next.isEmpty() && breaker.getWave().height() >= height)
            {
                final double seconds = new RideWave(field, breaker, wind).getArrival(x, y);
                if (seconds > 0.0 && seconds <= RideTuning.LINEUP_SECONDS)
                {
                    next = Optional.of(read(field, breaker, wind, x, y))
                                   .filter(LineupReading::isOutside)
                                   .filter(wanted);
                }
            }
        }
        return next;
    }

    /**
     * Private constructor.
     */
    private Lineup()
    {
        throw new UnsupportedOperationException();
    }
}
