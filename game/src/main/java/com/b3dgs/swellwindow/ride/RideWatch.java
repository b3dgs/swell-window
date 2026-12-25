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

import java.util.Optional;

/**
 * Watches what ends a ride (REQ-15): the foam, a section that closes, a flat shoulder, deep water or the shore, and the
 * surfer that leaves.
 */
final class RideWatch
{
    /** The move from which the surfer goes over the lip. */
    private static final double OVER = 0.5;

    /** The glide on a swell, that a ride of another kind leaves as it is. */
    private final RideSwell swell;
    /** The time in the foam, in seconds. */
    private double foamTime;
    /** The time on a face too flat, or too slow, in seconds. */
    private double flatTime;
    /** The time out of the foam of a ride in it, in seconds. */
    private double lostTime;
    /** If the move up was let go at the lip: the next one is over it, not the one that climbed to it. */
    private boolean atLip;
    /** The time a move over the lip is held, in seconds. */
    private double leaveTime;

    /**
     * Create at the start of a ride.
     * 
     * @param quality The quality of the take-off, from 0 to 1.
     */
    RideWatch(double quality)
    {
        super();
        swell = new RideSwell(quality);
    }

    /**
     * Find if the ride ends in a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param wave The wave.
     * @param line The line of the surfer.
     * @param manoeuvre The manoeuvre that is on.
     * @param up The move asked on the face, from -1 down to 1 up.
     * @return The end, <code>null</code> if it goes on.
     */
    RideEnd find(double stepSeconds, RideWave wave, RideLine line, Optional<Manoeuvre> manoeuvre, double up)
    {
        final double breakIn = wave.getBreakIn(line.getX());
        final boolean over = manoeuvre.filter(Manoeuvre::isOverFoam).isPresent();
        foamTime = last(breakIn <= 0.0 && !over, foamTime, stepSeconds);
        flatTime = last(breakIn > 0.0 && isLeftBehind(wave, line), flatTime, stepSeconds);
        leaveTime = last(isGoingOver(line, up) && breakIn >= RideTuning.RIDE_LEAVE_SHOULDER, leaveTime, stepSeconds);

        RideEnd found = null;
        if (foamTime >= RideTuning.RIDE_FOAM_SECONDS)
        {
            found = wave.isBroken(line.getX(RideTuning.RIDE_CLOSE_WIDTH)) ? RideEnd.CLOSED : RideEnd.CAUGHT;
        }
        else if (isFaded(wave, line))
        {
            found = RideEnd.FADED;
        }
        else if (flatTime >= RideTuning.RIDE_FLAT_SECONDS)
        {
            found = RideEnd.BEHIND;
        }
        else if (leaveTime >= RideTuning.RIDE_LEAVE_SECONDS)
        {
            found = RideEnd.LEFT;
        }
        return found;
    }

    /**
     * Find if a ride in the foam ends in a step: at the shore, or where the foam does.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param wave The wave.
     * @param line The line of the surfer.
     * @return The end, <code>null</code> if it goes on.
     */
    RideEnd findInFoam(double stepSeconds, RideWave wave, RideLine line)
    {
        final double x = line.getX();
        lostTime = last(!wave.isFoam(x), lostTime, stepSeconds);
        RideEnd found = null;
        if (wave.getDepth(x, wave.getFront(x) - RideTuning.FOAM_AHEAD) < RideTuning.RIDE_WATER_MIN)
        {
            found = RideEnd.SHORE;
        }
        else if (lostTime >= RideTuning.FOAM_LOST_SECONDS)
        {
            found = RideEnd.FADED;
        }
        return found;
    }

    /**
     * Find if a ride on a swell ends in a step: too weak, too slow, or about to break.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param wave The wave.
     * @param rider The surfer.
     * @param line The line of the surfer.
     * @return How it ends, <code>null</code> if it goes on.
     */
    RideEnd findOnSwell(double stepSeconds, RideWave wave, Rider rider, RideLine line)
    {
        return swell.update(stepSeconds, wave, rider, line.getX(), line.getSidePart());
    }

    /**
     * Get the push of a swell.
     * 
     * @return The push, from 0 where it leaves the board behind to 1.
     */
    double getPush()
    {
        return swell.getPush();
    }

    /**
     * Check if the surfer goes over the lip: by a move up asked once it is there, not by the one that climbed to it.
     * 
     * @param line The line of the surfer.
     * @param up The move asked on the face, from -1 down to 1 up.
     * @return <code>true</code> if so.
     */
    private boolean isGoingOver(RideLine line, double up)
    {
        final boolean over = up >= OVER;
        atLip = line.getHeight() >= 1.0 && (atLip || !over);
        return atLip && over;
    }

    /**
     * Get how long something lasts.
     * 
     * @param present <code>true</code> if it is there in this step.
     * @param before How long it lasted before the step, in seconds.
     * @param stepSeconds The duration of the step, in seconds.
     * @return The time, in seconds, 0 if it is not there.
     */
    private static double last(boolean present, double before, double stepSeconds)
    {
        return present ? before + stepSeconds : 0.0;
    }

    /**
     * Check if the wave goes on without the surfer.
     * 
     * @param wave The wave.
     * @param line The line of the surfer.
     * @return <code>true</code> if too slow, or on a shoulder too flat.
     */
    private static boolean isLeftBehind(RideWave wave, RideLine line)
    {
        return line.getSpeed() < RideTuning.RIDE_SLOW
               || wave.getFace(line.getX()).steepness() < line.getFlat();
    }

    /**
     * Check if the wave has nothing left to ride.
     * 
     * @param wave The wave.
     * @param line The line of the surfer.
     * @return <code>true</code> if it found deep water again, or the shore.
     */
    private static boolean isFaded(RideWave wave, RideLine line)
    {
        final double front = wave.getFront(line.getX());
        return wave.getSteepness(line.getX(), front) < RideTuning.RIDE_FADED
               || wave.getDepth(line.getX(), front) < RideTuning.RIDE_WATER_MIN;
    }
}
