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

import java.util.Optional;

import com.b3dgs.swellwindow.lineup.Lineup;
import com.b3dgs.swellwindow.lineup.LineupReading;
import com.b3dgs.swellwindow.lineup.RidePeel;
import com.b3dgs.swellwindow.ride.RideWave;
import com.b3dgs.swellwindow.waves.PaddleWave;
import com.b3dgs.swellwindow.waves.WaveField;
import com.b3dgs.swellwindow.weather.Wind;

/**
 * The broken waves of a {@link WaveField}, for the surfer that passes them: those the field shows, once
 * {@link RidePeel} makes them peel. {@link PaddleSession} finds the same ones without the peel.
 * 
 * @param field The waves.
 * @param wind The local wind.
 */
public record RideFoam(WaveField field, Wind wind) implements PaddleWaves
{
    @Override
    public Optional<PaddleWave> next(double x, double y, double played)
    {
        return field.getBreakers()
                    .stream()
                    .map(breaker -> new RideWave(field, breaker, wind).getBroken(x, y))
                    .flatMap(Optional::stream)
                    .filter(wave -> wave.arrival() > played)
                    .findFirst();
    }

    @Override
    public Optional<FoamReading> foam(double x, double y, double played)
    {
        return field.getBreakers()
                    .stream()
                    .map(breaker -> new RideWave(field, breaker, wind))
                    .flatMap(wave -> wave.getBroken(x, y)
                                         .filter(foam -> foam.arrival() > played)
                                         .map(foam -> new FoamReading(wave,
                                                                      foam,
                                                                      foam.arrival() - played,
                                                                      wave.getFoamSeconds(x, y)))
                                         .stream())
                    .findFirst();
    }

    @Override
    public Optional<LineupReading> lineup(double x, double y)
    {
        return Lineup.next(field, wind, x, y);
    }
}
