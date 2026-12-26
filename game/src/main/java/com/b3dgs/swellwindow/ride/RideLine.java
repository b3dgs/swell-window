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
 * part of the speed that goes along the crest, with the peel, or back toward the foam in a turn only. The wave gives
 * its speed to the surfer, the most in the pocket and from the middle of the face up; going down the face gives some
 * more, going up takes it back.
 */
final class RideLine
{
    /** The lowest speed the fall down the face is counted with, in meters per second. */
    private static final double SPEED_LOWEST = 3.0;
    /** Steps in which the way of a manoeuvre is looked at before it. */
    private static final int LOOKS = 28;
    /** Part of the way back of a manoeuvre from a try to the next one, narrower. */
    private static final double NARROWER = 0.05;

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
    /** The speed to a side in the foam or on a swell, in meters per second, positive toward the positive {@code x}. */
    private double side;
    /** The height at the start of the manoeuvre. */
    private double startHeight;
    /** The speed at the start of the manoeuvre, in meters per second. */
    private double startSpeed;
    /** The part of the speed along the crest at the start of the manoeuvre. */
    private double startHeading;
    /** The speed the manoeuvre gathers, in meters per second. */
    private double drive;
    /** How wide the manoeuvre is with the board and the skill, all its burst and enough room. */
    private double most = 1.0;
    /** How wide the manoeuvre turns along the crest, from 0, 1 for a shortboard with room. */
    private double width;
    /** How strong the manoeuvre is, from 0 without any burst to 1 with all it costs. */
    private double strength = 1.0;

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
        height = Ride.isFoam(wave, x) ? RideTuning.FOAM_LOW
                                      : Curve.mix(RideTuning.RIDE_START_LOW, RideTuning.RIDE_START_HIGH, quality);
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
     * Go on for a step in the foam: straight to the shore with it, and to a side as asked, without leaving it.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param moveX The move asked alongshore, from -1 to 1, positive toward the positive {@code x}.
     */
    void drift(double stepSeconds, double moveX)
    {
        final double reach = RideTuning.FOAM_SIDE * rider.getSide();
        final double change = reach * stepSeconds / RideTuning.FOAM_SIDE_SECONDS;
        side += Curve.clamp(moveX * reach - side, -change, change);
        final double next = x + side * stepSeconds;
        if (wave.isFoam(next) || !wave.isFoam(x))
        {
            x = next;
        }
        else
        {
            side = 0.0;
        }
        climb = 0.0;
        height = RideTuning.FOAM_LOW;
        setSpeed(wave.getSpeed(x));
    }

    /**
     * Start on a swell that does not break.
     * 
     * @param push The push of the swell, from 0 to 1.
     */
    void sit(double push)
    {
        height = getHeight(push);
        speed = wave.getSpeed(x);
    }

    /**
     * Get the height on a swell.
     * 
     * @param push The push of the swell, from 0 to 1.
     * @return The height, from 0 at its foot to 1 at its crest.
     */
    private static double getHeight(double push)
    {
        return Curve.mix(SwellTuning.SWELL_HIGH, SwellTuning.SWELL_LOW, Curve.smooth(2.0 * push));
    }

    /**
     * Go on for a step on a swell that does not break: with it, and to a side as asked. The board goes up to its crest
     * as the swell leaves it behind.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param moveX The move alongshore, from -1 to 1.
     * @param push The push of the swell, from 0 to 1.
     */
    void glide(double stepSeconds, double moveX, double push)
    {
        final double reach = getMostSide();
        final double change = reach * stepSeconds / SwellTuning.SWELL_SIDE_SECONDS;
        side += Curve.clamp(moveX * reach - side, -change, change);
        x += side * stepSeconds;
        final double before = height;
        height = getHeight(push);
        climb = (height - before) / stepSeconds;
        setSpeed(wave.getSpeed(x));
    }

    /**
     * Get the largest speed to a side on a swell.
     * 
     * @return The speed, in meters per second.
     */
    private double getMostSide()
    {
        return SwellTuning.SWELL_SIDE * rider.getSide();
    }

    /**
     * Get the part of the largest speed to a side on a swell.
     * 
     * @return The part, from -1 to 1.
     */
    double getSidePart()
    {
        return side / getMostSide();
    }

    /**
     * Get the speed to a side in the foam or on a swell.
     * 
     * @return The speed, in meters per second, positive toward the positive {@code x}, 0 on a face.
     */
    double getSide()
    {
        return side;
    }

    /**
     * Start a manoeuvre: it turns back as far as the board does and the foam leaves room to, never into it. A surfer
     * short of burst turns narrower and gathers less speed.
     * 
     * @param manoeuvre The manoeuvre.
     * @param quality The quality of its press, from 0 to 1.
     * @param part The part of its burst the surfer has, from 0 to 1.
     */
    void start(Manoeuvre manoeuvre, double quality, double part)
    {
        strength = part;
        startHeight = height;
        startSpeed = speed;
        startHeading = heading;
        drive = Curve.mix(speed, Math.max(speed, manoeuvre.getDrive() * getHeldSpeed()), getWeak());
        most = rider.getWidth(manoeuvre);
        width = getWidth();
        while (width > 0.0 && !isRoom(manoeuvre, quality))
        {
            width = Math.max(0.0, width - NARROWER);
        }
    }

    /**
     * Get what the burst leaves of a manoeuvre.
     * 
     * @return The part of its width and of the speed it gathers, 1 with all the burst it costs.
     */
    private double getWeak()
    {
        return Curve.mix(RideTuning.MANOEUVRE_WEAK, 1.0, strength);
    }

    /**
     * Get how wide the manoeuvre is without looking at the foam.
     * 
     * @return The width, 1 for a shortboard, the skill of a new game and all the burst it costs.
     */
    private double getWidth()
    {
        return most * getWeak();
    }

    /**
     * Check if the foam leaves room for the manoeuvre as wide as it is.
     * 
     * @param manoeuvre The manoeuvre.
     * @param quality The quality of its press, from 0 to 1.
     * @return <code>true</code> if the wave breaks behind the surfer all along, and some time after its end.
     */
    private boolean isRoom(Manoeuvre manoeuvre, double quality)
    {
        final double step = manoeuvre.getSeconds() / LOOKS;
        double place = x;
        double left = RideTuning.MANOEUVRE_CLOSE;
        int look = 0;
        while (look < LOOKS && left >= RideTuning.MANOEUVRE_CLOSE)
        {
            look++;
            final double part = look / (double) LOOKS;
            place += way
                     * manoeuvre.getHeading(startHeading, part, width)
                     * getSpeed(manoeuvre, part, quality)
                     * step;
            left = wave.getBreakIn(place) - look * step;
        }
        return look == LOOKS && left >= RideTuning.MANOEUVRE_LEFT;
    }

    /**
     * Get the speed during the manoeuvre: the turn gathers some, then leaves what its press is worth.
     * 
     * @param manoeuvre The manoeuvre.
     * @param part The part of it done, from 0 to 1.
     * @param quality The quality of its press, from 0 to 1.
     * @return The speed, in meters per second.
     */
    private double getSpeed(Manoeuvre manoeuvre, double part, double quality)
    {
        return Curve.mix(startSpeed, drive, Curve.smooth(part / RideTuning.MANOEUVRE_DRIVE_PART))
               * Curve.mix(1.0,
                           manoeuvre.getSpeed(quality) * Curve.mix(RideTuning.MANOEUVRE_WEAK_SPEED, 1.0, strength),
                           part);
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
        heading = manoeuvre.getHeading(startHeading, part, width);
        final double before = height;
        height = manoeuvre.getHeight(startHeight, part, getWidth());
        climb = (height - before) / stepSeconds;
        setSpeed(getSpeed(manoeuvre, part, quality));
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
     * Go no faster than something ahead on the wave.
     * 
     * @param along The largest speed along the wave, in meters per second.
     */
    void hold(double along)
    {
        if (heading > 0.0 && heading * speed > along)
        {
            setSpeed(Math.max(0.0, along) / heading);
        }
    }

    /**
     * Turn toward a part of the speed along the crest.
     * 
     * @param stepSeconds The duration of the step, in seconds.
     * @param target The part.
     */
    private void turn(double stepSeconds, double target)
    {
        final double turn = RideTuning.RIDE_TURN * rider.getTurn() * stepSeconds;
        heading += Curve.clamp(target - heading, -turn, turn);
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
     * Get the steepness under which the face does not carry the surfer.
     * 
     * @return The steepness, from 0 to 1.
     */
    double getFlat()
    {
        return rider.getFlat();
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
     * @return The part, from -1 back toward the foam, under 0 in a turn only, to 1 with the peel.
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
