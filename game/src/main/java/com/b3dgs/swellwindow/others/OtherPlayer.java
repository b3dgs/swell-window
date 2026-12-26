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
package com.b3dgs.swellwindow.others;

import java.util.Optional;

import com.b3dgs.swellwindow.beach.PeelSide;
import com.b3dgs.swellwindow.ride.Ride;
import com.b3dgs.swellwindow.ride.RideKind;
import com.b3dgs.swellwindow.surfer.SlotWaves;
import com.b3dgs.swellwindow.surfer.Surfer;
import com.b3dgs.swellwindow.surfer.SurferRides;
import com.b3dgs.swellwindow.surfer.TakeOff;

/**
 * The player as the other surfers see it.
 * 
 * @param x Its place alongshore, in meters.
 * @param y Its distance from the shoreline, in meters.
 * @param waiting <code>true</code> if it waits for a wave beyond the break.
 * @param paddling The wave it paddles for before it breaks, <code>null</code> for none.
 * @param take The unbroken wave it rides, <code>null</code> for none: nobody has a right to a foam.
 */
record OtherPlayer(double x, double y, boolean waiting, TakeOff paddling, OtherTake take)
{
    /**
     * Look at the player.
     * 
     * @param waves The waves.
     * @param surfer The player.
     * @return What is seen of it.
     */
    static OtherPlayer of(SlotWaves waves, Surfer surfer)
    {
        final SurferRides rides = surfer.getRides();
        final double x = surfer.getX();
        final double y = surfer.getY();
        final boolean waits = surfer.getState().isAfloat() && surfer.getGear().hasBoard() && waves.isOutside(x, y);
        return new OtherPlayer(x,
                               y,
                               waits,
                               rides.getTakeOff().filter(takeOff -> !takeOff.isFoam()).orElse(null),
                               rides.getRide()
                                    .filter(ride -> ride.getKind() == RideKind.FACE)
                                    .map(OtherPlayer::getTake)
                                    .orElse(null));
    }

    /**
     * Get the wave the player rides.
     * 
     * @param ride The ride.
     * @return The wave.
     */
    private static OtherTake getTake(Ride ride)
    {
        return new OtherTake(ride.getWave(),
                             ride.getSide() == PeelSide.LEFT ? 1.0 : -1.0,
                             ride.getStartX(),
                             ride.getX(),
                             ride.getTime());
    }

    /**
     * Get the wave the player goes for or is on, on a side of it.
     * 
     * @param way The side: 1 to the positive x, -1 to the negative one.
     * @return The wave: one it paddles for is on both sides, as nobody knows where it will go.
     */
    Optional<OtherTake> getTake(double way)
    {
        final Optional<OtherTake> asked = Optional.ofNullable(paddling)
                                                  .map(takeOff -> new OtherTake(takeOff.getWave(), way, x, x, 0.0));
        return asked.or(() -> Optional.ofNullable(take));
    }
}
