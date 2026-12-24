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
package com.b3dgs.swellwindow.paddle;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;

import com.b3dgs.swellwindow.lineup.Lineup;
import com.b3dgs.swellwindow.lineup.LineupReading;
import com.b3dgs.swellwindow.lineup.RidePeel;
import com.b3dgs.swellwindow.ride.RideWave;
import com.b3dgs.swellwindow.sea.Breaker;
import com.b3dgs.swellwindow.waves.PaddleWave;
import com.b3dgs.swellwindow.waves.WaveField;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * The broken waves of a {@link WaveField}, for the surfer that passes them: those the field shows, once
 * {@link RidePeel} makes them peel. {@link PaddleSession} finds the same ones without the peel.
 */
public final class RideFoam implements PaddleWaves
{
    /** The waves. */
    private final WaveField field;
    /** The local wind. */
    private final Wind wind;
    /** The reading of each wave of the field, asked many times a step. */
    private final Map<Breaker, RideWave> readings = new IdentityHashMap<>();

    /**
     * Create the broken waves of a field.
     * 
     * @param field The waves.
     * @param wind The local wind.
     */
    public RideFoam(WaveField field, Wind wind)
    {
        super();
        this.field = field;
        this.wind = wind;
    }

    /**
     * Forget the waves that left the field.
     */
    private void clean()
    {
        if (readings.size() > field.getBreakers().size())
        {
            readings.keySet().retainAll(field.getBreakers());
        }
    }

    /**
     * Get the reading of a wave.
     * 
     * @param breaker The wave, one of the field.
     * @return The reading, the same as long as the wave is in the field.
     */
    RideWave read(Breaker breaker)
    {
        RideWave wave = readings.get(breaker);
        if (wave == null)
        {
            wave = new RideWave(field, breaker, wind);
            readings.put(breaker, wave);
        }
        return wave;
    }

    /**
     * Get a wave as it will come broken to a place.
     * 
     * @param wave The wave.
     * @param x The place alongshore, in meters.
     * @param y The distance from the shoreline, in meters.
     * @param played The time, in seconds as played.
     * @return The broken wave, empty if it is not broken there or already passed.
     */
    private static Optional<PaddleWave> getComing(RideWave wave, double x, double y, double played)
    {
        return wave.getBroken(x, y).filter(foam -> foam.arrival() > played);
    }

    @Override
    public Optional<PaddleWave> next(double x, double y, double played)
    {
        clean();
        for (final Breaker breaker : field.getBreakers())
        {
            final Optional<PaddleWave> foam = getComing(read(breaker), x, y, played);
            if (foam.isPresent())
            {
                return foam;
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<FoamReading> foam(double x, double y, double played)
    {
        clean();
        for (final Breaker breaker : field.getBreakers())
        {
            final RideWave wave = read(breaker);
            final Optional<PaddleWave> foam = getComing(wave, x, y, played);
            if (foam.isPresent())
            {
                final double seconds = foam.get().arrival() - played;
                return Optional.of(new FoamReading(wave, foam.get(), seconds, wave.getFoamSeconds(x, y)));
            }
        }
        return Optional.empty();
    }

    @Override
    public Optional<LineupReading> lineup(double x, double y)
    {
        return Lineup.next(field, wind, x, y);
    }
}
