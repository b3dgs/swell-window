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

import com.b3dgs.swellwindow.common.Curve;
import com.b3dgs.swellwindow.sea.WaveMath;

/**
 * The line of a surfer in the frame of its wave: the place along the crest, the height on the face, the speed, and the
 * part of the speed that goes along the crest, with the peel, or back toward the foam in a cutback only. The wave gives
 * its speed to the surfer, the most in the pocket and from the middle of the face up; going down the face gives some
 * more, going up takes it back.
 */
final class RideLine
{
    /** The lowest speed the fall down the face is counted with, in meters per second. */
    private static final double SPEED_LOWEST = 3.0;

    /** The wave. */
    private final RideWave wave;
    /** The surfer. */
    private final Rider rider;
    /** The way of the peel: 1 toward the positive {@code x}, -1 toward the negative one. */
    private final double way;
    /** The place alongshore, in meters. */
    private double x;
    /** The height on the face, from 0 at the bottom to 1 at the lip. */
    private double height;
    /** The speed, in meters per second. */
    private double speed;
    /** The part of the speed that goes along the crest, positive with the peel. */
    private double heading = RideTuning.RIDE_TRIM;
    /** The change of the height in the last step, per second. */
    private double climb;
    /** The height at the start of the manoeuvre. */
    private double startHeight;
    /** The speed at the start of the manoeuvre, in meters per second. */
    private double startSpeed;

    /**
     * Start the line of a take-off.
     * 
     * @param wave The wave.
     * @param rider The surfer.
     * @param x The place alongshore, in meters.
     * @param way The way of the peel, 1 or -1.
     * @param quality The quality of the take-off, from 0 to 1.
     */
    RideLine(RideWave wave, Rider rider, double x, double way, double quality)
    {
        this.wave = wave;
        this.rider = rider;
        this.x = x;
        this.way = way;
        height = Curve.mix(RideTuning.RIDE_START_LOW, RideTuning.RIDE_START_HIGH, quality);
        speed = getHeldSpeed() * Curve.mix(RideTuning.RIDE_START_POOR, RideTuning.RIDE_START_BEST, quality);
    }

    /**
     * Steer for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param along The move asked along the crest, from -1 back toward the foam, which slows the surfer down to a
     *            stall and never takes it backward, to 1 with the peel.
     * @param up The move asked on the face, from -1 down to 1 up.
     */
    void steer(double stepSeconds, double along, double up)
    {
        final double full = along < 0.0 ? RideTuning.RIDE_STALL : 1.0;
        turn(stepSeconds, Curve.mix(RideTuning.RIDE_TRIM, full, Math.abs(along)));

        final double before = height;
        height = Curve.clamp(height
                             + RideTuning.RIDE_CLIMB * rider.getTurn() * up * stepSeconds
                             - rider.getSlip() * stepSeconds,
                             0.0,
                             1.0);
        climb = (height - before) / stepSeconds;
        final double fall = WaveMath.GRAVITY * wave.getHeight() * (before - height) / Math.max(SPEED_LOWEST, speed);
        final double middle = Math.min(1.0, 2.0 * height);
        final double given = getHeldSpeed()
                             * wave.getFace(x).steepness()
                             * Curve.mix(RideTuning.RIDE_SPEED_BOTTOM, 1.0, middle);
        setSpeed(speed + fall + (given - speed) * Math.min(1.0, stepSeconds / RideTuning.RIDE_SPEED_SECONDS));
        x += getAlong() * stepSeconds;
    }

    /**
     * Start a manoeuvre.
     */
    void start()
    {
        startHeight = height;
        startSpeed = speed;
    }

    /**
     * Follow a manoeuvre for a step.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param manoeuvre The manoeuvre.
     * @param part The part of it done, from 0 to 1.
     * @param quality The quality of its press, from 0 to 1.
     */
    void follow(double stepSeconds, Manoeuvre manoeuvre, double part, double quality)
    {
        final boolean back = manoeuvre == Manoeuvre.CUTBACK && part < 1.0 / 2.0;
        turn(stepSeconds, back ? RideTuning.RIDE_BACK : 1.0);
        final double before = height;
        height = manoeuvre.getHeight(startHeight, part);
        climb = (height - before) / stepSeconds;
        setSpeed(startSpeed * Curve.mix(1.0, manoeuvre.getSpeed(quality), part));
        x += getAlong() * stepSeconds;
    }

    /**
     * Lose some speed.
     * 
     * @param factor The part left.
     */
    void slow(double factor)
    {
        setSpeed(speed * factor);
    }

    /**
     * Turn toward a part of the speed along the crest.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param target The part.
     */
    private void turn(double stepSeconds, double target)
    {
        final double most = RideTuning.RIDE_TURN * rider.getTurn() * stepSeconds;
        heading += Curve.clamp(target - heading, -most, most);
    }

    /**
     * Set the speed.
     * 
     * @param newSpeed The speed, in meters per second, brought back to its range.
     */
    private void setSpeed(double newSpeed)
    {
        speed = Curve.clamp(newSpeed, 0.0, RideTuning.RIDE_SPEED_MAX);
    }

    /**
     * Get the speed the surfer holds in the pocket.
     * 
     * @return The speed, in meters per second.
     */
    double getHeldSpeed()
    {
        return rider.getHeldSpeed(wave.getHeight(), wave.getWind().quality());
    }

    /**
     * Get the place alongshore.
     * 
     * @return The place, in meters.
     */
    double getX()
    {
        return x;
    }

    /**
     * Get the place alongshore at some way ahead along the crest.
     * 
     * @param ahead The way, in meters, negative toward the foam.
     * @return The place, in meters.
     */
    double getX(double ahead)
    {
        return x + way * ahead;
    }

    /**
     * Get the way of the peel.
     * 
     * @return 1 toward the positive {@code x}, -1 toward the negative one.
     */
    double getWay()
    {
        return way;
    }

    /**
     * Get the distance from the shoreline.
     * 
     * @return The distance, in meters: the crest at the lip, before it lower on the face.
     */
    double getY()
    {
        return wave.getFront(x) - (1.0 - height) * wave.getFaceLength();
    }

    /**
     * Get the height on the face.
     * 
     * @return The height, from 0 at the bottom to 1 at the lip, over 1 in the air.
     */
    double getHeight()
    {
        return height;
    }

    /**
     * Get the change of the height on the face in the last step.
     * 
     * @return The change, per second, positive up.
     */
    double getClimb()
    {
        return climb;
    }

    /**
     * Get the speed given by the wave.
     * 
     * @return The speed, in meters per second.
     */
    double getSpeed()
    {
        return speed;
    }

    /**
     * Get the part of the speed that goes along the crest.
     * 
     * @return The part, from -1 back toward the foam, under 0 in a cutback only, to 1 with the peel.
     */
    double getHeading()
    {
        return heading;
    }

    /**
     * Get the speed alongshore.
     * 
     * @return The speed, in meters per second, positive toward the positive {@code x}.
     */
    double getAlong()
    {
        return way * heading * speed;
    }
}
